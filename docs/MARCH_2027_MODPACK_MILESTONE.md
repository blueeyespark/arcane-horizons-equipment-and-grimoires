# March 2027 — Modpack-led Arcane Horizons milestone

**Owner directive, 2026-12-12.** Goal: publish a compelling Minecraft 1.20.1 Forge **modpack** with **Arcane Horizons: Equipment & Grimoires as its anchor mod** around the start of March 2027. This supersedes any planning assumption that March is merely the Forgotten Realm demonstration. Preserve the existing shared product ID and separate codebase boundaries; a modpack packages compatible mods rather than merging third-party source into this mod.

## Non-negotiable product identity
- The **Master Grimoire / Index is one progression pillar, not the entire gameplay**. Players who prefer swords, armor, exploration, crafting, building or boss fights should have rewarding Arcane Horizons content without needing to treat the book as their only objective.
- Deliver an interconnected core loop: **explore → discover resources/structures → craft & upgrade gear → undertake encounters → improve access to the Forgotten Realm → find stronger materials/rewards → pursue high-tier magical mastery**.
- The Forgotten Realm remains **inside Equipment & Grimoires**; the modpack provides a compatible broader experience.
- Preserve current Gateway travel and already-approved ritual art. Keep hidden Index discoveries secret in public marketing.

## Launch pillars (owner-requested direction; specific quantities are proposal, not approval)
1. **Gear and crafting**: original equipment tiers with armor sets, melee/ranged weapon(s), staff(s), shields, and meaningful material acquisition. Consider future tools, horse armor and Elytra as bandwidth allows. Designs should have distinct roles and attractive models/textures; not merely recolored vanilla tools or fake abilities.
2. **Equipment systems**: recipe paths, anvil/forge or ritual upgrades, unique perks/set effects, balanced stats, durability, tooltips and JEI visibility. Respect existing upgrade-orb, workshop and native Iron APIs.
3. **Exploration**: nine biome identities that actually look magical, crafted arrivals, real resources, loot, a discoverable Forgotten Chapel/settlement and meaningful hazards/rewards.
4. **Combat/progression**: enough unique encounters/mini-boss or boss-level challenges that new gear has practical use. Reuse valid existing encounters where sensible; do not claim new AI/mobs are complete until implemented.
5. **Book & research**: polished Master Grimoire, Index and storage as optional but valuable parallel advancement; unlockable knowledge and spells without giving fresh books every spell.
6. **Modpack integration**: frozen mod list and versions, dependency/permissions audit, installer manifest, optional clients/shaders, pack configurations, server/client parity, quest/guide onboarding, gameplay balance and clean-room installs.

## Suggested March playable minimum (requires owner prioritization)
- A usable Gateway with safe return and strong first impression.
- **Nine distinguishable biomes** (at least distinctive environment and navigation), plus compelling signature landmarks; postpone full nine trial campaign if necessary.
- **At least two coherent equipment tiers**, each with obtainable resources and recipes; **three differentiated armor sets and several weapon/staff choices** as a stretch target, not an invented existing feature.
- **One complete progression encounter / trial** with a gear-relevant reward and a discoverable Chapel or major landmark.
- A clear player path that supports **warrior, mage and hybrid** playstyles; no forced Grimoire-exclusive bottleneck.
- A cohesive starter experience, JEI-supported recipes, basic config defaults, modpack compatibility testing, server install docs and a reversible save-safe update path.

## First engineering tasks
1. Audit the current repository's real item registries, recipes, stats, equipment textures/models, crafting paths and existing boss/structure rewards. The current `ModItems.java` directly registers Eldritch armor, Stormbound Codex, Forbidden Grimoire, Insight crystals, accessory upgrades and Master Grimoire: **this does not establish a complete original gear lineup**. Use actual source and compiled fixtures for a precise inventory.
2. Stabilize Gateway branch PR #7 and experimental biome PR #8 through resource codec/Forge tests, then full in-game confirmation. Don't install a failed CI candidate in the owner's main world.
3. Create a distinct **equipment implementation branch**, with a documented gear matrix: armor slot/set, material, rarity/tier, acquisition, stats, spell/cross-mod interaction, texture/model, recipes, loot and tests.
4. Define first equipment tier family with reproducible crafting and upgrade paths, then second higher-tier family using Forgotten Realm resources. Enforce server-authoritative effects and compatible balance with native Iron and existing mods.
5. Inventory candidate modpack dependencies, versions, compatibility, license/redistribution requirements and performance constraints. Never copy third-party mods into git or republish without permitted distribution.
6. Add testable progression acceptance: fresh player obtains first new gear, finds first realm materials, forges upgrade, wins encounter, returns safely, and can do this on a dedicated server without a Grimoire-only path.

## Timeline / decision gates
- **December 2026:** stabilize Gateway visual build, fix CI, decide March feature minimum and core gear roster; start foundational gear implementation.
- **January 2027:** produce polished equipment/materials/recipes alongside stronger biomes and flagship structure.
- **Early February:** close one exploration-combat-reward loop; modpack dependency/version freeze.
- **Late February:** compatibility, multiplayer, fresh saves, migration, performance, user documentation and release-candidate testing. Defer unfinished extras rather than ship broken systems.
- **Around March 1, 2027:** launch target, **conditional on acceptance**, not a guarantee or approval to publish.

## Boundaries and status
- **Confirmed by owner:** modpack is the March deliverable, Equipment & Grimoires is its centerpiece; original gear and other playable systems matter as much as the book.
- **Suggestions, not final owner approvals:** exact number of gear sets/weapons, encounter count, tier names, recipes, pack composition.
- **Not yet verified:** completed inventory, working March gear progression, finished biome art, modpack distribution and release acceptance.
- Continue to honor root ROADMAP.md / AGENTS.md compatibility constraints and existing deferments. No public publishing or license change without explicit consent.
