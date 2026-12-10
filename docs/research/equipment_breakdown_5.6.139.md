# Equipment comparison breakdown - 5.6.139

Original #7 required native attributes to be separated from our bonuses. Comparison previously displayed combined contributions only. The existing COMPARE report now includes a **NATIVE / AH ORB BREAKDOWN** for both target and equipped items, alongside the existing item delta and player replacement snapshot.

Each attribute/operation shows native/provider baseline, current behavior with AH orb enhancements, and the AH-dependent coefficient difference. Baseline inspection disables only AH's effective-orb and above-cap attribute hooks, on disposable item copies in a synchronous thread-local scope. It retains the native item's own attributes, native orb definitions and other mods' hooks. AH-owned item base attributes are still item/provider attributes. Normal equipment behavior is unchanged outside the inspection scope, including after nested calls or exceptions.

This measures the effect of our supported orb hooks; it does not infer arbitrary modifier ownership from names or namespaces. Other mods can react to AH values, so the difference is explicitly AH-dependent, not guaranteed exclusive authorship. Multiplier coefficients remain separate from additions; their differences are not final-damage gains. Curios, equip-triggered sets and conditional combat effects remain outside standard-slot simulation.

The server checks each mode twice. Unstable provider values, duplicate per-attribute UUIDs even across operations, unknown/malformed upgrade data, nonfinite arithmetic and modifier/row bounds withhold attribution rather than publishing partial totals. Reports keep the existing bounded packet shape; protocol remains 66 and saved formats are unchanged. The in-book system guide points to the breakdown.

Native-cache limitation: Iron's attribute event can throw when its legacy upgrade cache is cold. Inspection reports UNAVAILABLE; it does not globally populate the cache or fabricate output. Positive integration fixtures populate and restore the native cache only inside the synchronous tests. A separate cold-cache test requires unavailable attribution and unchanged cache/item state. This preserves native/provider authority.

The breakdown is connected through `EquipmentPlanning.inspect`, shared by planning, appraisal and supported shop comparisons. No items are equipped, modified, upgraded, granted or consumed, and no player attributes or XP are changed.

Final verification: **1374/1374** required tests passed, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.139-final3.log`). Earlier integration runs exposed fixture assumptions about the cold native cache, adaptive convergence magnitude and native UUID deduplication. The final tests exercise actual native prerequisites, compute the expected convergence amount from the installed adaptive profile, and separately verify cold-cache refusal. Production guards were not weakened to pass those fixtures.

Inspected jar metadata and production classes. SHA-256: `E3079AB55C6CFB16F85F9E90B77BE89CE01D9ED137F1DD6CCFDA305537BFC596`. Installed and hash-verified in Magic Test, Yay Test Pack and Magic Play Test, exactly one active 5.6.139 jar per profile. Each previous 5.6.138 jar is retained and verified as `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.138-before-5.6.139.jar.disabled`. Installer: `tools/install_5_6_139.ps1`.

Restart clients to load the build; protocol remains 66. No live clients were restarted or player saves modified. Full-pack visual/input and real multiplayer acceptance remain pending.
