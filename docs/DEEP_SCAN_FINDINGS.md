# Deep Scan Findings

This document records clean-room architectural findings from the supplied Spell Codex and Spell's Atlas binaries and the resulting Arcane Horizons audit.

## Spell Codex

- Separates catalog policy from UI: enabled, craftable, blacklisted, locked-school, and locked-spell checks happen before presentation.
- Keeps unlock state in a player capability and explicitly synchronizes it.
- Treats discovery, tier unlocking, spell inspection, and action-bar placement as separate operations.
- Uses server menus/slots for authoritative action-bar mutations.
- Provides configuration for pack authors rather than assuming every registered spell belongs in the catalog.

## Spell's Atlas

- Separates persistent server data from a volatile synchronized client cache.
- Tracks discovery, casts, damage, healing, kills, claims, perks, and other systems independently.
- Uses configurable sorted mastery thresholds and dedicated payloads for partial updates.
- Builds guide pages from data resources with requirement checks.
- Spell cards support level stepping, source information, unique spell stats, and comparison.
- Its very broad feature surface is powerful but tightly coupled; Arcane should adopt only book-centered systems.

## Arcane audit

Fixed in 4.8:

- Identical sources could be consumed despite already existing in the archive. Import is now transactional per school and duplicates fail without consumption.
- Internal or non-craftable spells polluted discovery totals and appeared permanently unobtainable. The catalog now limits unknown entries to obtainable spells while retaining unusual spells already learned.

Remaining priorities:

1. Explicit server-to-client snapshots while the book screen is open.
2. Configurable mastery thresholds and catalog exclusions.
3. Compact source records instead of full copied item stacks to control NBT growth.
4. Separate discovery, spell-level upgrade, and source-history concepts.
5. Game tests for duplicate imports, mixed-school sources, legacy migration, loadout ordering, and malformed NBT.

Implemented in 4.9:

- New source history stores only a stable fingerprint and item identifier instead of a full item-stack copy. Legacy records are compacted when their page next receives a source.
- Mastery thresholds are pack-configurable and normalized into ascending unique values.
- Pack authors can opt into showing enabled non-craftable spells in the archive.

Implemented in 4.10:

- Absorption now distinguishes newly discovered spells from level upgrades.
- A unique but weaker/equal source is rejected without consumption because it provides no progression.
- Higher-level copies upgrade a spell directly; lower levels can never overwrite stronger knowledge.
- The spell page and Guide explain the upgrade path, and absorption reports discovery/upgrade totals.

Implemented in 4.11:

- Repeated known spells are converted into Arcane Insight when their source is consumed.
- Insight earnings use configurable base and source-level values.
- Undiscovered spells can be unlocked from their spell page with a configurable base cost plus maximum-level scaling.
- Currency is stored on the individual Master Grimoire, and all awards and purchases are server-authoritative.

Implemented in 4.12:

- Insight rewards and unlock prices now scale by Iron's actual rarity at the relevant spell level.
- Default rarity multipliers are Common 1x, Uncommon 2x, Rare 4x, Epic 7x, and Legendary 12x.
- Every reward and cost multiplier remains independently configurable for pack balancing.

Implemented in 4.13 after visual play-test review:

- Increased the book height and established a protected header region so spell cards never render under navigation tabs.
- Reflowed the learned-spell card, mastery bar, action button, upgrade hint, and casting circle into non-overlapping bands.
- Added repeat-copy Insight value directly to each learned spell card.
- Centralized all Insight calculations so server awards and client previews cannot silently drift apart.

Implemented in 4.14:

- Added a one-click All / Learned / Unknown archive filter without consuming more vertical space.
- Spell-row and large-icon hover cards now expose rarity, registry source namespace, resource ID, and the spell's own level-specific unique statistics.
- Addon-provided tooltip failures are contained so one malformed spell cannot crash the whole grimoire screen.

Implemented in 4.15 after economy play testing:

