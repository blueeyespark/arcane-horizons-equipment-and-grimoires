# Conversation decisions: book, storage, rituals and compatibility

Recorded 2026-12-12 from the recoverable owner messages in this working thread.
This supplements, rather than replaces, [the Gateway roadmap](FUTURE_PLANS.md),
[the broader planning inventory](COMPLETE_PLANNING_INVENTORY.md), existing
compatibility evidence and current source. It is a structured decision record,
not a complete raw chat export or a claim every requested feature is finished.

## Shared working agreement

- One integrated Equipment & Grimoires product: `school_equipment_complements`.
  Gateway and Forgotten Realm belong here. Keep separate owner projects separate.
- Put implementation, editable assets, decisions, reproducible builds, tests and
  outstanding work in GitHub so ChatGPT and Codex can follow the same plan.
- Work on branches/PRs. Another session must read the active PR as well as main;
  unmerged branch changes are not automatically present on main or installed.
- Preserve inventories, learned spells, saved progress and approved art while
  repairing adjacent systems. Do not patch or bundle other mods' classes/jars.
- Owner allows reworking earlier ideas to fit the intended product. This does
  not authorize silently dropping requirements, inventing tests or releasing.

## Book and storage polish

| Owner decision | Implementation / acceptance boundary |
|---|---|
| Main Arcane Storage should be the single storage experience; a separate Legacy Vault is redundant. | Preserve/migrate stored items when consolidating. Existing vault classes or screenshots are not proof this request is completed. Audit current storage behavior before changing it. |
| Thoroughly polish storage and the whole book, including workshop flows, layout, readability and behavior. Use the workspace storage reference pack. | Check real menus, item movement, persistence and supported integrations; compile success alone is insufficient. Rework ideas where necessary for a coherent book. |
| Page/school navigation needs a separate backwards button, doing exactly one reverse step, alongside the existing forward control. | Do not require cycling through every school to return to Holy or holding a modifier on the forward control. Preserve configurable next/previous bindings; screenshots show Mouse 5 / Mouse 4 as the user's choices. |
| Release builds should be polished and out of development mode, with the requested release filename/version. | Historical recipe/compatibility patch was to stay 5.0.1. That historical release constraint does not rename the current Gateway development candidate to 5.0.1. Publishing still requires explicit owner direction. |
| Utility ingredients/runes should help explain the Grimoire's equipment buffs. | Do not remove them merely because they are not conventional spell schools. Do not rebalance the displayed bonuses from an old screenshot without checking live source and approval. |

## Acquisition and learning progression

- A fresh Grimoire must not automatically learn every spell. Absorbing scrolls
  and spellbooks exists so players still earn their spell collection.
- Distinguish **school access**, **learned spells**, **mastery** and **Insight**.
  Rune attunement opens a school; it must not grant all spells or free mastery.
- Preserve legitimate inscriptions from consumed books. The prior recipe repair
  explicitly accepts repeated qualifying book types, rather than secretly
  requiring four different types; preserve spells from all seven book inputs.
- Four player-selected high-capacity books may be all identical, all different,
  two pairs, or any mixture. Examples include four Villager Bibles, one Villager
  Bible plus three other qualifying books, or two of each of two types.
- Current qualification is at least eight spell slots, subject to the authored
  qualifying tag and canonical-book exclusions. See
  [MasterGrimoireRecipe.java](../../src/main/java/com/blueeyespark/schoolequipment/recipe/MasterGrimoireRecipe.java).

## Master Grimoire creation ritual: approved design

The ritual **replaces** normal crafting-table creation. It is not an additional
cheap crafting route. The original recipe becomes a placed pedestal layout.
The owner explicitly swapped the Rotten Spell Book and Ancient Codex positions;
this means exchange their spots, not replace either ingredient.

Current source/guide layout, north to south (whole-pattern rotations supported):

| West | Center | East |
|---|---|---|
| Eldritch Manuscript | Chosen qualifying book | Chosen qualifying book |
| Ruined Book | Ancient Codex | Rotten Spell Book |
| Chosen qualifying book | Chosen qualifying book | Nether Star |

Ancient Codex here is Iron's `netherite_spell_book`. Use actual registry identity
rather than guessed names from screenshots. Leave two empty blocks between
inner pedestal bases in the expanded layout. Actual coordinates and alternate
layouts are defined in
[GrimoireConvergenceRitual.java](../../src/main/java/com/blueeyespark/schoolequipment/recipe/GrimoireConvergenceRitual.java).

- Start using a staff (the current interaction is sneak-right-click at center).
- Channel mana over time. End-game orb upgrades should make the cost attainable
  but still meaningful; the owner did not want an extreme mana requirement.
- The animation initially completed too fast. Owner requested about 30-60 seconds
  so players can watch it; the implemented choice is 45 seconds (900 ticks).
- Current cost is 600 total mana, four 150-mana pulses. The player's displayed
  pool reached roughly 2,550 in one armor/staff test; that was motivation for
  sensible end-game pacing, not a new required maximum or a cost formula.
- Require all eleven original core Iron rune offerings except Blank Rune.
  Source list: Fire, Ice, Lightning, Holy, Blood, Evocation, Ender, Arcane,
  Cooldown, Protection and Nature runes.
- **Counts matter:** the owner sometimes called these eleven schools. Current
  implementation has eleven rune offerings and nine base school IDs, not eleven
  independently registered spell schools. Utility runes still belong in the cost.
- The inner ring has nine ingredients; the next raised ring has eleven core rune
  pedestals with Wisewood Bookshelf supports. Preserve the owner's open-front
  shape and height references; consult source coordinates, not an invented ring.
