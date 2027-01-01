# Arcane Horizons — consolidated Overworld-first direction
**Owner decision: January 1, 2027. Design authority for new work on `experimental`.**
This supersedes the **new-play gameplay** parts of prior documents proposing a mandatory Gateway, Overworld portal network or Grand Convergence as a replacement for teleportation. It does not silently delete legacy world assets or save data. Status: architecture/design acceptance proposal, not compiled gameplay.

## Central premise
An Iron's Spells 'n Spellbooks-centered magic expansion where ordinary Overworld exploration uncovers many ancient magical sites, reusable spell schools and authentic research/crafting rituals. Players may find **multiple examples of every eligible structure type**, including more than one distant Grand Academy. We no longer need a major **teleportation ritual**, a new dimension, a map-wide network of portals, or an extra compulsory nine-runestone ceremony just to compensate for losing a dimension.

## Keep, move, improve, or retire

| Existing area | Decision | Overworld outcome |
|---|---|---|
| `ForgottenChapelFeature`, library wings, scholar houses, crypt and lower archive | **Move & expand** | Several chapel variants, sparse on appropriate Overworld terrain, sometimes paired with scholar homes, hidden scriptoriums or archives. Accessible paths, real spell-research loot, journals and dangers. |
| `ForgottenAcademySettlementFeature`, dorms, forge/alchemy, gardens, catacombs | **Move & vary** | Repeatable academy outposts with varying preservation and optional basement content; rarity/biomes similar in spirit to Iron's existing magical sites. |
| Grand Academy modules (Gateway Ward, library, pavilions, specialist wings, Living Library) | **Recompose** | Very rare multi-building Grand Academies, repeatable far apart. No first-portal-arrival synchronous construction. Animated book displays remain bounded and decorative. |
| `ForgottenRuinFeature`, school sanctuaries/trials/vaults | **Move & diversify** | Distinct per-school ruins, sanctuaries and optional trials. Preserved Great Eight public schools, Eldritch secret; player can find another location of same family. |
| Crystal, tree, monument, original nine-biome landscape prototypes | **Repurpose selectively** | Small, sparingly injected environmental landmarks in eligible existing Overworld biomes; **do not inject all nine Realm biomes** into normal terrain. |
| `GrimoireConvergenceRitual` (the actual Master Grimoire progression rite) | **Keep & polish** | Independent progression ritual. Preserve legitimate native Iron research requirements, rune offerings and staff/pedestal transaction semantics. |
| `ArcaneChalkItem`, `ArcaneBrushItem`, `ChalkRitualPattern`, projections, Ward/Bloom | **Prioritize as core gameplay** | Writable school glyphs, lines/arcs/circles, visible template previews, missing-stroke diagnostics, safe erasing; repairable circles in ruins and user-built ceremonies. Enrich effects through carefully tested original rituals, not a portal. |
| Nine native runestones, Eldritch rune, verified Wind runestone, generic addon runestone | **Keep & polish** | School-specific ritual anchors, altar inscriptions, equipment/research crafting and puzzle components, with official-looking colored art and correct offerings. No forced tenth addon rune and no mandatory dimension portal. |
| `GatewayManaRitual`, portal veil, teleport block collision, academy recall sigil | **Retire from new progression** | No new teleportation ceremony or substitute portal network. Preserve IDs and old dimension return behavior **only for save compatibility/evacuation** until migration validated; don't advertise as new craftable progression. A later sigil use needs a new non-teleport purpose, not an assumed warp. |
| Grimoire / Index / research / storage / workshops / spell providers | **Preserve** | Their functionality continues without any dimension gate. Structure discoveries provide optional lore, earned resources and research leads, not free learned Eldritch spells. |

## Model Iron's Spells structure gameplay, not a copy of its assets
Native Iron's Spells has uncommon Overworld mage refuges, village priests, icy forts/ruins, an underground Evoker Fort, and findable maps. These exemplify **biome-appropriate structures, rare discovery, actual exploration loot/bosses, and exploration clues**. Target the player's exact installed Iron 3.16.4 JAR for final template-pool and structure-set behavior. Do not clone native structures or modify vendor JARs.