- Unlock-cost rarity multipliers now follow a steep fallback curve: Common 1x, Uncommon 4x, Rare 12x, Epic 35x, Legendary 100x.
- Rare and higher purchases require school mastery by default: Rare rank 1, Epic rank 2, Legendary rank 3.
- The locked page reports the exact Insight shortage or mastery gate.
- Direct discovery by finding and absorbing the spell remains unrestricted, preserving exploration as the preferred route.

Implemented in 4.16 after acquisition-path inspection:

- Unlock price now combines level, rarity, and acquisition difficulty instead of rarity alone.
- Non-craftable, native-research, Eldritch-school, and Pocket Dimension paths have configurable difficulty multipliers.
- Pocket Dimension defaults to an additional 10x acquisition multiplier because its manuscript path uses Ancient Knowledge Fragments and an Echo Shard.
- Spells that enforce their parent mod's native learned capability cannot be purchased until that native research is complete; the grimoire no longer advertises an unlock it cannot cast.
# Upgrade-system follow-up (4.17)

- Spell Codex's tier-unlock flow was re-checked: later tiers cost more and every request is validated on the server. Arcane Horizons adopts those principles without copying its implementation.
- Spell Atlas's level-stepping and mastery thresholds were re-checked: the useful idea is an explicit next-level action supported by long-term practice progression.
- The Master Grimoire now has two complementary upgrade routes: absorb a genuinely higher-level source or buy one level with Arcane Insight.
- Purchased upgrades price the target level, its rarity, and acquisition difficulty. High-rarity target levels require school mastery, and native spell research remains mandatory.
- The Guide is split into two bounded pages so instructions no longer overflow the parchment.
- Guide controls and the empty-archive hint use Minecraft's live translated key-mapping names, so remapped controls are reflected immediately.

## Comparative gap audit after 4.17.1

Repeated inspection covered catalog policy, persistence, networking, tier transactions, source discovery, spell cards, filters, mastery, configuration, commands, validation, rewards, and client notes.

### Correctness gaps to fix first

1. Upgrade requests do not include the level the client expects. A replayed request can therefore buy the next level again. Add an expected-current-level field and reject stale requests.
2. Mastery currently records any matching cast while a Master Grimoire is found and its school is active; it does not prove the cast came from that Grimoire. Add casting-source attribution or a short server-side equipped-loadout token.
3. The screen reads a client ItemStack directly and closes after purchases. Add an explicit, immutable server snapshot with a revision number so multiplayer/open-screen state cannot become stale.
4. Multiple held/equipped Master Grimoires are resolved by first match with no stable identity. Give each book a UUID and include it in mutating requests.

### Core book systems still missing

- Pack-author catalog policy: per-school and per-spell exclusions, explicit inclusion, and per-spell/per-tier cost overrides.
- Acquisition intelligence: show known carriers, crafting/forge path, loot or structure hints, required ink/focus/materials, and why a spell is difficult.
- Rich archive tools: namespace/addon filter, rarity filter, level/maxed filter, sorting, favourites, and personal notes.
- Completion progression: school and total tier completion, milestone feedback, optional advancement/loot rewards, and a clear completion ledger.
- Safe respec: configurable partial Insight refund for purchased levels, without removing naturally absorbed discoveries unless explicitly configured.
- Better feedback: discovery/upgrade toasts and a transaction receipt/history for recent Insight gains and spending.

### Reliability and ecosystem gaps

- Administrative commands for inspect, grant, remove, set level, set Insight, reset, repair, and export.
- Automated migration and malformed-NBT tests, transaction replay tests, mixed-school imports, duplicate sources, loadout ordering, and multiplayer synchronization tests.
- Runtime validation report for missing spell IDs, invalid school links, impossible configured costs, and addon spells that throw while rendering statistics.
- Public read-only API/events for discovery, level upgrade, Insight changes, mastery ranks, and active-school changes so future addons do not edit NBT directly.
- Data-driven Guide pages with mod/feature requirements instead of hard-coded two-page text.

### Features intentionally outside the Master Grimoire core

