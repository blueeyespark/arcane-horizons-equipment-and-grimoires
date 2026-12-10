# Index milestone ? 5.6.166

## Confirmed rule

Unlock the Index after **10 distinct unlocked spells and 4 distinct spells at Mastery Rank 5**. School rank does not substitute for spell rank. Discovery without a learned level, duplicate entries and unresolved/provider-invalid spells do not count.

The main Archive and Progress tabs remain available to learn from sources, equip spells, practise and upgrade. The Index tab opens the milestone page while locked. Its REFRESH requests a server snapshot; access is never granted by the client counters.

An earned Index entitlement belongs to the player in this world. It survives refunds, book replacement and reload. Each other player must earn their own grant from a qualifying accessible Grimoire. These are book-progress requirements; trading a qualifying spellbook is not prohibited by this implementation. A book tag claiming Index access is not authority.

No existing tester-world Index access is grandfathered. Stored items, purchases and research records remain intact. Storage still has its separate material-based unlock chain after Index access; no new storage capacity or workstation ships in this pass.

## Focused retest

1. Fresh player/book: open Archive and Progress; verify learning/equipping/casting remains possible. Click INDEX and confirm the requirement page appears.
2. Reach 9 learned spells and 4 Rank-5 spells: still locked. Reach 10 learned but only 3 Rank-5 spells: still locked.
3. Reach both requirements, then REFRESH or reopen the book: OPEN INDEX becomes available.
4. Refund/remove a learned spell, switch books, relog and reload: the earned Index stays unlocked for that player/world.
5. Another fresh player stays locked; another world starts without the previous world's entitlement.
6. Before earning the Index, check the storage shortcut and lectern opening: they must not grant storage access. Empty-hand Shift-right-click still retrieves the placed book so the player can practise.
7. After earning access, retest every Index chapter and the workshop/Archive dock. No items should have moved, vanished or been automatically migrated.
8. Verify direct shop/storage/research network routes cannot execute while the Index is locked. Basic spell controls remain available. Existing backend authoring/admin commands are not converted into player progression unlocks in this pass.
9. Full-pack multiplayer visual/input acceptance remains pending. All clients/server need 5.6.166 (protocol 82).

The readout uses the existing book mastery configuration. If a server and client's mastery configuration differs, report their settings and both displayed ranks; server qualification remains authoritative.
