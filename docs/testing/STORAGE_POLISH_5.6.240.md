# Arcane Horizons 5.6.240-beta — previous school key

Yay main target. All 239 storage consolidation fixes remain included.

Existing Yay keybindings stay untouched. The new Previous School control defaults to [ and can be assigned independently in Controls. Clean installations use G / [ by default. Tester jars do not overwrite a player’s key settings.

- G / Next Master Grimoire School still advances exactly one school.
- A separate Previous Master Grimoire School key defaults to [ (left bracket). Assign it independently in Options → Controls → Arcane Horizons.
- The book tooltip displays both actual keybindings. Reverse navigation does not require Shift and does not change the existing forward shortcut.
- Server packets carry a validated +1 or -1 direction and apply to the addressed carried/equipped Grimoire, then synchronize its native casting container. Previous wraps from the first school to the last.
- Menu typing drains both gameplay shortcuts rather than turning school pages while entering text.

Protocol 101 requires matching client/server jars. Storage schema remains 5; all 239 migration rules and exact data preservation remain in place.

## Live check

1. Restart Yay. Equip/carry your Master Grimoire and verify Next School moves Holy to the next school, then Previous School returns directly to Holy. Use your assigned Controls bindings.
2. Test first/last wraparound and active spells following the selected school. Check an empty school clears the old casting loadout.
3. Rebind Previous School and check the tooltip reflects the new key. Resolve any key conflict shown by the modpack's Controls screen.
4. Type in the book/storage searches: gameplay page keys must not change the active school while a menu is open.
5. Recheck consolidated storage and embedded workstations. No storage data layout changed in this release.

118 native regression checks plus recipe-browser API and package-scope checks are tracked in build/storage-polish-240. Physical keyboard/GUI behavior and full-pack multiplayer remain live acceptance work.

## December main-target delivery

5.6.240-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 118 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The broader compatibility sweep remains deferred; this release adds the separate previous-school gameplay key. Live GUI/JEI and multiplayer acceptance remain pending.