Spell's Atlas also contains world difficulty scaling, nemeses, duels, reactions, familiars, gear sets, bestiary, titles, daily challenges, rankings, and a perk shop. These are broad RPG systems, not missing book fundamentals. They should remain future addons so the Master Grimoire stays stable and focused.

## Implemented in 4.18.0: transaction and identity hardening

- Upgrade requests include the exact spell level shown to the player. The server rejects stale or replayed requests before charging Insight.
- The network protocol was advanced so older packet layouts fail compatibility negotiation instead of being decoded incorrectly.
- Every Master Grimoire has a stable UUID. Legacy books receive a deterministic transitional identity which is persisted on the first exact-book mutation.
- All screen mutations address that UUID across both hands and all Curios slots, preventing the wrong Grimoire from being edited when several exist.
- Mastery uses Iron's actual casting item and requires the spell to be in that exact Grimoire's active casting circle. Other books and scrolls can no longer farm its mastery.

## Implemented in 4.19.0: revisioned server snapshots

- Opening with the configured Grimoire key requests the exact book from the server before constructing the screen.
- Snapshots contain the stable book UUID, monotonically advancing revision, and authoritative item data.
- School changes, casting-circle edits, reordering, unlocks, and upgrades return a new snapshot to the client.
- An already-open matching screen refreshes from the snapshot; stale snapshots are discarded.
- The network protocol was advanced again to prevent 4.18 clients from using a server that expects snapshot packets.

## Implemented in 4.20.0: catalog policy and archive navigation

- Pack authors can exclude namespaces, schools, or individual spell IDs from new Grimoire discovery and Insight unlocks.
- Already learned spells remain visible and usable even if later excluded, protecting existing worlds from configuration changes.
- School-wide cost percentages, exact per-spell unlock prices, and exact per-target-level upgrade prices are configurable.
- The server enforces exclusions and all cost overrides rather than trusting the screen.
- Archive navigation now combines text search with knowledge-state, rarity, and source-mod filters.

## Implemented in 4.21.0: acquisition intelligence and completion

- Unlock and upgrade controls expose an acquisition-analysis tooltip instead of only displaying a price multiplier.
- The analysis reports target level/rarity, comparable ink tier, crafting availability, native research, special exploration path, rarity and difficulty multipliers, final price, and possible school carriers.
- The Mastery page separately tracks discovered spells, acquired spell tiers, tier-based completion percentage, and cast mastery.
- Completion calculations respect catalog exclusions while retaining already learned spells, preventing impossible or misleading totals.

## Implemented in 4.22.0: safe respec and Insight ledger

- Natural source levels and Insight-purchased levels are tracked separately.
- Every new unlock/upgrade purchase records its exact cost and level transition; legacy natural knowledge is conservatively protected on the first later purchase.
- Shift-click respec refunds a configurable percentage of recorded spending and restores the highest naturally absorbed level instead of blindly deleting the spell.
- A spell reduced to zero is removed from the casting circle and the materialized Iron spell container is refreshed.
- The Guide includes a bounded Insight Ledger with the latest twelve earnings, purchases, upgrades, and refunds.
- A new server-authoritative refund packet uses exact-book identity and expected-level replay protection.

## Implemented in 4.23.0: administration, repair, and validation

- Permission-level-2 commands under `/arcanehorizonsadmin` inspect held books, set Insight, correct/remove spell levels, repair data, and validate configuration.
- Repair removes missing, disabled, or wrong-school spell entries; clamps impossible levels; clears unsafe ledgers; and cleans casting circles.
- Runtime validation checks namespace syntax, school/spell exclusions, school and spell cost overrides, target upgrade levels, and registered spell level ranges.
- Validation warnings are logged at server startup and can be requested in-game without restarting.

## Fresh three-pass equivalence audit after 4.23.0

The supplied Spell Codex 1.6.10 and Spell's Atlas 1.85.2 JARs were re-indexed at the class, resource, UI-action, persistence, and network boundaries. This is a behavior-level comparison only; Arcane Horizons keeps its own implementation and physical-book identity.

