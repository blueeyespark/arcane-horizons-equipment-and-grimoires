# Bard Armor / Familiars version-compatibility proof

## Shared product follow-up: 5.6.208-dev

The proof below has now informed a shared Arcane Horizons runtime bridge. An isolated
pack-2 launch with the **original upstream Bard Armor 0.5.0** passed startup in
383 seconds, with Familiars 4.1.0 and FamiliarsLib 1.9. Native resource/attribute
object identity and exported transformed-call-site checks passed. The repair also
covers Vicious Mockery's static spell-ID initializer, alongside the two instance
spell-ID constructors.

The candidate is not installed in the profiles. Startup is not gameplay or
multiplayer certification. See [the current build report](../testing/COMPATIBILITY_BUILD_5_6_208.md)
and [pending gameplay acceptance](../testing/BARD_FAMILIARS_GAMEPLAY_ACCEPTANCE.md).
The older locally patched addon trial below remains historical evidence only.

The upstream Bard Armor 0.5.0 trial failed during pack-2 startup: its sound school registry reference belongs to an older Familiars API. The original failure remains in the rotation ledger.

## Evidence-backed candidate

- Redirect only the three spell classes’ `AFSchoolRegistry.SOUND_RESOURCE` reads to `FSchoolRegistry.SOUND_RESOURCE` in FamiliarsLib.
- Redirect only BardArmor’s `AttributeRegistry.SOUND_SPELL_POWER` owner to FamiliarsLib’s matching registry.
- Leave `ItemRegistry.SOUND_RUNE` alone: it still exists in Familiars 4.1.0.
- Convert the three spells’ newer ResourceLocation helper calls to native Minecraft 1.20.1 constructors using the existing tested backport transformation.
- Preserve every resource and original method; only four class entries differ. ASM stack/type verification passed for all 22 classes and 127 methods.

## Native full-pack trials

- Pack 2 / Forge 47.4.28: **title_screen_confirmed**, 341 seconds. Native renderer load proof: True. Gameplay: not tested. Evidence: `build\production-client-probes\pack-2-1794585891714953700\RESULT.json`.

This is a local compatibility proof candidate, not a separate Arcane Horizons mod, a shipped runtime adapter, or a claim of full compatibility. No installed profile jars were changed. The eventual shared adapter must select the verified old or moved provider fields by API availability and preserve both paths. Do not apply this fixed new-provider mapping blindly to older Familiars versions.

The finding has already improved reusable checks: cross-addon linkage and actual Minecraft helper signatures are now inspected in addition to direct Iron dependencies. Raw descriptions and future design suggestions remain separate from observed behavior.
