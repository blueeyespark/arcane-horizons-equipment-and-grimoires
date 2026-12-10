# Arcane Horizons magic compatibility matrix — 2026-10-17

Target: Minecraft 1.20.1, Forge 47.4.10, Iron's Spells 'n Spellbooks 3.16.3.

## Meaning of the levels

- **Full adapter**: a dedicated integration reads the provider's installed-version state and participates in the relevant Grimoire workflow. It was exercised in the focused Forge GameTest profile.
- **Verified content**: the provider's registered Iron spell schools, spells, books/containers, equipment, Curios, recipes, sources, and provenance are discovered without a hard dependency. Foreign mechanics remain authoritative. This is complete for universal indexing/shop/commission behavior, but is not a claim that every private mechanic has a callable API.
- **Guarded policy**: the jar was inspected and its ownership is known, but the mod either changes rules, bridges other mods, or exposes no stable public API. Arcane Horizons detects it, explains overlaps, and deliberately avoids mutating it.
- **Upstream/pack blocker**: Arcane Horizons can remain safe around the mod, but cannot repair another jar's broken data, duplicate mod ID, or incompatible dependency graph without replacing that mod.

## Full adapters

| Mod | Coverage |
|---|---|
| Iron's Spells 'n Spellbooks | Required foundation; live registry census, schools, spells, books, casting, equipment, orbs, source absorption, loadouts, provenance, shop, and commissions |
| Spell's Atlas | Public API health probe; discovery/mastery/points/reactions/affinity observations; encounter and reward ownership guards |
| Artificer's Almanac | Public API health probe; collection/material/source research observations; foreign item-data and equipment-calculation guards |
| Spell Codex | Unlock/tier observation, client snapshot bridge, casting eligibility coordination, and double-currency protection |
| Ars Nouveau Spellbooks | Recipe spell extraction, source absorption, proxy casting, spell switching, and provenance |
| Electroblob's Wizardry Redux | Wand/spell extraction, Master Grimoire ownership mapping, switching, proxy casting, and provenance |

## Verified content families

The live Iron registry path is provider-agnostic. It covers installed content from Wind Spellbooks, Travel Optics, Alex's Caves Spellbooks, Iotic Spellbooks, Iron's Botany, Magic From The East, Curse Spells, Tempest Almanac, Ashen Grimoire, Cataclysm Spellbooks, Icy Iron Spell, Echo Spellbooks, Arcane Manifestation, Esoteric Spell, Legendary Spellbooks, Pact Magic, Paladin Spells, Spirit Mediumship, Twilight Spellbooks, Universal Spell, Vampire Spells, Warcraft Spells, Advanced Spells and Arts, BielGG Spells, Darker Magic, Draconic Spells, Illage and Spillage Spellbooks, Soma's Spells, Sarp's Spells, Goety/Iron bridges, Ars/Iron bridges, and any future addon that registers valid Iron spell or equipment content.

Automatic coverage includes:

- exact namespace and source provenance;
- spell and school indexing;
- valid spellbook/container absorption;
- retained source NBT and foreign progression ownership;
- armor, weapon, staff, ring, necklace, Curios, and book shop discovery;
- provider-coherent commissions;
- malformed-content isolation instead of startup failure;
- compatibility status and overlap explanations in the Observatory.

## Guarded policy integrations

Dedicated ownership policies now cover independent resources and progression from Ars Nouveau, Mana and Artifice, Botania, Occultism, Goety, Blood Magic, Nature's Aura, Hex Casting, Spell Engine/Wizards, Wizards Reborn, Primal Magick, and Vampirism. Rule-layer coverage includes voice casting, anti-magic, No More Spellbooks, Spell Ranks, PMMO/Pufferfish gates, dynamic skill trees, elemental/spell reactions, balance/tweak mods, spell combos, Epic Fight casting/armor bridges, ProjectE values, recipe/trade bridges, and summoned NPC/companion/golem ownership.

These integrations are intentionally non-invasive: they prevent double charging, duplicate reactions, mana conversion, rewritten item state, duplicate encounter rewards, and stacked global difficulty. A private mechanic cannot honestly be marked as a full adapter until the installed jar provides a stable API or a version-guarded reflective bridge is implemented and tested.

## Current upstream and pack blockers

- The broad play-test profile contains two `ars_extensions` jars and two `covenant_of_the_seven` jars. Forge rejects duplicate mod IDs before Arcane Horizons can initialize.
- It also contains two Voice Cast releases. Only one release per mod ID can be active.
- Tempest Almanac references 1.21's `minecraft:breeze_rod` while this profile targets 1.20.1.
- Spell's Atlas test data references 1.21 wind-charge/gust/breeze assets; its validator reports warnings rather than Arcane Horizons failures.
- Travel Optics contains missing Cataclysm IDs and an unknown loot item in the focused test combination.
- Iron's Botany contains a global-loot condition unavailable in this 1.20.1 Forge environment.

Those errors belong to the originating jars/data packs. Arcane Horizons records and isolates what it can, but does not counterfeit missing Minecraft or foreign registry entries.

## Verification

- Clean 5.6.0 production build succeeded.
- Focused Forge 47.4.10 GameTest server started with 18 schools, 288 enabled spells from 11 namespaces, 145 candidate books/containers, and 32 orb types.
- All 28 required GameTests passed.
- All optional integrations remain soft dependencies; Iron's Spells is the only required magic provider.

## 5.6.1 jar-backed exchange expansion — 2026-10-18

The installed-jar audit found that the Observatory recognized more independent magic mods than the Relic Exchange admitted. The exchange now derives eligible namespaces from the same compatibility catalog used by server policy, so installed providers declaring spell content or equipment can contribute armor, weapons, Curios accessories, and giftable book-like items without becoming hard dependencies. Existing Iron spell/container discovery remains authoritative where available, and foreign item data is preserved.

Exact installed mod IDs added or corrected from local `META-INF/mods.toml` and registry-resource inspection include Alex's Caves Spellbooks; Arcane Mastery, Ascension, and Essence Block; Ars Additions, Artifice, Controle, Elemental, Extensions, Wilden Arsenal, and Ars Curios; Authentic Wizardry; Big Eater Magic; Blood Works and its related integrations; Electroblob magic protection; Elemental Wizards RPG; Ender Source Jars; Even More Magic; L_Ender's Wizards; More Magic; More RPG Classes; Osmium's Magic; Spell Power; Iron's Spells Light Pollution and KubeJS integration; Mob Conversion; and Shoulder Surfing's Iron integration.

Master-tier books remain craft/progression-only. Discovery and direct lookup now share a server-safe rejection guard for the Master Grimoire and foreign item IDs matching master book, codex, spellbook, or grimoire forms.

Verification for 5.6.1:

- clean production build succeeded on Forge 47.4.10 / Minecraft 1.20.1;
- all 116 bundled JSON resources parsed successfully;
- the focused runtime census remained 18 schools, 288 enabled spells from 11 namespaces, 145 candidate books/containers, and 32 orb types;
- all 29 required GameTests passed, including the new master-book exchange exclusion test;
- identical SHA-256 `11DB14DD009C73B36EC13D41DF52205130A1E339547B67C6551D5ED4ADCADFC1` artifacts were deployed to the focused and broad play-test profiles.
