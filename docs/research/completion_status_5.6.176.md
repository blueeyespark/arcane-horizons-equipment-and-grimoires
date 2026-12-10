# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.176. **25 core implementations built; 0 partial.**

**Built** means the requested core behavior exists for the explicitly supported scope, with existing regression coverage. It does not mean full-pack gameplay, live multiplayer, visual polish or every foreign-mod integration is signed off. **Partial** means known described behavior is still missing. No entry is certified fully polished and accepted in all three packs by this review.

| # | System | Status | Evidence / remaining work |
| --- | --- | --- | --- |
| 1 | Acquisition Planner | Built | Pinned named goals, spell guides, supported crafting/material routes, shop links and authored acquisition hints. Custom mechanics require explicit integration. |
| 2 | Research Contracts | Built | Optional discovery, verified-cast, equipment, crafting and field objectives with retained evidence and one-time claims. |
| 3 | Practical Mastery Trials | Built | Finisher/Marksman plus separate native Healer and Oakskin Warden lessons. Meaningful health restoration and actual hostile attacks reduced by an owned native ward retain distinct-type durable evidence. Completion advances the book lesson; native mastery/currency remains authoritative. Other providers require explicit adapters. |
| 4 | Training Chamber | Built | Configurable owner-bound field targets/durations, casts, variety, confirmed damage and native healing restored. Native mana readings measure sampled net pool decreases/increases, with coverage labels; they do not claim gross per-spell costs. No private dimension or arbitrary provider inference. |
| 5 | Spell Combination Notebook | Built | Recorded sequences, saved bookmarks and notes plus an Atlas-native discovered-reaction reader with current school groups/effect parameters. Provider history remains authoritative; cast sequences are never relabeled as triggered interactions. Other providers require explicit integration. |
| 6 | Build Planning | Built | Named spell/equipment/Curio/orb goals, exact owned metadata/roles, routes, materials and native restrictions share one preview. Standard/functional Curio attribute replacements now reconcile native Atlas set UUIDs and tier changes once; Appraise/single-slot comparison uses the same set reconciliation. Missing native tick synchronization, stale/removed set IDs, ownership/slot/UUID conflicts or changed capacity withhold affected totals. Native enchantment scenarios and tier audits remain separate from final combat damage. Other providers' conditional mechanics explicitly require integration; they are not guessed. |
| 7 | Equipment Comparison | Built | Shared reports separate native/provider baseline, with-AH values and AH-dependent orb coefficient changes for target/equipped gear, alongside standard-slot replacement. Unknown/unstable providers remain explicitly unavailable; arbitrary ownership and Curios are not guessed. |
| 8 | Upgrade Route Planner | Built | Compatible exact orbs, same-copy/shared capacity, reagent deficits, copied native anvil checks and supported native restrictions/XP guidance. |
| 9 | Relic Appraisal | Built | Owned-variant report with installed upgrades, historical provenance, salvage quotes, enchantments/durability and explicit unknown-provider information. |
| 10 | Artifact Restoration | Built | Supported own Eldritch armor uses Equipment Field Study, plain amethyst materials and Insight. Server quote binds the exact item, expiry and terms; other tags are preserved. |
| 11 | Wishlist and Restock Notices | Built | Wanted item bookmarks and notices while observing matching offers in the book market. Offline monitoring is optional extra scope. |
| 12 | Special Orders | Built | Supported armor-set, spellblade and accessory categories with provider choice, quoted items/fees and validated delivery. |
| 13 | Book-Market Reputation | Built | Legitimate paid offers earn bounded credit and modest Insight discounts. Normal villagers and original barter prices are unchanged. |
| 14 | Trade History and Price Journal | Built | Market purchases, original payments, comparable price changes, relic transactions and Insight inflows/outflows in bounded readable views. |
| 15 | Barter Planner | Built | Original required materials versus owned/missing inputs and the Insight alternative for the selected offer. |
| 16 | Expedition Chains | Built | New Expedition Journey connects fresh participant Survey evidence, verified real armor/food/native book loadout, fresh same-school/dimension Casting and Defense sites, and an explicit final report. Strict private world/player citations and reload/replay checks; operator/modpack-authored default sites, no automatic generation. Older contract chains retain their original rules. |
| 17 | Rumors and Leads | Built | Earned authored hints and retained private leads, without inventing hidden locations. |
| 18 | Research Cartography | Built | Personally contributed site observations and named visited places. External waypoint integration is optional. |
| 19 | Observed Weakness Bestiary | Built | Studied enemies retain frozen native readings and first confirmed native spell-hit evidence per specimen/school: actual health loss, final event amount, spell, coefficient and time. Unsupported sources and universal/causal damage conclusions are not guessed. |
| 20 | Arcane Case Files | Built | Built-in/authored investigations with multiple evidence objectives, retained citations and dossier closure. Arbitrary branching endings are optional extra scope. |
| 21 | Cooperative Research Contracts | Built | Consented two-player shared research requires distinct fresh contract contributions and retains actor-specific citation records. Real two-player acceptance remains pending. |
| 22 | Shared Research Library | Built | Notebook correspondence remains supported. New DISCOVERIES section shares selected owned Bestiary specimen summaries, personally saved places and completed Expedition Journey reports, with sender notes, recipient review/keep/remove and separate private annotations. Server resolves exact current owned source references; received copies never import earned research or become personal sharing sources. Other providers require explicit integrations. |
| 23 | Mentorship | Built | Matching practical eligibility, student consent, fresh proof, bounded role/type rewards and persistent anti-replay receipts. Real two-player acceptance remains pending. |
| 24 | Trophies and Customization | Built | Earned titles, cover accents, bookmark ribbons and three distinct in-book trophy seals. Collections > Grimoire Showcase selects/clears each role independently; seals appear in the Index sidebar and gallery. No physical display blocks/items or power grants. Live visual/input acceptance remains pending. |
| 25 | Modpack Author Toolkit | Built | Supported datapack contracts, objective/subject restrictions, reward amounts, hints, leads, field definitions and case objectives with bounded reload handling. |

