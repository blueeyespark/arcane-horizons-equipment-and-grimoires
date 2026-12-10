# Development roadmap

This roadmap is a navigation aid, not a replacement for versioned project
decisions or acceptance records. Consult the current status documents under
[`docs/testing/`](docs/testing/) before changing priorities.

## Current direction

- Keep one shared Arcane Horizons codebase and preserve the `school_equipment_complements`
  product identity.
- Preserve the current Yay focus and exact Minecraft 1.20.1 / Forge 47.4.10 /
  Iron 3.15.6 / Iron's Lib 1.0.2 target.
- Continue owner-approved Arcane Storage and workshop work inside this project.
- Preserve the modern and historical Iron API variants and their compatibility
  evidence.

## Explicitly deferred

The existing records identify AntiMagic model isolation, a separate Geomancy
resource edit, and quarantined compatibility copies as unfinished or deferred.
Do not describe them as fixed, restart their work, or fold them into this
portability change. Wider compatibility sweeps and other deferred work remain
deferred as recorded in `docs/testing/DEFERRED_NEXT_UPDATE.md`.

## Acceptance still required

After code changes, run the focused structural checks and supported headless
GameTests. Separately track any required full-pack, client rendering, saved-world
migration, and multiplayer acceptance; CI artifact parity cannot substitute for
those checks. Public release publication always requires explicit owner
approval.

The historical development and release notes remain in `CHANGELOG.md` and the
dated `docs/` evidence. New development summaries go in
`CHANGELOG_DEVELOPMENT.md`; do not rewrite older records to match today's plan.
