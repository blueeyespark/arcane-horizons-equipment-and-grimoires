# Exact saved plan gear: 5.6.145

Open Build Planning > PREVIEW > SAVED GEAR. Cycle item goals with the top arrows, choose an owned row, cycle ROLE, then SAVE CHOICE. Hover a row for native enchantment/durability details and its full variant digest. CLEAR CHOICE clears only the reference; it does not delete an item or goal. Return to refresh the combined preview. CAPTURE still creates reference goals; use SAVED GEAR to choose exact metadata.

The server resolves a current owned catalog row from inventory, armor, offhand or functional Curios. Rows expire after 200 ticks and become invalid when the captured stack moves or changes. Requests carry only identities, action, revisions, selected target, server token/index and planned role; no client stack, item NBT or claimed digest is trusted. Candidate metadata descriptions remain descriptive, not a full effect simulation.

A successful save retains only plan UUID, base item ID, canonical SHA256 unit-variant digest and role in a bounded version-1 PlanEquipmentChoices sidecar. The plan's legacy reference schema is preserved. A separate gear revision plus current plan revision rejects replays; normal book revision is touched. Item count is excluded from the digest. Compound order is canonical; structure/depth/byte budgets and malformed-text checks reject unsafe data. Item/Forge capability metadata remains part of the digest. The plan never stores provider item NBT.

Owned previews first resolve the exact chosen metadata from current owned stacks. Inventory movement after saving is allowed. Damage, enchantment, upgrade or other metadata changes can invalidate the reference and require reselection; no physical item UUID is attached and no item is made unstackable. Missing/changed/incompatible choices block combined totals instead of picking another variant. Clearing restores automatic unique-variant behavior. BASE EXAMPLES explicitly ignores owned selections.

Native standard role checks use copied item APIs; hand roles are reference scenarios, with no equip operation. UNASSIGNED is an explicit nonstandard reference and contributes no standard-slot total. Functional Curios can supply owned variants, but Curios/conditional effect recalculation remains unsupported and excluded. #6 remains partial.

Known sidecar data is pruned when its plan or item goal is deleted; renamed plans retain choices. Unknown/future/corrupt formats remain read-only and are never pruned or silently ignored by previews. Unrelated book fields and native progression remain unchanged. Bounds: 192 saved choices; 24 item goals per plan; 128 catalog rows; 41 inventory and 256 functional Curio slots; 64 KiB / depth 16 / 4096 nodes per variant digest. Protocol 72 requires matching builds on clients and server.

Live visual/input and multiplayer acceptance remain pending in all three local test packs.

Release verification: **1451/1451 required server tests passed**, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.145-final.log`). Coverage includes ambiguous-to-exact preview resolution; no live gear mutation; moved/stale/foreign/expired catalog rejection; metadata change without fallback; clearing; pruning/rename preservation; unknown-format preservation; book reload; canonical count-independent bounded fingerprints, malformed Unicode; native role validation; correlated bounded packets; and idempotent saves.

Delivery: 5.6.145 installed and SHA256-verified in Magic Test, Yay Test Pack and Magic Play Test; exactly one active jar per profile, previous 5.6.144 jars retained under disabled_previous_versions. SHA256: 76AEF7263AD0D143C7968ADF40021E35DC36908EFDB0DD58EB3B5126F1F75D2B. Restart to load the updated build. Live visual/input and multiplayer acceptance remain pending. Core status remains 21 built / 4 partial.
