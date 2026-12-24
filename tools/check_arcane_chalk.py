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
        # New original chalk-only marks intentionally no longer display an
        # entire stone runestone face: keep approval of the *real* runestone
        # texture independent from the floor inscription model.
        assert texture == "minecraft:block/white_concrete", (school, texture)
        assert len(glyph["elements"]) >= 5, school
        assert any(element["faces"]["up"].get("tintindex") == 0
                   for element in glyph["elements"]), school
        assert any("tintindex" not in element["faces"]["up"]
                   for element in glyph["elements"]), school
        assert (ASSETS / "textures/block" / f"{school}_runestone_2.png").is_file(), school
    for face in ("north", "east", "south", "west"):
        assert any(p["when"] == {"stroke": "line", "facing": face}
                   and p["apply"]["model"] == f"{NS}:block/chalk_connection"
                   for p in parts), face
    for face in ("north", "east", "south", "west"):
        assert any(p["when"] == {"stroke": "arc", "facing": face}
                   and p["apply"]["model"] == f"{NS}:block/chalk_arc"
                   for p in parts), face
    assert any(p["when"] == {"stroke": "circle"}
               and p["apply"]["model"] == f"{NS}:block/chalk_circle" for p in parts)
    assert len(parts) == 18, "Expected 9 glyphs, 4 lines, 4 arcs, 1 circle"
    for model in ("chalk_arc", "chalk_circle"):
        assert len(read(ASSETS / "models/block" / f"{model}.json")["elements"]) >= 5
    assert read(ASSETS / "models/block/chalk_connection.json")["elements"]
    addon = read(ASSETS / "models/block/school_chalk_inscription.json")
    assert addon["textures"]["ink"] == "minecraft:block/white_concrete"
    assert len(addon["elements"]) >= 12, "Addon chalk must no longer render a full-tile rectangle"
    assert any(e["faces"]["up"].get("tintindex") == 0 for e in addon["elements"])
    assert any("tintindex" not in e["faces"]["up"] for e in addon["elements"])
    assert not any(e["from"][0] == 0 and e["to"][0] == 16
                   and e["from"][2] == 0 and e["to"][2] == 16
                   for e in addon["elements"]), "No opaque full-floor addon mark"
    for item in ("arcane_chalk", "infused_chalk", "ancient_chalk"):
        held = read(ASSETS / "models/item" / f"{item}.json")
        assert held["parent"] == "minecraft:block/block", item
        assert len(held["elements"]) >= 8, item
        assert any(any(face.get("tintindex") == 0
                           for face in element["faces"].values())
                       for element in held["elements"]), item
        assert held["textures"]["ink"] == "minecraft:block/white_concrete", item

        assert "firstperson_righthand" in held["display"], item
        assert "thirdperson_righthand" in held["display"], item
        assert "gui" in held["display"] and "ground" in held["display"], item
        assert all(all(0 <= v <= 16 for v in element["from"] + element["to"])
                   for element in held["elements"]), item
        recipe = read(DATA / "recipes" / f"{item}.json")
        assert recipe["result"]["item"] == f"{NS}:{item}"
    brush = read(ASSETS / "models/item/arcane_brush.json")
    assert brush["parent"] == "minecraft:block/block"
    assert len(brush["elements"]) >= 8
    assert "firstperson_righthand" in brush["display"]
    assert "thirdperson_righthand" in brush["display"]
    recipe = read(DATA / "recipes/arcane_brush.json")
    assert recipe["result"]["item"] == f"{NS}:arcane_brush"
    assert "item." + NS + ".arcane_brush" in read(ASSETS / "lang/en_us.json")
    visual = (ROOT / "src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayVisualClient.java").read_text()
    assert "RegisterColorHandlersEvent.Item" in visual
    assert "GatewayRunestones.INFUSED_CHALK.get()" in visual
    assert "GatewayRunestones.ANCIENT_CHALK.get()" in visual
    assert "chalkSchoolColor" in visual
    assert "registerAddonChalkColors" in visual
    assert "SchoolChalkInscriptionBlockEntity mark" in visual

    registry = (ROOT / "src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayRunestones.java").read_text()
    assert 'ITEMS.register("arcane_brush", ArcaneBrushItem::new)' in registry
    brush_source = (ROOT / "src/main/java/com/blueeyespark/schoolequipment/gateway/ArcaneBrushItem.java").read_text()
    assert "mayInteract" in brush_source and "mayUseItemAt" in brush_source
    assert "removeBlock(pos, false)" in brush_source
    assert read(DATA / "loot_tables/blocks/chalk_mark.json")["pools"] == []
    lang = read(ASSETS / "lang/en_us.json")
    for item in ("arcane_chalk", "infused_chalk", "ancient_chalk"):
        assert f"item.{NS}.{item}" in lang
    chalk_source = (ROOT / "src/main/java/com/blueeyespark/schoolequipment/gateway/ArcaneChalkItem.java").read_text()
    assert 'MODE_SCHEMA_KEY' in chalk_source and 'stored == 2) return 4' in chalk_source
    # Transaction safety: unsuccessful or identical writes never spend tools.
    # Static invariant only; Forge/claims/gameplay tests must also confirm.
    assert 'selected.equals(existing.schoolId())' in chalk_source
    assert 'if (!level.setBlock(target,' in chalk_source
    assert 'if (!level.setBlock(target, mark, 3)) return InteractionResult.FAIL;' in chalk_source
    assert 'if (!level.removeBlock(target, false)) return InteractionResult.FAIL;' in chalk_source
    assert 'if (!level.removeBlock(pos, false)) return InteractionResult.FAIL;' in brush_source
    print("Arcane Chalk original thin tinted glyph/line/arc/circle and V1 eraser migration checks passed; client tests still required.")

if __name__ == "__main__":
    check()
