# Arcane Storage 5.6.232-dev

Yay is the December gameplay target. This release polishes the existing aggregate terminal and fifteen embedded workstations; the six compatibility mirrors remain unchanged.

## Changes

- Compact 124-pixel workspace cards with shared slot geometry, smaller controls, consistent headers and viewport-aware left-hand stacking. Small windows use an explicit modal when no safe side position remains.
- Clearer empty recipe and recovery states: Empty, None, Add item or No recipe replace unexplained zero counters. Recovery controls wait for a writable, synchronized storage snapshot and an empty cursor.
- Combine item-name/enchantment searches with @namespace and #tag filters, for example `@minecraft #planks oak`. Filters apply to all stored variants, preserve entry identities and never move items. The plain-text search index is evaluated once per item rather than once per word.
- Storage snapshot acknowledgements reach the live terminal during unlock overlays. Routing still verifies the active container, menu session and request sequence.
- The Anvil name field fits its compact card and survives screen reinitialization when returning from an overlay.

Native recipe selection, ingredient costs, map/banner metadata, enchantment XP, saved cooking/brewing progress and storage custody remain under the existing server rules. Protocol 95, archive schema 3 and processing schema 1 remain unchanged.

## Reference review

The existing 26-mod local storage reference inventory and API research remain available in `docs/research/STORAGE_COMPARISON_YAY_5.6.229.md` and `build/storage-comparison-229/REFERENCE_INVENTORY.json`.

AE2's official [1.20.1 terminal guide](https://guide.appliedenergistics.org/1.20.1/items-blocks-machines/terminals/) provided the reference for centralized access, sorting and crafting-grid refill/return controls. Its [view-cell guide](https://guide.appliedenergistics.org/1.20.1/items-blocks-machines/view_cell/) describes item filtering. Current [Refined Storage grid documentation](https://refinedmods.com/refined-storage/viewing-resources/grid.html) was reviewed as design inspiration, not as proof of an older release's API or our compatibility.

## Validation and tester checklist

The exact Yay Forge 47.4.10 / Iron 3.15.6 fixture includes three new checks covering every card's slot/control bounds, stacking/modal placement and combined tag/name/mod searches, alongside the previous native workstation and storage transaction checks. See the acceptance receipt for the actual final result.

Live rendered UI, JEI, resource-pack and multiplayer acceptance remain pending. After restarting Yay, open Crafting and Uncrafting together, drag/collapse/reopen cards, switch all three tab pages, check locked requirements and return, rename an Anvil item before/after an overlay, and test search using the examples above. Verify cursor items and unfinished station inputs are recovered correctly when closing. Ambiguous reverse recipes such as tag-based wood recipes remain deliberately unsupported and should report No recipe rather than invent a wood variant.

This release does not add recursive autocrafting, external automation or fluid networks. It preserves the existing storage upgrade system.

## December main-target delivery

5.6.232-dev is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 77 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The user deferred that sweep and wider book polish to a later update. Live GUI/JEI and multiplayer acceptance remain pending.
