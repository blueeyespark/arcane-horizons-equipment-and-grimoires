> **January 1 scope update:** [OVERWORLD_CONSOLIDATED_DIRECTION_2027-01-01.md](OVERWORLD_CONSOLIDATED_DIRECTION_2027-01-01.md) supersedes proposed new-play teleportation, destination links, and the mandatory replacement Grand Convergence. Old suggestions below are preserved only as migration/design history; chalk is the principal repurposed ritual system.

# Overworld structures and main Convergence ritual — feature inventory and redesign
**Status:** design proposal; no worldgen/gameplay edits or release claimed. January 1, 2027. Target: `experimental`. This extends the Overworld-first retirement plan, without deleting legacy dimension resources or player saves.

## Existing built or prototyped structure and location families

| Existing files / systems | Reusable content | New Overworld recurrence plan |
|---|---|---|
| `ForgottenChapelFeature`, `ForgottenChapelLibraryWings`, `ForgottenChapelScholarHouses` | Chapel, book library, scholar annexes/houses, learning journal/loot | A rare **family of chapels**, not one world-unique building. Distinct ruins and intact variants; independently discoverable in different areas of one world. |
| `ForgottenChapelCrypt`, `ForgottenChapelLowerArchive` | Hidden scriptorium, crypt and guarded lower archive | Optional underground modules under eligible chapel variants; avoid cutting caves, ores, fluids and other mods' structures. |
| `ForgottenAcademySettlementFeature`, `ForgottenAcademyCatacombs`, `ForgottenAcademyEncounter`, `ForgottenAcademyJournals` | Compact academy outpost, garden, student quarters, alchemy/forge hall, puzzles, catacombs, lore | Several **academy outposts** may occur in different regions; full **Grand Academy** should be much rarer than outposts, but not a one-per-world singleton. |
| `AcademyGatewayWard`, `AcademyGrandLibraryWing`, `AcademySpecialistWings`, `AcademyStudyPavilions`, `AcademyLivingLibrary` | Central court, grand library, school research rooms, study pavilions and animated display books | Reuse as authored modules in independently generated Grand Academies. Keep visual books bounded and decorative, never item dupes. Do not run the old first-dimension-entry auto-build on arbitrary Overworld terrain. |
| `ForgottenRuinFeature` | Small magical ruins and monuments | Commonest discovery family (relative to other Arcane Horizons structures), but rare enough to avoid clutter. Multiple variants per school and terrain category. |
| `ForgottenSchoolSanctuaryFeature`, `ForgottenSanctuaryTrial`, `SanctuaryTrialVault`, `SanctuarySchoolFocus`, `SanctuarySpellProof` | Nine school-linked sanctuaries, rune monuments, trials and vaults | Repeatable per school in appropriate Overworld climate/location types; no guaranteed boss/spell auto-unlocks. Secret Eldritch is rare and research-gated. |
| `ForgottenCrystalClusterFeature`, `ForgottenTreeFeature`, `worldgen/placed_feature`, `worldgen/configured_feature` | Crystals, magical trees, nine themed terrain decorations, school-colored markers | Small, local **environmental points of interest**, not wholesale nine-biome Overworld injection. Only add after conservative Forge biome placement, tags and config allowlist. |
| `worldgen/structure/forgotten/*`, `worldgen/structure_set/forgotten/*` | Nine pre-existing school-linked native landmark references | Audit provider templates and restructure to eligible Overworld placement; do not assume current Realm-only biome source yields any Overworld structures. |
| `ChalkRitualPattern`, `ChalkConvergenceWard`, `ChalkRitualProjection` | Convergence Ward, Restoration Bloom, chalk previews and repairable markings | Buildable by players and found as incomplete puzzles inside many chapels/ruins/outposts. |
| `GrimoireConvergenceRitual` | Separate Master Grimoire progression ritual involving staff/pedestal/runes and transaction logic | Retain and independently polish. Do not accidentally merge its ingredient and progression rules with the old dimension-opening ritual. |
| `GatewayManaRitual`, `GatewayRunestones`, `AddonRunestoneBlock*`, `AcademyRecallSigilItem` | Original nine charged school stones, Mana Focus, school order, optional addon stones, ceremony FX, safe travel prototype | Replace *new-gameplay dimension opening* with a polished **Grand Convergence** conducted in the Overworld. Preserve saved IDs and legacy evacuation logic until worlds migrate. |

