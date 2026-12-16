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

## Expected working flow

**Idea → short-lived branch or direct experimental commit → tests on experimental → acceptance/corrections → reviewed PR to main → fresh main CI → real playtest + release approval → release/stable snapshot and JAR.**

The names `main`, `experimental`, and `release/stable` are permanent. Raw prototypes are not permanent branches. Protected branch enforcement is still a GitHub repository setting requiring a permissions/rulesets audit; this text alone does not protect Git refs.
