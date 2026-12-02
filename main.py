import argparse
import json
from pathlib import Path
from audit.android import execute
from scanner.file_hash import scan_file

def main():
    parser = argparse.ArgumentParser(
        description="Yemen Phone Security"
    )
    sub = parser.add_subparsers(dest="command")

    sub.add_parser("audit", help="Local Android security audit")
    scan = sub.add_parser("scan", help="Calculate and check file SHA-256")
    scan.add_argument("file", help="Path to file")

    args = parser.parse_args()

    if args.command == "scan":
        result = scan_file(args.file)
        print(json.dumps(result, ensure_ascii=False, indent=2))
    else:
        execute()

if __name__ == "__main__":
    main()
