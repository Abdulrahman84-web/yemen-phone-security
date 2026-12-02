import hashlib
from pathlib import Path
from threat_intel.store import lookup_hash

def calculate_sha256(file_path):
    path = Path(file_path).expanduser().resolve()
    if not path.is_file():
        raise FileNotFoundError("File not found")

    digest = hashlib.sha256()
    with path.open("rb") as file:
        for chunk in iter(lambda: file.read(1024 * 1024), b""):
            digest.update(chunk)

    return path, digest.hexdigest()

def scan_file(file_path):
    path, digest = calculate_sha256(file_path)
    match = lookup_hash(digest)

    return {
        "file": path.name,
        "sha256": digest,
        "database_match": match,
        "status": "KNOWN_INDICATOR_MATCH" if match else "NO_MATCH",
        "meaning": (
            "مطابقة مع مؤشر تهديد محلي معروف"
            if match else
            "لم توجد مطابقة في قاعدة البيانات المحلية؛ ليس إثباتاً أن الملف آمن"
        )
    }
