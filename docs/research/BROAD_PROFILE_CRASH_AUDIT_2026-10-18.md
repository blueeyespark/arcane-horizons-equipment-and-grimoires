# Broad profile crash audit — 2026-10-18 11:12:10

Arcane Horizons is not named as a suspected mod and does not appear in the failing dependency checks. Forge aborts during mod loading before normal initialization.

## Blocking dependency mismatches

- Arcane Model Bridge 1.0.1 requires Entity Model Features `>=3.2.4,<3.3.0`; installed EMF is 3.3.12.
- Epic Dungeons 'n Combat requires Combat Evolution 2.3+; Forge reports it as unavailable to that dependency check.
- TerraCurio's embedded Confluence Magic Lib and ParticleStorm require Forge 47.4.20+; the pack uses Forge 47.4.10.
- TerraCurio and Confluence Magic Lib require PortLib 1.2.9+; PortLib is absent.
- Iron's Anvil on Demand pins Iron's Spells 3.15.6 and JEI 15.62.0.219; installed versions are Iron's Spells 3.16.3 and the REI compatibility stub reporting JEI 15.9999.
- Warspire's casting fix requires Punchy 1.0.7+; Punchy is absent.
- EMF Compat: Iron's Spells requires EMF Compat Core 2.0.0+; the core is absent.
- Boss Locator targets Cataclysm 3.09; installed Cataclysm is 3.31.
- Shoulder Surfing/Iron requires Shoulder Surfing `>=4.14.3,<5.0.0`; installed version is 5.2.0.
- Wizard Terra Curios requires Confluence 0.1.13 or below; Confluence is absent.

## Arcane Horizons policy

Arcane Horizons keeps all integrations optional and class-reference-free. It cannot safely override another mod's mandatory dependency ranges. The Compatibility Observatory may explain these conflicts once the game can load, but the third-party version/dependency set must first be made internally consistent.
