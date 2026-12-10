# Arcane Horizons 5.6.241-beta ? book polish

Yay target: Forge 47.4.10, Iron Spells 3.15.6, IronsLib 1.0.2. One shared own-mod jar; compatibility mirrors deferred.

## Changes

- F1 from Archive, Index and deeper book pages opens a compact facing-page controls guide. It reads your current bindings and opens Minecraft Key Binds for optional changes. Existing options are never rewritten.
- Shorter labels in the Arcane Horizons control category group the school controls clearly.
- Shared compact pagination leaves arrow keys with a focused text field.
- Page headers and instructions retain their full text on hover when shortened.
- Shared page headings gain a subtle separator, and field-clear targets show hover feedback.
- Unlock material pages contain three rows so the explanation cannot overlap the last material. Next/previous pagination reaches the remaining requirements.
- Build target counts are bounded beside Inspect/Remove buttons; full counts remain available on hover.

## Tester checks

1. Restart Yay with only this Arcane Horizons jar active. Open the Grimoire and press F1 from Archive and several deeper sections. Check your actual mouse/key assignments, open Key Binds, return to help, then return to the original section.
2. Edit a plan name or search: Left/Right, Home/End must edit the field instead of turning a page. Unfocus the field and check page navigation.
3. Check unlock material lists, including their final page, missing-prerequisite explanation and payment controls. Merely opening help or hovering never spends items/Insight.
4. Check long addon item names, headings and instructions at multiple GUI scales. Hover any ellipsis; check tooltips fit and do not conceal the active button unnecessarily.
5. Exercise storage crafting, anvil, smithing, recipe transfer and return to the book. Storage keeps its terminal layout. Earlier storage safeguards and migration remain included.
6. Existing next/previous school bindings remain yours; clean-install defaults are G and left bracket. Verify both directions with a carried/equipped book.

Headless and structural checks do not certify live appearance, full installed-pack gameplay, recipe-browser overlay geometry or multiplayer. Those still need tester acceptance. Back up the test world; archive schema 5 requires a matching world-data backup if reverting to older builds.

## December main-target delivery

5.6.241-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 118 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The broader compatibility sweep remains deferred; this release polishes shared book navigation and layouts. Live GUI/JEI and multiplayer acceptance remain pending.
