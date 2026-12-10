# Spell's Atlas 1.88.0 — full architectural scan

## Scope and evidence

This is a read-only architectural audit of the installed `spell_atlas-1.20.1-1.88.0.jar`. It covers class signatures, packaged data/assets, guide text, Forge metadata, persistence, packets, events, world gameplay, public APIs, and optional integrations. It is research for an original Arcane Horizons implementation, not permission to copy Atlas code, art, sounds, text, models, or data. The jar declares **All Rights Reserved**.

Atlas requires Forge 47.4.10+, Minecraft 1.20.1, and Iron's Spells 3.16+. Lodestone and GeckoLib are optional client enhancements. The public server API reports version 4.

## What Atlas actually is

Atlas is six connected systems rather than one encyclopedia:

1. A per-player magic telemetry ledger: discoveries, casts, damage, kills, healing, mastery, affinity, titles, perks, points, challenges, rumours, cosmetics, study, and equipment-shop state.
2. A world campaign layer: scheduled school rifts, escalating nemeses, bestiary observations, rumours, contracts, pack goals, and adaptive enemy difficulty.
3. A build layer: school affinity, three mastery perk branches, card/shop perks, set bonuses, knowledge bonuses, hunter bonuses, familiars, titles, and cosmetics.
4. A social layer: discovery sharing, server rankings, rated nonlethal duels, announcements, and map waypoints.
5. A data-driven compatibility layer: reactions, school relations, equipment sets, pack goals, reward loot tables, guide pages, advancement triggers, and automatic Iron's-addon discovery.
6. A client presentation layer: atlas, guide, cards, inventory overlays, HUDs, toasts, spell/source search, gear comparison, settings, visual effects, and optional JEI/EMI/Jade/map integration.

The valuable lesson for Arcane Horizons is not its volume of spell metadata; our catalogue is larger. Its strength is that recorded knowledge changes the world and player build.

## Persistence and authority

### Per-player attachment

`AtlasData` is Codec-backed and attached to players as `SpellAtlas.DISCOVERED`. It stores:

- discovered spell IDs;
- per-spell casts, damage, kills, and healing;
- claimed milestones, title, weekly/daily progress and rumours;
- discovered reactions;
- mastery perk selections;
- hunts and scroll-study state;
- cards, card levels, Arcane Points, lifetime points, shop spending/ownership/equipped slots;
- school affinity values, selected schools, used schools and decay day;
- nemeses slain, cosmetics and appearance selections;
- familiar/magnet enabled states;
- pack-goal progress and number of rifts seen.

This is server authoritative and synchronized through dedicated payloads. It survives death, book changes, and sessions. Arcane Horizons should similarly keep knowledge/progression independent of a physical grimoire stack, while allowing books to provide views and loadouts.

### World SavedData

- `Anomalies`, saved as `spell_atlas_anomalies`: open rifts, scheduling, pending level and counters.
- `Nemeses`, saved as `spell_atlas_nemeses`: active nemeses, fallen history and IDs.
- `Duels`, saved as `spell_atlas_duels`: player records and rewarded matchups; live invites/duels are transient.
- `Bestiary`, saved as `spell_atlas_bestiary`: entity observations, spells witnessed, drops and dimensions, capped to bound data growth.

Arcane Horizons equivalents should use distinct SavedData/attachments and stable codecs with explicit schema versions. Never read or mutate Atlas private NBT directly.

## World and encounter systems

### Anomalies / school rifts

`Anomalies` schedules rifts globally and persists them. Natural rifts open in the Overworld near a random eligible player, normally every 2–4 game days, after grace/readiness checks. Readiness is based on number of different spells cast. Four levels exist: Easy, Medium, Hard, Catastrophe. Config exposes timing, maximum open rifts, min/max distance, activation range, difficulty weights, readiness thresholds, grace days and waypoint behavior.

A rift waits for a player, then produces waves. Formation distinguishes melee from ranged/casters. Mobs rise invulnerably from the ground, carry rift identity, receive difficulty boosts and spell-level modifiers, and culminate in a guardian plus escorts. Visual state includes school-colored runes, pillars, pulses, implosion/closure effects and optional map waypoints. Completion rewards participating players with points, affinity, school scrolls and a reward-table roll. Rift mobs have altered drops. A nemesis of the matching school may serve as guardian.

