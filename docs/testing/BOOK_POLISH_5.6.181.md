# Deep-page reading and storage polish ? 5.6.181

Restart Minecraft to load this build. Client and server still use protocol 88. This is a presentation/navigation pass; Archive schema 3, legacy Vault, exact item identities, saved quantities, unlocks, quotes and the 19 repeatable capacity purchases keep their existing rules.

## Main Index Overview spread

Open the Grimoire Index and select Overview. This page now has equal-width leaves. Scroll the left contents to reach all 27 destinations. Unlocked and locked entries have distinct labels; click a locked destination to review its existing requirements. The school list and its scroll rail occupy the right leaf. Select a school to retain the existing active-class behavior. Plan a build is below the school list, and hovering it shows the pinned plan when one is saved.

The two summary cards show archive and practice totals. Hover them for their full detail, including supported Atlas discoveries/points. Hover a school for the full counts and selection explanation. Verify the first and last five schools, active selection, large cast counts, and Plan a build. During pending class changes, feedback must appear between the summaries and Schools of magic heading, clear of the planning control.

Switch between Overview and dense pages, then return. Dense shops/ledgers retain their established content width. Drag the visible scroll thumb in Source Library, Spell Archive and the Relic catalog/orb lists, plus right-side lists such as Statistics, Shops and Field Notes. The pointer must grab the bar that is actually painted, without selecting a neighboring row. Check at multiple GUI scales; root book drawing and input continue using the same scaled coordinate space.

The main Overview and chapter/reading spreads have been redesigned; other dense Index workspaces are not yet equal-width facing layouts. This release does not claim the entire book is visually accepted.

## Contextual chapter spread

Open Research Contracts and choose CHAPTERS (or follow a chapter link from Research Leads). At logical widths >=520 and heights >=300 the directory has two balanced leaves. Select Discovery, Practice or Collections on the left; search beneath the chapter controls. Introductions remain on that leaf. The facing page contains clickable icon rows with PREV/NEXT controls. Narrow or short windows retain the compact directory.

Verify every destination, all three chapter filters, search across all chapters, clearing search back to the remembered chapter/page, empty results, Return and System Guide. Type while results change; the caret and field focus must survive widget rebuilds. Resize across the compact/spread breakpoint and repeat at multiple GUI scales. Hover entries for their full descriptions. Scroll over the entry list to turn its pages. Page counts and disabled PREV/NEXT states must match the filtered list.

This release keeps the original directory entry points; it does not replace the main Index operating workspace with a new mandatory landing page. Dense shops and storage retain their current widths until their own controls can be reflowed together.

## Facing-page full-text reader

The full-text details reader now uses balanced left/right text pages at logical widths of at least 480, with single-page fallback below that. Read down the left page, then down the right. PREV/NEXT and Page Up/Down advance the visible spread; Home/End and the draggable rail remain bounded to all wrapped lines. No text is intentionally dropped when wrapping or resizing.

Open a long contract detail or System Guide. Verify left-to-right reading order, center gutter clearance, short/odd final content and both ends of the report. Resize across the single/two-page breakpoint. Compare exact text before and after. Check return navigation and wheel/keyboard/rail handling at GUI scales used in the test packs. These changes apply to the full-text reader; dense operating pages are still separate layouts awaiting further redesign.

## Shared book presentation

The Archive and Progress spread, Index and deeper reading-page frames now use one paper-and-binding renderer. The Index contents leaf uses warm parchment and dark ink, with purple selected rows, a purple scroll thumb, a gold inset page edge and the stitched binding beside its facing content page. Cover and bookmark choices still apply. The existing Index proportions/control rectangles stay in place to preserve room for its dense shop, ledger and report controls.

Compare Archive -> Progress -> Index -> Build Planning -> an equipment/restoration/notebook report. Paper color, fold shadow, edge inset, purple/gold binding and header treatment should belong to the same book. Check selected/unselected/hovered and locked contents entries, the record text, scrollbar and Return to Codex button. Repeat with earned cover/ribbon themes, low GUI scales and shader/recipe overlays. This is a presentation-only change; no action or unlock path should change.

## Prior reading and storage improvements retained

Twenty-one deeper reports now have a draggable reading rail, plus Page Up, Page Down, Home and End navigation. The rail occupies its own right margin and uses the same scaled coordinates as the book. Search fields keep their editing keys while focused. Planning previews retain their independent tab reading positions. PREV/NEXT and mouse-wheel reading remain available.

Covered reports: Build Preview, Equipment Comparison, Plan Materials, Spell Acquisition Guide, Artifact Restoration, Barter Planner, Trade Journal, Special Orders, Market Reputation, Expedition Journey, Research Leads, Observed Bestiary, Arcane Case Files, Practical Trials, Training Chamber, Support Lessons, Cooperative Contracts, Mentorship, Notebook Interactions, Shared Library Entry and the full-text reader.

Twenty-four deeper pages now draw bounded footer messages with an ellipsis and full-message hover access. Summary fact cards have individual reading bands; clipped fact labels/values can be read on hover. Report headings have a restrained divider. Contract cards and orb goals use the shared book row style. Notebook/Materials/Special Orders/full-text report panels use the shared parchment surface. Notebook Interactions, Shared Library Entry and Discovery Library now identify the correct book section in their header.

Arcane Storage supports Page Up/Down and Home/End across filtered item rows. Ctrl+F still focuses search; focused search fields and modal workspace cards retain their input handling. Terminal header text reserves space for SYNC/close controls. The header hover no longer covers an open side card or its buttons. The crafting-choice hint distinguishes no recipe, one recipe and multiple compatible recipes.

## Tester acceptance

1. Open each report above, including a long populated report and a short/empty report. Drag the thumb at its top/middle/bottom. Click above/below it. Reach the first and last lines without covering text or footer actions.
2. Use Page Up/Down, Home/End. Focus a search/annotation field and verify Home/End still edit that field. Switch Build Preview and Equipment tabs, change filters, resize the window and return; saved reading positions must remain bounded.
3. Repeat at GUI scales and resolutions used in yay test pack and magic play test, with recipe overlays and shaders. Verify title, row, report, summary and footer contrast. Record any clipped or overlapping area with the screen name and GUI scale.
4. Hover a long footer or clipped summary value to read it fully. Open restoration/appraisal/contracts/notebook deeper pages, rather than checking only the index entry pages.
5. Open Storage with enough exact variants for several rows. Search by name/@mod, change sorting, then use page/end keys. Filtering must clamp to the remaining rows. No navigation key grants, consumes or moves an item.
6. Open/move/collapse crafting and native workspace cards. Check native cursor/input recovery and recipe alternatives. Retest ordinary deposit, partial Shift-withdraw and capacity purchases using the storage transfer/capacity guides.
7. Check contract card selection and claim buttons, saved build revision checks and restoration quotes. Their server confirmation and unlock checks must still apply.

Automated tests exercise scrollbar geometry, drag clamping, short reports, filter/resize bounds, scaled pointer coordinates, keyboard navigation and archive row paging, in addition to the existing full regression suite. They do not verify rendered typography, shader behavior or real multiplayer input; those acceptance checks remain pending.

## Remaining scope

The original 25 supported implementations remain built within the compatibility limits listed in BUILD_STATUS.md. They are not all visually accepted yet. Storage & Workshop #26/#27 remain partial: storage-fed recipe transfer, job queues, further native workstations, fluid handling and external networks/automation still need implementation. No new claim of these features is made here.
