# Artificer's Almanac 0.48.0 — full-system architectural scan

## Scope and evidence

This is a clean-room, read-only architectural audit of the installed Forge 1.20.1 jar:

- file: `artificers_almanac-1.20.1-0.48.0.jar`
- SHA-256: `0D0AA0A52E6601942FE7745F5B77F1DF8472C457AEC3C49CCB026CAF30C9B349`
- mod id: `artificers_almanac`
- implementation classes (including nested/port classes): 319
- license declared in `mods.toml`: **All Rights Reserved**

The scan covered the manifest, mixins, public/private class signatures, configuration surface, data packs, world generation, structures, loot modifiers, recipes, advancements, language/guide text, APIs, persistence, networking, event handlers and optional integrations. It does **not** authorize copying code, JSON definitions, structures, textures, sounds, prose, progression numbers or other assets. Arcane Horizons should reproduce useful *design patterns* with original code, names, balance, presentation and data.

## Executive model

Artificer's Almanac is not merely an equipment encyclopedia. Its main loop is:

`explore structures/loot -> discover materials and parts -> forge or salvage -> assemble a modular staff -> solve spell puzzles -> raise table tier -> reroll/upgrade/imbue -> infuse and build resonance -> complete quests/collections -> earn perks/titles/rewards`

Its strongest design is the way normally separate systems feed one persistent record. Exploration supplies materials and notes; equipment use advances resonance; risky spellcasting advances counters; vaults test school knowledge; every activity feeds quests, rewards, titles and collection completion. This is the most valuable lesson for Arcane Horizons: our much larger spell catalog should become the input to world and equipment loops, not remain only reference information.

## Dependency and compatibility architecture

Required:

- Forge `47.4.10+`
- Minecraft `1.20.1`
- Iron's Spells `1.20.1-3.16+`

Optional:

- Spell Atlas `1.82.2+`: shared titles/perks, Atlas quests and points, affinity bonuses, discoveries, cross-book navigation and embedded guide pages.
- Lodestone client: enhanced particles and screen shake; graceful fallback classes exist.
- Tempest Almanac `0.10.1+`: adds astralite/starsteel interactions.
- JEI: forging, salvage and infusion recipe categories.
- FTB Quests: command/config-driven export rather than a hard dependency.
- Curios is used for mana reserves and charm-like equipment; the jar directly references its API and supplies a `mana_cell` slot definition.

The data-driven material and set definitions use a `requires` field. This is an excellent optional-addon pattern: definitions remain in the jar but activate only if their provider exists.

## World systems

### Structures

Two original jigsaw structure families are shipped:

- **Artificer Workshop**: surface structure, size 1, `beard_thin` terrain adaptation, tagged biome selection. Random-spread placement uses spacing 36/separation 14. Variants include a plain workshop and one containing a seal. Dedicated workshop and supplies loot tables exist.
- **Sealed Vault**: underground structure between Y -40 and 10, size 1, spacing 26/separation 9. Five templates correspond to echo, harmonic, mirror, sequence and ordinary spell puzzles. It has a dedicated chest table and vault reward table.

There is no bespoke Java terrain generator visible; structures are conventional datapack jigsaws and biome tags. That makes the architecture pack-friendly and replaceable by datapacks.

### Ores and resource geography

Four configured/placed feature paths generate normal, rich, Nether and End manalite ore. Guide text describes ordinary manalite below Y 32, concentrated near Y -16, with an iron-tier harvest requirement and Fortune-aware shard drops. Biome modifiers and rich-stone/deepslate tags control placement.

### Sealed caches

Two datapack cache definitions associate structures/wildcards with chance and possible seals. `SealEvents` remembers a player's last cache, rolls cache state, responds to interaction/break/casting events and can award generated parts. This turns existing structures from any mod into possible magical micro-encounters without owning their worldgen.

### Loot and economy distribution

There are 20 global loot-modifier definitions and custom modifier classes for generic injection, boss drops and scroll replacement. They target common/uncommon/rare chests, modded chests, magic structures, dungeons, workshops, seals, vaults, mobs and bosses. Materials, dust, notes, parts, scrolls, sigils and tonics also enter the economy through villager and wandering-trader events.

