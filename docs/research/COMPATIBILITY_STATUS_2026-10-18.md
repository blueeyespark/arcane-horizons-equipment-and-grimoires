# Arcane Horizons compatibility status — 2026-10-18

This status is based on direct inspection of the installed Forge 1.20.1 jars in `magic test` and `magic play test`. Optional integrations never create a hard dependency.

## Complete native/full adapters

- Iron's Spells 'n Spellbooks — registry, casting, equipment, recipes, provenance and balancing foundation.
- Spell's Atlas — public snapshot/open bridge and non-destructive ownership policy.
- Artificer's Almanac — public snapshot/open bridge and relic/source research bridge.
- Spell Codex — unlock/tier synchronization and guarded Curios login behavior.
- Ars Nouveau Spellbooks — guarded recipe import and proxy-casting bridge.
- Electroblob's Wizardry Redux — native wand/loadout bridge with optional loading guards.

## System-compatible in this build

- No More Spellbooks 1.3.0 — learned casting and installed slots are authoritative; Arcane Horizons does not impose a replacement-book requirement.
- Spell Ranks 1.5.4 — rank cores, potions, focuses, Curios and upgrade-orb progression are indexed without duplicating rank balance.
- Cursed School 1.0.16 — spells, books, armor, rings, charms, rituals, stain consequences, summons and ledger encounters are recognized and ownership-safe.
- Arcane Manifestation 1.0.1 — domains, mana clashes, barriers, weather and encounter ownership suppress competing generic systems.
- Magic NPCs 0.9.1 — datapack casters are classified as externally owned actors; their mana, cooldown and AI configuration remain authoritative.
- Ars 'n Spells 3.3.7 — unified/separate/hybrid mana, affinity, cooldowns, cross-casting, spellbook binding and scroll export remain owned by the bridge.
- Blood Magic 3.3.8-50 — public Soul Network API, LP, orb tiers, rituals, altars, sigils and equipment are ownership-safe; Tome of Blood remains the payment bridge.
- Botania 456 — public mana-item handling, pools, relics and recipes remain authoritative; Iron's Botany and Ars Botania are recognized as payment/recipe bridges.
- Occultism 1.158.0 — rituals, spirits, familiars, jobs and dimensional storage remain authoritative; Ars Ocultas retains its bridge behavior.
- Mana and Artifice 3.1.11 — public magic/progression capabilities, tiers, factions, affinities, casting resources, spell parts, constructs and raids are recognized.
- Goety 2.5.59.2 — soul energy, lichdom, focus casting, rituals, equipment and servant ownership are separated from Insight, Iron mana and generic adversary rewards.
- Goety Iron 2.2 — bridge focuses, servant upgrades and summoned Iron casters retain Goety soul-cost and actor authority.
- Goety Iron Link 1.20.1-1.0.5 — configured Iron school-power contributions to Goety focus potency are recognized and never duplicated.
- Primal Magick 4.0.11 — player knowledge, research flags, recipe research requirements, primal mana, manaweaving, rituals and research aids remain authoritative.
- Wizard's Reborn 0.3.2 — Wissen, knowledge, Arcanemicon research, spells, monograms, crystals, rituals and arcane machinery retain native ownership.
- Project MMO 1.7.43 — public level, XP and requirement APIs are recognized; Arcane Horizons never grants levels or duplicates PMMO salvage and rewards.
- PMMO Spells and Spellbooks Compat 1.0.8 — Iron spell and equipment level gates remain owned by the bridge and are not bypassed by purchases.
- Pufferfish's Skills 0.19.2 — public category, skill and unlock state is recognized without granting, refunding or resetting foreign points.
- Iron's Spells Dynamic Skill Tree 1.1.0 — installed school and magic trees remain datapack-driven and authoritative over their nodes and casting gates.
- Elemental Reactions 1.3.4 — elemental auras, mastery, resistance, reaction damage, indicators, bloom cores and elemental equipment remain authoritative.
- Spell Reaction 1.0.9 — reaction/mastery rings and its healing, teleport, damage and elemental hooks are protected from duplicate execution.
- Hex Casting 0.11.4 — the public action registry, patterns, media, iotas, per-world actions, artifacts and casting consequences remain authoritative.
- Nature's Aura 39.4 — public aura chunks and containers, world aura, drain effects, rituals, trinkets and multiblocks remain authoritative.
- Vampirism 1.10.16 — faction capabilities, blood, levels, skills, minions, rituals, equipment and world conflict retain native ownership.
- Vampire Spells Addon 0.0.9 — Vampirism-aware Iron blood/holy casting gates, costs, healing, damage and cooldown outcomes remain bridge-owned.
- Spiritual Revival 1.0.0 — spirit mana, talents, companions, equipment, bosses and encounter rewards are recognized and ownership-safe.
- Blood Magic: Greater Orbs 1.0-SNAPSHOT — long LP networks/altars, greater orb tiers and Curios health bonuses retain addon ownership without lossy conversion.
- Blood Smeltery 1.2.1 — Blood Magic/Tinkers fluid, will and processing recipes retain machinery ownership.
- Blood Works 1.0.0 — its independent blood equipment and recipes are indexed without inventing an LP bridge.
- Dagger of Bloodletting 1.11 — LP-on-hit behavior and safety checks remain addon-owned and are not rewarded twice.
- Ars Nouveau 4.12.7 — public APIs, Source, glyph casting, spellbooks, rituals, equipment, familiars and summons retain native ownership.
- Ars Elemental 0.6.8.0 — elemental glyphs, school foci, bangles, armor, prisms, turrets and undead summons are indexed and ownership-safe.
- Ars Artifice 2.0.4 — Artifice methods, spell gems, Curios, validators and enchantment recipes remain authoritative.
- Ars Additions 1.6.7 — warp tools, charms, parchments, Source devices, bulk scribing, imbuement and rituals retain addon ownership.
- Ars Controle 1.1.1 — control glyphs and warping spell-prism routing remain authoritative.
- Ars Creo 4.3.0 — moving contraption Source storage, transfer and Create display integration remain bridge-owned.
- Ars Conflux 0.1.27 — active casts, carriers, contexts, rejection, deferral, cooldowns, movement limits and native spell damage remain authoritative.
- Ars Curios 2.0.0 — redirected hand/equipment lookup and Curios slot behavior remain mixin-owned and are not reproduced.
- Weapon Awakening 1.0.0 — awakened weapons retain native Source payment, recipes, progression and effects.
- Ars Botania 1.1.2 — public Source/mana transfer interfaces, extraction restrictions and conversion ratios remain bridge-owned without double payment.
- Ars Ocultas 1.2.2 — bridge glyph recipes retain Ars ownership while rituals, spirits and progression remain Occultism-owned.
- Ender Source Jars 1.0.6 — remote channel storage and Ars Creo contraption integration remain Ender Storage-owned without local caching.
- Spell Engine 1.10.10 — spell containers, selection, cooldowns, delivery, actionbars and animation remain engine-owned.
- Spell Power 1.6.1 — public school, power, critical-strike, vulnerability, resistance and damage-curve APIs remain authoritative.
- Wizards 3.1.3 — wizard spells, books, weapon groups, armor and world sources retain Spell Engine ownership.
- Elemental Wizards RPG 3.1.1 — elemental spellbooks, classes, equipment and custom impacts remain provider-owned.
- LNE Wizards 1.2.1 — LNE spells, equipment, custom impacts and spell-created entities are indexed and ownership-safe.
- War3 Spells 0.14.11 — editable ActionCore graphs, variables, MDX effects and Iron spell execution remain authoritative.
- Paladin Spells 1.1.1 — tanking spells, taunts, defensive effects and impulse-cast state remain addon-owned.
- All The Wizard Gear 1.1.12 — late-game armor and cooldown/cast-time spellbooks retain native acquisition and scaling.
- Wizard Samurai 1.5 — hybrid spellbooks, tiered crafting and Samurai Dynasty combat behavior remain provider-owned.
- Wizard Companion 1.0.2 — allied wizard ownership, inventory, roles, aggression and spellbook casting are protected from generic rewards.
- Wizards Help 1.2.2 — wizard summons and owner-targeted support spells retain summon and targeting authority.
- Wizard Tower 1.0.2 — tower placement, resident wizards and structure loot retain world-provider ownership.
- Arcane Spell Sword 1.0.6 — Tetra blades, school rings, weapon cooldowns, configured bonuses and recipes retain addon ownership.
- Arcane Ascension 1.0.2 — classes, professions, ranks, affinities, player stages, spell XP, mana costs and passives remain authoritative.
- Iron's Spellbook Mob Attributes 1.0.0 — Attributizer-owned mob scaling is recognized without copying it to player equipment.
- Iron's EasyScroll 1.0 — the Scroll Forge recipe remains addon-owned; detection now uses the actual `irons_easyscroll_forge` mod ID.
- Iron's Recipe Additions 2.7 — alternative inks, essences, books, runes and Scroll Forge recipes retain live recipe-manager ownership.
- Iron's Restrictions 1.4.0 — manuscripts, learned rarities, research, learn/forget commands and casting gates remain authoritative.
- Iron's Spellbooks Tweaks 1.5.0 — mana, cooldown, rarity, dimension, blacklist, summon, buff and datapack unlock overrides remain authoritative.
- Iron's Spells Balancing 1.0 — rarity unlockers and per-player rarity progression cannot be bypassed by Insight purchases.
- Iron's Spells Delight 1.1.41 — arcane crops, foods, ales, feasts, cooking machinery and temporary spell effects remain bridge-owned.
- Iron's Spell's Enchantments 1.0.6 — configured attributes, Mana Mending, loot injection and villager trades remain authoritative.
- No Concentration 1.0.0 — its amulet-requirement and loot removal changes are honored rather than restored.
- Spell Combo System 1.0.5 — combo data, point attributes, chained casts, cancellation, cooldowns and editor state remain authoritative.
- Iron's Epic Spell Slingers 1.0.0 — its school, spell guns, ammunition, effects, projectiles and upgrade recipes remain provider-owned.
- Iron/Epic Fight Casting 1.0.0 — hand rendering remains bridge-owned while Iron retains spell execution.
- Iron/Epic Fight Armor Compat 1.6.2 — Geckolib bone transforms, dye masks, capes, Tailwind layers and texture caches remain client bridge-owned.
- Iron/Epic Fight Summon Arsenal 1.4.2 — summon weapon pools and combat categories remain authoritative and cannot produce generic equipment rewards.
- Epic Spells 'n Wizards 1.0.0 — spellcaster mob patches, skill-cast tracking, animation phases and derived models remain bridge-owned.
- Warspire Punchy/Iron Fix 1.2.2 — Punchy suppression during casting remains authoritative.
- Shoulder Surfing/Iron Integration 0.0.8 — normal, quick and scroll-cast camera aiming remains client bridge-owned.
- Ambidexterity 1.0.2 — offhand staff behavior is recognized without duplicating equipped bonuses.
- One Mana Bar 1.1.5 — configured Iron, Ars and Mana and Artifice resource consolidation cannot be converted a second time.
- Iron's Spells: Light Pollution 1.7.5 — spells, configuration, public FX handles, palettes and client lighting remain provider-owned.
- Iron's Spellbooks KubeJS 6.5-3.16-r3 — scripted spells, equipment, attributes, entities and casting-event mutations remain pack-script owned.
- Easy Villagers/Iron 1.0 — wizard profession data, stored merchants and automated trades remain Easy Villagers-owned.
- Wind Spellbooks 1.0.3 — Wind spells, aeromancer equipment, windmills, Aeromancers and loot remain provider-owned.
- Travel Optics 6.3.0 — its schools, bosses, boss screens, summons, advanced effects and Cataclysm/Alex's Caves encounters remain authoritative.
- Alex's Caves Spellbooks 1.2.0 — cave spells, armor, summons, biome sources and injected cave loot remain bridge-owned.
- Iotic Spellbooks 1.1.0 — Hex actions, enlightenment gates, media use and conjured Iron spellbooks retain dual-system ownership.
- Cataclysm Spellbooks 1.2.9 — boss spells, relics, armor, upgrades and entity loot remain provider-owned.
- Esoteric Spell 1.3.71 — barriers, trials, targeting state, equipment and sorcerer encounters remain authoritative.
- Twilight Spellbooks 1.2.0 — Twilight boss codices, Curios, fluids and loot injection preserve Twilight progression.
- Legendary Spellbooks 0.4.1 — Annihilation content, Legendary Monsters drops and equipment acquisition remain provider-owned.
- Universal Spell 1.0.4 — utility spells, Arcane machines, paired storage and Create processing remain authoritative.
- ISS: Magic From The East 1.1.3 — Spirit/Symmetry schools, jade worldgen, soul processing, summons and equipment remain provider-owned.
- Curse Spells 1.0.0 — curse progression, temples, bosses, equipment, loot and consequences remain authoritative.
- Sarp's Spells 0.0.2-beta — experimental spells, effects, cast data and projectiles are indexed defensively without assuming stable internals.
- Anti-Magic 1.0.0 — suppression, transformation capability, swords, Five-Leaf Grimoire and demon actors remain authoritative.
- Ashen Grimoire 0.3.1 — Occult spirit pacts, the Spirit Scriptorium, sigils and summoned spirits retain provider ownership.
- Authentic Wizardry 2.0.0 — direct inspection shows a recipe-only provider; Arcane Horizons does not invent absent casting or progression behavior.
- Even More Magic 2.986 — 90 wands, hundreds of Curios, structures, advancements and treasure remain an independent equipment ecosystem.
- More Magic 1.1.1 — Alchemy Altar, Infernal Forge, mage towers, villagers, recipes and equipment remain provider-owned.
- Osmium's Magic 1.0.5 — reinforcement, synthesis and multi-attribute Curios retain table and recipe ownership.
- Bigeater Magic 1.23.0 — food capability, satiation spells, Glutton equipment and boss rewards remain authoritative.
- Magic Guns 1.0.0 — automatic offhand casts triggered by main-hand attacks cannot be executed twice.
- Magic Treasures 1.4.0 — Treasure2 gems, jewelry, Curios and chest provenance remain treasure-provider owned.
- Pact Arcana 1.0.0 — contracts, trust, descent, sigils, pact altar, effects and cooldowns remain authoritative.
- Incantation 0.10.6 — offline voice recognition, aliases, equipped-spell gates and server casting rules remain voice-provider owned.
- Deeper and Darker: Spellbooks 1.3.1 — Warden equipment, Deep Dark provenance and sculk summons remain provider-owned.
- ADV's Spell Arts 1.0.0 — registered spells, Blood and Bone armor, projectiles, portals, area effects and provider actors remain authoritative.
- Apprentice's Codex 1.0.0 — beginner codices, workstations, equipment recipes and advancement-gated discovery retain provider ownership.
- ArcaneMag 1.1.0 — TACZ spell firearms, ammunition, reload state and attack-triggered casting cannot be executed twice.
- Arcane Mastery 1.0.0 — Electroblob apprentice, advanced and master bottleneck recipes remain authoritative and cannot be bypassed by Insight.
- Arcane Essence Plus 1.0.0 — essence storage blocks, sacks, compression recipes and block loot remain storage content rather than Insight currency.
- Ars Extensions 1.2.4 — tiered mana, regeneration, spell-power and utility Curios retain native modifiers and cross-mod recipe ownership.
- BielGG's Spells 1.5-patchwork — spells, animated equipment, corruption content and provider actors retain native execution and provenance.
- Create: Wizardry 0.4.2 — Channeler machinery, kinetic processing, mana-fluid mixing and splashing recipes remain Create-owned.
- Draconic Spells 1.6 — dragon fire and ice casts, projectiles and animated manifestations remain provider-owned.
- Relentless World 1.1.0 — global difficulty, hostile scaling and the Warding Lantern remain authoritative without stacked Arcane difficulty.
- EBWR Magic Protection 1.2.1 — its enchantment and Electroblob magic-damage mitigation are indexed without duplicate protection.
- Expanded Combat Iron Plugin 1.0.1 — school gauntlets, hand-slot tags, recipes, advancements and combat attributes retain bridge ownership.
- Acolyte 1.0.3 — faction actors, merchants, equipment and encounters retain native ownership and reward provenance.
- Alignments 1.0.8 — Origins-selected Iron school affinities, bonuses, weaknesses and reset functions remain external progression.
- Alshanex Familiars 4.1.0 — familiar ownership, storage, statues, support effects and pet progression remain provider-owned.
- As You Wish 1.3.1 — genie lamps, wishes, rarity outcomes, spirits and bosses retain native reward ownership.
- Beyond Legendary 1.2.2 — Ancient, Divine and Mythic spell rarities, blacklists and inks cannot be bypassed through Insight.
- Construct's Casting 2.2.5 — modular Tinkers spellbooks, parts, materials and modifiers retain Tinkers authority.
- Sanctified Legacy 2.2.6 — covenant progression, sacraments, blasphemies, altars and consequences remain authoritative.
- Dark Doppelganger 9.9.0 — its shadow altar, portals, mirrored encounter and summoned minions retain provider ownership.
- Demonology & Me 1.0.3 — the Codex Daemonium, sacrificial rituals, candles and demon actors remain authoritative.
- Elder Tales 1.5.1 — its spell set, manifestations, traps, buffs and summoned actors cannot execute or reward twice.
- Frieren - Singularity 1.11.7 — Zoltraak, defense entities, absorbed blocks and singularities retain native execution.
- Geomancy X Alignment 1.0.1 — Geo affinity, spell-power bonus and cross-school weaknesses remain Origins-owned.

