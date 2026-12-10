# Compatibility build 5.6.207-dev

The candidate prevents ordinary Grimoire refresh from deleting positive learned levels, purchase receipts, discoveries, favourites, and owned loadout references when an addon is missing, disabled, or downgraded. Runtime casting still filters unavailable spells and caps effective levels against the current provider. Already deleted historical records cannot be reconstructed.

All six source-matched native fixtures passed: 2,036 required tests. Modern and Iron 3.4 packaged candidates passed native-hook and packaging checks. No external IAS fixture classes are included in either artifact. Artifact hashes are recorded in `build/native-port-candidates.json`.

The IAS summon adapter and Respillaged proxy factory repair passed four actual native server fixtures across the modern profile combinations. The tests create the four native summon types, inspect and invoke owner goals, reassign owners, and save/reload owner references. They do not establish combat effectiveness or pathfinding success. Historical Iron 3.4 uses the original OwnerGetter path; IAS is not installed in packs 5 and 6.

| Candidate full-pack startup | Result |
|---|---|
| Pack 1 / Forge 47.4.10 | Title screen confirmed, 411 seconds; actual cooperative knockback composition passed |
| Packs 2–6 | Pending new-candidate full-pack checks |

Pack 1 proof: `build/production-client-probes/pack-1-1794533133589869000/RESULT.json`. This is offline startup in a disposable copy with no saved world or multiplayer test.

Installed profiles still use 5.6.206-dev. A subsequent, separately verified Recolor/Protego repair brought the installed restoration ledger to 51 crash-quarantined profile copies restored and 26 pending. That batch changed only the relevant addon jars in Packs 1 and 2; its startup evidence remains separate from this Grimoire candidate's evidence. The 5.6.207-dev product and IAS/proxy candidates are not installed.

Next checks: new-candidate full-pack startup on packs 2–6, disposable casting/mastery and summon combat/follow tests, then multiplayer and real addon removal/reinstallation save checks. Local patched addon jars remain distinct from a distributable version-selected Arcane Horizons bridge.
