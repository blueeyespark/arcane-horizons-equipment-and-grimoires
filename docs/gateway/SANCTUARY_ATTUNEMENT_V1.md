# Forgotten Realm — first nine-school sanctuary offering trial

**Source branch:** `experimental`. **Candidate:** `5.1.0-realm.18-dev`, not installed in New Magic Mod Pack. This is a first real gameplay step after charging the proper runestone, not a claim that the nine full dungeons, bosses or Academy are finished.

## How the current trial works

1. Explore the nine theme biomes and find their specific sanctuary forecourts. The true sanctuary uses a carved pedestal and four matching obelisks, separate from the home Gateway.
2. Discover/obtain the matching original Iron rune and charge the shrine's actual Arcane Horizons runestone through the existing charging mechanism. No other mod's rune item, registry, recipe, or binary is edited.
3. At the charged sanctuary, **sneak and interact with an empty main hand**, holding one school-specific **vanilla** offering in the offhand. The server checks the school, genuine structure, proper charge, player range and previous attunement.
4. Only on successful validation, consume one offering (unless creative), award 30 XP, play school-agnostic ambient effects and save an attunement flag for that individual player's specific school. Once earned, repeating the trial does not award XP or consume another item.
5. Missing required offering tells the player which material to bring; no automatic reward or bypass.
6. Players can check their eight public school records using `/arcane_horizons academy trials`. The sealed ninth is not revealed there until attuned. This command only reads saved progress; it never grants rewards. New-world terrain, existing saves and other mods are not rewritten.

| School | Vanilla offering | Rationale |
|---|---|---|
| Fire | Blaze Powder | Heat and arcane combustion |
| Ice | Packed Ice | Frigid, preserved energy |
| Lightning | Copper Ingot | Conduction and storms |
| Holy | Glowstone Dust | Radiant power |
| Blood | Redstone | Vital crimson energy |
| Evocation | Lapis Lazuli | Scholarly enchantment |
| Ender | Ender Pearl | Teleportation and space |
| Nature | Moss Block | Living growth |
| Eldritch (hidden ninth) | Echo Shard | Difficult, secret knowledge |

**Compatibility:** These **nine legacy sanctuary identities** are a specific ancient academy lore mechanic. Additional addon schools (e.g. Finality) may appear in the Grimoire dynamically but do **not** automatically receive a fake sanctuary puzzle, artwork or bonus. They need intentionally authored adventure content, while retaining a generic catalog/learning fallback.

## Acceptance before promotion to main

- Modern and historical Forge source build, dedicated Gateway GameTests (including all nine item mappings), and the 234-JAR locked New Magic startup.
- In survival test real offhand debit/no debit, powered vs unpowered rune, mismatched school, non-sanctuary rune, repeated attunement, rejected spectator, invalid/new addon school, return and existing player NBT after world restart/death.
- Worldgen in nine biomes and true visual legibility of entry, obelisks and rune. No modification of the 233 other mod JARs or their configs.
- Later work: authored boss/puzzle trial per school, meaningful research and rewards, balanced progression; no enormous mandatory repetition of nine identical item offerings.

**Status:** source implementation and GameTest mapping committed on experimental; gameplay/client/pack acceptance outstanding.
