import json
import os
import tempfile
import unittest
from unittest import mock

import romserver


class ArtworkMatchingTests(unittest.TestCase):
    def test_explicit_alias_preserves_disc_and_faction(self):
        names = {
            "Command _ Conquer (Europe) (Disc 1) (GDI)",
            "Command _ Conquer (Europe) (Disc 2) (NOD)",
            "Command _ Conquer (USA) (Disc 1) (GDI)",
        }
        self.assertEqual(
            romserver.choose("Command & Conquer (Disc 1) (GDI).chd", names),
            "Command _ Conquer (Europe) (Disc 1) (GDI)",
        )
        self.assertIsNone(romserver.choose("Command & Conquer (Disc 2) (GDI).chd", names))
        self.assertIsNone(romserver.choose("Command & Conquer.chd", names))

    def test_does_not_conflate_editions_revisions_or_sequels(self):
        names = {"Example (Europe)", "Example (Europe) (Rev 1)", "Example 2 (Europe)"}
        self.assertEqual(romserver.choose("Example (Rev 1).chd", names), "Example (Europe) (Rev 1)")
        self.assertIsNone(romserver.choose("Example (Rev 2).chd", names))
        self.assertIsNone(romserver.choose("Example 1.chd", names))
        self.assertIsNone(romserver.choose("Example (Demo).chd", names))

    def test_region_and_ambiguity_are_not_guessed(self):
        names = {"Example (USA)", "Example (USA, Canada)", "Example (Japan)"}
        self.assertEqual(romserver.choose("Example.chd", names), "Example (USA)")
        self.assertIsNone(romserver.choose("Example (Europe).chd", names))
        self.assertIsNone(romserver.choose("Example.chd", {"Example (USA, Canada)", "Example (Japan)"}))
        self.assertIsNone(romserver.choose("Example.chd", {"Example (USA)", "Example (usa)"}))

    def test_exact_name_and_explicit_demo(self):
        self.assertEqual(romserver.choose("Example (Japan).chd", {"Example (Japan)"}), "Example (Japan)")
        self.assertEqual(romserver.choose("Example (Demo).chd", {"Example (USA) (Demo)"}), "Example (USA) (Demo)")
        self.assertIsNone(romserver.choose("A & B (USA).chd", {"A _ B (USA)"}))

    def test_existing_picture_for_another_disc_does_not_hide_missing_disc(self):
        names = ["Example (Disc 1).png"]
        self.assertTrue(romserver.has_picture("", "Example (Disc 1).chd", names))
        self.assertFalse(romserver.has_picture("", "Example (Disc 2).chd", names))
        self.assertTrue(romserver.has_picture("", "Example (Disc 2).chd", ["Example.png"]))

    def test_artwork_pass_writes_both_discs_and_records_source(self):
        with tempfile.TemporaryDirectory() as root:
            directory = os.path.join(root, "roms", "PS1")
            os.makedirs(directory)
            for disc in (1, 2):
                open(os.path.join(directory, f"Example (Disc {disc}).chd"), "wb").close()
            names = [f"Example (Europe) (Disc {disc})" for disc in (1, 2)]
            with mock.patch.multiple(romserver, ROMS=os.path.join(root, "roms"),
                                     ART=os.path.join(root, "artwork"), LIBRARY={"PS1": "test"}), \
                 mock.patch.object(romserver, "library_list", return_value=names), \
                 mock.patch.object(romserver, "fetch", return_value=b"\x89PNG\r\n\x1a\nart"), \
                 mock.patch.object(romserver, "log") as log, \
                 mock.patch.object(romserver.time, "sleep"):
                romserver.artwork_once()
            for disc in (1, 2):
                self.assertTrue(os.path.isfile(os.path.join(directory, f"Example (Disc {disc}).png")))
            self.assertEqual(sum("https://raw.githubusercontent.com/libretro-thumbnails/test/" in str(c)
                                 for c in log.call_args_list), 2)

    def test_fresh_misses_are_retried_and_destination_is_never_replaced(self):
        with tempfile.TemporaryDirectory() as root:
            roms = os.path.join(root, "roms")
            directory = os.path.join(roms, "PS1")
            art = os.path.join(root, "artwork")
            os.makedirs(directory)
            os.makedirs(art)
            game = "Example.chd"
            open(os.path.join(directory, game), "wb").close()
            with open(os.path.join(art, "misses.json"), "w", encoding="utf-8") as f:
                json.dump({"PS1/" + game: romserver.time.time()}, f)
            destination = os.path.join(directory, "Example.png")
            original_link = os.link

            def competing_picture(src, dst):
                with open(dst, "wb") as f:
                    f.write(b"existing")
                original_link(src, dst)

            with mock.patch.multiple(romserver, ROMS=roms, ART=art, LIBRARY={"PS1": "test"}), \
                 mock.patch.object(romserver, "library_list", return_value=["Example (Europe)"]), \
                 mock.patch.object(romserver, "fetch", return_value=b"\x89PNG\r\n\x1a\nart"), \
                 mock.patch.object(romserver, "log") as log, \
                 mock.patch.object(romserver.time, "sleep"), \
                 mock.patch.object(romserver.os, "link", side_effect=competing_picture):
                romserver.artwork_once()
            with open(destination, "rb") as f:
                self.assertEqual(f.read(), b"existing")
            self.assertFalse(any(n.endswith(".part") for n in os.listdir(directory)))
            self.assertTrue(any("could not fetch" in str(call) for call in log.call_args_list))


if __name__ == "__main__":
    unittest.main()
