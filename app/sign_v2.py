#!/usr/bin/env python3
"""Sign an APK with APK Signature Scheme v2 and nothing else. No padding.

Google's apksigner pads the file to 4,096-byte pages (3,515 wasted bytes on a 16 KB app, measured
3 Dec 2026). The padding is for a feature we do not use, and Android does not ask for it. This writes
the same signature with the same key, minus the padding. build.sh then checks the result with
Google's own verifier, so a mistake here cannot slip through.

Usage: sign_v2.py in.apk out.apk keystore.p12 password
The format is public: https://source.android.com/docs/security/features/apksigning/v2
"""
import hashlib
import struct
import sys

from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import ec
from cryptography.hazmat.primitives.serialization import pkcs12

ECDSA_SHA256 = 0x0201          # the scheme's number for "ECDSA on a P-256 key with SHA-256"
V2_ID = 0x7109871A             # the scheme's number for "this is a v2 signature"
MAGIC = b"APK Sig Block 42"
MB = 1 << 20


def lp(data):
    """Length-prefixed: four bytes saying how long, then the thing itself."""
    return struct.pack("<I", len(data)) + data


def fingerprint(parts):
    """The scheme's own digest: each part in 1 MB pieces, a hash of each piece, then a hash of the hashes."""
    pieces = []
    for part in parts:
        for i in range(0, len(part), MB):
            piece = part[i:i + MB]
            pieces.append(hashlib.sha256(b"\xa5" + struct.pack("<I", len(piece)) + piece).digest())
    return hashlib.sha256(b"\x5a" + struct.pack("<I", len(pieces)) + b"".join(pieces)).digest()


def main(src, dst, keystore, password):
    apk = open(src, "rb").read()
    end_at = apk.rfind(b"PK\x05\x06")                       # the zip's last record
    dir_size, dir_at = struct.unpack("<II", apk[end_at + 12:end_at + 20])
    assert dir_at + dir_size == end_at, "unexpected zip layout"
    assert apk[dir_at - 16:dir_at] != MAGIC, "already signed"
    files, directory, end = apk[:dir_at], apk[dir_at:end_at], apk[end_at:]

    key, cert, _ = pkcs12.load_key_and_certificates(open(keystore, "rb").read(), password.encode())
    assert isinstance(key, ec.EllipticCurvePrivateKey) and key.curve.name == "secp256r1"
    cert_der = cert.public_bytes(serialization.Encoding.DER)
    public_der = key.public_key().public_bytes(
        serialization.Encoding.DER, serialization.PublicFormat.SubjectPublicKeyInfo)

    # What gets signed: the fingerprint of the whole file, and the certificate. The signature block will
    # sit exactly where the directory is now, so the zip's last record is fingerprinted as it stands.
    digest = struct.pack("<I", ECDSA_SHA256) + lp(fingerprint([files, directory, end]))
    signed = lp(lp(digest)) + lp(lp(cert_der)) + lp(b"")
    signature = struct.pack("<I", ECDSA_SHA256) + lp(key.sign(signed, ec.ECDSA(hashes.SHA256())))
    signer = lp(signed) + lp(lp(signature)) + lp(public_der)
    value = lp(lp(signer))

    pair = struct.pack("<QI", 4 + len(value), V2_ID) + value
    size = len(pair) + 8 + len(MAGIC)
    block = struct.pack("<Q", size) + pair + struct.pack("<Q", size) + MAGIC
    end = end[:16] + struct.pack("<I", dir_at + len(block)) + end[20:]   # the directory moved down by one block
    open(dst, "wb").write(files + block + directory + end)
    print(f"      signed without padding: files {len(files)} + signature {len(block)} + directory {len(directory) + len(end)}")


if __name__ == "__main__":
    main(*sys.argv[1:5])
