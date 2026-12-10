# Native equipment portability — development stage

Full Iron 3.4 compatibility is still in development. No historical full-mod jar is installed in packs 5 or 6, and no installed 5.6.203 jar has been replaced by this work.

## Equipment bridge

`NativeSpellBook` extends the real native `SpellBook` in both API families. Modern builds retain Iron's own attribute-container implementation. Historical builds call Iron 3.4's constructor with the requested slot count and item properties, and apply AH book bonuses through Curios in the native spellbook slot. They do not define replacement Iron classes, change native registry entries, or rewrite constructor fields by reflection.

`NativeImbuableArmorItem` likewise extends Iron's native imbuable armor and uses the matching constructor. Material attributes, spell-container initialization and renderer contracts remain native-owned.

The Master Grimoire, school spellbooks, Stormbound Codex and Eldritch armor now use these bridges. `SpellbookBonus` is an AH-owned declaration that preserves the original attribute suppliers, signed amounts and operations. The Master Grimoire's adaptive modifier logic remains in place.

The Gradle build selects the historical bridge sources only for Iron `1.20.1-3.4.*`. This is source portability for API-family builds, not a claim that the current modern release jar can run on old Iron. Supported dependency minimums remain unchanged until the entire historical mod can compile and pass its checks.

## Verification scope

Three shared GameTests exercise actual native item inheritance, configured spell slots and properties, native container initialization, Curios slot restrictions, stable modifiers and native armor attributes. Fixture items register during Forge's normal registry event only in a development GameTest runtime. Production runs do not register those items.

Source fingerprints now include `src/compat` so a historical bridge edit cannot reuse stale successful evidence. The historical fixture also includes Curios and GeckoLib on its compiler classpath, as required by the native equipment contracts.

## Results — November 9, 2026

| Native target | Scope | Passed |
| --- | --- | --- |
| Iron 3.16.3 / Forge 47.4.10 | Curated addon content fixture | 1,839 / 1,839 |
| Iron 3.16.3 / Forge 47.4.28 | Core portability fixture | 33 / 33 |
| Iron 3.15.6 / Forge 47.4.0 | Core portability fixture | 33 / 33 |
| Iron 3.15.2 / Forge 47.4.0 | Core portability fixture | 33 / 33 |
| Iron 3.15.0 / Forge 47.4.0 | Core portability fixture | 33 / 33 |
| Iron 3.4.0.11 / Forge 47.4.0 | Shared backend and equipment fixture only | 18 / 18 |
| Iron 3.4.0 / Forge 47.2.20 | Shared backend and equipment fixture only | 18 / 18 |

Source-matched evidence: `build/native-equipment-compatibility-progress.json`. Main source hash: `11b06094c53fbc7c218d28784522e3018c13f99c6da674439403e8c81ac06c70`. Historical fixture hash: `d46333c46a016d9a4988e5ac689e6f4b9843dc80bb9d0656640e645d15a23285`.

The full-source historical compile audit now reports zero errors in the four product equipment classes and their bridges. This repair removed 24 compiler diagnostics. Remaining historical product diagnostics: 179 across 15 source files, largely cascading from incompatible upgrade types. The full historical mod still does not compile.

## Remaining upgrade port

Exact native method descriptors are recorded from four installed Iron binaries in `build/native-upgrade-api-families.json` using `tools/audit_upgrade_api_families.py`:

- Old `capabilities.magic.UpgradeData` exposes `getUpgrades()` and `getCount()`; modern `api.item.UpgradeData` exposes `upgrades()` and `getTotalUpgrades()`.
- Old native additions accept `UpgradeType`; modern additions accept a native `Holder<UpgradeOrbType>`. The anvil and attribute-event Mixin descriptors therefore need matching API-family implementations.
- Old native orb amounts are floats from `getAmountPerUpgrade()`; modern definitions expose doubles from `amount()`. Native signed values and operations must be preserved.
- Keep the current strict saved-investment validation, exact identities, staged item copies, stale-commit protection and atomic application behavior when porting upgrade writes. Metadata/count inspection alone is insufficient.
- `OrbTypeMixin` is absent from the active Mixin configuration. It is dormant code to review/remove during the upgrade port, not an active compatibility hook to enable blindly.

Remaining native upgrade APIs and full-pack client/multiplayer acceptance still block six-pack readiness. No supported dependency minimum was lowered, and the historical full-mod jar has not been installed.