**Worldgen rules**:
- Prefer native Minecraft 1.20.1 data-driven structure/structure_set placement with distinct spacing, separation and seed salts for large buildings; choose reviewed biome tags and terrain placement, and inspect interactions with Iron's structures and other 387-pack worldgen providers.
- Use Forge biome modifiers sparingly for **small** decorations only. Dedicated structure sets are more suitable for large chapels/academies. No global nine-biome insertion, generation on entering portal, invasive terrain changes, or existing-chunk retro-generation.
- Variation is meaningful: intact, damaged, overgrown, school-affiliated, optional underground section, differing loot/puzzle configurations. Not hundreds of duplicated rooms.
- All variants should be repeatable (none hardcoded as one-per-world), seed-deterministic, locatable via exploration/maps and configurable for density. Strong preflight avoids fluids, trees, villages, existing structures, modded blocks and player bases.

## Conditional addon structures — content-aware, not a pile of empty rooms
A registry-discovered Iron school **does not by itself prove an addon provides structures, loot, runes, art, NPCs or eligible spells**. A named addon-specific structure is enabled only if:
1. The exact mod ID is loaded and its **relevant registered school/blocks/items/spells** have been verified.
2. The structure uses **Arcane Horizons-owned architecture and assets**, referencing provider resources only via safe optional registry IDs and legal APIs. Do not alter or redistribute addon JAR resources.
3. Matching biome/structure tags are available; structure resources gated so addon absence never breaks registry decoding or leaves empty buildings.
4. Every school-specific ritual/loot requirement is achievable through that addon and uses its native progression restrictions (no fake rune offerings).
5. Addon removed from existing world: saved blocks and NBT remain readable; don't destructively replace generated buildings or demand removed items to finish mandatory base progression.

Two content tiers:
- **Generic adaptive ruins/study sites:** base-owned neutral architecture whose research books, chalk clues and loot may reference **live discovered schools**; avoid unknown provider item references and do not create a separate hardcoded building for every arbitrary school.
- **Authored addon structures:** optional unique temples/towers/archive wings designed after examining exact supported addon (Wind, etc.), only once registrations and spawn contexts are known. Each can recur in appropriate Overworld biomes. Config/feature flags allow disabling individually.

## Chalk becomes the signature player interaction
1. **Discover:** find an incomplete chalk floor pattern in chapels, academies, vaults, and school sanctuaries.
2. **Learn:** read a journal and use a non-consuming **formation preview** to inspect the missing school glyph, correct rotation, line/arc/circle, and safe ingredients.
3. **Repair:** draw with one of three chalk tiers or erase with the ritual brush. No phantom glyph item in Creative, no block-face texture pasted as a chalk circle.
4. **Activate:** server validates permissions, original school IDs, offhand offering, Iron mana, current school discovery/progression, cooldown, concurrent use and loaded chunks before committing a transaction.
5. **Reward:** grounded effects and **earned** research/restoration, recipe/attunement improvements, equipment infusion support and contextual maps/journal clues — **no teleport**, free forbidden schools, unbounded loot, duped item or forced server chunks.
6. **Extend:** optional addon-specific glyphs, catalyst lists, effects and small circles are registered by verified capability. If an addon lacks custom line art or a provider rune, show an honest unsupported diagnostic rather than rendering misleading Fire/fallback symbols.

Preserve and deepen the current **Convergence Ward** and **Restoration Bloom** rituals first. Offer a handful of distinct utility rituals only after the base patterns work end-to-end. The physical Master Grimoire convergence is its own separate high-end rite; don't conflate it with `GatewayManaRitual`.

## Runestone polishing, minus the unnecessary portal
- Keep original nine v10.5 stone and symbol texture identities, charged states, stable block IDs, and Eldritch forbidden lore. Keep verified Wind and generic addon stone without making optional providers mandatory.
- Subtle school-color bloom/halo and readable symbols in hand, inventory and world; no white dummy dots, heavy opaque square glyph floor tiles or forced replacement of approved art.
- Main practical use: durable rune socket to **power chalk rings, process equipment/catalysts, stabilize advanced grimoire rituals, and serve as school-authentic structure puzzles**. Each ritual declares only the needed runes, not all nine as a universal price.
- Legacy nine-stone Gateway arrangement may remain visible in older saves but **no new activation should open a dimension** after migration; retain old return for trapped legacy players until verified. A new nine-school **non-teleport** ritual is **optional / deferred**, not an obligation.