Packaged structure `data/spell_atlas/structures/platform.nbt` supports encounter staging; it is Atlas artwork/data and must not be reused.

**Original AH direction:** "Arcane Breaches" generated from our catalog's source/school registry. Make encounter definitions datapack-driven: school selector, dimensions/biomes, readiness predicate, waves, guardian pool, environment mutation, contribution rules, loot table and cooldown. Our differentiator should be richer cross-mod spell-school coverage, location lore, counter-spell hints and Grimoire field notes. Use original visuals and encounter data.

**Compatibility:** when Atlas is installed, show its rifts read-only through its public/UI surfaces or event/API additions if provided later. Do not create duplicate Atlas rewards for an Atlas rift. AH breaches must use unique IDs/tags and a config allowing either ecosystem's encounters, both, or one shared pacing budget.

### Nemeses

A hostile mob that kills a player may become a persistent nemesis. The system records victim, mob type, school, lair/death location, rank, strengths, weaknesses, scars and history. Nemeses materialize at lairs, can ambush victims after configurable day gaps and home-distance checks, and can join matching rifts. Ranks progress Scout → Veteran → Champion → Warlord. Promotion raises health/damage, adds traits/minions, and changes rewards/visuals. Near defeat a nemesis can escape, heal and gain a scar/resistance based on the damage that nearly killed it. Weaknesses are discovered through combat, dying minions, or rumours. A non-player kill does not permanently defeat it. Defeat rewards contributors, gives victims extra rewards, advances titles and posts `NemesisEvent`.

Config covers chance/number per victim, global maximum, lair range, ambush interval and home safety. Jade presents rank/traits; Xaero/JourneyMap receive lair waypoints.

**Original AH direction:** "Arcane Rivals" should remember the player's actual spell history and learn counters, but with bounded adaptation and visible counterplay. Store provenance and a battle journal in the Grimoire. Generate original names/traits. Make trait providers registrable so addon mobs/schools can participate without hardcoding.

**Compatibility:** consume public `NemesisEvent` for journal entries and achievements. Never attach AH rival state to entities tagged `spell_atlas_nemesis` or `spell_atlas_nemesis_minion`; exclude them from AH promotion to prevent double scaling/rewards.

### Adaptive difficulty and elites

`Difficulty` computes player power (0–100) from spell stats/resistance, Atlas progress, perks/cards, armour and spellbook rarity. Nearby players' average power determines a newly spawned mob's tier. Tiers modify health/damage, spell level, XP and elite chance. Spell damage/level and XP/death events are intercepted. Boss scaling is separately configurable. Elites carry special presentation and rewards.

**Original AH direction:** prefer encounter-scoped "Arcane Pressure" rather than silently scaling every mob. Calculate an explainable threat score and display its contributors in the Grimoire. Integrate modded equipment through attributes/tags and cap multiplayer averaging against outliers.

**Compatibility:** detect Atlas difficulty via its attachment/entity state if a documented API becomes available; otherwise disable AH global scaling whenever Atlas difficulty is enabled and only scale AH-owned encounter entities. Never stack generic health/damage modifiers.

### Bestiary and rumours

The server-global `Bestiary` learns which entity types cast which spells, which mobs drop items, and dimensions where they were observed. Limits (64 spells, 48 drops, 8 dimensions per entry) bound save growth. Rumours are earned from exploration/chest and kill counters and can disclose undiscovered spell sources or nemesis facts. The payload layer includes bestiary requests/views and rumours.

**Original AH direction:** a Grimoire Field Codex should record observations with confidence and provenance (seen cast, killed, looted, biome/dimension, source item), sourced from our much broader compatibility index. Keep per-world aggregate facts separate from per-player discoveries. Datapacks should seed known facts while observation confirms dynamic modpack behavior.

**Compatibility:** Atlas has no public bestiary API in API v4. Treat it as opaque; offer a link/status panel rather than reflection into SavedData. Listen to ordinary combat/loot events for AH observations and avoid claiming Atlas discoveries as ours unless a public event exists.

### Pack goals and Bountiful contracts

