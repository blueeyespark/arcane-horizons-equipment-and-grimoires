# Compact paginated Index - 5.6.182

Restart Minecraft. The Index entrance now uses the same 392x286 open-book shell and Archive display scale as the base Archive and Progress tabs. The renderer is shared; this is not a separately shrunk dashboard.

## Contents and page turns

Open the base Grimoire, then choose INDEX. The facing page contains seven destination links at a time, across four pages. The last page has six real links and no selectable empty seventh row. Hover/focus an entry to read its contextual description on the left; click its link or OPEN SECTION. Locked entries explain their status and use the existing unlock path. Archive and Progress remain directly reachable from the matching top tabs.

The lower arrows turn pages. Left/Right and Page Up/Down also turn, Home/End reach the first/last contents page, and scrolling over the facing page changes pages. Page turns change only the visible range. They do not grant an unlock, spend resources, cast, equip, buy or consume anything.

1. Unlock the Index for the first time from its milestone screen, including a path that creates a fresh Master screen. It must initialize before opening the compact Index, with no crash. Then visit all four contents pages and verify every one of the 27 existing destinations. Check the final blank row; clicking it must do nothing.
2. Compare Archive, Progress and Index at the same GUI scale. The frame, page proportions, header, ornament, binding and font size should match. Check low/windowed and normal resolutions and resource packs.
3. Move through links with the mouse and Tab. Confirm names, descriptions and lock notices remain readable. Try the arrows and keyboard at both endpoints.
4. Open a locked feature and return without buying it. Its grant and payment checks must remain unchanged. Try a supported items or Insight unlock, then return and reopen the entry.

## Paged school overview

Select Overview from the first contents page. Recorded schools are shown four at a time with rank/cast information. Turn pages to reach the remaining schools. Select one to open its Archive through the normal class-selection path. The left CONTENTS button returns to the contents pages.

Check no-school, one-school and ten-school books. Select a different school, verify the Archive and supplied wand loadout, then reopen Index. Counts must reflect the live carried book. Hover long school labels/counts to read the complete values.

## Back and shop routes

Open Build Planning from the final contents page. Return and confirm the same contents page/entry remains selected. Open a target's shop shortcut and verify the actual catalog appears; Return to Index and Escape from the wide workspace should return to the compact Index. Repeat with a deeper editor that returns through several parent screens, such as equipment comparison, notebook details, field research or storage/workshop overlays.

The compact root preserves the existing wider editors and their server requests. Source Library, Shop, Ledger and several detailed tools still open their existing workspace; they have not all been reflowed into compact pages in this build. Backend quotes, revision checks, unlock gates and native inventory custody still apply.

## Automated versus live verification

Nine new GameTests cover contents reachability, final empty rows, page clamps, controls/leaf boundaries, paged school ranges, Archive-matched viewport scaling, pointer mapping and feature ownership mapping. They supplement the existing full suite. Automated geometry and production checks do not certify rendered typography, real mouse/keyboard behavior, shader/recipe overlays or multiplayer. Those checks remain for the tester.
