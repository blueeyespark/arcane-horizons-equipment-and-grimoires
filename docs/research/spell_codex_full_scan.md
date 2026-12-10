# Spell Codex 1.6.10 — complete architectural scan

## Scope and evidence

This is a read-only architectural inspection of the installed
`specs_irons_spellbooks-1.6.10-forge-1.20.1.jar` (706,631 bytes). The scan covered
every packaged class and resource, Forge metadata, mixin configuration, loot
modifiers, configuration documentation, item models/textures, command surface,
player persistence, network payloads, gameplay event handlers, action-bar and
Iron's Spells integration, HUD code, and bytecode for the important server-side
paths. It is an interoperability/design study, not permission to copy code,
textures, wording, or layouts. The jar declares **All Rights Reserved**.

## Executive finding

Spell Codex is not a world-expansion mod. It adds no dimensions, structures,
biomes, entities, bosses, quests, blocks, block entities, advancements, recipes,
or world-level saved data. Its valuable systems are instead a tightly enforced
player-progression conversion for Iron's Spells:

1. Replace portable scroll/spellbook casting with permanent per-player discovery.
2. Unlock spell level tiers with XP plus rarity-matched ink.
3. Restrict casting to Spell Actionbar (with a configurable imbued-weapon exception).
4. Turn existing Iron's stations, focuses, ink, scrolls, spellbooks and chest loot
   into a discovery loop.
5. Keep server-authoritative capability state synchronized to a purpose-built HUD.

That is why the mod feels broader than its small content footprint: it changes the
meaning and lifecycle of nearly every pre-existing Iron's spell source.

## Package and dependency topology

- Mod id: `specs_irons_spellbooks`; version `1.6.10`; Java 17; Forge `[47.4.0,)`.
- Required: Minecraft 1.20.1, `irons_spellbooks`, and `spell_actionbar >= 1.1.7`.
- Sides: client and server.
- One required mixin: `AlchemistCauldronTileMixin`.
- Registered content is deliberately small: a learned Codex Page, rarity-specific
  Empty Codex Pages, one menu, and two global loot modifiers.
- There is no declared public API package and no compatibility service interface.
  Several public static classes are callable, but these are implementation classes,
  not a stability promise.

## Complete gameplay loop

### 1. Obtaining knowledge

There are four ingestion paths:

- A global loot modifier has a 12% chance to add one page containing a randomly
  selected listed spell to simple dungeons, mineshafts, stronghold libraries and
  corridors, village temples, buried treasure, woodland mansions and ancient cities.
- Right-clicking an Iron's scroll studies it, discovers the embedded spell at tier I,
  and consumes/converts the scroll. Already-known scrolls still fade.
- Sneak-right-clicking a filled spellbook extracts all packed spells into permanent
  discovery, clears the packed spells, and leaves the empty book usable for slots.
- At an Iron's Scroll Forge, a player holding a school focus and an ink-attuned Empty
  Codex Page pays a fixed imprint XP cost and receives a random eligible, not-yet-known
  spell from that school. The ink rarity is an upper bound on the candidate spell's
  tier-I rarity. Blocklisted schools/spells and already-known candidates are excluded.

Tier I is free when a spell is first discovered. Discovery and subsequent tier
advancement are intentionally separate transactions.

### 2. Producing and recycling pages

- A player-tick handler watches the Arcane Anvil output and substitutes paper + ink
  with the matching rarity of Empty Codex Page.
- `AlchemistCauldronTileMixin` teaches Iron's cauldron to accept learned Codex Pages
  wherever it accepts scrolls and to derive an appropriate ink result from the page.
- Page NBT stores a spell resource id; blank-page NBT stores its ink rarity.
- There are common, uncommon, rare, epic, and legendary blank-page items/models.

This creates a closed material loop: ink -> blank page -> imprinted knowledge ->
learned page -> recyclable ink.

### 3. Tier progression and economy

- Per-spell state is a map from spell id to highest unlocked tier.
- Discovery is also stored explicitly in a set; migration repair ensures discovered
  spells possess at least tier I.
- Unlocking the next tier requires the corresponding Iron's ink rarity and XP.
- Cost precedence is per-spell JSON override, then per-school JSON override, then
  `20 + 10 * tier` levels-worth of XP.
