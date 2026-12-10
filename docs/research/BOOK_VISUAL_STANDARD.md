# Required book presentation

The Master Grimoire's Archive-sized, facing-page book is the required presentation for every non-storage Index section, including unlocks, readers, editors and child screens. Storage is the sole intentional layout exception. Its Index link and access dialog must still fit the book navigation; the item terminal, capacity controls and native workstation tabs retain storage layouts.

- Use the shared codex frame and Archive viewport scale. Do not shrink a wide dashboard to fit two leaves.
- Keep contextual copy and controls on one leaf and catalog/details on the facing leaf. Full-text readers may flow across both leaves.
- Keep text and hit areas within their leaf, clear of the binding, header and bottom controls. Long catalog titles must expose full text through a reader or bounded tooltip.
- Turn whole pages when content does not fit. Keep all entries reachable, including short final pages, without repeating the previous page's entries.
- Keep page controls predictable and disabled at endpoints. Arrow keys and Page Up/Down must not steal editing keys from focused text fields.
- Move actual controls and hit areas with their presentation. Preserve quote expiry, exact captured selections, revision checks, request correlation, ownership, payment confirmation and note-draft handling.
- Retain contextual Return routes. Opening a detail page must not force the player back through the whole Index.

`tools/check_book_visual_contract.py` verifies shared-frame inheritance for converted screens and inventories unfinished wide editors. `book_visual_migration.json` is unfinished work, not a list of permitted layout exceptions. New wide book screens fail the audit unless explicitly recorded as unfinished migration work; they must not be called polished/complete. The audit also flags the original Master screen's legacy wide Index sections separately from Archive/Progress.

Geometry and source audits do not certify actual typography, input, shaders, resource packs or multiplayer. Those require live acceptance.
