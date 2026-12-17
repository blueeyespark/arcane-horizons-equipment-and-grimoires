# Living Academy Library and Master Grimoire Soulbinding — experimental milestone

**Target:** New Magic Mod Pack, Minecraft 1.20.1, Forge 47.4.28, Iron 3.16.4. Only Arcane Horizons source has been changed. No foreign mod binary, asset, registry or config has been edited.

## Living study-library books — implemented first phase

Each of the four public Academy study pavilions, plus the real original Library Gateway wing, spawns one **visual-only ItemDisplay** holding a vanilla enchanted-book model. Five books (four enchanted study volumes and one written Library Wing codex) hover from their shelf-side positions, flies in a smooth arc toward the opposite shelf, pauses, then flies back, leaving faint enchantment dust and gentle bookish chimes. Its position is driven by server world time every three ticks only while a player is near the saved Academy; it never creates dropped ItemEntity loot, alters actual bookshelf or chest contents, edits an Iron spellbook, or becomes a player-owned Master Grimoire. The display is a persistent entity in the new saved Academy and is **not respawned each visit**. First-visit worldgen only; older worlds retain their layouts.

**Visual polish still needed:** an individually modeled open book with real page-turning animation, gentle school-colored glow, unique shelf geometry and richer orchestration in the eventually larger central library. Current display uses a genuine vanilla enchanted-book item model; it is *moving book decoration*, not a custom animated 3D codex.

## Interactive Academy library — new experimental slice

The original library gate room has been expanded into a **9×9, six-block-high Grand Library wing** within the **same pre-cleared 39×39 Gateway Ward**, with deep shelving, a 3-wide public archway, enchanting/reading furniture and a stained-glass skylight. The original return veil stays intact. Construction is **first arrival only**; existing saves and later player-placed shelves must never be reconstructed or overwritten.

Players in the new Academy can use `/arcane_horizons academy library <school>` with one of the eight public school IDs. One **existing** flying visual book from the selected paired-school hall moves to its reading desk for 20 seconds. Other players cannot displace the reader during that session; the book continues its natural loop afterwards. Unavailable and addon-only schools fail closed: no fictitious room, item or manuscript is created.

A player can also **right-click the flying book** to receive the next real, authored study-guide page as a whispered chat passage. Each scholar's read position is saved independently; the original library-gate book reveals the existing Eight Foundations notice. Reading provides clues, **not** physical book items, loot, spell unlocks, ink, research bypasses or Master Grimoires.

**Remaining visual work:** richer unique 3D open-book model, client-side turning pages, broader book choreography, enough truly authored shelf catalog content for a large Grand Library and native multiplayer rendering polish. The current system uses standard vanilla ItemDisplay entities and trusted Arcane Horizons authored book pages.

## Grimoire ownership and recovery — implemented first phase

A player deliberately holds their own physical Master Grimoire in the main hand and invokes:
- `/arcane_horizons grimoire bind` — record the player UUID and actual permanent Grimoire BookId together in our own item's NBT and the player's persisted NBT. Never bind on mere pickup; a thief finding a previously unbound book is not proof of legitimate ownership. Once bound, another player cannot simply rebind the same book, and the original owner cannot accidentally overwrite their saved claim.
- `/arcane_horizons grimoire release` — only the current verified owner, **while holding their actual bound Grimoire**, can voluntarily unbind it for legitimate gifting or trading. No pages, spells, BookId or progression are removed. The book becomes claimable by its next holder only through an intentional new bind.
- `/arcane_horizons grimoire recall` — locate that **existing bound physical book** in an online player's loaded inventory (including regular offhand) and relocate the same persistent physical book data to the owner, provided a free slot exists. It also supports eligible native Curios slots, online vanilla Ender Chests and already-loaded dropped item entities on server levels; it never force-loads chunks. Does not create a second book, award spells or change the item's archive and research.
- When a different player attempts to right-click the book, use/casting via its item action is denied. The central server-side GrimoireLocator also excludes nonowner books from GUI, packet, archive and Curios lookup, and Curios passive attribute bonuses are suppressed for a nonowner. Direct third-party item-slot systems still require additional security acceptance.

**Known limitations to close before claiming full anti-theft protection:** recovery from third-party backpacks or arbitrary world storage chests, offline player NBT (recovery happens only after both are online), unloaded dropped item entities, protected storage chests, item duplication from creative or commands, automated pipes/hoppers, nonowner casting through indirect provider hooks, transfers during logout, and book protections across server transfers. The system can now inspect and transfer a stolen book from an online carrier's native Curios slot when Curios' own unequip permission allows it, using public slot handlers only. This does not guarantee every addon-granted inventory capability is supported. The implementation **does not delete**, teleport out of offline NBT, rewrite foreign inventories or fabricate a lost Master Grimoire. A stuck or unknown-location book reports that physical recovery was not possible.

## Acceptance and anti-exploit requirements

- Compile dual Iron native/historical profiles. Validate explicit binding on main hand, nonowner bind/use/attribute rejection, exact UUID+BookId match, online-player inventory recall, dropped-item recall, full owner inventory, logout, world restart and no physical duplication.
- For a book in Curios or a vanilla Ender Chest, use public handlers only and verify the source really emptied before delivering to the owner; honor native Curios canUnequip restrictions and roll back failed delivery. Unsupported storage or a locked slot must fail safely rather than spawn a copy; future third-party adapters require official item-handler contracts. Never edit other mods' binaries.
- Check living library display count, page cycling, timed reader reservation and no-inventory reward after new-save entry/reentry/restart, shelf-to-shelf motion at client FPS, rendering while tracking/untracking entity, performance with multiplayer, and non-pickup; do not conflate decorative books with player Grimoire copies.
- Do not install the experimental candidate to the owner's 234-JAR pack or merge into main before this release gate and all other unfinished Academy/Realm content are accepted.

**Status:** implementation and initial native Gateway GameTests committed on `experimental`, but not yet owner/client accepted. This is the first subsystem increment, not full library architecture or final anti-theft security.
