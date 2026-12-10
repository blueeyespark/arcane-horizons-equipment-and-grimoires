# Master Grimoire Fusion Specification

This is a clean-room design based on observable behavior and public API structure. No Spell Codex or Spell's Atlas code, art, text, or data is included.

| Source idea | Useful behavior | Arcane Horizons implementation |
|---|---|---|
| Original Master Grimoire | Absorb spellbooks and retain school pages | The physical archive and one permanent master book |
| Spell Codex | Discover, inspect, and assign spells | Searchable spell index and ten-slot casting circle |
| Spell's Atlas | Usage records and mastery | Cast counters, progress bars, ranks, registry-driven addon support |

`B` absorbs a held spellbook, `G` cycles the active school, and `H` opens the grimoire. The left page is the searchable archive. Selecting an inscription opens its details on the right page, where it can be placed into the casting circle. The mouse wheel scrolls the archive.

The item NBT remains authoritative and portable. Client actions are requests; the server validates learned spells and the ten-slot limit. Schools and spells come from Iron's registries, so addon content is not hard-coded. Neither reference mod is required at runtime.

Implemented in 4.5: a visible ten-glyph casting strip, undiscovered inscription silhouettes, and a dedicated mastery leaf with school progress and most-practiced spells.

Implemented in 4.6: server-validated casting-circle reordering. Select one occupied glyph and then another to move it to that position. The existing generic spell-container reader was also confirmed to support both books and individual scrolls.

Next depth: mastery rewards, guide pages, comparison tooltips, and live multiplayer book synchronization.

## Reference refresh for 4.7

The supplied references were re-indexed before this pass. The Codex pattern remains focused on catalog counts, tier inspection, ink/experience unlocking, a remappable action bar, and a concise guide. The Atlas pattern uses persistent page tabs, searchable spell cards, adjustable level previews, source attribution, comparisons, mastery milestones, rewards, and data-driven guide pages. Arcane adopts only the pieces that reinforce its absorbed-book identity.

Implemented in 4.7: a native Guide leaf plus adjustable spell-level previews showing mana, rarity, and cast style without altering the actually inscribed level.
