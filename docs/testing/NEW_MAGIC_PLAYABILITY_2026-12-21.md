# New Magic playability checkpoint — December 21

**December23 current checkpoint:** [Owner-authorized installed387-jar playtest handoff](NEW_MAGIC_PLAYTEST_HANDOFF_2026-12-23.md). Candidate54 completed startup, user play, saving and exit0; controlled gameplay and measured performance remain pending. Earlier dated statuses below are historical.

December22 update: actual385 / frozen candidate387 after five owner biome/tree/structure additions. Four focused pack-control/keyboard checks and one isolated server-control regression also pass. Current controlled play test is attempt47; see [the pack control plan](NEW_MAGIC_PACK_DIRECTION_2026-12-22.md). The380-jar details below record the previous checkpoint.

Owner priority: retain the added mods, get the pack to load and remain playable; defer loading-speed optimization.

The actual profile has378 archives and still uses Realm18. The disposable candidate has380: all owner additions, the current shared Realm19 repair, official Small Ships2.0.2, and two required official L2 dependencies. No newly active mod was removed or edited. Installation and the refreshed GitHub jar upload require actual play acceptance.

| Work | Status | Evidence / remaining work |
|---|---|---|
| Updated owner roster | Done: exact archive inventory | `OWNER_ADDITIONS_2026-12-21.json`; Arcane Additions1.56.4 and the owner-updated Soul Mysticism retained. |
| LHS dependencies | Done: dependency failure cleared | Official L2 Hostility2.5.19 and L2 Complements2.6.1 added to the disposable pack. |
| Tetra Spell Book crossbow API | Done: startup failure cleared | Shared exact-hash migration to the current native singleton/velocity API. Original class-body reversal and native signatures pass. |
| Tetra Attribute Rebalancing precision | Done: injection failure cleared | Current rounding step0.001 preserves the original factor1000 precision. Other rebalance handlers remain unchanged. |
| Legacy Tetra model schema | Done: world-data failure cleared | All22 original entries retain their fields and PNG assets; attempt44 reached fresh-world player entry. Actual new-item rendering checks remain pending. |
| Full candidate checks | Done:43 checks |38 native Forge script runs +5 separate algorithm/data fixtures. These do not certify gameplay. |
| Current physical Grimoire | Done: resource parity; play pending | Five model/icon/texture resources match the approved reference. Actual hand/catalog/absorption checks remain pending. |
| Full380-jar gameplay | Started | Load a world, complete JEI registration, test casting, combat, new items, saving and reloading. |
| Current profile installation / GitHub jars | Pending play acceptance | Existing GitHub handoff is the earlier365-jar snapshot; do not describe it as the new380-jar handoff. |

Future work includes the optional Ars Nouveau item integration: Ars Nouveau is absent from this pack, and the two optional Ars item classes still reference the removed legacy Tetra `ModuleModel` API. Translating their resource schemas does not certify those absent item classes. Existing nonfatal upstream recipe/resource and reflective-field findings also remain separate from loading/playability acceptance.

See [current repair details](REALM19_PACK_RUNTIME_2026-12-17.md) and [candidate inventory](../../modpack/new-magic/MOD_LIST.md).
