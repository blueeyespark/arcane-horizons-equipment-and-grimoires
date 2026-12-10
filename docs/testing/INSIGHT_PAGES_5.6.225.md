# Insight and book handoffs ? 5.6.225

## Delivered behavior

Balances remain exact integers up to 2,147,483,647. A billion Insight is valid; it does not bypass Index or workshop prerequisites. Narrow Archive headings abbreviate large balances without rounding upward; hover reveals the exact grouped balance. Requirements and reports use grouped amounts.

Insight crystals keep their full source stack if the complete credit cannot fit or the book data is unsupported. Spell refunds preserve purchased levels and their ledger when the full payout cannot fit. Spending from a high positive balance remains available.

Storage and capacity requirements dialogs render above expanded terminal cards and their item icons. A missing workshop prerequisite offers VIEW CRAFTING or VIEW ARCANE STORAGE. Unlock it, then return to the requested workspace; each purchase requires its own Shift confirmation. Closing the prerequisite returns to the original requirements.

## Live tester checks still pending

- With 1,000,063,462 Insight, try Anvil before Crafting. VIEW CRAFTING must explain and unlock the prerequisite; returning to Anvil must show the new balance. Confirm exactly 150 + 400 is spent with Insight selected.
- Repeat from a fully locked workshop through Storage, Crafting and Anvil. Escape/back must not spend anything. Test both item and Insight payment modes and lectern access.
- Open Crafting, Anvil and tools side cards; show requirements and capacity upgrades. No background icons or controls should appear through or react behind the foreground dialog.
- Near 2,147,483,647, use a crystal that cannot fit in full. The crystal and balance must remain unchanged. Free enough headroom and retry; credit and consume once. Repeat with a spell refund and verify purchases remain until its full payout fits.
- Check Archive at small and large GUI scales: Page and Insight headings must stay separate, and hovering the abbreviated amount must show the exact balance.

No claim of completed live visual, multiplayer or saved-world acceptance. External addon compatibility remains deferred; existing native adapters remain one shared product. Other whole-book integration gaps remain in BOOK_INTEGRATION_REPAIR_REVIEW.md.