`ReplaceScrollsModifier` supports a configurable scroll mode. In `REPLACE`, ordinary discovered scroll loot becomes unidentified scrolls while a keep-list exempts selected entries. This is an important compatibility technique: transformation is configurable and preserves the underlying spell/level rather than deleting foreign content.

## Arcane seals and puzzle play

`ArcaneSealBlockEntity` persists seal id, vault flag, required schools, progress, participants and recent casts. Loaded seals are indexed by dimension and block position for proximity queries.

Puzzle families evidenced by classes, templates and guide text:

- cast a spell from a required school;
- cast a sequence of schools;
- harmonic/cooperative casting inside a timing window;
- route a light beam through directional mirrors and a focus lens;
- absorb and return an echo using a spell siphon.

Failure can apply configurable debuffs, mana sickness and school-specific silence. Success removes barriers, advances counters/collections, rewards loot and can drop tiered Artificer's Notes. Nearby-player participation is tracked so group activity can be rewarded. Practice seals cycle puzzle types and intentionally remove reward/backlash, creating a tutorial/test space.

The seal definition layer is reloadable data (`kind`, knowledge tier, notes chance, debuffs, silence, etc.), while `SealRules` performs school selection, knowledge checks, punishment and reward. This data/engine split is worth reproducing.

## Modular staff and part system

A modular staff is composed of four semantic slots:

- **core**: school identity and primary spell power; can hold an imbued spell and owns Arcane Anvil upgrades;
- **crystal**: cooldown, mana and casting-resource behavior;
- **shaft**: casting speed/melee behavior;
- **pommel**: defence and contingency/effect behavior.

Important consequence: upgrades are bound to the core, survive disassembly and move to the next staff assembled with that core. This gives a durable identity to a component instead of to the outer staff item.

`PartData`/`StaffParts`/`StaffStats`/`StoredUpgrades` provide serialized component identity, source, affixes, imbued spell and aggregated stats. Normal Minecraft/Iron's attribute modifiers are used, so external stat panels can understand the result. School cores can be made directly from school materials; generic core materials require a school focus/catalyst.

### Data scale

- 222 material definitions
- 36 affix definitions
- 7 catalyst definitions
- 10 legendary definitions
- 21 set definitions
- 1 explicit staff salvage override plus generic/tag-driven salvage

Materials declare optional provider, ingredient, origin, rarity, knowledge tier, allowed part types, attribute/effect ranges, school, costs, colors and loot weight. The definitions cover vanilla and many addon namespaces. This is why the Almanac supports far more than its own registered items.

### Rarity, affixes and sets

Parts use Iron's rarity ladder plus Cataclysmic. Configurable rarity arrays determine stat multipliers, affix counts, dust costs, weights and spell levels. Affixes declare allowed slots, weight, minimum rarity, cursed status and ranged effects. Examples in the registry show ordinary bonuses, school specializations and tradeoffs such as backfire/instability/blood price.

Three/four parts sharing an origin activate data-driven set bonuses, gated by the higher table tier. Optional mod sets are guarded by `requires`. Legendary definitions describe complete fixed part packages plus boss ids and drop chance.

### Forging, assembly and salvage

The Artificer's Table has persistent tier and inventory and plans server-authoritative forge operations. It supports part forging, staff assembly/disassembly, affix reroll, rarity upgrade, imbuing, table-tier progression, infusion and resonance actions. Forge cost, reroll cost, rarity curves, part loss and school-core power are configurable.

The Salvage Anvil converts eligible staffs/parts/cells into components or dust. Eligibility is tag/data driven, with explicit exclusions and extra-staff config lists. Salvage returns a structured result/reason; legendary salvage and part-loss chance are configurable. JEI exposes forging and salvage as recipes even though the operations are not ordinary crafting recipes.

### Original Arcane Horizons equivalent

Create an original **Arcane Assembly** system whose component vocabulary aligns with our book:

