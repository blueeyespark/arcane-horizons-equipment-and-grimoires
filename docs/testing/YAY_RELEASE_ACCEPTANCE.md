# Yay release acceptance

Yay is the user's main intended modpack as of November 20, 2026. This checklist separates completed automated checks from pending gameplay acceptance.

## Frozen target

- Minecraft 1.20.1 / Forge 47.4.10.
- Iron's Spells 1.20.1-3.15.6 / IronsLib 1.20.1-1.0.2.
- Existing Curios 5.14.1 and GeckoLib 4.8.4.
- 152 top-level active jars at initial inspection; the tested 5.6.218-dev Master Grimoire is now installed alongside them. The separate Mechanical Repair Station is a different mod ID.
- Target/version evidence: `build/yay-target/TARGET.json`; native declared dependency preflight passed in `NATIVE_PREFLIGHT.json`.

Do not overwrite saves or silently replace these dependencies. Use isolated candidate overrides first. Any deliberate dependency changes require a new frozen inventory and acceptance run.

## Content priorities

Focus on actual registered schools/classes, spells, spellbooks and orb upgrades usable by the Grimoire. `build/yay-target/MAGIC_CONTENT_PRIORITIES.json` records 84 existing providers from an accepted Magic Play Test runtime, their exact versions/hashes and dependency checks against Yay. Twenty-eight passed the declaration screen; one has a known native Iron 3.15.6 blocker, leaving 27 candidates for isolated trials. None is thereby certified for Yay, and none was installed by the report.

The older reference census did not capture the world-dependent orb registry. Do not infer orb support from item names, generic equipment or declaration ranges. Confirm exact native orb types and use through actual registry/native operation evidence.

Keep working versions where already accepted. Defer the 13 remaining experimental quarantine copies for the deadline as recorded in `DEADLINE_BUILD_SCOPE.md`. This is not a claim that their missing compatibility repairs were completed.

## Gates

| Check | Current evidence / required next result |
| --- | --- |
| Exact Yay native dependency ranges | Passed metadata preflight; not a runtime test. |
| Exact Yay native API fixture | Passed 51/51 on the inspected native version combination. Evidence linked in `build/yay-target/TARGET.json`; core fixture only. |
| Shared candidate regression and package | Current-source six-lane matrix passed 2,084 tests. Both packages passed dependency checks and parity: 1,130 identical non-test files, 153 resources, zero unexpected differences. |
| Yay full client inventory | Passed in 120 seconds with 5.6.218-dev; actual registry census and native fresh-world setup confirmed. No saved world opened and no world created. Receipt: build/yay-target/ACCEPTANCE.json. |
| Book layout | Static contract passes for 48 compact facing-page screens and 339 literal controls; actual visual/input review pending. Storage is the sole layout exception. |
| Archive and mastery | Cast native and selected addon spells using supported held/equipped paths; verify one successful cast record, persistent mastery, reload and no cancelled-cast credit. Pending gameplay. |
| Unlocks | Verify Archive/Progress base access, Index requirement of ten spells plus four Rank-5 spells, then each individual service's stated item/Insight/mastery requirements. Pending gameplay. |
| Shop and trade | Verify original barter and Insight choices, exact quoted terms, stackable purchases, buyback including supported ordinary materials, depleted-stock rotation within the correct profession/level, and normal villagers unchanged. Pending gameplay. |
| Storage and lectern | Verify insertion/withdrawal, full inventory, close/cursor recovery, save/reload, capacity limits, search, repeatable upgrades, workspace switching, lectern pickup and no duplicated storage ownership. Pending gameplay. |
| Planning and research | Verify named plans, profile browsing/deletion, appraisal/restoration, notebook evidence, contracts and links across pages; no granted items from preview actions. Pending gameplay. |
| Multiplayer | Actual two-player shared-library, cooperative-contract, mentorship and storage ownership checks. Pending; a single-client startup cannot satisfy these. |

The release report must distinguish native automated checks, full-inventory startup, visual review and gameplay. Do not replace pending rows with the total number of implemented core systems.

Installed release: **5.6.218-dev**, backed up and verified in Yay and all six compatibility mirrors. The six mirrors passed the current-source native tests; their full-client acceptance on 218 remains pending (previous 217 acceptance is historical).
