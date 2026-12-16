# New Magic Mod Pack - shared foundation plan

Owner-approved direction, 2026-12-12: the new profile is the eventual home of a
magic/medieval modpack, with **Iron's Spells 'n Spellbooks as the primary magic
system**, compatible addons allowed, and Minecraft **1.20.1** fixed. The owner
invited the pack to grow as playtesting suggests. This supersedes the older note
that an official pack was only an unspecified distant possibility: development
starts now, while public publication and final launch scope remain future work.

Working profile/title: **new magic mod pack / New Magic Mod Pack**. No final
marketing title has been approved. Initial pack version: **0.1.0-foundation**.
Current locked March target: **0.9.0-march-stability**, **234 exact archives**, Forge **47.4.28**, Iron **3.16.4**, IronsLib **2.4.0**, Arcane Horizons **5.1.0-gateway.16-dev** (older Grimoire build; replacement requested and NOT YET RELEASED). See [Grimoire/Gateway parity upgrade](GRIMOIRE_GATEWAY_PARITY_UPGRADE.md). Historical expansion: **0.8.0-medieval-iron-expansion**, 227 archives, Gateway 15. The [medieval Iron expansion](MEDIEVAL_IRON_EXPANSION_0_8.md) adds 15 originals while preserving every archive from the repaired baseline. See current verification and installation receipts. Earlier roster counts below are historical.
See [the reference-pack build plan](REFERENCE_ADDON_BUILD_PLAN.md) for every collected input and outstanding gate, and [the native equipment rule](MEDIEVAL_EQUIPMENT_RULE.md) for the reversible Cataclysm weapon setting.
See [the Iron-first roadmap](IRON_FOCUS_ROADMAP.md) and [full inventory review](ALL_IRON_ADDON_REVIEW.md).
See [the theme selection](THEME_SELECTION_2026-12-14.md) for the preceding compatibility-list batch.
See [the expansion handoff](EVENING_UPDATE.md) for accepted inputs, held candidates,
and the verified official Searchables build variant preserved from the launcher.

## First playable foundation

- Existing profile runtime: Minecraft 1.20.1 / Forge 47.4.10. Keep Iron 3.15.6 and
  IronsLib 1.0.2 for the first build, matching the validated Gateway 13 target.
  This does not upgrade any other profile or change the shared mod's pins.
- Iron spells + Arcane Horizons Grimoire/storage/equipment/Gateway progression.
- Initial Iron addons included Wind's Spellbooks, An Assortment of Spells (Sarp's),
  Spells Gone Wrong and Frozen Dominion Spells. Frozen Dominion 1.0.4 is now held
  for absent native animation fields; see the current Iron-first roadmap. Rune acceptance remains a
  separate issue; installing an addon does not prove every rune route works.
- Medieval exploration: YUNG's dungeon/stronghold/mineshaft/desert-temple/witch-hut
  improvements, Towns and Towers, Guard Villagers, Biomes O' Plenty, Mowzie's
  Mobs and Artifacts. These are the first environment/encounter choices, not a
  final balanced dungeon progression.
- Life/building: Farmer's Delight, Supplementaries, Handcrafted, Macaw's roofs
  and bridges, Small Ships, Waystones and Sophisticated Backpacks.
- Practical interface: JEI, Jade, Xaero mapping, AppleSkin, Mouse Tweaks,
  Controlling/Searchables. JEI is pinned to the official 15.20.0.129 beta because
  latest 15.75 introduced a separate required config dependency; this preserves
  the API generation used by Arcane Horizons and backpack integration.
- Performance: Embeddium, ModernFix, FerriteCore, Entity Culling and Clumps.
  Additional libraries are included only as required by selected content.
- Preserve earned scroll/book learning, school attunement and end-game crafting.
  No starting fully-unlocked Grimoire, free mastery or bypass of the ritual.
- No industrial machinery or major competing spell-progression systems in this
  foundation. They are future curation choices, not globally forbidden mods.

Exact versions, source URLs and SHA-512/SHA-256/SHA-1 hashes are in `pack.lock.json`.
`MOD_LIST.md` provides a readable inventory. This repository stores the authored
pack plan/tools/lock, not third-party mod binaries.

