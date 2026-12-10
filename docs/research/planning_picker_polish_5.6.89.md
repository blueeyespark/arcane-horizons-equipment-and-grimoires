# Planning picker polish: 5.6.89

Scope: continue polishing the existing in-book Build Planning system without broadening progression or trading authority.

## Fixed

- CHOOSE formerly looked up a live result index. If filtering/paging changed the list between its last render and a click, it could choose an entry not yet shown. The picker now records immutable painted rows and invalidates bindings on search, page, resize/init and close. Hidden, empty and out-of-range rows resolve to no action.
- Search now uses the parchment treatment; controls have gold frames, disabled states and bounded labels. Empty results are explicit.
- Wheel paging is limited to the results area; the search/header/footer do not accidentally page the catalog.

Selection still returns a reference to the editor; ADD remains a separate server-validated mutation. No item grants, purchases, native-villager changes, refund changes, protocol changes or storage migrations are introduced.

Three new GameTests exercise page bindings, invalidation, copied-source independence and invalid/empty page ranges. Existing stacking/refund regressions remain part of the suite. Visual/client and full-pack gameplay acceptance must be checked separately from dedicated-server tests and dependency-ID audits. The dedicated harness retains Specs/Icy/Echo exclusions.

Roadmap remains six of 25 started, nineteen not started, with none declared feature-complete. This release advances polish of #6; it does not claim the remaining systems exist.

## Verification and installation (2026-10-22)

Final source built/reobfuscated and passed 283/283 required GameTests on two fresh dedicated-server launches. Packaged picker, PageBinding and test classes plus version metadata were inspected. SHA-256: `194632F68ACCE4AB42EFC08C10F3E2E9CA265A38FA99F1EA3A9CEBB95DCF4A7B`.

Installed/hash-verified 5.6.89 in Magic Test, Yay Test Pack and Magic Play Test, with exactly one active Equipment & Grimoires jar per profile. Previous jars preserved in `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.88-before-5.6.89.jar.disabled`. No player saves or unrelated mods were changed during deployment. Dependency-ID audits passed: Yay 231 IDs / 167 mandatory declarations; Magic Play 306 IDs / 393. Those checks do not certify versions, mixins, gameplay or actual appearance.

Restart matching clients/server. Manual acceptance: open Build Planning > BROWSE, type a name/mod/ID, rapidly filter/page and choose, clear the search, try no matches, use Ctrl-F and mouse-wheel paging, resize/change GUI scale, and verify the selected editor reference agrees with the last displayed row. Review parchment text contrast and target names in both full packs.