- Values are converted to total vanilla XP from level zero, avoiding misleading
  subtraction from the player's current level.
- Holding the matching school focus discounts the unlock by 25%.
- Cumulative XP spent is tracked as a `long`; respec refunds a configurable percentage
  (default 25%), clears the progression, reconciles access, and synchronizes state.

### 4. Casting enforcement

`CastGateHandler` listens to Iron's `SpellPreCastEvent` server-side:

- mob and command cast sources bypass the gate;
- normal player casts must carry Spell Actionbar's temporary cast marker;
- the spell must be listed, its school/spell must be allowed, it must be discovered,
  and requested level must not exceed the unlocked tier;
- the gate prefers Spell Actionbar's recorded base level over the event's potentially
  modified spell level, preventing bonuses from being mistaken for an illegal tier;
- an imbued weapon may cast from the `SWORD` source if enabled, bypassing discovery and
  tier checks but still respecting the catalog/blacklist.

The mod hides Iron's native cast UI and supplies its own movable actionbar, mana bar,
cast bar, imbued slot and overlay. Direct book, wheel and inventory-scroll casting is
therefore intentionally disabled.

### 5. Equipment lifecycle replacement

This is the most invasive subsystem and the largest compatibility risk:

- Server startup reflectively rewrites `RecipeManager.byName` and `.recipes` to remove
  every crafting recipe whose output is an Iron's scroll.
- A global loot modifier removes or converts obsolete scroll/spellbook loot.
- Item-toss, living-drop and item-entity-join handlers prevent scrolls/spellbooks from
  surviving as ordinary dropped items; eligible scrolls become Codex Pages.
- Filled spellbooks cannot be equipped as Curios until extracted/emptied.
- Spellbooks become slot-capacity equipment rather than spell containers.
- When slot capacity shrinks, inaccessible Spell Actionbar contents are voided rather
  than spilled into the world. Layout is monitored per player on tick/login/respawn.

This is not passive catalog interoperability. It is a total conversion of Iron's
spell-source economy and must never be silently duplicated by Arcane Horizons.

## Persistence model

`SpellUnlockData` is a Forge player capability attached under
`specs_irons_spellbooks:unlocks`. Serialized NBT contains:

- spell-id -> unlocked-tier map;
- cumulative XP invested;
- locked-school id set;
- discovered-spell id set.

The capability is attached to players, copied on clone/respawn, synchronized on
login/respawn, and exposed through `SpellUnlockCapabilities.get(Player)`. There is no
world SavedData. Consequently, progression follows the player, not a particular book,
team, dimension, or server-global research record.

## Network architecture and trust boundaries

A Forge `SimpleChannel` carries six logical operations:

- server -> client unlock sync: tiers, XP invested, locked schools, discovered spells,
  and all ink counts;
- server -> client configuration sync: blacklists, cost maps, refund rate, creative
  inclusion, imbued-cast toggle and default slot count;
- client -> server unlock-next-tier request: spell id and selected ink rarity;
- client -> server actionbar pick: spell id and tier;
- client -> server respec request;
- client -> server cast-imbued request.

Server handlers re-resolve spells, progression, ink, XP and access. UI state is a
cache, not authority. `applyAccessAndSync` repairs discovery/tier invariants, clears
invalid actionbar slots, updates client caches and is reused after mutations.

## Configuration and pack controls

Server JSON lives below `config/specs_irons_spellbooks/`:

- `codex_settings.json`: respec %, creative spell visibility, imbued casting and
  default no-book actionbar slots (clamped 1–15);
- `school_unlock_costs.json`: per-school, per-tier XP-level costs;
- `spell_unlock_costs.json`: higher-priority per-spell costs;
- `spell_blacklist.json` and `school_blacklist.json`;
- generated `known_spells.json`, grouped by school and overwritten at server start;
- generated `CONFIG_GUIDE.md`.

The loader merges missing schools into cost files, tolerates/comment-strips JSON,
freezes loaded maps, and synchronizes the effective server configuration to clients.

## Commands

`/specs_codex` is permission-level 2 and supports player selectors plus suggestions:

- lock/unlock/list individual schools and all schools;
- discover/forget/list individual spells and all listed spells;
- give a page for a selected spell;
- max all already-discovered spells, optionally within one school.

Commands use the same mutation, repair and synchronization paths as gameplay.

