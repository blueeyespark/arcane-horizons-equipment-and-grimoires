# Arcane Horizons 5.6.237-beta ? Insight and storage follow-up

Target: Yay. One shared product; experimental compatibility packs remain unchanged.

## Changes

- Field research rewards stay pending if the full payment cannot fit, then retry after spending; failed payment no longer consumes the claim.
- Insight credits and administrative commands validate financial data and confirm actual balance changes before reporting success. Unsupported/future book data is preserved.
- Index checkout now names the missing prerequisite even when the player can afford payment. The chosen item/Insight payment is explicit; changing payment does not spend anything.
- Shop balances abbreviate in narrow headings, with the exact balance available on hover.
- Unlock notices wrap on the page and expose full text on hover. The requirements page explains whether the next step is a prerequisite, materials, carrying the book, or Shift confirmation.
- Locked storage cards identify Personal Vault/Crafting prerequisites. Large storage totals remain readable; hover the counter for exact quantities, variety and metadata limits.

## Tester checks

1. With 820,056,365 Insight, open Relic Appraisal before unlocking Relic Ledger. Expect the prerequisite explanation and no debit. Unlock the parent, return, pay 100 Insight once. Repeat for Contracts -> Trophies (50).
2. Choose ITEMS with insufficient materials and plenty of Insight. No automatic currency fallback. Store the required plain materials and refresh; inventory and storage both count.
3. Test a balance near 2,147,483,647: spending should work; a credit that cannot fit must retain its source reward/item. This build retains the signed 32-bit balance limit; it does not promise unlimited Insight.
4. Browse storage with large purchased capacity; hover its totals. Open locked Crafting/Anvil/Smithing and check guidance. Unlock and test recipes, returning inputs, full-storage output rejection and saved cooking.
5. Test REI recipe transfer, uncrafting batch recovery, grindstone enchantment books (including curses), enchanting, stonecutting, loom, maps, brewing, composter and cooking with Yay installed. Native recipe-browser APIs are checked separately from a live client.

Automated evidence is recorded in build/storage-polish-237. Static book checks do not certify rendered appearance. Full installed-pack gameplay, live REI, shaders and multiplayer remain tester acceptance work.

## December main-target delivery

5.6.237-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 105 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The broader compatibility sweep remains deferred; this release includes targeted Index unlock polish. Live GUI/JEI and multiplayer acceptance remain pending.