**Repetition rule:** Chapels, sanctuaries, outposts, libraries, and minor ruins can generate **multiple times per world and across different seeds**, with weighted rarity and alternate layouts. The Grand Academy is rare but **not hard-coded to one location or one per world**. Discoverability through journals/maps matters. Every generated instance should have a deterministic feature seed, adequate structure spacing and a bounds/terrain/other-structure preflight. No retrospective generation over player builds.

## Polished main nine-runestone ceremony: Grand Convergence

### What stays
- The **nine original school-specific runestones** (Great Eight and forbidden Eldritch Ninth), original approved v10.5 art, runestone items, charging and BlockState/NBT IDs.
- Existing Mana Focus, explicit school offerings, resource and owner/claim checks, chalk glyph accents, colored spell-particle identities.
- Optional Wind and generic addon-school runestones stay as **supplemental** side rituals; no extra tenth compulsory rune.
- The Master Grimoire `GrimoireConvergenceRitual` stays a **different** progression ceremony. Both use the same visual language but have separate valid conditions, inputs, and outputs.

### The new experience
1. A player constructs a **circular, ground-level ritual platform** with nine socketed runestones arranged symmetrically around a luminous Mana Focus; use the approved original school-symbol artwork, visibly tint each matching rune rather than white placeholder dots. The actual coordinates and legacy school order require an explicit migration plan—do **not** move the nine old portal altar positions in-place on players' worlds.
2. Right-clicking the Focus gives an in-world **9/9 diagnostic** and projected chalk/particle guide. Each missing/incorrect school, mismatched offering or wrong facing is highlighted **without consuming resources**.
3. Attuning each school displays faint school-colored halos, a readable charged state, and very modest particles; individual stones respond to school-specific native offerings. A missing optional addon never blocks the central nine.
4. A successful authorized activation performs a bounded **120-tick ceremony**: successive school-colored pulses travel inward, chalk lines illuminate, a rising nine-point ring/constellation forms, then converges above the center. Avoid building a tall permanent portal, massive particle/entity spam, overwriting terrain, or forcing chunks.
5. **No dimension teleportation.** On completion, grant a **non-repeatable or tightly cooldown-gated research/attunement milestone**, a journal/map clue toward an existing eligible Overworld structure or controlled progression toward a larger Grimoire ritual. Do not award free Eldritch spells, duplicate materials or bypass Iron's native learning restrictions.
6. The focus remains as an attractive **reusable magical altar**; cancel/reset never consumes runestones or destroys surrounding builds. A partial ritual should not debit player mana/items irrevocably unless the transaction is explicitly designed and tested.
7. Individual small chalk rituals remain useful (Convergence Ward; Restoration Bloom). They are **not** replaced by the Grand Convergence.

### Maintenance and engineering gates before changing Java
- Audit exact `GatewayManaRitual` call sites, `GatewayDimensionTravel.onPortalCollision`, `GrimoireConvergenceRitual`, runestone `Stone.use`, saved world and NBT dependencies, school registry names and existing Gateway GameTests.
- Decide and test **legacy old-circle behavior** vs **new circle pattern**. Prefer a new distinct new-ritual identifier/state while old worlds remain loaded, rather than silently reinterpret a charged old portal as an already-completed reward altar.
- Server-authoritative activation, 9-school school-ID validation, blocked edits, material costs, explicit cooldown and idempotent reward, relog/restart and multi-player simultaneous activation.
- Two-world tests: fresh Overworld with several chapel/sanctuary instances across generated chunks; backed-up old world containing active old Realm portals, old runestones, saved Grimoire and an offline player inside Realm. No deletion of the legacy dimension before evacuation is proven.
- Build modern and historical native Forge lanes, pack smoke and exact 387-JAR test; measure structure density, memory, JEI and ritual particle load.

## Structure rarity model — suggested initial test targets, not shipping rates
- Minor magic ruins: occasional; several distinct in a long exploratory journey.
- Chapel with scholar buildings: uncommon; more than one can exist in a normal world.
- School sanctuaries: rare per school, repeatable, biome-appropriate.
- Academy outpost: rare; several across the same sufficiently large world.
- Grand Academy: very rare, but a player can find another sufficiently far away.
- Eldritch undercroft: exceptional; secret and never the only way to access a required core feature.

All exact spacing/frequency/biome constraints must be tuned by **fresh-seed generation and actual 387-modpack structure-collision evidence**, not invented in documentation.

**Implementation state:** inventory and proposed direction only. Overworld injection, legacy evacuation, new altar, reward economy and visual acceptance are not implemented by this document.
