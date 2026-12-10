# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.158. **25 core implementations built; 0 partial.**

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


## Unified expansion: Arcane Storage & Workshop (formerly #26 and #27)

The user has merged the storage and workstation expansions. Track them as one module; the original 25 remain separate supported core systems. This is an in-mod system, not an Applied Energistics/Refined Storage network adapter.

Built so far:
- Personal world/player-owned 54-slot vault, native transfer/stacking, exact metadata, explicit sort, occupancy and protected save migration.
- Native Crafting and Smithing workspaces, independently unlocked through materials after the vault/crafting prerequisites.
- Native Anvil workspace, unlocked after Crafting for 1 plain anvil + 8 iron + 8 amethyst. Native XP costs, renaming, repair/enchantment calculations and provider hooks are retained. Virtual anvil output effects do not damage unrelated real-world anvils; unused inputs return on close.
- A real Master Grimoire can be placed on a vanilla lectern. Native block/entity persistence and rendering recognize it. Right-click it to open Storage & Workspaces; sneak-right-click with an empty main hand to retrieve the exact book. Offhand placement is also supported. Normal written-book lecterns are unchanged.
- Server-issued lectern access checks the placed persistent book ID, dimension, loaded chunk, living nonspectator actor and an 8-block proximity bound on every action/menu validation. Removing the book or leaving range revokes stationary access. Re-entry requires interacting again. Carried books still work normally.
- A public lectern grants each reader only their own vault/unlocks. It does not share the placing player's items or enable combat casting from a placed book.

Still pending:
- Enchanting: native XP/lapis costs, bookshelf-power progression and provider hooks still need implementation.
- Furnaces: persistent fuel/input/output custody, ticking/catch-up limits, native smelting XP/recipes and recovery still need implementation.
- Storage search, larger capacities, custom inventory terminal, station stock links, patterns/autocrafting and network/automation features remain pending. Current workspaces use real inventory/grid inputs; vault stock is not automatically consumed.

Schema 3 adds an Anvil flag. Valid schema 1/2 stores migrate without changing items or granting new services; unknown/future/malformed data remains read-only. Protocol 79 requires matching client/server builds. Ordinary player/world saves are not a crash-atomic multi-file transaction. Live input/rendering and full-pack real multiplayer acceptance remain pending.

## Verification

Final regression log: `build/verification-5.6.158-final.log`; all 1617 required tests passed. New regressions exercise real lectern placement, native hasBook/render flag, exact native save/retrieval, anchored vault without carried item, removal/distance revocation, different reader privacy, crafting from the anchored book, native anvil XP/output and insufficient-XP refusal, close recovery and legacy schema 2 migration. Existing schema 1 migration and packet/layout regressions were extended.

SHA-256: `EB360402F39FEFA6ABE71FAF134473BFFD182128C6FEC0EB2ECC47E61928925C`. Anvil/lectern classes and required mixin configuration are packaged.

## Delivery

Build and GameTest process exited 0 with BUILD SUCCESSFUL. Installer exited 0; exactly one active 5.6.158 jar and a hash-verified disabled 5.6.157 backup were verified in magic test, yay  test pack and magic play test. Restart to load protocol 79; any multiplayer server needs the matching build. Live client rendering/input acceptance remains pending.

Lectern use: right-click an empty lectern with the Master Grimoire to place it, then right-click the placed book to open Storage & Workspaces. Sneak-right-click with an empty main hand to retrieve it. Stay within eight blocks while using a stationary workspace; a public lectern still opens only the interacting player's own vault/unlocks.
