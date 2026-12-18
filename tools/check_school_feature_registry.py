#!/usr/bin/env python3
"""Static shared school feature registry contract; does not imply addon gameplay acceptance."""
from pathlib import Path
import re

root = Path(__file__).resolve().parents[1] / "src/main/java/com/blueeyespark/schoolequipment"
registry = (root / "school/SchoolFeatureRegistry.java").read_text(encoding="utf8")
chalk = (root / "gateway/ArcaneChalkItem.java").read_text(encoding="utf8")
gateway = (root / "gateway/GatewayRunestones.java").read_text(encoding="utf8")
startup = (root / "ArcaneHorizons.java").read_text(encoding="utf8")

paths = re.search(r'LEGACY_PATHS = List.of\((.*?)\);', registry, re.S)
assert paths, "Missing stable legacy-school declaration"
values = re.findall(r'"([a-z]+)"', paths.group(1))
assert values == ["fire", "ice", "lightning", "holy", "blood",
                  "evocation", "ender", "nature", "eldritch"], values
assert "IronSpellBridge.INSTANCE.schools()" in registry, "No runtime addon-school discovery"
assert "SchoolDescriptor" in registry and "school.id()" in registry
assert "DISCOVERED_NOT_IMPLEMENTED" in registry, "Missing unsupported addon capability state"
assert "SchoolFeatureRegistry.legacySchool" in chalk and "selectedSchoolId" in chalk, "Chalk selection must preserve legacy IDs"
assert "SCHOOLS.length" not in chalk and "private static final String[] SCHOOLS" not in chalk
assert "SchoolFeatureRegistry.legacySchools()" in gateway, "Gateway blocks use a duplicate school list"
assert "SchoolFeatureRegistry.discovered()" in startup, "No server-side coverage census"
assert "new ResourceLocation(\"irons_spellbooks\", path)" in registry
print("School feature catalogue contract checked: nine legacy IDs and honest addon discovery states.")
