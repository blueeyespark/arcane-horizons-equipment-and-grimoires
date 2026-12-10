# Storage capacity upgrades - 5.6.172

Open Arcane Storage, expand Storage Tools, then choose UPGRADE STORAGE. The Insight Shop also has a STORAGE UPGRADES shortcut. The compact panel keeps the live terminal underneath it. Select NEXT STEP, +4 TIERS or MAX TIER; inspect the server quote, then hold Shift and purchase. Closing the panel returns to storage.

Upgrades belong to the player in this world. Index access, unlocked Storage and owned Insight Shop access are required. Payment uses Insight from the addressed carried/equipped Grimoire; a lectern alone does not supply payment from an unrelated book. Server checks current capacity, revision, price, balance and access. Stale, duplicate, owned-tier and downgrade purchases do not charge.

All prices below are cumulative investment from the starter. A purchase costs only the difference from the owned tier. Small steps and one large jump to the same tier cost the same total. These permanent upgrades have no resale/refund or reputation discount.

| Tier | Item capacity | Exact variants | Metadata budget | Cumulative Insight |
| --- | ---: | ---: | ---: | ---: |
| 4K | 4,096 | 128 | 512 KiB | 0 |
| 8K | 8,192 | 256 | 1,024 KiB | 200 |
| 16K | 16,384 | 512 | 2,048 KiB | 450 |
| 32K | 32,768 | 1,024 | 2,048 KiB | 900 |
| 64K | 65,536 | 2,048 | 2,048 KiB | 1,800 |
| 128K | 131,072 | 2,048 | 2,048 KiB | 3,000 |
| 256K | 262,144 | 2,048 | 2,048 KiB | 5,000 |
| 512K | 524,288 | 2,048 | 2,048 KiB | 8,500 |
| 1M | 1,048,576 | 2,048 | 2,048 KiB | 14,000 |
| 2M | 2,097,152 | 2,048 | 2,048 KiB | 24,000 |
| 4M | 4,194,304 | 2,048 | 2,048 KiB | 40,000 |
| 8M | 8,388,608 | 2,048 | 2,048 KiB | 65,000 |
| 16M | 16,777,216 | 2,048 | 2,048 KiB | 100,000 |
| 32M | 33,554,432 | 2,048 | 2,048 KiB | 160,000 |
| 64M | 67,108,864 | 2,048 | 2,048 KiB | 250,000 |
| 128M | 134,217,728 | 2,048 | 2,048 KiB | 450,000 |
| 256M | 268,435,456 | 2,048 | 2,048 KiB | 800,000 |
| 512M | 536,870,912 | 2,048 | 2,048 KiB | 1,400,000 |
| 1G | 1,073,741,824 | 2,048 | 2,048 KiB | 2,400,000 |

K/M/G use binary units. These are item counts, not AE2 cell bytes. Variant and metadata limits remain independent; an item-capacity upgrade does not permit unlimited unique NBT. The terminal still sends bounded 54-entry pages and withdraws ordinary legal stacks.

Archive schema 1 saves migrate to schema 2 at the existing 4K starter, preserving exact item samples, entry IDs, counts and revision. Unsupported or invalid data remains preserved read-only. This does not merge the separate native 54-slot Vault. Upgrades never erase or rewrite stored item metadata. Matching client/server protocol 86 is required. Ordinary save persistence is covered; hard-kill atomicity across independent game save files is not guaranteed.

## Tester checks

1. Try a small step and a larger jump; verify charged difference, displayed capacity, persistence after reload and unchanged exact item variants.
2. Test low funds, locked Shop, a lectern without a carried payment book, rapid repeat clicks and two concurrent sessions. No rejected request should spend Insight.
3. Open/close the upgrade panel with crafting ingredients or a carried cursor stack. Return to the same live terminal and verify conservation. Check small GUI scales, recipe overlays, moved tabs and shaders.
4. Confirm old 4K data and the separate Vault remain accessible. Test search, scrolling and legal withdrawals after upgrading.

Automated verification: 1,708 required GameTests passed in the final isolated fixture; production Mixin checks passed four selectors and four direct calls. Live client visuals, input and full-pack multiplayer acceptance remain pending. Anvil/Smithing still use separate native menus. Enchanting, furnaces, automatic storage-fed crafting, fluids and automation remain unfinished.
