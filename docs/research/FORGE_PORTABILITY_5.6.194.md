# Forge / Iron portability ? 5.6.194

Support target: all Minecraft 1.20.1 Forge branches for which Iron and the chosen addons provide compatible releases. This target is not achieved yet.

## This release

The declared Iron minimum is 1.20.1-3.15.0, lowered from 3.15.6 only after the six core runtime checks completed successfully on Forge 47.4.0. A separate 3.15.2 runtime exercises the another older release without IronsLib. Modern runtime defaults stay Iron 3.16.3, IronsLib 2.2.0 and Forge 47.4.10.

See packaged VALIDATION.json for exact current-source test completion and source hashes. The two old core fixtures use current Curios 5.14.1 and GeckoLib 4.8.4; minimum historical Curios/GeckoLib releases are not certified by these tests. Current declared library minimums are unchanged.

The core suite covers all enabled native spell levels through import/loadout materialization, missing-provider recovery without losing archive/mastery, school synchronization, absent optional Atlas, native orb registry availability and native attribute limits. It is not every gameplay/combat/client feature.

## Historical break found

Official Iron 3.4.0 declares Forge [47.0.46,); 3.4.0.11 declares [47.4.0,). Both lack these eight directly imported production classes:

- `io.redspace.ironsspellbooks.api.backwards_compat.UpgradeTypeCache`
- `io.redspace.ironsspellbooks.api.item.UpgradeData`
- `io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable`
- `io.redspace.ironsspellbooks.api.spells.SpellSlot`
- `io.redspace.ironsspellbooks.item.UpgradeOrbTypeData`
- `io.redspace.ironsspellbooks.item.armor.UpgradeOrbType`
- `io.redspace.ironsspellbooks.item.weapons.AttributeContainer`
- `io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry`


The old-family compile attempt failed. Broadening mods.toml down to 3.4.x would cause class/linkage failures. A future legacy backend must translate native spell containers and upgrades, equipment attributes and book rendering while preserving their native behavior; this backend is not implemented in 5.6.194. No foreign jar or dependency range was patched.

Official release metadata and SHA512-verified test downloads: https://modrinth.com/mod/irons-spells-n-spellbooks/versions . Test jars stay in build/compatibility-libs and are not installed or redistributed.

## Fixture and pack boundaries

Expanded regression fixtures exclude Specs, Icy, Echo and Void Manifestations. Void 7.3.0 previously loaded the client HumanoidModel during dedicated common setup. These are fixture exclusions only. The complete Magic Play Test pack still has separately recorded duplicate/missing/dependency conflicts, including selected Covenant 1.0.3 versus Ars n Spells 3.3.7 and exact Forge requirements in Artus Arcana. Our adapters do not override foreign constraints.

5.6.193 passed expanded 1,803-test suites on Forge 47.4.10 and 47.4.23 and six core checks on 47.4.0 with Iron 3.15.6 and 3.16.3. Those are prior-release evidence, not fresh 5.6.194 certifications. The current release's results are listed separately in VALIDATION.json.

Protocol 88, storage schema 3 and all book artwork/layouts are unchanged. Full-pack client and multiplayer acceptance remain pending.
