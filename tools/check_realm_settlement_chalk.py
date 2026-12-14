#!/usr/bin/env python3
"""Verify academy/sanctuary wiring and safe datapack chalk ritual definitions."""
import json
from pathlib import Path

root=Path(__file__).resolve().parents[1]
ns="school_equipment_complements"
source=root/"src/main/java/com/blueeyespark/schoolequipment"
data=root/"src/main/resources/data"/ns
biome_names=("pyromancer_highlands","frozen_dominion","storm_peaks",
             "radiant_lands","crimson_expanse","arcane_plains",
             "astral_frontier","verdant_wilds","forbidden_wastes")
for name in ("forgotten_school_sanctuary","forgotten_academy_settlement"):
    configured=json.loads((data/f"worldgen/configured_feature/{name}.json").read_text())
    placed=json.loads((data/f"worldgen/placed_feature/{name}.json").read_text())
    assert configured=={"type":f"{ns}:{name}","config":{}},name
    assert placed["feature"]==f"{ns}:{name}"
    assert placed["placement"][-1]["type"]=="minecraft:biome"
    assert placed["placement"][0]["type"]=="minecraft:rarity_filter"
for biome in biome_names:
    details=json.loads((data/f"worldgen/biome/{biome}.json").read_text())
    assert f"{ns}:forgotten_school_sanctuary" in details["features"][9],biome
    assert (f"{ns}:forgotten_academy_settlement" in details["features"][9])==(biome=="arcane_plains")
registry=(source/"gateway/GatewayRunestones.java").read_text()
assert '"forgotten_school_sanctuary"' in registry
assert '"forgotten_academy_settlement"' in registry
outpost=(source/"gateway/ForgottenAcademySettlementFeature.java").read_text()
assert "ChalkMarkBlock.SCHOOL, 7" in outpost
assert "Blocks.BREWING_STAND" in outpost and "Blocks.SMITHING_TABLE" in outpost
assert "Blocks.BOOKSHELF" in outpost and "BedPart.HEAD" in outpost
sanctuary=(source/"gateway/ForgottenSchoolSanctuaryFeature.java").read_text()
for school in ("fire","ice","lightning","holy","blood","evocation","ender","nature","eldritch"):
    assert f'"{school}"' in sanctuary
assert "ForgeRegistries.BLOCKS" in sanctuary
base=data/"arcane_horizons/chalk_rituals"
expected={"convergence_ward":{"center":"evocation","cardinal":["fire","ice","lightning","holy"]},
          "restoration_bloom":{"center":"nature","cardinal":["holy","nature","ice","evocation"]}}
for name,template in expected.items():
    obj=json.loads((base/(name+".json")).read_text())
    assert obj["center"]=="irons_spellbooks:"+template["center"]
    assert [obj["cardinal"][d] for d in ("north","east","south","west")]==[
        "irons_spellbooks:"+s for s in template["cardinal"]]
listen=(source/"gateway/ChalkRitualDefinitions.java").read_text()
assert "SimpleJsonResourceReloadListener" in listen
assert "SchoolFeatureRegistry.legacyIndex" in listen
assert "Keeping safe default" in listen
assert "ChalkRitualDefinitions.INSTANCE" in (source/"ArcaneHorizons.java").read_text()
print("Academy, nine sanctuaries and reloadable chalk ritual definitions validated statically.")
