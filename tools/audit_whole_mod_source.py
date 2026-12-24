#!/usr/bin/env python3
"""Repository-wide maintenance census and deterministic source integrity checks.

This scans every production Java file and every bundled resource; it does not
claim that static analysis substitutes for compilation or real Forge gameplay.
"""
from __future__ import annotations

import argparse
from collections import Counter, defaultdict
import json
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "src/main/java"
RES = ROOT / "src/main/resources"
PACKAGE = re.compile(r"(?m)^\s*package\s+([\w.]+)\s*;")
PACKET = re.compile(r"\bCHANNEL\.registerMessage\s*\(\s*(\d+)\s*,")
RISK_PATTERNS = {
    "broad_throwable_catch": re.compile(r"\bcatch\s*\(\s*Throwable\b"),
    "ignored_exception": re.compile(r"\bcatch\s*\([^)]*\bignored\b[^)]*\)"),
    "print_stack_trace": re.compile(r"\.printStackTrace\s*\("),
    "thread_sleep": re.compile(r"\bThread\.sleep\s*\("),
    "system_exit": re.compile(r"\bSystem\.exit\s*\("),
    "todo_markers": re.compile(r"\b(?:TODO|FIXME|XXX)\b"),
}

def scan():
    failures = []
    source_counts = Counter()
    risk_counts = Counter()
    risk_examples = defaultdict(list)
    java_files = sorted(JAVA.rglob("*.java"))
    for path in java_files:
        relative = path.relative_to(JAVA)
        namespace = relative.parts[3] if len(relative.parts) > 4 else "(root)"
        source_counts[namespace] += 1
        content = path.read_text(encoding="utf-8-sig")
        package = PACKAGE.search(content)
        expected = ".".join(relative.parts[:-1])
        if not package or package.group(1) != expected:
            failures.append(f"{relative}: Java package does not match source path ({expected})")
        for category, expression in RISK_PATTERNS.items():
            hits = list(expression.finditer(content))
            if hits:
                risk_counts[category] += len(hits)
                if len(risk_examples[category]) < 8:
                    risk_examples[category].append(str(relative))
    resources = sorted(path for path in RES.rglob("*") if path.is_file())
    resource_counts = Counter()
    json_count = 0
    for path in resources:
        relative = path.relative_to(RES)
        resource_counts[relative.parts[0]] += 1
        if path.suffix == ".json":
            json_count += 1
            try:
                json.loads(path.read_text(encoding="utf-8-sig"))
            except (UnicodeDecodeError, json.JSONDecodeError) as exc:
                failures.append(f"{relative}: invalid resource JSON: {exc}")
    # Discriminator values must be unique within this one network channel.
    channel = JAVA / "com/blueeyespark/schoolequipment/network/ArcaneHorizonsNetwork.java"
    packet_count = 0
    if not channel.exists():
        failures.append("Missing primary ArcaneHorizonsNetwork.java")
    else:
        identifiers = [int(x) for x in PACKET.findall(channel.read_text(encoding="utf-8"))]
        packet_count = len(identifiers)
        duplicate = sorted(key for key, value in Counter(identifiers).items() if value > 1)
        if duplicate:
            failures.append(f"Duplicate network packet IDs: {duplicate}")
        if not identifiers:
            failures.append("Primary network channel contains no registered numeric packet IDs")
    return {
        "scope": "static whole-source-and-resource scan, not an in-game acceptance test",
        "production_java_files_scanned": len(java_files),
        "resource_files_scanned": len(resources),
        "resource_json_parsed": json_count,
        "primary_channel_packet_ids_checked": packet_count,
        "java_by_subsystem": dict(sorted(source_counts.items())),
        "resources_by_area": dict(sorted(resource_counts.items())),
        "review_flags": dict(sorted(risk_counts.items())),
        "review_examples": dict(sorted(risk_examples.items())),
        "hard_failures": failures,
    }

def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--json", action="store_true", help="Print machine-readable report")
    args = parser.parse_args()
    result = scan()
    if args.json:
        print(json.dumps(result, indent=2))
    else:
        print(f"Scanned {result['production_java_files_scanned']} Java sources, "
              f"{result['resource_files_scanned']} resource files, "
              f"{result['resource_json_parsed']} JSON assets, and "
              f"{result['primary_channel_packet_ids_checked']} network IDs.")
        print("Maintenance review flags (not automatically bugs):", result["review_flags"])
        for failure in result["hard_failures"]:
            print("ERROR:", failure, file=sys.stderr)
    return 1 if result["hard_failures"] else 0

if __name__ == "__main__":
    raise SystemExit(main())
