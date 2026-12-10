# Workspace books references - 5.6.181

Read-only source: C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances/books/mods.

## Actual installed references

- Patchouli 1.20.1-85-FORGE: reusable book rendering and entry/category navigation.
- Modonomicon 1.20.1-forge-1.79.3: book overview/category/content screens and typed page renderers.
- Blood Magic 3.3.8-50: Patchouli guide definitions, its red book selection and custom filler resource.
- Enchanted 3.1.14: six authored Patchouli books, including getting started, brewing, circle magic, extraction, herbology and poppetry. Its definitions select the purple book and a filler resource.
- GeckoLib 4.8.4, SmartBrainLib 1.15, State Observer 1.4.3: present dependencies. This audit found no matching book definitions/textures or specifically named book-page screen classes in those three jars; it is not a claim that they have no other rendering capabilities.

The jar inventory stores hashes and exact matching resource/class paths in build/books-reference-179/manifest.json. Matching JSON paths are resources, not a count of unique gameplay features. This pack has Modonomicon; the Modopedia label in the user's image should not be confused with an installed Modopedia jar.

## Targeted code inspection

Six original class files were extracted into the workspace audit directory for javap inspection. The reference profile itself was not modified. Inspected classes:

1. Patchouli GuiBookLanding: category and entry buttons, page-change handling and landing header.
2. Patchouli GuiBookCategory: category/entry presentation.
3. Patchouli GuiBookEntry: independent leftPage/rightPage fields, drawing and click dispatch for the pages, page setup and entry navigation.
4. Modonomicon BookOverviewScreen: book overview controls.
5. Modonomicon BookContentScreen: left/right page and renderer fields, unlocked page list, open page index, page-turn sound handling and content rendering.
6. Modonomicon BookCategoryScreen: category navigation/rendering.

This is targeted bytecode inspection, not a complete behavioral certification of either framework. The Patchouli purple book and Modonomicon content texture were visually inspected. No reference texture, class or foreign implementation was added to our mod resources or distribution.

## Design applied now

Our frozen full-text reader uses two balanced paper leaves when enough room is available, with a gutter, left-to-right flow and whole-spread previous/next navigation. Narrow windows keep a readable single page. The original page text is rewrapped for the available column width. Reading, wheel/rail navigation, Home/End, return handling and private gameplay records keep their existing roles.

Five new geometry/navigation regressions check page edges, gutter separation, footer clearance, reading order, narrow fallback, spread turns and resize/large-offset clamping.

## Remaining design work

The Index's dense operating workspace still has a narrow contents leaf beside a wider working page. It has not been converted into two equal reading columns. The shop, equipment planning, restoration, notebook editing and multiplayer forms need individual layouts so controls can be moved together with their hit areas and server-validated selection bindings. A paper recolor alone is not completion of that redesign.

Use the reference principles of a chapter introduction on one leaf and destination links on the other, consistent headers/footers, small bookmark tabs and predictable page turns. Keep commerce and workshop operations governed by our current server-side quotes, unlocks, item custody and native station rules. Further renderer or capability integrations require explicit implementation; no external guidebook dependency is introduced by this release.

## Chapter directory implemented in 5.6.180

The directory uses two balanced leaves: chapter selection, search and introduction on the left; icon destinations and page turns on the right. The existing compact directory remains available below the supported spread size. Search, per-chapter page memory, entry actions and private backend records retain their established behavior. Five new geometry/navigation tests cover this layout. This change is reachable through Research Contracts > CHAPTERS and Research Leads chapter navigation; the main operating Index remains a separate pending redesign.

## Main Overview applied in 5.6.181

The Overview contents and working leaves are equal width, with book headings and restrained link rows. All 27 destinations remain reachable through the existing contents scroll. School selection and planning controls have matching drawn/clicked bounds. Dense shop/ledger workspaces remain wider so their controls do not become cramped; their individual redesign is still pending.
