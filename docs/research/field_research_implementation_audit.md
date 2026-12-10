# Field Research implementation audit

This is an implementation specification for the first original Arcane Horizons world loop. It is based on the current production code and the clean-room research reports. It does not require, copy, or mutate Spell Codex, Spell's Atlas, or Artificer's Almanac internals.

## Existing seams and exact registration points

- `ArcaneHorizons` is the composition root. Register lifecycle/event listeners in its constructor beside `GrimoireMasteryEvents::onSpellCast`, register commands through its existing `commands(RegisterCommandsEvent)`, and perform SavedData repair/expiry bootstrap from `serverStarted(ServerStartedEvent)`.
- Create `field/FieldResearchSavedData` as world-owned state obtained from `server.overworld().getDataStorage().computeIfAbsent(...)`. Use one dimension-independent root named `school_equipment_complements_field_research`; every site record must still store its dimension ID. Schema begins at version 1.
- Keep field state out of `GrimoireData`. That class is physical-book NBT and already has stable `BookId`, revisioning, Insight history, discoveries, casts, loadouts, and migration. Putting world sites there would duplicate them when books are copied or replaced.
- Add personal evidence/tracking to the book only when it is a durable observation: tracked site UUID, completed-site evidence, and last viewed field revision. Put it under a bounded `FieldNotes` compound in `SEC_MasterGrimoire`; bump `GrimoireData.FORMAT` only if migration logic actually changes.
- `GrimoireData.addInsight(master, amount, reason)` is the sole reward entry point. It saturates at `Integer.MAX_VALUE` and writes bounded history. Every field reward must call it once, then `touch` and `GrimoireSync.send`.
- Add event handlers in one `field/FieldResearchEvents` class, registered on `MinecraftForge.EVENT_BUS`. The handlers must delegate to `FieldResearchService`; event classes should contain no objective rules.
- Register new packets in `ArcaneHorizonsNetwork` after ID 11 and increment protocol `VERSION`. Do not overload `GrimoireSnapshotPacket`: it transports physical-book NBT, while field sites are server-world state.
- Add the UI as a new native `FIELD NOTES` atlas section in `MasterGrimoireScreen`, preferably before `ALMANAC`. Centralize section constants/names so inserting the page does not repeat the current numeric-index coupling across render, scrolling, and click handling.
- Extend `GrimoireGameTests` for pure persistence/service invariants. Event wiring that needs real combat can use spawned entities; packet/UI layout should have separate unit/manual coverage because GameTest has no reliable client screen.

## Minimum data model

`FieldResearchSavedData` should store a map keyed by site UUID. A site contains: schema version, UUID, objective type (`survey` or `defend`), dimension, immutable center, bounded radius, school ID, provider namespace, stage/status, created/activation/expiry ticks, target, total progress, participant contribution map, rewarded-player UUID set, and optional encounter entity UUID set.

Required invariants:

- Radius, target, duration, participant count, and entity count are clamped on load and creation.
- Unknown dimensions/schools/providers remain inspectable but are suspended, not deleted.
- Unknown objective types become `BROKEN` with a diagnostic reason.
- Site mutation is server-thread only; every real mutation calls `setDirty()` and increments a world revision.
- Site completion is an atomic transition. Rewards are individually idempotent through `rewardedPlayers`.
- Expired/completed records are retained for a short bounded history, then pruned. Never retain unbounded ledgers.

## Contribution events

### SURVEY

Use `PlayerTickEvent` at `Phase.END`, server side, and sample once every 20 ticks. This is safer than chunk-load, movement, or block-interaction events: it measures deliberate presence, works across dimensions, and does not grant progress for merely teleporting through or loading chunks remotely.

Eligibility per sample:

1. Player is alive, non-spectator, in the site's exact dimension and inside its squared radius.
2. Site is active and not expired; player has a reachable Master Grimoire.
3. Player has moved at least a small squared distance or entered a new survey cell since the previous awarded sample. AFK standing must not finish a survey.
4. Award at most one contribution per player per site per sample interval. Store transient cooldown/cell data in a bounded server cache, not SavedData.
5. Only nearby active sites from a dimension/spatial index are checked; never scan the full site map for every player tick.

