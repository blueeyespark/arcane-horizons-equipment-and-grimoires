# Storage final-pass candidate 5.6.233-dev

November 27: Yay remains the main target; six experimental mirrors are unchanged. SEC is our original product identity, `school_equipment_complements`, not an external compatibility provider. The original public aliases remain present.

## Recipe-browser integration

Yay has REI 12.1.785 with REI Plugin Compatibilities 12.0.93, which supplies a JEI API bridge. It does not have the standalone JEI jar. This update adds one optional `@JeiPlugin` entrypoint to Arcane Horizons. No recipe browser or foreign classes are bundled or changed.

- The terminal reports visible card rectangles dynamically, including dragged/collapsed cards and a full exclusion while a small-window modal is open. Recipe browsers can reserve the occupied space.
- The aggregate grid and workstation item previews expose copied ingredients and exact screen-space rectangles for browser recipe/use lookup. These are not item custody handles.
- The crafting recipe transfer button requests one complete set, or maximum complete sets, from inventory and Arcane Storage. The server resolves the native recipe ID, validates unlocks, empty grid/cursor, revision, ingredients and native remainder agreement before moving stock. The result must still be crafted normally, with native ingredient and remainder rules.
- Current inputs must be returned before selecting a different recipe. No automatic crafting or output grant occurs. Complex or unavailable recipe matchers can refuse safely; no partial set is moved.
- The terminal stays alive while the recipe browser temporarily replaces its screen. Returning does not clear the client workspace state.
- Compact card wording now avoids clipped Fill Sets and Tools headers and an empty Grindstone no longer displays a meaningless 1/1 book page.

The API was compiled against official JEI 15.20.0.100. Actual API member descriptors are checked against that version, official 15.75.0.243, and Yay's installed bridge. This is API evidence, not rendered-client certification. The build's compile-only API input is in `build/jei-reference-233`; official archive checksums are in the browser API report.

## Evidence and remaining acceptance

The exact Yay core fixture covers native workstation costs, stock/cursor conservation, storage boundaries, panel geometry, and four added recipe-transfer checks. The acceptance receipt records the final result. A successful dedicated-server run without JEI also checks that the optional plugin does not become a mandatory dependency.

A read-only inventory review found 153 top-level jars and no duplicate top-level mod IDs. It is not a full gameplay or dependency certification for all 153 mods. Existing wider compatibility findings remain retained; no foreign jars, configurations or saves are changed by delivery.

The wire protocol is 96; matching Arcane Horizons versions are required on both client and server. Archive schema 3 and saved processing schema 1 are unchanged. Previous version is backed up during Yay-only delivery.

Before wider release, restart Yay and check REI/JEI plugin discovery, recipe/uses keys over stored entries and previews, dragged tabs beside the item browser, recipe + / maximum transfer, opening/closing recipe pages with seeded inputs, and every workstation's cursor/output recovery. Full installed-pack gameplay, rendered layout/resource packs, recipe-browser runtime and multiplayer remain pending until tested in a client.

## December main-target delivery

5.6.233-dev is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 81 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The user deferred that sweep and wider book polish to a later update. Live GUI/JEI and multiplayer acceptance remain pending.