Pack goals are reloadable datapack JSON under `data/<namespace>/spell_atlas_goals`. Kinds include `kill_entity`, `loot_chest`, `discover_mod`, and `cast_mod`; files include `requires`, target, count, points and order. Atlas ships goals for Aether, Alex's Caves, YUNG structure mods, Cataclysm, Deeper and Darker, Iron's structures/bosses, Repurposed Structures, Terralith and Twilight Forest. It can auto-generate discover/cast goals for installed Iron's addons. Completion gives points, XP, essence/ink and loot. Its Bountiful data adds an Arcanist decree with school/magic-mob objectives.

**Original AH direction:** "Research Expeditions" should be provider-based and data-driven, generated from our compatibility registry. Goals can reveal catalog entries, source locations, bosses, schools and equipment, not merely award currency. Add prerequisite/visibility/repeatability/team-sharing fields and validation commands.

**Compatibility:** use unique datapack folder/types. Do not mirror/claim Atlas goal completion. Public `PointsEarnedEvent`, discovery and mastery events may contribute evidence to AH research when enabled. Bountiful objectives should use separate decree IDs to avoid pool collisions.

## Combat and build systems

### Spell reactions

Reactions are reloadable JSON under `spell_atlas_reactions`. A target hit by one school is marked; another school within a configurable window selects the most specific matching reaction. Definitions accept first/second school lists (including wildcard), colors, icon, particle, sound and effect lists. The 32 bundled definitions span damage and status/area effects. Only reactions whose schools/mods exist become active. Area damage protects players, pets and villagers. Both collaborating casters can discover a reaction. Config controls window, cooldown and strength; datapack sync/reload rebuilds the active list.

Example schema evidence: Thermal Shock binds Iron's fire + ice, with color/icon/particle/sound and a damage multiplier effect.

**Original AH direction:** "Spell Resonance" should be a generic ordered/unordered condition engine, not copied reaction recipes. Conditions may include school tags, spell tags, status, environment, sequence and timing; results may invoke registered effect types. Provide a simulation/validation command. Start with original combinations derived from AH lore and our expanded school graph.

**Compatibility:** listen to `ReactionDiscoveredEvent` for journal progress. Add an AH reaction only when Atlas has no active reaction for that pair, or provide an explicit precedence config. Never trigger both damage effects from the same two-hit sequence. Public API currently exposes learned reactions, not reaction registration.

### Mastery, study and daily spell

Successful player casts count once when a spell genuinely executes; held/charged casting is normalized. Commands/mobs do not count. Rank thresholds are configurable. Mastery can add levels and supplies per-rank selection among Power (+level), Thrift (mana reduction) and Haste (cooldown reduction). Respec costs essence. Rank milestones trigger rewards, titles, toasts, advancements and `MasteryRankEvent`. Spare scrolls can be consumed for configurable mastery gains with a daily cap. `DailySpell` deterministically chooses an eligible spell per day and multiplies its cast credit.

**Original AH direction:** retain AH's broader archive, but connect practice to "Annotations": mastery unlocks tactical notes, variants/loadout conveniences or bounded specialization rather than duplicating Atlas stat bonuses. Scroll study should first reveal provenance/knowledge and optionally advance practice.

**Compatibility:** API v4 safely exposes/adds mastery and thresholds. When Atlas is present, treat it as mastery authority by default and render its rank/casts in our book. Do not independently grant spell levels/mana/cooldown for the same mastery. Use `MasteryRankEvent` and `SpellDiscoveredEvent`; make import one-way and idempotent.

### School affinity and familiar

Casts and kills raise school affinity; bosses count more. Players select up to three schools, with diminishing rank bonuses. Unused affinity decays by day. At sufficient main-school affinity, a non-colliding invulnerable familiar follows the player. It attacks valid combat targets or heals for appropriate schools, temporarily attunes to the last-cast school, scales through four tiers, and can be disabled. GeckoLib supplies optional 3D presentation and dynamic-lights compatibility supplies light.

**Original AH direction:** classes remain swappable. Implement "Scholarly Attunement" as saved loadout profiles, not permanent classes. An original Arcane Companion could be a research assistant: identifies sources, marks threats or carries field observations, with combat behavior optional. Derive school appearance through registered descriptors rather than name guessing.

**Compatibility:** display Atlas chosen schools/affinity through API. Avoid spawning an AH combat companion when Atlas familiar is active unless the player explicitly enables both. Never duplicate affinity stat bonuses. Public API supports reading chosen schools/affinity and adding affinity; use additions only for clearly configured AH activities.

