# New Magic Mod Pack - Reference addons 0.6.0

Minecraft 1.20.1 / Forge 47.4.10. A medieval fantasy adventure built around
Iron's Spells 'n Spellbooks, with Arcane Horizons Equipment & Grimoires.
This is the first development foundation, not the finished official modpack.

## Starting your world

Launch this profile and create a fresh Survival world. Start with ordinary
shelter, food and exploration. Find or craft Iron's early spell gear, collect
scrolls, explore ruins, and grow your spell collection. Grimoire creation is an
end-game goal; this pack does not give you every spell or a finished book.

The foundation includes extra Iron spells and Wind,
YUNG's dungeons and landmarks, Towns and Towers, guarded villages, Biomes
O' Plenty, Mowzie encounters, magical artifacts, farming/cooking, medieval
furniture and roofs/bridges, small ships, waystones and backpacks.
JEI shows recipes; Jade identifies blocks; Xaero provides mapping.

## Starting controls

- R: Iron spell casting; use Iron's spell selection controls as shown in Controls.
- H: Master Grimoire catalog.
- J: Arcane Storage and Workshop.
- G: absorb the held compatible spellbook/scroll into your Grimoire.
- Mouse Button 5 / 4: next / previous Grimoire school.

These book actions require the relevant book/progression. Existing custom
bindings are preserved on local installation. Change bindings through Controls;
Controlling/Searchables help inspect conflicts. Players without side mouse
buttons should bind next and previous separately to convenient keyboard keys.

## Development boundaries

The common mod set is checked on an isolated Forge server, including Overworld
and Forgotten Realm chunk generation, saving and shutdown. Graphical client
rendering, combat balance, long sessions, live multiplayer and every addon rune
still need playtesting. The Wind rune acceptance work remains tracked separately.

Farmer's Spell is held for repair because its lava_chicken recipe references an
absent item. Farmer's Delight itself is included. Magic from the East / Tempest
Almanac versions needing a newer Iron runtime are queued for a later tested
upgrade. Large second magic systems and industrial automation are not in this
first foundation; Iron remains the primary magic/progression system.

Next priorities: real survival playtest, controls/readability, exploration and
loot pacing, an authored quest/research journey, more verified Iron integrations,
Forgotten Realm settlement/trials and original end-game equipment. Shaders and
extra dimensions are later curation decisions, not required for this first boot.

The local .mrpack export targets launchers supporting the Modrinth pack format;
it is not a CurseForge import ZIP or a public release. The CurseForge profile
named 'new magic mod pack' is installed directly for the owner's current use.
See GitHub's modpack/new-magic folder and the active foundation PR for exact
versions, hashes, test results and the shared roadmap.

## Evening expansion

The next batch adds Simply Swords, Iron's Spells Enchantments, Spell Actionbar,
more YUNG's structures/bridges, nature/explorer compasses, Brewin' and Chewin',
Decorative Blocks, Macaw's doors/windows/fences, Amendments, Enchantment
Descriptions and Traveler's Titles, with their required libraries. The core runtime and installed foundation are preserved (the launcher uses the
verified official CurseForge Searchables build). New structures are found in
newly generated areas; existing worlds are not reset or repainted.

Legendary Spellbooks 0.4.1 and Farmer's Respite 2.1.2 are held after runtime
failures in this selection. Their original archives were not patched. The
working batch is recorded in GitHub's EVENING_UPDATE.md and current lock.

## More Iron magic

This build adds Paladin Spells, Elegant Spells, Acolyte and Eldritch Arcana.
Keep collecting scrolls and earning your Grimoire progression. Addon presence
does not mean every rune attunement or spell interaction has passed playtesting.
Report a spell/rune issue with its item ID and addon version.

## Fantasy content batch

Draconic Spells, CodinGlitch's Sorcery and Iron's Spells Delight add more magic
and support options. Cataclysm and its Spellbooks addon add exploration/combat
content linked to Iron; Esoteric Spells adds another magical school. New
structures appear in newly generated areas. These spells, bosses, magical food
and school/rune routes still need survival and multiplayer playtesting.

## Iron-first school expansion

This build adds Eclipse Arcana, Order Quarter Spell, Universal Spell, Hyper
'N Hiei's Shenanigans, Pact Arcana and Ice and Fire: Spellbooks. The dragon
content provider and Citadel supply the required items for these integrations.
Iron remains the central magic system. Collect scrolls and earn school access;
new addon presence is not a free learned spell or confirmed rune unlock.

Frozen Dominion 1.0.4 is held because its animation references do not match the
current Iron runtime. Its original jar is kept in the profile backup. Existing
worlds containing its items/spells need a deliberate restore/migration decision;
this update does not test save migration or rewrite player worlds.

## More reference-pack magic

This build adds Spirit Mediumship, Ward Rings, Apex Arcana, Arcane Spell Sword,
Elemental Reactions, Hazen N' Stuff's original watered-down edition, Magic Team,
Magic NPCs, Majo enchantments, Mine and Spells, Naruto Jutsu, ScrollShelf,
Seven Deadly Sins and Summon Guard. Arcane Essence Plus and three support
libraries complete the selected roster. Iron stays the main magic system;
Grimoire scroll learning, rune access and survival balance still need playtesting.

## Optional medieval weapon rule

Arcane Horizons now contains the rule that disables Cataclysm's laser Gatling,
two assault shoulder weapons and meat shredder. This pack enables it for new
worlds. Other mods' jars/configs are untouched and saved weapons are preserved.
An operator can use `/arcane-medieval status`, `/arcane-medieval on` or
`/arcane-medieval off`. Turning it off restores normal use and acquisition.
Reopen crafting screens after changing it. The server's setting controls clients.

The own configuration is `school_equipment_complements-medieval-server.toml`
inside the world's `serverconfig` folder. Its `blockedItems` list is editable.
See [the equipment rule](MEDIEVAL_EQUIPMENT_RULE.md) for exact IDs and behavior.
Both clients and servers need Gateway 14 for its updated network protocol.

Elemental Synergies and Covenant of the Seven are held for incomplete provider
dependencies, as are previously recorded native/API gaps. The original-input
catalog retains all remaining leads and reasons; their presence in a reference
pack does not establish support in this pack.
