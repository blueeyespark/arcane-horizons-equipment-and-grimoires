# Forgotten Realm — Great Eight First Expedition
**Development concept / playtest notes — December 14, 2026**

## Core identity and scope
The Realm is a fun Iron's Spells 'n Spellbooks adventure dimension. The academy formally teaches the Great Eight (Fire, Ice, Lightning, Holy, Blood, Evocation, Ender, Nature). Its forbidden Eldritch department once operated as a legitimate ninth school. The Night of Severance remains an *unanswered historical mystery*, never proof that every Eldritch student was villainous. The complete nine-rune Gateway ritual remains unchanged. Addon schools are optional *Emerging Arts* unknown to the old institution, not additions to the original eight or nine.

The main world is an explorable magical realm with nine distinct biomes, ruins and school sanctuaries; a single great academy is its stable home hub. The endless classroom grid from PR #18 remains an experimental artifact, not approved final world design.

## This development slice actually adds
The existing discoverable Arcane Plains **Forgotten Academy outpost** has a library, open garden and underground research cache. It now forms a small, real two-book expedition:
1. Find the **Eight Foundations** book inside a library chest. It lists the eight public schools, questions a missing ninth founder, and hints that the southern garden leads below the scholar's residence.
2. Explore the garden and descend the existing hidden staircase into the catacombs.
3. Recover the **Scholar's Fragments** book from the research cache. Its eyewitness notes establish that the ninth school's suppression predates the official calamity and name the **Veiled Athenaeum**, without claiming the true culprit is known.
4. Collect the existing modest resource cache, plus **two Common Ink** from Iron's Spells whenever the correct item is present in the active game registry. This rewards normal spellcrafting progression rather than bypassing it. The reward is still small: this is not a high-tier boss vault.

This uses readable vanilla written books and existing worldgen features. It adds **no extra mandatory mods**, doesn't fabricate Iron's loot or replace its scroll/ink/Anvil systems, and doesn't alter already generated chunks. Previously discovered outposts do not automatically receive the books.

## Design concepts to develop NEXT (not implemented here)

### A. The first real magical encounter
At the lower archive, use an **existing compatible Iron's wizard/undead mob** and designed environmental cover rather than a health-bloated custom boss. Resolve the registry name against actual installed dependencies before spawning, and never spawn mobs into unloaded chunks. Aim for 2–4 minute combat where different spell schools are useful.

### B. One authentic spell-focused puzzle
Reuse Arcane Chalk's missing line in the courtyard and the mod's original ritual rule. Include an in-world hint and a non-spell emergency path so combat-focused players can still finish exploration. Never require an exact school spell to proceed, and never let players accidentally destroy the central return Gateway.

### C. Honest rewarding discoveries
The first underground cache now uses a guarded lookup for `irons_spellbooks:common_ink`; next, move to reviewed loot tables that use existing Iron's scrolls/inks or ingredients *with exact registry and loot-table validation*, plus maps to further ruins. Avoid adding another mana bar, level tree or bonus spellcrafting system.

### D. Great Eight sanctuaries and the Ninth
Each of eight official departments has a distinctive training room at the central academy and a much larger school sanctuary in its region. The forbidden Ninth is one secret, carefully authored branch through the Veiled Athenaeum and Forbidden Wastes, unlocked through optional accumulated historical evidence. Do not force the Ninth storyline to unlock basic exploration or normal Iron's mechanics.

### E. Emerging Arts
Each detected compatible addon is opt-in data-driven exploration enrichment. A school-adding addon may receive a rare foreign research campsite or ruin; an addon that merely extends spells of an established school should enrich that department instead. No automatic empty wings, arbitrary new worldgen biomes or removal of old structures when an addon is uninstalled.

## Acceptance gates
- Java 17 portable Gradle `check build` succeeds and headless Gateway GameTest accepts books with actual NBT pages.
- Visit a **fresh** generated Arcane Plains outpost with real client, find both books, verify garden staircase accessible and cache reachable without breaking blocks.
- Confirm the Great Eight lore reads naturally and does not reveal Night of Severance answer.
- Verify world save/reload persistence and no retroactive edits to pre-existing outposts.
- Test same-source portal group travel, recall and leave under previous experimental PR changes, before promoting any of them.
- This branch is a **vertical-slice experiment**, not permission to merge the endless academy grid or release to CurseForge.

## Priority rule
Only add an idea when it improves spellcasting gameplay, satisfying exploration, dungeon quality, believable lore, replayability, or safe group travel. If it adds a new progression meter, huge systems maintenance, or empty filler, reject or defer it.

## Build increment: First spellcaster encounter

The underground research archive now places an **optional single-mob magical guardian spawner** near the east wall, off the chest-and-stair route. It uses the existing `irons_spellbooks:necromancer` entity ID if registered by the installed Iron's Spells release, or a vanilla Skeleton when that registry entry is unavailable. The spawner is configured with a delayed first spawn, limited spawn count and maximum nearby entities. This is a **small reusable combat obstacle**, not a new boss or an invented magic system.

**QA outstanding:** walk to the research cache using an actual client and confirm the monster is not spawning in walls, that the spawner can be safely disabled, that Iron's spell projectiles work in the room, and that the staircase and chest are reachable without fighting. Static CI does not prove any of these in-game behaviors. The fallback is primarily intended to make temporary dependency profiles resilient.

The future design may replace this spawner with an authored staged encounter with cover, exit sightlines, and verified Iron's equipment drops. Do not add more enemies until this small encounter passes.

## December 15 gameplay increment — An approachable first spellcasting lesson

The library's **Eight Foundations** book now includes a fourth page with explicit instructions for the *existing* Arcane Chalk courtyard circle (the missing **north connection**) and its inspection control. The library chest also gives one normal Arcane Chalk item. This is a free starter tutorial, not a new magic progression branch. Completing the ritual is optional; players can still investigate the underground archive.

The underground archive now has two **low cracked-deepslate cover blocks** at `(-2,-8,8)` and `(2,-8,9)`, with recessed sea-lantern wall lights at `(-4,-6,7)` and `(4,-6,10)`. The middle staircase route and the journal chest are intentionally left open. Its spawner now resolves the `irons_spellbooks:necromancer` entity by **registry membership** instead of assuming a vanilla fallback entity. A Forge GameTest checks the actual placed spawner block entity, declared entity ID, and low spawn limits.

This still needs direct first-person tests for stair geometry, sightlines, entity AI/spells, ritual guidance and accessibility of all loot. It is a *small first combat room* rather than a complete main academy or a complete Ninth School sanctuary.

## Finalized playtest checklist for this slice

1. On a disposable new world, locate a *newly generated* Arcane Plains outpost. Confirm the academy library chest contains the written journal **and one Arcane Chalk**.
2. Read page four; use Arcane Chalk's school-independent line mode and inspection controls around the courtyard's missing north line. Confirm this does not block travel if ignored.
3. Descend the garden stair without breaking solid blocks, jumping into inaccessible gaps, or encountering water/lava. Reach the cache and read the buried manuscript.
4. Check that low cover and two wall lights remain placed. Fight the existing Iron's Necromancer using two different spell schools; ensure ranged spells have viable line of sight.
5. Verify the archive spawner uses at most one creature per spawn cycle and caps nearby entities, and that players can mine/disable it.
6. After logging out and rejoining, verify the research cache, player inventory and existing Gateway links persist. Previously generated chunks should remain unchanged.
