# Unified existing unlock system ? 5.6.167

## Rules currently implemented

| Feature | Prerequisite | Item payment | Insight alternative |
| --- | --- | --- | --- |
| Arcane Index | 10 distinct unlocked spells AND 4 individual spells at Mastery Rank 5 | None | None ? this milestone cannot be bought |
| Personal Vault + starter Archive access | Earned Index | 1 plain chest + 8 plain amethyst shards | 200 |
| Crafting workspace | Personal Vault | 1 crafting table + 4 iron ingots + 4 amethyst shards | 150 |
| Smithing workspace | Crafting | 1 smithing table + 8 iron ingots + 8 amethyst shards | 400 |
| Anvil workspace | Crafting | 1 anvil + 8 iron ingots + 8 amethyst shards | 400 |

The player chooses ITEMS or INSIGHT, then holds Shift and clicks UNLOCK. One route is paid; missing funds never cause a fallback to items. Prices are fixed in the shared BookUnlockRules catalogue for this release. Successful service grants remain per player/world. Existing item-paid grants remain valid and are not charged again.

The Index milestone is still required with either workshop payment. Source learning, equipping, casting and practice remain available through the main Archive/Progress pages before the Index is earned. Other existing Index chapters currently inherit the Index milestone; this release does not add separate paid locks to all 25 chapters.

Insight is debited only from the specifically addressed carried/equipped Grimoire. A book merely sitting on a lectern does not authorize charging its Insight. At a lectern use item payment, or retrieve/carry the book and choose Insight. Material payment uses the existing plain-inventory-item rules; named, tagged or equipped ingredients are not consumed.

Archive and the native 54-slot vault remain separate stores. This release adds no higher capacity, enchanting, furnace, or automatic storage-fed crafting.

## Tester checklist

1. With Index locked, try both workshop payments: neither bypasses the 10-spell/four-Rank-5 milestone.
2. After earning Index access, unlock Vault with a chest and eight amethyst: Insight stays unchanged.
3. With a fresh owner, choose Insight for Vault: exactly 200 is debited from the addressed book, and the chest/amethyst stay intact.
4. With 199 Insight and all item ingredients, choose Insight: nothing is spent, and Vault remains locked.
5. With plenty of Insight, attempt Smithing/Anvil before Crafting: no spend and no grant.
6. Mix item and Insight payments along Vault ? Crafting ? Smithing/Anvil. Check each exact price and one server-owned grant.
7. Repeat clicks, refresh, retry after a stale snapshot, and open an already owned service: no second charge.
8. Carry two Grimoires with different balances. The addressed one alone can pay; the other balance stays unchanged.
9. Place a book on a lectern: Insight payment should be unavailable. Item payment should remain possible after prerequisites. Check held-book return and storage custody.
10. Relog/reload and verify owned grants, item counts and Insight. Inspect the Research Ledger for one new service-unlock record and the book Insight history for its debit.
11. Unknown/read-only financial or storage data must remain preserved; no unlock purchase should proceed.
12. Repeat at the supported GUI scales/window sizes and with the usual recipe overlay. Live visual/full-pack/multiplayer acceptance remains pending.

Automated checks cover live validation and replay rejection. Inventory/book tags and world SavedData use Minecraft's separate save paths; abrupt process-kill transactional atomicity is not certified by these tests.
