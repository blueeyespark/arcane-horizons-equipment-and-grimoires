# Index unlock coverage ? 5.6.168

**Archive and Progress are the free base.** Learning from sources, equipping, casting, practising and ordinary spell-level upgrades remain usable before the Index. The Index still requires 10 distinct unlocked spells and four individual spells at Mastery Rank 5.

Each entry below has an explicit route. Paid features offer their item recipe **OR** Insight; no automatic fallback. An automatic entry inherits its prerequisite rather than charging a second fee. Grants belong to the player/world and persist independently of book copies. Existing stored items, research, plans and preferences are retained. New feature purchases are not grandfathered.

## All 27 sidebar entries

| # | Entry | Prerequisite | Unlock route |
| --- | --- | --- | --- |
| 1 | Overview | Earned Index | Unlocked with the Index |
| 2 | Source Library | Earned Index | 2 paper + 1 amethyst shard OR 25 Insight |
| 3 | Casting Loadout | Earned Index | 2 paper + 1 amethyst shard OR 25 Insight |
| 4 | Statistics | Earned Index | 2 paper + 1 amethyst shard OR 25 Insight |
| 5 | Insight Shop | Earned Index | 1 emerald + 4 amethyst shard OR 100 Insight |
| 6 | Spell Archive | Earned Index | 2 paper + 1 amethyst shard OR 25 Insight |
| 7 | Advancement | Earned Index | 2 paper + 1 amethyst shard OR 25 Insight |
| 8 | Relic Ledger | Earned Index | 4 amethyst shard OR 75 Insight |
| 9 | Field Notes | Earned Index | 4 paper + 2 amethyst shard OR 75 Insight |
| 10 | Observed Bestiary | Field Notes | 1 spyglass + 2 amethyst shard OR 100 Insight |
| 11 | Arcane Case Files | Field Notes | 1 book + 4 amethyst shard OR 125 Insight |
| 12 | Rumors & Leads | Field Notes | 4 paper + 2 amethyst shard OR 75 Insight |
| 13 | My Places | Field Notes | 1 map + 2 amethyst shard OR 75 Insight |
| 14 | Expeditions | Field Notes | 1 compass + 8 amethyst shard OR 200 Insight |
| 15 | Research Contracts | Field Notes | 1 book + 4 amethyst shard OR 100 Insight |
| 16 | Practical Trials | Research Contracts | 1 target + 4 amethyst shard OR 150 Insight |
| 17 | Training Chamber | Practical Trials | 1 target + 4 iron ingot + 4 amethyst shard OR 200 Insight |
| 18 | Cooperative Research | Research Contracts | 2 book + 8 amethyst shard OR 200 Insight |
| 19 | Mentorship | Cooperative Research | 1 experience bottle + 8 amethyst shard OR 250 Insight |
| 20 | Arcane Storage | Earned Index | Open workshop; Vault uses chest + 8 amethyst OR 200 Insight. Crafting/Smithing/Anvil retain their own prerequisites and payments. |
| 21 | Spell Notebook | Earned Index | 1 book + 2 amethyst shard OR 75 Insight |
| 22 | Shared Library | Spell Notebook | 1 bookshelf + 4 amethyst shard OR 150 Insight |
| 23 | Relic Appraisal | Relic Ledger | 8 amethyst shard + 2 paper OR 100 Insight |
| 24 | Artifact Restoration | Relic Appraisal | 1 anvil + 8 amethyst shard OR 250 Insight |
| 25 | Showcase | Trophies & Titles | 1 item frame + 2 amethyst shard OR 75 Insight |
| 26 | Trophies & Titles | Research Contracts | 4 paper + 2 amethyst shard OR 50 Insight |
| 27 | Build Planning | Earned Index | 8 paper + 4 amethyst shard OR 100 Insight |

## Deeper tools

