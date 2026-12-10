# Storage polish - 5.6.229-dev

## What changed

The terminal now declares its full 216-pixel width, including a reserved eight-icon rail. Recipe browsers can reserve that width instead of drawing items underneath the default tabs. Icons remain beside the aggregate grid when a card opens. Three pages retain all 15 functional stations plus Tools and Legacy Vault. The page control now fits its full `1/3`, `2/3` or `3/3` label. NAME sorting also fits its control.

Locked cards use 90-pixel heights instead of 116, with a short explanation and an aligned Requirements action. Native workspace launchers use 96-pixel cards; live crafting/processing and Tools retain the space needed for actual controls. Saved expanded cards and individually dragged icons retain their existing behavior. Small windows use an explicit modal card when no clear side space remains; background item clicks are blocked in that state.

The book's Smithing and Anvil screens now use parchment slots, purple headers and short titles. Smithing retains native template guidance and armor preview; Anvil retains native rename handling, costs, errors and enchantment rules. Styling hooks require both a book context and the exact book workspace title/menu type. Ordinary world anvils and smithing tables keep their original rendering.

No new storage schema, network protocol, workstation unlock or economy change is introduced. Protocol 93 from 228 still requires matching client/server builds. Existing native workspace launchers remain launchers; this build does not claim every native input grid is simultaneously embedded in the aggregate terminal.

## Verification and remaining acceptance

Exact-source fixture results, installed parity and backups are recorded in `build/storage-polish-229/ACCEPTANCE.json` after delivery. Layout checks cover eight inset icons, containment, non-overlap, compact cards and explicit modal input protection at GUI widths 320, 427, 480 and 700. Packaged vanilla Mixin selectors are checked against the actual production Minecraft jar. Existing workstation and enchantment regression checks remain required in every selected runtime fixture.

Headless tests and bytecode checks do not prove rendered client appearance. Full installed-pack GUI, custom menu replacements, resource packs/shaders, recipe-browser behavior and multiplayer remain pending. Existing deferred foreign-addon repairs remain deferred; third-party jars are not changed by this polish release.

## Tester checklist

- Open Storage with JEI visible. The default rail should be inside the terminal frame, with recipe-browser items starting beyond it. Check all three pages and keep a card open while paging.
- Verify the full page counter and NAME label at your normal GUI scale. Test search, clear, sorting, scrolling, deposits and withdrawals.
- Open a locked station. The compact card and Requirements button should fit. In a small window the modal must prevent clicks from reaching items behind it.
- Open the book's Smithing screen, insert a template/base/addition and verify output, template tooltips, armor preview and return to Storage. Compare an ordinary world Smithing table: its screen must remain unchanged.
- Test book Anvil renaming, enchantment combination and XP costs. Check ordinary world Anvils remain unchanged.
- Report the profile, GUI scale, screenshot, station and exact reproduction steps for any visual or item-handling problem.

## December main-target delivery

5.6.229-dev is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 63 checks. Partial mirror results are historical evidence, not certification across all six packs. The user deferred that sweep and wider book polish to a later update. Live GUI/JEI and multiplayer acceptance remain pending.
