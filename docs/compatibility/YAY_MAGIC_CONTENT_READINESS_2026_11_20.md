# Yay magic content and shared-build readiness — November 20, 2026

**Current delivery, November 24:** 5.6.221-dev is installed in all eight profiles. Of the 36 historically patched variants / 49 copies, **35 variants / 45 copies** were migrated into our shared hooks and their originals restored. AntiMagic's four copies, the separate Geomancy resource edit and the 13 deferred quarantined copies remain unfinished. See the [current archive audit](../testing/SHARED_COMPATIBILITY_DELIVERY_AUDIT.md). Headless checks passed; full-client acceptance on 221 is pending. The November 20 material below is historical 218 evidence, not a current startup certificate.

Yay is ready for continued feature development on the tested **5.6.218-dev** baseline. This is not a claim that every available addon is installed or fully compatible. Keep the six Magic Play Test environments as regression targets for the same shared product.

## Shared work is in the installed mod

The audit checks the current production source fingerprint against the packaged release and Yay acceptance receipt. All **497 non-test Java source files** have their compiled top-level classes in Yay's installed artifact. All six installed test-pack artifacts retain **1,130 identical non-test files and 153 identical resources**, with zero unexpected differences. Yay's actual jar hash matches the tested modern artifact; every installed test-pack jar matches its recorded native-family artifact. No six-pack features were removed to make a separate Yay edition.

The historical Iron 3.4 adapter and modern Iron adapter remain two packages of one product. Required dependencies remain Minecraft, Forge, Iron's Spells, Curios and GeckoLib; Iron's own dependency requirements also apply. Optional content addons are not required installations. The packaged metadata declares Wind Spellbooks, Travel Optics, Geomancy Plus, GTBC's library, So Make Spells, Iron's Spells JS, Atlas, Almanac and KubeJS optional. Other discovered Iron content uses the installed native registries rather than requiring a separate feature fork.

`MagicProviderRegistry` uses availability-checked, reflection-only optional-engine adapters. `MagicCompatibilityCatalog.installed()` filters installed mod IDs and discovers additional native spell namespaces; `GrimoireCatalog` enumerates registered native spells and their actual schools. `NativeOrbCatalog` reads the native modern datapack registry or historical Java registry. These are implementation checks, supported by the existing minimal native fixtures and the sparse Yay startup. They do not certify every possible absent/present combination or safe removal of arbitrary content from an existing save.

## Actual Yay content

The accepted full-inventory startup census contains:

| Content | Observed result |
| --- | ---: |
| Registered spells | 115 |
| Grimoire-catalog eligible spells | 115 |
| Registered schools | 10 |
| Native spellbook items, including our own | 20 |
| Catalog exclusion reasons | None reported |

Spell namespaces are Iron's Spells (106), Wind Spellbooks (7), and Spells Gone Wrong (2). These counts describe registry/catalog access, not successful casts or completed absorption tests. Standalone character-class mechanics supplied by other mods must not be confused with Iron school registrations.

Yay contains **14 native orb-type JSON declarations**, all supplied by Iron 3.15.6. They are archive declarations, not proof of the final world-loaded registry or successful application. Historical Iron versions use Java registrations and cannot be counted with this JSON-only scan. The six-pack scan records 85 archive/profile occurrences containing native orb declarations; this is not 85 distinct mods or orb types. Recipes and arbitrary items with “orb” in their names are excluded from that count.

## Public discovery refresh

Fresh Modrinth queries reviewed **88 projects**, with Forge 1.20.1 releases returned for **87**. One old ProjectE/EMC integration now returns HTTP 404 and is recorded as unavailable, not compatible. The query filters are not an exhaustive census of the internet. Raw project responses, file/version metadata, search coverage and local six-pack inventories are preserved in `build/addon-discovery-2026-11-20/`.

Two release changes since the November 16 scan are now recorded:

