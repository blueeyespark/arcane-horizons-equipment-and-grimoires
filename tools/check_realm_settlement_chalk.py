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
assert "ForgottenAcademyCatacombs.generate(world, center)" in outpost
catacombs=(source/"gateway/ForgottenAcademyCatacombs.java").read_text()
assert "Blocks.CHEST" in catacombs and "Blocks.DEEPSLATE_BRICK_STAIRS" in catacombs
assert "getFluidState().isEmpty()" in catacombs and "ChestBlockEntity" in catacombs
sanctuary=(source/"gateway/ForgottenSchoolSanctuaryFeature.java").read_text()
for school in ("fire","ice","lightning","holy","blood","evocation","ender","nature","eldritch"):
    assert f'"{school}"' in sanctuary
assert "ForgeRegistries.BLOCKS" in sanctuary
trial=(source/"gateway/ForgottenSanctuaryTrial.java").read_text()
assert "GatewayDimensionTravel.FORGOTTEN_REALM" in trial
assert "SchoolFeatureRegistry.legacyIndex(school)" in trial
assert "Player.PERSISTED_NBT_TAG" in trial
assert "trials.putBoolean(school.toString(), true)" in trial
assert "ForgottenSanctuaryTrial.attempt" in registry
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
# Separate, namespaced addon inscriptions cannot mutate the original 9-state
# chalk_mark save schema. Explicitly verify the world-facing resources exist.
assets=root/"src/main/resources/assets"/ns
addon_state=json.loads((assets/"blockstates/school_chalk_inscription.json").read_text())
assert addon_state["variants"]["native_glyph=false"]["model"]==ns+":block/school_chalk_inscription"
assert addon_state["variants"]["native_glyph=true"]["model"]==ns+":block/addon_chalk_stencil"
assert (assets/"models/block/addon_chalk_stencil.json").exists()
assert (assets/"models/block/school_chalk_inscription.json").exists()
assert json.loads((data/"loot_tables/blocks/school_chalk_inscription.json").read_text())["pools"]==[]
glyph_entity=(source/"gateway/SchoolChalkInscriptionBlockEntity.java").read_text()
glyph_block=(source/"gateway/SchoolChalkInscriptionBlock.java").read_text()
chalk_item=(source/"gateway/ArcaneChalkItem.java").read_text()
assert 'tag.putString("SchoolId", schoolId.toString())' in glyph_entity
assert 'tag.getString("SchoolId")' in glyph_entity
assert "getUpdatePacket()" in glyph_entity
assert "SchoolChalkInscriptionBlockEntity" in glyph_block
assert "SCHOOL_CHALK_INSCRIPTION" in registry and "BLOCK_ENTITIES.register(bus)" in registry
assert "SchoolFeatureRegistry.find(selectedSchoolId(stack))" in chalk_item
assert "SchoolFeatureRegistry.legacyIndex(selected)" in chalk_item
assert "SchoolChalkInscriptionBlockEntity" in chalk_item
# New arrival sanctuary leaves player return-ticket code in GatewayDimensionTravel untouched.
arrival=(source/"gateway/GatewayArrival.java").read_text()
arrival_builder=(source/"gateway/GatewayArrivalSanctuaryBuilder.java").read_text()
assert "GatewayArrivalSanctuaryBuilder.build(realm, center)" in arrival
assert "data.center = center; data.setDirty();" in arrival
assert "GatewayRunestones.GATEWAY_VEIL" in arrival_builder
assert "SchoolFeatureRegistry.legacySchools()" in arrival_builder
assert "ForgeRegistries.BLOCKS" in arrival_builder
assert "return center.offset(0, 1, 2);" in arrival
assert "Blocks.DEEPSLATE_BRICK_STAIRS" in arrival_builder
print("Academy, nine sanctuaries and reloadable chalk ritual definitions validated statically.")
