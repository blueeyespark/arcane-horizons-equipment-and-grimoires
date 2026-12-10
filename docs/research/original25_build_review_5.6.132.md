# Original25 build review - 2026-10-26

This reviews the current entry points, implementation units and scope against the approved 25-system list. It extends the older acceptance audit; it does not replace the original proposals with smaller definitions or certify real client/multiplayer behavior. **25 systems have implementations; none is declared fully accepted by this source review.** Several remain intentionally narrower than the original proposal, as recorded below.

| # | System / current access | Implementation evidence / remaining scope |
| --- | --- | --- |
| 1 | Acquisition Planner: Planning > GUIDE / INSPECT / MATERIALS | `AcquisitionRoutes`, `SpellPlanGuide`, `PlanMaterials`; supported sources, recipe hints and one-step allocation. Recursive/custom/ritual routes remain incomplete. |
| 2 | Research Contracts: Chapters > Practice | `ResearchContracts`, `ResearchContractDefinitions`, correlated board actions/receipts; real reload/claim/multiplayer acceptance still required. |
| 3 | Practical Trials: Chapters > Practice | `PracticalTrials`; server-enrolled Spell Finisher proof. Healing, defense and accuracy trials remain outside current support. |
| 4 | Training Chamber: Chapters > Practice | `TrainingChamber`; temporary owner-bound field target, completed native casts, distinct registered spells, and native damage measurement. Private chamber, mana/healing/all-provider statistics and retained history remain absent. |
| 5 | Spell Notebook: Chapters > Collections | `SpellCombinationNotebook`, notebook snapshots/annotations; retained observations, frozen bookmarks, private notes. Verified mechanical combination adapters remain absent. |
| 6 | Build Planning: Overview / Casting Loadout | `GrimoireBuildPlans`, `BuildPlanProgress`; named reference goals/capture and materials. Exact multi-slot/variant builds and combined-bonus simulation remain incomplete. |
| 7 | Equipment Comparison: Planning INSPECT or Appraise | `EquipmentPlanning`; standard-slot comparison. Conditional sets, Curios effects and full-build simulation are not promised. |
| 8 | Upgrade Routes: Planning INSPECT > ORB ROUTES | `PlanningOrbSupplies`, `OrbUpgrades`, goal validation; supported same-copy cap audit. Full native recipe/XP solver and all variants need further support/acceptance. |
| 9 | Relic Appraisal: Ledger APPRAISE / Collections | `OwnedAppraisalCatalog`, `RelicAppraisal`; bounded exact server selection and read-only report. Cosmetic/nested/external storage remain outside selection. |
| 10 | Artifact Restoration: Ledger RESTORE / Collections | `ArtifactRestoration`; quoted paid offhand repair of supported own armor. Foreign artifacts and multi-stage reconstruction remain absent. |
| 11 | Wishlist / Notices: Villager Market > WISHLIST | `GrimoireWishlist`; sixteen base IDs and observed-session stock notices. Offline/global/NBT-specific monitoring remains absent. |
| 12 | Special Orders: Relic Orders > Commissions > SPECIAL ORDER | `SpecialOrders`; exact supported package quotes/fees/delivery. Reservations, customized variants and author-defined jobs remain absent. |
| 13 | Reputation: Villager Market > REPUTATION | `BookMarketReputation`; paid-offer daily credit and modest Insight discounts. Commission unlocks and configurable rules remain absent. |
| 14 | Trade Journal: Villager Market > JOURNAL | `BookTradeJournal`, `TradeJournalScreen`; bounded market/relic observations. All service types and lifetime price history are not reconstructed. |
| 15 | Barter Planner: market offer description | `BarterInputs`, `BarterOfferSelection`; one-offer material preview. Batch shopping/allocation remains absent. |
| 16 | Expedition Chains: Contracts / Field Notes | `FieldExpeditionProgress`, authored field definitions; ordered Survey/Casting/Defense progression. Automatic sites/arbitrary graphs/preparation/encounters remain absent. |
| 17 | Rumors / Leads: Chapters > Discovery | `ResearchLeads`, `ResearchLeadDefinitions`; earned authored hints and private history. Automatic world-derived rumor sources remain absent. |
| 18 | Cartography: Field Notes MY MAP / My Research Places | `ResearchCartography`, `PersonalPlacesScreen`; participant-site snapshots and visited markers. External waypoints and freeform map annotations remain absent. |
| 19 | Observed Bestiary: Chapters > Discovery | `ObservedBestiary`; sampled native traits. Measured magical weaknesses and resistance comparisons remain absent. |
| 20 | Case Files: Chapters > Discovery | `ArcaneCaseFiles`; authored ordered citations and retained closure. General clue graphs, alternative endings and case datapack loader remain absent. |
| 21 | Cooperative Contracts: Chapters > Practice | `CooperativeContracts`; consented two-player evidence citations. General shared task allocation/rewards remain absent; real multiplayer acceptance required. |
| 22 | Shared Library: Chapters > Collections | `SharedResearchLibrary`; online historical notebook copies and private recipient annotations. Group/global/offline sharing and other discovery formats remain absent. |
| 23 | Mentorship: Chapters > Practice | `Mentorship`; nearby consent and one fresh practical citation. Broader lesson types and bounded reward gameplay remain absent. |
| 24 | Trophies / Customization: Chapters > Collections | `ResearchTrophies`, `ResearchCosmetics`; six cosmetic titles from retained contract evidence. Covers, display blocks and other cosmetic sets remain absent. |
| 25 | Author Toolkit: pack datapacks | `ResearchContractDefinitions`, `AcquisitionHintDefinitions`, `ResearchLeadDefinitions`, `FieldResearchDefinitions`; supported author content. There is no complete editor/configuration suite across every system. |

