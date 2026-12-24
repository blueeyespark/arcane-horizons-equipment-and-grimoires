#!/usr/bin/env python3
"""Fail publication if temporary operator testing infrastructure leaks into a release JAR."""
import argparse
from pathlib import Path
from zipfile import ZipFile

MARKER = "arcane_horizons_test_commands.enabled"
ARENA = "com/blueeyespark/schoolequipment/gateway/GatewayTestArena.class"
DEV_COMMANDS = "com/blueeyespark/schoolequipment/command/AcademyDevTestCommands.class"
COMMANDS = "com/blueeyespark/schoolequipment/command/AcademyCommands.class"

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--jar", type=Path, required=True)
    parser.add_argument("--mode", choices=("dev", "release"), required=True)
    args = parser.parse_args()
    with ZipFile(args.jar) as z:
        names = set(z.namelist())
    if COMMANDS not in names:
        raise SystemExit("FAIL: missing AcademyCommands.class; cannot validate candidate")
    actual = (MARKER in names, ARENA in names, DEV_COMMANDS in names)
    expected = (True, True, True) if args.mode == "dev" else (False, False, False)
    if actual != expected:
        raise SystemExit(f"FAIL: {args.mode} candidate marker/arena present={actual}; expected={expected}")
    print(f"PASS: {args.mode} packaging. marker={actual[0]} testArena={actual[1]} debugDispatcher={actual[2]}")

if __name__ == "__main__":
    main()
