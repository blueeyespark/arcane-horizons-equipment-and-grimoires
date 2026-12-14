#!/usr/bin/env python3
"""Validate Forgotten Realm school-surface identity; not a client render test."""
import json
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]/"src/main/resources/data/school_equipment_complements/worldgen"
SCHOOL_PALETTES={
    "pyromancer_highlands":("scorched_ground","minecraft:blackstone"),
    "frozen_dominion":("frostglass_ground","minecraft:packed_ice"),
    "storm_peaks":("stormrock_ground","minecraft:tuff"),
    "radiant_lands":("sunlit_ground","minecraft:calcite"),
    "crimson_expanse":("crimson_ground","minecraft:crimson_nylium"),
    "arcane_plains":("amethyst_ground","minecraft:amethyst_block"),
    "astral_frontier":("astral_ground","minecraft:end_stone"),
    "verdant_wilds":("verdant_ground","minecraft:moss_block"),
    "forbidden_wastes":("forbidden_ground","minecraft:sculk")
}
for biome,(name,block) in SCHOOL_PALETTES.items():
    biome_data=json.loads((ROOT/"biome"/(biome+".json")).read_text())
    ref="school_equipment_complements:"+name
    assert biome_data["features"][9].count(ref)==1,(biome,ref)
    configured=json.loads((ROOT/"configured_feature"/(name+".json")).read_text())
    placed=json.loads((ROOT/"placed_feature"/(name+".json")).read_text())
    assert configured["type"]=="minecraft:disk",name
    config=configured["config"]
    assert config["state_provider"]["fallback"]["state"]["Name"]==block,name
    assert config["half_height"]<=1,name
    assert config["radius"]["value"]["max_inclusive"]<=6,name
    assert placed["feature"]==ref,name
    assert placed["placement"][-1]["type"]=="minecraft:biome",name
    assert any(p["type"]=="minecraft:heightmap" for p in placed["placement"]),name
print("Nine school-specific surface patch resources checked (runtime visualization pending).")
