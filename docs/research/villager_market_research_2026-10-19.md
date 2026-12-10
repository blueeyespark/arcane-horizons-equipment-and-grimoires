# Villager Market research — Forge 1.20.1

## Scope

The Arcane Horizons market is an entity-free, server-authoritative catalog of the trade factories registered in `VillagerTrades.TRADES`. It does not replace villagers, mutate their offers, bypass another mod's progression state, or assume emeralds are the only currency.

## Verified 1.20.1 behavior

- A villager profession owns level-indexed trade pools. Individual trade factories select concrete `MerchantOffer` results, and many factories use randomness.
- Librarian enchanted books and enchanted armorer/toolsmith/weaponsmith equipment may therefore differ in enchantment, level, price and NBT even when they originate from the same registered listing.
- Normal Java 1.20.1 does not use the later experimental biome-specific librarian rebalance. Mojang introduced that experiment for 1.20.2 and explicitly states that it has no effect unless enabled.
- Forge mods can add professions and trades at runtime. The market must enumerate the live registry and trade map rather than maintain a hardcoded vanilla table.
- A `MerchantOffer` may have two input stacks and any output stack. Modded packs can use coins, tokens, diamonds or other currencies, so conversion must value both inputs without rewriting the original offer.

References:

- Mojang, Java Edition 1.20.2 release notes, Villager Trade Rebalance: https://www.minecraft.net/article/minecraft-java-edition-1-20-2
- Minecraft Wiki, Trading mechanics and profession trade tables: https://minecraft.wiki/w/Trading
- Forge 1.20.1 event documentation: https://docs.minecraftforge.net/en/1.20.1/concepts/events/
- Forge 1.20.1 `TradeWithVillagerEvent`: https://mcstreetguy.github.io/ForgeJavaDocs/1.20.1-47.1.0/net/minecraftforge/event/entity/player/TradeWithVillagerEvent.html

## Implemented compatibility contract

1. Discover all currently registered professions with trade pools, including modded professions.
2. Sample randomized factories with player-, profession-, level-, listing- and roll-stable seeds.
3. Keep unique result/input/NBT combinations and stop sampling after repeated duplicates, with a strict bounded maximum.
4. Present every retained variant as its own row and cache the snapshot for the open screen.
5. Bind checkout to profession, level, listing, roll, result, both inputs, NBT and Insight price.
6. Regenerate and validate the exact transaction on the logical server before spending Insight.
7. Preserve the purchased result's complete stack data and record the order in the Research Ledger.
8. Reject Master Grimoire/progression-master items even if a third party accidentally registers one as a trade.
9. Isolate broken third-party factories so one exception cannot remove every profession from the market.
10. Keep all integrations soft: no villager or magic mod becomes a new hard dependency.

## Balance decisions

Insight conversion includes both original inputs, output value, profession level, item rarity, equipment value, modded provenance and enchantment count/levels. This prevents a highly enchanted diamond or modded armor result from costing the same as its unenchanted base item. The original currency and offer are always shown for provenance; Arcane Horizons does not claim the converted price is the foreign mod's native economy.