## Done / Started / New

| State | Work |
|---|---|
| Done, local foundation checks | Curate first mod set; verify official archive provenance/hashes; check all declared dependency ranges using Maven; run production Forge server startup, Overworld and actual loaded Forgotten Realm chunk probe, save and stop. Exact results live in `VERIFICATION.json`. |
| Done, installation | Install the checked foundation and guarded additive expansion in the owner-selected new profile; verify installed hashes; preserve custom binds and saves; record `INSTALLATION.json`. Installation is not client acceptance. |
| Started | Owner survival/client playtest, real combat/casting, keybind readability and input conflicts, structure density/loot, long-session performance, save/reload and multiplayer. |
| New | Authored quest/research onboarding, pacing from apprentice to Grimoire/Gateway, biome-specific resources and exploration rewards, optional shaders, more curated Iron integrations and themed encounter/equipment content. |
| Runtime upgrade completed in this profile | The 0.7 runtime upgrade and 0.8 expansion admit newer-Iron candidates, including Magic from the East. Shared default/Yay pins remain unchanged. |
| Deferred broken input | Farmer's Spell 1.0.7 original archive registers a lava_chicken recipe for an absent item. Excluded after startup review; Farmer's Delight remains. No foreign jar was patched. |
| Deferred pending acceptance | Wind rune two-path attunement is still issue #5; the pack includes Wind for continued development but does not claim that issue is finished. |

The long-term Gateway/Forgotten Realm plan still includes nine magical biomes,
chapel/academy settlement, sanctuary trials, lore/secrets, Grand Convergence,
Master Staff gem upgrades and original equipment/mobs/bosses. See the linked
[Gateway roadmap](../../docs/gateway/FUTURE_PLANS.md) and
[conversation record](../../docs/gateway/CONVERSATION_DECISIONS_2026-12-12.md).
Future quests should guide discovery without revealing every hidden Index secret.

The parallel session's [latest visual playtest feedback](../../docs/gateway/FORGOTTEN_REALM_VISUAL_DIRECTION_2026-12-12.md)
confirms Gateway 13 dimension entry in the owner's separate test, but rejects
its conventional-looking prototype terrain as insufficiently magical. A magical
arrival sanctuary and authored biome features are the next visual track; the
proposed biome palettes remain proposals. This foundation does not claim that
visual overhaul is implemented, or that the new pack itself has passed client
playtesting.

## Verification boundaries and known findings

A dedicated-server smoke test is not graphical-client acceptance, every addon
API test, a balance review or a completed public modpack release. Client-only
archives are excluded from the dedicated-server mod folder, not from the pack.

The test log contains a nonfatal vanilla Allay vibration NBT warning while
structure terrain is generated. It did not stop startup or saving; its exact
upstream template/provider is not established. Track it during structure
playtesting rather than pretending it is fixed. Biome-isolation and landmark
behavior with TerraBlender/Biomes O' Plenty also need targeted playtesting.

Test worlds, installer libraries, logs and downloaded archives stay under ignored
`build/new-magic/`. Do not ship that test server's EULA, offline-mode properties,
player data, world, or generated machine-specific config with the player pack.

## Reproduce and maintain

1. Read AGENTS.md, shared roadmaps and the active foundation PR. This branch
   depends on the Gateway source integration in PR #7 until that is merged.
2. `fetch_locked.py --lock pack.lock.json --out <staged-mods> --own-jar <exact-owner-jar>`
   restores reviewed exact inputs; no reference pack is needed for lock replay.
3. Use `tools/check_pack_versions.py` from the repository root to check declared
   constraints. Installers must fail on missing dependencies or hash drift.
4. Install a private disposable Forge 47.4.10 server. Run
   `smoke_test_server.py` with explicit server/staging/lock/Java paths. It binds
   loopback, verifies a loaded realm chunk, saves and stops. Never use player saves.
5. `install_locked_pack.py` requires an **empty** target mods folder, validates
   game/loader versions and hashes, backs up options/launcher metadata, preserves
   custom binds and installs the locked set. It exports a local `.mrpack` with
   official third-party download URLs and the owner jar in overrides.