### Systems with a direct or stronger Master Grimoire equivalent

| Reference behavior | Arcane Horizons equivalent | Status |
|---|---|---|
| Spell discovery and unknown catalog entries | Absorb books/scroll-capable sources, archive known and unknown inscriptions | Present |
| School pages/tabs | Absorbed school pages with an active school | Present |
| Searchable spell catalog | Text, learned-state, rarity, and addon namespace filters | Stronger equivalent |
| Spell inspection and level preview | Rarity, mana, cooldown, cast type, unique statistics, and adjustable preview level | Present |
| Actionbar/loadout assignment | Ten-glyph per-school casting circle with server-side add/remove/reorder | Present |
| Tier/level unlocking | One-level Insight upgrades and higher-level source absorption | Equivalent |
| Configurable school/spell costs | School percentage, exact unlock, and exact target-level upgrade overrides | Present |
| Rarity-scaled progression | Separate earning and steep purchase multipliers by rarity | Present |
| Discovery/progression currency | Arcane Insight from repeated absorbed knowledge | Equivalent, book-themed |
| Mastery cast counts and thresholds | Exact-book, exact-loadout per-spell cast recording plus school ranks | Present |
| Completion bars | School discovery, acquired tiers, total completion, and cast mastery | Present |
| Respec/refund | Purchase-ledger refund that preserves naturally absorbed levels | Stronger/saner equivalent |
| Catalog blacklist/policy | Namespace, school, spell exclusions and non-craftable policy | Present |
| Acquisition/source hints | Craftability, ink tier, carrier books, native research, special path, and difficulty | Partial but useful |
| Client/server synchronization | Immutable book snapshot, UUID, revision rejection, and server-authoritative actions | Stronger physical-book model |
| Admin inspection/correction | Inspect, set Insight, set/remove levels, repair, validate | Present |
| Runtime validation | IDs, links, cost syntax, target levels, and registered level ranges | Present |
| Live key labels | Tooltip and Guide read the currently mapped keys | Present |
| Recent currency feedback | Bounded per-book Insight transaction ledger | Present |

### Core-book gaps still worth implementing

1. **Per-spell mastery rewards.** Casts are stored per spell, but ranks and gates are currently school-wide. Add a spell mastery rank/progress display and modest configurable rewards. Avoid Atlas's automatic free spell levels by default because that would bypass the book's absorption and Insight economy.
2. **Material-backed purchased upgrades.** Codex requires rarity-matched ink as well as XP. Arcane currently charges only Insight. A balanced equivalent should require matching ink for Rare, Epic, and Legendary upgrades, configurable per rarity; ordinary upgrades can remain Insight-only.
3. **Exact recipe and loot intelligence.** Current acquisition analysis is heuristic. Add recipe-manager lookup, visible ingredient lists, known loot/source hints, and optional JEI/EMI handoff without hard dependencies.
4. **Favourites, sorting, and personal notes.** Atlas has local favourites/notes and quick search. Arcane has search and filters but lacks favourites, alphabetical/rarity/mastery/cost sorting, and notes.
5. **Milestone rewards and feedback.** Completion is measured but does not grant configurable rewards, advancements, or strong rank-up/discovery feedback. Rewards should be data-driven and optional so packs control balance.
6. **Data-driven Guide.** The current bounded Guide is hard-coded. Atlas demonstrates useful resource-driven pages with mod/feature requirements. Arcane should load its own page format from data/resources and fall back safely when entries are invalid.
7. **Public addon API/events.** Future addons still need read-only queries and discovery, upgrade, Insight, mastery-rank, and active-school events instead of touching NBT.
8. **Automated regression coverage.** Duplicate absorption, mixed schools, replayed transactions, migration, malformed NBT, loadout order, refunds, and multiplayer snapshot ordering still need tests.

### Useful polish, but not required for feature equivalence

