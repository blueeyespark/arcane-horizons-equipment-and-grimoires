# Whole-book integration repair review

November 25, 2026: user direction is to review the whole book as one system, find conflicts and repair them alongside visual polish. Storage build 224 stays frozen during acceptance. Findings below distinguish source-confirmed gaps from suspected failures and live checks; none establishes whole-book completion.

## Current repair build

- Storage crafting can request one or the largest complete ingredient batch from the same personal aggregate archive. Exact identities, remaining stock, native result consumption and close recovery have focused regression coverage.
- Storage Tools has direct terminal access and shortcuts. Search has a visible clear control. Modal cards block underlying typing and crafting RETURN requires an empty cursor.
- Clear-search control width and the gap between crafting action hit regions were corrected during the control audit.
- The old late-sampling Training Chamber regression now starts its fixture outside native entity ticking, preserving its two real-damage/tick-boundary assertions. Production training code is unchanged.

Use `build/storage-workflow-224/ACCEPTANCE.json` only after it exists and confirms final-source installation. Interrupted and failed earlier runs remain in evidence history.

## Confirmed integration gaps to address next

1. **Planning ownership and recipe materials:** `GrimoireBuildPlans.owned` uses carried/equipped owned stacks, and `PlanMaterials.inspect` builds ingredient supply from inventory slots 0-35. Neither includes the aggregate archive. Stored goals/materials can therefore remain absent from these previews despite counting for page/workshop unlocks. Add a server-authoritative archive-aware report; preserve exact-variant versus base-ID distinctions and keep equipment out of spendable supply. Do not relabel today's preview as archive-aware.
2. **Barter versus stored currency:** `BarterPlanningScreen.observe` delegates to `BarterInputs.plan`, and its text explicitly describes inventory/offhand rather than archive supply. Preview and checkout must be changed together before claiming stored emeralds or trade materials can pay. Adding archive counts only to the preview would produce false readiness.
3. **Native stations versus the aggregate terminal:** Crafting shares the terminal menu, while anvil/smithing open native menus. Their storage integration is currently manual withdrawal/return. A future shared presentation must preserve native XP, recipe and input-recovery ownership; cosmetic tabs alone do not finish that integration.
4. **Persistent stores:** the legacy vault and aggregate archive remain distinct. A migration needs an explicit preview, destination acceptance and exact transfer/replay checks; silently combining counts or hiding a store could strand items.

## Reviewed safeguards retained

- Deep links into `GrimoireBookScreen` pass through `IndexFeatureScreenEvents`; server feature checks remain the authority. Opening a child page is not automatically a gate bypass.
- Feature snapshots are correlated by book/request/feature, and ownership masks are scoped to player/connection. Child-page return paths still need live reconnect and late-reply tests.
- Compact catalog rows begin at y=66, leaving the y=45 summary line separate. The shared layout must be read before diagnosing an overlap; matching horizontal coordinates alone are not evidence of one.
- Planning reports explicitly identify base-ID estimates and do not promise native craftability. Shared-library observations do not grant spells/mastery.

## Whole-book acceptance flows

1. Fresh progression: Archive/Progress -> earn Index -> inspect parent prerequisite -> unlock with inventory/storage or Insight -> open child -> return to exact parent. Confirm one payment and persisted ownership after reconnect.
2. Planning: pin an item/spell -> named plan -> acquisition guide -> materials -> shop/search -> obtain item -> refresh plan. Clearly distinguish carried, equipped, stored and spendable quantities.
3. Storage/workshop: find -> withdraw/deposit -> recipe selection -> restock -> native craft -> input recovery -> use resulting plain materials for an unlock. Verify total items and tags across close/reconnect, held book and lectern.
4. Market: filter/sort -> select exact offer -> inspect barter/Insight -> confirm -> journal/wishlist/readiness refresh. Stock rotation or stale prices must invalidate the selected transaction.
5. Casting: profile apply -> Archive selection -> native cast -> mastery/statistics/trials/contracts -> refresh and reopen. Distinguish actual verified effects from casting intent or a saved plan.
6. Multiplayer: repeat payment, storage, research sharing and lectern flows with two owners. A copied book or stale response must not transfer access, items or claims.

Review every facing page at normal and small GUI scales: text and action rectangles, keyboard focus, paging, tooltips, empty/loading/read-only states and return navigation. Storage retains its terminal exception; its book entry and requirements still use the book's visual language. These live checks remain pending.


## Insight/page repair 225

Newly repaired paths: transactional crystal credit, full-value spell refund preservation, high-balance display, terminal-item versus modal depth, and direct workshop prerequisite navigation. Exact integer balances remain capped at 2,147,483,647; valid billion-point balances are retained. High balance does not waive progression prerequisites. Eight new headless cases exercise these monetary and unlock rules; release receipts record actual results separately.

Existing gaps above (planning material views, barter sources, remaining native workstation integration and legacy vault migration) remain open. This repair does not certify the entire book as finished or external addon conflicts as resolved. Storage's aggregate data remains separate from the historical vault, and migration must conserve actual item variants before retiring either store.


## Workstation integration 226

Candidate adds a persistent, world/player-owned Furnace alongside the aggregate pool and a transient, native-slot Uncrafting input with non-takeable previews. Furnace jobs retain fuel/time and items across menu closure and saves; explicit RESTOCK and STORE connect them to the archive. Native recipe/XP accounting is retained for supported smelting. Exact reverse-crafting output batches are prepared in full before the source is consumed, and client confirmation includes an input/preview fingerprint as well as session, sequence and archive revision.

The 226 candidate also adds storage-only Grindstone recovery (one book per removed enchantment including curses, zero curse XP) and native Stonecutter recipe selection/output deposit. Real inputs are consumed only after every stored output fits. Preview fingerprints reject changed inputs; ghost results cannot be picked up. Third-party custom Grindstone take-event handlers need explicit integration. The requested larger station catalogue is tracked in STORAGE_WORKSTATION_BUILD_MATRIX.md. Existing anvil/smithing separate menus and other inventory/planning gaps above remain open. A completed Furnace/Uncrafting slice does not certify the remaining stations or live UI behavior.


## Recovery hardening 227

Final review found that processing an enchanted book could return a plain book and its recovered enchanted copy, permitting repeated book/XP generation. Enchanted-book inputs are now retained untouched in either Grindstone input. Recovery from equipment, including curses as separate books with zero curse XP, remains supported. Added direct-book and recovered-curse-book recycling regressions. Build 226 is withheld from tester handoff pending this correction.


## Workstation extension 228

Adds native Enchanting, Cartography and Loom menus and persistent Blast Furnace, Smoker, Brewing, Campfire and Composter processes. All 15 working station tabs are reachable through paged movable cards. Eight new permanent item/Insight unlocks reuse existing access/payment systems. Native menus retain registry-driven content and Forge hooks; transient inputs recover on close, while process state has separate strict owner-isolated storage. The old furnace and aggregate storage formats are unchanged.

Enchantment recovery is tested against the curated runtime registry (96 registered enchantments at supported minimum levels in pack 1), plus native fuel/XP consumption and access revocation. The eight-profile archive inventory is a compatibility target list, not proof of full installed-pack acceptance. Native workspaces launched from cards are not simultaneous embedded input grids or automatic archive sourcing. Existing custom grindstone take-handler, custom replacement-menu, legacy-vault migration and other planning/barter gaps remain explicit. No foreign archives are changed.
