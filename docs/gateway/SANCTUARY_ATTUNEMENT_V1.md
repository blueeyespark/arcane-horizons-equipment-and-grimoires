# Forgotten Realm — first nine-school sanctuary offering trial

**Source branch:** `experimental`. **Candidate:** `5.1.0-realm.18-dev`, not installed in New Magic Mod Pack. This is a first real gameplay step after charging the proper runestone, not a claim that the nine full dungeons, bosses or Academy are finished.

## How the current trial works

1. Explore the nine theme biomes and find their specific sanctuary forecourts. The true sanctuary uses a carved pedestal and four matching obelisks, separate from the home Gateway.
2. Discover/obtain the matching original Iron rune and charge the shrine's actual Arcane Horizons runestone through the existing charging mechanism. No other mod's rune item, registry, recipe, or binary is edited.
3. **Demonstrate real magic:** Cast an enabled Iron's Spells spell of this sanctuary's school while standing near its charged altar. The server listens to the actual successful native cast event (including addon spells registered in the same Iron school), verifies the real sanctuary, and records a five-minute proof tied to this exact altar. No Master Grimoire or special cast source is required, but native unlocks and mana restrictions still apply.\n4. At that same charged sanctuary, **sneak and interact with an empty main hand**, holding one school-specific **vanilla** offering in the offhand. The server checks the school, genuine structure, proper charge, player range, valid recent real spell proof and previous attunement.
5. Only on successful validation, consume one offering (unless creative), award 30 XP, play school-agnostic ambient effects and save an attunement flag for that individual player's specific school. Once earned, repeating the trial does not award XP or consume another item.
6. Missing required offering tells the player which material to bring; no automatic reward or bypass.
7. Players can check their eight public school records using `/arcane_horizons academy trials`. The sealed ninth is not revealed there until attuned. This command only reads saved progress; it never grants rewards. New-world terrain, existing saves and other mods are not rewritten.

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

**Important:** A generic Gateway rune or another sanctuary cannot satisfy the spell demonstration. Proof expires after five minutes, cannot transfer across school IDs or altar coordinates, and is consumed after success. This makes the first school trial actually use Iron's magic, not only vanilla item offerings.\n\n**Compatibility:** These **nine legacy sanctuary identities** are a specific ancient academy lore mechanic. Additional addon schools (e.g. Finality) may appear in the Grimoire dynamically but do **not** automatically receive a fake sanctuary puzzle, artwork or bonus. They need intentionally authored adventure content, while retaining a generic catalog/learning fallback.

## Acceptance before promotion to main

- Modern and historical Forge source build, dedicated Gateway GameTests (including all nine item mappings, recent proof expiration and altar isolation), and the 234-JAR locked New Magic startup.
- In survival test actual successful native Iron spell casting from spellbook/Grimoire/compatible addon, declined/uncast spells, charged/uncharged altars, wrong school and five-minute timeout; real offhand debit/no debit, powered vs unpowered rune, mismatched school, non-sanctuary rune, repeated attunement, rejected spectator, invalid/new addon school, return and existing player NBT after world restart/death.
- Worldgen in nine biomes and true visual legibility of entry, obelisks and rune. No modification of the 233 other mod JARs or their configs.
- Later work: authored boss/puzzle trial per school, meaningful research and rewards, balanced progression; no enormous mandatory repetition of nine identical item offerings.

**Status:** source implementation, first-visit academy study guides, native spell proof listener and GameTest mappings committed on experimental; gameplay/client/pack acceptance outstanding.
