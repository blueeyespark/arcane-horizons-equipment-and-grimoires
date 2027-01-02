> **Historical SEC source record — archived January 1–2, 2027.** Original text preserved below. This is not today's development instruction, balance approval, or verification of runtime claims. Refer to [archive overview](README.md) and current Arcane Horizons roadmap.

# School Equipment Complements

## 3.2.0 — Aqua Compatibility and Orb System Repair

- Replaces the unsafe server-config overwrite with an Arcane Anvil-only bypass of Iron's combined orb limit, preventing the startup crash and allowing different compatible orb families to coexist.
- Caps each school power family at +100%; reaching that cap adds +50% of the matching school resistance (including Travel Optics' Aqua Magic Resistance and Wind Spellbooks' Wind Magic Resistance).
- Caps Mana at +350 Max Mana and Protection at +350% generic Spell Resistance. Neither utility family grants a school mastery bonus.
- Verifies Travel Optics 6.3.0 uses `traveloptics:aqua_spell_power` and `traveloptics:aqua_magic_resist`, and keeps Ocean's Depths conditional so the mod also loads without Travel Optics.

## 3.1.0 — Army of Darkness and Spell Corrections

- Renames Necromantic Wrath to Army of Darkness while retaining its registry ID so existing worlds and scrolls remain compatible.
- Army of Darkness summons sixteen blood-bound undead: exactly twice Raise Dead's level-6 maximum of eight.
- Gaia's Call now summons three 250-health leafy Bramble Guardians instead of Iron Golems. They retain the requested rooting retaliation and attacks.
- Hollow Voice immediately interrupts casting and manifests spectral fangs while applying Poison; it has no Hollow effect and no delayed giant fang phase.

## 3.0.1 — Modpack Crash Hardening

- Makes compatibility mixins fail-soft instead of taking down the entire pack when another addon changes the same Iron UI or Arcane Anvil internals.
- Guards every server-only pinnacle-spell operation with an actual `ServerLevel` check instead of relying on an unsafe cast.
- Restores the manuscripts to Iron's generic Scroll Forge focus tag without adding them to any school-specific focus tag, so they appear in the Scroll Forge but cannot create the unintended rune recipes.
- Verified the optional school identifiers directly from Travel Optics 6.3.0 and Wind Spellbooks 1.0.3.

## 3.0.0 — Pinnacle Spell Implementation and Exact Armor Restore

- Restores the equipped Eldritch Seer armor directly from the supplied 1.2.1 source: the exact `eldritch_seer.png` texture and Iron's Shadow-Walker armor geometry/rendering pipeline.
- Implements the nine core pinnacle spells as active legendary spells, plus conditional Aqua and Wind spells when their school addons are installed.
- Removes every pinnacle manuscript from ordinary school-focus item tags, eliminating the unintended Iron rune recipes while retaining Scroll Forge recognition through a dedicated manuscript hook.
- Keeps the requested `ECE / RMR / ECE` manuscript recipe and makes catalysts rare mob or boss drops rather than craftable items.
- Adds a scoped mossy Gaia Guardian texture to the three 250-health golems summoned by Gaia's Call.

### Implemented pinnacle behavior

- Necromantic Wrath sacrifices health, raises six blood-bound undead, marks targets to heal the caster, and supports a second-cast army collapse.
- Dimensional Shift removes the Portal cooldown, grants a fast intangible magic-only state, collapses used portals in a caster-safe blast, and detonates dimensional fractures when it ends.
- Hollow Voice interrupts casting, poisons and weakens enemies, and manifests immediate spectral fangs with no delayed redundant fang.
- Burning Soul creates a moving damaging inferno, strengthens Fire spells, erupts at its end, then slows and weakens the caster.
- God's Judgement creates a delayed radiant seal that heals and cleanses allies while dealing missing-health and undead-sensitive damage; its central target is hit hardest.
- Gaia's Call summons three mossy 250-health guardians that root enemies when attacking or when struck.
- They Look Back applies The Deep Void's Madness when that optional mod is installed, darkens victims, creates ground-eye particles, and summons six ghosts plus a named allied stalker.
- Raging Maelstrom follows the caster, repeatedly strikes caught foes, and strengthens Lightning spells without a final central bolt.
- Frozen Eclipse follows the caster, darkens and freezes its domain, permits hostile spawning inside it, grants ice armor, and makes frozen kills shatter into nearby damage.
- Ocean's Depths is conditional on Travel Optics and drowns nearby foes; when cast underwater, submerged foes inside ten blocks also take pressure damage.
- Eye of the Storm is conditional on Wind Spellbooks, launches enemies and deflects projectiles without moving, destroying, or picking up blocks.