## Tester candidate: 5.6.164

Original 25: supported core implementations remain built; full-pack visual and multiplayer acceptance is pending. Combined Storage & Workshop #26/#27 remain partial. Starter Archive remains 4,096 items / 128 exact variants, separate from the legacy 54-slot vault. Capacity-shop upgrades, migration, storage-fed workspaces, enchanting, furnaces, fluids and automation are not claimed by this release.

Final fixes: permanent expiry floor for archive acknowledgements; explicit refresh after timeout; canonical server query/sort echoes; correct Archive return route from native workstations; visible failure feedback when an archive cannot open. These fixes preserve native custody and existing save formats. Protocol 81 requires matching clients/server.

Structural review covered 564 Java files and 97 packet registrations: no duplicate packet IDs or missing referenced packet methods; archive registry and client screen factory are connected. Four externally unreferenced public compatibility classes were reviewed and retained: SchoolEquipmentComplements, SecCommands, SecNetwork and ArcaneHorizonsDataVersion. They are compatibility aliases/constants, not disconnected gameplay features. Automatically discovered GameTests and mixins were excluded from deletion candidates. This scan is not proof that every possible runtime path is correct.

Verification: all 1,647 required GameTests passed in an isolated fixture world; build/verification-5.6.164-release.log reports BUILD SUCCESSFUL, process exit 0. Six new targeted regressions cover reply expiry, pending/passive correlation, canonical filter wire state, rejected/throttled view state, storage dock routing and preserved unknown archive data. The packaged production audit passed four vanilla Mixin selectors and four direct target calls.

SHA-256: `CD1D7A0E0D1370D66045413778C8F98CFCA61E934E9F78577E54F40602D7AE82`.

