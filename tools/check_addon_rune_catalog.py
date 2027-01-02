#!/usr/bin/env python3
"""Cross-check phase-one addon identity evidence against the lock and Java catalog."""
import json, re
from pathlib import Path
root = Path(__file__).resolve().parents[1]
java = root / "src/main/java/com/blueeyespark/schoolequipment"
catalog = (java / "school/AddonRuneCatalog.java").read_text()
audit = json.loads((root / "modpack/new-magic/addon-rune-audit.json").read_text())
lock = json.loads((root / "modpack/new-magic/pack.lock.json").read_text())["mods"]
archives = {m["filename"]: m["sha256"] for m in lock}
pairs = re.findall(r'pair\("([^"]+)", "([^"]+)"\)', catalog)
assert len(pairs) == len(set(p[0] for p in pairs)) == len(set(p[1] for p in pairs)) == 26
assert set(pairs) == {(p["school"], p["rune"]) for p in audit["profiles"]}
for p in audit["profiles"]:
    assert archives[p["archive"]] == p["sha256"], p
    assert not p["school"].startswith("irons_spellbooks:"), p
assert "containsKey(school)" in catalog and "containsKey(rune)" in catalog
attune = (java / "grimoire/SchoolAttunement.java").read_text()
assert attune.index("AddonRuneCatalog.byRune") < attune.index("school.isFocus")
assert "AddonRuneCatalog.bySchool(id).isPresent()" in attune
assert "AddonRuneCatalog.Profile::loaded" in attune
assert "AddonRuneCatalog.supports(id)" in (java / "school/SchoolFeatureRegistry.java").read_text()
assert "AddonRuneCatalog.runeForSchool" in (java / "gateway/AddonChalkRuneRenderer.java").read_text()
cmd = (java / "command/AcademyDevTestCommands.java").read_text()
assert 'literal("addon_runes")' in cmd and 'literal("gallery")' in cmd
assert '41 pedestals (9 + 11 + 20 + 1 Eldritch seal)' in cmd
print("PASS: 26 audited addon profiles; exact native rune priority, absence guards, gallery and unchanged convergence layout.")
