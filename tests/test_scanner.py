import tempfile
import unittest
from pathlib import Path
from scanner.file_hash import calculate_sha256

class ScannerTests(unittest.TestCase):
    def test_sha256(self):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "sample.txt"
            path.write_bytes(b"Yemen Phone Security")
            _, digest = calculate_sha256(path)
            self.assertEqual(len(digest), 64)
            self.assertTrue(all(c in "0123456789abcdef" for c in digest))

if __name__ == "__main__":
    unittest.main()