- focus (school/discipline), conduit (cast behavior), binding (stability/cost), seal (conditional effect);
- provider-aware material descriptors generated from registries/tags rather than cloning 222 definitions;
- source/provenance recorded in the Master Grimoire;
- component knowledge revealed by observing, salvaging and using equipment;
- owned component upgrades survive reconstruction;
- data-pack extension schema with `requires_mod`, ingredient/tag, supported slots, stat envelope and discovery source.

Avoid their four part names, exact rarity math, affix list, legendary layouts and JSON schema.

## Infusion, mana cells and resonance

Infusion is a second progression axis layered onto gear. Modular staffs, manasteel armor and tools receive an `InfusionData` component containing charge/aspect/resonance. An Adept-or-higher table performs infusion:

- neutral shard charge reduces cost and adds modest power;
- school rune charge applies a school aspect and school-power bonus;
- changing aspect clears charge;
- use drains charge rather than time alone;
- spent charge becomes resonance experience;
- thresholds 1,000/2,500/5,000/10,000/20,000 unlock permanent levels through deterministic rituals;
- higher resonance grants permanent staff, armor, tool and ability bonuses;
- Atlas affinity can strengthen a matching aspect.

Mana Condensers fill and seal cell items. Multiple cell tiers and pouches exist. A Curios mana-cell slot supplies reserve mana after player mana, including topping up an otherwise unaffordable spell. Spent cells can be salvaged for a material return. Ritual costs use configurable shard/block/dust arrays and table-tier requirements.

Original equivalent: **Attunement Imprints**—gear learns from expenditure in a school. Use our school/cast telemetry to grow a permanent, capped attunement record. Keep it distinct from Almanac resonance so both can coexist; when Almanac is installed, display its resonance read-only and optionally award our research observations from public progress events.

## Combat functions

### Overcast

An overcast-capable staff can permit a spell with insufficient mana, recording mana debt. Debt has a cap and increases failure risk. Configuration covers maximum debt, base/per-debt risk, damage, silence and debt reduction. A clarity tonic and an overcast-discipline perk reduce/manage debt. Events hook Iron's pre/cast, mana-change and spell-damage flow.

Original equivalent: **Strain Casting**, opt-in and disabled when configured to defer to Almanac. Track strain independently, communicate exact risk before casting, and never silently stack both penalties.

### Spell Siphon

Siphons toggle active, intercept incoming projectile spells, optionally absorb area spells, store spell id/level, consume mana proportional to the absorbed spell and later release the stored cast. Greater/cursed variants alter behavior; overload cooldown and backfire are configurable. `SpellTracker` associates spawned entities/entity types with recent Iron's casts so interception can recover semantic spell identity.

Original equivalent: **Counterspell Lens** built around our known spell/source model. Compatibility rule: if Almanac's siphon is equipped or active, our interception must stand down to prevent double cancellation.

### Contingency

Five data definitions (`besieged`, `deep_breath`, `embers`, `featherfall`, `last_breath`) bind a condition, threshold, eligible spell list, cooldown and mana multiplier. Charms socket/bind through custom recipes. A player-tick handler evaluates the worn charm and server-casts the bound spell instantly when triggered.

Original equivalent: **Prepared Invocations**. Restrict triggers to explicit player choices, validate target/context server-side, and expose cooldown/readiness in our loadout UI. When Almanac is present, index its contingency definitions instead of duplicating their execution.

### Blind scrolls

Unidentified scrolls store a real random spell/level but hide it. Players can cast blind, with echo/backfire/reveal consequences, or identify them at an Arcane Lectern for mana and XP. Cast/reveal queues are ticked server-side. Atlas discovery is notified when present.

Original equivalent: **Unknown Inscriptions** already fit our Archive. Add world-found sealed inscriptions with optional risky reading, provenance and laboratory identification, but use original probabilities/effects and defer to Almanac for its item class.

### Mananforged gear and PvP

Manasteel/starsteel armor and tools consume mana for special behavior. Evidence includes area mining, sprint mana, double jump, mana shield/absorption, armor light/aura and full-set checks. Infusion changes tool speed/cost and shielding.

PvP has a recent-combat window and separate multipliers for spell damage, siphon, overcast and curses. Duel/equal-power caps exist, and Atlas duel completion can clear state. This is a notable best practice: powerful PvE systems are explicitly normalized in PvP rather than accidentally inherited.

