#!/usr/bin/env python3
"""Read-only inspection of archived New Magic JAR files by pinned manifest.

Usage (after downloading the 3 original GitHub release ZIP parts):
  python tools/reference_jar_audit.py --archives /path/to/unpacked/mods
  python tools/reference_jar_audit.py --archives /path/to/unpacked/mods --find wind

This script does not alter JARs, source, save files or modpack installations.
It inspects no files outside the chosen archive directory. It does not make
claims about loaded school registries; those require Minecraft runtime.
"""
import argparse
import hashlib
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LOCK = json.loads((ROOT / "modpack/new-magic/pack.lock.json").read_text(encoding="utf-8"))

def digest(path):
    h = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--archives", required=True, type=Path,
                   help="Directory containing unpacked original JARs")
    p.add_argument("--find", default="", help="Optional case-insensitive filename filter")
    p.add_argument("--inspect-assets", action="store_true",
                   help="List rune, school and chalk-related JAR metadata paths")
    args = p.parse_args()
    if not args.archives.is_dir():
        p.error("Archive directory not found; use a local copy of verified ZIP parts.")
    rows = [m for m in LOCK["mods"] if args.find.lower() in m["filename"].lower()]
    checked = 0
    missing = []
    mismatch = []
    for mod in rows:
        target = args.archives / mod["filename"]
        # Never process arbitrary directory traversal from metadata.
        if target.name != mod["filename"]:
            mismatch.append((mod["filename"], "unsafe name"))
            continue
        if not target.is_file():
            missing.append(mod["filename"])
            continue
        got = digest(target)
        if got != mod["sha256"]:
            mismatch.append((mod["filename"], got))
            continue
        checked += 1
        print("VERIFIED", mod["filename"], got)
        if args.inspect_assets:
            with zipfile.ZipFile(target) as z:
                selected = (name for name in z.namelist()
                            if any(term in name.lower()
                                   for term in ("rune", "school", "chalk"))
                            and name.endswith((".json", ".png", ".class", ".toml")))
                for name in list(selected)[:30]:
                    print("  ", name)
    print(f"Checked: {checked}/{len(rows)}; missing: {len(missing)}; mismatched: {len(mismatch)}")
    if missing:
        print("MISSING:", *missing[:30], sep="\n  ")
    if mismatch:
        print("HASH/NAME MISMATCH:", *mismatch[:30], sep="\n  ")
    if missing or mismatch:
        raise SystemExit(1)
    print("PASS: all selected original JARs match pinned reference SHA-256")

if __name__ == "__main__":
    main()
