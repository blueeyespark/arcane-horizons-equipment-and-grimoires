#!/usr/bin/env python3
"""Creative inventory contract: floor-only glyph is NOT an extra drawing item.

Keep the old registry ID for save compatibility. The only creative items for
drawing are the actual Arcane Chalk tiers and Ritual Brush.
"""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
tab = (root / "src/main/java/com/blueeyespark/schoolequipment/registry/ModCreativeTabs.java").read_text(encoding="utf-8")
registry = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayRunestones.java").read_text(encoding="utf-8")
assert 'ITEMS.register("arcane_glyph"' in registry, "Existing worlds still need the internal floor-glyph ID"
assert '"arcane_glyph", "arcane_chalk"' in tab, "Internal floor marker leaked into creative items"
assert '.contains(item.getId().getPath())' in tab, "Creative exclusion filter is missing"
assert 'GatewayRunestones.ARCANE_CHALK.get()' in tab
assert 'GatewayRunestones.ARCANE_BRUSH.get()' in tab
assert 'forEach(item -> output.accept(item.get()))' in tab, "Gameplay items no longer exposed"
for name in ("arcane_chalk", "infused_chalk", "ancient_chalk", "arcane_brush"):
    assert f'ITEMS.register("{name}"' in registry, name
print("PASS: internal floor glyph remains save-compatible but is hidden from the creative items tab.")
