# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.189. **25 core implementations built; 0 partial.**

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



## Current build: 5.6.192

The original 25 supported cores retain the scope and limitations in the table. All 48 non-storage compact screens retain the shared Archive-sized facing-page layout. Final live presentation, input and two-player acceptance remain pending.

This pass expands optional-addon catalog policies and the local native integration regression runtime. Unknown providers with actual registered Iron spell namespaces now receive a conservative catalog entry at runtime. Explicit ownership policies take precedence; automatic discovery adds spell-content/casting visibility only and never claims private mana, progression, actor or recipe adapters. Startup queries retry after registry readiness rather than permanently caching an empty result.

The native test matrix now includes Eclipse Arcana, Eldritch Arcana, selected Covenant 1.0.3 with GTBC Spell Library, Doom Arsenal, Frozen Dominion Spells, Refined Mod, Shadow Arsenal, Tensho and Mysterious Spells with WS Effect Library, plus Spell Atlas 1.91.1. Existing all-registered-spell-level import/catalog/loadout and orb/recipe/equipment tests run against this expanded registry. Synthetic cast-record checks are not a claim of real combat/possession/rewind testing.

Void Manifestations 7.3.0 loads a client HumanoidModel during dedicated-server common setup and prevents the test server starting. The failure is retained separately; it stays installed in the full client pack and is isolated only from the dedicated regression fixture. Specs, Icy and Echo retain their previously documented fixture exclusions. No complete full-pack/server compatibility claim is made.

The user selected Covenant 1.0.3; the duplicate 2.2.6-hotfix jar was preserved in disabled_previous_versions. Magic Play Test's mod list changed while scanning; the census records its exact filenames/hashes and change flag. Missing dependencies and duplicate IDs are reported separately from normal loader-selected bundled library copies.

#26/#27 Storage & Workshop remain partial: automatic ingredient sourcing, recipe transfer, crafting queues, more workstations, fluids and external automation/networks remain unfinished. The future custom modpack has not been created by this release.


Addon census, exact runtime scope, native configuration/Atlas adapter fixes, web sources and remaining pack blockers: [MAGIC_ADDON_AUDIT_5.6.192.md](../research/MAGIC_ADDON_AUDIT_5.6.192.md).

## 5.6.193 compatibility pass

The 25 feature scopes are unchanged. This pass repairs older Forge identifier construction and adds exact-version core fixtures. See FORGE_PORTABILITY_5.6.193.md and packaged VALIDATION.json for tested combinations. It does not claim every historic Iron version or full-pack/client acceptance.

## 5.6.194

Feature scopes unchanged. Iron minimum is now 3.15.0 after native core runtime checks. Historical 3.4.x requires a legacy backend and remains outside the supported dependency range. See FORGE_PORTABILITY_5.6.194.md for exact evidence.

## 5.6.195

Feature scopes unchanged. Added shared old/new native container backend and optional native content fixture; full old-family support is still pending the orb/equipment backport. See FORGE_PORTABILITY_5.6.195.md and CONTENT_FORGE_TARGETS_2026-10-31.md.