Recommended vertical-slice progress is unique visited cells, not raw ticks. This is deterministic, encourages exploration, and closes the simplest AFK exploit.

### DEFEND

Use `LivingDeathEvent` server side. Count a death only when the victim is a hostile mob explicitly spawned/claimed by an active AH defend site and carries persistent site UUID ownership. Resolve the responsible player through direct player damage or the owning player of a projectile/tameable where available. The responsible player must be a registered participant and within the configured contribution radius.

Do not count arbitrary hostile deaths near the center. Do not count players, allied summons, ambient/passive mobs, Atlas rift/nemesis actors, or Almanac-owned encounter actors. Remove the entity UUID from the site's live set exactly once before adding contribution. Natural despawn, `/kill`, environmental damage without an eligible participant, and deaths after expiry yield no progress.

Spawn waves only from a bounded server tick scheduler owned by `FieldResearchService`, with per-site and global mob caps. Tag entities with AH's own persistent site UUID and a Forge entity-type opt-out tag such as `school_equipment_complements:field_research_excluded`.

## Commands

Keep player-facing commands under both existing aliases where appropriate, but place mutations under the permission-2 `/arcanehorizonsadmin` tree.

- `/arcanehorizons field list [all|nearby|tracked]`
- `/arcanehorizons field locate <site>` (only reveals sites the caller may know; operators can see all)
- `/arcanehorizons field track <site|clear>`
- `/arcanehorizonsadmin field start <survey|defend> <school> [radius] [target] [duration]`
- `/arcanehorizonsadmin field complete <site>`
- `/arcanehorizonsadmin field stop <site>`
- `/arcanehorizonsadmin field inspect <site>`
- `/arcanehorizonsadmin field repair`
- `/arcanehorizonsadmin field purge_expired`
- `/arcanehorizonsadmin field validate`
- `/arcanehorizonsadmin insight give <targets> <amount>`
- `/arcanehorizonsadmin insight set <targets> <amount>`
- `/arcanehorizonsadmin insight query <target>`

The requested give command should accept `EntityArgument.players()` and add to each target's exact reachable Master Grimoire with reason `Granted by <source>`. It must report players without a Grimoire separately, synchronize every changed book, saturate safely, and return the number successfully changed. Keep the old held-book `set_insight` as a compatibility alias, but route both through one service. Amount bounds should be `1..1_000_000` for give and `0..Integer.MAX_VALUE` for set.

Commands must invoke `FieldResearchService`, not edit SavedData directly, so normal play and administration share validation, transitions, collision checks, and reward idempotency.

## Network and UI

Add a clientbound immutable `FieldResearchSnapshotPacket` containing world revision plus only sites visible/relevant to that player. Cap site count and every string/list. Send it when opening the Grimoire, tracking changes, entering a relevant dimension, and when a visible site changes materially; do not broadcast every survey tick.

Add serverbound `RequestFieldResearchPacket(bookId, knownRevision)` and `TrackFieldResearchPacket(bookId, siteId/clear)`. Handlers must find the exact physical book through `GrimoireLocator`, verify UUID/revision context, re-evaluate visibility and distance, and never trust client progress/reward fields. Store the last immutable snapshot in a dedicated client cache, analogous to `ClientGrimoireSync` but separate from inventory NBT.

Field Notes UI should show:

- tracked/nearby/history filters;
- objective, school/provider, dimension, distance, time remaining, stage, total progress;
- the local player's contribution and eligibility message;
- danger/wave state for defend sites;
- explicit `External observation` cards for optional-mod activities;
- tooltips explaining why tracking or contribution is unavailable.

Avoid another purchase path. Field Notes awards Insight as research evidence but never sells spells; Archive/Insight Shop remain the only AH purchase surfaces.

## Optional-mod collision checks

