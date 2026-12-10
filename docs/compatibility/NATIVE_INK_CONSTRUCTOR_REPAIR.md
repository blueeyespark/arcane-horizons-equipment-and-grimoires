# Native ink constructor compatibility

November 18, 2026. Shared 5.6.215-dev is installed across all six packs. The original Aether Chronicles and Beyond Legendary jars are restored in packs 3 and 4. Installed status is recorded by the guarded installation and individual restoration records.

Iron 3.15.0 and 3.15.6 provide `InkItem(SpellRarity, Supplier)` but some original addons call the later `InkItem(SpellRarity, Supplier, Item.Properties)` constructor. The shared Forge coremod adds the later signature only when the precise reviewed two-field layout and original constructor body match. It preserves every original method and keeps the supplied properties, rarity and lazy fluid supplier. It does not replace addon jars or substitute rarities/fluids.

Iron 3.16.3 already has the requested signature and is unchanged. Iron 3.4.0 and 3.4.0.11 have a different API without native fluid support and are unchanged; this repair does not claim to make these two newer addons compatible with that historical family.

Verification:

- Both actual Forge script engines: exact original method preservation, idempotence, supported shapes and unsupported-layout controls.
- Six native-family fixtures: 2,054 tests passed. The new tests construct native items in their normal registry lifecycle and verify supplied stack/fire-resistant properties, rarity, supplier laziness and fluid identity. Previous failed fixture attempts are retained.
- Primary production candidate: `build/production-client-probes/pack-1-1795012955461432200`, title and native fresh-world setup in 443 seconds. All eight original Aether Chronicles/Beyond Legendary inks expose the expected native rarity and registered fluid. Beyond Legendary's three extended rarity identities are preserved.
- Packs 3 and 4 passed separate exact-inventory production trials and equality with the primary baseline before their original jars were restored. `build/ink-constructor-bridge/PACK*_ACCEPTANCE.json` records both applied restorations. Their installed inventories exactly match the tested inputs.
- Pack 3 trial `pack-3-1795013465638494500` and pack 4 trial `pack-4-1795013868947069600` passed title and native fresh-world setup in 356 and 323 seconds. All eight original ink identities exactly match the primary baseline. The shared constructor repair is observed in both actual runtime logs.
- `build/ink-constructor-bridge/COMPARED_TO_214.json` verifies that both artifacts preserve all unrelated product classes, assets and data from 214. Only the new shared ink coremod, its registration, regression fixtures and release metadata differ.

Startup and registration are separate from ink consumption, spell behavior, saved-world loading and multiplayer. Pack 1 still reports resource loading failures and the independent Esoteric/Restrictions conflict; reaching the new-world screen does not clear those defects.

## Targeted gameplay follow-up

In disposable worlds, compare the same Aether/Beyond ink on native Iron 3.16.3 and repaired 3.15.x. Exercise the addon's supported crafting/inscription uses, resulting scroll/spell levels and any native fluid transfer; check that extended rarities remain extended. Verify stack limits, inventory movement and persistence across a restart. Repeat the flows with a second client on a dedicated server. These are pending checks, not outcomes inferred from registry equality.
