# Iron addon spelling and dependency search - December 17, 2026

Owner direction: use both **iron spells** and **iron's spells**, including the full official name and punctuation variants. Keep Minecraft 1.20.1 / Forge and the medieval Iron-first theme.

## Measured official Modrinth searches

These are unfiltered-by-game-version **mod project search results**, not compatible-addon counts.

| Query | Returned projects | Collected | Truncated |
|---|---:|---:|---|
| iron spells | 4 | 4 | False |
| iron's spells | 95 | 95 | False |
| irons spells | 40 | 40 | False |
| iron spellbooks | 1 | 1 | False |
| Iron's Spells 'n Spellbooks | 62 | 62 | False |
| spellbooks | 109 | 109 | False |
| irons_spellbooks | 0 | 0 | False |
| ISS addon | 2 | 2 | False |
| iron?s spells | 0 | 0 | False |
| iron's spellbooks | 89 | 89 | False |
| irons spells and spellbooks | 5 | 5 | False |
| irons-spells-n-spellbooks | 15 | 15 | False |

The union contains 126 distinct Modrinth project IDs; 109 explicitly mention Iron in their title/summary and received a joint Forge + 1.20.1 version query. All queries report no truncation in this snapshot. The two exact owner spellings overlap on only one project here; each spelling catches results the other omits.

The previous combined review already covers many of these projects. Do not call the extra search hits new compatible mods. The name-only unmatched Modrinth rows are cross-host/alias leads, not final unique-new counts. No unmatched provider listing returned a matching Forge1.20.1 file on Modrinth in this pass; this is **not** a global rejection. Installed Somake and the already-held No More Spellbooks illustrate why CurseForge must also be checked.

## New to the saved catalog

| Lead | Evidence and next step |
|---|---|
| [Arcane Additions](https://www.curseforge.com/minecraft/mc-mods/arcane-additions) | Spells, Labyrinth Minotaur boss, Fenrir Cub pet and trait system; prioritize fantasy content review. [Published Forge 1.20.1 evidence](https://www.curseforge.com/minecraft/mc-mods/arcane-additions/files/10291698). New: published Forge 1.20.1 file; archive/API/gameplay checks pending. |
| [VOX Races & Classes](https://www.curseforge.com/minecraft/mc-mods/vox-races-classes) | Fantasy races/classes with Iron mana integration; optional supporting integration rather than a confirmed new Iron school provider. [Published Forge 1.20.1 evidence](https://www.curseforge.com/minecraft/mc-mods/vox-races-classes/files/10356801). New: published Forge 1.20.1 file; progression/integration review pending. |

Arcane Additions currently has conflicting cached main/recent-file labels; 1.49.1 is a reported newer lead, not a verified latest pin. VOX 1.9.1 has a specific Dec16 file page. Re-resolve the latest compatible release and native requirements at staging time.

## Already known / update checks

| Project | Status |
|---|---|
| [No More Spellbooks](https://www.curseforge.com/minecraft/mc-mods/no-more-spellsbook-irons-spells-addon) | Already catalogued: retain progression design hold; not a new discovery despite alternate title spelling. Version lead: 1.6.0. Unlimited installed spell loadouts and no book requirement need explicit reconciliation with Master Grimoire progression; older unfiltered page snapshots show 1.3.0 |
| [Interlace SpellWeaves](https://www.curseforge.com/minecraft/mc-mods/interlace-spellweaves-irons-spells-and-spellbooks/files/all) | Installed; newer published-version lead only. Version lead: 0.4.5.2-all. Search index lists Dec17 release; opened cached page still lists Dec11 version. Re-resolve exact current file and changelog before staging |
| [Spell's Atlas](https://www.curseforge.com/minecraft/mc-mods/spells-atlas/files/10378438) | Installed; newer published-version lead only. Version lead: 2.1.0. Check addon APIs, progression and UI interoperability before updating |

## Search method for future batches

1. Search plain, straight-apostrophe, curly-apostrophe, plural, full-name and Spellbooks variants on both hosts.
2. Read the core mod dependent list as well: title matching misses integrations such as VOX. Separate mods from modpacks and required dependencies from optional bridges.
3. Deduplicate by canonical project ID, source URL and verified native mod ID; review cross-host aliases rather than assuming every title is a different addon.
4. Verify a single file declares **both Forge and 1.20.1**. Do not combine game-version and loader badges from different files. A Modrinth miss must be cross-checked on CurseForge.
5. Keep New / previously reviewed / installed update / held / other-version leads distinct. Recheck latest exact file IDs and hashes before downloading.
6. Keep gun/industrial integrations out of the medieval roster. Review progression-changing addons against Grimoire absorption, restrictions and attunement before installation.

## Limits and unchanged acceptance

Dependency discovery sampled the first returned page; this is not a complete crawl of the thousands of dependent modpacks. Some CurseForge direct pages were inaccessible or stale. Retain other-version and unmatched alias leads for follow-up. This pass is research only; the installed 234-jar roster and source-native test receipts do not change.

Raw project IDs, query provenance, joint-file metadata, unresolved leads and official URLs are saved in `IRON_SEARCH_VARIANTS_2026_12_17.json`. Re-run `python tools/search_iron_addon_variants.py` for fresh Modrinth metadata; refresh the CurseForge checks separately.
