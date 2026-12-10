# Native recipe choices - 5.6.176

Restart Minecraft. Client and server both require protocol 88. This update adds two synchronized recipe counters to the existing live Crafting menu; storage schemas, quantities, paid capacity and upgrade prices are unchanged.

Open Arcane Storage and expand the Crafting mini-tab. Put real ingredients in the 3x3 grid. The small position control below the result shows current choice / compatible choices. When more than one choice is available, click it to preview the next output. Taking the output uses the ordinary native crafting operation. Changing the preview alone consumes nothing and grants no item.

Choices are capped at 64 and reset/revalidate as ingredients change or crafting closes. Native recipe unlock restrictions and enabled-feature checks still apply. Alternatives with different custom leftovers are excluded: the native result slot independently resolves remainders, so exposing incompatible alternatives could return incorrect containers or tagged items. Full Polymorph/custom-provider integration is not claimed. The game still decides the native remainders and executes crafting events/recipe awards.

## Tester checks

1. Use ingredients with several matching recipes in a stress pack. Click the position control and inspect each output before crafting. Inputs/cursor must remain unchanged while cycling.
2. Take one result, then Shift-craft, and verify exact input consumption, output counts and returned containers. Try closing/collapsing crafting with ingredients still present; inputs must return normally.
3. Change ingredients so the selected recipe no longer matches. The preview must refresh, with no stale output claim. Try locked crafting, missing book access, rapid cycling and reopening.
4. Check the mini-tab at different GUI scales, including moved/modal cards, shaders and recipe overlays. The position control must not cover input/result slots or RETURN INPUTS.
5. Retest partial Shift-withdraw, exact metadata variants, storage limits and repeat capacity purchases using the existing guides.

All 1,731 required tests passed, including seven new matching/remainder/access/recovery regressions. Production checks passed four selectors/four direct calls. Live full-pack client/input and multiplayer acceptance still need testing. Recipe transfer, automatic storage ingredients, external links, crafting jobs, fluids and additional workstation systems remain unfinished.