## Catalog semantics

The catalog is dynamically derived from Iron's registries, so addon schools and
spells are naturally visible. A spell is listed when it is valid, not blacklisted,
belongs to an allowed school, and is craftable unless creative-only inclusion is
enabled. Schools are sorted/grouped, focus items are resolved for school identity,
and fallback school icons exist. Completion is measured both as discovered spells
and unlocked tiers, per school and overall.

## UI/HUD inventory

The client has a full-screen Codex, school tabs, searchable/grouped spell grid,
inspector, ink selectors, tier buttons, actionbar slots, progress bars, respec,
seven-page illustrated guide, editable independent HUD transforms, cast overlay,
mana overlay and imbued-weapon overlay. Useful interaction lessons are:

- discovery, tier unlock and equipping are distinct visible actions;
- disabled actions name the exact missing ink/XP/access requirement;
- progress reports both spell count and tier completion;
- slot capacity changes are represented directly rather than hidden;
- the guide explains the complete source-to-cast lifecycle in the game.

We may reproduce these usability principles, not its copyrighted art/layout/text.

## World-system audit

### Present

- Existing chest loot is modified to seed discoveries.
- Existing Scroll Forge interaction becomes randomized school-focused research.
- Existing Arcane Anvil behavior is intercepted for blank-page manufacture.
- Existing Alchemist Cauldron behavior is mixed into for recycling.
- Drops and spawned item entities are intercepted to enforce the new economy.

### Absent

- No world generation, structures, rifts, anomalies, dimensions or biome rules.
- No creatures, familiars, bosses, duels, factions, nemeses or combat encounters.
- No quests, advancements, reputation, daily rotation or timed world events.
- No custom crafting station/block/entity.
- No teams, shared research or server/world research state.
- No data-pack spell-source definitions beyond two fixed global loot modifiers.

The real “world function” to learn from is contextual reuse of existing blocks and
loot tables, not new generated content.

## Public compatibility hooks we can safely consume

Use reflection and fail closed because the mod is optional and has no declared API:

- `ClientUnlockData`: revision, unlocked tier, XP invested/projected refund,
  discoveries, locked schools, school/spell access.
- `ClientModConfigCache`: revision, spell/school blacklist, configured costs,
  refund %, creative inclusion, imbued toggle, default slots and read-only views.
- `CodexProgress`: per-school/overall spell and tier counts (only when dependencies
  and client state are safely present).
- `SpellCatalog`: listed/access/blacklist checks and dynamic registry lookup.
- Server-side `SpellUnlockCapabilities.get(Player)` and `SpellUnlockData` are callable,
  but mutating them directly is fragile. Prefer observation; if synchronization is
  explicitly desired, mutate only on server, preserve stricter locks, then call the
  mod's public reconciliation/sync path.
- Iron's `SpellPreCastEvent` and Spell Actionbar's marker are the best neutral casting
  interoperability points. Arcane Horizons already marks its casts conditionally.

Do not send its packets directly, depend on private menu layout, rewrite its NBT, or
reuse its asset namespace.

## Conflicts with Arcane Horizons

1. **Authority conflict:** Codex progression is player-bound; Master Grimoire progress
   is book-bound. Automatically mirroring both directions creates duplication exploits
   when books move between players. Compatibility needs a declared policy: strict
   intersection, Codex authority, Grimoire authority, or display-only.
2. **Economy conflict:** Codex spends vanilla XP + ink; Arcane spends Insight + ink and
   practice. Charging both feels punitive; allowing either can bypass the other.
3. **Discovery conflict:** Codex grants tier I immediately; Arcane distinguishes
   revealed identity from inscribed/castable level. Preserve those meanings in UI.
4. **Casting conflict:** Codex rejects casts lacking the actionbar marker. Our existing
   conditional marker bridge is necessary, but granted level must never exceed the
   minimum allowed by both systems.
5. **Source conflict:** Codex consumes/converts scrolls, empties books and strips scroll
   recipes/loot. Arcane also studies physical sources. Event priority/order can make a
   source disappear before the other mod observes it.
6. **Drop conflict:** Codex voids/changes scroll and spellbook item entities globally;
   any Arcane mechanic expecting dropped sources can fail.
