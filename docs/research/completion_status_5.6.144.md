# Original 25: numbered build status

Source-reviewed against the original descriptions, build 5.6.144. **21 core implementations built; 4 partial.**

**Built** means the requested core behavior exists for the explicitly supported scope, with existing regression coverage. It does not mean full-pack gameplay, live multiplayer, visual polish or every foreign-mod integration is signed off. **Partial** means known described behavior is still missing. No entry is certified fully polished and accepted in all three packs by this review.

| # | System | Status | Evidence / remaining work |
| --- | --- | --- | --- |
| 1 | Acquisition Planner | Built | Pinned named goals, spell guides, supported crafting/material routes, shop links and authored acquisition hints. Custom mechanics require explicit integration. |
| 2 | Research Contracts | Built | Optional discovery, verified-cast, equipment, crafting and field objectives with retained evidence and one-time claims. |
| 3 | Practical Mastery Trials | Built | Finisher/Marksman plus separate native Healer and Oakskin Warden lessons. Meaningful health restoration and actual hostile attacks reduced by an owned native ward retain distinct-type durable evidence. Completion advances the book lesson; native mastery/currency remains authoritative. Other providers require explicit adapters. |
| 4 | Training Chamber | Built | Configurable owner-bound field targets/durations, casts, variety, confirmed damage and native healing restored. Native mana readings measure sampled net pool decreases/increases, with coverage labels; they do not claim gross per-spell costs. No private dimension or arbitrary provider inference. |
| 5 | Spell Combination Notebook | Built | Recorded sequences, saved bookmarks and notes plus an Atlas-native discovered-reaction reader with current school groups/effect parameters. Provider history remains authoritative; cast sequences are never relabeled as triggered interactions. Other providers require explicit integration. |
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

Built: **1, 2, 3, 4, 5, 7, 8, 9, 10, 11, 12, 13, 14, 15, 17, 18, 19, 20, 21, 23, 25** (21).

Partial: **6, 16, 22, 24** (4).

#6 needs saved equipment choices and verified conditional/Curios coverage. #16 needs preparation/resolution gameplay. #22 needs selected discovery formats beyond Notebook notes. #24 needs achievement cosmetic bookmarks and displays.

5.6.144 passed **1436/1436 required server tests**, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.144-final.log`). Actual native Heal/Oakskin casts, native damage reduction and real damage APIs are exercised, with ownership/cancellation/ambiguity/storage/packet checks. See [support lesson scope](support_lessons_5.6.144.md).

Built describes the supported core implementation. Live visual/input and real multiplayer acceptance remain pending in all three packs. #26/#27 remain deferred until the original 25 are completed.

Release verification: **1436/1436 required server tests passed**, exit 0 and BUILD SUCCESSFUL in `build/verification-5.6.144-final.log`. Tests exercise native Heal and Oakskin casts, actual damage and native reductions, distinct types, meaningful healing, potion/replacement rejection, cancellation, missing/replaced books, mixed/unconfirmed events, save/reload/future-data preservation and bounded request/reply correlation. Initial fixtures were corrected for Forge FakePlayer invulnerability/spawn immunity and native configured school identity. The existing market-policy test received detailed diagnostics after one initial failure; subsequent full runs passed without changing market production code.

Delivery: 5.6.144 installed and SHA256-verified in Magic Test, Yay Test Pack and Magic Play Test, with exactly one active jar per profile and prior 5.6.143 jars retained under disabled_previous_versions. SHA256: EC023F7BCE70B525DC205B3D7B81AD5E4C6113F4D756977961E4D4012A0A0360. Restart to load the new build. Real full-pack visual/input and multiplayer acceptance remain pending.
