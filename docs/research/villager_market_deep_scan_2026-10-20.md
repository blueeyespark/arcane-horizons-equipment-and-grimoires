# Villager Market multi-pass deep scan — Forge 1.20.1

## Pass 1: vanilla selection and progression

Vanilla professions expose level-indexed factory arrays, but a villager does not receive the entire array. The normal selection path chooses two listings at each unlocked level. The wandering trader separately selects five common and one special listing. Arcane Horizons previously exposed every factory and therefore bypassed the scarcity encoded by those pools.

Decision: use a deterministic player/profession/level/half-day roster with vanilla-sized selections. Preserve levels 1–5 and the registered Forge arrays instead of hardcoding professions.

## Pass 2: random enchanted offers

Enchanted-book and enchanted-equipment factories construct concrete `MerchantOffer` stacks from random state. Item ID alone is not an offer identity: enchantment IDs, levels, damage and other NBT can differ. The earlier market sampled up to 48 outcomes from every factory, producing thousands of entries and making rare rolls effectively guaranteed.

Decision: retain a bounded set of distinct rolls for a selected factory. Each retained roll keeps complete NBT, its own transaction ID and its own stock. Buying one roll cannot advance to or consume another.

## Pass 3: stock, restocking, demand and reputation boundaries

`MerchantOffer` carries uses, maximum uses, demand, special-price adjustment, price multiplier and villager XP. A real villager can restock at its workstation up to twice per day and applies gossip/reputation pricing. An entity-free market has no legitimate villager gossip or workstation owner.

Decision: preserve max uses, XP, demand and price-multiplier evidence; enforce uses on the server; rotate/reset on half-day cycles. Do not fabricate reputation or claim to be a live villager. Prices include the registered offer metadata but remain an explicitly separate Insight conversion.

## Pass 4: direction and exploit audit

Many profession entries are buy orders: the villager consumes crops/materials and returns emeralds or another currency. Turning those around into Insight purchases creates currency from nothing and duplicates the easiest vanilla emerald loops.

Decision: currency-result buy orders are excluded from the Insight purchase path. A future exchange screen may support them only by consuming the exact physical inputs server-side. Both original input stacks remain visible for legitimate sale offers.

## Pass 5: modded Forge compatibility

Forge and pack mods can add professions, append factories, use two inputs, return NBT-heavy equipment, use non-emerald currencies, or throw when a factory expects a specific entity subtype. Static vanilla tables are insufficient.

Decision: enumerate the live profession registry and trade maps, isolate each factory failure, value both inputs, retain complete stacks, reject the Master Grimoire, and reconstruct the exact offer on the logical server before charging the player.

## Pass 6: persistence and UI audit

Client-only rows are not transaction authority. Search, sorting, scrolling and a restock boundary can otherwise make the clicked row stale.

Decision: transaction IDs bind profession, level, listing, roll, price, stock metadata and all stack/NBT signatures. The server reconstructs and compares the transaction. Client caches clear at roster boundaries. The UI reports stock, tier, original inputs, XP and price sensitivity, while the Research Ledger records the exact fulfilled order.

## Remaining intentional boundary

Arcane Horizons catalogs registered trade factories; it does not clone one physical villager's saved offers, biome, gossip, cures, workstation access or live demand history. Entity-owned custom merchants remain authoritative to their own mods.
