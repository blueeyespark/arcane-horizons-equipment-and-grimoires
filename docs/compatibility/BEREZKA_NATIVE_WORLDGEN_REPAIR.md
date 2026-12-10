# Berezka compatibility on historical Iron / Forge

November 19, 2026. Shared repair installed as 5.6.217-dev in all six profiles. Every exact installed inventory passed title, registry capture and fresh-world setup; original MundoMagis is restored in packs 1-5 and original More Magic in pack 6. Gameplay, saved worlds and multiplayer remain pending.

## Observed full-pack failures

- Pack 5, `build/production-client-probes/pack-5-1795057885982878000`: title reached, native fresh-world setup failed on unbound `irons_spellbooks:citadel/start_pool` and `irons_spellbooks:ice_spider_den/start_pool`. Mundo remains quarantined in this pack.
- Pack 6, first trial `pack-6-1795058233046351700`: Windows file-lock failure while saving `zetta_spells-common.toml`. The unchanged retry is separate evidence, not an overwritten pass.
- Pack 6 retry, `pack-6-1795058431133341400`: repeatable missing `ResourceLocation.fromNamespaceAndPath(String,String)` called by Berezka's `LoaderCompat`. More Magic remains quarantined.

The original Berezka Iron extension 1.0.0 dynamically registers nine structure/set pairs and one Pyromancer pool resource. The original Iron 3.4.0 and 3.4.0.11 archives contain neither of the two newer start pools. The extension itself only bundles its own tower NBT, so an empty replacement pool would hide the defect and misrepresent support.

## Reviewed source changes

`BerezkaIronWorldgenCompatibility` and `arcane_horizons_berezka_worldgen.js` change six original call sites:

1. Four calls for the two newer structure/set pairs check their exact reviewed JSON schema and their required pool in the installed Iron archive. Supported entries retain their original namespace, path, filename and JSON through the original Berezka registration API. Missing entries log an explicit integration-needed warning and retain historical native worldgen. The seven other generators and Pyromancer pool registration remain direct, original calls.
2. The two `LoaderCompat.createResourceLocation` overloads use the existing native constructors. Forge 47.4.10's own `ResourceLocation` source implements its newer `fromNamespaceAndPath` and `parse` factories with these same constructor calls. Namespace/path validation is preserved; Minecraft's class and unrelated callers are unchanged.

Unknown filenames, directories, custom pool targets and malformed JSON retain original behavior. There is no catch-all suppression of registry errors. No foreign jar, structure template or saved world is modified.

Pool discovery is intentionally limited to resources bundled by the installed Iron provider. Custom datapacks or other providers that supply only these missing pools require explicit integration before Berezka's reviewed defaults can be enabled through this boundary. Their own authored resources are not removed.

## Verification

`build/berezka-worldgen/SCRIPT_CHECKS.json` verifies both original classes in both actual Forge script engines: six changed calls, 25 method analyses per engine, idempotence, unsupported-signature controls and unchanged unrelated instructions. Original archive hashes are retained.

Three native tests per family cover actual selected Iron pool availability, preservation of supported/unreviewed generator boundaries, and native resource-ID parsing/validation. Exact-source matrix, packaging and full original-inventory client trials must pass before this repair is called installed or accepted.

The final combined source `6ba4650d39647df6bf71fecef8f1fb219b46622403d817b0fb12266092044192` passed all six native families: **1,863 + 51 + 51 + 51 + 34 + 34 = 2,084 tests**. The earlier 1,862-test run is not acceptance evidence because the resource-ID repair was added while that run was in progress; its source guard correctly rejected it. Both artifacts are packaged and installed. The six full-client checks passed in 333, 414, 345, 336, 298 and 277 seconds. The first primary timeout is preserved, not accepted. Final acceptance is `build/berezka-worldgen/RELEASE_ACCEPTANCE.json`; per-pack original archive checks are under `build/shared-workstation/client-trials/5.6.217-dev/`. `COMPARED_TO_216.json` verifies only the six intended production entries changed in each adapter; unrelated product files remain identical.