### Knowledge, hunter, cards/shop, set bonuses and titles

- Knowledge converts school/overall collection completion into school power, mana and completion bonuses.
- Hunter tracks ordinary/boss kills and adjusts dealt/taken damage by tiers.
- Mastery cards encode perk choices; a separate point shop provides grouped perks, prerequisites, slot unlocks, resets, cosmetics and perk sigils.
- Set bonuses are reloadable `spell_atlas_sets` data, listing exact item IDs and piece-count bonuses for school power, mana and cooldown. Server tick applies stable attribute modifiers.
- Titles are earned and selected; optional title bonuses affect play. Rankings and announcements surface progress.
- Loot Magnet unlocks from progression, can be toggled, and redirects living drops.

**Original AH direction:** unify these under transparent Grimoire doctrines. Bonuses need source labels, stacking categories, caps and a conflict inspector. Prefer tags/predicates over exact item arrays. Keep cosmetic/title selection separate from mechanical specialization. The Insight Shop should buy discoveries/conveniences, not overlap another mod's stat shop silently.

**Compatibility:** when Atlas exists, show its points/perks/title/set evidence as external sources. Suppress equivalent AH passive bonuses by default and explain the suppression. Do not spend Atlas points unless the user directly invokes a supported action. Atlas API supports point grant/spend and perk grant, but these are server mutations and should be opt-in integrations only.

### Safe rated duels

Players invite/accept/decline/forfeit with registered option flags. Live duels enforce participant-only damage, 3-second countdown, 48-block-style arena boundary (configurable), time limit/draw, logout/forfeit loss, health floor at 1 HP and retained inventory. Persistent records calculate Elo-like rating and first-win daily point rewards. Visuals include arena dome/ring, opponent health and winner effects. `DuelEvent` is public and other mods can register duel options.

**Original AH direction:** do not clone a second duel engine. If Atlas is absent, an AH "Sparring Ward" can provide opt-in nonlethal testing with no rating/rewards initially. Reuse normal arena safety abstractions and make every damage cancellation auditable.

**Compatibility:** API v4 explicitly supports `registerDuelOption`, `duelOpponent`, and `duelOption`; use this to add AH-specific toggles such as allowing experimental spells/loadout rules. Consume `DuelEvent` for records; never run AH sparring while a player has an Atlas opponent.

## Event, packet and command architecture

### Important event inputs

Forge and Iron's hooks visible in class signatures include:

- spell cast, spell damage, spell cooldown pre-add, and spell-level modification;
- entity join, hurt, damage, death, drops and experience;
- player chest interaction, login/logout;
- server tick, datapack reload and datapack sync;
- capability/attachment registration and config reload.

Public Forge-bus events are `SpellDiscoveredEvent`, `MasteryRankEvent`, `ReactionDiscoveredEvent`, `AffinityChangedEvent`, `PointsEarnedEvent`, `TitleChangedEvent`, `NemesisEvent` and `DuelEvent`. These are the best compatibility seam because they avoid reflection and private state.

### Network surface

Atlas has a custom networking abstraction and a broad set of typed payloads. Major domains: full sync; cast circles/FX; notifications/cast counts/rumours/daily; sharing; stats and bestiary requests; pack goals/challenges/titles; rules/reactions; perks/hunts/study; table opening; balance/power/shop/cosmetics; relations/sets/cards; nemeses and waypoints; map detection; rifts; affinity; duels; rankings. Server handlers validate mutations such as spending, selection and invitations.

AH must never emit Atlas private payloads. Compatibility should use API/events only. AH's own packets should be small domain snapshots, versioned, server-authoritative, size-capped, and permission-checked.

### Commands

Classes show `/spellatlas` administration/validation/export operations plus anomaly, atlas, duel and familiar commands. User commands include duel actions and familiar toggle; anomaly/admin commands can create/control encounters; validation enumerates active addons/goals and data problems. AH should provide `/arcanehorizons diagnose`, `validate`, `research`, `breach`, and migration/status subcommands with permission boundaries, but not shadow Atlas command names.

## Data/resource surfaces