- Atlas present: consume only public Forge events/API facts. Before creating a site, reject locations within the configured exclusion radius of an observed active Atlas rift. Exclude entities tagged/identified as `spell_atlas_nemesis`, `spell_atlas_nemesis_minion`, rift actors, or Atlas `no_scaling`. Atlas events become read-only Field Notes observations and never receive AH encounter rewards.
- Almanac present: do not place sites on its workshops, vaults, seals/caches, or claim its spawned actors/items. Treat public collection/counter progress as observational evidence only. Never alter Almanac equipment NBT or counters.
- Spell Codex present: field completion may award AH Insight and discoveries, but must not auto-spend XP, auto-unlock Codex content, or silently synchronize paid unlocks. Any cross-unlock remains explicit through the existing compatibility authority.
- All three absent: native sites function without reflective class loading. Every adapter must be optional and fail closed, leaving native scheduling healthy.
- General: use unique IDs, tags, SavedData name, loot tables, advancements, and packet channel. Never inspect or mutate another mod's private SavedData.

## Exploit and failure cases

- Duplicate/copied books must not duplicate site rewards: reward idempotency is player UUID + site UUID in world state, not BookId.
- Logging out, dimension changing, dying, or dropping/switching books clears transient survey sampling state without losing legitimate contribution.
- AFK, circling within one cell, spectator mode, fake players, mounted teleportation, and chunk-loading at distance do not farm survey progress.
- Mob grinders, environmental kills, friendly-fire, summoned allies, `/kill`, entity conversion, clone/split mobs, and repeated death events do not farm defend progress.
- Two overlapping AH sites cannot claim the same entity or contribution event; deterministic owner UUID wins.
- Restart during a wave restores the site safely without duplicating mobs/rewards. Missing tracked entities are reconciled under a bounded budget.
- Clock rollback/overflow, negative NBT, enormous lists, malformed resource IDs, missing dimensions, and removed addon schools are clamped/suspended.
- Insight saturation records only the actual delta. A command reporting success must mean the target's balance changed.
- Completion racing from two events is atomic and rewards once. Completed/expired sites reject further progress.
- Snapshot requests are rate-limited, size-capped, and visibility-filtered to prevent remote scouting or packet amplification.

## Test matrix

| Area | Automated assertion |
|---|---|
| SavedData | V1 round-trip preserves two sites, dimensions, contributions, reward set, and revision |
| Malformed load | Negative/oversized fields clamp; invalid IDs suspend the site without crashing |
| Survey | Unique cells advance; same cell/AFK, spectator, wrong dimension, no Grimoire, and sub-20-tick repeats do not |
| Defend | Claimed hostile killed by participant advances exactly once |
| Defend rejection | Unclaimed mob, Atlas-tagged actor, passive mob, `/kill`, distant/nonparticipant kill do not advance |
| Lifecycle | ACTIVE -> COMPLETE and ACTIVE -> EXPIRED are one-way and dirty/revisioned |
| Rewards | Two completion calls and restart/reload still award each player once |
| Insight | Give adds actual delta, writes history, saturates, syncs; missing-book target is unchanged |
| Commands | Permission-0 cannot mutate; permission-2 start/stop/complete/repair work through service |
| Spatial limits | Creation rejects overlap/exclusion and respects per-dimension/global caps |
| Restart | Active defend wave reload does not respawn an already tracked living mob or duplicate reward |
| Packets | Unknown book/site, stale/oversized/rate-limited requests are rejected; valid snapshot is visibility-filtered |
| UI/manual | Field Notes fits smallest supported GUI scale; long mod/school/dimension names clip/wrap; scroll/click rows align |
| Compatibility | Run native-only, +Codex, +Atlas, +Almanac, and all-three profiles; no hard class link and no duplicate rewards |
| Regression | Existing discovery, mastery, Insight purchase/refund, class switching/loadouts, and Grimoire snapshot GameTests remain green |

## Recommended implementation order

1. Versioned records, codecs/NBT load validation, SavedData, and service transitions.
2. Commands including `insight give`, with no natural scheduler yet.
3. SURVEY event contribution and tests.
4. DEFEND claimed-entity lifecycle and tests.
5. Separate snapshot packets/client cache.
6. Native Field Notes page and tracking action.
7. Atlas exclusion/observation adapter, then Almanac observational hooks.
8. Natural scheduling, datapack definitions, reward loot tables, and final compatibility matrix.

This order makes the first playable build controllable by operators, testable without waiting for world scheduling, and safe to expand without moving authority into the client or physical book.