The in-book SYSTEM GUIDE mirrors these entry points in player language and explains the most relevant present limits, without displaying these source-review statuses as fabricated player progress. It is a read-only help page, not twenty-five new features or a substitute for completing scope.

5.6.132 adds independently counted completed native cast events and distinct registered spells to field practice. Cast measurements require the active owner/session, carried identified book, same dimension, valid duration/range, exact registry identity and native school. Damaging hits remain independently confirmed through actual end-tick target health loss. A cast is not proof of a target hit, healing, defense, accuracy or synergy. Stopped results remain frozen; successful replacement begins at zero. Nothing grants new rewards or mastery.

Training's fixed summary now compares completed casts with damaging hits. The reading panel includes spell variety and average confirmed loss per damaging hit; no invented hit-rate or DPS is presented. Both compact and normal layouts retain full reports. Protocol is 61 because the snapshot now carries two additional bounded integers; matching clients and servers must update together. No persistent save-schema changes are involved.

The four new gameplay regressions cover cast/hit separation and distinct spell counting; other-owner exclusion, frozen stopped results and reset on replacement; missing-book and unknown-spell rejection; and impossible snapshot bounds. The existing packet regression now round-trips nonzero cast statistics. Full client rendering/native-casting acceptance in Yay Test Pack and Magic Play Test remains pending. All 25 original scope rows above remain acceptance requirements, not a claim that a smaller first slice completes them. #26/#27 remain queued.

Verification: combined build and dedicated server exited 0; **1271/1271 required tests passed** (`build/verification-5.6.132.log`). Final metadata version and training/snapshot classes were inspected. SHA-256: `C06A5D37CA30919BA522D41C7597DBE5EAD62E133D78EC1E8D26D2473DFFBCD9`. Installer `tools/install_5_6_132.ps1` stages and hashes all three exact profile roots and preserves prior 5.6.131 jars in `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.131-before-5.6.132.jar.disabled`. Dependency declarations remain unchanged. Restart clients to load this build; remote servers require the matching protocol-61 build.

Installation completed: all three profiles contain exactly one active 5.6.132 jar with the expected hash and a verified 5.6.131 backup. Live client visual/native-casting and multiplayer acceptance remain pending.
