# Yay Test Pack deep compatibility batch 05 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **25**
- Raw declared IDs awaiting individual inspection: **146**
- Remaining actionable gameplay/content jars: **about 57**
- Estimated remaining five-mod batches: **about 11–12**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **40**
- Generic registry-safe IDs: **128**

The actionable count excludes obvious libraries, APIs, duplicated bundled IDs, performance/client utilities and Arcane Horizons itself. All detected IDs retain generic registry-safe handling even before individual deep review.

## Bountiful 6.0.4 — deep integration complete

- 299 packaged entries, 153 classes, 2 recipes and 1 loot table.
- Owns bounty boards, serialized bounty/decree data, item/entity/tag/criteria/command objectives, selection packets and completion delivery.
- Arcane Horizons treats bounty documents as progression records, never completes or rerolls them, and never converts their rewards into a second Insight reward.

## BountyCraft 1.1.5 — deep integration complete

- 98 packaged entries, 64 classes and 7 advancements.
- Owns a player capability, daily quest pool, source weights, bosses, structure/advancement objectives, claim packets and emerald rewards.
- Grimoire actions never accept, claim, refresh, track or remove its contracts. Its encounters and payouts remain authoritative.

## Alex's Mobs 1.22.9 — deep integration complete

- 5,222 packaged entries, 1,118 classes, 84 recipes, 139 loot tables, 106 advancements and 256 tag resources.
- Owns creature AI, taming and owner state, spawning, the Animal Dictionary, Transmutation Table, equipment and world acquisition.
- Arcane Horizons excludes its creatures from generic rewards and only permits conventional submitted equipment through exact-stack resale.

## Butchery 4.7.1 — deep integration complete

- 11,783 packaged entries, 4,818 classes, 482 recipes, 981 loot tables, 26 advancements and 331 tag resources.
- Owns carcass block entities, bleeding, draining, skinning, cutting, hanging, workstations and processing yields.
- Carcass contents and processing state are never opened, valued or replayed by the Grimoire. Native recipes and creature rewards remain provider-owned.

## Butchery: Alex's Mobs 1.0.1 — deep integration complete

- 508 packaged entries, 199 classes, 15 recipes, 38 loot tables and 14 tag resources.
- Bridges Alex's Mobs creatures into Butchery carcasses, meat, hides and staged processing procedures.
- Arcane Horizons preserves both provider identities, never replays death/bleeding/skinning procedures and excludes bridge carcasses and materials from equipment buyback.

## Compatibility result

This batch adds explicit optional-provider policies without linking against any foreign class. Bounty progress, creatures and carcass processing remain server-authoritative; conventional equipment continues to use exact-stack validation.
