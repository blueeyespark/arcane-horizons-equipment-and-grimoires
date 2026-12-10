# Six-pack client retest: 5.6.206-dev

Use [current readiness](SIX_PACK_CURRENT_STATUS.md) for measured startup results. A title-screen pass does not certify casting, storage, or multiplayer. The client repair changed pack combinations; it did not change Arcane Horizons product code.

## Profile assignments

| Profile | Minecraft Forge | Iron's Spellbooks | Arcane Horizons artifact |
| --- | --- | --- | --- |
| magic play test | 47.4.10 | 3.16.3 | 5.6.206-dev |
| magic play test 2 | 47.4.28 | 3.16.3 | 5.6.206-dev |
| magic play test 3 | 47.4.0 | 3.15.6 | 5.6.206-dev |
| magic play test 4 | 47.4.0 | 3.15.0 | 5.6.206-dev |
| magic play test 5 | 47.4.0 | 3.4.0.11 | 5.6.206-dev-iron34 |
| magic play test 6 | 47.2.20 | 3.4.0 | 5.6.206-dev-iron34 |

The separate `new magic mod pack` profile is not Magic Play Test 1.

## Test one profile at a time

1. Confirm the profile's Forge assignment above before launching. Keep its assigned Iron and Arcane Horizons builds together. Do not restore quarantined jars during the baseline retest.
2. Wait for the title screen, then create a fresh disposable test world. Removed foreign mods can affect existing saves; this retest does not migrate those worlds.
3. Open the Grimoire Archive and Progress. Check spell icons and names from the addons installed in that profile, including addon schools. Cast an instant spell and a sustained spell; verify successful casts increase the corresponding records once, failed casts do not, and records survive closing the book and relogging.
4. Check progression with a fresh survival player. Archive and Progress are the base. The Index requires ten unlocked spells and four spells at full Mastery Rank 5. Verify locked services explain their requirements and a failed unlock spends nothing. Check each offered payment route with its displayed requirements.
5. Exercise storage with ordinary stackable items and distinct named/enchanted variants. Deposit, withdraw, search, scroll, split stacks, Shift-click, and close with an item on the cursor. Verify item counts and variant data after reopening and relogging. Test supported side workspaces, recipe remainders, full inventories, and cancellation.
6. Test the lectern separately from carrying the book: place, open, close, retrieve in survival, retrieve in creative, and break the lectern. Count the books before and after; check storage remains owned by the player and does not become another player's inventory.
7. Test a book-market purchase and buyback, including stackable outputs. Verify prices, balances, stock changes, and denied transactions. Confirm ordinary villagers retain their native trades.
8. Repeat ownership and transaction checks with two players on a dedicated test server. Client startup checks do not cover dedicated-server loading or simultaneous actions.

## Useful bug reports

Record the exact profile, Forge and Iron versions, action, expected result, actual result, item/spell ID, and whether it repeats in a fresh world. Include the newest crash report and `logs/latest.log`; for launcher failures also include `logs/stdout-logs.txt`. Preserve the failing files before another launch replaces them. Redact account tokens or personal server addresses if present.

The repair record lists every quarantined jar and reason. Originals remain in each profile's `arcane-horizons-pack-backups/client-crash-repair-2026-11-10/` folder. These backups are evidence and recovery copies, not additional active mods.

## Startup observations to retain

- Pack 4 had one NightConfig write collision on `spartanweaponry-common.toml`. Its log showed both the config-loading thread and config-watcher thread correcting that file. An unchanged-input retry reached the title screen. The cause is not proven resolved; report recurrence with the complete log rather than removing Spartan Weaponry on that evidence alone.
- These combinations generate a very large block texture atlas. Concurrent isolated clients exhausted native memory during an earlier check. Run one test client at a time; a Java heap setting alone does not account for GPU/native texture memory.
- Missing optional mixin targets and resource warnings must be assessed in context. A warning is not itself a failed startup; a crash, actual Forge loading error, or startup timeout is not a pass.
