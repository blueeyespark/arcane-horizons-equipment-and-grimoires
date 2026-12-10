# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.160. **25 core implementations built; 0 partial.**

**Built** means the requested core behavior exists for the explicitly supported scope, with existing regression coverage. It does not mean full-pack gameplay, live multiplayer, visual polish or every foreign-mod integration is signed off. **Partial** means known described behavior is still missing. No entry is certified fully polished and accepted in all three packs by this review.

| # | System | Status | Evidence / remaining work |
| --- | --- | --- | --- |
| 1 | Acquisition Planner | Built | Pinned named goals, spell guides, supported crafting/material routes, shop links and authored acquisition hints. Custom mechanics require explicit integration. |
| 2 | Research Contracts | Built | Optional discovery, verified-cast, equipment, crafting and field objectives with retained evidence and one-time claims. |
| 3 | Practical Mastery Trials | Built | Finisher/Marksman plus separate native Healer and Oakskin Warden lessons. Meaningful health restoration and actual hostile attacks reduced by an owned native ward retain distinct-type durable evidence. Completion advances the book lesson; native mastery/currency remains authoritative. Other providers require explicit adapters. |
| 4 | Training Chamber | Built | Configurable owner-bound field targets/durations, casts, variety, confirmed damage and native healing restored. Native mana readings measure sampled net pool decreases/increases, with coverage labels; they do not claim gross per-spell costs. No private dimension or arbitrary provider inference. |
| 5 | Spell Combination Notebook | Built | Recorded sequences, saved bookmarks and notes plus an Atlas-native discovered-reaction reader with current school groups/effect parameters. Provider history remains authoritative; cast sequences are never relabeled as triggered interactions. Other providers require explicit integration. |
| 6 | Build Planning | Built | Named spell/equipment/Curio/orb goals, exact owned metadata/roles, routes, materials and native restrictions share one preview. Standard/functional Curio attribute replacements now reconcile native Atlas set UUIDs and tier changes once; Appraise/single-slot comparison uses the same set reconciliation. Missing native tick synchronization, stale/removed set IDs, ownership/slot/UUID conflicts or changed capacity withhold affected totals. Native enchantment scenarios and tier audits remain separate from final combat damage. Other providers' conditional mechanics explicitly require integration; they are not guessed. |
| 7 | Equipment Comparison | Built | Shared reports separate native/provider baseline, with-AH values and AH-dependent orb coefficient changes for target/equipped gear, alongside standard-slot replacement. Unknown/unstable providers remain explicitly unavailable; arbitrary ownership and Curios are not guessed. |
| 8 | Upgrade Route Planner | Built | Compatible exact orbs, same-copy/shared capacity, reagent deficits, copied native anvil checks and supported native restrictions/XP guidance. |
| 9 | Relic Appraisal | Built | Owned-variant report with installed upgrades, historical provenance, salvage quotes, enchantments/durability and explicit unknown-provider information. |
| 10 | Artifact Restoration | Built | Supported own Eldritch armor uses Equipment Field Study, plain amethyst materials and Insight. Server quote binds the exact item, expiry and terms; other tags are preserved. |
| 11 | Wishlist and Restock Notices | Built | Wanted item bookmarks and notices while observing matching offers in the book market. Offline monitoring is optional extra scope. |
| 12 | Special Orders | Built | Supported armor-set, spellblade and accessory categories with provider choice, quoted items/fees and validated delivery. |
| 13 | Book-Market Reputation | Built | Legitimate paid offers earn bounded credit and modest Insight discounts. Normal villagers and original barter prices are unchanged. |
| 14 | Trade History and Price Journal | Built | Market purchases, original payments, comparable price changes, relic transactions and Insight inflows/outflows in bounded readable views. |
| 15 | Barter Planner | Built | Original required materials versus owned/missing inputs and the Insight alternative for the selected offer. |
| 16 | Expedition Chains | Built | New Expedition Journey connects fresh participant Survey evidence, verified real armor/food/native book loadout, fresh same-school/dimension Casting and Defense sites, and an explicit final report. Strict private world/player citations and reload/replay checks; operator/modpack-authored default sites, no automatic generation. Older contract chains retain their original rules. |
| 17 | Rumors and Leads | Built | Earned authored hints and retained private leads, without inventing hidden locations. |
| 18 | Research Cartography | Built | Personally contributed site observations and named visited places. External waypoint integration is optional. |
| 19 | Observed Weakness Bestiary | Built | Studied enemies retain frozen native readings and first confirmed native spell-hit evidence per specimen/school: actual health loss, final event amount, spell, coefficient and time. Unsupported sources and universal/causal damage conclusions are not guessed. |
| 20 | Arcane Case Files | Built | Built-in/authored investigations with multiple evidence objectives, retained citations and dossier closure. Arbitrary branching endings are optional extra scope. |
| 21 | Cooperative Research Contracts | Built | Consented two-player shared research requires distinct fresh contract contributions and retains actor-specific citation records. Real two-player acceptance remains pending. |
| 22 | Shared Research Library | Built | Notebook correspondence remains supported. New DISCOVERIES section shares selected owned Bestiary specimen summaries, personally saved places and completed Expedition Journey reports, with sender notes, recipient review/keep/remove and separate private annotations. Server resolves exact current owned source references; received copies never import earned research or become personal sharing sources. Other providers require explicit integrations. |
| 23 | Mentorship | Built | Matching practical eligibility, student consent, fresh proof, bounded role/type rewards and persistent anti-replay receipts. Real two-player acceptance remains pending. |
| 24 | Trophies and Customization | Built | Earned titles, cover accents, bookmark ribbons and three distinct in-book trophy seals. Collections > Grimoire Showcase selects/clears each role independently; seals appear in the Index sidebar and gallery. No physical display blocks/items or power grants. Live visual/input acceptance remains pending. |
| 25 | Modpack Author Toolkit | Built | Supported datapack contracts, objective/subject restrictions, reward amounts, hints, leads, field definitions and case objectives with bounded reload handling. |

