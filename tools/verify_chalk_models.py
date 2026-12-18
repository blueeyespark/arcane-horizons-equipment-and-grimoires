#!/usr/bin/env python3
"""Static visual contract: glyphs must be original thin tinted floor strokes.

The approved 10.5 runestone artwork is intentionally not touched.
"""
import json
from pathlib import Path

base = Path("src/main/resources/assets/school_equipment_complements")
schools = ("fire", "ice", "lightning", "holy", "blood", "evocation", "ender", "nature", "eldritch")
for school in schools:
    path = base / "models" / "block" / f"chalk_glyph_{school}.json"
    model = json.loads(path.read_text(encoding="utf-8"))
    assert model["textures"]["mark"] == "minecraft:block/white_concrete", path
    assert len(model.get("elements", [])) >= 5, path
    assert model["textures"]["outline"] == "minecraft:block/white_concrete", path
    assert any("tintindex" not in e["faces"]["up"] for e in model["elements"]), path
    assert any(e["faces"]["up"].get("tintindex") == 0 for e in model["elements"]), path
    for part in model["elements"]:
        assert part["to"][1] - part["from"][1] < 0.1, path
        assert part["faces"]["up"].get("tintindex") in (None, 0), path
        assert "runestone" not in str(part).lower(), path
for kind in ("connection", "arc", "circle"):
    model = json.loads((base / "models" / "block" / f"chalk_{kind}.json").read_text(encoding="utf-8"))
    assert model.get("elements"), kind
    assert all(e["faces"]["up"].get("tintindex") in (None, 0) for e in model["elements"]), kind
    assert any("tintindex" not in e["faces"]["up"] for e in model["elements"]), kind
    assert any(e["faces"]["up"].get("tintindex") == 0 for e in model["elements"]), kind
    for e in model["elements"]:
        assert all(0 <= v <= 16 for v in e["from"] + e["to"]), kind
print("PASS: nine original outlined/tinted school glyphs and three matching stroke families; no runestone-face placeholders.")
