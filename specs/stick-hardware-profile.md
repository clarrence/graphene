# Stick hardware profile (AFTKM "Karats")

*13 Dec 2026. Compiled from ADB diagnostics. Numbers are measured unless marked otherwise.*

## SoC and OS

| | |
|---|---|
| Model | Fire TV Stick 4K (AFTKM) |
| SoC | MediaTek MT8696: 4x Cortex-A55 @ 1.7 GHz, PowerVR GE9215 GPU @ 650 MHz |
| OS | Fire OS 8.1.8.6 (Android 11 / API 30) |
| Kernel | Linux 5.10.43, built 12 Nov 2026 |
| Security patch | 1 Dec 2025 (one year behind Android standard) |
| ABI | 32-bit userspace (`armeabi-v7a`) on 64-bit ARMv8 hardware |
| Bootloader | Locked (`ro.boot.flash.locked=1`), verified boot green |
| SELinux | Enforcing. Shell (UID 2000) cannot read raw block devices |

## Storage layout

The stick uses a "super" partition scheme: system/vendor/product are logical volumes inside a
single physical super partition on the eMMC chip (`/dev/block/mmcblk0`).

| Volume | Mount | Type | Size | Free | Access |
|---|---|---|---|---|---|
| system | `/system` (dm-3) | Ext4 | 1.1 GB | 0 (100% full) | Read-only |
| vendor | `/vendor` (dm-4) | Ext4 | 128 MB | 0 (100% full) | Read-only |
| product | `/product` (dm-5) | Ext4 | 16 MB | 0 (100% full) | Read-only |
| data | `/data` (dm-6) | Ext4 | 4.9 GB | **2.7 GB free** | Read-write |
| cache | mmcblk0p15 | Ext4 | 488 MB | ~482 MB free | Read-write |

**What this means for us:**
- The 2.7 GB on /data is our only writeable space. Every sideloaded APK lives here.
- System is packed solid — no room for OTA delta staging, which may explain update failures.
- Cache is nearly empty and writeable, but nothing we do uses it.
- The boot regions (mmcblk0boot0/boot1, mmcblk0p1-p3) exist but are not readable by shell.
  We know where they are; we do not touch them (law 2: no root, no bootloader work).

## Physical partition map (MediaTek standard layout)

| Partition | Likely contents | Notes |
|---|---|---|
| mmcblk0p1 | Little Kernel (LK) bootloader | Standard MT8696 position |
| mmcblk0p2 | Boot image (kernel + ramdisk) | Primary candidate |
| mmcblk0p3 | Recovery or secondary boot slot | Dual-boot config |
| mmcblk0p4–p14 | Super (system/vendor/product), misc, metadata | Logical volume container |
| mmcblk0p15 | Cache | Confirmed |
| mmcblk0p16 | Unknown | |
| mmcblk0boot0/1 | eMMC hardware boot regions | Not software-accessible |

## Connectivity

| | |
|---|---|
| WiFi | 2.4 GHz only, 144 Mbps link speed |
| CEC | Active, logical address 0x08, physical 0x2000 |
| ADB | TCP at 192.168.0.182:5555 |
| Bluetooth | Present (remote, Switch Pro Controller paired) |

## Thermal and load (13 Dec 2026)

| Reading | Value | Context |
|---|---|---|
| CPU temp | 49 °C | Higher than 3 Dec readings (42.7 °C with gra-phene, 45.3 °C stock home) |
| GPU temp | 35 °C | Consistent with 3 Dec |
| Skin temp | 35 °C | Consistent with 3 Dec |
| CPU load | 5.3 average | On 4 cores — indicates active background services |
| Free RAM | ~793 MB of 1,710 MB | Consistent with prior ~700 MB estimate |

The 6 °C CPU rise since 3 Dec, with GPU and skin unchanged, suggests software load not
ambient temperature. Background services may have re-enabled themselves (Luna came back once
before — amendment 21). Worth checking `dumpsys thermalservice` and comparing running
services against the 3 Dec baseline.

## What we do NOT do with this information

The partition map and boot image location are documented for understanding, not action.
The law (amendment 2) is clear: no root, no bootloader work, no exploit hunting. The locked
bootloader and enforcing SELinux are features we respect, not obstacles we bypass. Our work
is in /data, in user space, with the permissions Android gives UID 2000.