| Identity | Earlier recorded release | Newly found release | Decision |
| --- | --- | --- | --- |
| [Iron's Spells](https://modrinth.com/mod/irons-spells-n-spellbooks) | 1.20.1-3.16.3 | 1.20.1-3.16.4, published November 19 | Research queue; Yay stays on its tested 3.15.6. |
| [Dark Doppelganger](https://modrinth.com/mod/dark-doppelganger) | 10.0.0-1.20.1 | 10.1.0-1.20.1, published November 18 | Research queue; exact-version API/runtime acceptance needed. |

The author-page cross-check also reconfirmed these relevant content families and remaining candidates:

| Addon | Relevance | Local/acceptance distinction |
| --- | --- | --- |
| [Esoteric Spells](https://www.curseforge.com/minecraft/mc-mods/es-esoteric-spells-irons-spells-addon) | School, spells and matching orbs | Already represented in test-pack research; not installed in Yay. |
| [GTBC's Geomancy Plus](https://www.curseforge.com/minecraft/mc-mods/gtbcs-geomancy-plus) | Geo school and earth magic | Already represented in test packs; its dependencies still need to fit Yay. |
| [Ars Nouveau Spellbooks](https://www.curseforge.com/minecraft/mc-mods/ans-ars-nouveau-spellbooks-irons-spells-addon) | Ars glyph scrolls cast through Iron | Present in test-pack research; requires its original engine/progression. |
| [Blue Skies Spellbooks](https://www.curseforge.com/minecraft/mc-mods/blue-skies-spellbooks-irons-spells-n-spellbooks) | Dimension-linked spellbooks | Already staged research candidate. Blue Skies exists in Yay, although absent from the earlier six-pack candidate trial; remaining dependencies and runtime still need verification. |
| [Calamity Spells](https://www.curseforge.com/minecraft/mc-mods/calamity-spells) | Additional schools, spells and equipment | Staged research candidate; no Yay acceptance. |
| [Unholyhexcraft](https://www.curseforge.com/minecraft/mc-mods/unholyhexcraft) | Unholy school and Iron/Goety spells | Staged research candidate; no Yay acceptance. |
| [Modular Staffs](https://www.curseforge.com/minecraft/mc-mods/modular-staffs-for-irons-spells) | Socketed spellcasting equipment | Secondary equipment integration; not evidence of new spells/schools/orbs by itself. Exact archive/API review remains pending. |

None is a newly completed integration just because it appears on this list. Keep the previously staged Apex Tides, cinematic Frieren and Unraveling candidates in the separate research queue too. Apotheosis socket gems are not native Iron upgrade orbs.

The existing broad test-pack census records 84 content providers. Only Wind Spellbooks and Spells Gone Wrong from that provider list are present in Yay's accepted runtime. The Wind version differs between the reference pack and Yay; the report preserves both versions. Twenty-seven reference releases passed the declaration screen and have no recorded native blocker, making them candidates for isolated Yay trials—not installations or compatibility certifications. Their complete per-provider status is in `build/yay-target/MAGIC_READINESS_AUDIT.json`.

## Build decision

Continue the shared book, mastery, shop and storage work on the accepted Yay baseline. Research-only addon releases do not need to delay that development. Preserve all completed compatibility bridges in shared source and keep optional content absent-safe. Do not claim the 13 deferred quarantined copies were repaired, install the whole experimental inventory into Yay, or replace its Iron version without a new exact-inventory acceptance run.

Still pending: actual addon casting/mastery/absorption, world-loaded orb application, save/reload, live book visuals and two-player behavior. The original 25 supported cores and storage/workshop #26/#27 keep their recorded partial/live-acceptance status; package completeness does not turn them into finished gameplay.

Reproduce the integrity/content audit with `python tools/verify_installed_product_parity.py` followed by `python tools/audit_yay_magic_readiness.py`. These commands inspect and write reports inside the project; they do not install, update or disable addon mods.
