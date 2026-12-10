# Original 25: numbered build status

Source-reviewed against the original descriptions, current installed build 5.6.141. **18 core implementations built; 7 partial.**

**Built** means the requested core behavior exists for the explicitly supported scope, with existing regression coverage. It does not mean full-pack gameplay, live multiplayer, visual polish or every foreign-mod integration is signed off. **Partial** means known described behavior is still missing. No entry is certified fully polished and accepted in all three packs by this review.

| # | System | Status | Evidence / remaining work |
| --- | --- | --- | --- |
| 1 | Acquisition Planner | Built | Pinned named goals, spell guides, supported crafting/material routes, shop links and authored acquisition hints. Custom mechanics require explicit integration. |
| 2 | Research Contracts | Built | Optional discovery, verified-cast, equipment, crafting and field objectives with retained evidence and one-time claims. |
| 3 | Practical Mastery Trials | Partial | Finisher and Marksman use meaningful native defeat/projectile outcomes. Healing and defensive outcome lessons are missing. |
| 4 | Training Chamber | Partial | Configurable owner-bound targets, session durations, cast/variety counts and confirmed native damage. Healing and mana statistics are missing. |
| 5 | Spell Combination Notebook | Partial | Recorded sequences, saved bookmarks and notes exist. Verified mechanical interaction adapters are missing. |
| 6 | Build Planning | Partial | Named goals, owned/missing/routes, materials and joint standard-slot previews exist. Exact saved equipment choices and verified Curios/conditional effects need work. |
| 7 | Equipment Comparison | Built | Shared reports separate native/provider baseline, with-AH values and AH-dependent orb coefficient changes for target/equipped gear, alongside standard-slot replacement. Unknown/unstable providers remain explicitly unavailable; arbitrary ownership and Curios are not guessed. |
| 8 | Upgrade Route Planner | Built | Compatible exact orbs, same-copy/shared capacity, reagent deficits, copied native anvil checks and supported native restrictions/XP guidance. |
| 9 | Relic Appraisal | Built | Owned-variant report with installed upgrades, historical provenance, salvage quotes, enchantments/durability and explicit unknown-provider information. |
| 10 | Artifact Restoration | Built | Supported own Eldritch armor uses Equipment Field Study, plain amethyst materials and Insight. Server quote binds the exact item, expiry and terms; other tags are preserved. |
| 11 | Wishlist and Restock Notices | Built | Wanted item bookmarks and notices while observing matching offers in the book market. Offline monitoring is optional extra scope. |
| 12 | Special Orders | Built | Supported armor-set, spellblade and accessory categories with provider choice, quoted items/fees and validated delivery. |
| 13 | Book-Market Reputation | Built | Legitimate paid offers earn bounded credit and modest Insight discounts. Normal villagers and original barter prices are unchanged. |
| 14 | Trade History and Price Journal | Built | Market purchases, original payments, comparable price changes, relic transactions and Insight inflows/outflows in bounded readable views. |
| 15 | Barter Planner | Built | Original required materials versus owned/missing inputs and the Insight alternative for the selected offer. |
| 16 | Expedition Chains | Partial | Ordered Survey/Casting/Defense evidence exists. The described investigation/preparation/resolution gameplay needs completion. |
| 17 | Rumors and Leads | Built | Earned authored hints and retained private leads, without inventing hidden locations. |
| 18 | Research Cartography | Built | Personally contributed site observations and named visited places. External waypoint integration is optional. |
| 19 | Observed Weakness Bestiary | Built | Studied enemies retain frozen native readings and first confirmed native spell-hit evidence per specimen/school: actual health loss, final event amount, spell, coefficient and time. Unsupported sources and universal/causal damage conclusions are not guessed. |
| 20 | Arcane Case Files | Built | Built-in/authored investigations with multiple evidence objectives, retained citations and dossier closure. Arbitrary branching endings are optional extra scope. |
| 21 | Cooperative Research Contracts | Built | Consented two-player shared research requires distinct fresh contract contributions and retains actor-specific citation records. Real two-player acceptance remains pending. |
| 22 | Shared Research Library | Partial | Shares notebook observations/notes without granting progression. Other selected discovery record formats remain unsupported. |
| 23 | Mentorship | Built | Matching practical eligibility, student consent, fresh proof, bounded role/type rewards and persistent anti-replay receipts. Real two-player acceptance remains pending. |
| 24 | Trophies and Customization | Partial | Earned titles and in-book cover accents exist. Achievement cosmetic bookmarks and displays need completion. Notebook note bookmarks do not replace those cosmetics. |
| 25 | Modpack Author Toolkit | Built | Supported datapack contracts, objective/subject restrictions, reward amounts, hints, leads, field definitions and case objectives with bounded reload handling. |

## Count and verification

Built: **1, 2, 7, 8, 9, 10, 11, 12, 13, 14, 15, 17, 18, 19, 20, 21, 23, 25** (18).

Partial: **3, 4, 5, 6, 16, 22, 24** (7).

5.6.141 passed **1400/1400** required server tests, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.141-native-final.log`). Actual Iron damage API fixtures verify resistance/vulnerability behavior alongside independently measured health loss. A subsequent client-only report caching change is compiled in final packaging. See [scope and artifact evidence](bestiary_combat_5.6.141.md).

Correction: the earlier 5.6.138 checklist incorrectly listed restoration research/materials as unbuilt. Direct inspection of `ArtifactRestoration` and its regression tests confirms the research gate, material debit, quoted repair and data preservation already exist. The checklist has been corrected; this is an audit correction, not a newly implemented restoration feature.

The book still needs deeper-page visual/input acceptance across Magic Test, Yay Test Pack and Magic Play Test, plus real multiplayer checks. Native progression remains authoritative. #26/#27 remain queued.
