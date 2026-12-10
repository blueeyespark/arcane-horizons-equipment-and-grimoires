## 5.6.203

- Observe every registered native school through a shared older/newer Iron metadata adapter, including actual power/resistance attributes, focus tags, damage type IDs and exposed learning/loot flags.
- Replace hardcoded school attribute-name guesses with registry observations. Preserve registered IDs and native aliases separately; unknown historical flags remain unknown.
- Expose read-only native school diagnostics through /arcane_horizons compatibility schools <school_id>, protected by the existing Index access rule. Native casting hooks and server/player progression remain authoritative.
- Add shared cross-version school identity, unusual naming, immutable snapshot and broken-field isolation checks.
- Fresh modern verification: 1,834 content tests and 28 native tests on each of four other targets. Historical backend-only probes: 13 tests on each 3.4 release. Full historical mod support and client/multiplayer acceptance remain pending.
- Native addon jars, artwork, storage UI, protocol 88 and schema 3 are preserved.

## 5.6.202

- Read exact native orb attributes, amounts and modifier operations through one detached adapter for modern datapack and historical Java registries.
- Route the live orb balance benchmark through this adapter. Skip invalid modifiers with explicit rejected IDs; never consult a stale cache or mutate native definitions.
- Add exact-value, immutable-snapshot, malformed-modifier isolation and historical identity regressions.
- Fresh modern release fixtures: 1,832 content tests and 26 integration tests on each of four additional targets. Historical backend probes: 11 tests on each of Iron 3.4.0 and 3.4.0.11. Historical full-mod support remains unfinished.
- Full-pack client and multiplayer acceptance remain pending. Artwork, storage UI, protocol 88 and schema 3 remain unchanged.

## 5.6.201

- Expand native portability coverage to 24 actual integration tests, including orb application, failed/stale commissions, anvil investment, native reagent discovery and loot loading.
- Discover native reagent examples on older supported Iron releases through their real registered orb items when the native definition has no container template. Preserve exact live identities and leave definitions with no actual reagent unavailable.
- Keep the crypt loot override loadable when a version-specific native reward is absent; retain native loot count functions when present.
- Check native Iron/IronsLib dependency ranges before launching compatibility profiles. Modern Iron requires Forge 47.4.0 or later; historical 3.4 tests remain separate backend probes.
- Fresh source-matched fixtures cover Iron 3.15.0, 3.15.2, 3.15.6 and 3.16.3 across Forge 47.4.0, 47.4.10 and 47.4.28. Full client and multiplayer acceptance remain pending.
- Artwork, storage UI, protocol 88 and storage schema 3 remain unchanged.

## 5.6.200

- Validate saved investment before native anvil orb recipes run. Malformed structures/counts, overflow, excessive maps and removed definitions cannot become a partially rewritten upgrade output.
- Cancel unsafe orb previews without changing either input. Reset rejection state for valid replacement equipment; preserve other native anvil recipes.
- Added four real-menu regressions covering malformed data, mixed removed/native investment, replacement previews and a cold native cache.
- Verified fresh primary content, Forge 47.4.28 expanded, and minimum-Iron core fixtures separately; full client profiles remain pending.
- Full historical Iron 3.4 support and full-pack client acceptance remain pending. Artwork, storage UI, protocol 88 and schema 3 are unchanged.

## 5.6.199

- Explicit orb identities resolve only against the available live registry. Removed or malformed definitions cannot fall through to a different guessed orb or stale server cache.
- The native anvil redirect resolves its reagent slot and rejects unresolved server identities before accepting a cached native holder.
- Commission upgrades now stage native changes and provenance on a copy, validate existing investment, and commit only if the destination is unchanged. Failure leaves no partial investment.
- Bounded commission requests, non-finite amount filtering and native limits for unclassified orb types prevent invalid output.
- Five regressions cover removed definitions, unavailable registries, interrupted/stale commits, native count persistence and unresolved existing investment.
- Full historical Iron 3.4 support and full-pack gameplay remain pending. Artwork, storage layout, protocol 88 and schema 3 are unchanged.

## 5.6.198

- Added bounded immutable installed-orb evidence across native modern and historical Iron API families, retaining exact addon definition IDs and counts.
- Connected Relic Appraisal to this reader after existing serialized-data validation. Unknown identities, negative counts and total overflow are rejected without rewriting item data or foreign caches.
- Added modern registry-wide and historical installed-orb tests. Full historical mod support remains unfinished; minimum Iron stays 3.15.0.
- Full-pack client gameplay, spell effects and multiplayer acceptance remain pending. Artwork and storage layout are unchanged.

## 5.6.197

- The live Iron datapack orb registry now determines adaptive upgrade limits without stale compatibility-cache entries.
- Missing modern registries reset the benchmark to baseline; non-finite orb amounts cannot raise it.
- Two regressions cover cache isolation and missing-registry reset while preserving native registry/cache ownership.
- Full historical Iron 3.4 support remains unfinished. Minimum Iron stays 3.15.0. Full-pack client gameplay and visual acceptance remain pending.

## 5.6.196

- Connected product orb discovery to a shared native registry reader for modern datapack orbs and historical Iron 3.4 Java registrations, including addon IDs.
- Preserved native registry ownership, immutable discovery results and the current modern balance callback. Missing modern registries cannot fall back to stale compatibility caches.
- Added two modern product regressions and two historical orb regressions alongside the five existing container checks.
- Full Iron 3.4 orb application/equipment support remains unfinished. The full mod minimum stays Iron 3.15.0; historical test packs do not contain the full mod.
- Artwork, storage layout, protocol 88 and schema 3 are unchanged. Six-pack client/gameplay and multiplayer acceptance remain pending.

## 5.6.195

- Added a native container reader/writer supporting both historical mutable SpellData containers and modern SpellSlot containers without directly linking modern-only slot classes.
- Staged native writes preserve exact levels, locks, count and unrelated item data; changed destinations reject stale commits. Loadout sanitation now happens before the writer snapshot.
- Fixed buyback inspection of native lazily initialized book capabilities by quoting copies rather than changing owned items.
- Added five native container transaction regressions, plus an isolated historical-backend probe. The full mod's Iron minimum remains 3.15.0: legacy orb/equipment APIs are not backported yet.
- Expanded the optional integration fixture with Geomancy Plus, Ashen Grimoire, Hazen N Stuff and Elemental Synergies and their native libraries. Elemental Synergies' undeclared Familiars Lib dependency is retained in the failure evidence.
- Added exact native content registration, every-level import/loadout, synthetic mastery record and native orb checks. These do not certify ritual/effect/set mechanics.
- Added guarded equipment ownership policies for Hazen and Elemental Synergies without inventing numerical conditional bonuses.
- Added read-only multi-pack Forge/Iron cohort reports. The five new profiles are empty; their Forge settings were not changed.
- Artwork, storage layouts, protocol 88 and schema 3 remain unchanged. Full client/multiplayer acceptance remains pending.

## 5.6.194

- Expanded the declared Iron minimum from 3.15.6 to 3.15.0 after successful isolated runtime tests.
- Six native interoperability checks passed separately on Iron 3.15.0 and 3.15.2 with Forge 47.4.0 and no IronsLib.
- Made the fixture's IronsLib dependency optional for releases that do not require it; modern defaults remain unchanged.
- All 1,803 expanded regressions passed on Forge 47.4.10 with Iron 3.16.3.
- Audited official Iron 3.4.0 and 3.4.0.11: eight directly imported newer API types are missing. These versions remain unsupported pending a separate legacy backend. Their Forge ranges are not new certified support.
- Artwork/storage layout, protocol 88 and schema 3 remain unchanged. Full-pack/client acceptance remains pending.

## 5.6.193

- Repaired 58 ResourceLocation factory calls that could not compile on older Forge 47.x.
- Added isolated core-version fixtures and strict completed-test evidence with exact source/version records.
- Six core checks pass on Forge 47.4.0 with Iron 3.16.3/Lib 2.2.0 and Iron 3.15.6/Lib 1.1.0.
- All 1,803 expanded regressions pass on each of Forge 47.4.10 and 47.4.23; documented fixture exclusions remain.
- Forge 47.2.20 compiles our source, but the tested native Iron/Lib require 47.4.0. Historical Iron before 3.15.6 still requires separate adapters and validation.
- Book artwork, storage layout, protocol 88 and schema 3 remain unchanged. Full-pack client/multiplayer acceptance remains pending.

## 5.6.192

- Native Iron spell registry namespaces now receive conservative compatibility catalog visibility even without a hardcoded addon entry; explicit policies retain priority.
- Added explicit metadata/ownership policies for uncovered addons, including Eclipse/Eldritch Arcana and several equipment, casting and progression integrations. Policy-only entries do not claim full adapters.
- Expanded the local integration runtime with new native spell providers, Covenant 1.0.3/library and Spell Atlas 1.91.1. Existing all-spell-level, catalog, loadout, orb, recipe and equipment checks run against the expanded registry.
- Refreshed the native school census after Iron configuration handlers, audited Atlas 1.91.1 school alternatives, and made attribute previews respect installed native caps.
- Added seven targeted regression tests and retained native namespace coverage evidence. All 1,803 required tests passed.
- Retained Void Manifestations' dedicated-server client-class startup failure and isolated it only from the fixture; live full-pack/client/combat acceptance remains pending.
- The expanded suite also passed all 1,803 tests on Forge 47.4.23, with identical spell coverage. Forge 47.4.0 cannot load the selected Atlas, Tempest Almanac and Mysterious Spells versions because they require 47.4.10+.
- Original book artwork/storage layouts and protocol/schema remain unchanged.

## 5.6.191

- Applied 47 exact optional Buyback exclusions for reviewed operator controls and Numismatics currencies/account or identity cards.
- Preserved ordinary loot/material eligibility, equipment salvage and purchase refund values. No name-based blanket rule or speculative new prices.
- Added five regressions, including a loaded registry default-stack quote census with read-only NBT checks and retained runtime evidence.
- All 1,796 required tests passed. Shared facing-page layout remains at 48 non-storage screens; live rendered and multiplayer acceptance remain pending.

## 5.6.190

- Expanded ordinary registered item Buyback to a modest 1 Insight per item, including rotten flesh, blocks, crops, food and materials.
- Preserved existing equipment salvage and proportional receipt refunds; malformed/unknown/zero receipts do not gain a fallback refund.
- Protected Insight crystals and inventory-bearing containers; added the buyback_excluded datapack item tag.
- Updated appraisal and shop wording. Exact-slot, fingerprint, quote and full-balance checks remain authoritative. Selling consumes one item per Shift-click.
- All 1,791 required regressions passed, including eight new cases. Original assets/storage layouts unchanged. Live full-pack and multiplayer acceptance remain pending.

## 5.6.189

- Buyback refreshes on native inventory changes and clears the old selection. Local exact-stack preflight disables missing, moved or changed items before checkout; original server financial checks remain authoritative.
- Planned-item shopping retains its originating plan as the return destination, including locked-feature cancellation. Returning refreshes plan counts.
- Sorting changes only the active catalogue. Type/provider/sort controls appear only in modes that use them; native row order is explained elsewhere.
- Added six regression cases for copied/moved/counted/damaged/renamed/NBT-mutated stacks and exact local sale preflight. All 1,783 required regressions passed.
- Shared book layout remains complete at 48 compact screens. Original artwork and storage layout classes, protocol 88 and storage schema 3 are unchanged. Live rendered and multiplayer acceptance remain pending.

## 5.6.188

- Converted the final wide Index section: Insight Shop now uses Archive-sized facing pages, four offers per catalogue page, explicit selected-offer checkout and a separate options/services spread.
- Retained inscriptions, relics, commissions, buyback, slot undo, native villager inputs and the Insight alternative, with original server validation and quote identities. Added generation/revision/painted-row guards in the compact client.
- Routed catalog, market, slot, wishlist and book replies to the compact shop; child services return to their original shop. Returning refreshes quotes, selected offers pause automatic refresh, and book replies preserve the browsed school.
- Native item tooltips, stack counts, filters, denominations, journal, wishlist, reputation, special orders, barter and storage-upgrade access remain available. Direct planned-item and Archive checkout links open the compact shop.
- Structural book conversion is complete: 48 compact screens with no pending wide book routes. Final rendered polish/input/multiplayer acceptance remains pending; storage alone is exempt.
- All 1,777 required server regressions passed. Original artwork and storage layout classes compare unchanged. Protocol 88 and storage schema 3 are unchanged.

## 5.6.187

- Converted all eleven remaining standalone wide editors into Archive-sized facing pages: cases, bestiary, cartography, discovery library, cooperative contracts, mentorship, expedition journey, practical trials, support lessons, training chamber and research contracts.
- Added compact Field Notes, Relic Ledger and Index Spell Archive. Full records use numbered readers. Source provenance opens a school that actually recorded it. Concealed archive identities remain hidden; existing Archive handles casting, upgrades and refunds.
- Preserved original server requests, snapshot correlation, revisions, selection validation, consent, claim confirmation and payments. Repaired the Training Chamber reply receiver during conversion.
- The structural audit inventories 47 compact screens and 319 literal controls. Main Insight Shop is the final pending wide legacy section; storage alone is exempt. Whole-book/live visual completion is not claimed.
- All 1,777 required server regressions passed. Original assets and storage layout classes compare unchanged; protocol 88 and storage schema 3 are unchanged.

## 5.6.186

- Rebuilt Casting Loadout with compact profile/available/equipped views, all 12 saved profiles, explicit apply and confirmed deletion, server snapshot refresh and original packet/revision validation.
- Converted Equipment Planning, Saved Plan Gear, Research Trophies, Showcase, Research Leads and Personal Places into bounded facing pages. Personal Places keeps a separate map view; Lead and report text uses full page turns.
- Overview shortcuts now use the compact schools page. Research Leads resolves its owning book through compact parents for Build Planning links.
- Strengthened route/snapshot wiring audits. Structural coverage is 33 compact screens; 11 deeper screens and four legacy Index sections remain required work. Storage alone is exempt. Live rendered acceptance remains pending.
- All 1,777 required tests passed. Protocol 88, storage schema 3, original assets and storage layout classes remain unchanged.

## 5.6.185

- Rebuilt Source Library, Statistics and Advancement as Archive-sized facing-page readers; Source Library shortcuts route to the replacement and retain all taught inscriptions.
- Rebuilt Build Planning with separate management and target-entry controls, four-row target pages, retained server checks, confirmed deletion and all existing planning tools.
- Integrated compact saved-plan/target browsers, build preview, material preview, spell guide, orb-goal picker, barter, special orders, reputation, trade journal and wishlist pages.
- Structural coverage: 26 compact screens; 17 deeper screens and five legacy Index sections still require conversion. Storage is the sole exception. Live visual acceptance remains pending.
- All 1,777 required tests passed; production Mixin, release wiring, unlock coverage and compact-control audits passed. Protocol 88, storage schema 3, assets and storage layout classes remain unchanged.

## 5.6.184

- Converted Spell Notebook, Native Reactions, Shared Library, received-observation reader, Index milestone and feature-unlock checkout to the shared compact Archive frame.
- Four-entry facing catalogs and whole-page report turns keep all records reachable without shrinking a wide dashboard. Search and editing controls remain on the contextual left leaf.
- Retained exact painted selection IDs, snapshot/revision checks, note normalization/conflict handling, sharing quota, Shift confirmation and prerequisite/payment rules. Native reaction discovery stays separate from observed cast sequences.
- Shared purple/gold selected-tab rendering now covers Chapters, Notebook and Library. Paging/search/view changes invalidate stale row actions; dirty Notebook notes block shortcuts to other readers.
- Added the mandatory book visual standard and a Gradle check audit. It inventories 11 compact screens, 29 unfinished wide editors and eight legacy Index sections, and checks 60 literal control rectangles. Storage is the sole intentional layout exception.
- All 1,775 required regressions passed. Protocol 88, storage schema 3, original assets and storage layout classes remain unchanged. Whole-book visual conversion and live input/multiplayer acceptance remain unfinished.

## 5.6.183

- Rebuilt Grimoire Chapters, Relic Appraisal, Artifact Restoration and the shared full-report reader inside the same compact Archive book frame and display scale.
- Chapter selection, cross-chapter search and contextual copy occupy the left leaf. Four icon links at a time occupy the right leaf, with bounded page turns and retained chapter position.
- Appraisal separates gear search/instructions from a four-item facing-page catalog. Original server row identifiers and painted catalog tokens remain required for selection; searching/turning clears stale hit areas.
- Restoration separates preparation and live payment summary from paged requirements. Original exact-item quote, expiry, balance/material and Shift-confirmation checks remain.
- Frozen full reports flow across both leaves. Whole-spread turns replace line scrolling, including a short final spread that does not repeat earlier text. All text remains reachable through arrows, keyboard and wheel.
- Eight new regressions cover report/catalog coverage, shrinking lists, leaf/control boundaries, restoration instruction reachability, scaled pointers and large pagination. Structural unlock audit now includes screens inheriting the compact base.
- Protocol 88, storage schema 3 and original assets unchanged. Other dense editors still need compact redesign. Live rendered/input and multiplayer acceptance remain pending.

## 5.6.182

- INDEX now opens inside the same compact 392x286 book shell and display scale as Archive/Progress. All three use one shared frame renderer.
- Added four actual contents pages for all 27 destinations, contextual left-page descriptions, lock status and previous/next controls. Arrow/Page keys, Home/End and wheel browsing turn the contents pages.
- Overview pages recorded schools four at a time. Selecting a school returns to its Archive through the existing class-selection path.
- Freshly unlocked books queue the compact Index until their Master screen is initialized. Existing wide editors retain their controls and return to the compact Index. Build Planning now separates its visual return screen from its owning Master screen; its shop shortcut still opens the intended catalog.
- Nine new regressions cover destination reachability, empty final rows, page clamps, leaf/control bounds, school pagination, Archive-matched viewport/pointers and the Index access map.
- Protocol 88 and gameplay/storage schemas are unchanged. Dense editors still need individual compact/paginated redesign. Live visual, input and multiplayer acceptance remain pending.

## 5.6.181

- Rebuilt the main Index Overview as two equal-width leaves: full-width contents links on the left, summaries/school selection/build-planning on the right. Added centered book headings, ornamental rules, lighter contents rows, readable lock labels and retained full-detail hovers.
- Moved Plan a build beneath the school list and reserved a separate pending-feedback band. Long school counts remain bounded; their exact values remain readable on hover.
- Unified the painted and interactive Index layout coordinates. Corrected drag targets for source/archive/relic left-column scrollbars and the right-side tracks throughout the Index.
- Eight new regressions cover equal leaves, contents reachability, preserved dense-page width, row/track/return separation, school selections, planning/feedback bands and scrollbar origins.
- The wider dense workspaces retain their current room for controls; further individual redesign and live visual/input acceptance remain pending. Protocol 88, native gameplay and saved storage data are unchanged.

## 5.6.180

- Rebuilt the chapter directory as a contextual open-book spread: chapter selection/search/introduction on the left, icon destination entries and page turns on the right.
- Preserved cross-chapter search, per-chapter page memory, return paths and all existing destinations. Compact windows retain the former layout instead of cramped two-column text.
- Five new regressions cover entry bounds, gutter/footer clearance, chapter/search separation, compact hit areas and reachability across page turns.
- The 5.6.179 facing-page full-text reader and local book-framework audit remain included. Dense Index operating pages still need individual redesign; live visual/input acceptance remains pending. Protocol 88, gameplay and storage schemas are unchanged.

## 5.6.179

- Audited the read-only books reference profile: seven jars inventoried, six targeted Patchouli/Modonomicon screen classes inspected, guide definitions and page textures reviewed. No foreign artwork, code or dependencies added.
- Full-text details now use balanced facing pages with left-to-right text flow and whole-spread navigation. Narrow windows retain a single readable page; the shared paper/binding and existing reading controls remain.
- Five new regressions cover text/page bounds, gutter and footer separation, reading order, narrow fallback, spread turns and offset/resize limits.
- Original 25 supported cores remain built; #26/#27 remain partial. Dense Index and chapter-directory layouts still need individual redesign. Live visual/input acceptance remains pending. Protocol 88 and saved gameplay/storage data are unchanged.

## 5.6.178

- Unified the Archive, Progress, Index and deeper page frames around shared parchment leaves, inset page edges, fold shadows and stitched purple/gold binding. Existing cover/ribbon choices remain active.
- Replaced the Index dark sidebar with a readable parchment contents leaf facing its working page. Contents rows, record text, scrollbar and return control use the book palette.
- Retained existing control coordinates, content widths, scaling, selection/scroll handling and service access. Long reports and storage terminals keep their existing usable layouts.
- Full regression, production Mixin and wiring/unlock results accompany this package. No gameplay, storage or protocol changes; protocol 88 remains required. Live visual/input acceptance remains pending.

## 5.6.177

- Added draggable, scaled reading rails and Page Up/Down, Home/End navigation to 21 deeper reports. Planning report offsets retain their existing per-tab state; text fields retain editing keys.
- Improved bounded footer messages on 24 pages, full clipped-fact hover access, summary fact bands, report headings, contract/orb row presentation, report surfaces and section breadcrumbs.
- Storage supports row-based keyboard paging, protects header controls from long status labels and avoids header tooltips over side cards. Crafting hints distinguish zero, one and multiple matching recipes.
- All 1,740 required tests passed. Nine new regressions cover drag/track bounds, short reports, resize/filter clamping, scaled coordinates, keys and archive paging. Production Mixin checks and wiring/unlock audits passed.
- Protocol 88 and storage schemas/payment rules remain unchanged; 47 existing assets are byte-identical. Live rendered/input, shader/recipe-overlay and multiplayer acceptance remain pending. Original 25 supported cores remain built; Storage & Workshop #26/#27 remain partial.

## 5.6.176

- Indexed metadata and public/protected API signatures across all 26 reference jars: 15,329 classes / 93,969 members with zero parse errors. Detailed behavior review remains the prior 51 selected classes; API breadth is not behavioral certification.
- Added recipe-position/next-choice control below the live crafting result. Compatible matching previews cycle without assembling output or spending ingredients; choices are bounded at 64.
- Alternatives must have the same native leftovers, including counts/tags. Pickup and Shift output revalidate the current recipe, enabled output and native remainder compatibility before native ResultSlot consumption.
- Native recipe-unlock rules, crafting events, remainders, input recovery and menu access remain enforced. Unsupported custom remainder behavior requires explicit integration.
- All 1,731 required GameTests passed. Protocol 88 is required for recipe-position synchronization; Archive schema 3 and the 19 repeatable capacity purchases remain unchanged. Live client and full-pack multiplayer acceptance remain pending.

