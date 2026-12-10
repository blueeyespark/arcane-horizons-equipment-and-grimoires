# Original ten addon repair groups

Updated November 19, 2026. These are the ten groups from the original 24-copy quarantine audit: **five restored, five still pending**. A restoration clears a quarantine entry after exact-inventory startup and relevant native checks; it does not certify multiplayer or all spell gameplay.

November 20 deadline decision: the remaining 13 copies are deferred rather than release blockers. Yay is the intended gameplay target, and compatible schools/classes, spells, spellbooks and orbs take priority over additional combat-framework ports. Preserve all existing work and accepted versions. See `DEADLINE_BUILD_SCOPE.md` and `YAY_RELEASE_ACCEPTANCE.md`. Fantazia's current shared-source repair now passes eight original-provider native tests; it still lacks client/render and affected-inventory acceptance and is not counted as restored.

| # | Group | Affected packs | Current work / acceptance |
| --- | --- | --- | --- |
| 1 | Apprentice's Codex | 2 | **Original jar restored on 5.6.214-dev.** Exact pack-2 startup and fresh-world setup passed. Native cast, cooldown and tooltip chains retain Codex, Magic Team and TempoNotTime; installed Tensho tick hook remains reachable. Spell gameplay pending. |
| 2 | Aether Chronicles | 3, 4 | **Original jars restored on shared 5.6.215-dev.** Both exact full-pack inventories passed startup and native fresh-world setup. All five ink rarity/fluid identities match primary pack 1; supplied properties and lazy fluid behavior passed native fixtures. Gameplay pending. |
| 3 | Beyond Legendary | 3, 4 | **Original jars restored on shared 5.6.215-dev.** All three extended rarity and fluid identities match primary pack 1 in both older native lanes. Exact startup and fresh-world setup passed. Ink use and spell gameplay pending. |
| 4 | Fantazia | 1–6 | Separate healing and rendering hook conflicts. Chronomancy scales regeneration before healing; Fantazia uses its own healing events, cancellation, aura and exhaustion rules. Its renderer suppresses evasion/dash rendering; Apoli also wraps model rendering. Both policy chains need actual composition and behavior tests. |
| 5 | MundoMagis | 1-5 | **Original jars restored in all five intended profiles.** Shared workstation and dedicated-server wand repairs passed native checks. All five original full client inventories passed title, registry capture and fresh-world setup on 217. Pack 5 also passed the historical Berezka boundary. Daily scheduling, spell gameplay and multiplayer remain pending. |
| 6 | More Magic | 6 | **Original jar restored in pack 6 on shared 217.** Original provider and paired-provider native checks preserve both definitions/holders with one workstation ticket pool. Exact Forge 47.2.20 / Iron 3.4.0 client inventory passed title, registry capture and fresh-world setup. Gameplay remains pending. |
| 7 | Dungeons and Minecraft (`dnmmod`) | 3, 4 | New IronsLib statue APIs are absent. The new Iron-only scan also finds a changed POISONWARD_RING field descriptor and a missing SwirlingParticleOptions class in the oldest lane. Requires authentic version routing or a faithful statue/particle/API port. |
| 8 | Rats and Magic / PandAce | 3, 4 | Missing ONE_HANDED_RAY_SHOOT animation and SOUL_FIRE particle field. Preserve actual animation resources and native particle identity; arbitrary aliases are not a completed repair. |
| 9 | Icy Iron Spell | 3, 4 | More than the first ARCANE_SHACKLE failure: the current native scan finds several absent spell registry fields and RaycastBuilder in the oldest lane. Requires genuine compatible content/API coverage, not dummy spells. |
| 10 | Combat Evolution | 6 | Pack 6 has no top-level Epic Fight dependency. The original library references Epic Fight throughout. The modern local Epic Fight 20.14.17 declares Forge 47.4.0+, exceeding this lane's 47.2.20. Select and test a genuine matching dependency/library pair; do not relax its loader floor. |

## Evidence

- `build/apprentice-restoration/ACCEPTANCE.json`: installed restoration, original hashes and native handler verification.
- `build/remaining-addon-contracts/CONTRACTS.json`: refreshed November 19 against the remaining 13 original quarantined copies and their selected native Iron archives. Zero parse errors. DnM has 1/2 missing Iron symbols in packs 3/4, Rats 2/2, and Icy 5/6. Fantazia's zero missing Iron symbols does not clear its healing/render hook conflicts. This scan covers Iron references; a zero count does not establish compatibility with IronsLib, Epic Fight, Minecraft mixins or workstation behavior.
- `build/ink-constructor-bridge/SCRIPT_CHECKS.json`: both actual Forge script engines, original native method preservation, two fluid-native extensions, three unchanged variants, idempotence and four unsupported-input controls.
- `build/ink-constructor-bridge/PACK1_ACCEPTANCE.json`, `PACK3_ACCEPTANCE.json`, `PACK4_ACCEPTANCE.json`: primary reference and both applied original-jar restorations on 215, with all eight original ink identities preserved. Exact installed inventories match their trial inputs.
- The 215 release passed all six native fixtures (2,054 tests). `build/six-pack-native-port-progress.json` is now the live evidence for the new workstation candidate; do not substitute historical release counts for its current-source result.
- `docs/compatibility/SHARED_WORKSTATION_REPAIR_REQUIREMENTS.md`: current original-provider results, exact scope and remaining restoration gates.
- `build/addon-backports/fantazia-review/` and `poi-review/`: original healing/render and workstation implementations.

The remaining-count authority is `DISABLED_MOD_COMPATIBILITY_STATUS.md`. Keep original addon archives and saved worlds intact. Develop the repair in shared source, run all six native fixtures, accept the primary pack, then verify each affected original-addon inventory before restoring it.

The current 217 release acceptance is `build/berezka-worldgen/RELEASE_ACCEPTANCE.json`: all six original inventories passed startup and fresh-world setup; 2,084 native tests passed. Restoration completion here does not mean every gameplay feature is certified. The two newer Berezka structure pools absent from historical Iron remain explicitly integration needed.