“System-compatible” means the installed jar was inspected and Arcane Horizons has explicit ownership/conflict behavior for its major systems. It does not claim access to private live state.

Current deep-audit coverage: 155 integrations have explainable system profiles. A fresh embedded-metadata census found 297 distinct mod IDs in the broad profile; that larger number includes libraries and unrelated content and is being classified before a new final magic-provider denominator is published. Newly discovered magic-facing mods are added to the catalog as they are verified rather than silently omitted.

## Content-compatible

Installed Iron's addons and Spell Engine providers are dynamically indexed for schools, spells, books, armor, weapons, Curios, recipes and provenance. Examples include Wind Spellbooks, Travel Optics, Iron's Botany, Alex's Caves Spellbooks, Iotic Spellbooks, Cataclysm Spellbooks, Esoteric Spell, Twilight Spellbooks, Legendary Spellbooks, Universal Spell, Wizards and Elemental Wizards RPG.

## Guarded, still needing deeper adapters

- Blood Magic / Tome of Blood — ownership is complete; a read-only live LP panel remains optional polish.
- Botania / Ars Botania / Iron's Botany — ownership is complete; pool-network totals are intentionally not guessed.
- Occultism / Ars Ocultas — ownership is complete; active ritual/job state has no stable public snapshot.
- Mana and Artifice — ownership is complete; a reflection-gated live tier/faction panel remains optional polish.
- Goety / Goety Iron — ownership is complete; a version-gated read-only soul-energy panel remains optional polish.
- Primal Magick — ownership is complete; a version-gated read-only research-stage panel remains optional polish.
- Wizard's Reborn — ownership is complete; a guarded live knowledge-total panel remains optional polish.
- Dynamic Spell Skill Tree, PMMO and Pufferfish Skills — ownership and gate protection are complete; per-node/per-spell live explanations remain datapack- and bridge-defined.
- Elemental Reactions and Spell Reaction — reaction ownership is complete; live aura/reaction stacks remain internal synchronized combat state.
- Hex Casting — ownership is complete; Arcane Horizons intentionally does not execute or serialize foreign Hex stacks.
- Nature's Aura — ownership is complete; nearby world-aura totals are intentionally not sampled or cached.
- Vampirism and Vampire Spells — ownership is complete; a guarded live faction-detail panel remains optional polish.

## Known third-party blockers

- Specs: Iron's Spellbooks 1.6.10 references `LocalPlayer` during common construction and cannot start a dedicated server.
- Icy Iron Spell and Echo Spellbooks have development/dedicated-runtime initialization faults and are isolated from server GameTests.
- Duplicate jars exist in the broad profile (including Ars Extensions, Covenant of the Seven and Voice Cast versions); these must be resolved before treating that profile as a release-ready pack.