## 5.6.175

- Expanded the read-only storage reference scan to all 26 jars/2,071 recipes and 51 selected storage, crafting, security, terminal and addon classes.
- Fixed Shift-withdraw to move the exact amount that fits native inventory, retaining remaining quantity and metadata in the archive.
- Added shared deposit acceptance planning and a trusted no-change simulation API. Deposit feedback distinguishes quantity, exact variety, metadata, unsupported data, stale revision and read-only storage.
- Added exact extraction commit for preplanned inventory delivery; short/oversized extraction cannot debit stock as a successful full plan.
- Partial deposits keep remaining cursor/inventory items. Empty quick-move slots do not trigger a misleading rejection.
- All 1,724 required GameTests passed. Existing visual catalog, repeatable upgrade prices, protocol 87 and Archive schema 3 remain unchanged. Live client/input and multiplayer acceptance remain pending.

## 5.6.174

- Rebuilt the storage expansion popup as a book-styled catalog showing all 19 repeatable sizes, selected-size highlighting and a separate server-quoted purchase preview.
- Clear current/after capacity, per-purchase price and available Insight; focused limits help and compact small-screen text keep details readable without obscuring the preview.
- Restyled terminal border, paper/slot surfaces, alternating rows, hover, scrollbar and inventory. Separate item/variant meters and result-range tooltips explain storage limits.
- Workspace card buttons now use shared Grimoire controls, centered labels, hover and gold drag handles. Click regions match painted controls and respect pending/disabled states.
- Nine disk/drive classes from installed RS, AE2, AE2 Things and ExtraDisks were inspected as design references. No foreign code/assets or runtime dependency was added.
- Existing additive pricing, saved capacity, item custody, protocol 87 and Archive schema 3 remain unchanged. All 1,716 required tests passed; live client visual/input and multiplayer acceptance remain pending.

## 5.6.173

- All 19 storage expansion sizes are repeatable, including 4K and 1G. Every purchase adds capacity at its fixed listed price; smaller expansions remain available after larger ones.
- Panel shows the addition and resulting capacity; current terminal meter/counts use the full additive total. Variant/metadata allowances grow with aggregate capacity and remain bounded.
- Archive schema 3 preserves schema 1/2 storage and previous paid capacity. Capacity and wire quantities use long counts, with a 1T account limit checked before debit.
- Stale/replayed revisions, insufficient funds, missing access/payment book and over-limit purchases do not spend Insight. Protocol 87 requires matching client/server builds.
- All 1,714 required GameTests passed. Live GUI/input and full-pack multiplayer acceptance remain pending.

## 5.6.172

- Permanent player/world Archive upgrades: 19 tiers from 4K to 1G items, with bounded variant/metadata growth. Small steps and large jumps charge the same cumulative difference.
- Compact server-quoted upgrade panel available through Storage Tools and Insight Shop, with Shift confirmation, current balance and replay/stale/access checks.
- Archive schema 2 preserves legacy schema 1 contents at starter capacity; unsupported data remains preserved read-only. Protocol 86 requires matching client/server builds.
- Opening capacity or service requirement overlays now preserves the underlying live crafting menu. Capacity labels and meter use the authoritative owned tier.
- Final isolated regression: all 1,708 required tests passed. Live GUI/input and multiplayer acceptance remain pending.

## 5.6.171

- Storage entry uses a single open-or-requirements request and separate bounded server pacing lanes, fixing the preview/unlock/open self-throttle.
- Smaller loading/requirements/retry dialogs; removed the large Ready-to-open interruption for owned storage.
- Clear sort labels, separate SYNC/close controls, toolbar-grid spacing, softer slot surfaces and a capacity meter.
- Aligned side-tab rails, separate saved tab/card positions, purple/gold card headers and reset-layout control.
- Failed native station-open notices appear in their card. Live crafting, custody, unlocks and storage data/capacity remain unchanged. Protocol 85.

## 5.6.170

- The Archive Crafting mini tab now contains real native 3x3 inputs and result slots in the same server menu as storage/player inventory.
- Uses native recipe assembly, enabled-feature checks, ResultSlot consumption/remainders/Forge crafting events and ordinary slot transactions. Shift output goes to player inventory.
- Closing/collapsing/returning inputs clears unclaimed previews and returns real ingredients; lost book/access blocks crafting, while close recovery remains available.
- Crafting slot projection follows the movable card; hover tooltips and carried stacks render above it. Crafting unlock popup returns to the live panel.
- Custom grid/panel clicks consume their corresponding release, preventing vanilla outside-container release from dropping a cursor stack.
- Protocol 85 is required because Archive container shape changed. No storage capacity/schema migration.
- Anvil/Smithing remain separate native menus. Ingredient drag-painting, recipe-overlay transfer, automatic storage ingredients and further workspaces remain unfinished.

## 5.6.169

- Storage opens to the aggregate item terminal after access confirmation; locked access uses a compact requirements popup over the current page.
- Centered storage grid/player inventory with independent movable, collapsible Tools/Crafting/Anvil/Smithing/Vault side cards; narrow windows use a modal with input isolation.
- Corrected scrollbar thumb/grab mapping and kept native workspace custody and prerequisite/payment checks.
- Re-inventoried the 26-jar storage reference pack, including AE2 15.4.12 / RS 1.12.4, and inspected 16 core subsystem bytecodes. No reference dependency or assets added.
- Simultaneous live workstation slots, enchanting/furnaces, storage-fed crafting and capacity upgrades remain future work.

## 5.6.168

- Keep Archive and Progress as the free base; preserve the existing 10-spell/four-Rank-5 Index milestone.
- Add 38 feature rules covering all 27 sidebar entries and their deeper tools, with explicit parent requirements, item OR Insight purchases and permanent per-player/world grants.
- Add an unlock page with server-confirmed status/balance, prerequisite navigation and an explicit open action. Locked entries remain visible. Overview follows Index access; Storage keeps its existing service purchases without a duplicate fee.
- Guard 46 Index packet types, deeper screen routes, inline market modes, upgrade-goal edits and Showcase edits. Keep base spell controls usable.
- Persist feature ownership by stable names; preserve unknown/malformed data read-only. Existing research, plans, purchases and storage remain retained.
- Restrict legacy give_master/test_spell debug commands to operators; apply feature requirements to ordinary-player Index inspection commands while preserving operator diagnostics.
- Protocol 84; clients/server must match. Live full-pack visual and multiplayer acceptance remains pending. Future storage/workstation features remain unfinished.

## 5.6.167

- Connect the existing Index spell/mastery milestone and workshop prerequisite chain to a shared unlock rule catalogue.
- Preserve the original item recipes, including one chest and eight amethyst for the vault. Offer explicit Insight alternatives: Vault 200, Crafting 150, Smithing 400, Anvil 400.
- Add an ITEMS / INSIGHT payment selector, server-confirmed balance and availability, and selected-price confirmation. No automatic fallback or double payment.
- Stage and validate addressed-book Insight debits before granting a service; reject stale revisions, insufficient funds, unsupported finance, wrong books and missing prerequisites without consuming items.
- Keep Insight payment to the carried/equipped addressed book. Lectern users can unlock with items; another placed book is not charged.
- Record new successful service unlocks in the Research Ledger. Owned services are not charged again; existing grants and stored items are retained.
- Protocol 83; all clients/server must match. Future workstation/capacity unlocks are not represented as shipped.

## 5.6.166

- Unlock the Arcane Index after 10 distinct learned spells and 4 distinct spells at individual Mastery Rank 5, as confirmed by the user.
- Keep the main Archive/Progress spellbook, source absorption, spell equipment and upgrades available before Index access.
- Add a milestone page with progress counters and refresh; new-world access is locked until earned. No automatic grandfathering is granted.
- Persist the earned Index grant per player/world so later refunds or replacement books do not remove it. No stored items or existing records are deleted.
- Guard Index-owned network requests on the server, including storage/Archive, shop, research and shortcut routes. Lectern pickup remains available while access is locked.
- Protocol 82: clients and server must match. No new capacity tier or workstation was added in this progression pass; #26/#27 remain partial.
- Add six progression regressions for exact thresholds, persistent ownership, malformed/future data preservation, learned versus discovered counts, wire grants and protected routes.

## 5.6.165

- Add a configurable, initially unbound Open Storage & Workshop shortcut for carried/equipped Grimoires, with live tooltip guidance.
- Ignore and drain gameplay shortcut presses while a menu is open so typing cannot bind books or change school pages.
- Consume Master Grimoire lectern offhand interactions instead of falling through to the vanilla book reader; synchronize inventory immediately after retrieval.
- Explain the separate Archive (4,096 items / 128 variants) and native 54-slot vault in the workshop.
- Add Creative/Survival lectern transfer, repeated interaction and ordinary-book isolation regressions.
- Protocol remains 81. No storage migration, capacity purchase, hopper automation or magnet upgrade is introduced.
- Tester-reported Creative duplication and transient reader require a repeat in the actual full pack; automated transfer tests do not reproduce every client/Creative picking path.

## 5.6.164

- Fix late archive replies reviving timed-out controls; require an explicit refresh after timeout.
- Echo actual server-applied query and sort state so throttled/stale replies cannot falsely acknowledge a filter.
- Keep the Archive return destination when moving through workstation mini-tabs; retain explicit access to the legacy vault.
- Report unavailable/preserved archive access instead of leaving an enabled action with no useful result.
- Add a structural registration/dead-code review tool, six targeted regressions, and a tester guide/report template.
- Protocol 81; clients and server must match. Storage schemas/capacity and held-book assets are unchanged.

## 5.6.163

- Add an aggregate personal archive with 4,096-item / 128-exact-variant capacity, separate from the preserved legacy vault.
- Add global search, @mod filtering, name/quantity/mod sorting, wheel/scrollbar navigation and bounded 54-entry views.
- Add authenticated native cursor/inventory transfers, sequence/revision/session checks, exact remainders and provider metadata/copy safeguards.
- Expose ARCHIVE in Storage & Workshop. Existing native Vault and workstation behaviors remain available.
- Bump network protocol to 80. New archive data has independent schema 1; legacy vault schema remains 3.
- Extend AE2 / RS subsystem research to 33 core implementations. Shop capacity upgrades and storage-fed workspaces remain future slices.

## 5.6.162

- Add a movable five-icon Workshop/Vault/Crafting/Smithing/Anvil dock to book-owned native inventories. Drag its gold grip; selected and locked services have distinct states and explanatory hover text.
- Recheck server ownership, book access and unlocks on every station change. Native menu closing returns unused ingredients and cursor stacks; preview outputs are never granted by switching.
- Keep the dock clear of inventory and visible recipe-book bounds. Compact Vault layouts use an explicit reserved tools area; positions are remembered for the current client session.
- Preserve held-book appearance, lectern access, native recipe/cost rules, protocol 79 and storage schema 3.

## 5.6.161

- Fix placed Grimoire upright held-item appearance by selecting Iron's existing native open-book lectern model path. Held model/texture assets stay unchanged.
- Add local vault name/ID search, matching-stack/item totals, gold highlights, Clear and Ctrl+F controls.
- Add safe vault ? Workshop navigation while retaining the held book's original parent route.
- Include the tools panel in native menu bounds; preserve slot positions and interactions, with small-window fallback.

## 5.6.160

- Fix production startup crash caused by the lectern mixin targeting only the development `hasBook` name. Match the SRG production name explicitly while preserving required injection and lectern functionality.
- Repair the same production-target issue in client tooltip cleanup.
- Add a release-jar/production-Minecraft selector and direct-call audit. Installation is gated on this check; the previous release reproduces both missing selectors.

## 5.6.159

- Replace workspace pagination with one visible Vault/Crafting/Smithing/Anvil selector and responsive detail panel.
- Add explicit loading, read-only, prerequisite, missing-material and ready states; retain disabled-action explanations and full ingredient/status hover text.
- Theme the native Personal Vault inventory with the book frame, slot styling and occupied-slot counter; preserve native inventory interactions.
- Enforce shared header-control clearance, text height budgets, final-line ellipsis and tooltip layering across book pages. Fit dossier summaries to available height and improve cast-count typography.

## 5.6.158

- Combine storage and workspace expansion planning as Arcane Storage & Workshop.
- Place the Master Grimoire on a vanilla lectern, use personal storage/workspaces without carrying it, and retrieve it with sneak + empty-hand right-click.
- Validate stationary book identity, loaded chunk, dimension and nearby actor for every storage/menu action. Public lecterns do not expose another player's vault or unlocks.
- Add a material-gated native Anvil workspace with native XP/rename/repair rules and input recovery. Virtual anvil effects cannot damage real world anvils.
- Add workspace pagination and an explicit development note for future enchanting/furnaces. No automatic vault-stock spending yet.
- Migrate schema 1/2 vaults to schema 3 without new unlock grants; protocol 79 requires matching builds.

## 5.6.157

- Polish sidebar names with two-line labels and add specific section icons/headers to the deeper book pages.
- Rebuild Storage & Workspaces with separate tabs, ingredient icons/counts, prerequisite badges, slot occupancy and a clear Vault ? Crafting ? Smithing unlock order.
- Add explicit vault sort by item/name without merging distinct variants or changing stack quantities.
- Add a gated native smithing workspace with real template consumption, native recipe hooks and unused input recovery.
- Migrate version 1 vaults to schema 2 without granting new unlocks or changing contents. Protocol 78 requires matching client/server versions.

## 5.6.156

- Fix plain unlock materials with empty item-tag compounds showing as missing. Counting and spending share the repaired server comparison; modified items remain protected.
- Replace the Index Chapters launcher with a scrollable 27-entry sidebar, including all former chapter destinations and Build Planning.
- Support mouse-wheel scrolling, draggable thumb and track seeking in the sidebar without changing the content scrollbar or fixed Codex controls.

# Changelog

## 5.6.155 - Starter book vault and earned crafting workspace

- Installed and hash-verified in all three local test profiles, with 5.6.154 backups.

- Release validation: 1598/1598 required server tests passed, exit 0 and BUILD SUCCESSFUL. Final display-only packaging passed. Protocol 77; schema 1. Live/full-pack acceptance remains pending.

- Begin #26/#27 with a world-owned personal 54-slot native vault and material-gated manual crafting workspace, reached through Chapters > Collections > Arcane Storage. Books carry no storage payload or permanent entitlement.
- Retain exact native variants/capabilities, allow ordinary stack merging, reject self-storage/oversized or unstable data and preserve malformed/future/missing-provider data read-only without native decoder mutation. Bound owners/capacity and refuse eviction.
- Use native server menus for custody, crafting recipes/results/remainders and close recovery. Check carried book, authenticated owner, service unlock and current level on actions. No silent remote stock spending or changes to ordinary world stations/villagers.
- Protocol 77 adds bounded unlock/capacity snapshots and actor-owned requests. Independent SavedData schema 1, material rule version 1, stale/replay guards and current-player locks. #26/#27 remain in progress; no claim of AE2/RS parity, advanced networks/fluids/autocrafting, other workstations or crash-atomic multi-file transactions.

## 5.6.154 - Set-adjusted joint Build Planning

- Installed and hash-verified in all three local test profiles, with 5.6.153 backups.

- Release validation: 1578/1578 required server tests passed, final exit 0 and BUILD SUCCESSFUL. Integrated saved standard/Curio/Atlas plan and detached native attribute agreement verified.

- Complete supported #6 core by reconciling native Atlas tier modifiers into joint standard/functional Curio projections and single-slot appraisal. Use actual native modifier factory identities, remove outgoing tiers first, include planned tiers once and retain unrelated modifiers/native clamps. CONDITIONS remains a separate audit.
- Reject unsynchronized native ticks, stale/removed set modifiers, wrong names/operations/amounts, incoming item/native UUID conflicts, changed definitions/configuration and ambiguous ownership/capacity. Stage joint numeric rows until final native/gear/Curio verification; never equip or mutate native state.
- Supported core count becomes 25 built / 0 partial within declared scope. Other providers' dynamic mechanics explicitly require integration; live visual/input, full-pack gameplay and real multiplayer acceptance remain pending. #26/#27 remain queued during polish/acceptance.

## 5.6.153 - Native Atlas set activation planning

- Installed and hash-verified in all three local test profiles, with 5.6.152 backups.

- Release validation: 1561/1561 required server tests passed, final exit 0 and BUILD SUCCESSFUL. Native API counting and read-only state preservation verified; no decompiled provider classes packaged.

- Add optional read-only Spell Atlas 1.88.0 set previews to Build Planning and Appraise CONDITIONS. Read active native definitions, school attribute targets and enable/disable configuration rather than a hardcoded catalog.
- Compare current/proposed native standard-slot counts against native worn() rules; include hands, preserve unchanged slots and native duplicate-entry semantics, and exclude inventory/Curios. Show every tier activation/deactivation and native power, mana and cooldown operation/amount.
- Bound and reread native definitions/configuration; unknown versions/data return explicit integration-needed messages. Do not equip gear or call native apply/tick. Set activation amounts remain separate from final joint totals; #6 stays partial (24 built / 1 partial). Live visual/input and full-pack acceptance remain pending.

## 5.6.152 - Planning and appraisal reader polish

- Installed and hash-verified in all three local test profiles, with 5.6.151 backups.

- Release validation: 1550/1550 required server tests passed, final exit 0 and BUILD SUCCESSFUL. Artifact metadata and new reader classes verified.

