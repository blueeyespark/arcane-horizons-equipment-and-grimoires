# Gateway 13: safe travel and source integration

Owner-selected scope, 2026-12-12: finish Gateway travel, safe return, and source
integration before expanding the Forgotten Realm's content. Wind rune acceptance
remains future work in [issue #5](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/issues/5).

## Source and provenance

Work branch: `feature/gateway-safe-travel`, starting at
`6903b21d6dbc2abd4b6bf2bdd28c733249cbb82a`. One integrated mod,
`school_equipment_complements`; this is not a separate Gateway mod.

Gateway source was recovered from the owner's Test 12.8 classes with CFR 0.152
and mapped back to official 1.20.1 names. Travel and arrival handling were then
rewritten as editable source. No foreign mod classes or archives are included.
The older Test 10 source contains only the earlier runestone implementation and
is not a substitute for the recovered 12.8 portal behavior.

The original 12.8 jar SHA-256 is
`e4d915cd0929c5c3d9ab92d7d237fdc7b1cac39a279bce98355e1458ac33e271`.
The resource-only 12.8.1 repair SHA-256 is
`0522fc93d918d7c53b36f6534a0ba56158b51af7626eefb7bae9bd22d6126d1d`.
`recovered-assets-12.8.1.json` records all 853 recovered Gateway resource hashes.
Existing main resources and unrelated book assets were not overwritten. The
approved art carried in 12.8 is preserved; this does not claim visual acceptance
against unavailable Test 10.5 screenshots.

The nine recovered biome IDs are, in `school_equipment_complements`:
`pyromancer_highlands`, `frozen_dominion`, `storm_peaks`, `radiant_lands`,
`crimson_expanse`, `arcane_plains`, `astral_frontier`, `verdant_wilds`, and
`forbidden_wastes`. The destination is `school_equipment_complements:forgotten_realm`.
The 12.8.1 biome fixes (carver object and `dark_forest_vegetation`) are included.

## Implemented behavior

- Recover/register the existing runestones, glyph, mana focus and portal veil,
  along with the three gateway structure templates, art and landmark data.
- Keep the prototype nine-school altar offsets, six-second activation and
  300 additional mana cost. This is the Gateway ritual, distinct from the
  Master Grimoire's 45-second / 600-mana ritual. Recipe and balance expansion
  are not part of this change.
- Revalidate portal clearance and nine attuned schools at activation completion;
  clear transient ritual state when its world unloads or server stops.
- Record each player's original dimension, position and view direction.
  Migrate 12.6-12.8 Overworld-only tickets and retain tickets across death clones.
- Five-second server cooldown prevents immediate portal bouncing.
- Search for dry, supported, non-hazardous return positions without mining
  through player builds. If the original dimension/site is unavailable, search
  near Overworld spawn. If that is also unsafe, retain the return ticket and
  report the blocked destination rather than teleport into danger.
- Persist and reuse one realm arrival gateway with SavedData. Build in a clear
  volume; preserve player changes on revisits. A broken/blocked arrival site
  triggers a new clear location rather than rebuilding over existing blocks.

- A built-in metadata filter masks only our two optional citadel/ice-spider
  landmark structure/set references when the installed Iron jar lacks their
  pools (notably 3.4.0). All nine biome registrations remain. The current 3.15.6
  target retains all nine landmarks. The pack identity remains available with
  an empty filter after upgrades. A user datapack adding these absent pools to
  an older Iron installation does not currently override this bundled-pool
  availability guard; that customization needs explicit follow-up.

Code: `src/main/java/com/blueeyespark/schoolequipment/gateway/`.
Tests: `tools/fixtures/gateway/`, loaded only by `tools/gateway_fixture.gradle`.
Resource contract: `tools/check_gateway_resources.py`, part of `check`.
CI includes a separate modern Gateway regression step.

## Reproduce verification

Use Java 17 and the checked-in Gradle 8.8 wrapper:

```shell
./gradlew --no-daemon verifyDependencyManifest check build
python tools/validate_project_inputs.py
./gradlew --no-daemon runGameTestServer --init-script tools/gateway_fixture.gradle -PgameTestNamespaces=school_equipment_gateway -PgameTestWorkDir=run-game-tests-gateway
./gradlew --no-daemon runGameTestServer -PgameTestNamespaces=school_equipment_portability -PgameTestWorkDir=run-game-tests-native
```

Exact completed results and candidate hashes are recorded in the accompanying
`BUILD_13_VERIFICATION.json` after verification. A planned test is not a pass.

## Remaining acceptance and next work

- Test the compiled candidate in the full Clockwork GPT edit client: construct
  the ritual, activate it, enter, return, revisit, relaunch, and try two players.
- Headless round trips do not prove rendering, real client protocol behavior,
  production multiplayer, installed-pack compatibility or full saved-world
  migration. SavedData serialization checks do not prove every restart scenario.
- Validate landmark generation/exploration and the final nine-biome terrain,
  which are recovered prototype content, not newly authored finished biomes.
- Nine sanctuary trials, chapel/academy settlement, capstone and equipment
  expansion stay planned; this build does not silently implement them.
- Public CurseForge publication and merging the PR require owner review.
