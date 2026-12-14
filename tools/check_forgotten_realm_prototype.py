#!/usr/bin/env python3
"""Static checks for Forgotten Realm prototype JSON. This is NOT a Forge runtime codec test."""
from __future__ import annotations
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/data/school_equipment_complements/worldgen"
NAMESPACE = "school_equipment_complements"
BIOMES = (
    "pyromancer_highlands", "frozen_dominion", "storm_peaks",
    "radiant_lands", "crimson_expanse", "arcane_plains",
    "astral_frontier", "verdant_wilds", "forbidden_wastes",
)
REQUIRED = {
    "pyromancer_highlands": ("ember_spire", "scorched_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "frozen_dominion": ("frozen_crystal_spire", "frostglass_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "storm_peaks": ("storm_conductor", "stormrock_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "radiant_lands": ("radiant_obelisk", "sunlit_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "crimson_expanse": ("crimson_monolith", "crimson_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "arcane_plains": ("arcane_amethyst_spire", "amethyst_ground", "forgotten_ruin", "forgotten_chapel", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_academy_settlement", "forgotten_school_sanctuary",),
    "astral_frontier": ("astral_column", "astral_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "verdant_wilds": ("verdant_lantern_column", "verdant_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "forbidden_wastes": ("forbidden_obelisk", "forbidden_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
}

def read(path: Path) -> dict:
    if not path.is_file():
        raise ValueError(f"Missing {path}")
    return json.loads(path.read_text(encoding="utf-8"))

def check() -> None:
    for biome in BIOMES:
        data = read(ROOT / "biome" / f"{biome}.json")
        features = data["features"]
        assert len(features) == 11, (biome, "bad generation step count")
        if any(name.startswith("minecraft:trees_") or name == "minecraft:dark_forest_vegetation"
               for name in features[9]):
            raise AssertionError((biome, "vanilla tree feature remains"))
        for feature in REQUIRED[biome]:
            ref = f"{NAMESPACE}:{feature}"
            assert ref in features[9], (biome, "missing placed feature", ref)
            configured = read(ROOT / "configured_feature" / f"{feature}.json")
            placed = read(ROOT / "placed_feature" / f"{feature}.json")
            assert placed["feature"] == ref, feature
            assert configured["type"] in {"minecraft:block_column", "minecraft:disk", "school_equipment_complements:forgotten_ruin", "school_equipment_complements:forgotten_crystal_cluster", "school_equipment_complements:forgotten_tree", "school_equipment_complements:forgotten_chapel", "school_equipment_complements:forgotten_academy_settlement", "school_equipment_complements:forgotten_school_sanctuary"}, feature
            assert "config" in configured, feature
            if configured["type"] in {"school_equipment_complements:forgotten_ruin", "school_equipment_complements:forgotten_crystal_cluster", "school_equipment_complements:forgotten_tree", "school_equipment_complements:forgotten_chapel", "school_equipment_complements:forgotten_academy_settlement", "school_equipment_complements:forgotten_school_sanctuary"}:
                assert configured["config"] == {}, feature
            elif configured["type"] == "minecraft:block_column":
                assert configured["config"]["layers"], feature
            else:
                assert "state_provider" in configured["config"], feature
                assert "target" in configured["config"], feature
    print("Static Forgotten Realm JSON/reference checks passed; Forge runtime still required.")

if __name__ == "__main__":
    check()
