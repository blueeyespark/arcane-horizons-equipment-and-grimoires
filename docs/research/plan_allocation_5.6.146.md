# Build Planning allocation and native Curio checks: 5.6.146

Owned PREVIEW reserves every exact matching unit in unchanged standard and functional Curio slots before allocating one unit to each proposed standard slot. A selected unchanged slot can use its own copy. Moving a reference from an unchanged slot requires a spare matching unit or manually unequipping its source, then refreshing. Different durability, enchantments or provider data cannot supply an exact matching spare. Quantity goals remain stock requirements, separate from the equipment scenario. BASE EXAMPLES deliberately skips ownership requirements.

An ownership conflict publishes a readable OWNED COPY CONFLICT and withholds the entire numeric component. The book and actual equipment remain unchanged. Ownership enumerations now check the 41-slot inventory and 256 functional-Curio limits before collecting copied stacks. Cosmetic and nested contents remain excluded.

Joint standard-slot replacement reads existing functional Curios using native SlotContext identifiers/index/render flags, deterministic native slot UUIDs and CuriosApi.getAttributeModifiers, including the native attribute read event. Reads use disposable copies, compare repeated output and reject changed metadata or unstable provider results. It does not fire equip/unequip events. Current Curio attributes are retained for UUID-conflict checks. Any collision with incoming/outgoing standard-slot UUIDs blocks totals. A second slot snapshot verifies the functional Curio layout and contents have not changed.

Curio slot-capacity attributes are separated from player attributes. This release does not select or simulate planned Curio replacements, capacity changes, equip-triggered set bonuses, combat effects or arbitrary provider permissions. #6 remains partial. Existing saved-choice format 1 and protocol 72 are unchanged.

Tests cover retained hands, same-slot reuse, exact spares versus different metadata, all retained stack units, whole-overview suppression, inventory/Curio snapshot isolation, native Curio attribute reads and retained Curio UUID collisions. Full-pack live gameplay/visual and multiplayer acceptance remain pending.


Release verification: **1459/1459 required server tests passed**, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.146-final.log`). The initial run exposed an older fixture which held the proposed helmet in an unchanged main hand; that fixture now uses a spare inventory slot, while dedicated retained-hand/Curio tests verify conflicts are rejected.

Delivery: 5.6.146 installed and SHA256-verified in Magic Test, Yay Test Pack and Magic Play Test; exactly one active jar per profile, previous 5.6.145 jars retained under disabled_previous_versions. SHA256: 3C774D974B3367984A8D6A2CAAE76D8DF24D5CA17A1698982A24B6BDFB526FF0. Restart to load this build. Live visual/input and multiplayer acceptance remain pending. Core status remains 21 built / 4 partial.
