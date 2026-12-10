# Recolor Tablet / Protego fire composition

Both addons replace `Material.sprite()` during entity fire and first-person fire rendering. Their required redirects compete for the same native operation. Previously Pack 1 kept Protego while Recolor was disabled; Pack 2 kept Recolor while Protego was disabled.

The `recolor-fire-compose` candidate changes Recolor's three fire handlers in two classes from redirects to MixinExtras result modifiers. Their first argument becomes the sprite already produced by the native operation or another mod's redirect. The unchanged fallback returns that incoming sprite directly. Recolor's selected-color branches, two entity flame layers, first-person overlay, bucket detection and 250 ms grace behavior remain. Explicit recolor selection takes precedence while present; otherwise Protego's soul-fire result is preserved. Protego's jar is unmodified.

The transformation verifies the original class and handler names, descriptors, redirect annotations and single original-material fallback before changing bytes. Only the two renderer entries change; archive integrity checks retain all other classes and resources. Whole-archive ASM verification passes for 968 classes and 3,631 methods.

Reference for result-modifier chaining: [MixinExtras official documentation](https://github.com/LlamaLad7/MixinExtras/wiki/ModifyExpressionValue). Documentation establishes the mechanism, not acceptance of this particular patch.

The first Pack 1 candidate probe reached its title screen in 396 seconds. It demonstrated third-person composition but did not load the lazy first-person renderer, so it does not satisfy restoration acceptance. The probe-only observer now requests actual first-person and entity renderer loading on the render thread before recording success. It never enters a saved world.

`VerifyFireComposition` follows calls and method handles from actual exported native render methods. It requires both original Protego paths, all three Recolor modifiers, valid sprite signatures, and exact incoming-sprite fallbacks. The installer additionally requires successful full-pack startup, matching complete archive hashes, matching verifier and exported renderer hashes, and the lazy-class-load confirmation from the same probe.

Evidence is recorded in `build/addon-backports/FIRE_COMPOSITION_ACCEPTANCE.json`. Visual checks in an actual disposable game world and multiplayer remain separate from linkage/composition checks. Until installation is recorded in profile manifests and the restoration ledger, this is a workspace candidate.

November 12 installation: both strict probes passed. Pack 1 reached its confirmed menu in 405 seconds; Pack 2 in 423 seconds. Both explicitly loaded the lazy first-person renderer before confirmation and passed native fire and knockback composition checks. Exact tested files are now installed with prior jars and manifests preserved in each profile's `arcane-horizons-pack-backups/addon-restoration-2026-11-11/` directory. Recolor was restored in Pack 1; Protego was restored in Pack 2, whose original Recolor jar was replaced with the same verified candidate. The restoration ledger now records 51/77 copies restored and 26 pending. Packs 3–6 and the Grimoire product jars were unchanged by this batch. These remain local addon-jar repairs, not a claim that installing Arcane Horizons alone patches upstream jars.

## Tester checks after installation

- Compare normal burning and Protego flame in first-person and third-person views.
- Select a recolor and verify both entity flame layers and the first-person overlay use it; clear the selection and check that the underlying fire style returns after the existing grace interval.
- Enter and leave a Protego flame area with no recolor selected; check that its soul-fire style remains.
- Exercise ordinary Iron fire spells and unrelated entity renders, checking for new rendering exceptions.
- Repeat with a second player in a disposable multiplayer world. Linkage acceptance alone does not establish synchronized visuals.