- Completing base creation opens the base school pages. It does not teach every
  registered spell. Preserve actual learned spells imported from the books.
- Text explaining missing inputs must be readable: use wrapped chat/book text
  and useful coordinates rather than an action-bar sentence cut off at the edges.
- Interrupted or invalid rituals should not lose ingredient offerings or produce
  duplicate outputs. Check support blocks, input snapshots and real mana state;
  displayed maximum mana alone does not prove the layout is valid.

## Third ring / addon school attunement

Approved next-layer design:

1. Use the existing **third ring of twenty outer pedestals** for supported addon
   runes. Do not add a fourth ring just to handle more school integrations.
2. Allow both acquisition paths: place addon runes during initial Grimoire
   creation, or put an already-created Grimoire at the center and attune later.
3. One supported rune unlocks its corresponding addon school. Unused offering
   positions may be empty; the actual pedestal/support structure still must
   match. Current outer supports use two Wisewood Bookshelves below each pedestal.
4. Consume one offering for each distinct successful school unlock, only on
   successful completion. Reject ambiguous/invalid offerings and duplicates
   without destroying inputs. Keep existing learned spells and other book data.
5. Use registered school/item identities, provider-owned focus information and
   explicit verified exceptions. Do not assume a school/rune exists in every pack.

**Wind:** saved pedestal data identified `wind_spellbooks:wind_rune`; target school
is `wind_spellbooks:wind`. Wind 1.0.3 uses a feather as its school focus, so a
focus-only lookup missed its separate rune. An explicit mapping is present in
[SchoolAttunement.java](../../src/main/java/com/blueeyespark/schoolequipment/grimoire/SchoolAttunement.java).
The owner's speculation that the pack maker modified Wind was not established;
missing rune recognition was the confirmed issue. The GPT pack's crash inventory
showed Wind 1.0.0, which needs separate acceptance from reference 1.0.3.

[Issue #5](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/issues/5)
keeps Wind/third-ring live acceptance **deferred future work** at the owner's
request. Creation-time and later-attunement code exists, but the old unfinished
149-test addon fixture is not a completed pass. Gateway 13's tests do not close
this addon acceptance work.

## Iron-themed compatibility discovery and planned builds

- Search Iron-related addons broadly for **spells, schools, upgrade orbs and
  magic books**, not just a few familiar addon names. Include workspace magic
  playtest packs and the actual selected Clockwork pack; Yay alone is insufficient.
- Keep a reusable inventory with **Done / Started / New** work queues, exact mod
  versions and evidence. Finish known integrations in batches, then add more
  discoveries without repeatedly redoing integrations already accepted.
- A name appearing in a pack, a recipe browser or a screenshot is discovery,
  not proof of compatibility. Separate code implemented, archive checks, native
  fixture acceptance, current-pack live testing and release support.
- No finite search proves every future Iron addon has been found. Continue the
  inventory as new archives/providers appear; do not label an untested list done.
- Use existing records instead of inventing completion statuses:
  [Iron addon knowledge](../compatibility/IRON_ADDON_KNOWLEDGE.json),
  [new candidates](../compatibility/NEW_IRON_ADDON_CANDIDATES.md),
  [version matrix](../testing/IRON_ADDON_VERSION_MATRIX.md), and
  [current readiness](../testing/CURRENT_COMPATIBILITY_READINESS.md).
- Larger deferred compatibility work and quarantined foreign archives retain
  the restrictions in AGENTS.md. This sync request does not reactivate them.

## Gateway and Forgotten Realm: continuing roadmap

[Future plans](FUTURE_PLANS.md) and
[the planning inventory](COMPLETE_PLANNING_INVENTORY.md) preserve the detailed
Gateway art direction, nine schools, nine magical biomes, safe travel, sanctuary
trials, Forgotten Chapel/academy settlement, lore, Grand Convergence, Eldritch
threads, Master Staff gem sockets, original equipment, future mobs/bosses and
possible eventual official modpack. Those later concepts are not all implemented.
Preserve the approved outer circle, central light and runestone art; connect the
interior rather than leaving blank square-like voids or random white dots.

The owner selected **Gateway travel, safe return and source integration first**.
Gateway 13 implements that slice; its exact source/assets and completed tests are
in [BUILD_13_HANDOFF.md](BUILD_13_HANDOFF.md) and
[BUILD_13_VERIFICATION.json](BUILD_13_VERIFICATION.json). It has 138 current-target
checks (127 native + 11 Gateway), 46 historical checks and native package parity.
Full-pack rendering, restart behavior and production multiplayer remain pending.
[Issue #6](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/issues/6)
records the 12.8 biome registry crash and its repair.

## Installation decision in this follow-up

The owner explicitly selected **regular `1.20.1 Clockwork Server SMP  edit`**, not
`1.20.1 Clockwork Server SMP  gpt  edit_`. Gateway 13 replaced March 9 in the regular
edit profile with a verified backup. Other 149 top-level mod archives were
unchanged; saves/configuration were not modified. See
[the installation receipt](GATEWAY_13_REGULAR_SMP_INSTALL.json).
The GPT edit profile was not updated by this installation; earlier 12.8.1 repair
history must not be mistaken for Gateway 13 deployment there.

For another ChatGPT/Codex session: read this decision record, AGENTS.md, ROADMAP,
the Gateway roadmap and the active **PR #7 / feature/gateway-safe-travel** branch.
Keep implemented, locally tested, installed, live-accepted, merged and published
as separate states. Add future decisions rather than relying on chat memory.
