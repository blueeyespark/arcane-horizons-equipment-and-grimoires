# Arcane Horizons 5.6.165 — tester handoff

This is a test candidate for Minecraft Forge 1.20.1 / Java 17. The development validation uses Forge 47.4.10. All clients and the server need this same mod version (network protocol 81). Use the existing agreed test pack with its dependencies; this handoff contains our mod, not a complete modpack.

## Install and identify the run

1. Close Minecraft. Use a copy of your test world and keep its pre-test copy for comparisons.
2. In the test profile's mods folder, replace the previous Arcane Horizons jar with the supplied 5.6.165 jar. Keep exactly one active Arcane Horizons jar. Client and server versions must match.
3. Keep the pack's Iron's Spellbooks, Curios, GeckoLib and their required dependencies. AE2 and Refined Storage are reference mods, not required dependencies for our archive.
4. Record pack name, build, Forge version, Java version, singleplayer/server, GUI scale, resolution, resource pack and shaders in the run notes. Start with shaders off; repeat visual failures with the usual shaders afterward.
5. Record each test as PASS, FAIL, BLOCKED or NOT TESTED. BLOCKED means a missing prerequisite/provider/player, not a proven defect.

The developer installs target magic test, yay  test pack and magic play test. Prioritize one normal-pack run and one magic play test stress-pack run. Do not mix versions in multiplayer.

## First 10 minutes: startup and navigation

| ID | Action | Expected result |
| --- | --- | --- |
| S01 | Launch, enter a fresh test world, open the Master Grimoire | No startup crash; Archive and Index open normally |
| S02 | Open every visible Index section, then scroll its left navigation to the lower entries | Every enabled entry opens a meaningful page; selected entry stays understandable |
| S03 | Open Build Planning, Notebook, Appraise, Restore and the chapter/research entries | Readable headings, clear selection/empty state and working return paths |
| S04 | Change GUI scale once and resize the window | Controls and text stay within the page; record exact scale/resolution if anything clips |
| S05 | Place the Grimoire on a lectern, open it, then retrieve it | Open-book presentation; no extra/lost Grimoire; held appearance remains consistent |
| S06 | Save/quit, reopen the world and book | Existing progress and storage remain present |

## Priority: archive and workstation custody (15–20 minutes)

Entry route: **Index → Storage & Workshop → Personal Vault → ARCHIVE**. First unlock Personal Vault with the displayed plain materials if needed. The original OPEN PERSONAL VAULT action opens the legacy 54-slot vault. These are separate stores in this candidate. Items are not migrated or copied automatically.

The archive currently holds **4,096 item units and 128 distinct exact variants**. Different enchantments, names, damage and supported item data remain distinct variants. Identical data shares one quantity entry.

| ID | Action | Expected result |
| --- | --- | --- |
| A01 | Put 7 bookshelves into the legacy vault; open Archive | Legacy still contains 7; Archive does not magically receive copies |
| A02 | Shift-click 64 ordinary stone from inventory into Archive | Inventory loses exactly 64; archive shows exactly 64 |
| A03 | Deposit another 64 identical stone | Same entry shows 128; there are no oversized native stacks in inventory |
| A04 | Left-click stone with empty cursor; close while holding it | Take one legal stack; close returns that cursor stack once |
| A05 | Right-click an entry with empty cursor | Withdraw exactly one item |
| A06 | Hold a cursor stack; left/right-click the archive grid | Left deposits its stack; right deposits one; remainder stays on cursor |
| A07 | Fill inventory, then Shift-click an archive entry | No item disappears; clear a slot and retry successfully |
| A08 | Deposit two differently named/damaged/enchanted examples | Variants remain separate and withdraw with exact data |
| A09 | Store more than 54 distinct variants; wheel-scroll and drag the scrollbar | Bottom entries remain reachable; no items disappear when changing the view |
| A10 | Search for an offscreen item, its registry ID, and `@minecraft`; change sorting | Search covers the whole archive; name/quantity/mod sorts work; rapid typing does not select an old result as if it were current |
| A11 | Open Crafting/Smithing/Anvil from the archive's dock, then use its chest/storage tab | Return to Archive, rather than silently landing in the legacy vault |
| A12 | Leave unused inputs in a workspace; switch tabs or close | Inputs return once; preview outputs are not granted; preview anvil costs are not spent |
| A13 | Save/quit with items stored; reopen; compare exact totals | Quantities and variants survive reload |
| A14 | Use a lectern to access storage, then walk away/remove its book | Access is revoked; personal stored contents remain intact |
| A15 | With two players, use the same lectern/book | Each sees their own storage/unlocks; neither sees the other's items |

