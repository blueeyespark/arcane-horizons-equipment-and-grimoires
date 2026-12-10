# Shared composition repair migration

November 24, 2026. Compatibility implementations belong to Arcane Horizons. Original addon archives are copied whole during restoration; this workflow generates no patched addon jar.

| Original variant | Own runtime repair | Copies covered |
| --- | --- | ---: |
| CGM Unofficial 1.4.20 | Preserve its original plugin/config/refmap. With the reviewed Mine and Slash knockback hook, adapt the original handler into a strength argument modifier and preserve damage-source capture. Without that companion, leave CGM unchanged. | 6 |
| Legendary Spellbooks 0.1.1 | Redirect the two moved native monster class references only when both Collapsed Kingdom native classes exist and both older Abandoned Crypt classes are absent. | 1 |
| Recolor Tablet 1.3.7 | Compose the three original fire-sprite policies with the preceding expression result; retain another renderer's fallback sprite. | 2 |

`SharedAddonBootstrap` belongs to our mixin configuration; it neither replaces another mod's plugin nor initializes optional gameplay classes. It inspects Forge's discovered mod files before mixin preparation. The Mine and Slash companion class must match its reviewed SHA-256. Unknown companion layouts retain the original gun behavior and log an integration warning. The flag indirection supports both coremods 5.0.1's historical property behavior and 5.2.4's accessor.

`arcane_horizons_remaining_addons.js` is registered by our own coremod manifest. Reviewed class structures include annotations, fields, methods, instructions and frame contents. The original and compressed-frame shapes are checked before changing the supplied node. Frame expansion uses the exact reviewed frame kinds because Nashorn exposes `getType()` ahead of FrameNode's same-named field. Unknown structures stay unchanged.

`tools/check_shared_composition_addons.py` verifies eight exact original classes against historical repaired output in both actual Forge engines. It checks expanded and ModLauncher-style compressed frames, bytecode analysis, repeated application, unsupported structures, unrelated targets and standalone policies. CGM's historical cooperative class is normalized back to its original class identity solely as an extracted comparison fixture; no class is added to the original jar or bundled in our product.

Evidence lives under `build/shared-composition-addons/`. `SCRIPT_CHECKS.json` records original archive identities, extracted class hashes, both engines and the verifier hashes. `RELEASE_SCOPE.json` must preserve all earlier own compiled classes and book resources. `ACCEPTANCE.json` records whether the guarded original restoration actually ran. Do not infer installation from passing script checks. Native fixture, whole-pack client and gameplay acceptance remain separate; no Minecraft client is opened by this workflow.

AntiMagic's embedded Icarus model isolation and Magic Test's separate Geomancy test-loot edit remain separate work. Do not copy those foreign classes into our jar to hide the remaining delivery gap.

**Installed November 24:** 5.6.221-dev is installed in all eight profiles. The guarded restoration replaced all nine covered addon copies with exact preserved originals, with backups and updated inventories. Both native packages preserve all 967 preceding compiled production classes and all 153 assets/data files byte-for-byte. All six exact-source native lanes passed 2,084 tests, plus 51 Yay core tests. Installed parity has 1,134 shared non-test files and zero unexpected differences. `BOOTSTRAP_INPUTS.json` separately pins the real companion inputs; it correctly records no Mine and Slash in pack 6, which therefore retains standalone CGM. No current full-pack client or gameplay pass is claimed.
