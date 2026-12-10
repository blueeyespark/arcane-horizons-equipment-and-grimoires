# Villager trade research and book-market repair

Date: 2026-10-21. Target: Minecraft Java 1.20.1, Forge 47.4.10.

## Scope and evidence

The user's custom rule applies to the Master Grimoire market only. When a row sells out, replace that row from the same profession and the same level. Native inputs remain a payment option; Insight is an explicit alternative for the whole transaction, not an additional charge or an automatic fallback. Ordinary villagers must keep their existing behavior.

Primary implementation evidence was read from the installed, official-mapped Forge source archive:

`C:/Users/YOUR_USERNAME/.gradle/caches/forge_gradle/minecraft_user_repo/net/minecraftforge/forge/1.20.1-47.4.10_mapped_official_1.20.1/forge-1.20.1-47.4.10_mapped_official_1.20.1-sources.jar`

Classes inspected: `VillagerTrades`, `AbstractVillager`, `Villager`, `VillagerData`, `WorkAtPoi`, `MerchantOffer`, and `MerchantResultSlot`. The archive is read in memory; Minecraft source is not redistributed in this project.

Online primary references:

- [Forge VillagerTradesEvent](https://github.com/MinecraftForge/MinecraftForge/blob/1.20.x/src/main/java/net/minecraftforge/event/village/VillagerTradesEvent.java): registration is profession/level based, and mods may append factories at server startup. The live registered pools, not a hard-coded vanilla catalog, are the integration point.
- [Mojang Java 1.20.2 release notes](https://www.minecraft.net/en-us/article/minecraft-java-edition-1-20-2) and [23w31a](https://www.minecraft.net/en-us/article/minecraft-snapshot-23w31a): the later biome-based rebalance was optional experimental content. It must not be silently substituted for this pack's Java 1.20.1 trades.

## Full vanilla pool inventory

These are factory entries, not the number of possible enchanted outcomes. They do not include Forge runtime additions from Yay Test or the stress pack. Nitwits/unemployed villagers are not trading professions; wandering traders have separate common/rare pools.

| Profession | Novice | Apprentice | Journeyman | Expert | Master | Total |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Farmer | 5 | 3 | 2 | 7 | 2 | 19 |
| Fisherman | 4 | 3 | 2 | 1 | 2 | 12 |
| Shepherd | 5 | 37 | 21 | 22 | 1 | 86 |
| Fletcher | 3 | 2 | 2 | 2 | 3 | 12 |
| Librarian | 3 | 3 | 3 | 4 | 1 | 14 |
| Cartographer | 2 | 2 | 2 | 17 | 1 | 24 |
| Cleric | 2 | 2 | 2 | 3 | 2 | 11 |
| Armorer | 5 | 4 | 5 | 2 | 2 | 18 |
| Weaponsmith | 3 | 2 | 1 | 2 | 1 | 9 |
| Toolsmith | 5 | 2 | 5 | 3 | 1 | 16 |
| Butcher | 4 | 3 | 2 | 1 | 1 | 11 |
| Leatherworker | 3 | 3 | 2 | 2 | 2 | 12 |
| Mason | 2 | 2 | 7 | 33 | 2 | 46 |
| Total | | | | | | 290 |

13 professions, 65 profession-level pools, 290 factories. Reproduce with:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\inspect_villager_trade_pools.ps1
```

The process-scoped execution-policy option does not change the machine's execution policy. The script is read-only and does not launch Minecraft.

## What vanilla actually does

1. Each newly reached career level selects up to two different factory indexes from its level's array. A factory produces a concrete `MerchantOffer`. Previous career offers remain available as the villager levels up. Career XP thresholds are 0, 10, 70, 150, 250.
2. An offer includes both input stacks, result stack, NBT, uses, maximum uses, villager XP, demand, and price multiplier. A factory is not synonymous with an item: one enchanted-book factory can generate many enchantment/level variants.
3. Exhaustion is `uses >= maxUses`. Normal restocking resets uses on the same offers; it does NOT replace the products or reroll their enchantments. Workstation AI and daily limits govern ordinary villagers. A virtual half-day schedule is a custom book rule, not a reproduction of that AI.
4. Vanilla changes demand when restocking: `newDemand = oldDemand + 2 * uses - maxUses`. First-input count then incorporates nonnegative demand pressure and special price differences, clamped to 1..item maximum stack size. Second input and result counts do not receive that demand adjustment.
5. Reputation, curing, and Hero of the Village influence a real merchant's special price differences. The virtual book must not fabricate those social discounts or modify an NPC's gossip.
6. Both original inputs are required. Vanilla input matching includes required-NBT subset semantics; matching only item IDs loses named books, potion requirements, and modded data. Multiple inventory stacks may collectively cover a cost, but both costs must be planned before anything is removed.
7. Wandering traders choose five common and one rare listing, not Novice through Master levels.

## Librarian: the user's example is correct for 1.20.1

| Tier | Registered alternatives |
| --- | --- |
| Novice | 24 paper -> 1 emerald; enchanted book for emeralds + ordinary book; 9 emeralds -> bookshelf |
| Apprentice | 4 books -> emerald; enchanted book; emerald -> lantern |
| Journeyman | 5 ink sacs -> emerald; enchanted book; emerald -> 4 glass |
| Expert | 2 writable books -> emerald; enchanted book; 5 emeralds -> clock; 4 emeralds -> compass |
| Master | 20 emeralds -> name tag |

An enchanted-book factory picks a tradeable registered enchantment and then a level within its min/max range. Base emerald price is `2 + random(5 + 10*level) + 3*level`, doubled for treasure enchantments and capped at 64. Thus vanilla Mending I can occur at Novice, for 10..38 emeralds plus one ordinary book, with 12 uses. The later experimental biome/master restrictions are not the ordinary 1.20.1 rule.

Our existing slot-upgrade trade event separately adds a Master librarian offer. That pre-existing normal-villager addition is not new rotation behavior and remains unchanged by this repair.

## Random and world-sensitive factories

- Enchanted equipment uses enchantment power 5..19, with the non-treasure enchant-item path and a price incorporating that power. Preserve the exact resulting enchantment NBT.
- Leather armor may carry dye NBT. Suspicious stew carries effects. Tipped arrows carry potion data and can require two inputs. Item names alone cannot represent these offers.
- Villager-type-dependent factories need `VillagerDataHolder`. Passing a Player can return null or fail, even when the actual trade is valid.
- Explorer maps require a ServerLevel and structure search, and allocate map data/IDs. A seeded random source does not make repeated map creation a pure operation. Persist the concrete offer and never call that factory again merely to render or purchase it.
- Third-party factories may assume additional NPC/world state. An unspawned, unticked Villager supplies standard profession, level, biome type, and ServerLevel context, but cannot guarantee arbitrary third-party factory compatibility. Failed/null listings must be skipped safely, not replaced with guessed foreign items.

## Audit findings in the previous market

| Finding | Consequence | Repair |
| --- | --- | --- |
| Client generated offers from its Player, server regenerated them at checkout | Stateful/NPC-dependent offers missing or inconsistent | Server stores exact MerchantOffer NBT; display-only snapshots |
| Final purchase marked offer retired, but no replacement was generated | UI claimed replacement while only hiding a row | Replace the exhausted physical row from its exact tier |
| Whole-profession generation existed but was not called in real checkout | Previous test did not demonstrate actual row replacement | Integration tests call production purchase service |
| Up to eight variants per factory received independent stock | Oversupply and misleading factory/row identity | One concrete variant per active row |
| Currency outputs were discarded and payment was Insight-only | Paper/books/iron -> currency trades unavailable | Both trade directions and native two-input payment |
| Demand rose per purchase and all rosters regenerated each half-day | Did not match native demand timing; unrelated offers changed | Demand at restock; retain exact unsold results and stable slots |
| No explicit payment mode | Could not honor the user's native-input preference | Separate Trade Items and Insight buttons |
| Every reward got an Insight receipt | Native payments would fabricate Insight refunds | Receipt only for actual Insight spending |
| Old tests manually rotated state instead of buying out stock | Claimed behavior not verified through the real path | Same-tier, unrelated-row, stale-token, native payment tests |

## Current repair contract

- The server reads live registered profession-level pools without altering those pools or any real villager's offers. This is not a separate hand-maintained vanilla loot table.
- At most two row slots per profession-level, or five common/one rare for wandering traders. Alternative factories are considered within the same pool. One row stores one result variant with its original inputs and stock.
- Native mode takes both original input costs from normal inventory/offhand, never equipped armor, Curios, or a Master Grimoire. It does not silently fall back to Insight. Missing inputs leave payment and stock untouched.
- Insight mode pays the quoted whole transaction, without additional emerald/material costs. Both modes use the same row and stock.
- On final purchase, only the exhausted row is replaced. Other row tokens, result NBT, uses and tier remain unchanged. A different factory is preferred; rerolling the same randomized factory is a fallback. An identical sole outcome stays sold out until restock.
- Checkout validates a server-held token, and every successful purchase invalidates that token. Old packets cannot accidentally buy a different replacement or repeat the previous purchase.
- Offers survive book NBT serialization/reopening. A half-day restock retains results, applies offer demand update/reset, recalculates quotes, and invalidates old tokens. It does not rerun world/map factories.
- Enchantment/dye/potion/map data remains in the stored offer. Native results preserve their NBT/stackability. Insight results additionally receive the existing refund receipt.
- UI rows are sorted by tier and fixed slot, not by changing price or result name. Search matches displayed results, original inputs, IDs, profession and tier. Buttons have separate hit areas and hover explanations.

## Economy controls and remaining limits

Quotes use exact configured item-ID unit values, both input stacks, output value, enchantment value, and a conservative floor above direct salvage. They no longer add a large arbitrary career-level surcharge to cheap goods. Oversized quotes become native-only rather than being capped into an artificially cheap purchase.

Pack authors can set `master_grimoire.bookVillagerMarket.insightUnitValues` (`mod:item=amount`) and `nativeOnlyItems` (either input or output ID). Unknown items have no universally correct exchange rate. These controls are necessary for foreign currencies/progression objects; a generic scanner cannot prove economic balance for every mod, crafting recipe, loot source, or external shop. Direct buyback protections are not a claim that every multi-step conversion loop in Yay Test is proven absent.

No other mod's progression is unlocked or rewritten by offer generation. Nevertheless, providing a native provider trade through a global book is its own access policy; packs with location/research-locked shops should configure sensitive items native-only or add a specific eligibility adapter. This build does not invent those missing provider-specific unlock checks.

Old `GrimoireData.VillagerMarket` counters are legacy data, not the new state. The replacement uses a separate versioned `VillagerBookMarketV2` store. Existing player mastery, Insight balance, spells, relics and slots are not reset.

## Verification checklist

Automated tests cover stored-offer/NBT reload stability without factory reruns; same-tier sellout replacement; unchanged adjacent rows; explicit native payment and both costs across split stacks; missing-second-input atomic rejection; overlapping NBT requirements; equipped-armor protection; singleton stock/restock/demand behavior; stale-packet rejection; ordinary NPC/global pool isolation; and snapshot/payment packet round trips.

Release 5.6.69: the final production/reobfuscated build succeeded, and all 69 required Forge GameTests passed, including 13 new market regressions. A deliberately failing fixture factory was skipped as expected. The release contains protocol 21, the new snapshot classes, the mixin manifest entry, and matching mod/manifest version metadata.

Command:

```text
gradle build runGameTestServer -PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false
```

SHA-256: `89B2ED848E0C26862C4538A65D57CFA4D2556BBA2549BFD79774B78ABE069A0B`.

Deployed and hash-verified in `magic test/mods`, `yay  test pack/mods` (two spaces in the instance name), and `magic play test/mods`. Each previous 5.6.68 jar was moved to `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.68-before-5.6.69.jar.disabled`. Nothing was deleted; player worlds/saves were not edited. The final active-jar check is separate from the archive integrity check.

In-game visual verification and the complete Yay Test client/server runtime remain separate from the reduced dedicated GameTest harness. The harness excludes Specs, Icy and Echo for their previously documented dedicated-server startup problems; this is not proof that every mod in the friend's pack has been runtime-tested together. Existing third-party tag/loot/version-check warnings remain and did not fail these tests.

Manual acceptance: restart with matching client/server 5.6.69; open Insight Shop -> Villager Market; test paper -> emerald using native items; test Insight payment without losing native items; buy out a Novice row and verify only that same-tier row changes; close/reopen to confirm exact stock persists; test an enchanted result and a world-specific explorer map; verify a regular world's villager retains its offers. Inspect both payment buttons and tooltips at the user's GUI scale. Existing receipts are not retroactively rewritten; the per-item refund correction applies when new purchase/commission receipts are created.
