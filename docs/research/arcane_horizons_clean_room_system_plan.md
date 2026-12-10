# Arcane Horizons clean-room system plan

This plan synthesizes complete architectural scans of Spell Codex 1.6.10,
Spell's Atlas 1.88.0, and Artificer's Almanac 0.48.0. All three jars declare
All Rights Reserved. Arcane Horizons may learn from their gameplay patterns and
public interoperability surfaces, but must use original code, data, names,
layouts, art, text, balance, structures, and encounter designs.

## Product boundary

Arcane Horizons remains standalone apart from its existing foundations. The
three researched mods remain optional. Our Master Grimoire owns our archive,
classes, Insight, loadout, progression, field research, crafting records, and
world campaign. When another mod is installed we exchange public facts and avoid
starting a second copy of an equivalent activity.

## What each reference actually contributes

### Spell Codex: source lifecycle and enforcement

Its strongest idea is not a new world system. It makes existing loot, scrolls,
spellbooks, ink, focuses, the Scroll Forge, Arcane Anvil, and Alchemist Cauldron
participate in one permanent discovery loop. It also validates every cast on the
server. Arcane Horizons should adopt the cohesion, not its invasive deletion of
other mods' recipes, drops, Curios, or action-bar contents.

### Spell's Atlas: a world campaign

Atlas contains the broadest world play: scheduled school-aligned anomalies,
multi-stage encounters, evolving nemeses, adaptive enemies, data-driven spell
reactions, duels, goals, rumours, contracts, bestiary observations, and shared
participation rewards. This is the largest missing layer in Arcane Horizons.

### Artificer's Almanac: equipment experimentation

Almanac contributes generated workshops and vaults, modular equipment parts,
large data-defined material and affix catalogs, salvage, infusion, resonance,
mana reserves, overcasting, siphoning, contingencies, unidentified sources,
quests, perks, sets, and legendary discoveries. Arcane Horizons currently
catalogues far more magic, but lacks a similarly deep use for physical findings.

## Original Arcane Horizons systems to build

### Phase 1: Field Research framework

Create server-authoritative, per-world research sites stored in SavedData.
Sites are generated from installed school/provider information and select an
original objective archetype: stabilize, survey, defend, pursue, recover, or
decode. Each site has a location, school, provider, stage, expiry, participants,
and contribution ledger. Datapacks define objectives and reward pools.

The Master Grimoire gains a Field Notes chapter with tracked sites, distance,
stage, danger, contributors, source discoveries, and completion evidence.

Compatibility rule: when Atlas is present, ingest its public anomaly events and
display them as external observations. Do not schedule an Arcane Horizons site
within the configured exclusion radius of an active Atlas rift.

### Phase 2: Arcane Adversaries

Promote qualifying hostile survivors or player killers into persistent Arcane
Adversaries. Use original traits derived from school/provider, witnessed spells,
biome, and combat history. Persist identity, clues, adaptation, last position,
participants, retreat state, and rewards in SavedData. Every weakness must be
discoverable through play; no hidden unavoidable immunity.

Compatibility rule: entities tagged by Atlas as rift or nemesis actors and any
entity carrying another mod's no-scaling marker are observation-only.

### Phase 3: Resonance reactions

Add a datapack registry for original multi-school resonance rules. Casting leaves
short-lived server-side traces; a compatible second school consumes the trace and
applies the declared effect. Definitions include school tags, order, window,
effect, strength cap, particles, sound, discovery clue, and safety limits.

Compatibility rule: if Atlas reports a reaction for the same spell pair, record
and display that external reaction but suppress our overlapping trigger. Never
consume or rewrite Atlas marks.

### Phase 4: Relic assembly and salvage

Build an original, data-driven relic system around components rather than copying
Almanac's staff-part vocabulary. Proposed components are conduit, matrix, focus,
and seal. Materials contribute bounded traits; discoveries unlock combinations;
salvage returns a configurable fraction and records provenance. Start with a small
curated material set and stable codecs before supporting dynamic addon materials.

Compatibility rule: Almanac equipment and stations remain owned by Almanac. Read
its public collection/progress API for cross-records and award observational Field
Notes; never alter its part NBT, rolls, counters, or recipes.

### Phase 5: Risk casting and preparations

Introduce opt-in Grimoire preparations: reserve mana, prepare one conditional
response, or exceed a spell's normal channel at a visible risk. Server validation
must cap amplification, reject recursive triggers, assign cooldown/debt, and log
the outcome. These are original mechanics and terminology.

Compatibility rule: detect Almanac overcast, siphon, contingency, and infusion
states through supported APIs/events. Do not stack equivalent bonuses or intercept
the same cast twice.

### Phase 6: Research commissions and bestiary

Generate objectives from the actual installed registry: discover a source, verify
a spell under a condition, survey a provider, complete a field site, defeat an
adapted adversary, assemble a relic property, or document a resonance. Record only
observed facts. Rewards favor Insight, provenance, cosmetics, and bounded materials.

## Shared technical foundation

- World state: one versioned `SavedData` root with independent site, adversary,
  observation, and commission sections.
- Player state: capability only for personal selections and unlocked research;
  world facts remain world-owned so books cannot duplicate them.
- Data: codecs/JSON for objectives, reactions, traits, rewards, and materials.
- Network: server sends immutable snapshots; every mutation is revalidated server-side.
- Events: publish stable Arcane Horizons events for site lifecycle, research,
  reaction, adversary, and relic outcomes.
- Commands: permissioned inspect/locate/start/stop/repair/reload commands using the
  same services as normal gameplay.
- Safety: bounded queues and radii, no per-tick registry scans, no destructive
  recipe rewriting, and graceful isolation of malformed datapack entries.

## Optional compatibility policy

| Installed mod | Facts we read | Facts we may send | Collision behavior |
|---|---|---|---|
| Spell Codex | discovery, tier, locks, costs, XP/refund, slots | explicit server-side unlock synchronization only | configurable authority; never charge both economies silently |
| Spell's Atlas | discoveries, mastery, affinity, reactions, points, daily state, public world events | observational progress through public API/events only | Atlas owns its rifts, nemeses, reactions, duels, perks, and rewards |
| Artificer's Almanac | collection, materials, legendaries, public counters/events | observational progress through public API/events only | Almanac owns its structures, equipment NBT, rituals, casting modifiers, and rewards |

## First implementation milestone

Build Phase 1 before additional book decoration. It supplies the missing world
activity shared by every supported magic provider and gives the Grimoire a reason
to be opened during exploration. The minimum vertical slice is:

1. versioned Field Research SavedData;
2. one `survey` and one `defend` objective type;
3. server lifecycle and contribution tracking;
4. one original reward table;
5. Field Notes page in the Master Grimoire;
6. admin start/locate/complete commands;
7. Atlas exclusion/observation adapter;
8. persistence, packet-validation, and malformed-data tests.

This milestone creates original playable world functionality without making any
of the three reference mods mandatory and without competing with them when present.