6. `assemble_foundation.py` is the initial curation helper using verified local
   CurseForge metadata and official Modrinth versions. Running it anew may select
   newer candidate releases: review the lock diff and rerun checks. It is not an
   automatic updater for accepted locks or existing modpacks.

The local .mrpack supports Modrinth-format launchers. It is not a CurseForge
import ZIP. A CurseForge publication manifest, artwork, permissions/source audit,
release quest progression, player testing and explicit owner publication approval
are later release work. Do not infer approval to publish from local installation.

## Additive evening updates

`expand_evening.py` stages the curated candidate batch and official dependencies.
It must not update accepted foundation inputs. The final lock excludes candidates
that failed runtime checks. `apply_expansion.py` compares the current installed
profile against the previous accepted lock, requires every old hash to remain,
backs up the old pack records/options and installs only new archives. It never
updates old jars, rewrites saves, changes core versions or overwrites controls.
Current receipts and verification are the latest build; initial foundation
receipts are preserved as `FOUNDATION_INSTALLATION.json` and
`FOUNDATION_VERIFICATION.json`, as well as Git history.

## Current Iron expansion

Paladin Spells 1.1.1, Elegant Spells 1.0.0, Acolyte (filename 1.0.0; metadata
1.0.3), and Eldritch Arcana 1.0.0 extend the four initial content addons.
Iron Enchantments and Spell Actionbar are also included. Exact-version server
acceptance and outstanding casting/rune/client checks are separated in
[IRON_ADDON_STATUS.md](IRON_ADDON_STATUS.md). `expand_iron.py` stages these
originals from reference profiles; `fetch_locked.py` replays the final lock.
The two staging helpers select candidates; they are not acceptance or update commands.

The latest shared March direction prioritizes Forgotten Realm terrain and
structures before original equipment production. See the
[March milestone](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/blob/main/docs/MARCH_2027_MODPACK_MILESTONE.md).
Parallel terrain/ruins/chalk branches are not silently installed in this pack;
it retains the tested Gateway 13 artifact until an integrated successor passes.

## Fantasy content selection

The owner requested mods from our compatibility list that fit magic/medieval
fantasy. The current batch adds Draconic Spells, CodinGlitch's Sorcery, Iron's
Spells Delight, L_Ender's Cataclysm, Cataclysm: Spellbooks and Esoteric Spells,
plus Lionfish API and AzureLib. Direct Iron-symbol review, exact official inputs,
235 declared dependency checks and the production server smoke receipt are
recorded separately from pending gameplay. All the Wizard Gear is held because
its material/template acquisition is absent; newer-Iron and known missing-API
inputs remain held. No core runtime or existing archive is replaced.

`expand_fantasy.py` stages exact candidates; locked replay uses `fetch_locked.py`.
For additive installation use `apply_expansion.py` with
`IRON_TO_FANTASY_BASELINE.lock.json` as the prior accepted inventory. It must
match the actual profile exactly. Initial and 0.3.0 installation/verification
receipts remain historical; current receipts describe 0.4.0.

## Full Iron-first review

All 301 saved source records plus 12 workspace supplements are accounted for in
`ALL_IRON_ADDON_REVIEW.csv`/JSON/Markdown. These rows include aliases and research
leads, not that many unique accepted addons. Direct Iron content, partner systems,
standalone support, unconfirmed relationships, progression gates and out-of-theme
bridges are separated. Other magic is possible later; this build prioritizes Iron.

The 0.5.0 batch adds six direct Iron addons plus Ice and Fire/Citadel as required
providers, fixes the Draconic focus tag data graph, and holds Frozen Dominion
1.0.4 after the all-installed native audit found two absent animation fields.
Current direct native review covers 19 Iron content-addon archives with zero
findings; this is not all-spell/client/rune acceptance. Use
`FANTASY_TO_SCHOOLS_BASELINE.lock.json` and the explicit `--retire` archive name
when replaying this guarded transition. No player world is opened or rewritten.
`apply_expansion.py` defaults to additions only; unexpected removals still fail.
The smoke helper now rejects registry/tag/advancement errors and unreviewed
missing-attribute entity diagnostics. Reproduce the exact accepted roster with
`fetch_locked.py`; candidate-staging helpers are not acceptance commands.
