"""Read-only structural release checks; runtime/production tests remain separate gates."""
from pathlib import Path
from collections import Counter
import json
import re

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "src/main/java"
BASE = JAVA / "com/blueeyespark/schoolequipment"
files = list(JAVA.rglob("*.java"))
content = {p: p.read_text(encoding="utf-8", errors="replace") for p in files}
packets = re.findall(r"CHANNEL\.registerMessage\(\s*(\d+)\s*,\s*(\w+)\.class", content[BASE / "network/ArcaneHorizonsNetwork.java"])
ids = [int(i) for i, _ in packets]
assert len(ids) == len(set(ids)), "Duplicate network packet IDs"
for _, name in packets:
    path = BASE / "network" / (name + ".java")
    assert path in content, f"Missing registered packet class: {name}"
    # Some original zero-payload packets intentionally use inline encoder/decoder lambdas.
    methods = set(re.findall(r"\b" + name + r"::(\w+)", content[BASE / "network/ArcaneHorizonsNetwork.java"])) - {"new"}
    for method in methods:
        assert re.search(r"\b" + method + r"\s*\(", content[path]), f"Missing packet method: {name}.{method}"

counts = Counter()
local = {}
for path, text in content.items():
    local[path] = Counter(re.findall(r"\b[A-Za-z_$][A-Za-z0-9_$]*\b", text))
    counts.update(local[path])
resources = "\n".join(p.read_text(encoding="utf-8", errors="replace") for p in (ROOT / "src/main/resources").rglob("*.json"))
intentional = {"SchoolEquipmentComplements", "SecCommands", "SecNetwork", "ArcaneHorizonsDataVersion"}
review = []
for path, text in content.items():
    if "gametest" in path.parts or re.search(r"@(Mod|Mixin|SubscribeEvent|EventBusSubscriber|GameTestHolder)", text):
        continue
    if counts[path.stem] == local[path][path.stem] and path.stem not in resources:
        review.append({"class": path.stem, "status": "retained public compatibility alias" if path.stem in intentional else "optional JEI annotation discovery entrypoint" if path.stem=="ArcaneStorageJeiPlugin" and "@JeiPlugin" in path.read_text(encoding="utf-8") else "optional REI annotation discovery entrypoint" if path.stem=="ArcaneStorageReiPlugin" and "@REIPluginClient" in path.read_text(encoding="utf-8") else "review required"})

assert "ArchiveMenus.TYPES.register(bus)" in content[BASE / "ArcaneHorizons.java"], "Archive menu registry is not attached"
assert "MenuScreens.register(ArchiveMenus.ARCHIVE.get(),BookArchiveScreen::new)" in content[BASE / "client/ArchiveClientSetup.java"], "Archive menu has no client screen factory"
result = {"java_files": len(files), "registered_packet_ids": len(ids), "duplicate_packet_ids": 0, "packet_methods_resolved": True, "archive_registry_and_screen_wired": True, "external_reference_candidates": review}
dest = ROOT / "build/release-wiring-audit.json"
dest.parent.mkdir(exist_ok=True)
dest.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
print(json.dumps(result, indent=2))
