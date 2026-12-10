# Deadline build scope

Updated November 24, 2026, following the user's instruction to prioritize finishing the build over compatibility work that cannot be completed reliably in the remaining ten days.

The release remains one Arcane Horizons product, with shared features and persistence and the existing modern/historical Iron adapters. The user's subsequent request authorizes a final focused discovery check for spells, schools/classes, spellbooks and orbs; research does not authorize treating new releases as verified ports. Findings are in `../compatibility/YAY_MAGIC_CONTENT_READINESS_2026_11_20.md`.

The user's subsequent direction sets **Yay as the main intended modpack**. Focus compatibility work on schools/classes, spells, spellbooks and orbs usable by the Master Grimoire. The six Magic Play Test profiles supply research and regression evidence; their entire experimental inventory is not a Yay installation list. Yay uses Forge 47.4.10, Iron 3.15.6 and IronsLib 1.0.2. The shared `school_equipment_complements` 5.6.228-dev is now installed in all eight profiles. Its separate Mechanical Repair Station mod is not the Master Grimoire product. Do not silently upgrade its dependencies to match pack 1.

## Release baseline

5.6.228-dev is installed in Yay, Magic Test and all six Magic Play Test profiles. Current-source six-lane native fixtures passed 2,140 tests and the exact Yay core fixture passed 51 tests. Installed parity has zero unexpected differences. No Minecraft client was launched for this migration: all current full installed-pack client and gameplay acceptance remains pending. The 219 startup receipts remain historical evidence. AntiMagic in four copies, one separate Geomancy resource edit and 13 quarantined copies remain unfinished; do not equate shared packaging with complete migration.

The existing numbered review records 25 implemented supported cores. It explicitly leaves live presentation, two-player behavior and unsupported provider mechanics unaccepted. Review and polish these existing functions rather than treating the core count as a completed gameplay sign-off.

Storage/workshop #26/#27 remain partial and **active development**, following the user's November 24 clarification. Compatibility deferral does not defer our storage. Preserve the working vault and supported workspaces while building the next storage improvements. Automatic recipe-driven ingredient selection, recipe transfer, crafting queues, fluids, external automation and additional workstations are not finished claims.

## Remaining compatibility scope

| Group | Copies | Deadline decision |
| --- | ---: | --- |
| Fantazia | 6 | Defer activation for this deadline. The original jar has no Iron spell API class references and declares only Forge/Minecraft dependencies; it is not a priority Iron-content provider under the user's latest focus. Preserve the current repair and eight passing original-provider tests. Client render composition and affected full inventories still require acceptance before any future restoration. |
| Dungeons and Minecraft, packs 3/4 | 2 | Defer older-version statue/particle/native API port. Keep already working modern profiles. |
| Rats and Magic / PandAce, packs 3/4 | 2 | Defer missing native animation and particle API port. Keep already working modern profiles. |
| Icy Iron Spell, packs 3/4 | 2 | Defer missing native spell and raycast API port. Keep already working modern profiles. |
| Combat Evolution, pack 6 | 1 | Defer until a genuine matching Epic Fight dependency/library pair is verified. Do not lower declared loader requirements. |

All 13 copies remain quarantined and outside the deadline's restoration gates. Deferral is a release-scope decision, not a completed compatibility fix. Preserve original archives, failure evidence and version research; do not delete them or edit saved worlds. Already working versions in other profiles remain supported within their recorded scope. The restoration ledger remains the count authority.

## Tester handoff

November 24: the verified 5.6.228-dev tester bundle is under `build/tester-handoff/5.6.228-dev/`, with separate modern and iron34 directories. Install only one adapter; Yay uses modern. `CURRENT_TESTER_CHECKLIST.md` defines the supported flow checks. `DEFERRED_NEXT_UPDATE.md` additionally records AntiMagic model isolation and the separate Geomancy resource edit as deferred, alongside the 13 quarantined copies ; storage development remains active. Preserve their evidence and backups. Current live acceptance remains pending.

## Finish order

1. Complete the current repair's bounded checks, retaining the installed baseline if a release gate fails.
2. Verify the existing book entry points, progression locks, mastery, shop transactions and storage item recovery together.
3. Enforce the compact facing-page book rules throughout non-storage screens; keep storage as the explicit terminal exception.
4. Run save/reload, inventory-full, stackable-purchase, lectern pickup and actual two-player checks where available. Report untested flows plainly.
5. Package one synchronized tested release for all six profiles, with guarded backups and parity verification, and provide a tester checklist for the exact supported scope.

No universal addon/version compatibility claim belongs in this release.
