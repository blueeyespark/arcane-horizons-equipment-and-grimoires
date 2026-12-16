# Three-branch workflow — Arcane Horizons: Equipment & Grimoires

**Adopted 2026-12-15/16. One mod, one working codebase; no chains of forgotten experimental PRs.**

## The three long-lived branches

| Branch | Purpose | Code acceptance | Who receives it |
|---|---|---|---|
| `main` | Canonical integrated source; playable, reviewed and compatible | Full modern + historical CI, Gateway GameTests, regression review, owner visual and save tests for relevant gameplay changes | Developers and testers of the normal mod |
| `experimental` | **Single shared laboratory** for *all* unfinished features: Forgotten Realm, Academy, Arcane Chalk, advanced Grimoire addon support | Build and static guards on every push, explicit experimental tags; individual features may be unfinished | Development testers only; never silently overwrite installed New Magic |
| `release/stable` | Snapshot of last accepted/published build; emergency rollback | Promote **only** a verified main commit with source SHA, built JAR SHA-256, lockfile, changelog, game acceptance | Released packages / rollback references |

## Current exact state
- `experimental` created from consolidated PR #22, initially based on integrated Gateway 17 main; candidate source identifies as `5.1.0-realm.18-dev`. This contains the nine biomes, generated ruins, Chapel/Academy outpost, Arcane Chalk, intro expedition, portals and native addon compatibility candidates. **Not an accepted release.**
- `release/stable` created at the current `main` tip (Gateway 17 foundation). The branch itself is a **source snapshot**, not an assertion that a newly built installer or every in-game feature was independently verified.
- The previous 21 historical branches remain available and should be archived after checking they add nothing uniquely valuable. Do not delete branch history as part of an integration.
- Only new short-lived `fix/*` or `feature/*` branches are used for independent fixes. They should target **experimental** for speculative work or **main** for fixes fully tested without requiring experimental code. After merge, remove temporary branches, never grow another stack.
- `experimental` → `main` is a *release gate*, not an automatic fast-forward. Review a focused diff and preserve working save format, Grimoire art, current Gateway 17 travel, catalog, compatibility policies, configs and native identifiers. Do not promote rejected Living Academy infinite grid.
- `main` → `release/stable` happens *after* a real tested package and a new tagged release is accepted, never from a GitHub PR that merely compiles.
- For a pack profile: update the actual JAR, `pack.lock.json`, `MOD_LIST.md`, `INSTALLATION.json`, checksums and backups **together** only after proven install. Keep the 234 other archive hashes unchanged unless independently requested.


## Primary compatibility target: New Magic Mod Pack

**This is not a generic Forge mod release project.** Arcane Horizons: Equipment & Grimoires is being actively developed and playtested **for the owner's specific New Magic Mod Pack**, with **Iron's Spells 'n Spellbooks as the central magic system**. The pack profile and exact locked inventories live in `modpack/new-magic/`.

- **Owner pack target:** Minecraft **1.20.1**, Forge **47.4.28**, Iron's Spells **3.16.4**, IronsLib **2.4.0**, profile **0.10.0-latest-gpt-book**. Its recorded installation has **234 total mod JAR archives** and Arcane Horizons **5.1.0-gateway.17-dev**. The 234 includes Arcane Horizons; **233 other JARs** must remain untouched in a one-mod upgrade. Confirm actual pins in the lock before every test.
- **Experimental validation must be pack-aware:** preserve and inspect the full `modpack/new-magic/pack.lock.json`, `MOD_LIST.md`, `INSTALLATION.json` and `VERIFICATION.json`. Build/run the modern native pack profile in addition to the portable and historical CI lanes; portable success is not proof of 234-JAR compatibility.
- **Treat addon providers as runtime capabilities:** identify registered spells, schools, scrolls, inks, rarities, native research gates, recipe conflicts, damage systems, and performance/worldgen hooks from the actual locked modpack. An addon being listed does not imply full Grimoire/Academy/Chalk integration. Avoid hardcoding only the nine legacy schools or only levels 1–10; preserve legitimate 15/18 tier spells and extra rarity inks.
- **Acceptance tests:** launch the exact pack client and dedicated server; open Grimoire GUI and render physical book, learn/absorb/cast/high-level-upgrade actual addon spells, validate addon-specific research restrictions; use Gateway portals in a new and a copied existing world; two-player same-Gateway arrival and return; generate Chapel, Academy and all nine biomes; verify JEI, save/reload, startup logs and mod keybinds.
- **Release protocol:** back up profile/world/configs; replace only the verified Arcane Horizons JAR; recalculate its exact SHA hash and update pack lock, mod list, install verification and release references together. Do **not** revise `INSTALLATION.json` or claim the new candidate is installed merely because GitHub CI succeeded. The installed 0.10 record is the last recorded baseline until a successful acceptance event.

## Non-negotiable external-mod boundary

**Only Arcane Horizons is ours to change.** Treat all other 233 JARs in the recorded 234-archive New Magic Mod Pack as immutable third-party dependencies. Their internals are the compatibility target, **never the repair surface**.

- Do **not** edit, repackage, decompile-and-rebuild, rename, replace, redistribute modified copies, or patch third-party JARs. Do not change third-party recipes, config files, datapacks, mixins, bytecode, or their pinned version as a workaround unless the owner separately authorizes a pack-level change. Even with permission, record it as a separate pack decision, not an Arcane Horizons fix.
- Implement fixes **inside our own mod**: optional integrations, public/official APIs, registry inspection, safe event hooks, namespaced recipe and data additions owned by Arcane Horizons, configurable feature detection and clean fallback when an addon is absent. Do not override or silently invalidate a provider's registered content or bypass its original progression requirements.
- If a third-party mod exposes a defect or incompatibility that our code cannot safely adapt around, report it, isolate the affected Arcane Horizons integration, and preserve the rest of the pack; do not change someone else's binary.
- For each candidate verify the **other 233 JAR file names and cryptographic hashes** are identical to the approved lock snapshot; also verify third-party configurations and save data are not modified by the release process. Our own new candidate JAR is the only allowed binary delta for a mod-only update.
- Separate **read-only inspection/testing** of external mods from writes: inspection of public registries, APIs, logs, metadata and copies for testing is allowed; modifying the installed third-party files is not. Preserve licenses and avoid bundling proprietary assets or code.
- Compatibility acceptance must include the exact New Magic Mod Pack runtime, plus independent Forge/Iron lanes. A fix that works only after editing an outside mod does **not** pass.

## Expected working flow

**Idea → short-lived branch or direct experimental commit → tests on experimental → acceptance/corrections → reviewed PR to main → fresh main CI → real playtest + release approval → release/stable snapshot and JAR.**

The names `main`, `experimental`, and `release/stable` are permanent. Raw prototypes are not permanent branches. Protected branch enforcement is still a GitHub repository setting requiring a permissions/rulesets audit; this text alone does not protect Git refs.