- 32 reaction definitions in `spell_atlas_reactions`.
- 9 school-relation pairs in `spell_atlas_school_relations`.
- 43 equipment/build sets in `spell_atlas_sets`, including many addons.
- 45 packaged pack goals plus automatic addon goals.
- Reward loot tables for anomaly, challenge, daily, elite, three mastery tiers, milestone, pack goal and school completion.
- Mastery/root advancements and custom advancement triggers for discovery, mastery, kills and nemesis defeat.
- JSON guide pages with `requires` gating; many addon-specific pages.
- Bountiful decree/objective/reward pools.
- Entity tag `no_scaling` to exempt types.

The data-driven pattern is worth adopting. Schemas and content must be independently designed and namespaced; packaged Atlas JSON cannot be copied.

## Optional integrations found

- Artificer's Almanac: explicit server/client compat and Almanac-derived titles.
- Jade: nemesis rank/trait and scaling information.
- Xaero's Minimap and JourneyMap: rift/nemesis waypoint delivery.
- Bountiful: Arcanist contracts.
- GeckoLib: animated familiar model.
- dynamic lights: familiar illumination.
- Lodestone: richer client particles/screenshake.
- JEI and EMI: recipe/source presentation.
- Curios: spellbook slot and inventory sources.
- Many spell addons: dynamically indexed spells/schools plus packaged guide/set support.

AH should centralize optional detection in provider interfaces. Each provider declares mod ID, API version check, feature flags, read/write authority and fallback. A missing addon must remove its pages/actions cleanly, not produce empty placeholders.

## Public API v4: safe interoperability

`SpellAtlasApi` exposes:

- catalogue queries: `atlasSpells`, `isAtlasSpell`, `ironsOnly`;
- discovery read/add: `isDiscovered`, `discovered`, `discoveredCount`, `discover`;
- mastery read/add: casts, rank, thresholds, `addMastery`;
- learned reactions;
- titles and shown/worn title selection;
- affinity, maximum, chosen schools and `addAffinity`;
- points/current/lifetime, grant and spend;
- perk ownership/equipped/grant;
- duel option registration and opponent/option queries.

Use compile-time integration only if Atlas is intentionally an optional `compileOnly` dependency and API compatibility is tested. Otherwise isolate reflection to this public class, cache method handles, check `API_VERSION >= 4`, fail closed, and never reflect into implementation classes. Writes require server authority, explicit config and idempotency keys.

## Recommended Arcane Horizons build order

1. **Foundation:** versioned player Research Ledger, world Campaign SavedData, typed packets, provider registry, diagnostics and migration tests.
2. **Field Codex:** observations/provenance, bestiary/source evidence, rumours and reloadable research expeditions generated from our compatibility catalog.
3. **World loop:** original Arcane Breaches with contribution tracking and encounter-owned scaling. Add strong exclusion tags and cross-mod pacing controls.
4. **Build loop:** swappable Scholarly Attunements and annotations. Expose every bonus and suppression in a conflict inspector.
5. **Resonance:** original datapack-driven two/multi-spell interaction engine with Atlas precedence detection.
6. **Rivals:** bounded adaptive Arcane Rivals with a detailed Grimoire journal; exclude Atlas nemeses/rift mobs.
7. **Companion/social:** research assistant familiar and minimal nonlethal sparring only when Atlas is absent; integrate Atlas duel options/events when present.
8. **Compatibility polish:** read-only Atlas panels, event-fed progress, map/Jade/JEI/EMI/Bountiful adapters and automated mod-presence matrix tests.

## Conflict rules that should be defaults

- One authority per mechanic: Atlas mastery/affinity/difficulty/reactions/duels win when enabled unless the pack owner opts into AH authority.
- Never stack global difficulty, mastery stat bonuses, affinity bonuses, reactions or duplicate completion rewards.
- Exclude foreign encounter entities using public tags/identifiers; do not mutate foreign SavedData.
- Import discoveries as evidence, not as purchases; imports are one-way, idempotent and logged.
- Class/attunement swapping stays available. External affinity is displayed separately from AH loadout/class state.
- Currency names and spending stay separate; no automatic cross-spending.
- Every optional page shows provider, availability, API health and whether a value is read-only.

## Bottom line

Atlas's key architectural advantage is a feedback loop: **cast/discover → record → specialize → receive goals/rumours → meet world encounters → earn evidence/rewards → refine build**. Arcane Horizons can make a broader, more compatible version by driving that loop from its much larger magic/source registry, while keeping original mechanics and assets and treating Atlas as an optional peer through API v4 and public events.
