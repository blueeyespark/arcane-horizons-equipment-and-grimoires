# Storage crafting restock - 5.6.222-dev

Arcane Storage remains part of our shared mod and is active development. External compatibility repairs are deferred separately.

Open the unlocked Crafting side card and place actual ingredients in its grid. **RESTOCK +1** (the left bottom control) requests one exact matching item from your personal aggregate storage for each occupied grid slot. Empty slots stay empty. The complete set must be available and every slot must have room, or nothing moves. Named/tagged/provider variants are compared by full serialized identity. The source is your entire personal archive, irrespective of its search filter.

This is an explicit single-set restock, not an automatic crafting job, saved ghost pattern or recipe-overlay transfer. After consuming the last seed in a slot, place a real ingredient there again. Native result pickup, ingredient consumption, recipe unlocks, crafting hooks and container leftovers remain in charge of crafting. RETURN still recovers the grid's real inputs.

Requests use the archive menu, owner access, session, sequence and revision gates. An occupied cursor, closed/locked crafting card, unavailable book, stale request or incomplete batch must leave stock and grid unchanged. Rapid restock and bulk-deposit requests share the transfer cooldown. Capacity purchases and archive schema 3 are unchanged. Network protocol 90 requires matching client/server builds.

## Acceptance

Seven new headless regressions cover native crafting after restock; duplicate-ingredient shortage with no partial debit; exact tagged variants; missing/full/empty patterns; stale/replayed/cursor requests; locked/closed/lost-book access; and batch totals with save/reload. Test results and installed status must be read from the current build evidence, not inferred from this implementation note.

Live check: try a stick recipe with planks in two grid slots and enough stored planks. Restock should add one to each slot and subtract two from storage. Try with only one plank in storage: neither slot should change. Repeat with named ingredients, a full slot and an occupied cursor. Craft the output, close the card, reconnect, and confirm exact totals. Test the two bottom buttons, tooltips and movable card at normal and smaller GUI scales.
