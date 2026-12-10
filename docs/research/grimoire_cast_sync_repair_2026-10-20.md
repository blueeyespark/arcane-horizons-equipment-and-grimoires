# Master Grimoire cast synchronization repair - 5.6.62

## Confirmed cause

Inspected the installed Iron's Spells 1.20.1-3.16.3 bytecode. `Utils.serverSideInitiateCast` and the quick-cast path call `AbstractSpell.attemptInitiateCast` with `ItemStack.EMPTY`, a cast source and the selected equipment slot. The slot is preserved in `MagicData#getCastingEquipmentSlot` during `SpellOnCastEvent`.

The former Arcane Horizons handler required a concrete casting item or a visibly held Master. Its pre-cast capture ran before Iron assigned the current casting item, so it could also observe the previous cast's stack. A Master equipped in Curios while a staff was held therefore received no mastery even though study and discovery could still advance.

## Implementation

- Resolve the exact source through Iron's recorded equipment slot, including the primary `spellbook` slot and `identifier_index` Curios slots.
- Preserve direct item-use support and use Iron's selected spell only as a fallback when the casting path supplies neither an item nor a slot.
- Require the actual source to be a Master with the spell learned. Foreign books, scrolls, command casts and unrelated held Masters cannot receive mastery.
- Remove the inaccurate pre-cast capture and its transient map.
- Persist Curios book identities before changing counters and send the existing versioned snapshot after updating the server book.
- Isolate provider item construction/metadata failures during relic catalog discovery. The dedicated-server tests identified Hyper 'N Hiei's Berserker armor metadata as loading `LocalPlayer` on the wrong side; those entries are skipped if their metadata fails, allowing the rest of the catalog to function.

## Verification

Command: `gradle build runGameTestServer -PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false`

Forge 47.4.10, Java 17: **all 48 required tests passed**. The three excluded addons are existing dedicated-server harness exclusions; no playable pack jars were removed.

The new regression posts 21 `SpellOnCastEvent` events through Forge's actual event bus for a Curios-equipped Master, with an empty casting-item stack and a stick in hand. It asserts 21 per-spell, school and total casts, rank-1 school mastery, a persistent physical book identity and preserved counters/revision after snapshot encode/decode. A second regression covers multiple Masters, indexed Curios slots, direct item use and rejection of unrelated foreign sources.

The tests use a Forge FakePlayer with Iron's login-equivalent magic state initialized. They validate event handling and packet serialization, not visual rendering or a real remote client's network delivery. Player confirmation after restarting remains the final visual acceptance step. Historical uses that were never recorded cannot be reconstructed from these counters.

## Deployment correction

The subsequent Yay Test Pack log showed its 18:17:59 launch still loading 5.6.57. The initial 5.6.62 deployment had updated only `magic test/mods`, while both `yay  test pack/mods` and `magic play test/mods` retained 5.6.57. Both playable profiles have now been updated to the identical tested 5.6.62 jar, SHA-256 `25B52E9D655B77550C65717881F0354EA5E169C6DBCAB743012C187BF81E2A19`. Old jars were moved into each pack's `disabled_previous_versions` directory with a `.disabled` suffix. A full Minecraft restart is needed; leaving and re-entering a world does not reload mod classes.

## 5.6.63 - Right-click staff path

The next Yay launch confirmed 5.6.62 was running, but the user still observed zero mastery across spells. Read-only NBT inspection found a Graybeard Staff in the main hand and a Master Grimoire in Curios' primary spellbook slot. Prior journal entries showed real spell events being classified as observations with zero mastery.

Further inspection of Iron 3.16.3's `CastingItem#use` confirmed a second contract: right-click staff use selects its spell through `SpellSelectionManager`, but passes the physical hand slot to `attemptInitiateCast`. Resolving that slot alone finds the staff rather than its supplying book. The previous test covered cast-key routing but did not exercise actual staff item-use.

5.6.63 recognizes delegating `CastingItem` tools while excluding `ISpellbook` items. It captures the exact selected supplier at pre-cast without reading stale casting-item state, retains negative evidence for foreign sources, and applies that identity when the held staff completes the matching spell. Records clear on completion/logout. Journal evidence now includes source, equipment slot and casting item for future diagnoses.

Verification: **all 49 required Forge tests passed** with the existing Specs/Icy/Echo dedicated-server harness exclusions. The new regression invokes the real Graybeard Staff `use` method and Iron's `castSpell` execution, alternates main/offhand use, changes the selected wheel spell during windup, and verifies that ten executed casts advance both spell and school mastery to rank 1 without crediting the newly selected spell. Starting a cast alone does not increment mastery.

Installed matching 5.6.63 production jars into `magic test`, `yay  test pack`, and `magic play test`. SHA-256: `51BB19C67E0716046EF2518A1D4202AE412ABD582153E5EE88914666E6E3EFEA`. Prior 5.6.62 jars remain recoverable under each pack's `disabled_previous_versions` directory. No player save data was edited.
