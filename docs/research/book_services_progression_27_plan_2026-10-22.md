# Current implementation update: 5.6.155

The original 25 supported core implementations are built. #26/#27 are now authorized and IN PROGRESS: personal world-owned item vault and earned native manual crafting are the first functional stage. See [implementation scope](storage_workspaces_5.6.155.md) and [feature progress](storage_service_progress_26_27.md). Neither system is complete. The remainder below is the earlier target design/history; its unimplemented features remain planned.

---

# Idea #27: book enchanting, anvil and earned service unlocks

**Merged into #26 by the user's latest direction.** This file is retained as the storage expansion's service/progression subsystem plan, not a separate numbered build. Scope now explicitly includes crafting-table, enchanting-table, anvil and smithing-table workspaces after the in-book storage foundation is implemented. Other utilities may follow only as real validated services. Native crafting/smithing recipe rules and exact input/output data must be preserved. Original-25 priorities and the existing no-grandfathering decision remain unchanged; none of these services or gates are active in 5.6.99.

Status: **planned, not implemented or enabled**. Continue the original 25-system roadmap; this is an additional coordinated system, not a replacement for practical mastery, research contracts or author tools. #26 is a new storage implementation inside the book, not an existing mod awaiting recovery.

## User decisions

The user requests book enchanting/anvil functionality and locked book services such as villager trading, unlocked through effort rather than all being available at once. The user clarified that this version is not public and existing users do not have progress to preserve. **Do not grandfather existing service access** when #27 is implemented; apply the new progression to current test players too. Do not delete test-book archives/items/world saves. Existing copied/imported book data must not automatically grant permanent service entitlements.

No gates are activated by this document or 5.6.98. Requirements, costs and native-menu behavior still need implementation and acceptance. Ordinary world villagers, anvils and enchanting tables remain unchanged: gates govern only the book's added services.

## Player-owned progression authority

Create separate versioned overworld SavedData keyed by authenticated player UUID with permanent feature unlock flags and bounded validated requirement progress. Possessing or copying a book grants UI access, not another player's feature entitlements. BookId is not ownership/security authority: books, mastery counters and stock can be copied, and legacy lookup accepts a requested identity for one unbound candidate. World-owned permissions are also the right boundary for #26 storage.

Do not derive permanent unlocks from the rolling ResearchLedger (128 retained events/player and 512-player eviction), current inventory, copied spell archives, or claim receipts meant for another purpose. Use independently persisted progress from new qualifying server events after the progression system starts. The log may explain recent evidence but cannot revoke an earned entitlement when an event ages out. Refuse new records visibly rather than evicting existing unlock owners at a storage limit. Preserve unknown/future formats read-only; make backup/administrative repair paths explicit.

Borrow validated objective/rule tokens, revisions, one-time commit and stale-definition handling from ResearchContracts, without treating reward claims as feature identity. Claimed unlock flags survive configuration reloads; changed unfinished requirements need explicit rule revision/reset policy, not silently mixed evidence. Support datapack-defined prerequisites/costs with cycles/unknown IDs/duplicate rules rejected. Server configuration chooses the policy; client data never decides access.

## Proposed progression ladder (draft balance)

| Stage | Book services | Meaningful requirement types |
|---|---|---|
| Initiate | Archive, source reading, planning, requirement previews, intro research | Basic book ownership; do not lock every way to begin progression |
| Apprentice market | Novice book-market offers, wishlist and relevant barter previews | Intro research objective plus a small explicit material cost |
| Researcher | Higher profession tiers and selected relic commissions | Distinct verified discoveries/casts plus actual field participation; tier-specific unlocks |
| Artificer | Book anvil: rename/repair/combine under native rules | Practical equipment/research task and an explicit service-unlock cost |
| Enchanter | Book enchanting under native enchantment rules | Further research/trial evidence and construction/material progression |
| Archivist | #26 vault access, then increasing crystal capacity | Memory Crystal/network infrastructure plus earned storage unlock |
| Ritualist | Advanced logistics and ritual autocrafting | Accepted expedition/equipment milestones and infrastructure; no automatic completion from stocked materials |

Avoid grind-only repeated casts or buying/selling loops as the sole progression requirement. Practical trials need demonstrated supported outcomes; unsupported native mechanics must say integration needed. Keep Insight, XP, ink, lapis, repair ingredients and machine power distinct. Exact thresholds/costs remain a balance decision, not installed values.

## Server enforcement and UI

Show locked features rather than making them mysteriously disappear. Each entry explains prerequisites, server-confirmed current progress, required materials, cost, native restrictions and the next useful action. Preview is read-only. Claim/unlock requests carry exact feature/rule revision and expected terms, use authenticated player/owned-book lookup, and are idempotent. Revalidate materials, access, XP where relevant and rule identity immediately before mutation. Unlock atomically within its documented storage/consumption boundaries; separate world/player save files are not automatically crash-atomic.

Gate shared service boundaries, not only buttons. For book-market trades, reject before generating/mutating market state or taking payment; both original-item and Insight payments require permission. Gate snapshots, profession/tier enumeration, commissions and direct transaction packets with the same feature policy, returning an explicit locked reason. Preserve permission/price/token validation after unlock. Normal villagers' trade tables, restocking and professions are not touched.

Read-only Archive, planning, source guidance and a requirement browser must remain available early enough to avoid dead-end progression. Existing items can be inspected without granting a locked repair/enchant/storage service. Planner readiness is not an unlock or entitlement.

## Native book anvil/enchanting design

Use real server-backed menus with real input/output slots, not a text box that grants an arbitrary item or enchantment. Preserve native item/enchantment compatibility, repair/prior-work/XP rules, ingredient counts and crafting hooks. Optional-provider restrictions remain authoritative. Validate selection, XP, inputs, expected output and menu session on output-taking; changing a preview cannot consume or grant items. Handle close/disconnect/death/overflow without duplicated or orphaned inputs.

For enchanting, preserve native choices/seed behavior and actual XP/lapis costs; refreshing or reopening cannot become free rerolling. Whether book enchanting requires nearby physical infrastructure/bookshelf power or an earned magical equivalent must be an explicit rule, not inferred from how many spells the book knows. For anvils, keep native repair/rename/combination semantics and explicitly define any allowed deviation. Read-only unlock previews may explain these rules but cannot pretend the menus work before implementation.

## Acceptance gates

Test brand-new/current test players starting without service entitlements; copied books and another player's UUID; server restart; retained unlocks after log eviction; rule reload/revision/cycle rejection; forged direct packets; both payment modes; tier restrictions; repeated unlock claims; changed materials/XP; failed consumption; future storage; menu close/disconnect/death; output replay; provider removal; enchanting rerolls; native anvil rules; and ordinary world services remaining unaffected. Then verify actual UI, multiplayer and gameplay in Yay Test Pack and Magic Play Test. No completion claim before those flows are usable and accepted.