## Count and verification

Built: **1-25** (25 supported core implementations). Partial core implementations: **none** within the explicitly declared supported scope.

This completes #6's supported joint preview requirement. It does not certify every foreign provider's conditional combat/equip mechanics, live visuals, real two-player flows or full-pack gameplay. Those remain acceptance/integration work, with unsupported mechanics explicitly requiring integration. No hidden bonuses or native progression are invented.

Release verification is recorded below. See [set-adjusted preview scope](set_adjusted_planning_5.6.154.md). Core count is **25 built / 0 partial** within the stated supported scope. Live visual/input, full-pack gameplay and real two-player acceptance remain pending. #26/#27 are now in progress; see [storage/workspace progress](storage_service_progress_26_27.md).


Presentation polish: joint Build Preview has SUMMARY / ATTRIBUTES / CONDITIONS / TARGETS / ALL tabs; equipment inspection/appraisal has ATTRIBUTES / CONDITIONS / ORB ROUTES / APPRAISE / ACQUIRE tabs. Each tab preserves its own filter and scroll position. Shared parchment report panels, supported-size layout checks, Ctrl+F, mouse scrolling and Page Up/Down navigation improve the deeper readers. Values remain server-confirmed; no gameplay formulas, rewards or progression changed.




#26/#27 starter delivery: personal world-owned 54-slot vault and native crafting workspace with material unlocks. Both remain partial; networking, advanced storage, other workstations and broader progression are not claimed complete. See [starter scope](storage_workspaces_5.6.155.md).

