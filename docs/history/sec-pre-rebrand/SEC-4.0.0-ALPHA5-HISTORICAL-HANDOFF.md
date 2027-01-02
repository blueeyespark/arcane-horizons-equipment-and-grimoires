> **Historical SEC source record — archived January 1–2, 2027.** Original text preserved below. This is not today's development instruction, balance approval, or verification of runtime claims. Refer to [archive overview](README.md) and current Arcane Horizons roadmap.

# SEC 4.0.0 Alpha 5 — COMPLETE VS CODE HANDOFF

## 0. What this project is
Continue **School Equipment Complements (SEC)** on Minecraft 1.20.1 Forge. This is not a clean-room replacement and must not be redesigned into an unrelated magic mod. The working behavioral baseline is `reference/SEC-3.5.7-working-baseline.jar`. Reconstruct/preserve V1 behavior while adding the systems below.

SEC has two jobs:
1. Be an expansion for **Iron's Spells 'n Spellbooks (ISS)**.
2. Be a compatibility/interoperability bridge for the wider ISS addon ecosystem.

The user loves ISS and wants one mod that makes a mixed ISS modpack feel coherent rather than a collection of addons that ignore each other.

## 1. Non-negotiable architecture rules
1. Minecraft target: **1.20.1 Forge** (MDK 47.4.23 in this workspace).
2. ISS is the required magic foundation. Use its normal schools, spells, spell containers, casting, mana, attributes and events wherever possible instead of replacing them.
3. Wind/Aqua/other ISS addons are optional. Never make them mandatory merely to support them.
4. SEC is a bridge. If two addons can be made interoperable safely, SEC should adapt them to a shared ID/API/data contract.
5. Never spoof another mod ID or bundle fake provider mods. The failed V2 attempted this kind of approach; do not repeat it.
6. Never hardcode the final number of schools. ISS has 9 base schools; Wind and Aqua are known addon examples, but future addon schools must be allowed.
7. Never hardcode the number of learned spells on a page. Addons may add more spells to existing schools.
8. Persist `ResourceLocation` IDs and vanilla NBT, not live classes from optional addons.
9. Missing optional addons must make their content dormant/unresolved, not intentionally erase saved pages/spells/source books.
10. Isolate addon-specific work in adapters. A broken addon adapter must not take down bridge core.
11. Prefer standard ISS interfaces/registries/events, Forge events, tags and data-driven mappings. Mixins are a last resort and must be narrow.
12. Never silently report success. Compile, launch/test, and report what was actually verified.

## 2. Master Grimoire product design
The Master Grimoire is the endgame multi-school spellbook shown in the user's reference images.

### Pages
- One dynamic page per school.
- Base ISS schools become pages.
- Addon-created schools become pages when detected/registered.
- Installing another compatible school later must not require an SEC code update when standard ISS APIs are sufficient.
- Page order should be stable but extensible. UI eventually supports icons/backgrounds supplied by adapters.

### Unlimited library vs active casting loadout
- Each page owns an **unlimited learned-spell library**. Do NOT model the page as a fixed normal spellbook slot array.
- Each page also owns a smaller **active loadout** used for normal ISS casting/spell wheel integration.
- UI must scroll/search/filter the unlimited library.
- Active loadout size should ultimately derive from balance/config/book progression rather than limiting learned storage.
- Switching page changes which loadout is materialized/exposed to ISS casting.

### Binding/merging must be non-destructive
When combining a spellbook with the Master Grimoire:
- Preserve the complete incoming ItemStack NBT snapshot.
- Read every spell, its resource ID, school and level.
- Route each spell by the spell's actual school. A single incoming book may touch multiple pages.
- Merge into the unlimited learned library.
- Duplicate spell rule: **highest level wins**. Never downgrade.
- Do not delete unrelated Master data.
- Do not consume the player's source book until a binding transaction has succeeded.
- Failed/unknown/zero-page imports leave the source untouched.
- Empty school books must still be bindable when an adapter/tag/data hint identifies their school.

