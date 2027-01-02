#!/usr/bin/env python3
"""Verify isolated vanilla worldgen columns, biome links and rarity bounds."""
import json
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/data/school_equipment_complements/worldgen"
MARKERS = {
    "arcane_plains": "arcane_amethyst_spire",
    "astral_frontier": "astral_column",
    "crimson_expanse": "crimson_monolith",
    "forbidden_wastes": "forbidden_obelisk",
    "frozen_dominion": "frozen_crystal_spire",
    "pyromancer_highlands": "ember_spire",
    "radiant_lands": "radiant_obelisk",
    "storm_peaks": "storm_conductor",
    "verdant_wilds": "verdant_lantern_column",
}
for biome, name in MARKERS.items():
    ref = f"school_equipment_complements:{name}"
    biome_data = json.loads((ROOT / "biome" / f"{biome}.json").read_text())
    assert biome_data["features"][9].count(ref) == 1, (biome, ref)
    cfg = json.loads((ROOT / "configured_feature" / f"{name}.json").read_text())
    place = json.loads((ROOT / "placed_feature" / f"{name}.json").read_text())
    assert cfg["type"] == "minecraft:block_column", name
    assert cfg["config"]["direction"] == "up", name
    assert len(cfg["config"]["layers"]) == 1, name
    assert cfg["config"]["layers"][0]["height"]["value"]["max_inclusive"] <= 9, name
    assert place["feature"] == ref, name
    assert place["placement"][-1]["type"] == "minecraft:biome", name
    assert any(x["type"] == "minecraft:rarity_filter" and x["chance"] >= 3 for x in place["placement"]), name
    assert any(x["type"] == "minecraft:heightmap" for x in place["placement"]), name
print("Nine themed biome landmarks checked. In-game appearance and actual placement remain unverified.")