- A dedicated quick-search overlay accessible without opening the full book.
- Discovery, upgrade, and mastery-rank toasts/sounds.
- Generated `known_spells` diagnostics for pack authors.
- Screen-local persistence of last school, filters, sort, and selected spell.
- Optional HUD positioning for the casting circle and mastery progress.

### Atlas systems intentionally deferred to addons

Damage/healing/kill statistics, perks, builds, daily spells, pack goals, challenges, rewards, affinities, titles, familiars, reactions, set bonuses, nemeses, duels, rankings, bestiary, anomalies, world difficulty scaling, loot magnet, and cosmetics are valuable RPG systems but are not necessary to make the Master Grimoire complete. Folding them into the core book would increase coupling and balance risk; they should consume the future public API as separate addons.

## Implemented in 4.24.0: practiced mastery and material-backed upgrades

- Existing exact-spell cast records now have an economic reward: each mastery rank discounts that spell's purchased upgrade by 5%, capped at 25% by default.
- Practice never grants free levels and therefore cannot bypass absorption, native research, or the Insight economy.
- Purchased target tiers consume configurable matching ink: none for Common/Uncommon, one Rare, two Epic, and three Legendary ink by default.
- Both Insight and ink are checked and consumed on the server. Creative-mode players bypass material consumption.
- The spell page shows held/required ink, the acquisition tooltip explains the material, and the Guide describes the combined practice/Insight/material route.

## Implemented in 4.25.0: portable favourites

- Right-clicking a learned archive row toggles it as a favourite; undiscovered entries cannot be favourited.
- Favourites are stored on the exact Master Grimoire rather than in a global player file, so each physical book keeps its own curated archive when moved between players.
- Favourite mutations are validated on the server, revisioned, and returned through the existing authoritative snapshot flow.
- Favourite spells sort ahead of the rest of the archive while preserving learned/unknown and alphabetical ordering inside each group.
- Rows and hover details expose favourite state and the right-click control.

## Implemented in 4.26.0: page-switching release fix

- The cycle-key packet now identifies the exact physical Grimoire by UUID instead of mutating whichever book the server happens to find first.
- A successful cycle increments the book revision and returns an authoritative snapshot, eliminating client/server disagreement between the displayed school and materialized casting loadout.
- The network protocol was advanced because the cycle packet now carries identity data.
- The open screen rebuilds its ordered page list from every accepted snapshot and safely falls back if the active page was removed or became stale.
- Both key cycling and in-world sneak-use cycling now update the revision whenever the active school changes.

## Implemented in 4.27.0: earned Insight economy

- Spell sources now exist only for discovery and natural level upgrades. Equal/weaker duplicates award no Insight, make no book mutation, and are not consumed.
- Qualifying casts from the exact Master Grimoire advance a rate-limited study meter; ten casts earn one Insight by default, with at most one qualifying cast per second.
- A new craftable Arcane Insight Crystal grants 25 configurable Insight to a held or Curios-equipped Master Grimoire when consumed.
- The crystal recipe uses Arcane Essence, an Amethyst Shard, and an Experience Bottle, giving the currency a physical magical cost.
- Cast rewards, crystal value, and the anti-spam interval are pack-configurable and server-authoritative.
- The spell page, absorption feedback, and Guide no longer advertise duplicate-copy Insight.

## Implemented in 4.28.0: catalog repair

- Undiscovered spells can no longer be bought with Insight. A real spellbook or scroll source is required for initial discovery; Insight is reserved for upgrading known inscriptions.
- The legacy unlock packet remains safely decodable for protocol stability but always rejects discovery purchases on the server.
- A shared null-safe catalog policy now drives archive rows, completion totals, tooltip counts, and namespace filters, preventing those views from disagreeing.
- Broken addon spells with missing/throwing school metadata are skipped instead of crashing catalog construction.
- Namespace filters contain only entries actually listed in the current catalog and reset when switching schools.
- Learned counts exclude stale or invalid NBT entries, unknown rows say to find a real source, and text search no longer leaks undiscovered spell names.