For a quantity problem, record **inventory + cursor + legacy vault + archive** before and after. Include dropped items if any. Do not repeatedly retry a suspected loss/duplication case before preserving its first evidence.

## Shops, spells and planning (15–20 minutes)

| ID | Action | Expected result |
| --- | --- | --- |
| B01 | Search each shop tab by an existing item name, namespace or ID | Results match; search text does not sit behind filters or buttons |
| B02 | Make one affordable purchase and one insufficient-funds attempt | One delivery/charge for the valid purchase; no charge or delivery for rejection |
| B03 | Use a book-market trade with its original payment; separately try its Insight option | The selected payment route is clear and charges the displayed terms |
| B04 | Exhaust a rotating book-market offer | Replacement stays within its profession/tier rules; normal world villagers stay unchanged |
| B05 | Compare two shop-bought ordinary stackable items | Check whether their data permits normal stacking; report item ID and source offer if equivalent-looking purchases refuse to stack |
| B06 | Cast several supported native spells with the book carried/equipped as intended | Verified casts/mastery update; note exact spell ID, casting item and book location if not |
| B07 | Create a named Build Plan, add targets, inspect materials, rename and delete it | Saved plan state and missing requirements are coherent; planning grants no items |
| B08 | Save, list, apply and delete loadout profiles | All saved profiles are reachable; deleting one removes that profile only |
| B09 | Inspect held equipment in Appraise and Compare | Correct selected item and metadata; native and our bonuses are distinguishable |
| B10 | Perform an eligible restoration once | Quoted resources are spent once, intended item is repaired, other data remains intact |

Loadout fallback commands, if needed while reporting a UI problem: `/arcane_horizons profile list`, `/arcane_horizons profile apply <name>`, `/arcane_horizons profile delete <name>`. Keep the relevant Grimoire accessible. These are existing commands, not a substitute for reporting unreachable UI actions.

## Research and multiplayer follow-up

Use the book's navigation/search to visit each system in the numbered completion-status document supplied with this handoff. Prioritize Contracts, Practical Trials, Training Chamber, Notebook, Expeditions, Leads, Cartography, Bestiary, Case Files and Showcase. Accept an eligible objective, create fresh evidence, inspect progress, complete/claim once and reload. Record the exact objective/provider if blocked.

For two players, test a consented Cooperative Contract, sharing a discovery/note, and Mentorship. Record each player's contributions separately. Received notes/discoveries should not automatically grant spells, mastery or the sender's private progression.

## Known unfinished scope — not promised by this candidate

- Shop-purchased archive capacity tiers are not implemented yet. Starter archive access comes from the existing Vault unlock.
- Legacy-vault migration is not automatic. Both stores remain independent.
- Crafting, Smithing and Anvil use native inventory ingredients; they do not automatically consume archive stock.
- Enchanting, furnace-family workspaces, fluid storage, autocrafting jobs and external chest/machine links are pending.
- Unsupported provider mechanics require explicit integration. A cast sequence is not proof that a foreign reaction triggered.
- The original 25 systems have supported core implementations; live visual, multiplayer and full-pack acceptance are still what this testing is meant to establish.

## Feedback to return

Use `BUG_REPORT_TEMPLATE.md` for each distinct issue. Attach a screenshot or short recording showing the entry route and action. For crashes, include that run's crash report and `logs/latest.log`; for a non-crash bug, include its approximate time and the log from the same run. Include exact item/spell IDs when available.

Prioritize: **P0** crash/loss/duplication/another player's data; **P1** blocked progression, broken action, wrong charge or persistence; **P2** clipping, confusing navigation, misleading text; **P3** cosmetic preference. A clean PASS/BLOCKED checklist is useful even when there are no crashes.

## Tester feedback priority

Run TESTER_FEEDBACK_5.6.165.md first for direct access keys, typing isolation, lectern pickup and storage choice clarity. Then continue this full checklist. The three added server-side tests do not certify the actual Creative client pick-block behavior.
