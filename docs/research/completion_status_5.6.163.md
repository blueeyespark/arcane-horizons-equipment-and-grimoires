# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.163. **25 core implementations built; 0 partial.**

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

## Storage & Workshop: first aggregate archive build, 5.6.163

#26/#27 remain partial. The original 25 supported core implementations remain built with full-pack live acceptance pending.

Built in this release:

- New owner/world-owned aggregate archive: 4,096 item units and 128 exact variants, with a separate checked long quantity and a normal count-one native item sample per entry.
- Global name/ID/@mod search, name/quantity/mod sorting, six visible rows, wheel scrolling and a draggable scrollbar. Only the current bounded page of up to 54 entries is transmitted.
- Cursor deposit/one-item deposit, legal-stack/one-item withdrawal, Shift-click withdrawal to inventory, and Shift-click inventory deposits. Exact variants remain separate; capacity remainders stay with the source.
- Current-menu/session/entry identity, monotonically increasing action sequence, stock revision and live book/lectern access checks. Server request work is bounded. Client actions wait for acknowledgements; late/replayed actions cannot spend stock twice.
- Bounded metadata, strict save schema, missing-provider/future-schema source preservation, and provider-copy guards. No archive samples are oversized native stacks.

Open Storage & Workshop, select Personal Vault, then use the new ARCHIVE button. The existing OPEN PERSONAL VAULT action still accesses its original 54-slot contents. The two stores are deliberately separate in this first build. Move items through inventory; no automatic migration, duplication or removal is performed. The archive uses the existing Vault entitlement and has no new payment in this release.

The dock continues to provide Workshop/Crafting/Smithing/Anvil access. Workspaces still use native inventory ingredients, not archive stock.

Not built here: shop capacity upgrades, automatic legacy migration, larger tiers, storage-fed crafting, fluid storage, enchanting, furnace processing, jobs, external chest/machine links or automatic stock control. Capacity purchase/save reconciliation and migration remain required before those features can ship.

Reference audit now includes 33 key implementation inspections across the exact local AE2 15.4.11 / Refined Storage 1.12.4 jars, plus complete class/resource inventories. Additional findings: AE2 Repo separates updates, filtering, pinned rows and scroll projection; CraftingPlan separates required/missing/output data; PatternProviderLogic has explicit return inventory and blocking state. RS CraftingTask retains job state, progress, cancellation and tracked outputs; Detector distinguishes under/equal/above stock modes; FluidStorageDisk is separate item custody. These guide future book systems rather than creating a dependency on either mod.

Protocol is now 80; clients and server must use the same release. Legacy vault schema remains 3; the separate archive schema is 1.

## Verification and delivery

All 1,641 required GameTests passed in the final isolated fixture run: `build/verification-5.6.163-release.log`, BUILD SUCCESSFUL and process exit 0. This includes 12 new archive tests for aggregate limits, exact variants, defensive copies, type/metadata limits, save/reload/future/missing-provider preservation, stale/foreign requests, offscreen search/scrolling, wire identity/quantities, real native cursor/replay/close recovery, full-inventory withdrawal rejection, live book revocation, partial deposit remainders and preserved legacy vault contents.

The intermediate 1,639-test run passed. The first expanded run caught a test-fixture assumption: ASCII metadata did not reach the configured serialized-byte budget. The final fixture uses multibyte metadata and verifies the actual byte limit. Exact per-entry serialized limits and provider copy guards are included in the final passing build.

Packaged production audit passed 4 required vanilla Mixin selectors and 4 direct target calls. All archive/menu/client/wire classes are packaged. Five existing Grimoire assets are byte-identical to 5.6.162. SHA-256: `C7244EC16AE9D89523A75A4BE6B17ED06E991D30655505EEC02CAD9384FBEA8C`.

Installed and hash-verified in magic test, yay  test pack and magic play test, with exactly one active jar per profile and disabled hash-verified 5.6.162 backups. Installer repeated the production audit and exited 0. The reference storage pack was not modified. Existing Minecraft processes and player saves were not edited or restarted.

Restart Minecraft to load 5.6.163. Live visual/input, recipe-overlay, shader and two-player acceptance remain pending. Server and clients must match protocol 80.
