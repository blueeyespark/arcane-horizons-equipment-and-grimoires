# Development roadmap

This roadmap is a navigation aid, not a replacement for versioned project
decisions or acceptance records. Consult the current status documents under
[`docs/testing/`](docs/testing/) before changing priorities.

## Latest owner direction — January 1–2, 2027

- [Final SEC/Arcane Horizons historical preservation audit](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/tree/b9d7318bb8c3dce477d39c1f831a70cdc54bfa21/docs/history/post-rebrand-artifacts): verified SEC catalog, original Gateway layouts and early prototypes archived, post-rebrand saved-file inventory indexed. No change to feature scope or gameplay acceptance.

- SEC (School Equipment Complements) was the original project name before the full Arcane Horizons rebrand. See the [pre-rebrand history and original source archive](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/tree/5c7334d586d46a04b672509f18dabf864a64be08/docs/history/sec-pre-rebrand). Preserve the existing product identity and all recovered historical decisions, not outdated runtime behavior by default.

- [SEC / Arcane Horizons magic development master idea index](docs/MAGIC_IDEA_INDEX.md) consolidates recoverable ideas, their statuses and source/archival references. Update it with each new design decision.

- [Grand Convergence and addon rune handoff](docs/gateway/CONVERGENCE_HANDOFF_2027-01-01.md) is the current experimental design/acceptance record. The Forgotten Realm is deferred to scrap; prioritize Overworld magical structures, retaining save compatibility and chalk/runestones.
- Finish Phase 1 rune audit/visual validation before Phase 2 structures. The [recovered pinnacle spell and equipment backlog](docs/equipment/PINNACLE_AND_EQUIPMENT_BACKLOG.md) preserves the earlier spell names and gear intentions without claiming they are implemented or approved to merge.

## Current direction (historical baseline)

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

## Owner-approved New Magic pack development (2026-12-12)

Begin the eventual medieval/fantasy pack in the separate `new magic mod pack`
profile, Minecraft 1.20.1, with Iron's Spells primary and compatible addons.
The first foundation keeps Forge 47.4.10 / Iron 3.15.6 / IronsLib 1.0.2 and
uses the integrated Arcane Horizons development build. See
[modpack/new-magic](modpack/new-magic/README.md) for its lock and acceptance queue.
This new profile's bootstrap does not update existing packs, claim a new shared
mod release, or close deferred addon compatibility tasks. Preserve the existing
Yay release evidence while developing the intended final pack experience.
