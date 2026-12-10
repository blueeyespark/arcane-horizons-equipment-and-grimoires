# Connected storage workflow - 5.6.224-dev

The aggregate terminal remains the main storage view. Its search, sorting, movable cards, capacity shop and native crafting all operate on the same personal archive. Page and workshop item unlocks continue to recognize eligible inventory and archive materials from 223.

## Everyday controls

- Search every stored variant by name, ID or `@mod`. The small X clears search; Ctrl+F focuses it. Escape clears a focused nonempty search before closing the terminal.
- NAME / QTY / MOD sorts all matching entries. The adjacent `...` button opens Terminal Tools without hunting for a displaced compass tab.
- Ctrl+S runs Quick Stack: move matching exact variants from the main inventory into storage. Ctrl+Shift+D deposits the main inventory. Both preserve the hotbar, equipment and cursor. Search never restricts these global actions.
- Ctrl+U opens capacity upgrades. Each expansion remains repeatable, server quoted and separately confirmed; shortcuts never purchase anything automatically.
- Click an archive entry to withdraw a native stack, right-click for one item, or Shift-click to move a stack into inventory. Entry tooltips explain these controls.

## Craft directly beside storage

Open the unlocked Crafting card and seed a real recipe in its grid. RESTOCK adds one complete ingredient set from the archive. **Shift-click RESTOCK (FILL SETS)** adds the largest complete batch permitted by exact stock and the least available space in the occupied grid slots. Repeated ingredients share their available stock; empty slots remain empty. Named or capability-bearing variants are never substituted with plain versions.

Restocking only moves real ingredients. Take the native result to craft; normal recipe consumption, unlock rules and remainders still apply. RETURN recovers inputs to inventory and is disabled while the cursor holds an item. Closing the card or terminal also uses native recovery. A shortage, full occupied slot, stale request, missing permission or occupied cursor moves no archive items.

Expanded cards retain movable positions. If the window cannot fit a card beside storage, its explicit modal blocks underlying search, sorting and keyboard input. Escape closes the card first.

## Acceptance and limits

Seven new headless cases cover repeated-ingredient budgeting, least-room limits with native result consumption, exact named variants/native stack limits, missing/full patterns, stale/replayed/cursor requests, access/owner isolation, and close/save/reload conservation. Existing one-set restock and storage-material unlock regressions remain part of the suite. Use the release receipt for actual test/install status.

The existing Training Chamber fixture now starts its target before level/entity ticking and schedules its damage probe from the first late END hit, instead of assuming every late batch starts before native entity indexing. Its active-session, target identity and damage assertions are retained. Production training behavior is unchanged; the failed pre-fix run remains in the evidence history.

Live checks: move the compass tab away, open tools with `...`, try shortcuts with and without search focused, and verify the hotbar remains untouched. Seed two plank slots with 11 planks archived; Shift-restock should add five to each and leave one stored. Repeat with named materials, a nearly full input and an occupied cursor. At a smaller GUI scale, verify a modal cannot type into the search behind it. Review terminal/card labels and tooltips at normal and small GUI scales. Test both held and lectern access, then reconnect and verify quantities.

Network protocol is 91; client and server need the same release. Archive schema remains 3. This release does not add automatic recipe discovery/fill, queues, additional stations or external automation. Anvil and smithing remain native workspaces, and the separate legacy vault is not merged into the aggregate archive. Full client visual, saved-world and multiplayer acceptance remains pending until tested.
