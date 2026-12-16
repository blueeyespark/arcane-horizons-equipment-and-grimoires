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
print("Chapel worldgen and missing ritual source contract passed (live generation pending).")
