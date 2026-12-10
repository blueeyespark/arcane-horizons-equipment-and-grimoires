# Unlock materials in Arcane Storage - 5.6.223-dev

Index page unlocks and workshop unlocks now use one plain-material accounting path. The requirements count includes your 36 inventory slots and your own unlocked, writable aggregate Arcane Storage. It does not include armor, offhand, Curios, other players' storage or the separate legacy vault.

Choose **PAY: ITEMS** and confirm the unlock. Inventory materials are used first; the archive supplies the exact remainder. The complete payment is prepared before the entitlement is granted. A shortage, rejected grant or changed storage/inventory leaves both sources untouched. Named/tagged items remain protected. PAY: INSIGHT stays independent and never falls back to items.

The book's default spell/mastery milestone, each page's parent prerequisite, item prices and Insight prices remain unchanged. Already-unlocked pages do not charge again. Possessing materials does not grant a page automatically.

Both requirement screens label the source as Inventory + Storage. Display counts retain the existing bounded network contract; **2,304+** means at least that many eligible items. Actual archive quantities are not reduced or capped by this display. Payment costs are resolved from the server's catalogue.

The Crafting card's RESTOCK label fits its button, with hover help explaining one ingredient per occupied slot and the complete-set rule. RETURN has its own input-recovery help.

## Focused acceptance

Eight new headless cases cover storage-only page payment/replay; inventory-first mixed payment; shortages and stale unlocks; failed grants; protected/equipped/other-owner items; workshop payment and reload; bounded counts; and duplicate requirements/lost book access. Use current release receipts for actual pass and installation status.

Live checks: keep eight plain paper and four amethyst shards in your Arcane Storage, open a still-locked Build Planning entry after earning the Index, and verify the item route recognizes them. Repeat with three paper carried and five stored. Confirm a shortage consumes neither source, payment charges once, Insight stays unchanged on the item route, and reopening/reconnecting preserves the page and exact remaining stock. Review both requirement screens and moved crafting cards at normal and smaller GUI scales. Full client, save/gameplay and multiplayer acceptance remain separate from headless tests.
