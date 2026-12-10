# Tester feedback follow-up ? 5.6.165

## Evidence received

Tester screenshots report successful basic startup in a cloned pack and limited storage use. Spell casting has not yet been tested. This is limited acceptance, not full-pack or multiplayer certification.

## Changes to retest

1. Controls ? Arcane Horizons: assign **Open Storage & Workshop** to an unused key. With a carried/equipped Grimoire, the key should open the workshop directly. The shortcut starts unbound to avoid assigning a conflicting pack key.
2. In any text field/chat/menu, type the existing H/G/B bindings and the new storage binding. No school changes or absorption should occur, and queued presses should not fire after closing the menu.
3. Workshop ? Personal Vault: description now distinguishes **ARCHIVE** (searchable 4,096 items / 128 exact variants) from **OPEN PERSONAL VAULT** (54 native slots). These remain separate; move items manually through inventory. Existing items were not migrated or deleted.
4. Place one Grimoire on a lectern, then Shift-right-click with an empty main hand. Test Survival and Creative separately. Verify total physical book count before/after. Repeat with an occupied offhand, rapid clicks, block breaking and Creative pick-block; report each route separately.
5. Watch for a transient vanilla book reader during opening/retrieval. Offhand fallthrough is now consumed. If it still occurs, attach a short recording plus exact input sequence, game mode and pack name.
6. Recheck normal written/writable books on lecterns. They retain their native behavior.

## Still needs reproduction

The Creative duplication report does not identify whether pickup was Shift-right-click, middle-click pick-block or block breaking. Automated tests cover our transfer handler in Creative and Survival, offhand cancellation and repeated interaction. They do not prove Creative client picking or all pack interactions are fixed.

## Suggestions recorded for later storage work

Capacity upgrades purchased through the shop; optional pickup/magnet behavior; an explicitly authorized automation endpoint for hoppers; specialized linked books. None is represented as shipped in this release. Hopper access must not expose whichever player's personal storage last opened a lectern.

Crafting balance feedback was requested in the screenshots, but no tester balance verdict was supplied. No recipe rebalance is inferred.

Use BUG_REPORT_TEMPLATE.md and the existing 5.6.164 guide for the remaining custody, privacy, restart and casting checks. All clients and server must run the same release.
