# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.161. **25 core implementations built; 0 partial.**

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

## 5.6.161: placed-book and vault usability polish

Evidence: reviewed the supplied 84-second Index walkthrough and placed-book/storage screenshots. The placed Master Grimoire takes Iron's native SpellBook item-render branch, rendering the held sprite upright/oversized instead of the lectern's open BookModel.

- Override Iron's existing ILecternPlaceable.simpleTextureOverride API to use the native 64x32 open-book atlas on lecterns. This selects the existing model path instead of the held-item sprite and its custom item-display transforms. No additional renderer mixin is added. Native orientation handles lectern facing.
- Held-item model JSON and item texture are byte-identical to 5.6.160. The visual correction is specific to the lectern rendering path. This uses the standard native book atlas; it is not a new custom cover atlas.
- Add local vault search by display name or item ID, with case-insensitive all-word matching, underscores/whitespace handling, live matching-stack and item totals, gold slot highlights and Clear/Ctrl+F controls. Search does not hide slots, move items, filter server transfers or mutate item data.
- Add a Workshop return action which closes the native vault first, opens a fresh workshop page and preserves original parent navigation when held. Navigation hints are connection/player-scoped and grant no authority.
- Native 176x222 slot coordinates stay unchanged. A 112-pixel tools panel sits alongside when the window fits. The panel is included in native menu bounds so outside-click/drop handling and recipe-overlay layout account for it. Small windows fall back to the native grid.
- Typing into search consumes inventory/hotbar shortcuts; Escape keeps native close. Clicking outside search restores normal slot input.
- Reuse native cursor return and close recovery. Server ownership, proximity/revocation, capacity, unlock rules, protocol 79 and schema 3 are unchanged.

Storage & Workshop remains in progress: enchanting, furnaces, larger capacities and automatic ingredient workflows are not implemented here. Full live lectern rendering, resource-pack/shader, recipe-overlay and pointer acceptance remain pending.

## Verification

All 1624 required tests passed, including native open-lectern-path selection with unchanged book data, search name/ID/all-word handling and metadata preservation, native-grid/tools bounds, and exact cursor-stack recovery on close. `build/verification-5.6.161-final.log`: BUILD SUCCESSFUL, exit 0.

Packaged vanilla selector/direct-call audit passed against the installed production Minecraft SRG jar. Native atlas exists in the production client-extra resource jar at 64x32. Held model/texture assets match 5.6.160 byte-for-byte; vault tools classes are packaged. SHA-256: `B99C9484CEB6CD2542AC71436B54A223D0D0D1A04FD6ACD2A971B8FDA7C5B67D`.

## Delivery

5.6.161 installed and hash-verified in magic test, yay  test pack and magic play test, with exactly one active jar per profile and disabled hash-verified 5.6.160 backups. Installer repeated the production selector gate and exited 0. Restart the client to load the change. Minecraft processes/saves were not restarted or edited.

Vault use: Ctrl+F or click the name/ID field; matching slots gain gold borders. CLEAR SEARCH resets highlights; every slot retains native interaction. WORKSHOP closes the native vault and returns to the services page; the held book's parent route is retained.
