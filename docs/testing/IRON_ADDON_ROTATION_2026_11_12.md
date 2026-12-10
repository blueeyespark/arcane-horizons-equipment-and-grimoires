# Six-pack discovery rotation — 2026-11-12

User authorized changing the six compatibility packs and rotating Forge-1.20.1 Iron/addon releases. This batch prepares six reversible trials and records native startup evidence. Installation and gameplay acceptance remain separate.

| Pack | Candidate | Startup status | Gameplay |
|---|---|---|---|
| 1 | arcanists_equipage-1.0.2-20.1.jar | title_screen_confirmed | Not tested |
| 2 | soundarmor-0.5.0-1.20.1.jar | confirmed_startup_failure | Not tested |
| 3 | flowery_spells-1.0.0.jar | prepared_not_installed | Not tested |
| 4 | ISS-Food Spelling-1.20.1-1.0.1.jar | prepared_not_installed | Not tested |
| 5 | atlas_additions-1.3.jar | prepared_not_installed | Not tested |
| 6 | magiccircles-1.0.0-1.20.1.jar | prepared_not_installed | Not tested |

The table preserves the upstream Bard failure. Its separate local repair candidate has startup verification: **True**. See `docs/compatibility/BARD_FAMILIARS_VERSION_PROOF.md`; gameplay and a shared runtime adapter remain pending.

Asset references: inspected 344 model JSON files across 24 latest candidates; 13 own-namespace references need review, with no JSON parsing errors. Vanilla and Iron-supplied assets are excluded from missing-own-resource checks. Resource packs/runtime loaders may supply alternatives.

The Arcanist candidate’s observed `Stockpiler’s Dream` missing item-model warning is recorded from the native client log when that completed probe is available. A title-screen pass does not waive asset, gameplay or Grimoire integration issues.

Detailed evidence: `build/addon-discovery-2026-11-12/ROTATION_RESULTS.json`. Candidate plans and original profile-manifest hashes: `SIX_PACK_ROTATION.json`. Existing installed profile baselines have not been promoted by this tool.