- Split Build Preview into SUMMARY / ATTRIBUTES / CONDITIONS / TARGETS / ALL. Split equipment comparison into ATTRIBUTES and CONDITIONS beside existing orb, appraisal and acquisition views; preserve the exact confirmed report evidence.
- Match deeper-reader parchment panels, tabs, filter and footer geometry. Move Build Preview mode/gear controls out of the heading; retain separate filters and scroll positions per tab, with refresh clamping and keyboard paging.
- Keep unavailable/conflicting report explanations visible and block equipment shop/orb actions while the report is pending or stale. Core count remains 24 built / 1 partial (#6); no gameplay, storage or protocol changes. Live visual/input and full-pack acceptance remain pending.

## 5.6.151 - Conditional planning and appraisal scenarios

- Installed and hash-verified in all three local test profiles, with 5.6.150 backups.

- Release validation: 1540/1540 required server tests passed, final exit 0 and BUILD SUCCESSFUL. Combat-reduction scenarios honor installed native API patches rather than assuming vanilla caps. Live visual/input, full-pack gameplay and real multiplayer acceptance remain pending.

- Share native conditional enchantment scenarios across joint Build Planning and Appraise/per-target inspection. Retain unchanged armor/main hand and show damage-type protection, native cap/bypass behavior and creature-specific main-hand bonuses separately from item attributes.
- Validate bounded enchantment data and stable native copy reads, with no equip/combat events or live state mutation. Unresolved plans do not publish partial conditional scenarios. Foreign enchantments/set effects remain explicitly unsupported; #6 stays partial (24 built / 1 partial overall).

## 5.6.150 - Earned Grimoire Showcase

- Installed and hash-verified in all three local test profiles, with 5.6.149 backups.

- Complete supported #24 cosmetics with earned bookmark ribbons and three distinct in-book trophy seals. New Collections > Grimoire Showcase and Trophies > SHOWCASE support independent selection/clearing; Index sidebar displays selected seals. No physical blocks/items or power grants.
- Validate all roles using retained server completion proof; preserve title/cover selections through schema-3 migration. Reject duplicate seals, unearned selections, invalid owners and malformed/future data without overwriting stored originals. Protocol 76 extends correlated bounded trophy snapshots.
- Add responsive preview/picker navigation, locked-state explanations, role-specific feedback and connection/player-scoped presentation preferences.
- Release validation: 1529/1529 required server tests passed, BUILD SUCCESSFUL and exit 0. Supported core count: 24 built / 1 partial (#6 conditional/set previews). Live rendering/input, full-pack gameplay and real two-player acceptance remain pending.

## 5.6.149 - Shared discovery correspondence

- Release validation: 1513/1513 required server tests passed; final build exited 0. Installed and hash-verified in all three local test profiles, with 5.6.148 backups. Live/two-player acceptance remains pending.

- Complete #22 for supported selected discovery formats: Shared Library > DISCOVERIES shares owned Bestiary summaries, personal places and completed Expedition Journey reports alongside existing Notebook correspondence. Recipients review, keep/remove and annotate private copies; no earned research, spells, mastery, contracts, locations or rewards are imported.
- Verify live sender ownership and exact current source summaries server-side using typed references. Keep sender notes distinct from recipient-private annotations/drafts. Confirm coordinate sharing in the UI; notify the selected online recipient after successful delivery.
- Add bounded separate version-1 correspondence storage with quota, duplicate/full-inbox preflight, stale-edit checks, reload and corrupt/future preservation. Four daily discovery shares use a separate quota from Notebook shares. Protocol 75 adds owner-only correlated bounded packets; throttle before source capture.
- Add searchable INBOX/KEPT/SEND views, source kinds, full readers, notes, input focus handling and layout checks. Supported core count is 23 built / 2 partial; live visual/input and real two-player acceptance remain pending.

## 5.6.148 - Prepared field expedition journeys

- Release validation: 1491/1491 required server tests passed; final build exited 0. Installed and hash-verified in all three local test profiles, with 5.6.147 backups. Live acceptance remains pending.

- Complete #16 for supported authored default field sites: new Chapters > Practice > Expedition Journey combines investigation, native kit readiness, fresh same-school/dimension Casting and Defense resolution, and an explicit final report. Keep the legacy three-site contract and all existing receipts independent.
- Require positive participation at actual server site completion, distinct fresh site IDs and ordered proof. Native kit checks read actual armor, nourishing main-inventory food and a learned enabled spell in the investigated school loadout without spending items. Unsupported school surveys do not lock the route.
- Add private bounded version-1 world/player evidence, strict stage/revision/chronology validation, reload and replay protection, future/corrupt preservation and protocol-74 correlated packets. The dossier shows next steps, proof and a kit/planning guide. No automatic site generation, currency or native progression grant.
- Supported core count becomes 22 built / 3 partial; live visual/input, gameplay and multiplayer acceptance remain pending.

## 5.6.147 - Saved native Curio planning roles

- Release validation: 1474/1474 required server tests passed; final build exited 0. Installed and hash-verified in all three local test profiles, with 5.6.146 backups. Live visual/input and multiplayer acceptance remain pending.

- Add existing native-validated functional Curio destinations to SAVED GEAR, full destination hover text, unique Curio-role suggestions and pending-response role reset. Role checks bound the graph without copying every other equipped item per candidate.
- Save optional Curio identifiers/indexes in reference schema 2. Read known version-1 choices without rewriting; migrate on actual edits. Preserve unknown/corrupt formats and enforce server catalog ownership, revisions and native role checks. Protocol 73 carries bounded destination lists and optional addresses.
- Combine current-context native Curio modifier replacement with standard-slot projections and exact-copy allocation. Reject duplicate roles, nonexistent roles, retained UUID conflicts and changed slot capacities; do not equip gear or simulate gameplay equip events/set/combat effects.
- Original-25 count remains 21 built / 4 partial; conditional-effect integration keeps #6 partial.

## 5.6.146 - Honest owned-copy build previews

- Release validation: 1459/1459 required server tests passed; build exited 0. Installed and hash-verified in all three local test profiles, with 5.6.145 jars backed up. Live gameplay/visual and multiplayer acceptance remain pending.

- Reserve exact owned units in unchanged standard and functional Curio slots before allocating gear to planned standard roles. Missing matching spare copies withhold the entire numeric component and explain how to resolve the conflict. Same-slot reuse remains valid; BASE EXAMPLES stays hypothetical.
- Bound inventory/functional-Curio reads before collection and return copied stacks. Check retained native Curio attribute UUIDs for collisions, stable repeated read output and unchanged slot snapshots. No equip/unequip gameplay hooks or live gear changes.
- Keep saved-choice format 1 and protocol 72. Planned Curio replacements and conditional effects remain unfinished; original-25 status stays 21 built / 4 partial.

## 5.6.145 - Exact saved plan gear

- Release validation: 1451/1451 required server tests passed; final build exited 0. Installed and hash-verified in all three local test profiles, with prior jars backed up.

- Add Build Planning > PREVIEW > SAVED GEAR: choose an owned metadata variant and a planned native standard role, with enchantment/durability descriptions, explicit unassigned roles and reversible reference clearing. No gear is equipped, reserved, copied into plan data or consumed.
- Persist a bounded version-1 sidecar of plan/item references, canonical count-independent SHA256 variant digests and roles. Validate captured server ownership/address, expiry, plan/choice revisions and native role gates. Unknown data is preserved read-only; normal known-plan target/deletion edits prune only their matching references.
- Use saved choices before automatic unique-variant inference. Missing or changed selected metadata withholds joint totals instead of silently substituting another item. BASE EXAMPLES remains explicitly separate. Metadata changes, including durability, require review/reselection.
- Protocol 72 adds correlated bounded catalog/action packets without client item NBT or alleged fingerprints. Keep unsupported Curios and conditional effects outside numeric totals; #6 remains partial. Core status remains 21 built / 4 partial.

## 5.6.144 - Durable practical support lessons

- Complete #3 for supported native outcomes: Practical Trials > SUPPORT opens Healer and Oakskin Warden, each with separate enrollment and three distinct subject/type records. Existing Finisher/Marksman evidence and optional rewards remain unchanged.
- Healer requires meaningful actual health restored to sufficiently injured non-hostile recipients through the verified native healing sampler. Preserve the native configured school without inventing an exact spell ID.
- Warden observes a fresh effect from the exact registered native Oakskin cast, its actual native hurt-stage reduction and a subsequent confirmed survived hostile attack. Reject potion-only/replaced buffs, stale or ambiguous outcomes, cancellations, missing/replaced books and unconfirmed damage proposals. Read-only hooks do not change native effects or amounts.
- Add bounded version-1 private support lesson storage with corrupt/future preservation, owner-only correlated packets (protocol 71) and a parchment/dossier reader. Native research, mastery and currencies remain unchanged.
- 1436/1436 required server tests passed; final build exited 0. Core status: 21 built / 4 partial. Live visual/input/full-pack and multiplayer acceptance remain pending.

## 5.6.143 - Confirmed support training measurements

- Release validation: 1423/1423 required server tests passed; final build exited 0. Installed and hash-verified in all three test profiles with prior jars backed up.

- Complete #4 for supported native field practice: retain real owner-attributed healing restored after a matching native healing proposal and Forge heal event. Reject full-health casts, generic healing, ambiguous/mixed windows, unloaded recipients, changed maximum health and lost session/book identity. Native events supply a school; no exact healing spell ID is invented.
- Sample the native mana pool once per tick, separating net decreases and increases. Include regeneration/other effects in the stated scope, label unavailable/incomplete coverage and recover from clock rollback without replay. Do not claim gross per-spell costs.
- Extend the bounded training response (protocol 70), preserve support fields through action-notice responses, and add a healing summary plus readable result/coverage explanations. Cache wrapped training report text. Existing saved data and native progression are unchanged.
- #3 remains partial: training instrumentation does not grant durable support-trial completion or rewards. Core implementation status: 20 built / 5 partial; live full-pack visual/input and multiplayer acceptance remain pending.

## 5.6.142 - Native Notebook reaction records

- Complete #5 for the supported Atlas adapter: a separate REACTIONS reader shows the owner's native discoveries and their current school groups and authored effect parameters. Observed cast sequences remain separate from reaction activation proof.
- Read public Atlas server APIs only; preserve native progression and effects. Retain inactive historical IDs without fabricated definitions, hide undiscovered details, support wildcard school rules, and fail explicitly when the provider API/data is unavailable.
- Add carried-book validation, bounded report transport, request correlation, timeout handling and refresh throttling. Protocol 69 adds the read-only request/reply pair.
- Use the shared parchment reader with Ctrl+F search, scroll, refresh and return; filter whole reaction groups so effect searches retain context. Ctrl+R opens reactions from the Notebook; dirty notes must be saved first.
- Full server regression: 1411/1411 passed, including current loaded Atlas definitions and adversarial packet/data fixtures. Final client-only filter grouping compiled in the final package. Core status: 19 built / 6 partial; live visual/full-pack/multiplayer acceptance remains pending.

## 5.6.141 - Confirmed Bestiary spell-hit evidence

- Complete #19 for supported native spell observations: study an enemy, carry the book, and retain its first confirmed damaging spell hit per specimen/school. Display the native coefficient at the hit alongside actual health loss, spell, final event damage and time; never infer a universal weakness from arbitrary damage ratios.
- Defer proposals until server-end confirmation; reject cancellation, healing, ambiguous sources, missing/changed book or ownership, stale studies and unreconciled health loss. Support directly attributed native casts and owned projectiles, including legitimate projectile disposal after impact.
- Retain private bounded combat evidence in separate version-1 world data with strict preservation of unsupported/corrupt storage. Explicit type removal forgets matching combat records. Protocol 68 adds bounded proof rows and unavailable-state handling.
- Cache the Bestiary reader text until its snapshot/selection/width/status changes. Add actual Iron damage API resistance/vulnerability and adversarial regressions; 1400/1400 required server tests passed. Core status: 18 built / 7 partial. Live full-pack polish and multiplayer acceptance remain pending.

## 5.6.140 - Frozen native Bestiary response readings

- Study a specimen to retain available native Iron school damage coefficients beside existing traits. Label native baseline/resistance/vulnerability explicitly as configured engine responses, not measured combat damage or universal species weaknesses. #19 remains partial until demonstrated combat evidence is implemented.
- Preserve first observations; migrate v1 specimens with unknown readings. Bestiary format 2 strictly validates new fields and preserves unsupported/corrupt storage read-only. No damage, rewards or native progression changes.
- Bound native inspection, reject changing/unsafe provider values and cap transport at 1024 readings while retaining every specimen and explicit omission counts. Protocol 67 carries the new bounded snapshot fields; client requests supply no alleged evidence.
- Add native API, migration, private/frozen evidence, corruption, classification, correlation and worst-case packet regressions. 1384/1384 server tests passed. In-book help and native-reading report wording distinguish these readings from the still-missing combat proof.

## 5.6.139 - Native versus AH equipment breakdown

- Add target/equipped native-provider baseline, with-AH values and AH-dependent coefficient changes to shared equipment comparisons. Keep operations separate and retain the existing player replacement snapshot.
- Isolate baseline inspection to disposable copies in a synchronous thread-local scope that bypasses only AH orb enhancements. Restore state on nesting/exceptions; no live inventory, attributes or gameplay rules change.
- Verify provider stability and modifier identities. Unknown investment, cold native caches, duplicate UUIDs, unsafe arithmetic and inspection bounds withhold attribution. Do not infer arbitrary ownership from modifier names.
- Update the in-book guide and add native convergence, read-only, spoofed-name, dynamic-provider, malformed-data, multiplier, scope-restoration, UUID and cold-cache regression coverage. Protocol remains 66; no save changes.

## 5.6.138 - Bounded practical mentorship rewards

- Complete verified Finisher/Marksman lessons, then Shift-CLAIM 25 Insight as mentor or 15 as student. One award per player/world/role/trial kind, not per student or book. Retained receipts block replay across clicks, extra students, book switching and reloads; native progression is unchanged.
- Show exact reward and claimed state in the mentorship dossier; retain independent partner claims and require proximity only for invitation, consent and review. Stage book changes, preserve capacity-blocked claims and reject unsupported state.
- Mentorship format 3 safely migrates v1/v2 lessons. Correlated reward snapshots and CLAIM intent use protocol 66. Add role, kind, replay, migration, corruption, overflow, privacy/ownership and wire regressions.
- Add an original-description acceptance checklist for all 25, explicitly separating missing behavior from optional extensions and live acceptance. All 25 are not declared complete; #26/#27 remain queued.

## 5.6.137 - Connected build and native upgrade previews

- Add Build Planning PREVIEW: all goals together, owned-variant or hypothetical base scenarios, conservative joint standard-slot attribute replacement, clear ambiguity/conflict handling, search and scrolling in the book style. No item, attribute or planning save mutations.
- Connect exact-orb goals to native Arcane Anvil copied-output checks, main-inventory reagent deficits and version-specific XP guidance. Use an isolated menu inventory; never take results, consume inputs or spend XP.
- Add correlated, throttled read-only preview packets and parent refresh behavior. Protocol 65; existing saves unchanged. Update the in-book system guide and add packet, ambiguity, multiple-slot, native-output and inventory/XP safety regressions.
- This completes two interrupted implementation connections in the next-five batch; Notebook interaction adapters, demonstrated Bestiary weaknesses and mentorship rewards remain unfinished. The original 25 are not all complete. See docs/research/planning_polish_5.6.137.md.

## 5.6.136 - Five-system parallel build batch

- Acquisition: add bounded four-level static recipe guidance with rounded batches, one shared main-inventory pool, hypothetical intermediate surplus, target-stock protection, cycle/quantity/depth/node/scan bounds and honest unresolved branches. Retain native route hints, author guidance and shop links; never certify craftability or execute crafting.
- Training: add Bare, Armored and Burst native target presets, 30/60/120-second sessions and confirmed elapsed time. Settings cannot change active sessions; stopped clocks/results freeze. Correct the default health request to stay within native limits. Preserve owner-only native damage/cast measurement and no-reward/synthetic-target exclusions.
- Case files / authors: add a strict, bounded immutable-reload case datapack loader, reserved built-ins, frozen archive preservation and an Applied Research Dossier joining casting, equipment, Marksman and independent Bestiary evidence.
- Customization: add independent earned in-book cover accents beside titles, persisted per world/player with v1 title migration. Server proof gates selections, snapshots validate earned covers and request correlation, and client styles are scoped to the confirmed connection/player through a weak cache. COVERS/TITLES modes reuse the trophy cabinet; queued callbacks follow the last-painted mode. No item models, power bonuses or display blocks are added.
- Mentorship: add selectable Finisher/Marksman lessons, matching mentor/student source validation, independent per-kind student lessons, frozen baselines and safe v1 migration. Old Finisher APIs cannot cite Marksman evidence. Consent, privacy, freshness, revisions and no-reward rules remain.
- Protocol is 64. Cosmetic and mentorship saved preferences/lessons advance to version 2; other existing save formats remain unchanged. Add targeted regressions across all five features. The original25 still have documented missing scope; #26 storage and #27 portable services remain queued.

## 5.6.135 - Player attribute replacement previews

- Extend Equipment Comparison (#7) from per-item contributions to a separate player attribute snapshot: current total, projected total and delta for affected attributes when replacing one standard equipment slot. Use current base values and retained modifiers, Minecraft operation ordering and native attribute clamps.
- Reconcile outgoing modifiers by UUID/operation/amount before replacing them. Withhold projected totals for stale equipment, duplicate/conflicting UUIDs, cross-slot ambiguity, missing attributes, unresolved providers, non-finite arithmetic or inspection bounds. Preserve conditional/Curios/equip-triggered effects as explicit unsupported scope rather than guessing full-build results.
- Run provider item inspection on disposable copies; never equip items or change player attributes. Reuse existing Planning INSPECT/Appraise comparison reports and bounded server snapshots. Update the in-book system guide. Protocol remains 63 and no save format changes.
- Add native-arithmetic, replacement, conflict, overflow/bound, actual helmet comparison, native-clamp, read-only and stale-selection regressions. This advances the original 25; #26/#27 remain queued.

## 5.6.134 - Connected practical research

- Connect completed Finisher/Marksman trials to two optional trial-citation contracts. Accept and refresh to cite actor-owned complete saved proof, including earlier completions; ordinary cast callbacks and partial/unsupported trials cannot satisfy them. Freeze all three source outcomes with the citation and retain existing explicit one-time reward/receipt rules (35/50 Insight).
- Add a Practical Field Dossier requiring both citations and two separately studied Bestiary types. Add a Marksman-gated research lead into Build Planning. Existing contract completion also supports the existing Researcher cosmetic; no new specimen studies, spells, mastery or equipment bonuses are invented.
- Add reciprocal TRIALS / CONTRACTS navigation so completing a trial and returning to the board refreshes the source evidence. Clarify retained-evidence contracts in the board/details and in-book guide.
- Add `practical_trial` datapack objectives with target 1 and an exact supported trial subject. Contract saves advance to version 8 to retain complete citations and protect older builds from silently dropping them; prior progress and payment receipts migrate. Invalid citation evidence stays read-only. Network protocol is 63.
- Add cross-system regressions for privacy, kind matching, frozen proof, claims/reload, malformed data, rule/time changes and the contracts -> case/Bestiary/lead/cosmetic chain. The original 25 still have documented remaining scope. Storage #26 and portable services #27 stay queued.

## 5.6.133 - Spell Marksman practical trial

- Add Spell Marksman alongside Spell Finisher: after enrolling, land damaging registered native spell projectiles on three distinct hostile creature types. Require an owner-attributed loaded projectile, actual target health loss at end-tick, a living non-spectator owner and the same identified carried Grimoire through confirmation. Kills are not required.
- Reject canceled, fully healed, ambiguous multi-damage, friendly, synthetic, replaced-target and unsupported outcomes. Bound pending evidence and clear it on logout/server stop. Keep this proof separate from cast counters, native mastery, rewards and Finisher/mentorship records.
- Add a trial selector inside Practical Trials, with separate confirmed state, objective, progress and evidence. Ignore mismatched trial responses. Preserve existing Finisher saved data unchanged; store Marksman evidence in a separate world SavedData file using the existing strict version-1 proof schema.
- Extend trial request/snapshot packets with the selected kind; protocol is 62. Require a persisted addressed book at the request boundary. Add gameplay and packet regressions for actual nonlethal native projectile damage, distinct-type completion/reload, enrollment, deduplication, ownership, cancellation, healing, mixed-source ambiguity, logout and isolated trial selection.
- This extends original system #3; healing and defense trials remain unfinished. The original 25-system scope has not been reduced or declared complete.

## 5.6.132 - Training measurements and original25 scope follow-through

- Count completed registered native spell casts and distinct spells during an owner-bound active field-practice session. Keep these separate from target hits and damage: misses and non-damaging casts do not fabricate effect evidence. Validate the exact registry ID, native school, owner, carried book, dimension, range and active duration.
- Retain stopped measurements, reset them only on successful replacement, and send the new counters through the correlated server snapshot. Requests never accept client-supplied measurements. Network protocol is now 61; all clients and servers must use the matching build. No persistent save format changes.
- Polish Training's summary into casts / hits and net health loss, with spell variety and average loss per damaging hit in the detailed report. Explain measurement boundaries alongside the existing native cost/cooldown rules. Update the in-book system guide.
- Add regression coverage for cast/hit separation, distinct spell counting, ownership, stopped-session immutability, replacement reset, missing-book/unregistered-spell rejection, packet bounds and round-trip values. The original25 scope review remains honest: this does not complete every proposal.

## 5.6.131 - Original25 review, system guide and input polish

- Add Chapters > SYSTEM GUIDE with all twenty-five approved system names, verified entry routes and concise present-scope explanations. Keep the searchable chapter cards as the direct tool launcher; the guide is a reader, not a completion tracker or new progression gate.
- Give typed book inputs the same shadow-free typography as their hints while retaining vanilla cursor, selection, editing and narration. Preserve the existing scaled drawing coordinates.
- Preserve Notebook selection and annotation drafts across widget rebuilds/resizing instead of silently resetting them. Search/view/page changes and server snapshot replacement retain their existing explicit reset rules. Block Ctrl+F on an unsupported Notebook viewport.
- Record an updated 25-system implementation/entry-point audit and remaining acceptance scope. No system is declared feature-complete solely from its implementation or regression count. Protocol remains 60; no save-schema changes.

## 5.6.130 - Deep evidence workspaces

- Rebuild Training, Practical Trials, Case Files, Cooperative Research, Mentorship and Reputation as fixed current-state summaries beside independently scrollable detail reports at normal book sizes. Compact viewports retain full-width details.
- Give each summary an original item marker, three relevant confirmed facts, bounded progress where supported, and a short next step. Preserve complete evidence, rules and technical limits in the reading panel.
- Scope report wheel input to its reading region and show reading positions. Separate cooperative record/line pagination from the report body to avoid its previous footer overlap.
- Keep existing server snapshots, consent, quote, enrollment, proof, claim and mutation rules. Protocol remains 60; no save-format changes. Client visual/input acceptance remains pending.

## 5.6.129 - Chapter workspaces and artifact restoration

- Give all thirty secondary pages a consistent icon, section breadcrumb and title header. Planning, Discovery, Practice, Collections and Market pages identify where they belong in the Grimoire.
- Split Restoration into an artifact/payment summary and a scrollable report at normal book sizes. Show the base-item icon, damage repair, Insight/shard requirements, confirmed supplies and approximate quote expiry. Compact pages keep full-width report access; server quote/payment rules are unchanged.
- Add Notebook DETAILS for selected sequence reports, with exact IDs/timing/notes and an unsaved-annotation guard. Clarify Appraisal's choose-gear workflow and Planning's Shift-capture action.
- Connect Appraise and Restore through pending-aware header shortcuts; request fresh service evidence on return and clear restoration confirmation when leaving through Appraise. Give Planning's collection/management bands matching inset panels.
- Distinguish section headings in eighteen report-rendering loops across chapter and planning pages. Preserve existing wrapped text, controls and record authority.
- Protocol remains 60 with no save-format changes. Live full-pack rendering/input acceptance remains pending.

## 5.6.128 - Arcane Index presentation rebuild

- Give Index navigation distinct item icons, selected/hover accents and a small archive-power bar. Format the exact Insight balance with grouping and remove its stray trailing marker.
- Rebuild summary cards across Overview, Statistics, Advancement, Ledger and Field Notes with quieter parchment panels, original icon headings and consistent text hierarchy.
- Restyle school selection with thematic markers and separate rank/cast columns. Add an explicit school range. Preserve existing selection, scroll and action bounds.
- Share bordered gradient rows across source, archive, loadout, ledger, market and eight secondary workspaces. Add spell icons to Statistics. Unify Ledger selectors and market payment/commission buttons with the shared control style and readable unavailable colors.
- This follows earlier Atlas/Almanac organization references using original paint code and existing vanilla item icons. No copied assets, new features, packet changes, save migrations or progression/economy changes. Protocol remains 60. Live visual/input acceptance remains pending.

## 5.6.127 - Book typography, collection cards and visual scan

- Remove dark text shadows from 82 centered labels throughout the main book and secondary pages. Keep headings, navigation, prices, progress and map markers readable against parchment.
- Show supported spell names in Shared Library cards while retaining exact IDs in search and full reports; share the readable-name fallback with Notebook.
- Add base-item icons and clearer name/location hierarchy to owned-gear appraisal and wishlist cards. Preserve exact item references in appraisal details/search.
- Make empty cards fit their explanatory text, mark shortened shared button labels with ellipses and reveal full labels on hover. Keep a selected trophy title visually selected while its repeat action is disabled.
- Protocol remains 60; no persisted schemas or server gameplay rules change. Full-pack client rendering/input acceptance remains pending.

## 5.6.126 - Consistent reading scale across the whole book

- Move all thirty secondary book screens onto one bounded reading viewport. At high Minecraft GUI scale, text/buttons now fit at a density closer to the opening book instead of crowding out the content. Larger GUI viewports retain native size; very small windows retain fallback notices.
- Transform drawing, tooltip bounds, clicks, hovering, scrolling, releases and drag distances together. Rebuild from the actual window dimensions after resizing or returning from a child page.
- Disable Build Planning paging/filter controls when there is no applicable page or plan, disable refresh while waiting, and remove the dark text shadow from its plan heading.
- Use readable supported spell names in Notebook cards/search. Replace the oversized HELP hover report with a scrollable guide, guarding unsaved annotation drafts.
- Protocol remains 60; no save schema or server economy/progression changes. Actual client rendering and input acceptance remain pending in both full packs.

## 5.6.125 - Chapter search and readable planning workspaces

- Search all fourteen chapter destinations by name or purpose, with Ctrl+F, clear search, wheel paging, full descriptions and remembered per-chapter positions. Keep search, cards and footer in separate layout bands.
- Give first-time Build Planning a focused name-and-create step. Hide target IDs and existing-plan actions until a plan exists; disable blank-name creation. Correct capture/deletion instructions.
- Open planning row details and trophy requirements/evidence in the scrollable book reader. Add reader scroll position and Page Up/Down/Home/End navigation; keep long details clear of the footer.
- Protocol remains 60 with no persistent schema changes. Automated checks do not replace full-pack visual and keyboard acceptance.

## 5.6.124 - Named plan browser and casting-profile clarity

- Add Build Planning > ALL PLANS: search saved names, compare target/readiness counts, see the pinned/current plan and select directly through book-styled cards. Selection changes only the viewed reference plan.
- Clear destructive confirmation state when leaving Planning or Casting Loadout. Clear stale profile paint bindings on snapshots and section changes.
- Highlight casting profiles only when school, ordered equipped spells and native selection match the active circle. Saving a new profile automatically reveals its page after confirmation.
- Protocol remains 60; no persistence/schema changes. Full-pack interactive visual acceptance remains pending.

## 5.6.123 - Planning management and all saved casting profiles

- Browse all twelve saved casting profiles in the book with previous/next controls and a visible range. Remove the command-only overflow message.
- Give each profile a visible X with an explicit CANCEL / CONFIRM DELETE step. Card clicks apply the profile; deletion removes only its saved snapshot. Bind profile actions to the displayed book revision and reject stale/replayed requests.
- Repair saving partially filled casting circles, which previously passed null positions into an immutable list. Preserve malformed/future profile data read-only rather than silently dropping rows during edits.
- Clarify Build Planning with MANAGE PLAN, NEW PLAN, CAPTURE GEAR and PIN/UNPIN labels. Add explicit plan deletion confirmation, disable actions without a plan, and return to the target list after creation/deletion.
- Protocol 60 requires matching client/server versions. No new persistent schema or foreign progression behavior. Full-pack interactive visual acceptance remains pending.

## 5.6.122 - Book-wide input and selection repairs

- Correct the 5.6.121 Ledger service placement: Appraise/Restore now share tested content-relative drawing and hit bounds, clear of the global Insight header, tabs and summary text.
- Render active Notebook/Library sections and Contracts/Bestiary/Leads filters as selected even when their repeat action is disabled. Unavailable actions keep their separate muted appearance.
- Use bounded, shadow-free search hints throughout the book, with clear controls on search/filter fields. Keep the shop's existing clear control instead of duplicating it.
- Reject keyboard input in hidden or disabled fields and release hidden note/recipient focus on tab changes. Preserve chapter page positions separately while switching directory sections.
- No network or persistent schema changes; protocol remains 59. Interactive full-pack visual and keyboard acceptance remains pending.

## 5.6.121 - Grimoire chapters and presentation polish

- Add a directly accessible CHAPTERS directory to the main sidebar. Group fourteen research, practice and collection destinations with item icons, descriptions and compact/wide card layouts.
- Share layered book frames, parchment shading, binding, restrained buttons and readable disabled states across all 28 secondary pages. Give wide viewports more outside margin.
- Add guided empty states to Build Planning, Notebook, Shared Library, Wishlist and personal Places. Make the first build action CREATE PLAN.
- Replace oversized contract hover reports with an explicit scrollable reader. Refresh contract evidence after returning from trophies and refresh main-book state after leaving chapter services.
- Separate Appraisal/Restoration from the Relic Ledger tabs and match their click areas. Protect the Trophy page on unsupported small windows and shorten its clipped introductory text.
- Client presentation changes only; network protocol remains 59 and persisted schemas are unchanged. Full in-game visual acceptance remains pending.

## 5.6.120 - Shared plan materials and research repairs

- Add Build Planning > MATERIALS: a server-owned, searchable one-step recipe briefing using one shared main-inventory pool after keeping existing item goals. Show batches, excess, unresolved goals and ingredient shortages without claiming native craftability or consuming items.
- Preserve malformed, unknown and future planning data read-only instead of partially dropping it during edits. Reject revision overflow, keep removed-provider references and avoid revisions for identical edits. Withhold unavailable counts and bind replies to exact requests.
- Retain training damage across the END sampling boundary. Let either participant dismiss terminal, never-accepted cooperative invitations without erasing accepted contribution history.
- Protocol 59 requires matching clients/server. All 25 original systems have initial implementations; full scope completion and full-pack visual/gameplay acceptance remain pending. Storage and portable services remain queued.

## 5.6.119 - Practice, cooperation and mentorship

- Begin original #4 with temporary owned field-practice targets and confirmed native spell-damage measurements. Dedicated no-save effigies have no villager behavior and are excluded from Bestiary and hostile research evidence.
- Begin original #21 with explicit two-player research partnerships, fresh individual contract citations and preserved joint completion records. Safe dismissal frees unaccepted invitation capacity; stale, rollback and duplicate-proof states cannot create extra partnerships.
- Begin original #23 with asymmetric mentor/student consent and a new student-owned practical citation after acceptance. Mentors qualify through Spell Finisher; lessons grant no separate Insight, spell levels or native permissions.
- Page the Research hub so all seven sections remain reachable at compact GUI scales. Add dedicated request/snapshot guards, bounded private persistence and provider-safe temporary-session cleanup.
- Protocol 58 requires matching clients/server. Cooperative and mentorship records each use independent schema 1; practice sessions are ephemeral. All 25 approved systems now have initial implementations; none is declared feature-complete. Storage and sheltered merchants remain queued while gaps and full-pack acceptance are finished.

## 5.6.118 - Case Files, practical trials and shop safety

- Start original #20 Arcane Case Files: two personal investigations assemble ordered, dated evidence from current accepted research and your own Bestiary. Accept, review and close dossiers without granting native progress or rewards.
- Start original #3 Practical Mastery Trials with Spell Finisher: explicitly enroll, then defeat three distinct hostile creature types through verified native Iron's spell damage. Confirm actual deaths after cancellation/revival checks; keep trial evidence separate from native ranks and ordinary cast counters.
- Add a compact RESEARCH hub from Contracts and Leads for Case Files, Trials, Bestiary and Contracts. Repair small-window contract layouts and refresh contract state after visiting child research pages.
- Harden shop payment, item delivery, receipts and special-order quote manifests. Detailed findings and test evidence are recorded in the release notes.
- Protocol 57 requires matching clients/server. Case Files and Practical Trials each add independent player/world schema 1. Roadmap reaches 22/25 started, three unstarted; none feature-complete. Storage and sheltered merchants remain queued.

## 5.6.117 - Exact Special Orders

- Start original #12 through Insight Shop > Relic Orders > Commissions > SPECIAL ORDER. Choose a catalog provider and an armor set, spellblade package or distinct accessory pair.
- Preview every item, its catalog price, a visible 10% handling fee (minimum 100 Insight), and the exact total before Shift-confirming. No random kit is purchased by this service; unavailable/incomplete packages are not charged.
- Bind one short-lived quote per actor to book, exact prepared package, time and dimension. Consume confirmation tokens on every attempt; recheck package data, prices, finances and empty main-inventory slots before staging payment and direct slot delivery.
- Retain catalog-price refund receipts without refunding the handling fee; record delivered manifests and actual totals in the existing book shop journal. No new persistent schema, delayed jobs, native progression grants or reputation rewards.
- Use known-provider controls, compact scrollable reports and request/expiry/painted-token guards. Rebind the live book and clear stale catalog quotes when returning from Special Orders or Restoration.
- Protocol 56 requires matching clients/server. Roadmap reaches 20/25 started, five unstarted; none feature-complete. Storage/workstations and merchant refuge remain queued.

## 5.6.116 - Planning bounds and restoration material safety

- Keep Build Planning usable at supported GUI sizes (workspace at least 320 x 224). Smaller windows show a readable resize notice and RETURN instead of negative-width inputs or overlapping editor/footer controls.
- Limit target-list wheel scrolling to the visible list, preserving the current target position when scrolling over editor fields, navigation or outside the page.
- Protect Amethyst Shards with customized serialized Forge capability data as well as named/tagged shards during restoration. Compare against a fresh plain shard from the same installed environment.
- Stage exact material debits before changing the book balance; perform no material inspection/provider callbacks inside the payment commit.
- No wire/schema changes (protocol 55). Original roadmap remains 19/25 started, six unstarted; none feature-complete. Storage and merchant refuge remain queued.

## 5.6.115 - Artifact Restoration

- Start original #10 with an in-book restoration service for damaged Arcane Horizons Eldritch armor, gated by completed current Equipment Field Study research.
- Quote the exact offhand artifact, plain Amethyst Shards and Insight. Shift-confirmation consumes a short-lived server token; changed items/tags/capabilities, research, books, dimensions, missing resources, expiry and replay cannot authorize a fresh payment.
- Stage repaired gear and book debit before committing. Preserve all non-durability item data and price restoration above any resulting salvage-value increase. Foreign gear and worn/Curio slots are outside this first slice.
- Add a scrollable RESTORATION page in Relic Ledger with explicit unavailable-quote states and safe response matching. Protocol 55 requires matching clients/server; no new persistent data format.
- Update future #26/#27 design toward a portable base: job workstation unlocks plus protected merchant residents with preserved favourite offers. Resident transfer and workstation unlocks are still planned, not implemented here.
- Roadmap reaches 19/25 started, six unstarted; none feature-complete.

## 5.6.114 - Observed Bestiary

- Start original #19 with server-targeted study of visible nearby creatures and private frozen specimen records. Open LEADS > BESTIARY; aim before opening the book, then STUDY.
- Record native fire-immunity flag, native mob group, observed maximum health and armor for up to eight distinct specimens of each of 64 types. Never infer species-wide weaknesses, resistance percentages or unsupported spell interactions.
- Bound loaded-entity scans, stop at obstructions, exclude players/dead targets, and reject unsafe provider callbacks before recording. Studying changes no creature health, inventory, mastery or native research.
- Add searchable/filterable scrollable reports and Shift-confirmed owner/revision-checked removal to free capacity. Preserve unsupported saves read-only and ignore late/unrelated replies.
- Protocol 54 requires matching clients/server; new Bestiary schema 1 is independent of other progression. Roadmap reaches 18/25 started, seven unstarted; none feature-complete.
- Record Merchant Binding as a future #26/#27 design proposal, separate from Bestiary study; no villager capture or imported trades are implemented in this build.

## 5.6.113 - Rumors and research leads

- Start original #17 with three contract-gated research leads and datapack-authored clue rules. Open Field Notes > MY MAP > LEADS to discover eligible notes, read them, pin them and open the suggested book section.
- Retain frozen player/world-owned clues with read/unread state and up to eight pins. Only discovered clues are transmitted; changed/removed author rules archive old notes and disable their navigation.
- Reject stale/other-owner edits, preserve unsupported lead saves read-only, and validate bounded author text, catalogs and wire payloads. Guidance grants no locations, spells, mastery or rewards.
- Stop partially decoded unsupported contract saves from exposing completion evidence to leads, trophies or other observers. Add explicit unavailable contract-board state without overwriting saves or title preferences.
- Refresh map state after returning from My Places/Leads, and recheck leads after visiting a suggested destination. Protocol 53 requires matching clients/server; new leads schema 1 is independent of existing progression.
- Roadmap reaches 17/25 started, eight unstarted; none feature-complete. Storage/workstations remain queued.

## 5.6.112 - Book-market reputation

- Start original #13 with player/world-owned book-market standing and a REPUTATION board. Successful original-item or Insight trades can earn up to four points per game day, capped at 100.
- Award each stable offer at most once per player/day, retaining credit identity across checkout-token rotation and copied books. Failed checkouts, snapshots, returns and ordinary villagers grant nothing.
- Earn up to 1%, 2% and 3% reductions on eligible Insight quotes at 10, 30 and 60 points. Keep original barter costs unchanged and preserve minimum prices and existing salvage floors.
- Bind Insight checkout to the exact displayed quote. Reject stale prices before payment; retain the original price if an optional item callback makes its salvage floor unsafe to evaluate.
- Protocol 52 requires matching clients/server; new reputation schema 1 is independent of existing progression. Roadmap reaches 16/25 started, nine unstarted; none feature-complete. Storage/workstations remain queued.

## 5.6.111 - Library reader and private notes

- Deepen original #22 with separate recipient-private annotations on kept shared observations. Exact entry revision and previous note prevent stale overwrites; clearing or removing a copy clears only its private annotation.
- Add a scrollable READ view for complete spell order, timing, original note and confirmed private note, plus MY NOTE editing. Include private notes in the owner's library search.
- Fetch a fresh library list when returning from the reader. Expired, duplicate, unrelated or unsupported replies cannot confirm an edit or re-enable uncertain editing.
- Migrate shared-library schema 1 to 2 with empty private annotations; preserve malformed/future formats read-only. Sender notes, sharing quotas, native mastery and unlocks remain independent.
- Protocol 51 requires matching clients/server. Original roadmap remains 15/25 started; none feature-complete. Storage/workstations remain queued.

## 5.6.110 - Shared Research Library

- Start original #22 with explicit sharing of saved spell-sequence observations and notes to an online player, an inbox, and a retained library.
- Verify the sender's exact saved source and note; recipient-owned revisions protect keep/remove actions. Bound received records and daily sends without changing casts, mastery, rewards or native unlocks.
- Preserve unsupported shared-library data read-only and keep private player/world ownership across copied books. Add server-confirmed actions, safe request expiry and compact library controls.
- Protocol 50 requires matching clients/server. New shared-library schema 1 is independent of progression formats. Original roadmap reaches 15/25 started; none is declared feature-complete. #26 storage/workstations remain queued.

## 5.6.109 - My Research Places

- Extend original #18 with up to sixteen private named locations captured from the live player's server position. Open Field Notes > MY MAP > MY PLACES for capture, search, map overview and Shift-confirmed removal.
- Keep places player/world-owned: copied books do not expose another player's coordinates. Requests accept no player UUID, dimension or coordinates. No terrain, teleport, portal route, research or reward authority is added.
- Preserve unsupported/malformed location saves read-only; retain empty-owner revisions to reject stale requests. Bound coordinates, labels and owner capacity, with strict snapshot validation and pending/painted-selection safeguards.
- Polish the original map toolbar into three non-overlapping controls and add compact personal-map layouts. Protocol 49 requires matching clients/server; new personal-place schema 1 is separate from existing progression data.
- Original 25 remain underway; #26 storage/workstations remain queued.

## 5.6.108 - Relic orders and returns journal

- Extend original #14 with retained observations of successful relic catalog orders, commissions, item returns and salvage. Show actual item counts, opaque variant digests and paid/received Insight in a separate RELIC ORDERS view.
- Preserve unsupported/malformed journal data without blocking normal checkouts. History is bounded, book-owned evidence—not purchase receipts, refund rights, lifetime totals or replay authority. Earlier transactions are not reconstructed.
- Fix journal duplicate/late response acceptance, timeout invalidation, compact controls and unavailable snapshots implying a confirmed zero balance.
- Widen salvage quote arithmetic before caps; normal legitimate quotes retain their values, while extreme enchantment levels cannot overflow and nonpositive invalid levels add no bonus.
- Reject unsupported/malformed book financial data before catalog/commission delivery or buyback consumption. Central Insight debit can no longer report success after writing to a detached rejected-book compound; journal failures expose no confirmed zero balance.
- Protocol 48 requires matching clients/server. New book shop-journal schema 1 is separate from other progression formats. Original 25 remain underway; #26 storage/workstations remain queued.

## 5.6.107 - Personal notebook annotations

- Extend original #5 with private single-line notes on saved observed spell sequences. Explicit saves change only the owner's annotation, never cast evidence, mastery or foreign progression.
- Require the exact saved pattern and expected previous note before changing text. Reject stale edits, unknown bookmarks, unsupported storage and unsafe/oversized text; empty notes clear existing annotations.
- Add a separate saved-note editor band, searchable confirmed notes, safe draft normalization before strict request validation and explicit draft-discard notices. Guard optional-provider notebook lookup failures with empty unavailable replies.
- Bookmark schema 2 migrates version-1 pins without inventing notes and preserves invalid/unsupported roots read-only. Protocol 47 requires matching clients/server.
- Original 25 remain underway; #26 storage/workstations remain queued.

## 5.6.106 - Owned gear appraisal picker

- Extend original #9 with a read-only picker for native inventory, armor/offhand and functional Curios items. Relic Ledger > APPRAISE GEAR opens searchable server-produced rows; no item NBT is sent by the client.
- Bind inspection to the player's current catalog token, book, stable slot and exact captured item state. Reject changed/moved items, expired/replaced catalogs, wrong owners and rollback instead of silently choosing another copy. No items are reserved, moved, consumed or modified.
- Use bounded inventory/Curios scanning and isolate provider failures. Direct reports remain unable to save plan goals or invoke shop actions; standard-slot comparisons do not simulate Curios effects.
- Protocol 46 requires matching clients/server; persisted schemas are unchanged. Original 25 remain underway; #26 storage/workstations remain queued.

## 5.6.105 - Saved observed spell sequences

- Extend original #5 with personal server-owned bookmarks of verified observed sequences, accessible through Casting Loadout > NOTEBOOK. Saved records retain their original evidence after rolling ledger retention removes the source events; they do not create casts, mastery or proven synergies.
- Bound bookmarks to eight per player and 2,048 owners. Preserve invalid/unsupported bookmark saves read-only. Verify new pins against the server's current personal observations, reject stale/fabricated patterns and keep removals owner-scoped.
- Replace the notebook's long plain report with selectable Observed/Saved cards, search, paging, a normal-width detail pane and compact fallback. Full hover details preserve exact IDs/timing; painted-record binding and timeout invalidation protect actions.
- Reject empty-path spell/dimension IDs as notebook evidence and break malformed chains safely instead of crashing snapshot construction.
- Protocol 45 requires matching clients/server. Bookmarks use separate schema 1; existing progression formats are unchanged. Original 25 remain underway; #26 storage/workstations remain queued.

## 5.6.104 - Durable survey evidence and Field Notes polish

- Persist per-player/site unique four-block survey cells. Revisiting cells, logging out and reloading no longer reset new evidence; validate exact positions, dimensions and deadlines before accepting a cell.
- Field storage schema 2 preserves legacy counts and reward receipts without inventing historical locations. Invalid/current missing-cell data remains whole-root read-only. Historical cells from schema 1 cannot be reconstructed.
- Add server-confirmed title selection/rejection/read-only notices, with bounded text and exact request correlation. Protocol 44 requires matching clients/server.
- Give Field Notes Sites/Adversaries bounded separate text columns, full wrapped hover details, consistent summary cards and scroll clamping. Refresh the open Sites page every two seconds without changing research state.
- Continue original #16/#24 repairs; original 25 are not declared feature-complete. Storage/workstations remain future #26 work.

## 5.6.103 - Earned Grimoire titles and Field Research save preservation

- Extend #24: choose or clear an earned trophy title and display it in the main book header/Index. Preferences are player/world-owned, eligibility stays server-confirmed and copied books grant no titles or power. New bounded cosmetic SavedData version 1 preserves unsupported data read-only.
- Protect Field Research saves from future-version reinterpretation, duplicate-ID overwrite and silent record/receipt loss. Preserve whole invalid/unsupported/oversized roots read-only; reject all field mutations before changing data and reject full-capacity creation without eviction or phantom sites.
- Add explicit Field Notes/map/operator notices and capacity-aware generation. Field schema remains 1 and contract schema 7; legitimate legacy records and historical operator completions remain supported.
- Protocol 43 carries selected-title actions/results and field-storage status; matching clients/server required. Survey revisit tracking and trustworthy healing/cast-outcome integrations remain separate unfinished work.

## 5.6.102 - Trophy Cabinet and parallel field/shop/GUI repairs

- Start #24 with six read-only cosmetic trophy records from retained completed player/world contracts, accessible via CONTRACTS > TROPHIES. No copied-book awards, rewards, customization or power; exact bounded server responses and compact card geometry.
- Fix nearest-incompatible field sites blocking valid matching sites; filter targets/providers/tags/radius first and use stable UUID ties. Reject dead/spectator/bookless actors and already-cancelled death/pickup callbacks while preserving foreign encounter exclusions.
- Correlate barter preview requests/replies with exact UUIDs; consumed, superseded and expired replies cannot restore confirmation. Ordinary unsolicited market updates and authoritative checkout remain supported.
- Prevent salvage provenance multiplication/sum overflow without changing normal quotes or existing caps.
- Repair compact contract/barter footer overlaps, hide contract cards that cannot fit and add drawn-binding-safe wheel paging. Protocol 42 requires matching clients/server; storage remains 7.

## 5.6.101 - Ordered Field Expedition and deadline repair

- Start original #16 with a personal Survey > Casting > Defense chain through existing operator-created default Field Research sites. Persist exact ordered site checkpoints; show next-stage guidance and permit one explicit 60 Insight claim after completion.
- Require actual participant completion transitions, correct definition/objective pairs, post-acceptance timing and distinct site UUIDs. Ignore early/out-of-order stages, generic reward collection and historical events. Preserve existing fieldwork contracts and separate site rewards.
- Reconstruct chain progress from bounded valid checkpoint evidence, preserve prior records/receipts, and retain semantic-change pauses. No automatic site generation, arbitrary quest graphs, combat-proof inference or mastery grants.
- Prevent overdue sites accepting progress, completion/cancellation or stage edits before the periodic expiry sweep; hide overdue sites from active queries.
- Protocol 41 and contract storage 7 require matching clients/server and matching backups before downgrade. Full-pack graphical/gameplay acceptance remains pending.

## 5.6.100 - Casting Repertoire contracts and stale-response repair

- Extend Research Contracts with CAST_VARIETY: count exact distinct spell IDs from successful post-acceptance Master Grimoire Iron/direct-native casts. Add Casting Repertoire, three spells with a one-time explicit 30 Insight claim; no mastery-rank or combat/healing proof is invented.
- Preserve cross-callback/reload deduplication, player/world ownership, exact filters, semantic-rule pauses and payment receipts. Failed, bulk, external, pre-acceptance and bookkeeping observations do not count. Existing Iron-only practice rules remain unchanged.
- Consume contract response UUIDs and invalidate timed-out requests so duplicate/late replies cannot restore stale UI state. Avoid an unnecessary refresh when resizing a loaded board.
- Protocol 40 requires matching clients/server. Contract storage 6 migrates prior progress/receipts; older builds preserve it read-only. Restore matching world/player backups before downgrading.

## 5.6.99 - Same-copy saved orb goal audit and mixed-cap planning repair

- Extend original roadmap #8: Build Planning > item INSPECT > ORB ROUTES now begins with a joint audit of all saved exact-orb goals for that item on the one selected variant. Preserve unrelated installed investment, calculate deficits from desired totals, and distinguish MET, FITS, BLOCKED and UNAVAILABLE.
- Do not merge upgrades from different copies or treat a base example as owned completion. Check shared attribute magnitudes across definitions/signs/operations, native count limits, item eligibility and finite/integer arithmetic; leave XP, reagents, native recipes and actual anvil output authoritative.
- Fix a false mixed capped/uncapped fresh-plan conflict: actual anvil rules allow uncapped additions first and capped additions afterward. Installed capped investment still counts against a future uncapped application and cannot be reordered.
- Keep all audit operations read-only on copies and prepend bounded guidance ahead of existing independent routes. Preserve existing goal progress semantics and storage/wire formats.
- Update future #26 scope: former #27 becomes storage-linked crafting, enchanting, anvil and smithing workspaces with earned service unlocks, after the core storage implementation. No storage, workstations or service gates are enabled by this release.

## 5.6.98 - Planned-spell guidance, compact report polish and ink-count safety

- Add Build Planning SPELL target > GUIDE, replacing a missing inspection action with a bounded server-produced next-step report. Show desired/stored levels, native learning requirements, current book cast ranks, first-inscription advice, next-level mastery/Insight/ink requirements and recorded historical source IDs.
- Retain exact plan/revision/painted-row identity, owned-book request authorization, bounded sanitized immutable responses and consumed UUID correlation. Invalid/stale/future/disabled/native-provider references fail closed or display explicit integration limits. No purchases, class/loadout changes, upgrades, materials or discovery grants.
- Correct spell-row tooltips that previously described inventory counts; distinguish inscribed-level evidence from casting permission. Keep compact guide footer controls separate, including narrow 224-pixel panels, and distinguish below-minimum/above-maximum spell targets.
- Accumulate ink quantities in long arithmetic and saturate the exposed count, preventing oversized modded stacks from overflowing into false missing-material reports.
- Record #26 as a new future in-book storage build and #27 as planned player/world-owned service progression with book anvil/enchanting. User chose no grandfathered access for current test players. These later systems are not activated in this build.
- Protocol 39 requires matching clients/server; storage formats are unchanged.

## 5.6.97 - Native cast evidence and optional-provider failure guards

- Extend roadmap #5 notebook evidence to successful direct native-provider casts through the Master Grimoire. Record a distinct native_spell_cast event only after provider success, and apply permitted CAST field objectives without fabricating discovery or changing Iron-only practice-contract rules.
- Guard optional-provider page validation, native capability selection and cast execution against runtime/linkage failures. A failed/unavailable provider awards no AH counters, study currency or notebook evidence; arbitrary provider side effects are not claimed to be reversible.
- Resolve Wizardry cooldown metadata before native execution/mana debit, avoiding that specific late reflective failure after an effect already happened. Native costs and cooldowns remain provider-owned.
- Add real-use fixture coverage for success, false results, exceptions, missing providers, main/offhand source, field versus discovery/contract semantics, reload and mixed native/Iron notebook observations. Wire protocol 38 and storage versions are unchanged.
- Record future #26 storage integration proposal separately; supplied project ZIP lacks its own source files. No storage feature, reference code or assets were installed.

## 5.6.96 - Observed Spell Combination Notebook and ledger save safety

- Start roadmap #5 at Casting Loadout > NOTEBOOK: a read-only, searchable, paged view of short server-observed Iron-event Master-cast sequences. Include first discovery casts, group up to sixteen patterns of two to four spells, and show latest timing/dimension and retained-window counts.
- Use only the requesting player's newest 128 persisted Research Ledger events. Break sequences on foreign-source casts, uncertain same-tick order, dimension/timing discontinuities and invalid evidence. No simulated synergy, combat results, native-provider coverage claims, cast/reward actions, custom notes or progression grants.
- Preserve newer/invalid Research Ledger root formats read-only rather than overwriting them as version 1. Keep legacy versionless data readable; sanitize ledger text without modifying caller tags or expanding retention limits.
- Add exact book/request-correlated bounded notebook snapshots, explicit timeout handling and a matched themed launcher/report page. Protocol 38 requires matching clients/server; ledger storage remains version 1.

## 5.6.95 - Direct held-item appraisal and safe equipment reports

- Relic Ledger > APPRAISE HELD inspects the server's current main hand or offhand without creating a Build Plan. Switch hand, choose a standard comparison slot, filter/paginate appraisal, orb-route and acquisition reports, and refresh after gear changes.
- Direct mode is read-only: it cannot save orb goals, open plan-target purchases, equip gear or sell items. Native item NBT stays server-side; quotes are one-item estimates and checkout remains separate. Empty/provider-unsafe hands show explicit unavailable reports.
- Fix finite attribute sums/products and comparison deltas overflowing into Infinity/NaN. Discard partial numeric comparisons when provider data exceeds safe numeric bounds.
- Sanitize report titles, custom names, orb labels and lines against formatting/control characters while retaining bounded immutable wire data.
- Clear previous equipment evidence while new hand/slot requests are pending. Protocol is now 37; storage formats are unchanged.

## 5.6.94 - Personal Research Cartography and dimension-aware field ordering

- Start roadmap #18 at Field Notes > Sites > MY MAP: a north-up horizontal overview of sites with the requesting player's persisted contributions, selected-site details, four view ranges and saved reference pins.
- Store up to 16 site UUID bookmarks per owned book, never coordinates/discovery authority. Revalidate personal participation before pinning/exposing coordinates; copied books and unavailable refs cannot reveal another player's sites. Unavailable refs can be unpinned.
- Bound responses to 64 personal sites, prioritize pins and current dimension, disclose omitted sites, guard revisions/requests/schema and preserve malformed/future bookmark data unchanged. No terrain, chunk loading, waypoint-mod dependency, teleporting, portal scaling, purchases or rewards.
- Fix the general field ledger ordering so other-dimension coordinates are not ranked as nearby local coordinates. Fit Sites summary cards to available width and bound its map-launch heading.
- Add fifteen backend/privacy/storage/wire tests and ten map projection, compact-footer geometry, extreme-coordinate, dimension-ordering and wire-validation regressions.
- Protocol is now 36 on both client and server. Contract storage remains 5; map bookmarks use their own version-1 field.

## 5.6.93 - Wishlist/observed-stock notices and independent planning audit repairs

- Start roadmap #11: Villager Market > WISHLIST stores up to 16 exact base-item references per book with owned-book validation, revision guards, idempotent edits, bounded/request-correlated responses and unknown/future-data preservation.
- Mark wanted market outputs with a star. During this book UI session, notify once when an observed profession changes from no in-stock matching output to an in-stock one. Opening a view or changing the wishlist establishes a baseline, not a fake restock. No global/offline polling, reservations or native-villager changes.
- Fix planning replies lacking request identity: delayed equal-revision refreshes cannot acknowledge newer edits or orb-goal saves. Consume/invalidate report/save IDs and preserve explicit Refresh requirements after timeouts/changed plans.
- Fix Orb Goal Picker SAVE GOAL using a live filtered-row index. Bind to painted definition IDs/maxima, invalidate between views, preserve server validation, and match parchment inputs/framed controls/disabled paging states.
- Add 28 regressions across wishlist persistence/validation/wire data, observed availability, plan correlation and orb-selection binding. Maintain an independent acceptance-gap audit for all started systems.
- Network protocol is now 35; matching client/server builds are required. Contract storage remains 5; wishlist storage is a separate version-1 book field.

## 5.6.92 - Book-market trade/price journal and Insight statistics repair

- Start roadmap #14: JOURNAL in Villager Market opens MARKET TRADES and INSIGHT LOG with search, paging, refresh, parchment inputs and selected tabs. Read-only server responses are owned-book validated, rate-limited, bounded and request-UUID correlated.
- Record at most 24 successful book-market purchases per book: original result/inputs, chosen payment, quoted Insight alternative, tier/profession, game tick and a native-variant digest. Native inputs and Insight paid remain distinct. Failed/replayed transactions are not recorded; journal failure cannot block or repeat payment.
- Compare quoted terms with the prior retained purchase of the same variant, including input quantities and Insight-price changes. Do not compare different native/tag variants or pretend these are global/live market price observations. Earlier purchases and other shop types are not reconstructed.
- Preserve unknown, future and malformed journal data without overwriting it; recording pauses for that journal, not the market. The journal never controls refunds, rewards, stock, progression or checkout.
- Fix rolling Insight earned/spent display overflow with long arithmetic, bound reads to the latest 12 validly typed candidate entries without rewriting NBT, and label Statistics as RECENT INSIGHT rather than implying lifetime totals.
- Add fifteen regressions for real payment modes, failed/replayed trades, persistence/retention, variant-price comparisons, future/malformed data, copied-book non-authority, journal-failure isolation, integer extremes and bounded/correlated packets.
- Network protocol is now 34; matching client/server builds are required. Contract storage remains 5; journal storage is a separate version-1 book field.

## 5.6.91 - First Barter Planner slice and market click/search repairs

- Start roadmap #15: click a book-market row's text/details to open BARTER PLANNER. Show the selected transaction's required, allocated and missing original inputs, result/stock and whole-trade Insight alternative. No purchase or reservation is performed on this page.
- Share one allocation model between preview and server checkout: exclusive matches before shared matches, NBT-subset requirements, no double-counting, inventory/offhand only, and protected Master Grimoire exclusion. Incomplete plans never consume partial inputs. Provider matching receives copies and failures decline allocation.
- Refresh the exact profession/tier/slot/token using the existing authoritative snapshot packet. A changed token becomes an explicit stale offer, never a silently selected replacement. Local inventory evidence updates twice per second and is labeled as preview; checkout remains authoritative.
- Bind market clicks to painted rows and invalidate on snapshots/search/profession changes and reinitialization. Fix case-sensitive multiword result-name search; provider naming failures fall back to registry IDs.
- Add twelve regressions for shortage counts, overlapping and NBT-specific inputs, protected slots/books, immutable allocations, preview/commit parity, token/page invalidation, search normalization and existing snapshot packet data. Protocol remains 33; contract storage remains 5.

## 5.6.90 - First Relic Appraisal slice and inspector hardening

- Start roadmap #9 inside Build Planning > INSPECT > APPRAISE (the former DETAILS tab). Retain durability/enchantment details and add current one-item buyback/salvage estimates for owned variants, active orb definitions/counts, and bounded historical AH provenance.
- Distinguish base examples from actual owned variants; withhold example salvage estimates. Explain pooled stackable receipts, unknown native acquisition history, historical checkpoints versus active bonuses, and checkout revalidation. Appraisal never sells, repairs, normalizes receipts or changes gear/progression.
- Fix malformed upgrade roots/maps being treated as fresh empty investment. Reject oversized saved definition maps and totals outside native integer range before decoding; unknown/malformed data remains unchanged and no fresh-capacity claim is made.
- Polish the report's parchment input, framed/selected tabs, disabled end-page buttons, result-area-only wheel scrolling and full status hover text.
- Add thirteen appraisal/guard regressions, including actual versus historical investment, quote parity, one-item stack values, malformed/oversized/overflowing/unknown data, read-only preservation, bounded text and existing packet correlation. Protocol remains 33; contract storage remains 5.

## 5.6.89 - Safer, clearer planning target picker

- Bind CHOOSE actions to immutable copies of the last drawn page. Search changes, paging, resize/reinitialization and closing invalidate those bindings; a between-frame click cannot silently choose a replacement result.
- Match the planning workspace with parchment search inputs and framed purple/gold controls. Disable unavailable page buttons, show an explicit empty-search message, and bound headings/counts to their available space.
- Restrict picker wheel paging to the result area, avoiding accidental page changes while interacting with the search/header/footer.
- Add three regressions for painted-page selection, invalidation, mutable-catalog isolation and invalid/empty page bounds. Protocol remains 33; storage and native item/refund data are unchanged.

## 5.6.88 - Build Planning redesign and purchase stacking repair

- Replace the always-expanded Build Planning form with a target-first workspace and collapsible EDIT PLAN panel. Add parchment inputs, framed controls, readable spell names/icons, status-accented target cards, compact page counts and mouse-wheel scrolling.
- Fit three target rows at the screenshot's compact 242-pixel panel height instead of one; hide target rows while editing when there is no safe room. Keep row text out of action columns and bind clicks to the drawn snapshot/plan.
- Fix unique order IDs preventing equal-refund stackable purchases from combining. Canonical stackable receipts retain the exact per-item refund; different refund values and native/custom NBT remain separate. Nonstackable tools remain nonstackable.
- Opening an owned Master Grimoire repairs recognized legacy receipts in main inventory/offhand without moving/merging slots, changing counts, stripping native tags or editing save files. Players can then combine compatible old purchases normally. Unknown/future/malformed receipt shapes are not rewritten.
- Keep one-item buyback and stale-fingerprint checks. Rounded-zero refunds and commission pools cannot gain value through stacking. Receipted purchases still stay separate from unreceipted found/crafted items; refund entitlement is not removed or fabricated.
- Fix Source Library labels/tooltips generated from empty spell containers (such as None Scroll): show the generic source item name and explain that original stack NBT is not retained.
- Protocol remains 33 and contract storage remains 5. Visual/full-pack acceptance remains separate from headless geometry and transaction regressions.

## 5.6.87 - Pack-author acquisition guidance

- Add server datapack acquisition hints for exact item references, with guide/research/exploration/loot/trade categories and optional required-mod conditions. Show source IDs and explicit AUTHOR/unverified-availability labels inside INSPECT > ACQUIRE.
- Load hints through the normal reload listener; validate strict strings, IDs, kinds, bounds and mod conditions. Reject executable/reward/unlock/price fields, formatting/control characters and unknown schema fields. Bad files are isolated and diagnostics are bounded.
- Cap the catalog at 256 hints, six per item and 1024 validated files in stable resource-ID order; remove obsolete hints on reload without storing them in books or requiring client datapacks.
- Add a native Master Grimoire recipe-browser hint; do not invent third-party locations, loot, prices or unlocks.
- Fix long report merging so author provenance, the native overview, shop hints and trailing scope/limit warnings remain visible. Omitted middle recipe details are explicitly marked.
- Protocol remains 33 and contract storage remains 5; no native villagers, drops, progression, inventories or saved player data are changed by hints.

## 5.6.86 - Shared-material acquisition previews

- Add a bounded base-ID allocation preview to each expanded acquisition recipe. Repeated ingredient slots and overlapping alternatives share one supply pool; an available unit cannot be assigned twice within that preview.
- Use max-flow reassignment rather than a greedy choice, so flexible ingredients can leave scarce alternatives for restricted slots. Show total required/allocated/unallocated units and a bounded item-use breakdown.
- Flag incomplete slot/alternative views and avoid treating their unallocated units as definitive shortages. No native craftability promise, reservation, consumption, recursive plan, NBT/custom-match verification or cross-plan allocation is introduced.
- Preserve supported recipe guidance if the separate shop-listing lookup fails. Refresh still captures a new inventory snapshot; nothing auto-spends or auto-crafts.
- Protocol remains 33 and contract storage remains version 5; this adds bounded report text, not new wire fields or save formats.

## 5.6.85 - In-book acquisition recipe guidance

- Add INSPECT > ACQUIRE for planned item targets: server-confirmed recipe IDs/types, output quantities, batches for missing base-ID items, shaped layouts, ingredient alternatives and independent inventory/functional-Curio base-ID counts.
- Expand static shaped/shapeless crafting, cooking and stonecutting only. Mark dynamic/custom/smithing/ritual/loot/trade acquisition as unexpanded; missing recipes are not proof that an item is unobtainable. Do not infer native unlocks, NBT matching, fuel, stations, XP or joint material sufficiency.
- Bound scans to 8192 recipes, reports to four routes, ingredient entries to 18 and alternatives to six. Disclose omissions and isolate unsafe recipe callbacks without discarding other supported routes. Never craft, spend, grant items or unlock recipe/progression data.
- Keep FIND IN SHOP available alongside recipe guidance; catalog hints remain subject to checkout validation. Cap the existing build-summary recipe scan and disclose incomplete evidence.
- Protocol 33 adds bounded acquisition lines to the server equipment report. Contract storage remains version 5.

## 5.6.84 - Contract board and durable payment receipts

- Add ALL / ACTIVE / READY / DONE / PAUSED contract views, ready-first stable ordering, page counts and clearer record-only/reward/receipt states. Filtered-row actions use the displayed contract ID and retain Shift-click claim confirmation.
- Separate per-player paid-contract IDs from progress definitions and counts. Version-4 claims migrate before progress parsing; missing distinct evidence or an unreadable definition cannot reset a paid reward. Missing progress is not presented as fabricated acceptance/completion.
- Retain receipt-only owners across saves, include their receipts in ownership limits, and reject repeat acceptance/payment for a paid contract ID. Removed catalog entries retain their private receipts.
- Preserve malformed/oversized receipt lists, duplicate owners and wrong-typed legacy owner/contract lists read-only instead of truncating payment history. Restore exact-subject evidence only when it matches the accepted filter; clear invalid detailed evidence gains.
- Contract storage version 5 and protocol 32 require matching builds and corresponding world/player backups before downgrading. Normal save/reload replay protection is not cross-file crash-atomic payment recovery.

## 5.6.83 - One-time research awards

- Add three new optional contracts: Practical Research Award (75 Insight), Equipment Research Award (50), and Field Research Award (100). Older contracts remain record-only; no retroactive payout is added.
- Display server-confirmed reward terms before acceptance and require Shift-click CLAIM after completion. Reward amounts are never supplied by the client.
- Persist claims per player/world, independently of book identity. Copied/replacement books, repeated packets and normal save/reload cannot reset a claimed contract.
- Freeze rewards with accepted rules, reject stale/changed/removed rules, and retain unpaid claims when the receiving book is unsupported, stacked, or too close to the Insight cap. Stage changes before updating the actual book and record awards in its Insight journal.
- Add strict integer datapack `insight_reward` (0-1000, default 0). Protocol 31 and contract storage version 4 require matching builds and a world backup before downgrading.
- Claims use Minecraft's normal world/player saves, not a cross-file atomic transaction. A process crash or independently restored world/player files can desynchronize payment and claim state; no crash-proof exactly-once guarantee is made.

## 5.6.82 - Worn-equipment research contracts

- Add the datapack worn_equipment objective and Equipment Field Study: observe distinct types in worn armor or functional Curios after acceptance, cumulatively rather than simultaneously.
- Exclude inventory, hands/offhand, cosmetic Curios and nested containers. Re-equipping a previously observed type does not increase progress; exact subject filters require target 1.
- Inspect once per second on the logical server only for pending, matching equipment contracts. Completed/paused/unaccepted rules do not request scans; dead/spectator players are excluded. Isolate addon slot failures and issue a throttled warning.
- Persist distinct worn evidence, receipts and normal completion notices. Upgrade contract storage to version 3 so older builds preserve the new objective read-only instead of dropping unknown records.
- Saturate oversized inventory counts rather than overflowing into negative planning totals. Protocol 30 requires matching clients and servers.

## 5.6.81 - Actual field completions and contract evidence

- Advance fieldwork contracts at the site completion transition, independently of reward collection, book possession or contributor login. Record site UUIDs to count each site once, including distinct same-definition sites completed in one tick.
- Stop delayed reward-collection ledger entries from counting as new contract fieldwork. Previously recorded contract counts are retained; old completed sites are not replayed.
- Add bounded last-counted evidence, actual capped progress gain and acceptance/evidence ticks to contract reports. Show a one-time completion notice without granting rewards.
- Persist interleaved same-tick practice deduplication and clamp malformed restored evidence gain to observed progress.
- Protocol 29 requires matching clients and servers. Contract world storage remains additive version 2.

## 5.6.80 - Datapack contracts and reload-safe progress

- Add server-side contract JSON definitions with practice, distinct discovery, fieldwork and observed crafted-item objectives, exact subject filters, and revision numbers.
- Freeze accepted rules in world data. Removed or semantically changed definitions pause without erasing or reinterpreting progress; matching restored rules resume it. Migrate 5.6.79 records with their original built-in rules.
- Send bounded server definition metadata to clients rather than relying on matching client datapacks. Validate the displayed rule token before acceptance to reject stale reload-era choices.
- Add Arcane Fabrication as a shipped datapack contract. Count legitimate same-tick crafting outputs separately; reject fractional/oversized targets, impossible exact-subject discovery goals and unsupported reward fields.
- Protocol 28 requires matching clients and servers. No rewards are granted by contracts in this slice.

## 5.6.79 - Optional Research Contracts foundation

- Add Research Contracts inside Build Planning: accept practice, distinct spell-discovery and fieldwork objectives, then refresh server-observed progress.
- Store acceptance/completion by player UUID in overworld SavedData, independent of copied or transferred books. Count only post-acceptance evidence; repeated acceptance never resets or repeats completion.
- Bridge the existing Research Ledger observations, including zero-payout field completions. Practice currently requires verified Iron casts attributed to the Master Grimoire; arbitrary native providers need explicit adapters.
- Retain bounded completion records, reject unknown objectives, preserve newer storage formats and refuse new owners at capacity instead of evicting completed records. This first slice awards no items, Insight or foreign progression.
- Improve dependency auditing to include declared nested Forge jars, eliminating false missing-library reports for both Yay Test Pack and Magic Play Test. This checks ID presence, not version/gameplay compatibility.
- Protocol 27 requires matching clients and servers.

## 5.6.78 - Filtered planning views and safer recovery

- Add All, Missing, Ready and Unavailable planning views. Missing includes unavailable references; every filtered action maps to the original server row.
- Require Shift confirmation when removing an item that also removes linked orb goals. Removing an individual goal still removes only that goal.
- Require a fresh server response after planning or equipment-report timeouts before editing again; grey out row actions while pending or awaiting recovery.
- Prevent plan cycling during pending requests and clear timed-out creation-selection intent. Keep filtered views presentation-only, without changing targets, inventory, Insight or network protocol 26.

## 5.6.77 - Stable planning selections and direct orb editing

- Update existing item, spell and orb targets in place instead of moving their rows to the end. Quantity edits remain possible at the target limit.
- Bind the equipment inspector to its plan and exact item ID, then re-find that item after plan snapshots. Ignore older snapshots; invalidate outstanding inspection reports after revision changes and stop editing removed items.
- Add ORBS shortcuts on linked upgrade-goal rows. Refresh inspection options after plan changes before saving further goals.
- Correct outdated planning guidance that claimed no upgrade checks existed. Protocol remains 26.

## 5.6.76 - Accurate orb supplies and shared-goal warnings

- Count planning supplies by their resolved exact orb definition, not base item ID. Exclude missing explicit definitions instead of guessing a replacement, and flag unsafe stock.
- Inspect inventory, armor, hands and functional Curios without duplicating held/worn inventory slots. Reuse one supply snapshot across plan goals.
- Warn on item targets when combined desired upgrades exceed shared attribute caps or the native total-upgrade budget. Individual goals remain independent observations, not proof of a completed combined build.
- Reject negative/non-integer saved upgrade counts in read-only planning instead of treating malformed investment as extra capacity. No saved item data is rewritten.
- Add full-name/ID/limit hover text and Ctrl+F to the orb picker; update outdated inspector guidance. Protocol remains 26.

## 5.6.75 - Saved exact-orb upgrade goals

- Add Plan Orb inside Build Planning's item inspector, with searchable server-listed definitions and a desired total on one matching item.
- Persist exact orb identities alongside item targets. Observe installed upgrades independently from owned reagents; report missing supplies and shared-cap restrictions without applying upgrades.
- Reject stale edits, missing parent targets, unavailable definitions and out-of-range quantities. Removing an item target also removes its linked goals.
- Retain unavailable addon goals without marking them complete. Read provider data through copies and flag unsafe or truncated inspection.
- Protocol 26 requires matching clients and servers.

## 5.6.74 - Equipment comparison and orb-route inspection

- Add Inspect on planned item rows, with server-generated Compare, Orb Routes and Details reports. Retain the filtered shop shortcut inside the report.
- Compare a base item example or distinct owned NBT variant against the current item in an automatic armor/hand slot or manually selected equipment slot. Keep addition, base multiplication and total multiplication separate; do not present item contributions as final player stats.
- Show actual durability/enchantment metadata and live orb definitions, existing shared-cap investment, remaining independent capacity and registered reagent counts. Respect native blacklists and unsupported-category total limits. Unresolved saved orb data never becomes a fresh upgrade budget.
- Keep all inspection read-only: provider APIs receive copies, no anvil preview is executed, no items/currency are consumed, and no equipment/spells/plan targets are changed.
- Bound report strings, row counts and owned variants; isolate unsafe provider metadata and correlate replies to the current request. Protocol 25 requires matching clients and servers.

## 5.6.73 - Searchable build targets

- Add an in-book target browser for installed item names and enabled Iron-registry spells. Search combines name/mod/ID words, ranks exact matches first and keeps stable pagination.
- Selecting a target fills its reference and clamps the preview quantity/level; Add still requires the existing server validation. Exact-ID entry remains available as an advanced fallback.
- Index item descriptions without constructing every modded ItemStack or invoking creative-tab providers. Isolate unsafe provider metadata, and show full names/IDs in wrapped tooltips drawn above the controls.
- Fix target-row button visibility after paging/removal and move the planning pager away from target cards at short GUI heights.
- Add six regressions for search matching/order, literal/no-match queries, quantity limits and pagination. No network protocol change from 5.6.72 (protocol 24).

## 5.6.72 - In-book Build Planning foundation

- Start the approved expansion roadmap with a Build Planning workspace accessible from Overview and Casting Loadout. Save eight named plans with up to 24 item/spell targets, pin a plan, and capture current equipped gear and active spells without applying a loadout.
- Add server-observed quantities/inscribed levels and honest acquisition hints: registered recipe outputs, catalog quotes and native research/archive guidance. Catalog-backed item targets open a filtered Insight Shop.
- Keep plans reference-only: no item grants, stat bonuses, Insight payments/rewards, spell unlocks, or changes to ordinary villagers. Base-item counts explicitly do not verify enchantments or upgrades; cosmetic Curios and container contents are excluded.
- Validate owned-book identity and independent planning revisions, bound saved/network data, retain missing provider references, and reject future-format book edits.
- Align Casting Loadout click targets with the displayed cards and wire saved-profile controls, with Shift-click deletion.
- Network protocol 24 requires matching client/server builds. The other expansion systems remain roadmap work, not claimed implementations.

## 5.6.71 - Unified Research Exchange checkout

- Send actual server catalogs and Insight quotes for inscriptions, relics/services and commissions. Shop displays no longer depend on a client's separate COMMON config or locally generated provider catalog.
- Add confirmed prices and one-use book checkout tokens to all three purchase paths. Stale/replayed requests and changed quotes are rejected before charging; native spell research remains authoritative.
- Use bounded catalog batches with full-snapshot assembly, rather than one oversized modpack packet or half-updated price lists. Successful and rejected checkouts refresh authoritative offers and book state.
- Add shared ready/price-low/price-high/name sorting for relics and commissions, provider filtering for commissions, complete-description hover previews, and Shift-click commission confirmation.
- Check commission reward composition before accepting payment. Field/awakened kits require every advertised category; armor sets use distinct equipment positions. Unavailable providers cannot supply simulated replacement rewards.
- Filter orb commissions to eligible equipment, require at least one real upgrade per advertised upgraded item, and describe higher counts as "up to" the native limit. Failed fulfillment charges nothing.
- Index relic lookups to avoid repeated full-catalog scans during inventory buyback and commission validation.
- Network protocol 23 requires matching clients and servers. Research Contracts/Acquisition Planner is a documented recommendation, not an extra currency or progression lock added in this release.

## 5.6.70 - Shop usability and transaction polish

- Show native inputs directly on villager-market cards, keep long names within their text columns, explain disabled payment buttons, and show game-time restock estimates for sold-out rows.
- Move the inscription result counter out of the market navigation buttons and bound the active-school description to the free space beside those buttons.
- Add Ctrl+F focus for the compact archive and Insight Shop searches. Read-only market refreshes no longer dismiss an unrelated action's pending state.
- Centralize item buyback validation: verify exact stack and confirmed price, credit only complete payouts, reject stale requests, and keep equipped armor protected until moved into normal inventory. Refresh inventory and Grimoire state after successful sales; report rejected sales without consuming anything.
- Grey out item/slot sales when their full payouts cannot fit. Explain zero-refund slot upgrades while preserving their physical-item return option.
- Fix overflow in high-value commission and durability refund calculations and prevent free commissions from minting minimum-one Insight receipts.
- Retry missing or temporarily unavailable trade rows at virtual restock, not during every snapshot. Remove malformed rows safely, preserve valid neighbors, and bound pathological persisted demand counters without changing normal villagers.
- Validate market currency policies, accept surrounding whitespace in native-only IDs, and disable Insight for malformed explicit valuations instead of silently treating them as cheap currency.
- Add eleven Forge regressions for payout capacity, item/price replay checks, worn equipment protection, refund arithmetic, market recovery/corrupt data, policy diagnostics, and sale packet serialization.
- Network protocol 22 requires matching client/server builds. Existing spells, mastery, Insight balances and valid saved market offers are retained.

## 5.6.69 - Server-owned villager book market and native payments

- Rebuilt the book market around persisted server-generated MerchantOffers and display-only client snapshots. Opening, searching, scrolling and buying no longer recreate enchantments, potion data or world-specific maps.
- Replaced sold-out rows from the same profession and exact career-level pool, preserving unrelated rows. Prefer different factories; a tier without another valid outcome stays sold out until its scheduled book restock.
- Added explicit native two-input trades alongside whole-transaction Insight payment. Currency-output buy orders such as paper -> emerald are available; both modes share stock and never silently fall back to another payment method.
- Validate exact row tokens and refresh tokens after every purchase/restock. Plan both inventory inputs before consuming either, including split stacks and required-NBT subsets; equipped armor/Curios are never consumed.
- Preserve stored offer NBT across book reloads and use vanilla demand updates when virtual stock restocks, without changing ordinary villagers, their workstation AI, gossip, reputation or registered arrays.
- Use fixed tier/slot ordering and server profession lists in the UI, with separate payment buttons, bounded labels, and native-input hover details.
- Add pack-facing exact item-ID valuation and native-only policies for foreign currencies/progression items. Insight quotes account for full transactions and direct salvage without imposing a flat career-level markup.
- Correct per-item refund receipts for stacked purchases and commission outputs so splitting a reward does not multiply the transaction refund. Native payments never fabricate an Insight spending receipt.
- Research covers all 13 vanilla professions, 65 career-level pools, and 290 registered vanilla factories, plus random/NPC/world-context factory behaviors. These vanilla counts are not a claim of complete Yay Test runtime verification.
- Network protocol 21 requires matching client/server builds. Expanded Forge regressions exercise actual checkout, replacement, native payments, stock, NBT, replay protection, NPC isolation and packet data.

## 5.6.68 - Relic Ledger lettering and layout repair

- Moved Catalog/Orbs/Addons/Conflicts navigation into the ledger header so page headings and compatibility summaries cannot run behind the tabs.
- Gave addon names, versions, and support states separate bounded columns, with two word-wrapped description lines per card and explicit ellipses for remaining overflow.
- Widened conflict authority labels and wrapped interaction subjects; full addon titles, versions, descriptions, and conflict details remain available on hover.
- Use five taller cards per page, shared render/click/scroll geometry, and visible result ranges so every entry remains accessible without mismatched hit targets.
- Removed heavy text shadows from ledger tab labels and retained the active purple/gold treatment; compatibility policies and server state are unchanged.

## 5.6.67 - Arcane Codex visual integration

- Restyled the compact two-page Grimoire to share the Arcane Index's purple binding, gold keylines, ornament artwork, layered parchment, selected-row treatment, and tab colors.
- Replaced vanilla grey navigation buttons and the black search box with themed controls, preserving vanilla button focus/activation/narration and scaled text-field input.
- Added framed spell details, softer mastery tracks, clearer filter states, numbered empty casting slots, and a provenance panel.
- Shortened and constrained upgrade requirements and refund labels to avoid crowding or text escaping their controls.
- Adjusted compact-screen scaling/centering to reserve space for the integrated header at small GUI sizes; spell actions and transaction rules are unchanged.

## 5.6.66 - Overview and Statistics header cleanup

- Removed the top-right element selector from Overview and Statistics, matching the Insight Shop.
- Share the selector visibility rule between rendering, mouse hit targets, and school-navigation keys so hidden controls cannot change the active element.
- Keep the selector available in Source Library, Casting Loadout, Spell Archive, and Advancement.

## 5.6.65 - Server-synced Curios Slot Undo and sell-back

- Fixed missing installed upgrades: Curios synchronizes modifiers as transient on the client, so Slot Undo now receives an authoritative server snapshot instead of inspecting client permanent modifiers.
- Display all occupied-capacity slot types, total capacity, owned upgrade counts, and explicit protection for base, equipment-granted, transient, and other-mod slots.
- Added direct Shift-click Insight sales alongside physical-item returns; exact modifier identities prevent a replay from selling another installed upgrade.
- Preserve purchase receipts through installation and undo. Purchased upgrades retain their existing 50% order refund; crafted, traded, and older untracked upgrades receive 60 Insight salvage, not a fabricated purchase refund.
- Check every disappearing equipment and cosmetic position, including capacity multipliers, before reducing slots; refresh the display after successful or rejected transactions.
- Added seven Forge regressions covering the actual Curios sync behavior, snapshot/transaction wire data, legacy ownership, replay rejection, real item installations, purchase receipts, occupied multiplied slots, and full Insight balances.
- Network protocol 20 requires the matching mod build on client and server.

## 5.6.64 - Insight shop search and layout repair

- Removed the element selector from the Insight Shop header, including its hidden mouse and keyboard school-navigation routes.
- Fixed shop search keyboard focus and rendered its text, panel, and mouse bounds together at the atlas scale; added a wider themed input and clear button.
- Enabled name, provider, and registry-ID search for inscriptions and inventory buyback as well as relics, commissions, and villager offers; slot undo searches installed slot types.
- Shared filtered lists between rendering, scrollbars, and transaction click routing, and preserved queries across window resizes.
- Kept catalog instructions out of the Type/Mod filter buttons and constrained long commission titles and reclaim instructions to their available space.

## 5.6.63 - Staff-use mastery repair

- Fixed right-click casts through Graybeard Staff and other Iron casting tools, which report the hand holding the tool instead of the spellbook supplying the selected spell.
- Resolve the selected Master Grimoire for delegated tool casts and retain its exact identity at pre-cast, without reading Iron's previous casting-item field.
- Keep the original supplier when the spell wheel changes during cast time, and clear transient selection records on completion or logout.
- Include cast source, slot and item in research evidence so future routing failures can be diagnosed from actual gameplay records.
- Added a regression using real Graybeard Staff item-use and Iron spell execution in both hands, checking ten casts reach spell and school mastery rank 1.

## 5.6.62 - Cast-key mastery synchronization repair

- Corrected the actual Iron 3.16 cast-key/quick-cast contract: it supplies an empty casting-item stack and identifies the source through the casting equipment slot.
- Resolve the exact Master Grimoire in the spellbook slot, indexed Curios slots or vanilla equipment, then update its per-spell, school and total use counters through the existing server snapshot.
- Removed pre-cast stack capture, which ran before Iron assigned the current casting item and could read the previous cast's source.
- Persist Curios book identities before updating counters; foreign books, scrolls and command casts cannot credit a nearby Master.
- Added Forge regression tests for 21 cast events, mastery advancement, snapshot serialization, multiple physical books and foreign-source rejection.
- Isolated broken provider items during server relic catalog discovery after the regression suite exposed a client-class lookup in an optional item.

## 5.6.53 - Mastery and atlas usability repair

- Fixed legitimate Master Grimoire casts remaining at zero when Iron cleared its transient casting-item reference before the completion event.
- Added a strict held-book fallback that only credits the active school's exact loadout, preventing unrelated foreign-book casts from earning mastery.
- Removed hundreds of synthetic absent-addon commission entries; commissions now require a real installed provider pool.
- Moved shop search below navigation so it no longer covers the school selector or primary shop tabs.
- Clarified that the Relic Ledger audits source volumes, orb upgrades, equipped-relic provenance, addon coverage and ownership conflicts.
- Relabeled the weighted completion percentage as spell-level power so a fully collected archive at low spell levels no longer appears contradictory.

## 5.6.52 - Yay deep compatibility batch 11

- Deep-scanned Clockwork, Guardian Beam Defense, Create: Jade Quartz, Iron Chests, Iron Furnaces, Simple Ores, SimpleOres Fusion, Slavic Delight, Supplementaries and VanillaBackport.
- Added explicit ownership for loaded weapons, potion payloads, beam energy, machine and container inventories, processing progress, custom fluids and feature-gated backports.
- Allowed exact-stack conventional equipment resale while excluding stored contents, fuel, energy, ammunition and potion payloads from Insight value.
- Kept Supplementaries' Red Merchant entity-owned while normal registered villager offers continue through independent server validation.
- Closed the remaining standalone gameplay gap with an explicit Nature's Compass biome-search and teleport-authority policy.

## 5.6.51 - Yay deep compatibility batch 10

- Deep-scanned Advanced Chimneys, Amendments, Anvil Restoration, Ashenwheat, Botanic Additions, Bugs Aplenty, Cocktails Delight, Cheesus, Create: Sound of Steam and Universal Sawmill.
- Added explicit state protection for smoke networks, enhanced vanilla block entities, crops, consumable effects, cheese processing and MIDI machines.
- Expanded Botanic Additions ownership across custom mana pools, tesseracts, Gaia Plate and Botania recipe extensions.
- Added registered Universal Sawmill Carpenter trades to the independent server-validation model.

## 5.6.50 - Yay deep compatibility batch 9

- Deep-scanned CBC Chemical Warfare, CBC Advanced Technology, Spore Mycelium Containment, Manhunter, Molten Metals, Nuclear Boiler, Skarrier Mobs, TFMC, Thermodynamics and Tobacconist.
- Added explicit state ownership for chemical payloads, cannon inventories, containment worldgen, molten fluids, boiler heat and steam-pressure networks.
- Added Manhunter's registered profession offers to the existing independent server-validation model.
- Protected Tobacconist drying, fermentation and logistics inventories from Insight valuation.

## 5.6.49 - Yay deep compatibility batch 8

- Deep-scanned Biomes O' Plenty, Oh The Biomes We've Gone, Immersive Aircraft, Simple Planes, Small Ships, Trotting Wagons, its Recruits bridge, Wormhole, Gamma Creatures and The Abyssal Leviathan.
- Added explicit ownership boundaries for biome/worldgen, configurable trades, vehicles, cargo, passengers, portals and stored energy.
- Allowed registered Biomes We've Gone profession and Wandering Trader offers through the existing independent server-validation path.
- Strengthened Gamma raid/dimension and Abyssal Leviathan boss reward protections.

## 5.6.48 - Yay deep compatibility batch 7

- Deep-scanned Create Deco, Destroy, Display Delight, Etched, Steam 'n' Rails, TFMG, Create Biomass, Create Liquid Fuel, Create Gunsmithing and Create Energy Cannons.
- Added explicit protection for chemistry mixtures, industrial networks, mounted train storage, streamed record metadata, loaded firearms and energy-cannon capabilities.
- Preserved registered Display Delight villager listings as separate server-validated offers.
- Prevented stored fluids, energy, ammunition, chemical composition and remote media data from affecting Insight valuation.

## 5.6.47 - Yay deep compatibility batch 6

- Deep-scanned ten connected Create providers: Biotech, Components and Additions, Connected, Factory Logistics, Fuel Motor, Crafts & More Additions, Pneumatic Equipment, Winery, Big Cannons and Numismatics.
- Added explicit ownership policies for mounted inventories and fluids, factory packages, motor fuel, fermentation, pneumatic air, biological machines and cannon assemblies.
- Preserved exact-stack resale for ordinary Electrum and pneumatic equipment without monetizing stored air or other provider state.
- Kept Numismatics accounts, coins, cards and shops authoritative while allowing deterministic display-only Insight conversion of registered offers.

## 5.6.46 - Yay deep compatibility batch 5

- Deep-scanned Bountiful, BountyCraft, Alex's Mobs, Butchery and Butchery: Alex's Mobs.
- Hardened bounty boundaries around live capabilities, daily quests, criteria, encounters, claim packets and provider rewards.
- Added explicit creature, taming, transmutation, carcass-processing and cross-mod bridge ownership policies.
- Prevented carcasses, processing state, foreign contracts and creature rewards from entering equipment resale or duplicate Arcane Horizons reward paths.

## 5.6.45 - Yay deep compatibility batch 4

- Deep-scanned Custom Villager Trades, Recruits, Villager Workers, Sophisticated Backpacks and Deeper and Darker.
- Added a deterministic Wandering Trader category backed by Minecraft's registered normal/rare trade tables, including Custom Villager Trades modifications.
- Preserved server validation, exact NBT, configured currencies and independent transactions for wandering offers.
- Explicitly excluded recruit hiring, noble/worker custom merchants and nested backpack inventories from fabricated global market listings.

## 5.6.44 - Yay deep compatibility batch 3

- Deep-scanned Botania, The Aether, The Undergarden, Voidscape and Create across mana, accessories, capabilities, equipment, trades, recipes and world systems.
- Promoted Create from generic registry handling to an explicit ownership profile covering kinetics, contraptions, processing, mounted inventories, backtank state and Curios goggles.
- Clarified that Aether accessories, Botania mana/relic state, Stoneborn Regalium trades and Voidscape insanity remain provider-owned rather than being copied into Arcane Horizons.
- Retained exact-stack conservative resale for conventional equipment without opening nested or equipped inventories.

## 5.6.43 - Yay deep compatibility batch 2

- Deep-scanned Biomancy, Blue Skies, The Deep Void, Arda's Sculks and Alex's Caves across packaged data and public trade/equipment surfaces.
- Extended conservative unordered buyback to conventional modded armor, tools, bows, shields and elytra while excluding containers, books, currencies and progression objects.
- Added explicit market boundaries for Blue Skies' six professions, Arda's 39 dark-villager listings, Biomancy's vanilla-profession additions and Alex's Caves map listing.
- Preserved provider ownership of custom merchants, nested item inventories, progression capabilities, machines, bosses and world gates.

## 5.6.42 - Yay deep compatibility batch 1

- Deep-scanned Aether Villages, Spore, Herbalist, Arda's Uncrafting Table and Elytra Slot down to packaged resources and public bytecode behavior.
- Corrected Aether Villages policy: 1.0.7 supplies structures and loot, not a villager profession or trade factory.
- Added exact SHA-256 stack-state validation to buyback so damage, enchantments, Spore mutations and other provider NBT cannot change between quote and sale.
- Guarded Spore armor's fixed vanilla-slot attribute map from ArsCurios synthetic equipment slots.
- Documented and adopted Herbalist's sixteen registered profession offers as independent deterministic market transactions.

## 5.6.41 - Yay Test Pack ownership expansion

- Added explicit soft-dependency policies for eleven additional gameplay providers found by the complete 154-jar Yay Test Pack rescan.
- Covered Aether villagers, Curios elytra equipment, conventional emerald gear, uncrafting duplication boundaries, Arda sculk content, Spore infection and dimension state, Herbalist brewing, Deep Void, Gamma Creatures and Abyssal Leviathan encounters.
- Confirmed the 5.6.40 creative-inventory containment remains active in the live 283-jar stress session without a new crash report.

## 5.6.40 - Creative inventory synthetic-slot containment

- Guarded Tinkers' concrete modifiable-item attribute boundary against ArsCurios synthetic hand slots while creative-search entries are indexed.
- Fixes the observed `AttributesModifierHook` two-entry-array crash without suppressing attributes for either vanilla hand.

## 5.6.39 - Production mob drop-slot mapping correction

- Corrected the synthetic equipment-slot guard to recognize both the development and Forge 1.20.1 production names of `Mob#setDropChance`.
- Fixes the 5.6.38 startup failure while retaining the Electroblob Wizardry/ArsCurios world-load containment.

## 5.6.38 - Wizard spawn synthetic-slot containment

- Guarded vanilla mob drop-chance storage from ArsCurios synthetic hand/armor slots that cannot fit Minecraft's fixed two-hand/four-armor arrays.
- Fixes the observed Electroblob's Wizardry Redux 0.8.9 world-load crash while preserving wizard equipment and every valid vanilla drop-chance assignment.

## 5.6.37 - Mixin 0.8.5 startup correction

- Removed the impossible direct injection into Tinkers' `AttributesModifierHook` interface: Mixin 0.8.5 rejects both a private interface handler and a class mixin targeting that interface.
- Retained the separate concrete extended-equipment-slot guard, which provides the compatible portion of the ArsCurios/Tinkers containment without preventing startup.

## 5.6.36 - Production mixin mapping correction

- Corrected the duplicate-attribute guard to target both the development name and Forge 1.20.1 production name of vanilla's private modifier method.
- Converted the Tinkers held-attribute compatibility mixin from a Java interface to an abstract class so its injection handler can remain Mixin-compliant and private.
- The nine reported mod-loading failures were cascading consumers of these two transformed classes, not nine independent addon failures.

## 5.6.35 - Mandatory duplicate-modifier boundary guard

- Moved duplicate attribute containment to vanilla's internal `addModifier` boundary so other AttributeInstance mixins cannot bypass it.
- Made the injection mandatory, preventing a silently inactive compatibility build.
- Corrected the Tinkers/ArsCurios interface-mixin handler visibility warning found in the same stress-test log.

## 5.6.34 - Epic Fight equipment crash containment

- Made transient attribute application idempotent so duplicate equipment-change notifications cannot crash an entity tick with `Modifier is already applied on this attribute`.
- Exact duplicate UUID/value applications are ignored; changed values sharing a stable UUID replace the stale transient modifier before normal vanilla installation.
- This directly contains the observed Epic Fight 20.14.17 skeleton equipment crash while retaining Epic Fight as the combat and equipment authority.

## 5.6.33 - Requested addon deep adapters

- Expanded Aether Chronicles 1.0.1 policy across its sixteen spells, eight books, equipment, Curios, mana presentation, acquisition, Cloudmancer content and summoned actors without fabricating global trades for its entity-owned custom merchant.
- Expanded Geomancy Plus 2.0.0 and GTBC SpellLib coverage across Geo progression, tower/loot provenance, terrain effects, resonance, shared casting managers, advanced trades and summoned actors.
- Expanded Iron's Spells: Elden Ring 1.0.3 coverage across Glintstone mana, codices, equipment, recipes, structure acquisition, Astrologer actors, configuration and synchronized manifestations.
- Added regression coverage for every explicit book-to-school mapping and system-adapter status used by these three addon families.

## 5.6.32 - Pack-core migration and equipment resale

- Expanded the current Yay test-pack core policy across recipe arbitration, Create bridges, Botania additions, Arcane Horizons companion mods, major dimensions, actor ownership, and nested inventories.
- Added conservative buyback for vanilla armor, tools, bows, crossbows, shields, and elytra with material, enchantment, durability, and hard-cap valuation.
- Verified Geomancy Plus 2.0.0 and Elden Ring 1.0.3 against their installed jars and strengthened Aether Chronicles 1.0.1 support, including all eight Aether spellbook school hints.
- Retained SECC 3.5.7 namespace and legacy Grimoire/accessory migration behavior so Arcane Horizons remains its direct replacement.

## 5.6.31 - Yay test-pack compatibility

- Added verified soft-dependency policies for Spells Gone Wrong, Custom Villager Trades, Villager Edit, Bountiful, BountyCraft, Create: Numismatics, Villager Workers, and Villager Recruits.
- Hardened villager-market enumeration against third-party linkage failures while keeping every deterministic offer variant as its own server-validated transaction.
- Preserved alternate currencies, bounty rewards, edited offers, worker inventories, and recruit actors under their owning mods instead of rewriting or consuming their state.

## 5.6.30 - Villager trade fidelity and release-readiness polish

- Expanded deterministic Villager Market snapshots so randomized factories expose distinct enchanted-book and enchanted-equipment variants as separate transactions instead of silently keeping one roll.
- Added the variant roll to transaction identity and server validation; every click still buys exactly the displayed stack, enchantments and NBT.
- Improved universal-currency pricing with enchantment count and level premiums while preserving arbitrary modded input currencies.
- Expanded the Grimoire guide from four to six pages with favorites, comparison guidance, undo paths, recent activity, transaction history and live compatibility health.
- Added a second ArsCurios/Tinkers Construct containment guard for synthetic hand-slot attribute queries during recipe-search rebuilding.
- Documented the 1.20.1 villager rules and the market's compatibility contract.

## 5.6.29 - Grimoire shop layout polish

- Moved the shared shop search field into unused title-bar space so it cannot cover relic filters, profession controls, page counters or offer rows.
- Made verbose market and relic provenance tooltips Shift-only and shortened their presentation so normal browsing never obscures the Grimoire sidebar.
- Added regression checks proving regenerated villager catalogs retain unique, stable transaction identities.

## 5.6.28 - Stable one-off villager transactions

- Replaced the pseudo-mixin array clone that Mixin 0.8.5 could not transform with a directly constructed vanilla-slot array.
- Bound every Villager Market checkout to the exact displayed result, NBT, inputs, profession, level, listing and price; a click can complete only that one stable transaction.
- Improved purchase feedback to explicitly report completion of one transaction.

## 5.6.27 - Villager Market performance and stress-pack containment

- Cached each profession's deterministic market snapshot for the lifetime of the open Grimoire, eliminating repeated third-party trade-factory execution every frame and during scrollbar dragging.
- Reflowed Villager Market search, profession, status, page and offer geometry so labels and controls no longer overlap.
- Added an optional Simply Enemy/ArsCurios bridge that restricts Simply Enemy's vanilla equipment-drop loop to the six vanilla slots, preventing its fixed hand-array crash without disabling either mod.

## 5.6.26 - Synthetic equipment slot crash correction

- Corrected the ArsCurios/Tinkers Construct equipment watcher guard to use the slot filter flag that Tinkers actually uses to index its fixed vanilla-slot array.
- Prevents wizard and other living-entity equipment changes from crashing when ArsCurios synthetic slots are present.

## 5.6.25 - ArsCurios and Tinkers equipment compatibility

- Added an optional in-mod bridge that prevents Tinkers' fixed six-slot modifier watcher from indexing ArsCurios synthetic extra-hand slots.
- Preserves both mods' normal behavior and prevents wizard equipment changes from crashing with `Index 6 out of bounds for length 6`.

## 5.6.24 - Rival update compatibility and datapack recovery

- Verified Spell Codex 1.6.13 against its unlock, tier, blacklist, price, refund and actionbar APIs while retaining compatibility with 1.6.10.
- Verified Artificer's Almanac 1.0.1 against API v2 collection, counter and navigation contracts while retaining compatibility with 1.0.0.
- Strengthened Compatibility Observatory probes so installed versions and missing API methods are reported instead of treating class presence alone as full compatibility.
- Isolated newly added third-party addons whose malformed loot data prevents worlds from loading; their Arcane Horizons adapters remain optional and dormant-safe.

## 5.6.20 - Universal villager currency conversion

- Generalized Villager Market pricing beyond emeralds: diamonds, ingots, coins, tokens, credits, modded currencies and item-for-currency trades all convert into Insight.
- The exact registered inputs remain visible for provenance, while checkout requires only Insight.
- Currency conversion now weighs input stacks, output value, rarity, enchantments, equipment, profession level and foreign namespaces without consuming the original currency.

## 5.6.19 - Villager Insight Market

- Added a searchable Villager Market page to the Insight Shop with every registered profession listing across levels 1-5, avoiding physical-villager rerolling and babysitting.
- Offers are deterministic per player and listing, preserve result NBT/enchantments, show their original inputs and villager level, and are regenerated server-side before purchase.
- Added rarity-, level-, enchantment-, equipment- and mod-aware Insight pricing with bounded costs.
- Purchases retain buyback provenance and create `villager_market_order` Research Ledger records.
- Master Grimoires and other forbidden master books are excluded, while modded professions and trade pools are discovered automatically.

## 5.6.18 - Progression, storage and casting bridges

- Audited eight installed jars directly and promoted MineColonies Mages, PMMO Skill Books, Scroll Shelf, Simply Enemy, Stones/Iron Bridge, Terra Curio, Wizard Terra Curios and Wynn Casting to system-adapter support.
- Added explicit ownership rules for colony mage AI, PMMO skill grants, scroll storage, hostile caster AI, reagent-gated casting, Terraria-style Curios, cross-provider combat hooks and click-combo casting.
- Added a Forge GameTest requiring every integration in this batch to remain explainable and dormant-safe.
- No optional mod became a hard dependency and no foreign progression, inventory, cast or combat state is rewritten.

## 5.6.17 - Rescan continuation and crash audit

- Audited Grimal, Grounded Wizardry, Geomancy Plus, GTBC SpellLib, Iron's Chronomancy, Iron's Mob Type Fix, Interlace SpellWeaves, Elden Ring, Ink Upgrade Recipes, Iron Ponder, ISS/Radiation Zone Link and Iron's Magic Schools.
- Added an evidence-based broad-profile crash audit. The crash occurs in Forge dependency validation and does not implicate Arcane Horizons.
- Preserved temporal and geomancy effects, mob AI corrections, spell forging, Puffish progression, mana proxies, recipes, tutorials and provider actor ownership.

## 5.6.16 - Casting, model and combat-bridge compatibility

- Added audited profiles for Actionbar, Arcane Model Bridge, Berezka API for Iron's Spells, both Dungeons and Combat bridges, Iron's Spells x Wizardry Redux, both EFIS animation layers, Epic Fight Skill/Iron Spells, EMF Compat, Gold Crown Recipe, and Apex Arcana.
- Distinguished client-only presentation adapters from gameplay authorities so poses, key input and animations never trigger duplicate casts.
- Preserved proxy casting, infusion, combat skills, mana shields, dungeon actor ownership, equipment provenance and high-impact spell manifestations.
- Added a dedicated Forge GameTest for all twelve integrations.

## 5.6.15 - Rescan and newly discovered magic-provider compatibility

- Rescanned all installed jars by embedded Forge mod ID instead of filename and found additional magic-facing providers outside the previous compatibility denominator.
- Added audited profiles for Acolyte, Alignments, Alshanex Familiars, As You Wish, Beyond Legendary, Construct's Casting, Sanctified Legacy, Dark Doppelganger, Demonology & Me, Elder Tales, Frieren - Singularity, and Geomancy X Alignment.
- Preserved Origins affinities, Tinkers spellbook modifiers, extended spell rarities, genie wishes, familiar ownership, covenant consequences, rituals, altars, singularities, manifestations and provider actor rewards.
- The compatibility inventory now distinguishes the full 297-ID profile census from the smaller set of magic-facing providers; library and unrelated IDs are not falsely advertised as magic integrations.

## 5.6.14 - Equipment, progression and machinery compatibility

- Added audited profiles for ADV's Spell Arts, Apprentice's Codex, ArcaneMag, Arcane Mastery, Arcane Essence Plus, Ars Extensions, BielGG's Spells, Create: Wizardry, Draconic Spells, Relentless World, EBWR Magic Protection, and Expanded Combat's Iron plugin.
- Preserved TACZ firearms, Create processing, Curios modifiers, Electroblob tier and protection rules, global difficulty ownership, animated equipment, projectiles, actors, advancement gates and recipe provenance.
- Added duplicate-cast, duplicate-damage, equipment-modifier, recipe-output, reward and difficulty-stacking safeguards.
- Added a dedicated GameTest requiring all twelve audited integrations to remain system-compatible and explainable.

## 5.6.13 - Independent magic and utility-system compatibility

- Added audited profiles for Anti-Magic, Ashen Grimoire, Authentic Wizardry, Even More Magic, More Magic, Osmium's Magic, Bigeater Magic, Magic Guns, Magic Treasures, Pact Arcana, Incantation, and Deeper and Darker Spellbooks.
- Preserved anti-magic suppression, transformations, spirit pacts, independent wands, Curios, processing tables, food resources, attack-triggered casting, treasure generation, trust progression and local voice recognition.
- Added actor/reward safeguards for demons, spirits, bosses and sculk summons, plus duplicate-cast protection for Magic Guns and Incantation.
- Added Magic Guns to the central catalog and classified Authentic Wizardry accurately as a recipe-only provider.

## 5.6.12 - World spell-provider compatibility

- Added audited profiles for Wind Spellbooks, Travel Optics, Alex's Caves Spellbooks, Iotic Spellbooks, Cataclysm Spellbooks, Esoteric Spell, Twilight Spellbooks, Legendary Spellbooks, Universal Spell, Magic From The East, Curse Spells, and Sarp's Spells.
- Preserved foreign boss screens, structures, loot injection, cave and Twilight progression, Hex actions, Create processing, jade worldgen, soul processing, barriers, trials, summons and beta spell behavior.
- Added actor and reward guards for provider summons, spell-created entities and boss-owned encounters.
- Added Travel Optics to the central catalog; it was previously visible through school discovery but lacked an explicit system entry.

## 5.6.11 - Combat, rendering, scripting and shared-mana compatibility

- Added audited system profiles for Iron's Epic Spell Slingers, both Iron/Epic Fight casting and armor bridges, Summon Arsenal, Epic Spells 'n Wizards, Warspire Casting Fix, Shoulder Surfing integration, Ambidexterity, One Mana Bar, Spell Light Pollution, Iron's Spells KubeJS, and Easy Villagers/Iron.
- Preserved combat animation, hand and armor rendering, camera aiming, summon weapon pools, scripted event mutation, shared-resource ownership, spell FX, firearms and automated merchant state.
- Added explicit safeguards against duplicate casts, equipment bonuses, mana conversion, projectiles, lighting effects, merchant offers and summon rewards.
- Added a dedicated GameTest for all twelve combat and presentation bridges.

## 5.6.10 - Iron casting, progression and recipe-rule compatibility

- Added audited system profiles for Arcane Spell Sword, Arcane Ascension, Iron mob attributes, EasyScroll, Iron's Recipe Additions, Iron's Restrictions, Iron's Spellbooks Tweaks, Iron's Spells Balancing, Iron's Spells Delight, Iron's Spell Enchantments, No Concentration, and Spell Combo System.
- Preserved foreign class/rank progression, rarity research, casting restrictions, combo chains, configuration overrides, enchantment attributes, cooking effects, weapon bonuses, and recipe authority.
- Corrected EasyScroll detection to its actual installed mod ID, `irons_easyscroll_forge`.
- Added a GameTest requiring explainable profiles for all twelve audited rule-changing addons.

## 5.6.9 - Spell Engine and wizard ecosystem compatibility

- Added audited system profiles for Spell Engine, Spell Power, Wizards, Elemental Wizards RPG, LNE Wizards, War3 Spells, Paladin Spells, All The Wizard Gear, Wizard Samurai, Wizard Companion, Wizards Help, and Wizard Tower.
- Preserved external spell execution, actionbars, animations, damage curves, critical strikes, custom impacts, action graphs, tank effects, crafting tiers, companions, summons, and structures.
- Added explicit actor exclusions for spell-created entities, allied companions, and summoned casters so generic adversary rewards cannot farm them.
- Added a dedicated GameTest requiring explainable profiles for the audited wizard ecosystem.

## 5.6.8 - Ars ecosystem compatibility

- Added audited system profiles for Ars Nouveau, Ars Elemental, Ars Artifice, Ars Additions, Ars Controle, Ars Creo, Ars Conflux, Ars Curios, Weapon Awakening, Ars Botania, Ars Ocultas, and Ender Source Jars.
- Preserved Source networks, glyph recipes, active casts, cooldowns, prisms, rituals, summons, contraptions, remote Source channels, Curios redirection, and cross-mana transfer ownership.
- Added explicit safeguards against double mana payment, recursive Source/Botania conversion, competing Conflux casts, duplicated Curios bonuses, and locally cached remote Source.
- Added a dedicated GameTest requiring explainable profiles for the audited Ars ecosystem.

## 5.6.7 - Reactions, aura, Hex and faction compatibility

- Added audited system profiles for Elemental Reactions, Spell Reaction, Hex Casting, Nature's Aura, Vampirism, Vampire Spells, and Spiritual Revival.
- Added explicit ownership profiles for Greater Blood Orbs, Blood Smeltery, Blood Works, and Dagger of Bloodletting.
- Preserved reaction execution, elemental aura state, Hex media and iotas, world aura, faction blood/levels, spirit talents, extended LP values, and addon-owned combat rewards.
- Added a GameTest ensuring every promoted reaction/resource system has an explainable Compatibility Observatory profile.

## 5.6.6 - Research, soul and skill-system compatibility

- Added audited system profiles for Goety, Goety Iron, Goety Iron Link, Primal Magick, Wizard's Reborn, Project MMO, PMMO Spellbooks Compat, Pufferfish's Skills, and the Iron's Spells Dynamic Skill Tree.
- Preserved foreign soul energy, Wissen, knowledge, research, XP, skill points, focus potency, servant ownership, and casting gates without converting or granting their progression.
- Added explicit bridge boundaries so cross-mod addons do not get mistaken for the authority that owns their parent currency or progression.
- Added a GameTest ensuring every promoted compatibility system has an explainable profile in the Compatibility Observatory.

## 5.6.5 - Independent magic-system compatibility

- Added audited system profiles for Blood Magic, Botania, Occultism, and Mana and Artifice.
- Documented their public read surfaces, ownership boundaries, and unavailable private runtime state.

## 5.6.4 - Explainable compatibility status

- Added full, system-ready, content-ready, and guarded support levels to the Compatibility Observatory.
- Added detailed ownership coverage and pending-work tooltips for audited optional integrations.

## 5.6.3 - Relic and commission buyback

- Expanded the Reclaim page with an Item Buyback mode for eligible magic armor, weapons, accessories, and giftable books in the main inventory.
- Tagged new direct orders and commission rewards with server-verifiable purchase provenance and a bounded resale ceiling.
- Returns new exchange and commission items for at most 50% of their paid Insight; ordinary found provider gear receives a conservative 10% salvage quote capped at 300 Insight.
- Scales damaged-item quotes by remaining durability and grants a small capped allowance for recorded compatible orb work.
- Requires Shift-click confirmation, sells exactly one server-verified inventory item, and never consumes equipped gear, services, or the Master Grimoire.
- Records returns and salvage in both Insight history and the Research Ledger.

## 5.6.2 - Reversible accessory slot upgrades

- Added a Reclaim tab to Relic Orders for undoing an Arcane Horizons permanent Curios slot upgrade.
- Reclamation returns the physical Slot Upgrade item, preventing crafted and villager upgrades from becoming an Insight-generation exploit.
- Refuses to shrink a slot group while its final equipment or cosmetic slot is occupied.
- Restricts removal to Arcane Horizons and legacy SEC modifiers; foreign Curios slot modifiers remain untouched.
- Records successful reclamations in the Research Ledger and validates the operation on the server.

## 5.6.1 - Independent provider equipment compatibility

- Expanded the relic exchange provider boundary beyond Iron spell namespaces to every installed cataloged magic provider that owns equipment or spell content.
- Added shop and commission discovery for compatible Ars, Botania, Blood Magic, Mana and Artifice, Occultism, Goety, Spell Engine/Wizards, Wizardry, and other independent-provider armor, weapons, Curios, and book-like items.
- Added explicit ownership policies for newly scanned spell providers, Ars addons, Spell Engine class packs, equipment systems, recipe bridges, camera/casting bridges, and actor conversions using their real `mods.toml` IDs.
- Excluded all master-tier books, codices, and grimoires from the exchange, including foreign master books, and added a GameTest regression check.

## 5.6.0 - Compatibility authority layer

- Added a server-safe catalog that classifies optional magic mods by casting, mana, progression, reactions, equipment, recipes, world content, actors, and balance ownership.
- Added generalized Compatibility Observatory decisions for overlapping systems instead of limiting conflict reports to Atlas, Almanac, and Spell Codex.
- Added guarded policies for Ars Nouveau, Mana and Artifice, Botania, Occultism, Goety, Blood Magic, Nature's Aura, Hex Casting, Wizardry, Spell Engine, voice casting, anti-magic, skill gates, reactions, recipe bridges, equipment attributes, and summoned actors.
- Kept Iron's Spells as the sole required foundation while every other integration remains optional and contains no direct optional-mod class links.
- Made generic encounter and global-difficulty ownership checks respect all detected actor and balance authorities.

## 5.5.0 - All-rounder compatibility census

- Added explicit soft recognition for every newly detected magic-content or magic-rule mod in the 233-jar play-test inventory.
- Added Observatory coverage for voice casting, skill trees, spell ranks, anti-magic, balance overrides, reactions, trading, Epic Fight, EMC, Pufferfish Skills, summons, structures, and attribute bridges.
- Added safe research commissions for newly detected content providers while leaving infrastructure-only compatibility mods observational.
- Added the pack-aware All-Rounder advancement.
- Retained automatic registry fallback so future providers remain visible before a dedicated adapter is written.

## 5.4.0 - Expanded magic ecosystem scan

- Rescanned both Forge 1.20.1 profiles from jar metadata after the large modpack expansion.
- Added soft compatibility records for the new Ars, Blood Magic, Wizardry Redux, Create, Botania, Occultism, golem, ritual, treasure, and independent magic systems.
- Expanded research commissions and Compatibility Observatory reporting without adding hard dependencies.
- Added the Grand Convergence pack-aware advancement.
- Preserved automatic fallback discovery for unrecognized future spell and equipment providers.

## 5.3.0 - Massive soft-compatibility census

- Audited the complete `magic test` and `magic play test` Forge 1.20.1 inventories from each jar's real `mods.toml` identifiers.
- Added soft recognition and research commissions for 20 more installed Iron's Spells addons and cross-magic bridges.
- Expanded the Compatibility Observatory with explicit cards for NPC casting, cross-progression bridges, equipment providers, risk systems, and learned-casting replacements.
- Added automatic Observatory discovery for future addons contributing registered spells, books, armor, weapons, or Curios equipment.
- Added explicit soft-observation for Ars Nouveau and its addons, Occultism, Botania, Mana and Artifice, Hex Casting, Goety, Spell Engine, Wizards, Wizards Reborn, and installed Wizard class addons.
- Added optional achievements for living-world casting providers and cross-system bridge addons.
- Kept every new integration optional; no addon was promoted to a hard dependency.

## 5.2.0

- Expanded automatic provider recognition and commission generation across the larger Forge 1.20.1 magic profile.
- Added install-aware achievements for Chronomancy, Cursed School, Esoteric Spell, Geomancy Plus, ISS: CSW, ISS: Elden Ring, Twilight Spellbooks, Universal Spell, Vampire Spells, and Constructs Casting.
- Added deterministic book-to-school routing for clear single-school grimoires and safe base-school routing for Twilight equipment books.
- Kept every new integration optional and registry-driven; absent addons remain dormant and foreign progression remains authoritative.

## 5.1.0

- Added explicit pack-aware discovery milestones and commission coverage for Ashen Grimoire, Hyper 'N Hiei's Shenanigans, Icy Iron Spell, Echo Spellbooks, Tempest Almanac, and Curse Spells.
- Added deterministic school hints for Ashen, Curse Spells, and all eight Icy Iron Spell grimoires while retaining automatic registry discovery for spells, books, equipment, curios, and upgrade orbs.
- Kept all integrations optional and non-destructive; foreign casting, progression, recipes, and loot remain authoritative.
- Fixed every Arcane Horizons Index scrollbar so its thumb can be dragged or its track clicked, including Field Notes subviews.
- Captured Master Grimoire cast provenance before Iron's transient casting item is cleared so verified cast totals and mastery ranks advance correctly.

# 5.0.0

- Promoted the rebuilt Master Grimoire, Arcane Horizons Index, Relic Ledger, Field Notes, Compatibility Observatory, Insight economy, loadout profiles, commissions, and adaptive equipment balancing to the 5.0 public release line.
- Added 28 advancements, including the complete twelve-tier Insight path and server-awarded milestones for installed compatible magic providers.
- Added fourteen provider-coherent commission patterns plus safe research exercises for supported add-ons that are not installed.
- Preserved inscriptions and provenance from every qualifying spellbook consumed by the Master Grimoire convergence recipe.
- Added explicit return-to-Codex navigation, clearer empty states, and refined handheld transforms.
- Field-tested 5.0.0 in a separate 123-mod Forge 47.4.10 profile: the integrated server loaded 10 schools, 115 spells across 3 namespaces, 52 compatible books/containers, and 15 orb types; world creation and saving completed without Arcane Horizons errors.

## 4.53.0-recovered

- Deep-scanned all 106 enabled JARs in the current integrated magic profile, including 54 directly packaged upgrade-orb definitions and every spellbook/codex/grimoire asset provider.
- Expanded generic addon-source absorption to understand nested spell payloads such as `spell_data: { id: ... }`, inscription/scroll/ability contexts, and lists of registered spell IDs. Every candidate is still validated against Iron's enabled live spell registry before import.
- Confirmed the disabled Iron's Spells More Interaction addon contains echo curios and compatibility loot rather than new spells, spellbooks, scroll payloads, or upgrade-orb types; leaving it disabled does not reduce Master Grimoire coverage.

## 4.52.1-recovered

- Unified addon-orb discovery and adaptive balancing around Iron's authoritative live datapack registry. Orbs omitted from the legacy upgrade cache now still contribute to the BASE, ENHANCED, or APEX ceiling used by the Master Class system.
- Kept legacy-cache scanning as a fallback for older addons and added the selected adaptive orb tier to the startup compatibility census.

## 4.52.0-recovered

- Deep-audited the updated 106-mod magic profile. All enabled Iron's Spells addon schools and spells remain registry-driven, so new addon inscriptions are catalogued without hard-coded spell lists.
- Made the Master Grimoire tolerate addon spells with missing client icon resources. The archive and casting circle now render a clean fallback icon instead of Minecraft's broken-texture checkerboard or repeated resource errors.
- Added a server-start compatibility census reporting accepted schools, enabled spells, contributing namespaces, candidate spellbooks/containers, registered orb types, and safely rejected malformed addon entries.
- Revalidated the current Ars Nouveau Spellbooks payload adapter against 1.0.4 and retained optional Wizardry Redux inscription support. Unrelated native casting systems remain isolated unless their payload can be represented and cast safely.

## 4.51.2-recovered

- Fixed production JAR packaging so Forge actually loads `school_equipment_complements.mixins.json`. This activates the adaptive orb/anvil system and the optional compatibility guards that were present in bytecode but previously dormant.
- The Specs/Curios login guard now participates at runtime, preventing Specs from sending a denial message before a loading player's network connection exists.

## 4.51.1 compatibility follow-up

- Added optional Spell Codex unlock/tier synchronization after successful
  Master Grimoire inscriptions and upgrades.
- Kept Spell Codex and Spell Actionbar optional through a guarded reflection
  bridge; no addon files are modified.
- Added validated metadata support for Spell Codex `Codex Page` sources while
  preserving the Master Grimoire's Insight purchase requirement.
- Verified the live registry, addon spell levels, source import, pages, orb
  behavior, and universal recipe with all 21 required Forge GameTests passing.
- Replaced the fixed Master Grimoire recipe with a universal recipe accepting
  any two installed Iron's spellbooks with at least eight slots, one Arcane
  Essence, and one Nether Star. Addon books are discovered at runtime and the
  qualifying ingredient list is exposed to REI.

## 4.51.1-recovered

- Corrected the release artifact pipeline so production JARs are Forge-reobfuscated before installation. The plain 4.51.0 development JAR referenced `Registries.CREATIVE_MODE_TAB` by its development name and therefore failed during normal client loading.

## 4.51.0-recovered

- Hardened every third-party registry boundary so one malformed addon spell, item, container, or inscription slot cannot crash or blank the rest of the Master Grimoire.
- Added compatibility diagnostics for rejected spell registrations and unreadable candidate spell containers to `/arcanehorizons compat`.
- Added a registry-health GameTest so the supported addon matrix fails loudly when an enabled spell or scanned item cannot be inspected.
- Kept spell, school, spellbook, scroll, and upgrade-orb discovery registry-driven; new Iron's addons do not require copied spell lists.

## 4.50.0-recovered

- Replaced missing addon spell-icon checkerboards with a deliberate fallback glyph in both the catalog and detail pane.
- Hardened the master-librarian slot-upgrade trade pool insertion and made its exact offer integration-testable.
- Added real Arcane Anvil menu-path coverage for registered addon orb containers on fresh Curios equipment.

## 4.49.0-recovered

- Fixed the Arcane Anvil compatibility path so fresh Curios equipment can receive its first registered upgrade orb while still honoring Iron's blacklist and per-type caps.
- Changed the Blank Runestone recipe surround from Smooth Stone to Polished Deepslate to match the rune's dark stone appearance.
- Expanded runtime coverage for complete catalog visibility and live addon orb resolution.

## 4.48.0-recovered

- Verified the supplied original `4.0.0-rc.5` artifact byte-for-byte and compared its orb mixins with the current implementation. The current implementation retains the original per-type cap/effective-attribute model and extends its anvil recognition for addon orbs.
- Expanded compatibility testing from one level per spell to every level of every enabled spell in the live Iron's registry, including exact level preservation after catalog import and casting materialization.
- Added a required server test proving the Blank Rune recipe is registered, produces four items, and resolves to `irons_spellbooks:blank_rune`.
- Confirmed recipe-viewer disappearance was caused by REI and its compatibility plugin being disabled in the play-test profile, not by recipe removal.

## 4.47.0-recovered

- Replaced the post-processing orb workaround with an authoritative Arcane Anvil path for every live registered Iron's upgrade-orb type, including Ars Nouveau Spellbooks' custom orb and Source Mage armor.
- Recognized orb operations now bypass Iron's global upgrade limit and enforce Arcane Horizons' per-orb-type cap directly.
- The Master Grimoire continues to enumerate every enabled spell in Iron's live spell registry, including non-craftable addon spells and every level carried by absorbed scrolls.
- Added a shaped Blank Rune recipe: four Smooth Stone around one Arcane Essence produces four `irons_spellbooks:blank_rune`.

## 4.46.0-recovered

- Resolves addon upgrade orbs from the live world `upgrade_orb_type` registry instead of relying on Iron's incomplete legacy client cache.
- Keeps component, container-item, and unambiguous addon-name fallbacks for imperfect third-party orb implementations.
- Includes every enabled registered Iron's Spells spell in the Master Grimoire catalog unless it is explicitly excluded by pack policy; non-craftable addon acquisition no longer makes spells disappear.
- Expanded the book vertically and separated upgrade requirements, casting-circle controls, refund controls, and glyph slots so text and buttons no longer overlap.
- Right-aligned the Insight balance and separated the page label from the navigation controls.
- All 13 required Forge GameTests pass with the configured addon compatibility set.

## 4.40.0-recovered

- Audited every archived build from `4.0.0-rc.5` through `4.34.1` and the later recovered changes through `4.39`.
- Fixed the long-lived catalog regression created when authoritative snapshots were added in `4.19`: the open screen retained the obsolete `ItemStack` object after inventory synchronization replaced it.
- Rebinds the open catalog to the exact live physical Grimoire on every snapshot and client tick, so page and casting-circle changes cannot update one stack while the screen reads another.
- Restored the original held-book targeting expectation while retaining Curios support, and searches the full inventory by permanent book identity.
- Assigns distinct permanent identities to physical Master Grimoires to prevent identical legacy books from sharing an NBT-derived address.
- Expanded Forge runtime coverage from six to nine tests, including multiple-book targeting, permanent identity, and state survival across inventory-stack replacement. All nine required tests pass.

## 4.38.0-recovered

- Reproduced the 4.37 failures from the complete 42.7-second play-test recording.
- Replaced manually polled school arrows with proper Minecraft GUI buttons so page clicks are reliably dispatched.
- Replaced the inert manual casting-circle Add/Remove region with a state-aware GUI button.
- Added Left/Right and Page Up/Page Down school navigation while the search field is not focused.
- Kept circle mutations optimistic on the client and authoritative on the server.

## 4.37.0-recovered

- Fixed legacy Master Grimoires intermittently rejecting catalog packets when client and server derived different temporary book identities.
- Catalog opening now repairs and rematerializes upgraded book state before the player interacts with it.
- Adding or removing a casting-circle spell now updates the visible button and glyph row immediately, then reconciles with the authoritative server snapshot.
- Materialization now sanitizes old sparse, duplicate, or stale casting entries every time a page becomes active.

## 4.36.0-recovered

- Audited Spell Codex, Spell's Atlas, and SpellActionbar as the three reference systems.
- Packed casting-circle entries into one canonical order so visual slots, Iron's active spells, and SpellActionbar casting indices cannot disagree.
- Made removal, reordering, and catalog repair close stale gaps while preserving the surviving spell order.
- Clarified the in-book casting-circle guide and expanded runtime coverage for action-bar-compatible slot ordering.

## 4.35.0-recovered

- Centralized deterministic forward/backward school-page navigation and added an explicit page counter.
- Preserved the active page when absorbing a repeated or unrelated source.
- Separated owned, revealed, and hidden catalog ordering so revealed spells no longer appear behind mysteries.
- Replaced clipped catalog and action-bar copy with compact state-aware messages while retaining full absorption details in chat.
- Displayed the exact Insight value of a repeated inscription on learned spell details.
- Audited every archived Arcane Horizons build and retained the behavior of the three removed legacy wrapper services in the current data/transaction APIs.
- Rechecked Spell Atlas progression, source, mastery, guide, favourite, shop, and cast-circle concepts against the Master Grimoire equivalents.

## 4.3.1-recovered

- Added the missing live `H` catalog control to the Master Grimoire tooltip.

## 4.3.0-recovered

- Added the first native Master Grimoire catalog screen (default key: H).
- Added school navigation and paged learned-spell browsing.
- Added server-validated loadout equip/remove controls.
- Displayed discovery, equipped-slot, mastery-rank, and cast statistics together.
- Kept Spell Codex and Spell's Atlas as design references only; neither is required.

## 4.2.0-recovered

- Added per-school cast tracking and mastery ranks inspired by atlas-style progression.
- Added codex-style learned/available spell progress for the active school.
- Newly absorbed spells now fill open active-loadout slots automatically.
- The active page is rematerialized before opening the normal spellbook screen.
- Fixed broken bullet characters in the Master Grimoire tooltip.

## 4.1.0-recovered

- Reconstructed a maintainable Forge 1.20.1 source project from the surviving
  `4.0.0-rc.5` artifact.
- Unified held-item and Curios-slot Master Grimoire discovery for cycle and bind
  keybind packets.
- Made page order deterministic by school resource ID.
- Prevented tooltip/read operations from creating empty grimoire NBT structures.
- Replaced collision-prone source fingerprints with SHA-256 while recognizing
  fingerprints written by `4.0.0-rc.5`.
- Preserved the existing format-3 NBT layout and old-world migration path.
## 4.41.0-recovered

- Added server-confirmed pending states for page, purchase, upgrade, refund, and casting-circle actions.
- Upgrade controls now explain the exact missing Insight, mastery, research, or matching ink and show owned ink counts.
- Absorbed sources now index their contained spells, allowing verified acquisition-source names in analysis tooltips.
- Added mouse-wheel school navigation over the page header plus Home/End first/last-school shortcuts.
- Added whole-Grimoire completion totals and a one-time school archive completion celebration.
- Closed packet rejection paths with authoritative snapshots so the open screen always recovers cleanly.

## 4.42.0-recovered

- Reworked casting study into configurable rarity-weighted Insight progress with visible progress in the Guide.
- Upgraded the Arcane Insight Crystal recipe to require Rare Ink and an Amethyst Block.
- Replaced the Insight Crystal with a polished transparent 32x32 pixel-art texture.
- Added runtime tests for exact absorbed-source indexing and weighted Insight remainder handling.
- Revalidated the complete 4.41 source guidance, requirements, server confirmation, navigation, and completion systems.

# 4.43.0-recovered

- Added an Arcane Horizons core compatibility transformer for Traveloptics 6.3.0 and Cataclysm 3.31.
- Repairs the moved `DungeonEyeItem`, renamed `Bolt_strike_Entity`, and moved Iron's Spellbooks Dead King goal before affected Traveloptics classes load.

# 4.45.0-recovered

- Fixed the Arcane Anvil fallback being skipped after Iron's global three-orb
  limit rejected gear, allowing Arcane Horizons per-type limits such as 3/20
  to continue upgrading correctly.
- Added a registry-wide GameTest that round-trips every enabled Iron's spell
  through inscription absorption, catalog discovery, the casting circle, and
  the Master Grimoire's materialized spell container.

# 4.44.0-recovered

- Added generic Arcane Anvil compatibility for addon orb items that register a
  valid Iron's `upgrade_orb_type` but omit `UpgradeOrbTypeData` on the item.
- Orb resolution now prefers native Iron's data, then exact registered
  container items, and finally a strict unambiguous addon namespace/name match.
- Kept spell discovery registry-driven and spellbook/scroll absorption based on
  Iron's `ISpellContainer`, so addon content does not require hard-coded lists.

# Casting compatibility

- Restored ordinary Iron's `SPELLBOOK` casting through staffs and the Master Grimoire when Specs and Spell Actionbar are installed. Specs still enforces school, spell, and tier progression.
- Added an optional Stones x Iron's Bridge compatibility switch (enabled by default) that disables only its reagent cast gate, preventing generated reagent requirements from blocking normal casting.
- Both integrations use reflection and remain completely optional; no addon was made a dependency.

# Focused-profile data compatibility

- Replaced three stale TravelOptics entity tags that referenced removed/typoed Cataclysm entity IDs while retaining all valid and optional targets.
- Made Alex's Caves Spellbooks' nonexistent `primordial_mage_boots` armor-tag entry harmless; the real Dread Robes boots remain included.
- Neutralized TravelOptics' missing `augment_chaos_epic` loot entry instead of allowing it to invalidate the whole loot reload.
- Replaced Iron's unsupported 1.21 `set_written_book_pages` Citadel loot function with a valid 1.20.1 written-book entry.

# 4.54.0-recovered

- Fixed absorbed Iron-compatible inscriptions being revealed without receiving their castable stored level.
- Empty school books now reveal every enabled registered spell in their school instead of creating a `0/0` page.
- Removed remaining internal orb contribution/cap accounting lines from equipment tooltips.
- Reworked the Arcane Insight Crystal into a compact pack-matched 32px sprite so it no longer dominates first-person view.

# 5.6.4

- Added audited system-adapter profiles for No More Spellbooks, Spell Ranks, Cursed School, Arcane Manifestation, Magic NPCs, and Ars 'n Spells.
- The Compatibility Observatory now distinguishes full adapters, system-ready integrations, content indexing, and guarded policies.
- Observatory tooltips explain exactly what is covered and which private/live state still needs a stable upstream API.
- Added a dated compatibility status matrix based on direct inspection of the installed Forge 1.20.1 jars.

# 5.6.5

- Added audited system-ready compatibility profiles for Blood Magic, Botania, Occultism, and Mana and Artifice.
- Documented and guarded their Tome of Blood, Iron's Botany, Ars Botania, and Ars Ocultas bridges without creating hard dependencies.
- The Observatory now explains LP, mana, ritual, spirit, faction, affinity, construct, raid, and casting-resource ownership.

# 5.6.22

- Kept Forge 47.4.10 as the supported build target.
- Hardened the Villager Market against third-party trade factories that reject an entity-free preview context.
- Added the selected profession's owning mod namespace to the market header.
- Confirmed that registered modded professions and Forge-injected trade pools are discovered dynamically rather than maintained in a hard-coded compatibility list.

# 5.6.21

- Fixed Villager Market scrollbar dragging so its thumb uses the visible profession's offers instead of Relic Orders.
- Added deterministic duplicate-trade suppression while retaining the original server-resolvable listing.
- Expanded market search across result IDs, original currencies, profession, and career level names.
- Added clearer career-level labels, original-cost details, validation tooltips, and insufficient-Insight feedback.
- Stopped read-only market valuation from creating empty NBT tags on item stacks.

# 5.6.23

- Corrected release packaging so official-mapping field references are re-obfuscated before deployment to Forge 47.4.10.
- Verified the Villager Insight Market remains server-authoritative and isolated from broken third-party trade factories.

## 5.6.54

- Fixed the Relic Ledger's source counts being limited to the currently selected school; recorded inscriptions now aggregate every class archive.
- Added separate compatible-inscription counts for candidate source volumes without falsely claiming that unabsorbed books have verified provenance.
- Moved the Insight Shop search box into the title strip so it no longer covers catalog descriptions, commission rows, reclaim controls, or villager offers.
- Removed the Relic Ledger subtitle that collided with its tab row at larger GUI scales.

## 5.6.55

- Expanded Villager Market modeling to preserve each generated offer's stock, villager XP, demand, and price-sensitivity metadata.
- Added server-authoritative per-offer stock with a half-day research-market restock cycle, reflecting vanilla's maximum two workstation restocks per day without impersonating a live villager.
- Villager purchases remain separate exact transactions; buying one enchantment/equipment roll no longer advances, replaces, or consumes another displayed variant.
- Improved Insight conversion with scarcity and progression signals in addition to both inputs, output value, rarity, equipment, enchantments, profession level, and mod provenance.
- Added visible stock and detailed Shift-hover economics to every market row.

## 5.6.56

- Reworked the Villager Market around deterministic half-day profession rosters instead of exposing every registered trade factory and up to 48 rolls simultaneously.
- Normal professions now select two registered listings per level per roster; wandering traders use five common and one special listing, matching vanilla selection sizes.
- Retained bounded, separately purchasable randomized equipment/book variants while reducing catalog explosion and preserving exact NBT identities.
- Removed villager buy orders from the Insight-purchase path, preventing emeralds and mod currencies from being created by reversing trades that require physical inputs.
- Market caches now rotate with the server-time roster and reset scrolling safely when the roster changes.

## 5.6.57

- Sold-out villager-market offers now rotate their profession to a fresh deterministic replacement roster immediately instead of remaining unavailable until the clock restock.
- Replacement generations are persisted in the exact Master Grimoire, included in transaction identity and synchronized from the logical server.
- Stale or double-clicked packets cannot purchase a replaced offer or rotate the roster twice.
- Client caches detect server replacement generations, discard old rows and reset scrolling before presenting the new stock.
- Research Ledger entries now state when a purchase exhausted stock and generated replacements.

## 5.6.58 - 2026-10-20

- Fixed Master Grimoire mastery/cast counters when the book is equipped in Curios and supplies the active loadout to a held non-spellbook wand or staff.
- Kept foreign spellbooks observation-only so merely carrying a Master cannot create false mastery.
- Expanded equipment buyback from the 36-slot main inventory to vanilla armor and offhand slots, with the same server-side item/fingerprint validation.
- Clarified Slot Undo: it only contains permanent Curios slots purchased from Arcane Horizons, not equipped armor or relics.
- Reduced the exchange search field so it no longer dominates the atlas title bar.
- Replaced collision-prone 32-bit market stock keys with SHA-256 transaction keys.
- Verified with a clean Forge 47.4.10 production build.

## 5.6.59 - 2026-10-20

- Added persistent, per-purchase villager demand pressure using each registered offer's native price multiplier.
- Market buttons, affordability checks, server charging, refunds, tooltips, and ledger entries now agree on the current demand-adjusted price.
- Replaced oversized client-supplied market identities with fixed 64-character SHA-256 transaction tokens.
- Bumped the network protocol because the market packet bound changed.
- Audited every resource JSON file and the complete client-to-server packet surface.

## 5.6.60 - 2026-10-20

- Sold-out villager variants now retire individually instead of rerolling every unrelated offer from that profession.
- The next deterministic variant naturally fills the vacated list position; retired offers return at the next twice-daily restock.
- Added migration guards for partial/older market NBT compounds.
- Added regression coverage for bounded transaction tokens, demand pricing, exact-offer retirement, and restock recovery.
- Rechecked the active log: current registry/tag/loot errors originate in third-party pack data, not Arcane Horizons code.

## 5.6.61 - 2026-10-20

- Cleared pending cast, field-survey-cell, and external compatibility journal state when players disconnect, preventing long-running servers from retaining stale per-player records.
- Reordered commission checkout so insufficient funds cannot invoke randomized provider fulfillment or advance provider random state.
- Contained provider commission and relic construction failures at the transaction boundary; failed or empty results never charge Insight.
- Limited provider search input and removed its oversized vanilla textbox panel so it no longer obscures shop navigation and offer rows.
- Corrected market documentation to reflect the persisted demand-pressure system introduced in 5.6.59.

