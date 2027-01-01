"""Verify original Gateway resources and explicitly reviewed biome and Convergence visual extensions.

The Gateway 12.8.1 recovered assets remain SHA-pinned. For the nine biomes
that intentionally acquire the new native marker and ground patch, validate
against a captured JSON baseline from the merged Gateway17 main (not against
a mutable Git branch or a shallow-clone git show).
"""
from pathlib import Path
import hashlib
import json

ROOT = Path(__file__).resolve().parents[1]
PREFIX = "school_equipment_complements:"
BIOME_FEATURES = {
    "arcane_plains": ("arcane_amethyst_spire", "amethyst_ground"),
    "astral_frontier": ("astral_column", "astral_ground"),
    "crimson_expanse": ("crimson_monolith", "crimson_ground"),
    "forbidden_wastes": ("forbidden_obelisk", "forbidden_ground"),
    "frozen_dominion": ("frozen_crystal_spire", "frostglass_ground"),
    "pyromancer_highlands": ("ember_spire", "scorched_ground"),
    "radiant_lands": ("radiant_obelisk", "sunlit_ground"),
    "storm_peaks": ("storm_conductor", "stormrock_ground"),
    "verdant_wilds": ("verdant_lantern_column", "verdant_ground"),
}

def main():
    resources = ROOT / "src/main/resources"
    original = json.loads((ROOT / "tools/fixtures/gateway_original_biomes.json").read_text("utf8"))
    if original["baseline_commit"] != "648521763d433e1753fd003277243608ac4940ed":
        raise ValueError("Unreviewed original Gateway biome fixture")
    originals = original["biomes"]
    if set(originals) != set(BIOME_FEATURES):
        raise ValueError("Original Gateway biome set changed")
    provenance = json.loads((ROOT / "docs/gateway/recovered-assets-12.8.1.json").read_text("utf8"))
    visual_review = json.loads((ROOT / "docs/gateway/convergence-visuals-2027-01-01.json").read_text("utf8"))
    for name, expected_hash in visual_review["generated"].items():
        if hashlib.sha256((resources / name).read_bytes()).hexdigest() != expected_hash:
            raise ValueError("Unreviewed Convergence texture change: " + name)
    for name, expected_hash in provenance["files"].items():
        actual_path = resources / name
        if not actual_path.is_file():
            raise ValueError("Recovered Gateway resource missing: " + name)
        actual_hash = hashlib.sha256(actual_path.read_bytes()).hexdigest()
        if actual_hash == expected_hash:
            continue
        reviewed = visual_review["overrides"].get(name)
        if reviewed is not None:
            if reviewed["original_sha256"] != expected_hash or reviewed["updated_sha256"] != actual_hash:
                raise ValueError("Convergence model provenance mismatch: " + name)
            continue
        prefix = "data/school_equipment_complements/worldgen/biome/"
        if not name.startswith(prefix) or actual_path.stem not in BIOME_FEATURES:
            raise ValueError("Recovered resource changed without provenance review: " + name)
        biome = actual_path.stem
        old = originals[biome]
        updated = json.loads(actual_path.read_text("utf8"))
        if len(old["features"]) != 11 or len(updated["features"]) != 11:
            raise ValueError("Unexpected worldgen step count for " + biome)
        additions = [PREFIX + n for n in (*BIOME_FEATURES[biome], "forgotten_ruin", "forgotten_crystal_cluster", "forgotten_tree", *(("forgotten_chapel", "forgotten_academy_settlement") if biome == "arcane_plains" else ()), "forgotten_school_sanctuary")]
        if updated["features"][9] != old["features"][9] + additions:
            raise ValueError("Unapproved biome feature modification: " + biome)
        updated["features"][9] = old["features"][9]
        if updated != old:
            raise ValueError("Unapproved change to original biome data: " + biome)

    namespace = resources / "data/school_equipment_complements"
    biomes = list((namespace / "worldgen/biome").glob("*.json"))
    if {p.stem for p in biomes} != set(BIOME_FEATURES):
        raise ValueError("Nine biome identities changed")
    for path in biomes:
        data = json.loads(path.read_text("utf8"))
        if not isinstance(data.get("carvers"), dict) or not isinstance(data["carvers"].get("air"), list):
            raise ValueError("Invalid Minecraft 1.20.1 air carvers in " + path.name)
        if any("minecraft:trees_dark_forest" in step for step in data["features"]):
            raise ValueError("Invalid Minecraft 1.20.1 forest tree feature in " + path.name)
    realm = json.loads((namespace / "dimension/forgotten_realm.json").read_text("utf8"))
    ids = {entry["biome"].split(":")[1] for entry in realm["generator"]["biome_source"]["biomes"]}
    if ids != set(BIOME_FEATURES):
        raise ValueError("Realm biome source changed")
    print(f"Gateway checked: {len(biomes)} reviewed biomes, {len(provenance['files'])} hash-pinned assets.")

if __name__ == "__main__":
    main()
