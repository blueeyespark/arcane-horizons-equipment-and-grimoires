# Historical Master Armor / Pinnacle equipment attempts

**Owner:** blueeyespark · **Recorded:** January 1–2, 2027 · **Status:** archived / partially scrapped, not a new implementation mandate.

The owner supplied the original armor reference sheets and SEC 3.2.0 to document that we previously attempted school-themed master armor, companion equipment, and manuscript trials. Some ideas were scrapped. Which individual designs were rejected or intended for reuse was not specified: preserve all evidence, do not revive any of it automatically. The historical artifacts call the equipment **Pinnacle** equipment; "Master Armor" is the owner's recollection/topic, not evidence of a separate universally named Master Armor set. Keep this distinction in future discussions.

## Original visual references

These are the original supplied images, not production-ready textures or claims about final rendered armor. The sheet captions say 64×64, but the actual JAR textures have their own dimensions. The nine original schools plus two optional schools were the historical design scope, not the full current addon roster.

- [Complete equipment concepts](complete-school-equipment-concepts.webp) — robes/armored silhouettes and coordinated helmets, chestplates, leggings, boots, staffs, swords, books, and relics/orbs.
- [Eleven school armor turnarounds](eleven-school-armor-turnarounds.webp) — school-themed front/back/side views and armor-piece texture ideas.
- [Texture study A](eleven-school-armor-texture-study-a.webp) and [texture study B](eleven-school-armor-texture-study-b.webp) — variations of the plated mage design.
- [Manuscript Trials and Keepers](manuscript-trials-and-keepers.webp) — 11 school bosses and historical three-wave trial proposal.

| School | Historical SEC registry prefix (under `school_equipment_complements`) | Visual concepts (not final) |
|---|---|---|
| Blood | necromantic_wrath | Crimson/black armor, skull motifs, blood-red glow |
| Ender | dimensional_shift | Void purple, portal geometry, dark plate |
| Evocation | hollow_voice | Spectral/arcane accents; purple in the labelled armor boards |
| Fire | burning_soul | Blackened plate, molten orange-red highlights |
| Holy | gods_judgement | White and gold, radiant motifs |
| Nature | gaias_call | Green, bark/leaf shapes, antlers or plant ornament |
| Eldritch | they_look_back | Deep violet, eyes and tendrils; forbidden theme |
| Lightning | raging_maelstrom | Storm imagery; blue electrical or gold-on-black variations |
| Ice | frozen_eclipse | Frosted blue and silver crystalline plate |
| Aqua (optional) | oceans_depths | Ocean teal/cyan, blue-gold accents |
| Wind (optional) | eye_of_the_storm | Pale green/silver, airy featherlike ornament |

## Verified historical binary evidence

- Supplied archive: **SEC-3.2.0.jar**, 2,670,075 bytes, SHA-256 `da7f117c4fdbcb9924d738e6c72d7acc786ca878de01cd99e4a964d16c91b31f`. ZIP CRC validation passed for all 600 entries. Original remains in the owner's supplied file library; the binary is not duplicated here.
- Metadata: School Equipment Complements 3.2.0, mod ID `school_equipment_complements`, author blueeyespark, MIT, Forge 47 / Minecraft 1.20.1; Iron dependency 1.20.1-3.15.6+, Curios required; wind_spellbooks and traveloptics declared optional (also Botarium optional).
- All eleven registry prefixes above have four armor pieces and a staff, blade, spellbook and relic: **44 armor item textures/models and recipes, plus 44 companion gear item textures/models and recipes**. Confirmed eight item-model, texture and recipe paths per prefix. There are also 11 Pinnacle worn-armor textures, 11 matching geometry JSONs, and 22 layer textures (two layers per school), in addition to Eldritch Seer artwork.
- Examples: `assets/school_equipment_complements/geo/pinnacle/burning_soul.geo.json`, `textures/models/armor/pinnacle/burning_soul.png` (96×96), `textures/item/pinnacle/burning_soul_helmet.png` (32×32), `models/item/burning_soul_helmet.json`, `data/school_equipment_complements/recipes/burning_soul_helmet.json`. The Fire helmet recipe used a school catalyst, netherite helmet and amethyst shard in a smithing transform; the Fire staff used a school catalyst, amethyst shard and blaze rod. These are historical recipe examples, not an approved current progression.
- Compiled classes: `registry.ModItems`, `item.PinnacleArmorItem`, `item.PinnacleArmorMaterial`, `client.PinnacleArmorModel`, `item.PinnacleEquipmentProfile`, `item.PinnacleBladeItem`, `item.PinnacleStaffItem`, `item.PinnacleSpellBookItem`, `item.PinnacleRelicItem`, `item.PinnacleCatalystItem`, `item.PinnacleManuscriptItem`, `progression.PinnacleEquipmentEvents`, `progression.PinnacleTrials`, `progression.MasteryData`, `item.ArcaneMasteryTomeItem`, `spell.PinnacleSpell`, `entity.TrialboundEntity`, `client.TrialboundRenderer` (all under `com.blueeyespark.schoolequipment`). Eleven school-specific Trialbound entity textures and eleven localized initiate and keeper variants are present.
- The language file says Pinnacle equipment requires its completed Pinnacle Trial, names the Fire crown Burning Soul Crown, uses **Army of Darkness Crown** for the legacy `necromantic_wrath` prefix, and contains a Pinnacle Master advancement and Arcane Mastery Tome. No separate master-named helmet/chestplate/leggings/boots asset was found. Do not confuse Eldritch Seer (separate set) with the eleven Pinnacle sets.
- This is static package inspection only; no client launch or combat test, no assertion that old mechanics, models, recipes, optional providers, or trial balance worked correctly. It does prove that the effort went beyond drawings.

