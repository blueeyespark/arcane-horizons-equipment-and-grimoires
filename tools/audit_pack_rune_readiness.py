#!/usr/bin/env python3
"""Read-only modpack + runestone inventory; never infer schools from filenames.

This is a source/manifest audit, NOT proof that all 234 archived JARs are
mounted here or that the owner has tested the current game client.
"""
import json
from collections import Counter
from pathlib import Path

root = Path(__file__).resolve().parents[1]
lock = json.loads((root / "modpack/new-magic/pack.lock.json").read_text(encoding="utf-8"))
props = dict(line.strip().split("=", 1) for line in
    (root / "gradle.properties").read_text(encoding="utf-8").splitlines()
    if "=" in line and not line.startswith("#"))
mods = lock["mods"]
assert lock["minecraft"] == props["minecraft_version"] == "1.20.1"
assert len(mods) == len({row["filename"] for row in mods}), "Duplicate archive names"
assert all(len(row.get("sha256", "")) == 64 for row in mods), "Missing archive identity"
by_category = Counter(row.get("category") for row in mods)
native = ("fire", "ice", "lightning", "holy", "blood",
          "evocation", "ender", "nature", "eldritch")
assets = root / "src/main/resources/assets/school_equipment_complements"
for school in native:
    assert (assets / f"blockstates/{school}_runestone.json").is_file(), school
    assert (assets / f"models/item/{school}_runestone.json").is_file(), school
    for charge in range(3):
        assert (assets / f"models/block/{school}_runestone_{charge}.json").is_file(), (school, charge)
assert (assets / "blockstates/addon_runestone.json").is_file()
assert (assets / "models/block/addon_runestone.json").is_file()
assert (assets / "models/item/addon_runestone.json").is_file()
addon_model = json.loads((assets / "models/block/addon_runestone.json").read_text())
assert any(face.get("tintindex") == 0
           for element in addon_model["elements"]
           for face in element.get("faces", {}).values()), "No school-colored stone inlay"
item_src = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/AddonRunestoneItem.java").read_text()
visual_src = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayVisualClient.java").read_text()
assert "BlockEntityTag" in item_src and "boundSchool" in item_src
assert "registerAddonRunestoneColors" in visual_src
assert "registerAddonRunestoneItemColors" in visual_src
src = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/AddonRunestoneBlock.java").read_text()
entity = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/AddonRunestoneBlockEntity.java").read_text()
assert "SchoolFeatureRegistry.find(school)" in src
assert "void animateTick(BlockState state, Level level, BlockPos pos" in src
assert "stone.schoolId() == null" in src
assert "ParticleTypes.ENCHANT" in src
assert "SchoolFeatureRegistry.legacyIndex(school).isEmpty()" in src
assert "irons_spellbooks" in src and "blank_rune" in src
assert "SchoolId" in entity and "getUpdateTag" in entity
drops = json.loads((root / "src/main/resources/data/school_equipment_complements/loot_tables/blocks/addon_runestone.json").read_text())
assert "minecraft:copy_nbt" in json.dumps(drops)
assert "BlockEntityTag.SchoolId" in json.dumps(drops)
print(f"Locked modpack: {len(mods)} archival entries, "
      f"{by_category['iron-addon']} categorized Iron addons.")
print("Native nine runestones: nine blockstates, 27 charge models and nine item models checked.")
print("Addon stone: registry-validated school identity, real Blank Rune payment and NBT-preserving drops.")
print("Warning: manifest counts are JAR RECORDS, not verified unique magic schools.")
if props["forge_version"] != lock["forge"] or props["ironSpellsVersion"] != lock["iron"]:
    print("BUILD PROFILE DELTA: Gradle defaults "
          f"Forge {props['forge_version']}, Iron {props['ironSpellsVersion']}; "
          f"locked pack Forge {lock['forge']}, Iron {lock['iron']}. "
          "Exact-pack runtime acceptance is still REQUIRED.")
print("PASS: static rune/pack identity audit (not client/runtime compatibility).")