Tester handoff: docs/testing/TESTER_GUIDE_5.6.164.md and BUG_REPORT_TEMPLATE.md, with smoke, storage conservation, persistence, shop, mastery, navigation and two-player checks. The distributable contains our jar and documentation only, not other mods or player saves. Full live visual/input/shader, recipe-overlay and multiplayer acceptance remain pending for the tester.

Installed and hash-verified in magic test, yay  test pack and magic play test, with exactly one active jar per profile and disabled hash-verified 5.6.163 backups. The installer repeated the production gate and exited 0. Player saves and existing Minecraft processes were not edited or restarted. Restart to load 5.6.164.

## Tester-feedback follow-up

5.6.165 adds a configurable direct workshop shortcut, menu-safe gameplay keys, clearer storage choices, and lectern offhand cancellation with immediate retrieval inventory synchronization. See docs/testing/TESTER_FEEDBACK_5.6.165.md. Creative duplication and transient reader still require full-pack reproduction; no claim of full tester acceptance is added. Storage #26/#27 remain partial, with no new capacity tier or automation in this pass.

## Confirmed Index progression

The Index is now earned after 10 distinct learned spells and 4 individual spells at Mastery Rank 5. Basic main-book Archive/Progress, source absorption and spell controls remain available. The grant persists per player/world; no tester-world access is grandfathered. See docs/testing/INDEX_MILESTONE_5.6.166.md. Storage #26/#27 remain partial; this pass does not add enchanting, furnaces, higher capacity or storage-fed crafting.

## Connected unlock payments

Current Index/workshop progression now supports the mandatory 10-spell/four-Rank-5 Index milestone followed by prerequisite services paid with their original item recipe OR a fixed Insight alternative. See docs/testing/UNLOCK_SYSTEM_5.6.167.md for costs, boundaries and retests. Existing grants are retained. Other Index chapters inherit the Index milestone; separate paid locks for every chapter and future #26/#27 workstations/capacity tiers are not claimed.

## Complete Index feature access rules: 5.6.168

Archive/Progress remain the base. All 27 Index entries and 11 deeper tools now have explicit access rules, prerequisite checks and visible unlock routes. Paid features use plain items OR Insight. Automatic child views inherit access without duplicate fees. New feature ownership uses stable names in player/world SavedData; existing records and stored items remain intact. Ordinary network routes and feature commands enforce ownership; operator authoring remains available. See ../testing/INDEX_UNLOCK_COVERAGE_5.6.168.md.

All 1,678 required GameTests passed; final Gradle build exited 0. Production audit passed four packaged selectors and four direct calls. Structural coverage: 27 sidebar entries, 38 feature rules, 36 deep screens and 46 protected packet classes. Protocol 84 requires matching clients/server. Live full-pack visual, input and two-player acceptance remain pending. Storage #26/#27 remain partial.

## 5.6.169 storage terminal and requirements popup
The owned Arcane Storage entry now opens the aggregate item terminal; locked access uses a small overlay instead of a full Workshop page. Tools, Crafting, Anvil, Smithing and legacy Vault have independently movable/collapsible cards. Native workspaces still use separate server menus. Simultaneous live workstation slots beside the grid are not implemented. The scrollbar now preserves grab offset. All 1,682 required GameTests passed, Gradle exited 0, and the packaged production audit passed four selectors and four direct calls. All 63 packaged assets remain byte-identical to 5.6.168. Protocol remains 84; ownership and persistent storage formats are unchanged. Storage #26/#27 remain partial. Live full-pack visual/input and multiplayer acceptance remain pending.

