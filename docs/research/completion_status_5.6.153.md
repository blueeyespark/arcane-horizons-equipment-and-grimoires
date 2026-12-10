# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.153. **24 core implementations built; 1 partial.**

**Built** means the requested core behavior exists for the explicitly supported scope, with existing regression coverage. It does not mean full-pack gameplay, live multiplayer, visual polish or every foreign-mod integration is signed off. **Partial** means known described behavior is still missing. No entry is certified fully polished and accepted in all three packs by this review.

| # | System | Status | Evidence / remaining work |
| --- | --- | --- | --- |
| 1 | Acquisition Planner | Built | Pinned named goals, spell guides, supported crafting/material routes, shop links and authored acquisition hints. Custom mechanics require explicit integration. |
| 2 | Research Contracts | Built | Optional discovery, verified-cast, equipment, crafting and field objectives with retained evidence and one-time claims. |
| 3 | Practical Mastery Trials | Built | Finisher/Marksman plus separate native Healer and Oakskin Warden lessons. Meaningful health restoration and actual hostile attacks reduced by an owned native ward retain distinct-type durable evidence. Completion advances the book lesson; native mastery/currency remains authoritative. Other providers require explicit adapters. |
| 4 | Training Chamber | Built | Configurable owner-bound field targets/durations, casts, variety, confirmed damage and native healing restored. Native mana readings measure sampled net pool decreases/increases, with coverage labels; they do not claim gross per-spell costs. No private dimension or arbitrary provider inference. |
| 5 | Spell Combination Notebook | Built | Recorded sequences, saved bookmarks and notes plus an Atlas-native discovered-reaction reader with current school groups/effect parameters. Provider history remains authoritative; cast sequences are never relabeled as triggered interactions. Other providers require explicit integration. |
| 6 | Build Planning | Partial | Named goals, routes/materials and joint standard-slot previews now include saved exact owned metadata variants and native planned roles. Missing/changed selections withhold totals instead of substituting other gear. Saved choices now include native validated functional Curio destinations and combined standard/Curio current-context attribute projections, with exact ownership, slot conflicts and capacity-change rejection. Native protection and creature-specific melee enchantment scenarios now appear in joint previews. Active Atlas native set counts and tier activation/deactivation amounts are now verified and shown separately. Folding set changes into final joint attribute totals and other foreign conditional-effect integrations remain unfinished. |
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

## Count and verification

Built: **1, 2, 3, 4, 5, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25** (24).

Partial: **6** (1): set-adjusted joint numeric totals and other foreign conditional-effect preview integrations remain unfinished.

Release verification is recorded below. See [native Atlas set scope](atlas_set_planning_5.6.153.md). Core count remains **24 built / 1 partial (#6)**. Live visual/input, full-pack gameplay and real two-player acceptance remain pending. #26/#27 remain deferred.


Presentation polish: joint Build Preview has SUMMARY / ATTRIBUTES / CONDITIONS / TARGETS / ALL tabs; equipment inspection/appraisal has ATTRIBUTES / CONDITIONS / ORB ROUTES / APPRAISE / ACQUIRE tabs. Each tab preserves its own filter and scroll position. Shared parchment report panels, supported-size layout checks, Ctrl+F, mouse scrolling and Page Up/Down navigation improve the deeper readers. Values remain server-confirmed; no gameplay formulas, rewards or progression changed.


Release verification: **1561/1561 required server tests passed**, final process exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.153-final.log`). Eleven new tests verify active native definitions/configuration, actual native worn() counting, hands/quantity/inventory/duplicate-entry semantics, cumulative tiers and removal, disabled/absent/unsupported states, invalid native values, read-only state preservation, appraisal/Conditions integration and early bounded-report scope. Artifact metadata/new adapter verified; no decompiled provider classes packaged. SHA256: 0B3C3B6C627BD06770A7F41EE6E7AE12AC74BED457544624525FB46433646358.

Delivery verified: 5.6.153 installed and SHA256-checked in Magic Test, Yay Test Pack and Magic Play Test. Exactly one active jar per profile; SHA256 0B3C3B6C627BD06770A7F41EE6E7AE12AC74BED457544624525FB46433646358. Previous 5.6.152 jars retained and hash-verified under disabled_previous_versions. Restart matching clients/server to load. Live visual/input, full-pack gameplay and real two-player acceptance remain pending.