## Historical Manuscript Trials proposal

The supplied presentation depicted three waves: Trialbound Initiates (multiple enemies, health 30–45, damage 6–10, basic spells and ranged attacks); Trialbound Acolytes (health 60–85, damage 10–16, stronger magic, teleportation and area attacks); Manuscript Keeper (health 127–165, damage 20–28, cataclysmic magic, summons, phase shifts and reality rupture). Eleven school-specific Keepers were pictured, along with manuscripts, relics and artifacts as rewards. These are **concept-sheet values**, not verified in-game statistics or a commitment to reimplement the encounter. The old archive contains trial classes and assets, but the exact relationship to this sheet has not been runtime-tested.

## Reuse gates

- Keep active Grand Convergence/addon rune work unchanged. Do not resurrect the Forgotten Realm or require old trial progression for current gear.
- If the owner later chooses to revisit armor, identify which concepts are approved, compare with the latest experimental mod and actual installed providers, avoid duplicates, and preserve stable IDs and save compatibility.
- Use the established school compatibility policy: all applicable verified Iron spell-school providers, including new addons, need equivalent support; the historical 11-school set is not full coverage for the New Magic Modpack. Never modify other mods or bypass native learning restrictions.
- Audit actual geometry, UVs, textures, item icons, armor transforms, balance, optional dependency behavior and multiplayer/save behavior before promoting any historical work. Do not copy entire concept sheets into runtime assets.

## Reference provenance

Eight images supplied; five unique bytesets archived, three exact duplicates omitted. Original file names use the capture timestamp (January 2); the archived filenames are descriptive. SHA-256 recorded as received.

| Original basename (timestamp) | Archived file | SHA-256 | Exact duplicate timestamp |
|---|---|---|---|
| image(20270102-050325).webp | [complete-school-equipment-concepts.webp](complete-school-equipment-concepts.webp) | `07eafcf523fc30e9f7443e457fe7365e9aae700e97394a23c123b3b4ca1f4cd6` | image(20270102-050408).webp |
| image(20270102-050347).webp | [eleven-school-armor-turnarounds.webp](eleven-school-armor-turnarounds.webp) | `210b6006e79987cf72d506e694684a0d346aa717622b910e092a51c1ea9ed581` | image(20270102-050416).webp |
| image(20270102-050357).webp | [eleven-school-armor-texture-study-a.webp](eleven-school-armor-texture-study-a.webp) | `bd4b0a9283d3c3b868212c0b2cdbfd963aee7a66bf46f55d8255419966bd3e21` | image(20270102-050433).webp |
| image(20270102-050427).webp | [eleven-school-armor-texture-study-b.webp](eleven-school-armor-texture-study-b.webp) | `a476436f657bdb9ca04c1a549d1cc79ebfdd49302dee41919a9c2853bf537536` | — |
| image(20270102-050442).webp | [manuscript-trials-and-keepers.webp](manuscript-trials-and-keepers.webp) | `bf0494c88398d2a903263065763b594d0673f7bb5e2e90065f9cf829ebaf31f3` | — |