## Player-facing progression
**Early:** ordinary Iron spells + find a ruined outpost/chapel; discover chalk and learn tiny protection/restoration circles.
**Middle:** school sanctuaries, optional per-school rites and crafting/material research, learn from books/loot, discover other academy outposts.
**Late:** multiple rare Grand Academies, deeper crypts, guarded archives, advanced Grimoire ritual; Eldritch remains secret and requires its normal learning rules. Supported addons contribute unique optional sites and research when installed.
No part of the baseline progression requires entering Forgotten Realm, finding a single unique structure, or installing one addon.

## Concrete implementation sequence
0. Keep open maintenance PRs #26–28 separate and validate CI first; save-compatible source/registry inventory.
1. Audit installed Iron structure types and pack registrations; choose **one** small repeatable Overworld chapel with real structure-set spacing and terrain tests. No new dimension injection.
2. Port/verify that chapel's puzzle using original chalk; finish missing-piece visual preview and failure-proof edit transactions.
3. Add multiple chapel variants and per-school sanctuaries; tune overlap/density in fresh seeds and 387-pack against Iron's native structures.
4. Port academy outposts, then rare repeatable Grand Academy modules, libraries and catacombs.
5. Add generic school discovery and **one fully verified addon-specific structure** as a test of dynamic gating, before scaling to other addon providers.
6. Deactivate **new-play** Gateway teleport/veil gameplay only with an explicit legacy evacuation plan/test; retain dimension resources until old saved worlds can exit.
7. Build modern/historical CI, test exact pack client/server and old-world save/identity compatibility, produce one acceptably tested JAR and rollback receipt.

## Release boundaries
No claim of actual Overworld generation, ritual replacement, client visuals, or successful 387-JAR tests yet. Changes in this document are design only. `main`, `release/stable`, old worlds and all third-party archives remain untouched.

## January 1 owner refinement — integrate runestones with the **existing** main Grimoire ritual

**Approved intent:** retain **all original runestones** and make them useful beyond their former dimension gateway. Prefer extending our **existing** `GrimoireConvergenceRitual` (Master Grimoire + staff, rune offerings and Iron pedestals) instead of adding a second monumental portal-replacement ceremony. Do **not** remove pedestal recipes, existing CORE_RUNES offerings, native spell gating, or prior save/ritual identities. The current implemented main ritual uses Iron's rune **items** on raised pedestals, not the nine Arcane Horizons runestone **blocks**, so physically incorporating the latter is a new implementation task, not already completed.

**Integration specification to test:** the original nine school runestone **blocks** act as optional-but-meaningful auxiliary attunement anchors to the existing pedestal-led Master Grimoire ceremony. Once validated for existing/new layouts, full nine attunement can grant an explicit earned benefit (for example, improved ritual stability or a research milestone); it must NOT replace mandatory ingredients or trivialize progression. Individual school-aligned stone/chalk circuits support smaller utility rites. Keep optional Wind/addon stones conditional on loaded school registry and existing native recipe materials. Maintain the original `GrimoireConvergenceRitual` authority for the actual Grimoire transaction; the now-deprecated `GatewayManaRitual` must not independently deliver a duplicate upgrade. Define altar offsets and structural detection carefully to avoid changing old players' completed builds silently.

**Chalk polish acceptance:** focus on reliable input and physical aesthetics before more ritual types: exact school symbol colors/glow, thin markings not opaque square patches, clear 5-mode controls, fast school selection without cycling dozens of addon schools, visual player-facing pattern guide with diagnostic highlights for each wrong/missing stroke, easy rotation/line snapping, consistent addon-only glyph fallback behavior, safe brush erasure and no durability on no-op/failed writes (fix PR #26), and bounded particles. Confirm existing recipes and old chalk item NBT stay compatible. Connect validated glyphs/lines/arcs/circles to structure puzzles and the large Grimoire ritual only where the patterns are actually supported. Never claim addon glyph art or addon-specific ritual geometry already exists without code/tests.

**Overworld discovery contract:** every named chapel, academy/outpost, sanctuary and authored addon-specific structure family remains **repeatable**, with spacing, biome suitability, original Iron's Spells structure-worldgen conventions and structure-collision tests. Addon-specific structures are owned by Arcane Horizons and appear only when provider content is loaded and validated; base ruins and progression must not require the optional addon. Preserve multiple variants/locations rather than one unique world landmark.
