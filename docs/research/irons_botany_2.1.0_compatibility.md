# Iron's Botany 2.1.0 compatibility audit

Audit date: 2026-10-15  
Target profile: `magic test`  
No third-party files were downloaded or installed during this audit.

## Verdict

**Do not replace 2.0.1 with 2.1.0 in the profile as it currently stands.** Iron's Botany 2.1.0 is the correct Minecraft/loader line (Minecraft 1.20.1, Forge), and the installed content dependencies meet its published ranges, but the profile has two blockers:

1. The profile runs Forge **47.4.10**. The current project documentation for the 2.1 generation lists **Forge 47.4.16+** as its runtime baseline. CurseForge's description only says Forge 47.x, so the conservative safe decision is to follow the stricter upstream requirement.
2. Iron's Botany 2.1.0 newly requires **Lodestone** for its VFX. No Lodestone jar is installed in this profile. The official 2.1.0 changelog explicitly says Lodestone is now required.

Therefore the update is **compatible after prerequisites are addressed**, not a safe drop-in update today. Upgrade Forge to at least 47.4.16 and install the Forge 1.20.1 Lodestone dependency selected by CurseForge before changing Botany. The current public Lodestone Forge release for 1.20.1 is `lodestone-1.20.1-1.6.4.1.jar`; verify the relation offered by the launcher at installation time.

## Exact local profile

| Component | Installed | 2.1.0 expectation | Result |
|---|---:|---:|---|
| Minecraft | 1.20.1 | 1.20.1 | Pass |
| Forge | 47.4.10 | 47.4.16+ conservative baseline | **Fail / upgrade first** |
| Iron's Botany | 2.0.1 | 2.1.0 candidate | Current version |
| Botania | 1.20.1-456-FORGE | 1.20.1-450+ | Pass |
| Iron's Spells | 1.20.1-3.16.3 | 1.20.1-3.16+ | Pass |
| Curios | 5.14.1+1.20.1 | 5.14.0+ (current project docs also cite 5.14.1+) | Pass |
| Patchouli | 1.20.1-85-FORGE | 1.20.1-84+; optional in Botany metadata | Pass |
| Lodestone | **not installed** | newly required by 2.1.0 | **Fail / install first** |
| Iron's Lib | 1.20.1-2.2.0 | required by Iron's Spells, not directly listed by Botany | Pass |

The local 2.0.1 `META-INF/mods.toml` declares JavaFML/Forge `[47,)`, Minecraft `[1.20.1,1.21)`, Botania `[1.20.1-450,)`, Iron's Spells `[1.20.1-3.16,)`, Curios `[5.14.0,)`, optional Patchouli `[1.20.1-84,)`, and optional Ars 'n Spells `[1.8.0,)`. The installed profile satisfies every one of those 2.0.1 declarations.

## 2.1.0 migration risks

- **Network protocol 2:** clients and servers must use exactly matching Iron's Botany versions. A mixed 2.0.1/2.1.0 LAN or dedicated-server session is unsupported.
- **New hard dependency:** missing Lodestone can prevent startup rather than merely disabling particles.
- **Forge baseline ambiguity:** CurseForge says Forge 47.x, while the current upstream/project material names 47.4.16+. Treat 47.4.16 as the safe minimum until the downloaded jar's `mods.toml` proves a looser range.
- **World/player-data migration:** 2.1.0 fixes legacy item migration and player-clone persistence. Back up the world and player data before first launch; do not downgrade after loading upgraded items/data without restoring that backup.
- **Item NBT behavior changed:** Elementium Scroll upgrades preserve names, rune enhancements, and addon data; spellbook upgrade recipes reject filled books. Test customized books/scrolls on a copied world.
- **Casting payment was substantially rewritten:** mana mirrors, hybrid routing, dual-resource payments, rollback, and Ars 'n Spells coexistence changed. Re-test all mana modes and any KubeJS/datapack overrides.
- **Gaia trials now use all registered schools:** this is favorable for Arcane Horizons' large school catalog, but encounter balance may change sharply in this modpack.
- **VFX/performance behavior changed:** new FULL/REDUCED/MINIMAL quality controls and Lodestone effects can change client cost. Start at REDUCED for the first compatibility test.

## Safe update procedure

1. Back up the world, `playerdata`, server configs, and customized datapacks.
2. Upgrade the instance from Forge 47.4.10 to Forge 47.4.16 or a newer compatible Forge 47.x build.
3. Install the launcher-resolved Forge 1.20.1 Lodestone dependency (the current public release is 1.6.4.1).
4. Ensure both client and server use the same Botany 2.1.0 jar.
5. Replace only `ironsbotany-2.0.1.jar`; never leave both Botany versions installed.
6. Test a copied world: login/death/End return, old spellbooks, named/rune-upgraded Elementium Scrolls, each mana routing mode, Gaia trial, and Arcane Horizons discovery/indexing.
7. Inspect `latest.log` for missing dependency, registry, mixin, packet/protocol, and datapack errors before promoting the update to the main save.

## Arcane Horizons compatibility implications

Botany 2.1.0 should remain an optional provider, not a hard dependency. Its registered school, spells, books, scrolls, equipment, curios, blocks, orbs, and structure loot can continue entering the Arcane Horizons Index through registry discovery. Our integration must not duplicate Botany mana payment, Gaia trial ownership, or its player progression. The most important post-update checks are:

- correctly index all registered Botany scroll levels and both spellbooks;
- preserve foreign NBT when recording provenance or moving items through our loadout UI;
- never independently deduct Insight or mana for a Botany-funded cast;
- recognize Botany discovery/player cloning as externally authoritative;
- expose mana-mode and provider health diagnostically without modifying Botany configuration;
- treat Gaia-trial entities/events as foreign encounters so Field Research does not duplicate their rewards.

## Authoritative sources

- [CurseForge: Iron's Botany project and requirements](https://www.curseforge.com/minecraft/mc-mods/irons-botany)
- [CurseForge: Iron's Botany 2.1.0 file and changelog](https://www.curseforge.com/minecraft/mc-mods/irons-botany/files/8834047)
- [GitHub: official Iron's Botany repository](https://github.com/otectus/irons-botany)
- [GitHub: official changelog](https://github.com/otectus/irons-botany/blob/main/CHANGELOG.md)
- [CurseForge: Lodestone Forge 1.20.1 releases](https://www.curseforge.com/minecraft/mc-mods/lodestone/files/all)

