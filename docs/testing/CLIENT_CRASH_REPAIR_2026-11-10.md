# Six-pack client crash repair

Updated November 10, 2026. This report concerns installed client addon combinations. Native GameTest results are recorded separately and do not certify these combinations.

| Pack | Restored Forge | Active jars | Preserved incompatible jars | Latest completed probe of current jars |
| --- | --- | ---: | ---: | --- |
| 1 | 47.4.10 | 404 | 4 | title_screen_confirmed |
| 2 | 47.4.28 | 405 | 3 | title_screen_confirmed |
| 3 | 47.4.0 | 346 | 7 | title_screen_confirmed |
| 4 | 47.4.0 | 332 | 7 | title_screen_confirmed |
| 5 | 47.4.0 | 272 | 2 | title_screen_confirmed |
| 6 | 47.2.20 | 250 | 3 | title_screen_confirmed |

Missing collision-prone config defaults were seeded from the same pack?s successful production startup. Existing config files were not overwritten. Manifests record startup evidence separately from pending gameplay acceptance.

## Verification limits

Offline production clients run in isolated workspace directories with the actual profile jars and a probe-only screen observer. Saved worlds and real account credentials are not used. Later probes copy profile config/defaultconfigs/kubejs/scripts. A title-screen pass is only startup acceptance; casting, storage, multiplayer, and existing-world acceptance remain separate. Timeouts are not passes.

Forge settings were restored while CurseForge was closed. The official Forge 47.2.20 installer supplied eight missing production libraries; no existing libraries were overwritten.

Each removed jar is preserved in its profile under `arcane-horizons-pack-backups/client-crash-repair-2026-11-10/`, with its original hash recorded in `ARCANE_HORIZONS_TEST_PACK.json`. No worlds or mod source were changed by these pack repairs. The probe-only observer is never installed into the six user profiles.

## Per-pack changes

### Pack 1

- `fantazia-1.5.0-1.20.1.jar`: Actual Fantazia advancedHeal / Iron Chronomancy regeneration redirect collision
- `magic_team-2.3.1.jar`: Separate competing onCast/cooldown redirects from Apprentice Codex; retain these addons in pack 2
- `temponottime-forge-1.20.1-1.4.1.jar`: Separate competing onCast/cooldown redirects from Apprentice Codex; retain these addons in pack 2
- `MundoMagis-1.20.1-1.0.2.jar`: Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles

Probe: `build\production-client-probes\pack-1-1794534777558185800\RESULT.json`.

### Pack 2

- `fantazia-1.5.0-1.20.1.jar`: Actual Fantazia advancedHeal / Iron Chronomancy regeneration redirect collision
- `apprentice_codex-1.0.0+mc1.20.1.jar`: Reproduced required cooldown/onCast redirect collisions with TempoNotTime and Magic Team; retain Codex in pack 1
- `MundoMagis-1.20.1-1.0.2.jar`: Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles

Probe: `build\production-client-probes\pack-2-1794535188275719400\RESULT.json`.

### Pack 3

- `MundoMagis-1.20.1-1.0.2.jar`: Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles
- `fantazia-1.5.0-1.20.1.jar`: Required Fantazia render redirect conflicts with Apoli bundled inside Origins; confirmed production failure on Pack 6 with same renderer mixins present here.
- `dnmmod-1.1.2-1.20.1.jar`: DnM 1.1.2 constructor requires the newer Irons Library AbstractStatueBlock class absent in this historical lane. Startup failure confirmed Pack 3; DnM retained in modern packs 1/2.
- `beyond-legendary-1.20.1-1.2.2.jar`: Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes.
- `rats_and_magic-1.0.7.jar`: Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes.
- `aether_chronicles-1.0.1.jar`: Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes.
- `icy_iron_spell-1.0.1.jar`: Actual Iron 3.15.6 client attribute registration also fails on Icy Iron Spell referencing missing native ARCANE_SHACKLE_SPELL; retained in Iron 3.16 modern lanes.

Probe: `build\production-client-probes\pack-3-1794508414790963800\RESULT.json`.

### Pack 4

- `MundoMagis-1.20.1-1.0.2.jar`: Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles
- `fantazia-1.5.0-1.20.1.jar`: Required Fantazia render redirect conflicts with Apoli bundled inside Origins; confirmed production failure on Pack 6 with same renderer mixins present here.
- `dnmmod-1.1.2-1.20.1.jar`: DnM 1.1.2 requires newer Irons Library statue API; none installed in this historical lane. Same constructor failure confirmed Pack 3; DnM retained in modern packs 1/2.
- `beyond-legendary-1.20.1-1.2.2.jar`: Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes.
- `rats_and_magic-1.0.7.jar`: Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes.
- `aether_chronicles-1.0.1.jar`: Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes.
- `icy_iron_spell-1.0.1.jar`: Icy Iron Spell boss attribute registration directly references Iron SpellRegistry.ARCANE_SHACKLE_SPELL, absent in Iron 3.15.0; confirmed production crash plus bytecode field owner. Retain in newer Iron lanes.

Probe: `build\production-client-probes\pack-4-1794508744003042700\RESULT.json`.

### Pack 5

- `MundoMagis-1.20.1-1.0.2.jar`: Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles
- `fantazia-1.5.0-1.20.1.jar`: Required Fantazia render redirect conflicts with Apoli bundled inside Origins; confirmed production failure on Pack 6 with same renderer mixins present here.

Probe: `build\production-client-probes\pack-5-1794509058543965500\RESULT.json`.

### Pack 6

- `CombatEvolution-2.3.1-Forge-1.20.1.jar`: See initial repair plan.
- `more-magic-1.1.1-forge-1.20.1.jar`: Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles
- `fantazia-1.5.0-1.20.1.jar`: Required Fantazia render redirect conflicts with Apoli bundled inside Origins; confirmed production failure on Pack 6 with same renderer mixins present here.

Probe: `build\production-client-probes\pack-6-1794509595264906300\RESULT.json`.

