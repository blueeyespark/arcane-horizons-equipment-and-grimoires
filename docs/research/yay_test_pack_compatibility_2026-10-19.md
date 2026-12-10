# Yay Test Pack Compatibility — 2026-10-19

Target: `yay  test pack` (150 active jars), Minecraft 1.20.1.

## Completed adapters

- Iron's Spells 3.15.6: required foundation; registry-driven spell, equipment, inscription, provenance, and market support.
- Botania 451: mana, relic, Curio, recipe, and world ownership preserved; no mana/Insight conversion.
- Arcane Essence Plus (`arcaneessenceblock`): items, blocks, recipes, and loot remain provider-owned.
- Spells Gone Wrong 2.0.2: failed-cast consequences and animation state remain provider-owned; Arcane Horizons does not replay or suppress outcomes.
- Custom Villager Trades 20.25.0: registered listings are discovered after trade registration; exact inputs, outputs, NBT, and deterministic variants are preserved.
- Villager Edit 1.0.0: live per-entity edits are never mutated or mistaken for globally registered offers.
- Bountiful 6.0.4 and BountyCraft 1.1.5: contracts, progress, reputation, encounters, emeralds, and loot payouts remain provider-owned.
- Create: Numismatics 1.0.15: coins/currency can be represented in source offers, while bank accounts, shops, and exchange authority remain external.
- Villager Workers 2.0.3 and Villager Recruits 1.15.2: actors, inventories, jobs, commands, and AI are excluded from generic ownership and reward assumptions.

## Villager-market guarantees

- Each deterministic trade result is a separate transaction; the UI does not rotate through variants.
- The server reconstructs and validates the selected variant before charging Insight.
- Both input stacks, output NBT, enchantments, counts, profession, level, listing index, and roll identity are preserved.
- A broken third-party listing is isolated; runtime or linkage failures cannot take down the entire catalog.
- Arcane Horizons never removes currency from foreign accounts and never edits a live villager.

## SECC replacement and pack-core layer

- Arcane Horizons keeps the `school_equipment_complements` mod and data namespace used by SECC 3.5.7.
- Legacy Grimoire pages, absorbed sources, discovered spells, selected school, accessory-slot tags, and modifier identity remain migration-aware.
- Current core ownership profiles also cover Almost Unified, Polymorph, Create: Addon Compatibility, Mechanical Repair Station, Culinary Convergence, Botanic Additions, The Aether, Blue Skies, Alex's Caves, Deeper and Darker, The Undergarden, Voidscape, Biomancy, and Sophisticated Backpacks.
- Vanilla armor and tools now have conservative one-item salvage values. Ordinary materials and blocks remain ineligible.

## Additional magic-play-test verification

- GTBC's Geomancy Plus 2.0.0: Geo school, spells, Curios, structures, trades, animated manifestations, terrain effects, and owned summons are covered.
- Iron's Spells: Elden Ring 1.0.3: Glintstone school, codices, armor, staves, cauldron recipes, structures, Astrologer actors, and manifestations are covered.
- Aether Chronicles 1.0.1: Aether school, eight spellbooks, armor, staves, Curios, upgrade orb, cauldron recipes, dungeon/actor loot, Cloudmancer, and summons are covered.

## Pack issues outside Arcane Horizons

The latest pre-deployment log contains extensive REI/JEI compatibility failures caused by Create 6 API/class changes and missing JEI classes. It also reports a missing `farmersrespite:strong_melon_juice` registry item. These originate in the pack's recipe-viewer/addon combination and are not repaired by rewriting another mod's internals.

## Verification

- Clean Forge production build: passed.
- Reobfuscated jar: passed.
- Runtime pack launch and world-entry test: pending player launch after deployment.
# Deep rescan addendum — Arcane Horizons 5.6.33

- The active Yay pack contains 150 jar files. The three requested addon jars are not installed there; their adapters remain soft dependencies and were verified from the copies in `magic play test`.
- Aether Chronicles 1.0.1: dynamic Iron registry discovery covers its spells, books and orb; explicit hints cover all eight Aether books; catalog/provenance policy covers equipment, Curios, recipes, loot, structures, mana presentation and summoned actors. Its Cloudmancer is a custom entity merchant, not a registered villager profession, so its live offers remain entity-owned and are not fabricated in the entity-free Villager Market.
- GTBC's Geomancy Plus 2.0.0 plus SpellLib 2.2.0: coverage includes Geo content, books, equipment, Geomancer Tower/loot acquisition, resonance and terrain effects, summoned actors, shared cooldown/weapon-form managers, critical events, treasure pouches and advanced trades.
- Iron's Spells: Elden Ring 1.0.3: coverage includes Glintstone content, codices, staffs, armor, upgrade equipment, mana, cauldron recipes, Star Observation acquisition, Astrologer actors, configuration and synchronized manifestations.
- The latest Yay log predates this deployment and contains a large REI JEI-compat/Create API mismatch cluster (`IRecipeSlotRichTooltipCallback`, removed Create JEI classes and repeated display-fill failures). No Arcane Horizons stack frame was found in that cluster; it cannot safely be fixed by overriding those mods from Arcane Horizons.
- Release status: compile/reobfuscation verified. Final runtime acceptance still requires opening the Grimoire, rebuilding its catalog, checking each requested provider page in `magic play test`, and joining a Yay world with 5.6.33.

