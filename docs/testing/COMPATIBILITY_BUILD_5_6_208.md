# Compatibility build 5.6.208-dev — shared Bard/Familiars bridge

The shared Arcane Horizons candidate repairs native startup with original, unmodified Bard Armor 0.5.0 on the tested Familiars 4.1.0 / FamiliarsLib 1.9 pack-2 combination. The repair is in Arcane Horizons; no patched addon jar is used in this acceptance trial.

The bridge selects the original public static registry fields when their signatures are available and otherwise selects the verified moved fields in FamiliarsLib. It returns the provider’s own sound-school resource and sound-power RegistryObject. All three Bard spell IDs use native Minecraft 1.20.1 ResourceLocation construction, covering both instance constructors and the Vicious Mockery static initializer. The native rune provider remains unchanged.

## Validation

- All six current-source native Forge/Iron fixtures passed: **2036 required tests**.
- Eleven targeted provider-selection checks passed, including old/new values, provider precedence, changed signatures, missing providers and lazy initialization.
- Seven native injection-context checks passed against the original Bard bytecode. Both modern and historical packages passed native hook and packaging checks. Neither contains copied Iron, Bard Armor or Familiars classes.
- Full isolated pack-2 startup passed in 383 seconds, including actual Familiars registry-object identity checks and forced native renderer loading.
- The exported native Bard constructors and armor initializer reach the shared bridge exactly once at each repaired call site; old direct registry reads and newer non-native resource helpers are absent from those transformed classes.
- The actual native Protego/Recolor renderer composition check passed in the same trial.

## Scope and remaining acceptance

Candidates are not installed in the six profiles. Existing saved worlds were not opened. Spell effects, combat balance, equipment behavior, old-Familiars gameplay, multiplayer and full-pack startup with this new product build on the other five profiles remain separate acceptance work. A title-screen pass is not full compatibility certification.

Both native-family artifacts remain the same product and mod ID. Shared gameplay/resources are compared separately by `tools/build_iron_addon_knowledge.py`; native constructor/signature bridges retain their family-specific implementation.

Evidence: `build\bard-shared-bridge\ACCEPTANCE.json`. Product source hash: `c880c684b97c20a2508129d533c29b3a73471fcbbe03f0c5c830cb07b7c14004`.
