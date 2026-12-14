"""Validate recovered Gateway assets and reviewed Forgotten Realm prototype extensions.

Original recovered resources remain hash-pinned. The nine biome JSON files may
contain ONLY the explicitly enumerated feature-list additions relative to the
Gateway 13 parent commit; all other fields must match the preserved original.
"""
from pathlib import Path
import hashlib
import json
import subprocess

ROOT = Path(__file__).resolve().parents[1]
BASELINE = "ecaeecfdffa58e0bd112ac14ec95db099f625c45"
PREFIX = "school_equipment_complements:"
ADDED = {
    "pyromancer_highlands": ("ember_spire", "scorched_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "frozen_dominion": ("frozen_crystal_spire", "frostglass_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "storm_peaks": ("storm_conductor", "stormrock_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "radiant_lands": ("radiant_obelisk", "sunlit_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "crimson_expanse": ("crimson_monolith", "crimson_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "arcane_plains": ("arcane_amethyst_spire", "amethyst_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_chapel", "forgotten_academy_settlement", "forgotten_school_sanctuary",),
    "astral_frontier": ("astral_column", "astral_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "verdant_wilds": ("verdant_lantern_column", "verdant_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
    "forbidden_wastes": ("forbidden_obelisk", "forbidden_ground", "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", "forgotten_school_sanctuary",),
}

# Reviewed replacements of ordinary Overworld tree features. Each removed
# feature remains pinned against the original Gateway 13 biome provenance.
REPLACED_VANILLA = {
    "frozen_dominion": "minecraft:trees_taiga",
    "storm_peaks": "minecraft:trees_windswept_hills",
    "radiant_lands": "minecraft:trees_plains",
    "crimson_expanse": "minecraft:dark_forest_vegetation",
    "arcane_plains": "minecraft:trees_plains",
    "astral_frontier": "minecraft:dark_forest_vegetation",
    "verdant_wilds": "minecraft:trees_flower_forest",
    "forbidden_wastes": "minecraft:trees_swamp",
}

def main():
    resources = ROOT / "src/main/resources"
    provenance = json.loads((ROOT / "docs/gateway/recovered-assets-12.8.1.json").read_text(encoding="utf8"))
    for name, expected in provenance["files"].items():
        path = resources / name
        actual = hashlib.sha256(path.read_bytes()).hexdigest()
        if actual == expected:
            continue
        if not name.startswith("data/school_equipment_complements/worldgen/biome/"):
            raise ValueError("Recovered resource changed without provenance review: " + name)
        biome_id = path.stem
        if biome_id not in ADDED:
            raise ValueError("Unreviewed biome modification: " + name)
        try:
            baseline_bytes = subprocess.check_output(
                ["git", "show", f"{BASELINE}:src/main/resources/{name}"],
                cwd=ROOT,
            )
        except subprocess.CalledProcessError as exc:
            raise ValueError("Cannot verify original Gateway 13 biome provenance: " + name) from exc
        if hashlib.sha256(baseline_bytes).hexdigest() != expected:
            raise ValueError("Gateway 13 baseline does not match original resource hash: " + name)
        baseline = json.loads(baseline_bytes)
        modified = json.loads(path.read_text(encoding="utf8"))
        additions = [PREFIX + feature for feature in ADDED[biome_id]]
        if len(modified["features"]) != 11 or len(baseline["features"]) != 11:
            raise ValueError("Unexpected biome generation steps: " + name)
        old_vegetation = baseline["features"][9]
        removed = REPLACED_VANILLA.get(biome_id)
        if removed is not None and old_vegetation.count(removed) != 1:
            raise ValueError("Missing expected original tree feature: " + name)
        expected_vegetation = [entry for entry in old_vegetation if entry != removed] + additions
        if modified["features"][9] != expected_vegetation:
            raise ValueError("Unapproved or missing prototype additions: " + name)
        modified["features"][9] = baseline["features"][9]
        if modified != baseline:
            raise ValueError("Prototype changed original biome fields: " + name)

    namespace = resources / "data/school_equipment_complements"
    expected_ids = set(ADDED)
    biomes = list((namespace / "worldgen/biome").glob("*.json"))
    if {p.stem for p in biomes} != expected_ids:
        raise ValueError("Nine recovered biome identities changed")
    for path in biomes:
        biome = json.loads(path.read_text(encoding="utf8"))
        if not isinstance(biome.get("carvers"), dict) or not isinstance(biome["carvers"].get("air"), list):
            raise ValueError("1.20.1 biome carvers must be an object with air: " + path.name)
        if any("minecraft:trees_dark_forest" in step for step in biome["features"]):
            raise ValueError("Invalid 1.20.1 tree feature: " + path.name)
    realm = json.loads((namespace / "dimension/forgotten_realm.json").read_text())
    if {entry["biome"].split(":")[1] for entry in realm["generator"]["biome_source"]["biomes"]} != expected_ids:
        raise ValueError("Realm biome source does not include all nine biomes")
    print(f"Gateway resources valid: {len(biomes)} biomes and {len(provenance['files'])} preserved recovered resources, with nine approved prototype additions.")

if __name__ == "__main__":
    main()
