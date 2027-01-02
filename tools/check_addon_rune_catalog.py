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
assert len(pairs) == len(set(p[0] for p in pairs)) == len(set(p[1] for p in pairs)) == 27
assert set(pairs) == {(p["school"], p["rune"]) for p in audit["profiles"]}
for p in audit["profiles"]:
    assert archives[p["archive"]] == p["sha256"], p
    if "rune_archive" in p:
        assert archives[p["rune_archive"]] == p["rune_archive_sha256"], p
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
visual = (java / "school/RuneVisualCatalog.java").read_text()
assert 'tag("irons_spellbooks:inscribed_rune")' in visual
assert 'botania:' not in visual and 'stones:' not in visual and 'isProviderRuneGroup' not in visual
for renderer in ("AdaptiveRuneFaceRenderer.java", "AddonChalkRuneRenderer.java"):
    source = (java / "gateway" / renderer).read_text()
    assert "renderStatic" not in source and "NativeRuneGlyphs.draw" in source
stencils = (java / "gateway/NativeRuneGlyphs.java").read_text()
assert "finality_rune_glyph" in stencils and "PURE.equals(id)" in stencils
stencil_ids = set(re.findall(r'entry\("([^"]+)",', stencils))
assert {r for _, r in pairs} - {"pure_spellbook_and_things:pure_rune"} <= stencil_ids
assert "standardFrame" in stencils
assert 'BLANK.equals(id)' in visual
assert "RuneVisualCatalog.isRune(held)" in (java / "gateway/AddonRunestoneBlock.java").read_text()
assert "RuneVisualCatalog" not in attune
assert 'literal("runes")' in cmd and 'literal("audit")' in cmd
full = json.loads((root / "modpack/new-magic/full-archive-rune-audit.json").read_text())
assert full["locked_count"] == len(lock)
assert len(full["archives"]) == len(lock)
assert {r["archive"]:r["sha256"] for r in full["archives"]} == archives
assert sum(full["summary"].values()) == len(lock)
assert full["summary"]["inspected"] == audit["audited_archive_count"]
assert full["summary"]["hash_mismatch"] == full["summary"]["unreadable"] == 0
print("PASS: full lock census records scanned and unavailable archives without claiming missing matches.")
print("PASS: 27 audited addon profiles; exact native rune priority, absence guards, gallery and unchanged convergence layout.")
