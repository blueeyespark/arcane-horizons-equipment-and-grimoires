# Compact book migration ? 5.6.186

Storage alone retains its terminal layout. Every other section must follow the approved Archive-sized facing leaves. This release continues that conversion; it does not finish the whole book.

## Converted in this batch

- Casting Loadout: PROFILES, AVAILABLE and LOADOUT views, four entries per numbered page. All 12 saved profiles remain reachable. Explicit SAVE CURRENT, APPLY PROFILE, DELETE PROFILE and CONFIRM DELETE controls use the existing server handlers and revision checks. School switching, spell add/remove, Notebook and Build Planning remain accessible.
- Legacy Overview navigation now returns to the compact schools page rather than opening the old wide dashboard.
- Equipment Planning: five report sections, independent filters and whole-page reading positions, owned variant/hand selection, native slot selection, refresh, item-shop link and supported orb-goal planning. Both direct appraisal and planned equipment still share the same backend reports.
- Saved Plan Gear: native/functional Curio roles, exact owned variant selection, save/clear reference, item-goal switching and four candidate rows per page. No equipment is applied or reserved.
- Research Trophies: title/cover mode, four badge entries per page, full requirement/evidence reader, selection/clear controls and Showcase route.
- Showcase: separate bookmark and three display-seal role tabs, four earned-badge choices per page, current cosmetic selection and role-specific clearing. Duplicate display seals remain disallowed.
- Research Leads: filters and editing controls on the left; independent lead selection and full-text page turns on the right. Read/pin/open actions retain exact snapshot/selection checks. Build Planning links can resolve their owning book through compact parent pages.
- Personal Places: capture/name/search controls on the left, four visited locations per right page and a separate right-leaf map view. Range control, marker details, snapshot-relative position and Shift removal remain available. No terrain, portal route or teleport authority is invented.

## Live acceptance

1. In Casting Loadout, create enough profiles to fill all three pages. Select and APPLY a profile beyond the first four. Confirm school/circle materialization. DELETE a disposable profile with two clicks; changing view, page or server revision must invalidate confirmation. Check full-capacity, empty-school, timeout and read-only cases.
2. Switch schools, add/remove learned spells, then compare Archive and the supplied wand. Return from Notebook/Build Planning; refresh and check current data. Explicit server requests to open the base book must still work.
3. Inspect planned, main/offhand and catalog-owned gear. Change native slots, owned variants and report tabs, preserving each tab's filter/read position. Read the final short report page. Save an orb goal and verify stale reports require refresh.
4. Open Saved Plan Gear through Build Preview. Page through all candidates, select a safe standard role or validated functional Curio role, save and clear it. Confirm that no physical gear moves.
5. In Trophies, read all six badges over two pages. Choose/clear earned titles and covers. In Showcase select each role separately, use/clear earned badges and verify the same badge cannot occupy two display slots. Pending, stale and unearned choices must not apply.
6. In Leads, try ALL/UNREAD/PINNED, search and both sets of page arrows. Read a long clue completely. Mark/read, pin/unpin and open supported destinations. Archived rules remain readable without opening stale destinations.
7. In Places, capture named real server locations, search, select and Shift-remove a disposable record. Toggle LIST/MAP, cycle range, hover a marker near each edge and check that marker details remain readable. Other dimensions must not imply a direct route.
8. Check GUI scale, small windows, pointer alignment, keyboard navigation, shaders/resource packs, recipe overlays and two-player ownership. Source/structural audits and headless regressions do not certify live rendering.

## Remaining violations

11 deeper wide screens and four original Index sections remain: Insight Shop, Spell Archive's legacy Index route, Relic Ledger and Field Notes. The exact inventory is in BOOK_VISUAL_MIGRATION.json. They remain required conversion work, not layout exceptions.
