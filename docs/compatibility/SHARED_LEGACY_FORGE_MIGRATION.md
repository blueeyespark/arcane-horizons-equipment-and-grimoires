# Retiring addon-side patches

The user's November 20 requirement is explicit: compatibility systems belong in Arcane Horizons, and upstream addon jars should stay original. The earlier seven-profile audit identified 36 active patched addon variants / 49 copies, plus a separate resource-only Geomancy repair in Magic Test. Those are migration inputs, not finished self-contained support.

## First migration group

The new shared `arcane_horizons_legacy_forge_addons.js` implements the previously recorded constructor, config-registration and ResourceLocation adaptations for 27 exact addon variants. It registers 341 reviewed class targets. Each complete class is preflighted before edits; unknown call shapes retain the original supplied node. Repeated application leaves existing generated adapters intact. Optional absent targets do not load addon code.

This compatibility script is registered in our own coremod manifest and packaged identically in the modern and historical Iron adapters. It does not write, replace or add entries to any addon jar. Earlier patched outputs are used only as historical equivalence fixtures.

Both actual Forge script engines passed:

- 341 preserved original class inputs match the recorded repair outputs after canonical method ordering.
- 2,537 bytecode method analyses per engine.
- 341 unsupported-signature controls per engine, with no partial mutation.
- Idempotence and unrelated/absent-target controls.

Exact original archive hashes, class entries, transformations and engine evidence are in `build/shared-legacy-forge/ORIGINAL_INPUTS.json`, `INPUTS.tsv`, `CONTRACTS.json`, and `SCRIPT_CHECKS.json`. Native regression, packaging and original-archive full-pack acceptance remain separate gates.

The 5.6.219-dev candidate passed all six native fixtures (2,084 tests) and Yay's exact core fixture (51 tests), using source fingerprint `780a763833de0b22cf5d889827e71897b9604e6129f80028f22ceee20368765a`. Both native-family packages built successfully. These results do not by themselves authorize retiring installed addon-side patches; see the original-input acceptance receipt for that separate result.

`tools/restore_original_legacy_addons.py` prepares an exact-input isolated trial with the original 27 jars. It allows restoration only after startup, registry capture and native fresh-world setup succeed with the candidate product. It checks the current installed inventory, the frozen probe and all original hashes; it backs up the earlier patched inputs and rolls back on a failed installation. This is restoration of upstream bytes, not generation of another addon patch.

**Installed November 20:** all six mirrors now use 5.6.219-dev. Pack 6's original-input trial reached the main menu, captured registries, and opened native fresh-world setup in 693 seconds. The guarded restoration then replaced all 27 earlier patched copies with the exact preserved original archives. Receipt: `build/shared-legacy-forge/ACCEPTANCE.json`; probe: `build/production-client-probes/pack-6-1795242013494809500`.

The runtime census preserves every previously captured entry: 25,707 items, 115 spells, 10 schools, 17 native spellbooks and 114 catalog-eligible spells. The remaining spell was already excluded in the previous accepted baseline; no registry membership changed. This is not a casting, mastery, orb application, saved-world or multiplayer pass. Existing third-party recipe/advancement/resource warnings remain visible in the probe logs.

## Remaining migration work

The subsequent 5.6.220-dev migration moved five more variants into our shared script and restored nine original copies: Anima, Legendary Spellbooks 0.3.2 hotfix, Spartan Weaponry, Expanded Combat and both Wizardry Require patch layers. See `SHARED_SPECIAL_ADDON_MIGRATION.md` for exact-original equivalence and headless acceptance. Across both groups, 32 of the original 36 active patched variants have migrated; 36 installed copies were restored.

The third migration group in 5.6.221-dev moved CGM's knockback composition, Legendary Spellbooks 0.1.1's monster references and Recolor Tablet's fire-render composition into our own bootstrap/script. All nine original copies were restored; no earlier custom bridge plugin remains inside active CGM jars. Across all three groups, **35 of 36 variants / 45 of 49 copies** have migrated. Exact inputs, guards and acceptance: `SHARED_COMPOSITION_ADDON_MIGRATION.md`.

**AntiMagic's embedded Icarus model isolation remains in four active patched copies.** Magic Test's separate Geomancy test-loot resource edit is also pending migration or retirement. Keep these originals, patched evidence and hashes. AntiMagic model/caller API inspection is recorded under `build/antimagic-model-isolation/`; it is analysis, not a completed restoration.

The 13 deferred quarantined copies remain unfinished compatibility work. Fantazia's partial shared implementation is packaged, but that does not count its six original copies as restored.

Do not report a migration group installed merely because script or native-fixture checks passed. Update the acceptance receipt and active delivery audit only after the exact original jars are restored and verified.
