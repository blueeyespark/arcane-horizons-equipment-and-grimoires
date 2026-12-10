# Secondary book layout audit - 2026-10-26

The supplied screenshots show a shared problem beyond individual spacing: the main book uses a fitted virtual layout, while secondary screens inherited the full Minecraft GUI scale. A 480x252 GUI viewport left Chapters and Notebook showing one card despite occupying nearly the whole physical screen. Repeating decorative changes would not resolve that density mismatch.

All thirty secondary screens now extend `GrimoireBookScreen`. It derives a bounded reading viewport from the actual window dimensions on initialization/rebuild: target 700x390, scale between 0.65 and 1. Large viewports are not enlarged or needlessly reduced; extremely small viewports still reach existing resize/fallback states instead of shrinking text indefinitely. The opening MasterGrimoireScreen retains its existing independent fitted layout.

Drawing and inline tooltip bounds use the same virtual size. Mouse clicks, hovering, wheel positions, release positions and drag distances use the inverse transform. A separate GuiGraphics wrapper shares the existing render buffer, inherits the source pose, applies the reading scale and reports virtual tooltip bounds; it flushes before/after the page. It does not change Minecraft's global GUI scale. The one native deferred card tooltip was moved into the page render so its geometry does not escape into Screen's unscaled deferred-tooltip pass. All page render fallbacks and local click/scroll overrides were migrated to the shared path; source coverage confirmed thirty adapted screens.

| Area | Pages covered |
| --- | --- |
| Planning | Build Planning, saved-plan browser, target picker, equipment planning, orb picker, spell guide, materials |
| Research and practice | Contracts, Practical Trials, Training, Cooperative Research, Mentorship |
| Discovery | Bestiary, Case Files, Leads, Personal Places, Cartography |
| Notes and sharing | Notebook, Shared Library, shared-entry reader |
| Market | Trade Journal, Wishlist, Special Orders, Barter Planning, Reputation |
| Equipment | Appraisal, Restoration |
| Navigation and reading | Chapters, Trophies, general detail reader |

At the reported GUI dimensions, geometry checks now expose at least four chapter cards and four observed notebook rows; this is layout evidence, not a client screenshot. Planning now disables unavailable plan arrows, empty target pagers, filtering without a plan and refresh during a pending request. Its heading uses the same shadow-free parchment text as the rest of the content. Notebook shows available supported spell display names, includes them in search, and opens its long observation help in the reader instead of an oversized tooltip. Unsaved annotation drafts block opening help rather than being silently discarded.

Three new regressions cover screenshot-scale content capacity, pointer/drag coordinate round trips and bounded scaling across tiny through large windows. Protocol remains 60; no persistent schema or server economic/progression changes. Previous Atlas/Almanac architectural references continue to inform consistent page organization; this pass did not copy assets or re-audit their current binaries.

Final combined `build runGameTestServer -PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false` exited 0 with **1263/1263 required tests passed** (`build/verification-5.6.126.log`, `run-game-tests/logs/latest.log`). The earlier shared-viewport compilation also passed. Metadata and new viewport/client/regression classes were inspected in the final jar.

Installed and hash-verified in Magic Test, Yay Test Pack and Magic Play Test. Active SHA-256: `18585DDE2BA756630D0BBCC72B57879CD3C912FAD1452E5D6406F1092ADDEA7C`. Previous 5.6.125 jars remain in each profile at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.125-before-5.6.126.jar.disabled`, verified hash `EEEBFEF1ADC9BE56754C8E0D990CEF9BF5773D7456BF412DB1359742738FF1D6`. Installer: `tools/install_5_6_126.ps1`. Dependencies are unchanged from prior ID-presence audits; those audits do not certify client load or gameplay. Restart clients to load the new presentation.

Full client acceptance remains required: all thirty routes at multiple GUI scales; resize/return behavior; item icons and tooltips; search focus/selection/dragging; card/action hit regions; keyboard navigation and foreign client overlays. Server regression results and compilation do not establish those visual/input outcomes. All 25 approved systems remain initial implementations with remaining scope; #26/#27 remain queued.
