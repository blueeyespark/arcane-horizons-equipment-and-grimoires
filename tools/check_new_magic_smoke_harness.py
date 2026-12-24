#!/usr/bin/env python3
"""Check that disposable 387-JAR server smoke harness targets the current pack.

This is NOT proof that Minecraft booted; actual smoke testing uses the
original owner-provided binaries on a disposable server.
"""
import ast
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
source = (ROOT / "modpack/new-magic/smoke_test_server.py").read_text(encoding="utf8")
pack = json.loads((ROOT / "modpack/new-magic/pack.lock.json").read_text(encoding="utf8"))
ast.parse(source, filename="smoke_test_server.py")
assert len(pack["mods"]) == 387, "Update pack-check assumptions before testing new roster"
assert pack["forge"] == "47.4.28" and pack["minecraft"] == "1.20.1"
assert "forge_version=lock.get('forge')" in source
assert "minecraft_version=lock.get('minecraft')" in source
assert "'win_args.txt' if os.name=='nt' else 'unix_args.txt'" in source
assert "argsfile.is_file()" in source, "Missing exact-server-bootstrap guard"
assert "heap-mib" in source and "default=11264" in source
assert "timeout',type=int,default=2400" in source
assert "a.reuse_mods and dest.is_file()" in source
assert "Existing server mod inventory differs from lock" in source
assert "f'-Xmx{a.heap_mib}M'" in source
assert "1.20.1-47.4.10/win_args.txt" not in source
assert "'-Xmx4G'" not in source
print("PASS: 387-JAR smoke harness uses exact pack Forge bootstrap and safe time/memory defaults")
print("NOTE: requires a separate disposable original-JAR Forge server smoke test.")
