# Moving the second group into Arcane Horizons

November 23, 2026. The user requested an archive scan and migration without opening another Minecraft client. This group uses exact original-input equivalence checks and headless native regression fixtures; it does not claim a new full-pack client or gameplay pass.

`coremods/arcane_horizons_special_addons.js` is owned and registered by Arcane Horizons. It changes runtime class nodes only; no foreign classes are bundled and no addon archive is generated or rewritten. It recognizes the reviewed original and historical repaired method structures. Unrecognized optional-addon structures remain unchanged.

| Original addon variant | Repair moved into our script | Installed copies to retire |
| --- | --- | ---: |
| Anima 1.0.3 | Preserve the original living-renderer fallback on older Forge | 4 |
| Legendary Spellbooks 0.3.2 hotfix | Use the actual native player-skin renderer method | 1 |
| Wizardry Require 1.1.0 | Native loader/config registration and eight valid empty item-list defaults | 1 |
| Spartan Weaponry 3.2.1 | Synchronize the original config callback | 1 |
| Expanded Combat 3.2.7 | Queue the complete original client setup on the main thread | 2 |

Both actual Forge script engines produced canonical class outputs identical to the historical repaired outputs for all six changed classes. Each engine also passed 79 method analyses, repeated application, unsupported-structure controls and unrelated-class controls. Every extracted original class is reconciled with its preserved source archive; the final original-to-patched archive comparison permits only those six classes to differ. Wizardry's provenance is traced through both earlier patch layers to the real preserved upstream input, not the intermediate backport.

Proof: `build/shared-special-addons/SCRIPT_CHECKS.json`, `ORIGINAL_ARCHIVES.json`, `INPUTS.tsv` and both `ENGINE_PACK*.txt` files. `tools/check_shared_special_addons.py` rechecks the proof without opening a game or writing addon jars.

**Installed November 23:** 5.6.220-dev is installed in all six mirrors, Magic Test and Yay. The guarded restoration backed up and replaced all nine patched copies in this group with their five preserved original archive variants. `build/shared-special-addons/ACCEPTANCE.json` records the actual replacements. The exact shared source passed 2,084 six-lane native tests and 51 Yay core tests. Both packages preserve all 967 earlier non-test compiled class files and 153 assets/data files byte-for-byte; only our registered repair script was added. Installed parity verifies 1,132 identical non-test files, 153 identical resources and zero unexpected family differences. Full installed-pack client/gameplay acceptance for 220 remains pending; no client was opened for this migration.

`tools/restore_original_special_addons.py` requires current native regression and packaged script proofs, checks each affected live inventory, and backs up every prior patched copy before copying the preserved original archive whole. It records static equivalence acceptance explicitly; older client receipts are not relabeled as a current startup pass. `ACCEPTANCE.json` records whether restoration actually occurred.

The subsequent 5.6.221-dev composition migration restored the three additional CGM, Legendary Spellbooks 0.1.1 and Recolor Tablet variants (nine copies); see `SHARED_COMPOSITION_ADDON_MIGRATION.md`. AntiMagic's embedded-model isolation and Magic Test's separate Geomancy resource edit remain unfinished. The 13 deferred quarantined copies remain separate from this migration count.
