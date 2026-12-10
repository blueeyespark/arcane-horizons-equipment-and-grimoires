# Repeatable storage expansions - 5.6.173

All 19 sizes can now be purchased multiple times. Each purchase adds its stated number of items to your current capacity; it does not replace your storage with that size. The original 4K starter is retained. Example: 4K starter + 16K + 16K = 36K capacity. You can buy a smaller expansion after a larger one.

Open Arcane Storage > Storage Tools > UPGRADE STORAGE, or use the Insight Shop shortcut. The arrows browse all 19 sizes; SMALL: 4K, MEDIUM: 1M and LARGE: 1G are shortcuts. The panel shows current capacity, selected addition, resulting capacity, server price and available Insight. Hold Shift and buy; the same size stays selected so you can buy it again. Each newly confirmed purchase is charged separately. A repeated stale request is rejected without charging.

| Expansion per purchase | Insight per purchase |
| --- | ---: |
| +4K | 100 |
| +8K | 200 |
| +16K | 450 |
| +32K | 900 |
| +64K | 1,800 |
| +128K | 3,000 |
| +256K | 5,000 |
| +512K | 8,500 |
| +1M | 14,000 |
| +2M | 24,000 |
| +4M | 40,000 |
| +8M | 65,000 |
| +16M | 100,000 |
| +32M | 160,000 |
| +64M | 250,000 |
| +128M | 450,000 |
| +256M | 800,000 |
| +512M | 1,400,000 |
| +1G | 2,400,000 |

K/M/G/T use binary item counts: 1K = 1,024 items. Account capacity is bounded at 1T (1,099,511,627,776 items). A purchase that would exceed that limit is refused before payment. These are direct permanent player/world expansions, not physical storage disks. Prices are fixed per size; the previous release's cumulative tier-difference pricing no longer applies. There is no resale, refund or reputation discount.

The exact-variant allowance grows with total capacity: 128 at 4K, 256 at 8K, 512 at 16K, 1,024 at 32K, then 2,048 at 64K and above. Metadata stays separately bounded at 512 KiB / 1 MiB / 2 MiB. Buying small expansions repeatedly also grows those allowances as total capacity crosses their thresholds. Item capacity does not remove the independent variant/metadata limits. Server pages remain bounded at 54 entries and withdrawals remain legal native stacks.

Index, Storage and Insight Shop access are still required. Insight comes from the addressed carried/equipped book; a lectern alone cannot charge an unrelated book. The Index still requires 10 distinct spells and four Rank-5 spells. Opening and quoting do not spend anything.

Archive schema 1 and 2 saves migrate to schema 3. Existing paid capacity, entry IDs, counts, item metadata and revisions are preserved. Purchases add capacity without changing contents. The separate native 54-slot Vault remains separate. Malformed/unsupported data is preserved read-only. Downgrading to an older jar after schema-3 saves is unsupported; keep ordinary world backups. Independent game-save files do not provide a hard-kill atomicity guarantee.

## Test focus

1. Buy each desired size twice. Verify one fixed debit and one capacity increase per fresh confirmation. Try a smaller size after buying a large expansion.
2. Check current/after-purchase counts, sort, search, scrolling, save/reload and ordinary 64-stack withdrawals. Existing metadata variants must stay separate.
3. Try insufficient funds, locked access, rapid duplicate clicks, an old quote, another player's account and lectern-only payment. Rejections must not spend Insight.
4. Open/close the popup with real crafting inputs and a cursor stack, then test moved tabs at several GUI scales. The original live menu must remain usable.

Automated verification: all 1,714 required tests passed, including every size bought twice, old upgraded-save migration, stale repeat requests, mixed expansions, the final 1T boundary, malformed saves and counts above signed-int range. Packaged production checks passed four vanilla selectors and four direct calls. Live full-pack GUI/input and multiplayer acceptance remain pending.

Anvil/Smithing still use separate native menus. Enchanting, furnaces, automatic storage-fed crafting, fluids and automation remain unfinished.
