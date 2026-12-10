# Arcane Horizons 5.6.238-beta ? named workstations

Main target: Yay. Compatibility mirrors remain unchanged.

## Storage rework

The terminal keeps the searchable item grid and movable workstation cards. Its TABS button now shows every workstation by name, including Tools and the legacy vault. Open cards have a gold marker; locked cards show an asterisk. Click an entry to open or close its card. A locked entry opens the requirements card; choosing it does not buy an unlock.

Normal Minecraft GUI windows show all 17 entries together. Smaller windows paginate without dropping entries. Arrow/Page keys, the wheel and footer arrows navigate; Escape or clicking outside dismisses the chooser without selecting an item underneath.

The chooser blocks underlying inventory, anvil text entry and browser item lookups. Recipe browsers receive its occupied screen area. Existing recipe transfers, item custody, workstation rules, paid capacity and unlock progression are preserved. Previous Insight repairs are included.

## References

Read-only inspection of the local storage pack's Refined Storage 1.12.4 GridScreen and AE2 15.4.12 MEStorageScreen informed this change: retain a stable searchable grid and give tool controls a predictable location. This is our own UI implementation; no foreign classes or assets are copied or changed.

## Tester checks

- Open TABS and verify all 17 names; compare locked versus open markers.
- Keep Crafting and Anvil cards open. Open the chooser, press Escape, and check their inputs and layout are unchanged.
- With an item on the cursor, open and dismiss the chooser. Click above underlying inventory/slots and verify nothing is deposited, extracted or dropped. Pressing number/drop keys while the chooser is visible must not affect inventory.
- Focus an Anvil name, open TABS, and type: the hidden field must not change. Reopen the Anvil and verify its name/input survived.
- Select workstations, move their cards and close them through TABS. Check native input recovery, processing persistence and REI recipe transfers.
- Test different GUI scales. Normal windows show one chooser page; compact windows retain all entries across pages.

Headless geometry/native regressions and API checks are recorded separately. Actual GUI appearance, REI overlay behavior and multiplayer remain live tester acceptance work.

## December main-target delivery

5.6.238-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 108 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The broader compatibility sweep remains deferred; this release includes targeted Index unlock polish. Live GUI/JEI and multiplayer acceptance remain pending.