## Progression record, quests, rewards, titles and perks

`AlmanacProgress` is a codec-backed per-player attachment synchronized to clients. It contains:

- named integer counters;
- discovered materials, affixes, seals, legendaries and sets;
- earned titles and claimed rewards/quests;
- selected title;
- perk ranks.

Counter surface includes forged, assembled, salvaged, seals broken, vaults, identified, siphoned, table tier, rerolled, upgraded, overcast, contingency, blind read, quests, practice, imbued, cells, infused, resonated, max resonance, plus Atlas discoveries/mastery/reactions.

Thirty advancements mirror the internal quest milestones. The book organizes quests from Apprentice to Archmage in five chapters, has separately claimable collection rewards, and can export an FTB Quests representation. Reward factories produce dust, scrolls and rarity-bounded parts.

Nine perk families are visible: Thrifty Salvager, Dust Sifter, Efficient Forge, Frugal Reroll, Master Forger, Overcast Discipline, Scroll Scholar, Seal Warden and Manaforged Efficiency. Without Atlas they are bought with Arcane Dust and all ranks apply; with Atlas they move to its Artifice perk group, use Arcane Points and only equipped stages apply.

Titles have requirements and bonuses; only the worn title grants its bonus. Atlas can become the shared title authority.

Original equivalent: one **Research Ledger** should receive events from every Arcane Horizons feature. Use declarative milestones and claim policies, but avoid duplicating vanilla advancements as the only source of truth. Provide adapters so Atlas/Almanac achievements appear as external evidence rather than merging or overwriting save data.

## Persistence and network trust boundary

Player state is stored through an attachment/capability compatibility layer (`Attachments`) with codec serialization, clone/login synchronization and a client cache. Other persistent records live in item data/components (part data, infusion, siphon, contingency, cell contents) and block-entity NBT (table and seals).

Network packet families:

- `SyncProgressPayload`: server player progression -> client;
- `SyncDefsPayload`: reloadable material/affix/seal/etc. definitions -> client on datapack sync;
- `SyncDebtPayload`: overcast debt -> client overlay;
- `ToastPayload`: progression feedback;
- FX payload: visual/audio effects;
- `ActionPayload`: client intent for book/table/perk/claim operations -> server handling.

The useful pattern is to sync definitions and progress independently. Arcane Horizons should copy the architecture, not packet ids or implementations: server owns mutation and validation; client only requests actions and renders snapshots; include schema/protocol versioning and bounded ids/counts.

## Reloadable data architecture

`DataDefs` loads material, affix, catalyst, contingency, legendary, salvage, seal, cache and set resources. Records use codecs and server data is synchronized after datapack reload. This gives pack authors broad extension without Java registration.

Recommended Arcane Horizons design:

1. A provider-neutral discovery-source registry.
2. Separate schemas for encounter rules, equipment components, research milestones and rewards.
3. Every entry carries its own namespace, optional `requires_mod`, version and conflict policy.
4. Validation reports unresolved items, schools, spells and attributes without crashing reload.
5. Client receives a compact validated snapshot, never raw mutable server maps.

## Mixins and fragility

Five required mixins target AbstractSpell, Almanac menu access, Forge hooks, inventory menu and ItemStack glint. Required mixins make the mod sensitive to upstream implementation changes even though its content layer is data driven. Arcane Horizons should prefer Forge/Iron's events and public APIs; use mixins only where no supported hook exists and isolate each behind compatibility/version checks.

## Public compatibility surface

Safe compile-time hooks if the optional dependency/version is deliberately supported:

- `ArtificersAlmanacApi.API_VERSION`
- server counts for named counters, materials, legendaries and affixes
- titles/earned titles/title text and requirements/bonuses
- perk stages/descriptions
- imbued spell id and level from an item
- `bonusLoot(ServerPlayer, int)` (mutation; call only for an explicit reward)
- `ArtificerProgressEvent` for observing progress without polling
- client API collection counts and `openAlmanac()` for an optional outbound link

Best reflection-only hooks for a soft dependency:

