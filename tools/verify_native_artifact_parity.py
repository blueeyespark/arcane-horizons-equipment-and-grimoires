"""Verify that modern and historical artifacts differ only in declared API adapters."""
from __future__ import annotations

import argparse
import hashlib
import json
import sys
import tomllib
import zipfile
from pathlib import Path


EXPECTED_DIFFERENCES = {
    "META-INF/mods.toml",
    "com/blueeyespark/schoolequipment/bridge/iron/NativeSpellBook.class",
    "com/blueeyespark/schoolequipment/bridge/iron/NativeImbuableArmorItem.class",
    "com/blueeyespark/schoolequipment/bridge/iron/NativeUpgradeFactory.class",
    "com/blueeyespark/schoolequipment/mixin/OakskinLessonReductionMixin.class",
    "com/blueeyespark/schoolequipment/mixin/OrbAnvilMixin.class",
    "com/blueeyespark/schoolequipment/mixin/OrbAttributesMixin.class",
}


def read_artifact(path: Path) -> tuple[dict[str, str], list[tuple[str, str, str]]]:
    with zipfile.ZipFile(path) as archive:
        names = [name for name in archive.namelist() if not name.endswith("/")]
        content = {
            name: hashlib.sha256(archive.read(name)).hexdigest()
            for name in names
            if "/gametest/" not in name
        }
        metadata = tomllib.loads(archive.read("META-INF/mods.toml").decode("utf-8"))
        identity = [
            (mod["modId"], mod["version"], mod["displayName"])
            for mod in metadata["mods"]
        ]
    return content, identity


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--modern", required=True, type=Path)
    parser.add_argument("--historical", required=True, type=Path)
    arguments = parser.parse_args()

    modern, modern_identity = read_artifact(arguments.modern)
    historical, historical_identity = read_artifact(arguments.historical)
    if modern_identity != historical_identity:
        raise ValueError("Modern and historical package identities or versions differ.")
    if len(modern_identity) != 1 or modern_identity[0][0] != "school_equipment_complements":
        raise ValueError("Artifacts do not contain the expected single Arcane Horizons mod.")
    if modern.keys() != historical.keys():
        missing = sorted(modern.keys() ^ historical.keys())
        raise ValueError(f"Unexpected package entry differences: {missing}")

    differences = {
        name for name in modern.keys() & historical.keys()
        if modern[name] != historical[name]
    }
    unexpected = differences - EXPECTED_DIFFERENCES
    if unexpected:
        raise ValueError(f"Unexpected native-family content differences: {sorted(unexpected)}")
    resources = [
        name for name in modern
        if name.startswith(("assets/", "data/"))
    ]
    if any(modern[name] != historical[name] for name in resources):
        raise ValueError("Native-family resource files differ.")

    report = {
        "version": modern_identity[0][1],
        "modern": str(arguments.modern),
        "historical": str(arguments.historical),
        "identical_non_test_files": len(modern) - len(differences),
        "identical_resource_files": len(resources),
        "native_family_differences": sorted(differences),
        "unexpected_differences": [],
        "scope": "Packaged-file parity; not live gameplay, client, or multiplayer acceptance.",
    }
    print(json.dumps(report, indent=2))
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, KeyError, ValueError, zipfile.BadZipFile, tomllib.TOMLDecodeError) as error:
        print(f"Native artifact parity failed: {error}", file=sys.stderr)
        raise SystemExit(1) from error