7. **Slot conflict:** Codex/Spell Actionbar owns equipped slots and may void inaccessible
   contents; Arcane's book loadout should remain logically separate unless explicitly
   exported.
8. **Blacklist conflict:** A spell visible in our large catalog can be server-blocked by
   Codex. The Grimoire must show “indexed but externally prohibited,” never imply that
   the cast will succeed.
9. **UI/key conflict:** both mods expose major book screens and casting HUDs. Avoid
   stealing Codex keybinds or drawing duplicate cast/mana bars.

## Original Arcane Horizons systems worth building

These are original equivalents inspired by system roles, not copied implementations:

### High priority

- **Acquisition routes registry:** data-driven rules describing which structures,
  mobs, trades, stations, dimensions, biomes or addon sources can reveal each spell.
  Our much larger catalog makes fixed chest lists insufficient.
- **Research encounters:** use existing compatible stations/locations as contextual
  research sites while retaining the Master Grimoire as authority. Providers register
  routes rather than hardcoding every addon.
- **Server-authoritative transaction service:** one API for source absorption, Insight,
  ink, mastery requirements, upgrades and rollback-safe receipts.
- **Access policy intersection:** a central result object reports our reason plus every
  installed external blocker and computes a safe maximum cast tier.
- **Source lifecycle arbitration:** event handlers should mark a source as claimed and
  allow each compatibility observer to record it before exactly one owner consumes it.

### Medium priority

- **Data-driven world research rewards:** injectable loot modifiers, mob/drop tags,
  structure tags and exploration milestones instead of taking over all Iron's scrolls.
- **Research salvage:** an original station or recipe family that turns duplicate
  inscriptions into configurable knowledge materials without globally deleting scroll
  recipes or drops.
- **Book-bound and player-bound profiles:** explicit import/link modes so multiplayer
  book trading cannot duplicate progression.
- **Dynamic administration/export:** commands to audit provider coverage, inaccessible
  spells, acquisition routes and authority mismatches across the full catalog.
- **In-game lifecycle guide:** generated from effective config/providers so it remains
  accurate with optional addons.

### Do not clone

- Do not duplicate Codex Pages, art, texture framing, text, exact screen composition,
  source code, recipe-manager reflection, names or tooltip prose.
- Do not globally strip scroll recipes/drop items; it is hostile to broad modpack
  compatibility and conflicts with our source-centric book.
- Do not require Spell Actionbar for our native mode. Keep the marker bridge only when
  Codex is installed.

## Recommended compatibility contract

Default to **display + strict casting intersection**, not progression mirroring:

1. Reflect Codex client/server status when installed.
2. Display discovered tier, blacklist/lock state, configured XP/ink cost and API health
   beside our own source/mastery/Insight information.
3. A native Grimoire cast is allowed only to the lowest tier accepted by both systems.
4. Never spend Codex XP/ink from our UI unless the author supplies a documented API or
   explicit integration agreement.
5. Do not auto-discover Codex spells when a book changes hands.
6. If an opt-in import is later added, make it one-way, server-admin configurable,
   idempotent, logged and non-destructive.
7. Detect Codex's source-conversion handlers and warn pack authors about overlapping
   scroll/book ingestion rather than racing event priority.

## Practical implementation backlog

1. Add a unified `ExternalAccessDecision` containing provider, discovery, maximum tier,
   blocker, cost hint and revision.
2. Enforce the minimum allowed tier at the server casting boundary and test actionbar
   marker cleanup on success, cancel, disconnect and nested casts.
3. Show Codex state as external evidence in Archive/Atlas without making its economy a
   second checkout.
4. Add GameTests for blacklist, locked school, insufficient tier, addon spell, imbued
   exception, book transfer, source-consumption ordering and reduced slot capacity.
5. Add provider-driven acquisition routes and source-claim arbitration.
6. Add diagnostics that compare our catalog with Codex-listed spells and report exact
   exclusions (creative-only, spell blacklist, school blacklist, unknown/invalid).

## Bottom line

The feature to absorb is not another spell encyclopedia. It is the coherent lifecycle
connecting world loot, physical sources, crafting stations, permanent progression,
costs, casting enforcement and feedback. Arcane Horizons can build a broader and more
compatible original version by making that lifecycle data-driven across its much larger
magic ecosystem, while treating Spell Codex as an optional external authority whose
restrictions are visible and respected.
