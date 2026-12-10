# Disabled-mod compatibility status

Checked November 19, 2026: **13 quarantined copies across 5 mod groups**. The restoration ledger records 64 startup-verified installed restorations; gameplay remains separate.

| Pack | Forge | Active jars | Remaining quarantined |
| --- | --- | ---: | ---: |
| 1 | 47.4.10 | 410 | 1 |
| 2 | 47.4.28 | 407 | 1 |
| 3 | 47.4.0 | 349 | 4 |
| 4 | 47.4.0 | 335 | 4 |
| 5 | 47.4.0 | 273 | 1 |
| 6 | 47.2.20 | 251 | 2 |

## Remaining groups

| Mod ID | Packs | Recorded failure / next repair target |
| --- | --- | --- |
| combat_evolution | 6 | See preserved crash evidence |
| dnmmod | 3, 4 | DnM 1.1.2 constructor requires the newer Irons Library AbstractStatueBlock class absent in this historical lane. Startup failure confirmed Pack 3; DnM retained in modern packs 1/2.; DnM 1.1.2 requires newer Irons Library statue API; none installed in this historical lane. Same constructor failure confirmed Pack 3; DnM retained in modern packs 1/2. |
| fantazia | 1, 2, 3, 4, 5, 6 | Actual Fantazia advancedHeal / Iron Chronomancy regeneration redirect collision; Required Fantazia render redirect conflicts with Apoli bundled inside Origins; confirmed production failure on Pack 6 with same renderer mixins present here. |
| icy_iron_spell | 3, 4 | Actual Iron 3.15.6 client attribute registration also fails on Icy Iron Spell referencing missing native ARCANE_SHACKLE_SPELL; retained in Iron 3.16 modern lanes.; Icy Iron Spell boss attribute registration directly references Iron SpellRegistry.ARCANE_SHACKLE_SPELL, absent in Iron 3.15.0; confirmed production crash plus bytecode field owner. Retain in newer Iron lanes. |
| pandace_ratlantean, pandace_ratarcana | 3, 4 | Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes. |

Every listed original is hash-checked against its recorded quarantine input. An active same-ID counterpart is reported as a reconciliation issue, not silently counted as a repair.

Previously restored active archive hashes: **64 / 64** match their recorded accepted inputs.

Audit issues: **0**. Detailed hashes, paths, active counterparts and top-level duplicate IDs: `build/disabled-compatibility-status/AUDIT.json`.

## One product

The installed profiles are checked for exactly one `school_equipment_complements` archive each. Candidate modern/historical byte parity is checked separately by `tools/build_iron_addon_knowledge.py`. Neither check certifies every addon interaction.

Installed release and candidate acceptance are tracked in `docs/compatibility/SIX_PACK_MOD_STATUS.md`. Compatibility completion, gameplay, save behavior and multiplayer remain pending.
