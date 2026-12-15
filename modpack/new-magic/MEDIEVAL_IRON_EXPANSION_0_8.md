# Iron-first medieval expansion — 0.8.0

The owner requested more Iron Spells and medieval content. Minecraft stays on
1.20.1; Forge 47.4.28, Iron 3.16.4, IronsLib 2.4.0 and Gateway 15 stay unchanged.
The 212-archive repaired baseline is preserved, with 15 additive original jars.
The target pack is **New Magic Mod Pack**, not the reference packs or SMP edit.

## Added candidates

| Role | Project | Why it fits |
|---|---|---|
| Iron addon | [Alshanex's Familiars](https://www.curseforge.com/minecraft/mc-mods/alshanexs-familiars) | Tameable magical companions and associated spells |
| Iron addon | [Somake Spells](https://www.curseforge.com/minecraft/mc-mods/somake-spells-irons-spells-addon) | More fantasy spells and equipment, with existing Cataclysm integration |
| Iron addon | [Magic from the East](https://modrinth.com/mod/magic-from-the-east) | Ancient Asian/Middle Eastern inspired schools and magic |
| Iron addon | [Deeper and Darker Spellbooks](https://modrinth.com/mod/deeper-and-darker-spellbooks) | Warden-themed spellcasting, gear and structures |
| Iron addon | [Galosphere Spellbooks](https://modrinth.com/mod/galosphere-spellbooks) | Cave-themed spellbooks, magical equipment and recipes |
| Fantasy encounters | [Born in Chaos](https://www.curseforge.com/minecraft/mc-mods/born-in-chaos) | Undead, spirits and fantasy monsters; supplies ingredients referenced by Somake recipes |
| Medieval | [Medieval Buildings](https://modrinth.com/mod/medieval-buildings) | Overworld buildings, settlements, exploration and treasure |
| Medieval | [Medieval Buildings Nether Edition](https://modrinth.com/mod/medieval-buildings-nether-edition) | Nether structures |
| Medieval | [Medieval Buildings End Edition](https://modrinth.com/mod/medieval-buildings-end-edition) | End structures |
| Medieval | [Epic Knights](https://modrinth.com/mod/epic-knights-shields-armor-and-weapons) | Armor, shields, heraldry and historical melee equipment |
| Medieval | [Medieval Paintings](https://modrinth.com/mod/medieval-paintings) | Themed decorations |
| Medieval | [The Lost Castle](https://modrinth.com/mod/the-lost-castle) | Rare illager-held castle and exploration loot |
| Required partner | FamiliarsLib | Alshanex support library |
| Required partner | Deeper and Darker | Warden exploration content required by its spellbook addon |
| Required partner | Galosphere | Fantasy cave content required by its spellbook addon |

Born in Chaos also contains `born_in_chaos_v1:pumpkinhandgun` (Pumpkin Pistol).
This pack adds that exact ID to Arcane Horizons' existing native medieval server
rule alongside the four Cataclysm items. The known pack-authored default is backed
up and updated; provider jars/configs are intact. `/arcane-medieval off` restores
all configured equipment and `/arcane-medieval on` reapplies the rule. Existing
world server settings and custom defaults are preserved; a world that already
has a custom blocked list must include that ID in our mod's own server config.
The selected profile had no existing world copy of our server-rule config at
review, so it will initialize from the updated pack default.

Exact versions, download URLs and hashes belong to the current lock. Alshanex
4.1.0 and Somake 1.0.9 are checksum-verified original reference inputs; they are
deliberately pinned builds, not claims of being the newest CurseForge releases.
The old Alshanex Modrinth build was rejected for missing APIs and Recolor's minimum
version requirement. Modrinth dependency metadata omitted Galosphere, so its
mandatory partner was added explicitly after reading Forge metadata.
Galosphere is pinned to 1.5.1: 1.5.2 shipped a recipe for an unregistered block
comparator, while 1.3.2/1.4.1 lack the Palladium required by the spellbook recipes.
The selected 1.5.1 archive has Palladium and no comparator recipe.
Born in Chaos supplies the four missing
ingredients referenced by the tested Somake input. These choices are checked
again in the production recipe log rather than inferred from metadata alone.

## Held / future work

- Atlas Additions 1.3 and Wizard Samurai 1.5 reference Iron's absent
  `SimpleAttributeCurio`. Neither is installed. Osmium's existing adapter is scoped
  to Osmium and is not assumed to cover these different constructor/inheritance
  contracts. Their own guarded native integration is future work.
- Arcanist's Equipage 1.0.2 has four recipes using unregistered old
  `elementus_arcane` item IDs. It is held instead of installing broken crafting
  paths; an original updated release or an authored native data repair is needed.
- Modern gun integrations (IronsArms, ArcaneMag and Spell Trigger), Create-based
  integrations, industrial machinery and modern artillery are outside this batch.
- Voice recognition, alternate casting systems and additional learning/skill-tree
  overhauls need separate design review instead of changing progression here.
- Discovery leads include more school/content addons and themed building sets;
  presence in search results is not installation or compatibility acceptance.
- All-addon casting, familiar behavior, Epic Fight equipment behavior, structure
  density, loot/progression balance and multiplayer remain player-test work.
- Worldgen additions appear in newly explored chunks; existing player worlds and
  generated terrain are preserved. No chunk regeneration is performed.
- Existing Wind rune attunement issue and third-ring integration tasks stay open.
- Somake's safe unique-info redirects take precedence over two optional Tensura
  charge-tooltip redirects. The client continues loading, but the combined charge
  display needs a cooperative native adapter and actual casting validation. Keep
  this integration in Started, not fully accepted gameplay compatibility.

## Evidence

`MEDIEVAL_IRON_CANDIDATES_0_8.json` records staged and held selections.
`MEDIEVAL_IRON_SYMBOLS_0_8.json` records the direct Iron API review of all 15 new
inputs. Zero findings there only establishes that limited static check.
`VERIFICATION.json` and `INSTALLATION.json` record the actual final acceptance
and delivery. The 0.7 lock and receipts are preserved in `history`.

Thaumic's original nonfatal resource metadata warning remains: use **Proceed to
main menu**. The large Iron catalogue takes several minutes to index in JEI after
entering a world. These are retained issues, not new dependency-loading failures.
The accepted 227-jar run took about seven minutes in JEI. A thread sample showed
Somake weapon-balance lookup participating in Artificer's Almanac salvage recipe
refresh. That interaction is a concrete performance follow-up.
Pre-existing optional-integration recipe gaps are tracked separately in
`RECIPE_INTEGRATION_FOLLOWUP_0_8.md`; this expansion introduces no new recipe
diagnostics in its accepted production test.