| Tool | Prerequisite | Unlock route |
| --- | --- | --- |
| Villager Market | Insight Shop | 4 emerald + 4 amethyst shard OR 100 Insight |
| Relic Orders | Insight Shop | Follows prerequisite automatically |
| Wishlist & Restocks | Insight Shop | 4 paper + 2 amethyst shard OR 50 Insight |
| Special Orders | Relic Orders | 2 emerald + 4 amethyst shard OR 150 Insight |
| Trade & Price Journal | Insight Shop | Follows prerequisite automatically |
| Barter Planner | Villager Market | Follows prerequisite automatically |
| Market Reputation | Insight Shop | Follows prerequisite automatically |
| Reclaim & Slot Undo | Insight Shop | Follows prerequisite automatically |
| Upgrade Route Planner | Equipment Comparison | 8 amethyst shard OR 100 Insight |
| Equipment Comparison | Build Planning | 4 iron ingot + 2 amethyst shard OR 75 Insight |
| Acquisition Planner | Build Planning | Follows prerequisite automatically |

## Enforcement and boundaries

- Click any locked sidebar entry or deeper page to see its requirements and selected payment. Use the prerequisite button to open the parent unlock page. After purchasing, choose OPEN FEATURE.
- Item recipes use plain inventory ingredients; named/tagged/equipped items are kept. Insight payment uses only the addressed carried/equipped Grimoire. Lectern access can use items.
- The server checks the Index, feature ownership, prerequisites, addressed book, revision, price and payment. Child market modes, upgrade-goal edits and Showcase edits have explicit checks.
- Overview opens with the Index. Storage has no duplicate chapter fee: its actual services retain their existing purchases. Trade history, reputation, reclaim and acquisition helpers inherit their named parent.
- Field/ledger/adversary/compatibility inspection commands follow the corresponding feature for ordinary players. Operators retain diagnostics and authoring access. Legacy give_master/test_spell debug commands now require operator permission. Base pages/absorb and combat loadout profile controls remain usable.
- Saved feature grants use stable names, not tab positions. Future/unknown/malformed data is preserved read-only rather than silently reassigned or discarded.
- Passive evidence can still be recorded while a page is locked; unlocking the page does not fabricate, erase or replay evidence. Native foreign-mod progression remains authoritative.
- Locks do not imply unfinished features are built. Higher storage tiers, enchanting, furnaces and storage-fed crafting remain unfinished.
- Live full-pack visuals, keyboard navigation, recipe-overlay interaction and real multiplayer acceptance remain pending. All clients/server must use 5.6.168, protocol 84.

## Focused tester pass

1. Fresh player: Archive/Progress, learning/equipping/casting work. Index requires the existing 10/four-Rank-5 milestone.
2. After earning Index access, open every sidebar entry. Overview opens; locked paid entries show their cost. Storage shows its native service requirements.
3. Follow prerequisite buttons through Contracts ? Trials ? Training and Notebook ? Shared Library; no cycle or permanently disabled valid purchase should occur.
4. Buy one feature with items and another with Insight. Verify only the chosen payment is spent once; repeat clicks/refresh/relog/reload must not charge again.
5. Try insufficient funds, named ingredients, stale purchases, wrong book and missing prerequisite. Nothing should be spent or silently substituted.
6. Visit Wishlist, Special Orders, Upgrade Route Planner, Equipment Comparison and Showcase through their deeper buttons. Their requirements must open from those routes too.
7. Before buying the relevant feature, test packet/command shortcuts: no player feature action should execute. Operator authoring access remains explicit.
8. Check another player/world and a copied book: feature purchases must not transfer.
9. Return from a parent unlock page, REFRESH if needed, buy the child, and choose OPEN FEATURE. Repeat with window/GUI scale changes and the usual overlays.
10. Recheck lectern retrieval, native vault/Archive item custody and existing data after unlocking the pages again.

Automated validation covers graph reachability, payments/replays, player scoping, persistence, packets and command permissions. Abrupt process-kill atomicity across Minecraft inventory and world SavedData save paths is not certified.
