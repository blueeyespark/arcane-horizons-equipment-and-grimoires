# Magic Play Test addon audit ? 5.6.192

Snapshot: 2026-10-30. Inspected all 418 top-level active jars and declared nested archives. The filenames were stable during this scan. Found 453 declared mod IDs and 182 archives with Iron dependency/API evidence, including nested libraries and our own mod. These numbers are not spell counts and do not imply all archives add spells.

## Implemented repair

The compatibility catalog now observes the actual native Iron spell registry. Unlisted registered namespaces receive guarded spell-content/casting visibility automatically; explicit integration policies keep priority. School discovery remains driven by real native school registrations/configuration, including addon schools. No guessed school remapping or private progression unlocks are injected. Added 23 explicit provider/ownership entries and 22 profiles. Equipment, books and orbs still require their native API/data paths; the fallback does not claim those private integrations.

Expanded the test runtime with Eclipse Arcana, Eldritch Arcana, Doom Arsenal, Frozen Dominion Spells, Refined Mod, Shadow Arsenal, Tensho, Mysterious Spells, selected Covenant 1.0.3 and its library. Updated the native Atlas fixture to 1.91.1 and audited its school-alternative resolver for read-only equipment previews. Our production datapack-sync census now runs at LOWEST priority after native configuration handlers. The test harness posts the real synchronization event; otherwise config-driven Eclipse spells report fallback Evocation before player login. Attribute projection regression now checks the installed native cap rather than assuming vanilla's armor maximum in an AttributeFix pack.

The successful registry observation contains 475 enabled spells across 19 namespaces, including 97 Eclipse Arcana spells in eight new schools and three Eldritch Arcana spells. NEW_ADDON_COVERAGE.json retains exact IDs, school IDs, levels and rejected spell rows. Synthetic cast-record/mastery tests verify accounting, not actual effect execution. Full-pack combat, actor ownership, multiplayer and visual acceptance remain pending.

## Local coverage queue

The attached CSV inventories every top-level Iron-related archive with mod IDs, versions, API reference counts, explicit policy disposition and SHA-256. AbstractSpell references can occur in utilities/mixins; they are not registration counts.

High-priority installed candidates beyond the expanded runtime include Acolyte, Aether Chronicles, Aether Spellbooks, Alshanex's Familiars, Arcane Mag, Ashen Grimoire, Bielgg Spells, Cataclysm Spellbooks, Iron's Chronomancy, Cursed School, Draconic Spells, Entomology, Esoteric Spell, Farmer's Spell, Geomancy Plus, Goety Iron, Grand Sigil, Immortal Spells, Legendary Spellbooks, Overlord Spells, Spirit Mediumship, Somake Spells and Universal Spell. These are present in the static census, not newly downloaded or certified gameplay-compatible.

Useful equipment/content integrations already installed include Hazen 'N Stuff Watered Down Edition, Elemental Synergies, Galosphere Spellbooks, Ice and Fire Spellbooks, Core Accessories, spell enchantments, recipe addons and scroll shelving. Their native items must retain original metadata/recipes; registry recognition is not permission to bypass acquisition, research or mana routing.

## Pack blockers and boundaries

- Both Ars Extensions 1.1.9 and 1.2.4 are active with the same top-level mod ID. Recorded for resolution; neither was silently deleted.
- Required IDs absent from metadata census: blatium, spore, aaa_particles, explorerscompass, journeymap and thirst. Exact requesting mods/version ranges are in MOD_CENSUS_SUMMARY.json. This is an ID-presence check, not a complete semantic version/dependency solver.
- Void Manifestations 7.3.0 loads client HumanoidModel during dedicated common setup. Retained startup failure log; excluded only from the dedicated regression fixture, still installed in the client pack. Existing Specs/Icy/Echo fixture exclusions remain.
- Covenant 1.0.3 is the active user-selected build; 2.2.6-hotfix was hash-verified into disabled_previous_versions. Some external integration docs target Covenant 2.2.6+, which is a separate version-specific acceptance issue.
- Two jars contain non-UTF8 metadata; inventory falls back to Windows-1252 and records warnings. No foreign jar is modified.

## Internet review ? primary project sources

Checked exact version/loader where available. All entries below were cross-checked against the local census; many requested additions are already installed and need validation rather than duplicate downloads.

