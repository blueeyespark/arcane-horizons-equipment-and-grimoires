# Development changelog

Record notable unreleased implementation changes here, separately from
owner-approved public release notes. Keep entries concise and link the pull
request when available. Do not edit historical entries in `CHANGELOG.md`.

## Unreleased

- January 1–2, 2027 experimental: retained the 41-pedestal Grand Convergence layout, corrected blank adaptive runestones and glyph-only visual handling; excluded unrelated rune families. Added lock-backed recipe evidence and actual loaded-recipe diagnostics to the rune audit command. Modern/historical CI and worldgen passed at `187a2b1`; full-pack in-game audit and artwork verification remain pending. See [handoff](docs/gateway/CONVERGENCE_HANDOFF_2027-01-01.md).


- Gateway 13 development: recover the integrated runestone, glyph, focus, portal,
  nine-biome dimension and landmark resources from the owner's Gateway 12.8
  artifact, with the 12.8.1 registry corrections. Add server-owned per-player
  return dimensions, safe landing searches, persistent arrival sites and death
  clone/migration support. Preserve existing Gateway art and ritual costs.
  See `docs/gateway/BUILD_13_HANDOFF.md` for provenance and acceptance limits.


- Portability and collaborative CI changes are committed on
  `codex/portable-collaborative-build`; GitHub pull-request review is pending.
  See `DEVELOPMENT.md` for the verification scope and remaining limitations.