## 5.6.170 live Crafting mini panel
The movable Crafting card now projects ten real native slots (3x3 inputs plus ResultSlot) from the active Archive menu. Storage and player inventory remain in that same menu. Native RecipeManager assembly, enabled-feature checks, limited crafting, recipe awards, Forge crafting events and container remainders apply. Shift output goes to the player inventory; normal inventory Shift-click still deposits into Archive. Closing/collapsing/returning inputs recovers ingredients and discards unclaimed previews; loss of the book blocks further crafting and native close recovers inputs. Closed menus no longer accept further actions. Protocol 85 is required; no persistent storage schema or capacity changes.

Storage #26/#27 remain partial: Anvil/Smithing still open separate native menus; enchanting/furnaces, capacity-shop tiers, storage-fed recipe sourcing, recipe-overlay transfer, drag-painting ingredients and automation remain unfinished. Live GUI-scale, input and multiplayer acceptance remain pending. Transient crafting inputs are not crash-persistent storage. See ../testing/STORAGE_CRAFTING_5.6.170.md.

Verification: final build/verification-5.6.170-final.log reports all 1,690 required tests passed and BUILD SUCCESSFUL; process exited 0. Packaged production checks passed four selectors and four direct calls; 63 existing assets are byte-identical. Installed with hash-verified 5.6.169 backups in magic test, yay  test pack and magic play test. Live client/input and multiplayer acceptance remain pending.

## 5.6.171 screenshot-driven storage polish
Replaced the two-step storage preview/open flow with one open-or-requirements request and bounded VIEW/UPDATE/OPEN pacing lanes. Loading, requirements and failed-entry dialogs are smaller. Toolbar labels and geometry no longer overlap the item grid; automatic tabs use a contiguous rail, expanded cards match the book header, and Tools can reset tab positions. Failed native opens show readable feedback. Existing live crafting, storage ownership/schemas/capacity and payments are unchanged. Protocol remains 85.

Verification: all 1,695 required tests passed in build/verification-5.6.171-release.log, process exit 0. Final feedback-only wording was packaged by a separate successful build/package-5.6.171-final.log, exit 0. Packaged production checks passed four selectors and four direct calls, and 63 existing assets remain unchanged. Installed in all three test profiles with verified 5.6.170 backups. Live GUI-scale, input/recipe-overlay and multiplayer acceptance remain pending. Storage #26/#27 remain partial as described above.


## Storage capacity release 5.6.172

## 5.6.172

- Permanent player/world Archive upgrades: 19 tiers from 4K to 1G items, with bounded variant/metadata growth. Small steps and large jumps charge the same cumulative difference.
- Compact server-quoted upgrade panel available through Storage Tools and Insight Shop, with Shift confirmation, current balance and replay/stale/access checks.
- Archive schema 2 preserves legacy schema 1 contents at starter capacity; unsupported data remains preserved read-only. Protocol 86 requires matching client/server builds.
- Opening capacity or service requirement overlays now preserves the underlying live crafting menu. Capacity labels and meter use the authoritative owned tier.
- Final isolated regression: all 1,708 required tests passed. Live GUI/input and multiplayer acceptance remain pending.


SHA-256: `368E875AEEAFFA38F4CD8232A9E33CACCF25721B25B8F639DF6361A9DE69400B`. Capacity guide: docs/testing/STORAGE_CAPACITY_5.6.172.md. Original 25 supported cores retain their previous scope; #26/#27 remain partial.


## Repeatable storage release

## 5.6.173

- All 19 storage expansion sizes are repeatable, including 4K and 1G. Every purchase adds capacity at its fixed listed price; smaller expansions remain available after larger ones.
- Panel shows the addition and resulting capacity; current terminal meter/counts use the full additive total. Variant/metadata allowances grow with aggregate capacity and remain bounded.
- Archive schema 3 preserves schema 1/2 storage and previous paid capacity. Capacity and wire quantities use long counts, with a 1T account limit checked before debit.
- Stale/replayed revisions, insufficient funds, missing access/payment book and over-limit purchases do not spend Insight. Protocol 87 requires matching client/server builds.
- All 1,714 required GameTests passed. Live GUI/input and full-pack multiplayer acceptance remain pending.


