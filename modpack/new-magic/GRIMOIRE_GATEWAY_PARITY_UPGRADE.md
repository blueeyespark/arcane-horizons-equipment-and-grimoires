# New Magic Mod Pack — Grimoire/Gateway version parity release gate

**Owner request (2026-12-15):** New Magic must not keep shipping the earlier Grimoire merely because it includes the latest Gateway/Forbidden Realm experiment. Bring forward the more complete Master Grimoire/Index, compatibility, school and spell tier support, while retaining working Gateway travel and every other pack archive.

## Verified state (do not confuse artifact version strings with feature parity)
- Committed 0.9.0 inventory and `INSTALLATION.json` identify **234 locked archives**, including `arcane_horizons_equipment_and_grimoires-5.1.0-gateway.16-dev.jar`. This is **currently recorded**, not the desired final build.
- The feature branch's `gradle.properties` says `5.1.0-gateway.15-dev`, Forge 47.4.10 / Iron 3.15.6; the locked launcher pack uses Forge **47.4.28**, Iron **3.16.4**, IronsLib **2.4.0**. Do not infer the pack's exact runtime from the source build's portable defaults.
- At the time of this request, `main` labels its source `5.1.0-march.10-dev`. Earlier 5.6.x development history and extensive book code exist, but a higher numeric label **alone** is not evidence of a newer, compatible, feature-complete artifact.
- The gateway feature and `main` diverged; simply switching mod jars, changing version strings, or merging all files without review risks losing Gateway 16, the full book, or current compatibility transforms.

## Mandatory implementation sequence
1. **Inventory both implementations:** compare the full source of `main` and `feature/new-magic-pack-foundation`, especially `grimoire/`, `client/`, `network/`, `research/`, `compat/`, `gateway/`, `resources/` and persistence/data migrations. Produce a feature/parity table: present on both, present only on one, conflicts, tests.
2. **Select working foundation by behavior and tests, not version number.** Retain every verified Master Grimoire page, Archive/Index, learned spells, storage/workshop, scroll absorption, research, equipment and current book art, with no regressions. Merge Gateway 16 safe travel, ritual art and Forgotten Realm registration as an integrated feature. Preserve the optional crash-repair/medieval policy needed by this pack.
3. **Audit exact installed addons:** query loaded native Iron school/spell registries, addon inks, rarities, scrolls, book items and tier maxima on the 234-JAR 0.9 snapshot. Require data-driven school IDs, per-spell level caps, addon rarity/ink constraints, disabled spell exclusions, external Spell Codex/Restrictions gates, and stable UI pagination. Never invent new magic-school compatibility from an archive name alone.
4. **Build one new candidate** against the exact pack runtime (Minecraft 1.20.1, Forge 47.4.28, Iron 3.16.4, IronsLib 2.4.0) and the checked dependency pins; record actual build command, source SHA, mod version, jar SHA-256, loader metadata, automated test results, and server/client smoke tests. New distinct artifact version must reflect genuine merged functionality, not just a renamed old jar.
5. **Acceptance on a COPY of the owner's profile/world:** Grimoire visual/current pages and Index; read and retain old book NBT; known/new schools; scroll and ink research; rare/extreme spell tiers; unlocks and anti-bypass; real gateway activation/arrival/return, re-entry and saved builds; relog; JEI; prior crash repros; multiplayer server/client parity. Retain the 234 other archives, saves, keybinds and configs; do not remove original addons to force a pass.
6. **Only after acceptance:** install with backup/rollback, update `pack.lock.json` for the new actual artifact, its hash and source provenance; regenerate `MOD_LIST.md`, `INSTALLATION.json` and verification receipts together. Verify installed JAR SHA and pack lock match. No invented hash, version, download, or installed status.

## Current status
**Gateway17 latest-reference reconciliation built and installed in New Magic.** Exact five asset hashes match the installed GPT edit reference, and the equipped renderer is restored. Both native runtimes passed 127 checks plus one compatibility test. All other 233 archive hashes are retained. Read LATEST_GPT_BOOK_RECONCILIATION.md and the current verification receipt; full graphical/world/multiplayer acceptance is still separate. The 0.9 inventory described earlier is preserved under history/0.9.0-march-stability.

