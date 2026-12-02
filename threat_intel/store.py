import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DB = ROOT / "data" / "signatures" / "hash_iocs.json"

def load_iocs():
    if not DB.exists():
        return {"hashes": []}
    try:
        data = json.loads(DB.read_text(encoding="utf-8"))
        if not isinstance(data.get("hashes"), list):
            raise ValueError("Invalid IOC database")
        return data
    except (OSError, ValueError, json.JSONDecodeError):
        return {"hashes": []}

def lookup_hash(value):
    if not re.fullmatch(r"[a-fA-F0-9]{64}", value):
        raise ValueError("Invalid SHA-256")
    for item in load_iocs()["hashes"]:
        if item.get("sha256", "").lower() == value.lower():
            return item
    return None