### Upgrading after binding
A player may bind a low-level spell and upgrade it later. Therefore:
- Stored spells are not frozen snapshots.
- Upgrade paths must update the Master library monotonically.
- Re-inscribing/importing a higher-level version upgrades the stored level.
- Importing a lower level never reduces it.
- Later integrate ISS's actual inscription/upgrade flow so upgrading can happen naturally, not only with SEC debug commands.
- Refresh the active casting container when a loaded spell's level changes.

### Upgrading/replacing source books/pages
- A player may bind a lower-tier school book and later obtain its better/highest-tier book.
- They must not remake the Master Grimoire.
- Add/replace/upgrade page-source metadata while retaining all learned spells and their levels.
- Source-book bonuses require a clear merge policy before release (see stats section).

### Page switching
- Current prototype cycles pages; final design needs deliberate page selection UI/keybind.
- Switching is not intended to be instant/free in combat.
- Planned: page-turn/channel time, interruption handling and configurable cooldown.
- Planned risky-switch/misfire mechanic: casting/forcing a switch/taking damage during transition may cancel, spend mana, damage caster, or misfire. It must be understandable and configurable, not arbitrary unavoidable punishment.

## 3. Addon compatibility bridge
Build generic discovery first, named adapters second.

### Generic compatibility
- Discover standard ISS spell containers and spells through ISS APIs.
- School comes from the spell/school registry ID, not a fixed SEC enum.
- Addon spells added to an existing ISS school belong on that existing page automatically.
- New addon school IDs produce new pages.
- Spellbook-like items should primarily use ISS interfaces/tags/capabilities; registry-name guessing is fallback only.
- Provide SEC-owned data-driven hints for unusual addon books: book ID/tag -> school ID, optional icon, attribute mappings, special handling flags.
- Use `required:false` entries in optional tag data where appropriate.
- Maintain an adapter registry so other developers can integrate without SEC hardcoding their Java classes.

### Known optional addons
- **Wind**: user has/knows an ISS addon that adds Wind. Existing V1 referenced `wind_spellbooks`; verify actual installed mod ID/version before final adapter.
- **Aqua**: user has an addon that adds Aqua. V2 was a failed attempt at compatibility. Existing scaffolding references `traveloptics`; verify against the actual JAR the user supplies. Do not assume this is permanently the correct Aqua provider.
- More addons will be researched/supplied later. Some may only exist for 1.21.1. Do not copy/redistribute them. A 1.21.1 addon requires a real permitted source-level port to become a 1.20.1 addon; compatibility concepts may still inform SEC.

### Cross-addon bridge goal
Compatibility is broader than Master Grimoire pages. Where technically valid, normalize:
- school recognition
- spell recognition
- spellbook recognition
- school power/amplification attributes
- school resistance attributes
- recipes/tags/ingredients that should accept equivalent addon content
- spell upgrades/inscription
- equipment bonuses that refer to schools
- UI labels/icons when adapters provide them
Do not force compatibility where semantics conflict. Log unsupported cases clearly.

## 4. Existing SEC/V1 content that must be preserved/reconstructed
V1 class inventory is in `reference/V1_SEC_CLASS_INVENTORY.txt`. It includes:
- `SchoolSpellBook`
- `StormboundCodexItem`
- Eldritch armor + model/material/tooltips
- accessory slot upgrade
- addon compatibility
- orb anvil/attribute/type mixins
- orb limits/upgrades/tooltips
- creative tab

Do not delete working V1 functionality just to get Master Grimoire running. Reconstruct one subsystem at a time and compare behavior with V1.

## 5. Existing SEC design ideas to retain while reconstructing
These are project requirements from the existing mod work and may not all be present in Alpha 5 source yet.

### Upgrade orbs
- Remove the old tiny/global orb limit; compatible orb types can coexist on a piece.
- Magic-school upgrade orbs can scale that school's amplification to **+100%**.
- On reaching +100% for a magic school, grant **+50% resistance to that same school** (named `<school> spell resistance` or equivalent localized presentation).
- Mana and Protection orbs can scale to **+350%**.
- Mana/Protection do NOT receive the +50% school-resistance milestone because they are not magic schools.
- Protection has its own resistance behavior/stat and must not masquerade as a magic-school milestone.
- This system must eventually understand addon schools dynamically rather than a hardcoded list.