Release verification: **1598/1598 required server tests passed**, final suite exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.155-final.log`). Twenty new tests cover locked starts, resource/replay/prerequisite guards, exact persistence and normalization-safe quarantine, future/missing/duplicate data, capacity/no eviction, native stack conservation and variant identity, self/oversized-item rejection, copied-book/owner checks, access loss/close retention, stale revisions, native crafting/result/remainders/close/revocation, no silent remote-stock debit, packet validation and page geometry. Final packaging after display-only read-only/limit clarification also passed (`build/package-5.6.155-final.log`); backend/menu logic is unchanged from the full suite. Metadata/new classes verified. Protocol 77. SHA256: 3429B8A4B22B79644D4DB37D759A552A4049006D0B17AA0B1718D235C942F779. Live visual/input, full-pack gameplay and real two-player acceptance remain pending.


## Combined expansion: Storage & Workshop

Original #26/#27 remain one in-progress module. Built: 54-slot personal vault, exact native item custody/sort, native Crafting/Smithing/Anvil unlocks, lectern access and legacy save migrations. Enchanting, furnaces, search, larger capacity and automatic stored-ingredient workflows remain pending.

## 5.6.160 production crash repair

Yay Test Pack's latest.log records a startup MixinApplyError: LecternGrimoireMixin could not resolve `hasBook` in the production SRG-named LecternBlockEntity. ForgeGradle GameTests run in official/development mappings, so they did not expose this packaged-name failure. The release jar contains no generated refmap for translating that selector.

- Target both official `hasBook()Z` and production `m_59567_()Z`, with explicit `remap=false` and required injection retained. Native lectern functionality is preserved; the fix does not disable the mixin or remove the feature.
- Packaged selector audit also found the client tooltip cleanup targeting only `getTooltipLines`. It now accepts official and SRG `m_41651_` names with explicit remapping behavior and a required target.
- `tools/verify_production_mixins.py` reads compiled annotations and direct target-method references from the actual release jar, comparing vanilla target methods with the installed production Minecraft SRG jar. It rejects 5.6.159 for the lectern and tooltip selectors, serving as a reproduced negative case.
- Installation now requires this packaged production-selector check before any test-profile jar is replaced.
- Crash evidence excerpt: `build/crash-5.6.159-lectern-evidence.txt`.
- Protocol remains 79; storage schema remains 3. No save edits, ownership changes or removed workshop features.

Static packaged-name checks and development GameTests are separate evidence. Neither is a claim that full-pack client startup or visual acceptance has been manually observed after the repair.

## Repeat-run isolation and packaged checks

A repeated regression run reached the intentional 128-owner limit in its accumulated fixture world. The production limit was retained. The Gradle GameTest configuration now accepts an optional `gameTestWorkDir`; final verification uses a separate world under `build/game-test-runs/5.6.160-final`, with the same copied test configuration/templates and no edits to player saves or prior fixture worlds.

The repaired packaged jar passes all 4 configured vanilla injection selectors and 4 direct vanilla-target method calls against the installed SRG Minecraft jar. The previous 5.6.159 jar fails on both known selectors. SHA-256 candidate: `4FE2D623CB0AF2BE8697498C27BCECB892F28028F3D67B6B0912572CB21F97D4`.

## Final verification and delivery

- All 1620 required GameTests passed in the isolated fixture world; `build/verification-5.6.160-final.log` contains BUILD SUCCESSFUL and the process exited 0.
- `build/production-mixins-5.6.160.log` records all 4 packaged vanilla selectors and 4 direct target-method references passing against the actual installed production Minecraft SRG jar. The installer repeated this gate successfully before replacing any jars.
- 5.6.160 installed/hash-verified in magic test, yay  test pack and magic play test. Exactly one active jar per profile; prior 5.6.159 jars retained as disabled hash-verified backups. Installer exited 0.
- SHA-256: `4FE2D623CB0AF2BE8697498C27BCECB892F28028F3D67B6B0912572CB21F97D4`. Protocol 79, storage schema 3.
- Minecraft was not restarted. A live full-pack client launch is still needed to accept startup after the repair; this report does not claim one was observed.
