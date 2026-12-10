# Grimoire Showcase - 5.6.150

Open Chapters > Collections > Grimoire Showcase, or SHOWCASE on the Trophies page. Choose BOOKMARK or one of three display slots, then choose an earned badge. CLEAR affects only that role. Duplicate trophy seals across display slots are rejected; clear the old slot before moving a seal.

Bookmark ribbons decorate book page edges independently of cover accents. Three selected seals appear in the Index sidebar and the showcase gallery. These are in-book displays, not physical blocks/items or item-model replacements. They grant no attributes, currency or native progression.

All choices use server-owned retained completion proof, player/world preferences and a matching carried persistent book ID. Six independent roles share the bounded owner capacity. Missing proof hides selections without deleting them. Versions 1 and 2 migrate without inventing new selections; malformed/future data remains preserved read-only. Version 3 rejects duplicate display badges and invalid owner/role data.

Protocol 76 extends the existing correlated trophy packets. Counts, roles, earned proof and snapshot choices are bounded and validated. The page rejects stale replies and selections; throttled requests receive feedback. Presentation caches are scoped to the connection/player.

Verification: 1529/1529 required server tests passed with BUILD SUCCESSFUL and exit 0. Sixteen new cases cover roles, locking, moving/clearing, migration, read-only preservation, shared capacity, actor ownership, snapshot/action wire validation, notices and responsive layout geometry. These do not certify live rendering, full-pack gameplay or real multiplayer acceptance.

Delivery verified: 5.6.150 installed in Magic Test, Yay Test Pack and Magic Play Test; exactly one active jar per profile, matching SHA256 490E5EA6D583B7008DC1F3A77CE5C5B67336C5B7432B32A365F00F0B5916EFA9. Previous 5.6.149 jars are retained and hash-verified under disabled_previous_versions. Restart matching clients/server to load the build.