### Existing/custom books and armor
- Preserve/reconstruct the existing custom school books and Eldritch equipment from V1 before redesigning balance.
- The Master Grimoire should be able to absorb/use compatible SEC books just like ISS/addon books.
- Source book stat inheritance needs a balance policy. Do not naïvely add every bonus multiplicatively and create absurd stacking.

### Existing custom/pinnacle spells
The broader SEC project has custom/pinnacle spell work. Preserve existing IDs/data when reconstructing so old worlds do not lose them. Do not make Master Grimoire ownership automatically unlock every spell; learned/obtained spell progression should remain meaningful.

## 6. Alpha 5 bones already implemented
- `GrimoireData` format 3: dynamic page NBT, source snapshots, unlimited learned spell map, active school, per-page active loadout, unresolved marker.
- `GrimoireLoadoutService`: separates unlimited library from bounded casting selection.
- `IronSpellContainerAdapter`: single direct boundary for reading ISS spell-container data.
- `IronSpellSnapshot`: SEC-owned immutable representation of imported spell data.
- `GrimoireImportService`: routes real spells to actual school IDs; supports empty-book school hints.
- `BookSchoolHints`: ID-only registry for unusual/empty books.
- `GrimoireBindingTransaction`: preview/commit boundary concept; failed imports must not consume source.
- `GrimoireUpgradeService`: monotonic stored-level upgrades.
- `IronSpellBridge`: dynamic runtime school/book discovery scaffold.
- `MasterGrimoireItem`: basic active-page cycle prototype.
- `/sec` debug commands.
- V1 assets/resources and V1 reference JAR are retained for reconstruction comparison.

## 7. Immediate VS Code implementation order
### Gate A — make it compile correctly
1. Put exact runtime dependency JARs in `libs/` or configure legitimate Maven repositories: ISS 1.20.1 version matching the target pack, Curios, GeckoLib and any required Iron's library dependency.
2. Do NOT assume `>=3.15.6` API compatibility. Pin/test the exact pack version first; later widen ranges only after matrix tests.
3. Compile. Fix all compile errors before adding features.
4. If ISS changed method names/signatures, modify `IronSpellContainerAdapter` rather than leaking API-specific changes through core.
5. Run client and dedicated server smoke tests.

### Gate B — real Master Grimoire casting
6. Confirm the exact ISS `ISpellContainer` API for the pinned version.
7. Implement an adapter that materializes the selected page's active loadout into the format ISS expects for casting.
8. Preserve spell IDs + levels + lock state where meaningful.
9. Never expose the entire unlimited library to the spell wheel at once.
10. Ensure only the selected page/loadout is castable.
11. Refresh materialized data after page switch, loadout edit or spell upgrade.

### Gate C — safe binding UI/recipe
12. Build a server-authoritative binding menu/recipe around `GrimoireBindingTransaction.preview`.
13. Show pages/spells that will be added/upgraded before commit.
14. Commit output and consume source only after successful validation.
15. Support empty recognized high-tier school books.
16. Reject Master-into-itself recursion and pathological nested source snapshots.
17. Add NBT size/depth safeguards without deleting legitimate data.

### Gate D — Master Grimoire UI
18. School tabs/pages generated dynamically.
19. Search/filter/sort learned spells.
20. Scrollable spell library; no fixed learned capacity.
21. Active loadout editor with clear slot count.
22. Display level, school, source/addon namespace and unavailable/missing-addon state.
23. Page selector should gracefully handle dozens of schools.
24. Do not assume every addon supplies SEC-specific textures; provide a neutral fallback icon/page theme.

