# Fantazia repair candidate

Updated November 20, 2026. This repair is in shared source and is not installed or counted as a restored quarantine entry.

## Preserved behavior

- Chronomancy's original regeneration handler composes through the existing operation-chain adapter, preserving its factor and fallback while allowing Fantazia's healing transaction to run.
- Fantazia's original evasion and dash rendering predicates become a cooperative render condition. Apoli's actual transformed render path still requires client-export verification.
- The original renderer is constructed lazily on client use; common mod initialization retains its registry and capability work.
- Seven already client-directed packet callbacks receive client-only side annotations. Their bodies, codecs, registration, direction and enqueue logic remain byte-identical.
- Common particle-type collection lookups use native RandomList objects on the server without loading client particle subclasses. Clients resolve the original lists. Registry names/types are retained.
- Hatchet local-player animation calls are isolated from common class verification. Original gameplay instructions, including throw, damage, durability and zero-charge behavior, are retained.
- The original talent-toast body stays client-only behind a side-checked dispatch. Original acquisition and synchronization methods are unchanged, including overloaded methods checked by name and descriptor.

Original addon archives are unchanged. This does not disable Forge's side checking or replace native spells, effects, items or particles with placeholders.

## Evidence and limits

`build/fantazia-composition/SCRIPT_CHECKS.json` records actual modern and historical Forge script-engine checks. Current checks cover 208 method analyses, 30 unsupported-input controls and idempotence. Native packet classes are compared as complete classes with only the reviewed side annotation excluded; particle callers are reconstructed and compared to the original bytecode.

`build/fantazia-composition/native-1795112967079156100/RESULT.json` records eight passing original Fantazia 1.5.0 / Chronomancy 1.4 native tests on Forge 47.4.10 / Iron 3.16.3:

1. Original regeneration transaction.
2. Temporal scaling followed by native event amount modification.
3. Native healing cancellation.
4. Native Doomed blocking.
5. Non-regeneration healing keeps its original amount.
6. Four native particle-list identities, sizes and registered particle identities.
7. Player creation and zero-charge hatchet windup/release on the server.
8. Server/client boundary and rejection of unknown particle-list contracts.

Earlier failed runs remain preserved. Adding player tests exposed the talent-toast crash after the first five healing tests passed; the failing eight-test run is not promoted into a pass.

The focused fixture omits optional Patchouli, so its missing Patchouli advancement trigger warning is not an advancement acceptance result. This fixture does not certify arbitrary player ability use, charged throws, client animation appearance, multiplayer, all healing particle paths or historical Fantazia gameplay. Full-pack client inventories and the six-lane shared regression remain separate release gates.
