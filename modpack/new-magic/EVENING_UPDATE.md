# Expansion handoff — December 14, 2026

Owner direction: continue the Minecraft 1.20.1 magic/medieval pack, add compatible
Iron content, and keep GitHub synchronized. The earlier evening batch was staged
and tested but had not been installed. This delivery combines it with today's
four additional Iron addons as **0.3.0-iron-expansion**: 57 installed archives
become 82, with 25 new archives. `INSTALLATION.json` is the installation authority;
`VERIFICATION.json` records the exact final inventory's checks.

## Accepted candidate set

- Iron magic: **Paladin Spells 1.1.1, Elegant Spells 1.0.0, Acolyte** (archive
  filename 1.0.0, actual declared mod version 1.0.3), **Eldritch Arcana 1.0.0**.
- Earlier evening additions: Iron's Spells Enchantments 1.0.6 and Spell Actionbar
  1.1.7; Simply Swords 1.70.2, Fzzy Config 0.7.7, Kotlin for Forge 4.13.0 and
  Simply Tooltips 0.1.5; YUNG's Better Nether Fortresses 2.0.6, Ocean Monuments
  3.0.4, Jungle Temples 2.0.5 and Bridges 4.0.3; Nature's Compass 1.12.0 and
  Explorer's Compass 1.4.0; Brewin' and Chewin' 3.2.1; Decorative Blocks 4.1.3;
  Macaw's Doors 1.1.5, Windows 2.4.2 and Fences 1.2.1; Amendments 2.2.6;
  Enchantment Descriptions 17.1.21, Bookshelf 20.2.15, Traveler's Titles 4.0.2.

Iron stays **3.15.6**, IronsLib **1.0.2**, Forge **47.4.10**, and our own artifact
stays the exact Gateway 13 development build. No foreign jar is patched and no
other existing modpack is updated. Simply Swords is included without introducing
a separate combat overhaul. All 82 hashes and official source links are locked.

The launcher had replaced Searchables' initial Modrinth download with the
official CurseForge file 5284015 of the same version. The installed SHA-1 matches
CurseForge metadata and a fresh original download byte for byte. Every ZIP entry
matches the initial version except manifest build timestamps. We preserve this
installed original, reconcile the guarded pre-expansion baseline, and retain the
historical foundation receipts. See `SEARCHABLES_PROVENANCE.json` and
`PRE_EXPANSION_INSTALLED.lock.json`; this is not a blanket hash-drift exemption.

## Checks and limits

- 209 actual Maven dependency range checks: no declared conflicts, unresolved
  versions or metadata warnings.
- Production Java 17 / Forge dedicated-server test uses all **71** server/common
  archives. Client-only archives remain in the player pack but are excluded from
  this server test. Startup, fresh Overworld, force-loaded Forgotten Realm chunk,
  confirmed block access, flush/save and shutdown are required to pass.
- No recipe parse errors or fatal markers in the accepted final smoke test.
- Installation compares all 57 existing archives with the reconciled baseline,
  copies only 25 new ones, and verifies all 82 final hashes. Existing player saves,
  configuration and custom controls are preserved. Previous pack records are
  backed up in the target profile.
- This does not certify client rendering, individual casts, every addon rune,
  equipment balance, save migration or multiplayer. The Iron status table records
  these separately. Nonfatal Allay NBT and IronsLib background network/shutdown
  warnings remain documented rather than called fixed.

## Held inputs — do not silently reintroduce

| Input | Reason / next gate |
|---|---|
| Legendary Spellbooks 0.4.1 | Production startup found undeclared `net.miauczel.legendary_monsters.sound.ModSounds` dependency and an IceSpike mixin hierarchy conflict. Requires a separately tested dependency/API combination. |
| Farmer's Respite 2.1.2 | 63 unguarded Create filling/emptying recipe failures without Create, plus an unregistered advancement trigger. Do not add an industrial system just to conceal these failures. |
| Farmer's Spell 1.0.7 | Missing own `lava_chicken` item in a recipe. |
| Magic from the East 1.1.3 / Tempest Almanac 0.21.5 | Newer declared Iron floor; plan and verify a runtime upgrade separately. |
| Dungeon Crawl lookup | The queried Modrinth coordinate returned 404; unresolved source coordinate, not proof of mod incompatibility. |
| Wind rune acceptance | Existing GitHub issue #5 remains deferred; addon presence/server startup is not two-path ritual acceptance. |

## Shared roadmap and next session

The newer owner-approved [March milestone](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/blob/main/docs/MARCH_2027_MODPACK_MILESTONE.md)
prioritizes **Forgotten Realm terrain and structures first**, then original gear
production. Mage, warrior and hybrid progression should all be rewarding; the
Master Grimoire is one pillar of the pack. Preserve scroll absorption, ritual
costs and rune progression. Hidden Index discoveries stay out of public spoilers.

GitHub also contains separate visual-prototype, ancient-ruins and arcane-chalk
branches. They are parallel work, not installed features of Gateway 13. Integrate
only reviewed source with a tested successor artifact; don't replace this pack's
locked development jar with an unverified branch build. Proposed March gameplay
ideas remain proposals where marked in the shared documents.

Next: launch the installed player profile; check client startup, controls and
each added spell's acquisition/casting; test school recognition and rune routes
individually; examine Simply Swords versus Iron/orb balance; tune structure density
and loot; build onboarding tied to the actual world/structure progression.
Publication permissions, a CurseForge manifest, clean install and multiplayer
acceptance are future release gates. No public release is made here.
