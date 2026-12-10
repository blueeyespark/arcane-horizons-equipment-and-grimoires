# Shared casting compatibility bridge

Arcane Horizons supplies one shared coremod resource for the reviewed Magic Team 2.3.1, TempoNotTime 1.4.1 and Apprentice Codex 1.0.0 casting conflicts. The runtime trial uses the original addon archives. It does not distribute the earlier three modified proof archives as separate mods.

The bridge converts five reviewed redirect handlers across four native mixin classes into cooperative operation wrappers. Original policy branches, captured target arguments and exception cleanup remain. Native fallback calls delegate through the operation chain. The indirect Codex tooltip helper remains unchanged.

The script checks handler descriptors, injection targets, direct fallback signatures and call counts before changing a class. An unsupported shape is logged and left unchanged. This is a compatibility diagnostic, not a guarantee that the unsupported addon combination can launch. Already wrapped handlers are skipped.

## Verification

`python tools/check_shared_casting_script.py` exercises the actual installed Forge Nashorn factories and class filters from packs 1 and 6. Modern ModLauncher runs in its named BOOT module layer so the genuine launcher blackboard is available. Each engine checks four original classes, five handler conversions, forty method analyses, idempotence and four deliberately unsupported signatures. Original addon and script hashes are retained in `build/shared-casting-bridge/SCRIPT_CHECKS.json`.

The six native-family regression fixtures must pass for the current source before packaging. Both native artifacts must contain the identical registered script. `prepare_shared_casting_trial.py` rejects changed source, changed original addon hashes, missing engine evidence or missing packaged registration.

`record_shared_casting_trial.py` reads actual transformed Iron casting and tooltip class exports and verifies that all expected native addon handlers remain reachable. It checks frozen launch hashes for the product and original addons. A focused class-load result is explicitly separate from a title-screen startup pass; exact-input title passes are listed only if present.

## Remaining acceptance

The November 16 original-addon production probe confirmed all four shared bridge transformations and native casting/tooltip handler reachability. Evidence: `build/shared-casting-bridge/ACCEPTANCE.json`. This is a focused class-loading pass, not gameplay acceptance.

The subsequent full run (`pack-1-1794850505639863900`) loaded those handlers but crashed while opening world selection: a cooking recipe requires missing `galosphere:silver_ingot`. No title-screen pass is credited to this run. The complete failed result is retained alongside successful focused evidence; installed packs remain unchanged.

Gameplay must additionally cover casts, spellguns, command casts, charge modes, simultaneous cooldown bypass, exception cleanup, tooltips and multiplayer. None of these checks automatically promotes a quarantined copy to restored status.

All six profiles remain environments for one product ID and shared features/persistence. Two native API artifact families currently exist; a universal jar is not claimed.
