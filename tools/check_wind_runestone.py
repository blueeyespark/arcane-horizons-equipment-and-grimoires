#!/usr/bin/env python3
"""Verify the optional Wind school stone without editing or bundling the addon.

Wind retains its dedicated full-cube model. Other independently audited addon
schools now use native-item adaptive inlays.
"""
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1]
ns = "school_equipment_complements"
resource = root / "src/main/resources"
java = (root/"src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayRunestones.java").read_text()
ritual = (root/"src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayManaRitual.java").read_text()
tab = (root/"src/main/java/com/blueeyespark/schoolequipment/registry/ModCreativeTabs.java").read_text()
manifest = json.loads((root/"modpack/new-magic/pack.lock.json").read_text())
wind = [m for m in manifest["mods"] if any(x.get("modId") == "wind_spellbooks" for x in m.get("mods", []))]
assert len(wind) == 1, "Expected exactly one original Wind addon in the active locked pack"
assert wind[0]["sha256"] == "925189907f1f1a925751bf921685769e75c67d36d5ff46d12e2e774468865f61"
assert 'BLOCKS.register("wind_runestone", () -> new Stone("wind"))' in java
assert 'this.school.equals("wind") ? "wind_spellbooks"' in java
assert 'case "wind" -> 9' in java
school_catalog = (root/"src/main/java/com/blueeyespark/schoolequipment/school/SchoolFeatureRegistry.java").read_text()
assert "VERIFIED_ADDON_IMPLEMENTED" in school_catalog
assert "GENERIC_ADDON_IMPLEMENTED" in school_catalog
assert 'hasChalkGlyph() { return chalk != Coverage.DISCOVERED_NOT_IMPLEMENTED;' in school_catalog
catalog = (root/"src/main/java/com/blueeyespark/schoolequipment/school/AddonRuneCatalog.java").read_text()
assert 'pair("wind_spellbooks:wind", "wind_spellbooks:wind_rune")' in catalog
assert 'AddonRuneCatalog.supports(id)' in school_catalog
assert 'hasRunestone() { return runestone != Coverage.DISCOVERED_NOT_IMPLEMENTED;' in school_catalog

assert "case 9 -> ParticleTypes.CLOUD" in ritual
assert 'ModList.get().isLoaded("wind_spellbooks")' in tab
assert '"wind_runestone")' in tab
assert 'new String[]{"fire", "ice", "lightning", "holy", "evocation", "ender", "blood", "nature", "eldritch"}' in ritual, "Original nine-gate order changed!"
blocks = json.loads((resource/f"assets/{ns}/blockstates/wind_runestone.json").read_text())
assert len(blocks["variants"]) == 3
for charge in range(3):
    assert f"charge={charge}" in blocks["variants"]
    model = json.loads((resource/f"assets/{ns}/models/block/wind_runestone_{charge}.json").read_text())
    assert model["parent"] == "minecraft:block/cube_all", "Wind must match the full-cube runestone family"
    assert model["textures"]["all"] == f"{ns}:block/wind_convergence_{charge}"
    texture = resource / f"assets/{ns}/textures/block/wind_convergence_{charge}.png"
    assert texture.is_file() and texture.read_bytes()[16:24] == bytes.fromhex("0000001000000010")
recipe = json.loads((resource/f"data/{ns}/recipes/wind_runestone.json").read_text())
assert recipe["conditions"] == [{"type":"forge:mod_loaded","modid":"wind_spellbooks"}]
assert recipe["result"]["item"] == f"{ns}:wind_runestone"
loot = json.loads((resource/f"data/{ns}/loot_tables/blocks/wind_runestone.json").read_text())
assert f"{ns}:wind_runestone" in json.dumps(loot)
print("PASS: Wind dedicated runestone verified against locked original provider identity.")
print("NOTE: real casting/JEI/pack client and server tests still required.")

# CI already executes this check; include the new locked-pack identity check.
import runpy
runpy.run_path(str(root / "tools/check_addon_rune_catalog.py"), run_name="__main__")