SHA-256: `60DBAA0C2A34901C4CA71BB4B3D50FF9087BD13F180D29711BC8A91B262A0ECF`. The previous 172 tier-difference pricing is superseded by repeatable additive expansions. #26/#27 remain partial; other unfinished work is unchanged.


## Storage catalog and presentation pass

## 5.6.174

- Rebuilt the storage expansion popup as a book-styled catalog showing all 19 repeatable sizes, selected-size highlighting and a separate server-quoted purchase preview.
- Clear current/after capacity, per-purchase price and available Insight; focused limits help and compact small-screen text keep details readable without obscuring the preview.
- Restyled terminal border, paper/slot surfaces, alternating rows, hover, scrollbar and inventory. Separate item/variant meters and result-range tooltips explain storage limits.
- Workspace card buttons now use shared Grimoire controls, centered labels, hover and gold drag handles. Click regions match painted controls and respect pending/disabled states.
- Nine disk/drive classes from installed RS, AE2, AE2 Things and ExtraDisks were inspected as design references. No foreign code/assets or runtime dependency was added.
- Existing additive pricing, saved capacity, item custody, protocol 87 and Archive schema 3 remain unchanged. All 1,716 required tests passed; live client visual/input and multiplayer acceptance remain pending.


SHA-256: `F426F53454CA5C61EF5B4ED766DDA0EB29AACFABAC1FAC0992B8D7DB0FD2166E`. #26/#27 remain partial. Live rendered acceptance is not certified by geometry tests.


## Deep storage comparison and transfer repair

## 5.6.175

- Expanded the read-only storage reference scan to all 26 jars/2,071 recipes and 51 selected storage, crafting, security, terminal and addon classes.
- Fixed Shift-withdraw to move the exact amount that fits native inventory, retaining remaining quantity and metadata in the archive.
- Added shared deposit acceptance planning and a trusted no-change simulation API. Deposit feedback distinguishes quantity, exact variety, metadata, unsupported data, stale revision and read-only storage.
- Added exact extraction commit for preplanned inventory delivery; short/oversized extraction cannot debit stock as a successful full plan.
- Partial deposits keep remaining cursor/inventory items. Empty quick-move slots do not trigger a misleading rejection.
- All 1,724 required GameTests passed. Existing visual catalog, repeatable upgrade prices, protocol 87 and Archive schema 3 remain unchanged. Live client/input and multiplayer acceptance remain pending.


SHA-256: `05DEBEA5029520514E026B2B6242375D331DCA97C5C480BBBFA9F8B883FF4EE2`. See storage_deep_comparison_5.6.175.md for current supported scope and missing systems. #26/#27 remain partial.


## Native recipe-choice and reference breadth

## 5.6.176

- Indexed metadata and public/protected API signatures across all 26 reference jars: 15,329 classes / 93,969 members with zero parse errors. Detailed behavior review remains the prior 51 selected classes; API breadth is not behavioral certification.
- Added recipe-position/next-choice control below the live crafting result. Compatible matching previews cycle without assembling output or spending ingredients; choices are bounded at 64.
- Alternatives must have the same native leftovers, including counts/tags. Pickup and Shift output revalidate the current recipe, enabled output and native remainder compatibility before native ResultSlot consumption.
- Native recipe-unlock rules, crafting events, remainders, input recovery and menu access remain enforced. Unsupported custom remainder behavior requires explicit integration.
- All 1,731 required GameTests passed. Protocol 88 is required for recipe-position synchronization; Archive schema 3 and the 19 repeatable capacity purchases remain unchanged. Live client and full-pack multiplayer acceptance remain pending.


SHA-256: `51F7916BA528AE93BC954A3D623ECDABE587D763018FA76BF5B321B6767C5DE2`. #26/#27 remain partial. See storage_reference_map_5.6.176.md for reference coverage and current implementation boundaries.
