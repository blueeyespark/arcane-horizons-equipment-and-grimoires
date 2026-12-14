# Compatibility-list selection: magic / medieval fantasy

Owner request: select content from our compatibility list that fits the approved
theme, with Iron's Spells as the central magic system and Minecraft 1.20.1 fixed.
This is a curated selection from existing records, not a claim that every listed
version is compatible or a new exhaustive discovery sweep.

## Selected for 0.4.0

The final lock adds eight original archives to the 82-archive profile: six
content mods and two required libraries. Core Iron/IronsLib/Forge and our own
Gateway 13 artifact are unchanged. Exact test and installation authority remains
`VERIFICATION.json` and `INSTALLATION.json`; do not infer gameplay acceptance from
the content descriptions below.

| Selected content | Exact version | Theme / progression role |
|---|---|---|
| [Draconic Spells](https://www.curseforge.com/minecraft/mc-mods/draconicspells) | 1.6 | Dragon-themed magic; expands the central Iron spell system |
| [CodinGlitch's Sorcery](https://www.curseforge.com/minecraft/mc-mods/codinglitchs-sorcery) | 1.0.0 | Taunt support spell for tank/mage/hybrid play |
| [Iron's Spells Delight](https://www.curseforge.com/minecraft/mc-mods/isd-irons-spells-delight) | 1.1.41 | Magical food integration with the already-present Farmer's Delight |
| [L_Ender's Cataclysm](https://www.curseforge.com/minecraft/mc-mods/lendercataclysm) | 3.31 | Fantasy structures, bosses and gear to support exploration/combat progression |
| [Cataclysm: Spellbooks](https://www.curseforge.com/minecraft/mc-mods/cataclysm-spellbooks) | 1.2.9 | Connects Cataclysm content with Iron spells and spellbooks |
| [Esoteric Spells](https://www.curseforge.com/minecraft/mc-mods/es-esoteric-spells-irons-spells-addon) | 1.3.71 | Additional magical school/spells and associated content; retain this reviewed version rather than silently take an upstream update |
| Lionfish API / AzureLib | 3.0 / 3.1.20 | Required libraries for the selected boss/spellbook content; not extra progression systems |

Selected identities already occur in the shared
[Iron version matrix](../../docs/testing/IRON_ADDON_VERSION_MATRIX.md).
Their official originals are checked against cached CurseForge hashes; no foreign
patched copy is installed. Direct native symbol review against Iron 3.15.6 has
zero findings and zero class parse errors for the selected eight. That audit
does not test external APIs, shaders, AI, casting, recipe attainability in a
survival playthrough or the Grimoire's two rune-attunement paths.

## Theme fits, but held at a concrete gate

| Candidate from the records | Current gate |
|---|---|
| All the Wizard Gear 1.1.12 | Direct Iron symbols pass, but smithing needs absent Allthemodium/Vibranium/Unobtainium materials and templates. Plan obtainable material sources before including gear. |
| Alshanex's Familiars 4.1.0 | Declares Iron >=3.16.3 and FamiliarsLib >=1.8. Magic companions fit the theme; this exact version doesn't fit the current core lock. |
| Apprentice's Codex 1.0.0 | Current reference archive declares Iron >=3.16.3 and IronsLib >=2.1.0. Its restoration in another native lane does not override those floors here. |
| Artificer's Almanac 1.0.1 | Modular staffs fit; this release declares Iron >=3.16. |
| Cursed School 1.0.16 / Curse Spells 1.0.0 | Strong thematic match, but both require the 3.16 Iron family. |
| Aether Spellbooks 1.2.0 / Twilight Spellbooks 1.2.0 | Magical dimensions fit, but the selected integrations require Iron >=3.16 / >=3.16.1; Twilight also needs newer IronsLib. Review dimension/progression scope together with that runtime upgrade. |
| Ender Staves 1.3.0 / Immortal Spells 1.2.5 | Require newer Iron and additional providers. Hold this exact release combination. |
| Overlord Spells 1.5.0 | Prior direct API review records absent `ParticleHelper.SOUL_FIRE` on Iron 3.15.6. Metadata alone would have let it through. |
| Illage and Spell-age 1.1.0 | Prior API review records missing native summon-goal constructors on Iron 3.15.6. Requires exact original-input repair acceptance. |
| Elder Tales 1.5.1 | Local cached entry lacks an official download/fingerprint. Verify an original upstream archive before considering this input accepted. |

Earlier failed Legendary Spellbooks, Farmer's Spell/Respite and Wind rune
acceptance remain tracked in [the previous handoff](EVENING_UPDATE.md). None is
declared solved by this selection. Iron's Spells Delight is a different addon
from the held Farmer's Spell and Farmer's Respite inputs.

## Outside this curation focus

The compatibility list also covers ArcaneMag's gun-magazine casting, Create
Wizardry/industrial bridges, EMC economy integrations and framework-specific
combat ports. They are not selected for this medieval fantasy batch. The pack
prioritizes spellcasting, magical gear, ruins/bosses, cooking and building while
keeping earned scroll learning and end-game Grimoire progression.

## Next acceptance

Check the player client, each added spell's acquisition/casting, dragon effects,
Cataclysm structures/boss AI and spellbook rewards, magical food recipes and
Esoteric school recognition. Test any new rune with its actual registry item ID
during creation and on an existing Grimoire; startup isn't rune acceptance.
Tune boss loot and spell power against current orbs/equipment before declaring
survival balance. Preserve the latest shared March priority: Forgotten Realm
terrain and structures first, then original equipment production.
