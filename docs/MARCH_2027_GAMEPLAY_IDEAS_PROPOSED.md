# Proposed ideas for the March 2027 Arcane Horizons modpack
**Date:** 2026-12-12. **Status: unapproved brainstorming, NOT committed implementation.** Read `docs/MARCH_2027_MODPACK_MILESTONE.md` and root `ROADMAP.md` first. Owner wants a modpack with this mod as centerpiece; the Master Grimoire must not be the only meaningful gameplay path.

## The strongest cohesive idea: nine schools, three playstyles, one progression economy
Use nine world/elemental identities as shared design vocabulary; let **Warrior, Mage, and Hybrid** characters progress with equivalent milestones while taking different combat approaches. Do not add nine entire equipment sets before a complete core loop is tested. School-themed cosmetics and materials can support modular equipment families.

### A. Three initial equipment families (proposal)
- **Warden (martial)**: sturdy armor, one-handed sword and shield; defensive parries and hard-hitting melee. Non-spellcraft path.
- **Channeler (caster)**: staff/wand, lower-defense robes, mana efficiency and controlled elemental effects. Grimoire adds choices but isn't required for basic casting equipment.
- **Spellblade (hybrid)**: medium armor and two-handed or versatile melee weapon; cooldown-based infused strikes and mobility. Must not eclipse specialist roles.

Each needs full model/texture, ingredient path, recipe, visible stats, meaningful cooldown, armor durability/balance, tooltips, loot/source, crafting stations and automated tests; no phantom recipes or display-only passives.

### B. Craftable material ladder
1. **Overworld arcane alloys**: discoverable and craftable before Gateway for an entry gear line, so the pack is playable prior to using the Master Grimoire.
2. **Forgotten Realm affinities**: biome-source raw materials (fire/frost/storm etc.) converted into tempering cores, inlays or infusions; **exact names and block registrations are TBD**. Prefer a small common material toolkit plus affinity components rather than 9x redundant ingot inventories.
3. **Sanctuary relics**: one real encounter/trial provides a reusable upgrade catalyst for tier 2. Unique high-end materials/boss rewards expand post-launch.
Acquisition must remain possible via exploration, combat and crafting without mandatory spell collection. The book can offer research efficiencies and lore.

### C. One forge/workshop loop
Enhance existing Arcane Horizons workshop/Arcane Storage rather than create unrelated duplicate machines:
- Gather base equipment and materials.
- Forge a base item.
- Add a school affinity at an upgrade station or compatible existing workshop.
- Upgrade through one discoverable encounter.
- Repair/reconfigure without invalidating saved-world equipment or duplicating items.
Make each step understandable through JEI-compatible recipes, in-game guide and a clear error state. Avoid power creep with existing Mekanism/Iron/crossmod armor.

### D. Forgotten Realm should be more than scenery
- Nine distinct biome silhouettes and recognizable materials, not Overworld trees with colored sky.
- **An ancient waypoint network**: discovered obelisks lead toward structures; waypoint activation is exploration-earned rather than unrestricted teleport. Provide a safe reset/return.
- **Living ruins**: small randomized ruin variants containing gear patterns, journals, enemies and materials; reuse a compact structure kit, not nine enormous hand-built cities for March.
- **One polished featured dungeon**: the Forgotten Chapel as a multiplayer-friendly encounter with puzzle/combat branches, a guardian encounter, and rewards for all three equipment styles. Bigger academy/settlement later.
- **Dynamic school hazards with counterplay**: e.g. chill, heat or arcane pressure that can be mitigated by equipment or environmental items rather than strict class locks. Keep performance and accessibility configurable.

### E. Make progression legible
Provide a **Field Journal / expedition tracker** independent of the Master Grimoire:
- gateway assembly and safety;
- where materials come from;
- discovered landmarks;
- next crafting/upgrade milestone;
- guardian/trial objectives.
Can reuse existing Index/research and advancement infrastructure without duplicating it; the full Master Grimoire remains powerful optional progression.

### F. Modpack-specific experience
- One curated version manifest and dependency policy; test client/server pack parity.
- A short onboarding chain: obtain first equipment -> find portal pieces -> enter Forgotten Realm -> return safely -> craft tier-2 upgrade -> finish featured encounter.
- Reward paths for builders/explorers (decorative blocks, blueprints, structure loot) and for warriors/casters, not only boss drops.
- Performance and shader-accessibility presets; multiplayer balance and world backups; pack attribution/distribution permissions. Do not redistribute third-party jars or claim permissions without a check.

## March feature gates (suggested, not a deadline guarantee)
1. **Gate 0:** current Gateway build green, functional return, and no fresh-world registry errors.
2. **Gate 1:** craft one genuinely playable starter item for each of Warrior/Mage/Hybrid (or an equivalent 3-role selection) and verify on survival server.
3. **Gate 2:** distinct realm visual first impression and obtainable realm material with a valid upgrade recipe.
4. **Gate 3:** one full structure/encounter/reward loop; no dead-end advancement.
5. **Gate 4:** fresh-world modpack progression playthrough, server/multiplayer, migration and performance checks, documentation and owner release approval.

## Decisions requiring owner review
- Three proposed equipment identities and exact starting item/armor lineup.
- Whether gear school affinity uses socket items, inlays, forging, or a workshop recipe; avoid inventing a fourth progression currency.
- Featured dungeon scope and initial guardian design.
- Pack onboarding style (advancements, journal, quests) and whether decorative-builder rewards are in March MVP.
- Final modpack roster and compatibility matrix.

**Do not treat these proposals as approvals, implemented code or a release plan override.**
