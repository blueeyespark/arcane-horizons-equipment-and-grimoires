#!/usr/bin/env python3
"""Static Arcane Chalk validation; does not replace Forge or client tests."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
NS = "school_equipment_complements"
ASSETS = ROOT / "src/main/resources/assets" / NS
DATA = ROOT / "src/main/resources/data" / NS
SCHOOLS = ("fire", "ice", "lightning", "holy", "blood",
           "evocation", "ender", "nature", "eldritch")

def read(path):
    if not path.is_file():
        raise AssertionError(f"Missing: {path}")
    return json.loads(path.read_text(encoding="utf8"))

def check():
    states = read(ASSETS / "blockstates/chalk_mark.json")
    parts = states["multipart"]
    for i, school in enumerate(SCHOOLS):
        model = f"{NS}:block/chalk_glyph_{school}"
        assert any(p["when"] == {"stroke": "glyph", "school": str(i)}
                   and p["apply"]["model"] == model for p in parts), school
        glyph = read(ASSETS / "models/block" / f"chalk_glyph_{school}.json")
        texture = glyph["textures"]["mark"]
        assert texture == f"{NS}:block/{school}_runestone_2", (school, texture)
        assert (ASSETS / "textures/block" / f"{school}_runestone_2.png").is_file(), school
    for face in ("north", "east", "south", "west"):
        assert any(p["when"] == {"stroke": "line", "facing": face}
                   and p["apply"]["model"] == f"{NS}:block/chalk_connection"
                   for p in parts), face
    assert len(parts) == 13, "Exactly 9 glyph variants and 4 line orientations"
    assert read(ASSETS / "models/block/chalk_connection.json")["elements"]
    for item in ("arcane_chalk", "infused_chalk", "ancient_chalk"):
        assert read(ASSETS / "models/item" / f"{item}.json")["parent"] == "minecraft:item/generated"
        recipe = read(DATA / "recipes" / f"{item}.json")
        assert recipe["result"]["item"] == f"{NS}:{item}"
    assert read(DATA / "loot_tables/blocks/chalk_mark.json")["pools"] == []
    lang = read(ASSETS / "lang/en_us.json")
    for item in ("arcane_chalk", "infused_chalk", "ancient_chalk"):
        assert f"item.{NS}.{item}" in lang
    print("Arcane Chalk static asset/recipe checks passed; Forge and client tests still required.")

if __name__ == "__main__":
    check()