## Source audit: preserve owner upgrades from the older Grimoire (2026-12-15)

Compared GitHub **blob IDs** on `main`, `feature/new-magic-pack-foundation`, and `chatgpt/grimoire-physical-model`. This compares committed source files, **not** the already-installed JAR bytecode.

**Critical finding:** All **77 of 77** Java files under `src/main/java/com/blueeyespark/schoolequipment/grimoire/` are present on both `main` and the New Magic feature branch. **76 of 77 are byte-for-byte identical.** The only differing class is `GrimoireRelicShop.java` (must inspect and preserve any pack-specific behavior rather than overwriting it). Therefore most substantial older book upgrades **already exist in New Magic's checked-in sources**; an outdated deployed Gateway artifact can nevertheless show earlier functionality. Do **not** replace the source directory wholesale or strip its user-made changes.

### Explicit carry-forward inventory
Existing shared code that must survive the unified build:
- Master Grimoire item, saved book data and binding/import (`MasterGrimoireItem`, `GrimoireData`, `GrimoireImportService`, `GrimoireBindingTransaction`).
- Dynamic catalog, school attunement, mastery events, spell acquisition/provenance and spell guides (`GrimoireCatalog`, `SchoolAttunement`, `GrimoireMasteryEvents`, `SpellAcquisitionProfile`, `SpellProvenanceLedger`, `SpellPlanGuide`).
- Insight economy, upgrade materials, upgrade goals and native orb planning (`InsightEconomy`, `GrimoireUpgradeMaterials`, `UpgradeGoalProgress`, `NativeOrbRoutePlanning`).
- Shop, special orders, relic appraisal, repair and restoration (`GrimoireShopTransactions`, `SpecialOrders`, `GrimoireRelicShop`, `RelicAppraisal`, `GrimoireRepairService`, `ArtifactRestoration`).
- Book planning, wishlists, loadouts, research and storage/workshop integration (`GrimoireBuildPlans`, `GrimoireWishlist`, `GrimoireLoadoutProfiles`; cross-check client/network/research classes).

### Separate, easily lost user-requested physical-book prototype
`chatgpt/grimoire-physical-model` contains **additional item rendering assets absent from both main and the New Magic branch**:
- `src/main/resources/assets/school_equipment_complements/models/item/master_grimoire_model.json` — cuboid physical book geometry.
- `src/main/resources/assets/school_equipment_complements/models/item/master_grimoire_gui.json` — distinct flat inventory representation.
- `src/main/resources/assets/school_equipment_complements/textures/item/master_grimoire_physical.png` — original physical-book texture.
- Modified `models/item/master_grimoire.json` uses `forge:separate_transforms` to combine physical world/hand model and GUI model.
- `src/main/java/com/blueeyespark/schoolequipment/client/GrimoireCurioClientSetup.java` registers `SpellBookCurioRenderer` for the Master Grimoire when equipped.

**Migration action:** review/cherry-pick this *complete asset + renderer set together*, after confirming that Forge/Curios/modern Iron runtime signatures work, preserving later 3D-book art/pose improvements and the owner's VT7 visual reference where present. Do not replace a superior later visual with an experimental prototype by default. Model, texture, renderer, inventory icon and in-game equip pose all require graphical acceptance.

### Distinguish three sources of truth
1. **Committed code:** most book logic is already shared.
2. **Separate prototype art:** physical Grimoire rendering can be lost across branches.
3. **Installed pack:** lockfile says `5.1.0-gateway.16-dev`; only runtime testing tells which code and assets actually shipped.

Preserve the owner upgrades during reconciliation, and record exact diff/acceptance for `GrimoireRelicShop`, physical models, book menus, network packet IDs and save migrations. The latest installed GPT reference visual set is now transplanted and packaged in Gateway17. That installed reference is newer than the distinct prototype assets listed above. See the current reconciliation and verification receipt for exact scope and remaining playtests.