- query API version first;
- read counters/collection totals for our Integration page;
- read imbued spell metadata to annotate items in our Archive/Loadout;
- listen reflectively only if Forge event registration can be done safely; otherwise use periodic/read-on-open snapshots;
- never reflect private fields or invoke internal menu/network handlers.

Compatibility behaviors Arcane Horizons should add:

- recognize Almanac modular staffs as spell-capable equipment without rewriting their NBT/components;
- show Almanac component provenance, imbued spell, resonance and collection evidence read-only;
- accept Almanac progress events as research observations where semantically appropriate;
- avoid duplicate salvage, scroll conversion, spell interception, contingency execution and overcast penalties for Almanac-owned items;
- expose our spells/schools/materials through data packs or an official registration API only—not internal map mutation;
- add cross-book navigation as a secondary link while keeping the Master Grimoire authoritative for our catalog;
- test with Atlas absent, Atlas present, Almanac absent, Almanac present, and all three together.

## Commands and operator tooling

`AlmanacCommand` includes administrative check/scan functions and FTB export. The scan reports compatibility/salvage coverage; check explains why an item can or cannot be salvaged. Arcane Horizons needs equivalent diagnostics:

- `/arcanehorizons audit providers`
- `/arcanehorizons audit spell <id>`
- `/arcanehorizons audit item` for held equipment provenance/compatibility
- `/arcanehorizons audit world` for structure/encounter feature flags
- `/arcanehorizons export research` for pack-author data, never other mods' proprietary definitions

## Priority build plan for Arcane Horizons

### Phase 1 — foundation

1. Consolidate our progression into a server-owned Research Ledger with versioned serialization.
2. Add a reloadable provider/encounter/component schema guarded by optional mod ids.
3. Build diagnostics for unresolved schools, spell ids, attributes and item tags.
4. Extend the Master Grimoire's Integration pages to report live Almanac API health and read-only evidence.

### Phase 2 — world loop

1. Original **Arcane Observatories** (surface) and **Forgotten Repositories** (underground), with distinct original structures/assets.
2. Registry-driven magical anomalies that require school, order, cooperative or counterspell solutions.
3. Existing-structure micro-events via conservative loot modifiers/markers, opt-out tags and config.
4. Provenance records connecting every world discovery to the Archive.

### Phase 3 — equipment loop

1. Original Arcane Assembly components and provider-derived materials.
2. Safe dismantling preview, confirmed server transaction and explicit loss odds.
3. Attunement Imprints driven by real casts and equipment use.
4. Prepared Invocations and Counterspell Lens with mutual-exclusion adapters for Almanac.

### Phase 4 — breadth and interoperability

1. Generate addon material/source candidates from tags and registries rather than hand-copying definitions.
2. Public API/events for other addons to contribute sources, encounters and equipment evidence.
3. Compatibility test matrix and migration tests.
4. Pack-author documentation plus examples using only Arcane Horizons schemas and assets.

## Principal weaknesses to avoid

- **All Rights Reserved coupling:** never vendor, remix or redistribute its implementation/assets.
- **Required mixin surface:** upstream changes can break startup; keep our integrations optional and API-first.
- **Overlapping economies:** Atlas points, Almanac dust and our Insight can confuse players. Our UI must state which system owns a price; do not silently convert currencies.
- **Overlapping spell gates:** Almanac's items alter casting but do not need to become another spell-purchase route. Keep acquisition, equipment effects and knowledge distinct.
- **Double execution:** two overcast/siphon/contingency systems must never process one event.
- **Definition explosion:** 222 curated materials provide breadth but create maintenance cost. Prefer registry/tag derivation plus curated overrides.
- **Opaque risk:** blind casting, salvage loss and overcast backfire require visible previews and config-readable explanations.
- **Client API as authority:** collection displays are useful, but all rewards/actions must be validated against server state.

## Bottom line

The Almanac's transferable strength is not its book layout. It is a network of world discoveries, equipment transformation and risky magic whose events all feed a unified progression ledger. Arcane Horizons can surpass it by applying that architecture to our larger spell/provider catalog, using original world encounters and component systems, and treating Almanac as an optional peer: observe its public progress, annotate its items, avoid double-processing its mechanics, and never require or copy its internals.
