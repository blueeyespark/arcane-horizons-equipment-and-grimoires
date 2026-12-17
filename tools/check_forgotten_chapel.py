#!/usr/bin/env python3
"""Validate chapel registration/layout wiring and intentional chalk repair clue."""
import json
from pathlib import Path

root=Path(__file__).resolve().parents[1]
ns="school_equipment_complements"
data=root/"src/main/resources/data"/ns
feature=(root/"src/main/java/com/blueeyespark/schoolequipment/gateway/ForgottenChapelFeature.java").read_text()
registry=(root/"src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayRunestones.java").read_text()
configured=json.loads((data/"worldgen/configured_feature/forgotten_chapel.json").read_text())
placed=json.loads((data/"worldgen/placed_feature/forgotten_chapel.json").read_text())
biome=json.loads((data/"worldgen/biome/arcane_plains.json").read_text())
assert "FORGOTTEN_CHAPEL = FEATURES.register" in registry
assert configured == {"type":ns+":forgotten_chapel","config":{}}
assert placed["feature"]==ns+":forgotten_chapel"
assert any(x["type"]=="minecraft:biome" for x in placed["placement"])
assert placed["placement"][0]["type"]=="minecraft:rarity_filter"
assert biome["features"][9].count(ns+":forgotten_chapel")==1
assert '"arcane_plains".equals(biome)' in feature
assert "ChalkMarkBlock.SCHOOL, 5" in feature
assert "int[][] glyphPositions = {{0, -2, 0}, {2, 0, 1}, {0, 2, 2}, {-2, 0, 3}}" in feature
assert "ChalkStroke.LINE" in feature
assert "missing" in feature.lower()
assert "level.getBlockState(groundPos)" in feature
assert "level.getMaxBuildHeight()" in feature
# The enlarged Chapel is still optional and non-destructive on tight
# terrain. Its paired detached houses must be built together with a full
# terrain preflight, not by bulldozing the surrounding modpack.
scholar = (root/"src/main/java/com/blueeyespark/schoolequipment/gateway/ForgottenChapelScholarHouses.java").read_text()
crypt = (root/"src/main/java/com/blueeyespark/schoolequipment/gateway/ForgottenChapelCrypt.java").read_text()
wings = (root/"src/main/java/com/blueeyespark/schoolequipment/gateway/ForgottenChapelLibraryWings.java").read_text()
assert "ForgottenChapelScholarHouses.build(level, origin)" in feature
assert "ForgottenChapelLibraryWings.build(level, origin)" in feature
assert "ForgottenChapelCrypt.generate(level, origin)" in feature
assert "SanctuaryTrialVault.safeNaturalTerrain" in scholar
assert "level.getBlockEntity(floor) != null" in scholar
assert "if (!safe(level," in scholar
assert '"blood", "evocation"' in scholar
assert "Items.BLAZE_POWDER" in scholar and "Items.ENDER_PEARL" in scholar
assert "ForgottenAcademyEncounter.placeArchiveGuardian" in crypt
lower=(root/"src/main/java/com/blueeyespark/schoolequipment/gateway/ForgottenChapelLowerArchive.java").read_text()
assert "ForgottenChapelLowerArchive.build(level, origin)" in feature
assert "SanctuaryTrialVault.safeNaturalTerrain" in lower
assert "level.getBlockEntity(pos) != null" in lower
assert "getWorldBorder().isWithinBounds(pos)" in lower
assert "level.hasChunkAt(pos)" in lower
assert "Blocks.SPRUCE_TRAPDOOR" in lower
assert "Blocks.SPAWNER" in lower and 'minecraft:zombie' in lower
assert "ForgottenAcademyJournals.buriedJournal()" in lower
assert "SanctuaryTrialVault.safeNaturalTerrain" in crypt
assert "getFluidState().isEmpty()" in wings
assert "Blocks.AMETHYST_BLOCK" in feature
assert "GatewayRunestones.ARCANE_CHALK.get()" in feature
assert "GatewayRunestones.ARCANE_BRUSH.get()" in feature
assert "ForgottenAcademyJournals.chapelRitualGuide()" in feature
print("Chapel worldgen and missing ritual source contract passed (live generation pending).")
