# Shared compatibility delivery audit â€” November 24, 2026

**Not every earlier compatibility repair is self-contained in the current Arcane Horizons jar.** Current product delivery is listed below; remaining earlier repairs carried by addon archives are listed separately.

Inspected all **2,214 active top-level jar copies**, **557 distinct archive hashes**, and **554 declared mod IDs** across the six mirrors, Magic Test and Yay. This is an archive/delivery audit, not a new gameplay test. Nested dependency metadata is retained; runtime version selection is not certified.

## Installed product

| Profile | Active jars | Product version | Current shared artifact | Addon-side patch copies |
| --- | ---: | --- | --- | ---: |
| magic test | 36 | 5.6.228-dev | Yes | 0 |
| magic play test | 410 | 5.6.228-dev | Yes | 1 |
| magic play test 2 | 407 | 5.6.228-dev | Yes | 1 |
| magic play test 3 | 349 | 5.6.228-dev | Yes | 1 |
| magic play test 4 | 335 | 5.6.228-dev | Yes | 1 |
| magic play test 5 | 273 | 5.6.228-dev | Yes | 0 |
| magic play test 6 | 251 | 5.6.228-dev | Yes | 0 |
| yay | 153 | 5.6.228-dev | Yes | 0 |

## Included in the current product

Both native-family packages contain all **514 non-test production Java sources**, all **12 registered coremod scripts**, and all **19 registered mixin classes**. Each script matches shared source byte-for-byte. The already recorded six-pack parity check allows only the reviewed native-family adapter differences; these are one product with two Iron API packages, not six feature forks.

- `arcane_horizons_traveloptics_compat`: `coremods/arcane_horizons_traveloptics_compat.js`.
- `arcane_horizons_spell_atlas_startup_compat`: `coremods/arcane_horizons_spell_atlas_startup_compat.js`.
- `arcane_horizons_casting_composition`: `coremods/arcane_horizons_casting_composition.js`.
- `arcane_horizons_iron_addon_api`: `coremods/arcane_horizons_iron_addon_api.js`.
- `arcane_horizons_ink_constructor`: `coremods/arcane_horizons_ink_constructor.js`.
- `arcane_horizons_shared_workstation`: `coremods/arcane_horizons_shared_workstation.js`.
- `arcane_horizons_mundo_server`: `coremods/arcane_horizons_mundo_server.js`.
- `arcane_horizons_berezka_worldgen`: `coremods/arcane_horizons_berezka_worldgen.js`.
- `arcane_horizons_fantazia_composition`: `coremods/arcane_horizons_fantazia_composition.js`.
- `arcane_horizons_legacy_forge_addons`: `coremods/arcane_horizons_legacy_forge_addons.js`.
- `arcane_horizons_special_addons`: `coremods/arcane_horizons_special_addons.js`.
- `arcane_horizons_remaining_addons`: `coremods/arcane_horizons_remaining_addons.js`.

The Fantazia code is packaged but its six quarantined copies remain deferred. Packaging is not completed activation or gameplay certification.

## Earlier repairs still carried by addon archives

**1 exact patched archive variants / 4 installed copies** match the earlier backport ledger. Their changed bytes are carried by those addon jars. We have not proved that replacing them with originals and keeping only Arcane Horizons preserves each repair. They therefore cannot be advertised as completed self-contained product integrations.

| Patched addon archive | Profiles | Recorded repair modes |
| --- | --- | --- |
| antimagic-1.0.0.jar | magic play test, magic play test 2, magic play test 3, magic play test 4 | namespace |

## Ownership scan

The earlier custom CGM plugin is no longer embedded in active CGM archives. Original CGM configuration and plugin remain in its original jar; the shared bootstrap and reviewed runtime adaptation belong to Arcane Horizons.

Yay also contains separately declared blueeyespark-authored projects: Mechanical Repair Station, Create AntiSpam and Monolith. They are identified separately from the Master Grimoire product and were not merged or rewritten by this pass. A shared author/package prefix alone is not evidence of an accidental foreign-addon edit.

Magic Test additionally has a repaired Geomancy jar. Its only differing non-directory entry against the same-version pack-1 reference is `data/gtbcs_geomancy_plus/loot_tables/chests/test.json`; no classes differ. Correctness and an equivalent shared resource repair are not established by this comparison.

## Magic Test history

The earlier 203-to-218 comparison preserved every old asset/data path (152 old resource files, 153 current). The sole removed non-test class was `OrbTypeMixin`, which was not registered in the old mixin configuration. Current native orb handling lives in the native registry/definition bridges and active orb hooks. This is historical inventory lineage, not proof that every behavioral change is equivalent.

## Remaining gaps and next work

1. Verify each profile's current shared artifact above. Isolated startup receipts are separate from this read-only delivery audit.
2. Preserve all addon-side repair sources and original hashes. Port them into version/structure-guarded shared hooks where feasible, then test original addon archives with those hooks. Do not merely copy foreign classes into our jar or relabel patched inputs as original support.
3. 13 crash-quarantined copies remain recorded across the six packs. They are deferred work, not completed compatibility.
4. Check addon casting, mastery, absorption, orb application, saved-world behavior and multiplayer independently. Matching archives cannot satisfy these tests.

No profiles, addon jars, configs or saves were changed by this audit. Full inventory, nested metadata, exact repair hashes/changed-entry lists, quarantine and product packaging evidence: `build/shared-compatibility-delivery/ACTIVE_INVENTORY.json` and `AUDIT.json`.

Reproduce with `python tools/audit_shared_compatibility_delivery.py`. The older 497-source/parity result establishes our own product packaging; it must not be read as proof that all historical addon-side patches were absorbed.