### Gate E — bridge/adapters
25. Replace name guessing with interfaces/tags/adapter data wherever possible.
26. Implement reloadable JSON/data definitions for book->school and compatibility mappings.
27. Add generic addon diagnostics command showing detected schools, spellbooks, spells and unresolved IDs.
28. Then implement verified Wind adapter.
29. Then implement verified Aqua adapter using the user's actual addon JAR.
30. Add pairwise compatibility patches only where generic bridge behavior is insufficient.

### Gate F — V1 reconstruction
31. Reconstruct `SchoolSpellBook` and custom books.
32. Reconstruct Eldritch armor/model/material/tooltips.
33. Reconstruct accessory slot upgrade.
34. Reconstruct orb limit/attribute/anvil behavior with the intended 100%/50% and 350% rules.
35. Reconstruct creative tab and remaining compat behavior.
36. Compare recipes/assets/IDs against V1 to protect old saves.

## 8. Required regression matrix
Automate where practical; otherwise maintain reproducible manual test notes.
- ISS only.
- ISS + SEC.
- ISS + SEC + one addon.
- Each supported addon individually.
- Wind + Aqua + SEC.
- All supplied supported addons together.
- Add addon to existing world.
- Remove optional addon from existing world: SEC data remains dormant, world does not crash because SEC serialized addon classes.
- Reinstall addon: page/spells become usable again.
- Dedicated server startup and player join.
- Existing V1 world/items migration.

### Master Grimoire regression cases
- Fireball L1 + Fireball L4 => L4.
- Existing L5 + incoming L2 => remains L5.
- Low-level bound spell can later become higher level.
- Multi-school source book => correct separate pages.
- Addon spell in base Fire school => Fire page, not a fake addon page.
- New addon school => new page.
- Empty recognized school book => page unlock/source upgrade.
- Unknown book => no source consumption.
- Duplicate source import => no duplicate destructive data.
- Missing addon => IDs/NBT retained.
- Page-source upgrade => learned library unchanged.
- Active loadout contains only learned spells.
- Unlimited library can exceed normal casting-slot count.

## 9. Data/migration rules
- Treat `SEC_MasterGrimoire.Format` as a schema version. Never just bump it without a migration path once public test worlds exist.
- Preserve unknown keys where possible.
- Never convert missing registry IDs to air and then save over the original snapshot intentionally.
- Keep old SEC item registry IDs stable unless a remap is explicitly provided.
- Back up test worlds before migration tests.

## 10. Performance/safety
- Do not scan every registry every tick. Refresh bridge indexes at controlled lifecycle/reload points.
- Cache adapter resolutions by resource ID and invalidate on reload.
- Server is authoritative for binding, loadout edits and upgrades.
- Client UI may preview but cannot authoritatively mutate stored spell levels.
- Validate packet sizes/counts and resource IDs.
- Avoid storing the same huge source NBT repeatedly for every spell; source snapshots belong at page/source level.

## 11. Definition of the first genuinely testable milestone
Do not call it test-ready until all are true:
- project compiles against pinned dependencies;
- client reaches title screen and creates/loads a world;
- dedicated server boots;
- Master Grimoire can be obtained;
- at least one real ISS book imports without losing its spell levels;
- imported spell can be put in an active loadout;
- selected page can cast through ISS normally;
- reimporting a higher-level spell upgrades it;
- failed import does not consume source;
- save/reload preserves pages, source data, learned levels and active loadout.

## 12. Do not do
- Do not replace ISS's entire casting system.
- Do not cap learned spells because vanilla/ISS spellbooks have a slot count.
- Do not hardcode exactly 9/10/11 schools.
- Do not require Wind/Aqua.
- Do not copy another addon's code/assets into SEC without permission/license allowing it.
- Do not port a 1.21.1 binary by renaming/changing metadata. A backport is source-level work with permission.
- Do not consume source items before a successful server-side transaction.
- Do not erase unresolved addon data.
- Do not use V2's fake dependency/provider approach.

## 13. Working philosophy
Generic first, adapters second, hacks last. Preserve player data over convenience. Preserve V1 behavior until intentionally changed. Every compatibility fix should make the ecosystem more composable rather than creating another hardcoded dependency pair.