| Project | Relevant content / evidence | Forge 1.20.1 disposition |
| --- | --- | --- |
| [Wind's Spellbooks](https://www.curseforge.com/minecraft/mc-mods/winds-spellbooks-irons-spells-n-spellbooks-addon) | Wind school, related spells/books/equipment | Installed 1.0.3; included native test runtime |
| [GTBC's Geomancy Plus](https://www.curseforge.com/minecraft/mc-mods/gtbcs-geomancy-plus) | Geo school, earth-themed spells and equipment; needs Mowzie's Mobs and SpellLib | Author lists Forge 1.20.1 2.0.0; installed, expanded runtime acceptance pending |
| [Hazen 'N Stuff files](https://www.curseforge.com/minecraft/mc-mods/hazen-n-stuff/files/all?page=1) | Armor, Curios and equipment | Installed Forge Watered Down Edition 1.1.2; do not attribute every newer-version feature to this backport |
| [Hazen official wiki](https://hazennstuff.wiki.gg/) | Explicitly warns Forge 1.20.1 lacks some wiki features | Version-specific item/API inspection required |
| [Elemental Synergies files](https://www.curseforge.com/minecraft/mc-mods/elemental-synergies/files/all) | Hybrid-school equipment expansion | Forge 1.20.1 Watered Down Edition 1.0.4 with/without Cataclysm variants; without-CS variant installed |
| [Somake Spells 1.0.9](https://www.curseforge.com/minecraft/mc-mods/somake-spells-irons-spells-addon/files/8867158) | Additional spells and integrations; book/orb/tooltips in changelog | Author confirms Forge 1.20.1; local fixaltar variant already installed; gameplay acceptance pending |
| [Galosphere Spellbooks](https://www.curseforge.com/minecraft/mc-mods/galosphere-spellbooks) | Spellbooks, armor, recipes and necklace | Author lists Forge 1.20.1 1.1.3; installed; not necessarily a new school provider |
| [Ars 'n Spells source](https://github.com/otectus/ars-n-spells) | Mana routing, cross-casting and progression bridge | Forge 1.20.1; installed 3.3.7. Preserve native gates/costs; documented optional Covenant integration targets 2.2.6+ |
| [Iron's Botany source](https://github.com/otectus/irons-botany) | Botany school, spellbooks, Curios and Botania mana routing | Forge 1.20.1; installed, native spell recognition tested; mixed-mana gameplay acceptance separate |
| [Magic NPCs source](https://github.com/otectus/magic-npcs) | Datapack-controlled NPC casting and school pools | Forge 1.20.1; installed. Treat NPC casts as actor-owned, never automatically player mastery evidence |
| [Iron's Restrictions release](https://modrinth.com/mod/irons-spells-n-spellbooks-restricitons/version/1.20.1-1.0.7-HOTFIX) | Native school learning gates | Forge 1.20.1 exists; local newer 1.4.0 installed. Preserve provider gates, validate exact newer API separately |
| [Discerning the Eldritch files](https://www.curseforge.com/minecraft/mc-mods/discerning-the-eldritch/files) | Newer Iron addon content | Inspected published files target NeoForge 1.21/1.21.1, not this Forge build |
| [ManaMoreMore](https://www.curseforge.com/minecraft/mc-mods/manamoremore) | School/attribute consolidation ideas | NeoForge 1.21.1 reference only, not a Forge 1.20.1 installation candidate |

No internet addon was installed solely from its description. Local exact jars, dependency constraints, native registry behavior and original progression rules remain the evidence needed for support. Full client pack startup must be checked after resolving the listed blockers.


## Older/newer runtime support policy

Current tested target: Minecraft 1.20.1, Forge 47.4.10, Iron 3.16.3. Native dynamic addon discovery avoids a per-addon allowlist. Private API adapters remain explicitly versioned: Atlas 1.88.0 and 1.91.1 use their audited read-only APIs. Unknown versions do not receive a fabricated adapter.

Gradle already accepts `-Pforge_version=...`; integration builds now also accept `-PironSpellsVersion=...` and `-PspellAtlasVersion=...` using locally supplied exact artifacts. Every matrix run needs its own fresh disposable `-PgameTestWorkDir=...`, actual completed required-test count and packaged-Mixin verification. Changing a coordinate does not establish support. No additional Forge/older Iron runtime is certified by this pass. Native effects and full mixed-pack behavior need live acceptance even after registry tests pass.

The current user-approved branch scope is Minecraft 1.20.1 on Forge 47.x, with 47.4.10 primary. Minecraft-version and loader ports (including NeoForge) are outside this pass and require separate source/build targets, migration review, native API adapters and their own tests; a wider mods.toml range cannot make a 1.20.1 Forge jar run newer/older Minecraft addons. Preserve player data and test isolated copies when expanding the matrix. No production world is used as a test fixture.

Primary development references: [Forge 1.20.1 documentation](https://docs.minecraftforge.net/en/1.20.1/gettingstarted/) and [Iron's upstream source](https://github.com/iron431/irons-spells-n-spellbooks). Consult the matching version branch, not the upstream default branch indiscriminately.


## Release regression evidence

Forge 47.4.10: all 1,803 required GameTests passed and Gradle build succeeded in the isolated final fixture. The native event path, registry/import/loadout accounting and existing whole-registry/gear/orb checks ran with the documented exclusions. Four packaged vanilla Mixin selectors and direct target calls passed; wiring, all Index unlock coverage and 48-screen book-layout structural checks passed. Actual full-pack/client/combat acceptance remains separate.

Forge 47.4.23: attempted offline matrix launch, blocked before runtime by five uncached ASM 9.9.1 artifacts. This is a development dependency/cache limitation, not evidence of addon compatibility or incompatibility. Forge 47.4.0 was rejected before runtime by the installed Spell Atlas, Tempest Almanac and Mysterious Spells metadata: each requires Forge 47.4.10+. No tests ran on that version. Older Forge branches need compatible older addon versions, not edited foreign dependency ranges. A subsequent online 47.4.23 dependency-resolution/test attempt is tracked separately. Main production coordinates remain 47.4.10.

The expanded startup also logs an Iron's Botany `gaia_guardian_2_drops` loot-modifier decoding warning (unknown `minecraft:loot_table_id` type). Server startup continues, but this foreign drop path needs separate validation; passing our spell tests does not certify it.


Final secondary result: Forge 47.4.23 successfully resolved the missing development libraries and passed all 1,803 required tests with Gradle success. Enabled namespace counts and all 100 new Eclipse/Eldritch spell ID/school/level rows exactly match primary 47.4.10. Neither result certifies the full 418-jar client pack; fixture exclusions remain explicit. Forge 47.4.0 remains blocked by the three addons' minimum versions.