## 2.1.3 — Arcane Anvil Cap Repair

- Fixes school spell-power orbs being accepted past +100% when Iron represents their percentage as an additive attribute operation.
- The Arcane Anvil now identifies caps by the actual upgraded attribute: spell power +100%, Max Mana +350, and generic Spell Resistance +350%.
- A 21st +5% school power orb is rejected; reaching exactly twenty orbs still grants the matching +50% Magic Resistance mastery bonus.

## 2.1.2 — Armor and Pinnacle Spell Repair

- Restores the original 1.1.2 Eldritch armor appearance when equipped, not only its inventory icons.
- Keeps the armor compatible with Iron's Arcane Anvil and every compatible upgrade-orb family.
- Verifies all nine core pinnacle spells as registered legendary spells and their dedicated manuscripts as Scroll Forge focuses.
- Aqua and Wind pinnacle spells remain conditional on their corresponding optional school addons.

## 2.1.1 — Utility Orb Caps

- Mana Upgrade Orbs can stack to +350 Max Mana (seven orbs).
- Protection Upgrade Orbs can stack to +350% generic Spell Resistance (seventy orbs).
- Utility orbs do not activate the school-mastery resistance bonus.
- School power orb types remain capped at +100% and grant +50% of their matching native Magic Resistance attribute at mastery, such as Ender Magic Resistance.

## 2.1.0 — School Mastery Upgrades

- Removes the three-orb total cap so compatible equipment can use every orb type.
- Caps percentage-based orb types individually at 100%.
- Reaching 100% school spell power grants +50% resistance to that same school.
- Pinnacle manuscripts show and forge only their matching pinnacle spell.
- Restores the preferred 1.1.2 Eldritch armor inventory art.
- Replaces catalyst crafting with rare, themed mob and boss drops.

## 2.0.0 — Pinnacle Spells

Adds nine craftable legendary pinnacle spells for Iron's original schools, plus
Ocean's Depths when Travel Optics is installed and Eye of the Storm when Wind
Spellbooks is installed. Each spell uses a rare catalyst and its own manuscript
in Iron's Scroll Forge; the manuscript is restricted to its matching spell.

The original-school completion matrix and the gate for the next development phase are recorded in `SCHOOL_FAMILY_AUDIT.md`.

A Forge 1.20.1 addon for Iron's Spells 'n Spellbooks 3.15.6 that fills the genuine equipment gaps in the base mod while coexisting with Wind Spellbooks and Travel Optics.

## Added equipment

- Stormbound Codex: 12 slots, +10% Lightning Spell Power, +10% Spell Resistance, +200 Max Mana, and +1 level to Lightning Bolt, Volt Strike, and Thunderstorm
- Forbidden Grimoire: 12 slots, +10% Eldritch Spell Power, +200 Max Mana
- Eldritch Seer's four-piece armor: each piece grants +10% Eldritch Spell Power, +5% general Spell Power, and +125 Max Mana

The custom book icons follow Iron's Spells' native 16x16 layered-tome style: Stormbound is built from the Frostbranded visual language with a lightning sigil, while Forbidden uses the Necronomicon's tome construction with a distinct black-violet palette.

The Eldritch Seer set uses Iron's actual `ExtendedArmorItem` and GeckoLib armor pipeline. Version 3.0.0 restores the exact supplied 1.2.1 equipped appearance, including its Shadow-Walker geometry and original Eldritch Seer texture, instead of approximating or redesigning it.

Iron's Spells already supplies dedicated equipment for Fire, Ice, Holy, Ender, Blood, Evocation, and Nature. Its Dragonskin Spell Book is the Ender-aligned book. Void is a translation entry rather than a registered school in 3.15.6, so this addon does not invent a partial Void implementation.

## Optional integrations

| Mod | School | Book | Complete armor | Result |
| --- | --- | --- | --- | --- |
| Wind Spellbooks 1.0.3+ | Wind | Book of Tempests | Aeromancer set | Already complete; no duplicates added |
| Travel Optics 6.3.0+ | Aqua | Multiple Aqua spellbooks | Aqua-oriented armor including Deepling Mage and Riptide Sovereign equipment | Already supplied; no duplicates added |

Both integrations are optional. This addon loads without either mod and loads after either mod when present. Its books use Iron's standard `SpellBook` base, allowing spellbook-aware systems to recognize them.

## Requirements

- Minecraft 1.20.1
- Forge 47.4.0 or compatible Forge 47 build
- Iron's Spells 'n Spellbooks 3.15.6+

Optional compatibility targets:

- Wind Spellbooks 1.0.3+
- Travel Optics 6.3.0+

## Development

Place the required dependency jars in `libs/`, then run `./gradlew build`.
