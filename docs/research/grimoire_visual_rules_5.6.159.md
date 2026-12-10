# Grimoire visual rules ? 5.6.159

This pass applies shared presentation rules; native recipes, ownership, unlock costs and inventory custody stay unchanged.

## Layout contract

- Keep a 14-pixel page inset, 8-pixel gaps, 20-pixel standard actions and 11-pixel text line spacing in logical book coordinates.
- Reserve header space from actual visible header widgets in addition to existing per-page reserves. Header copy must stop at least 8 pixels before a control.
- Keep navigation, details, actions and status in separate rectangles. Storage is wide at 500+ logical pixels; compact mode places all four service selectors above the detail panel.
- All four current services remain directly reachable: Vault, Crafting, Smithing and Anvil. No station is hidden behind a second page.
- Keep a 12-pixel inner inset in the storage detail panel. Primary action remains at its bottom; secondary Sort and Refresh stay in the page footer.
- Reflow text to its allocated rectangle. Show visible ellipsis when the final line cannot fit; ingredient names and server notices have full hover text.
- Defer generated label/ingredient tooltips until after page widgets, so later controls cannot paint over them. Preserve explicit native button tooltips.
- Do not display a confirmed zero while awaiting material counts. Show an awaiting marker until the server snapshot arrives.

## Hierarchy and states

- Gold header title; purple section/item headings; dark brown body text; muted brown instructions.
- Green means server-confirmed readiness/unlocked state; read-only state overrides readiness and remains explicit.
- Locked services explain prerequisites or missing materials in the detail panel. The primary action is disabled until current access and requirements allow it.
- Pending actions say Checking; late responses remain ignored by existing request correlation/timeout guards.
- Show singular/plural cast counts correctly and group large numbers consistently.
- Summary dossiers reserve space for their progress and next-step copy instead of painting beyond short panels.

## Native vault presentation

Only the book's native 6-row Personal Vault screen receives the book palette, frame, slot borders and occupied-slot count. It inherits native slot coordinates, click/drag/shift-click/cursor/tooltip behavior. Other chest screens and native station menus retain their own presentation.

## Verification limits

Geometry/property regressions cover service selectors, detail panels, action/footer separation, header reservations and text/fact height budgets across supported logical widths/heights. Full Forge regressions cover the existing storage/workstation/lectern behavior. No automated test substitutes for live font/resource-pack, pointer, GUI-scale or multiplayer visual acceptance; those remain pending.
