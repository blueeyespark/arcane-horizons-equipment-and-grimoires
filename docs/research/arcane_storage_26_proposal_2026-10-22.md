# Current implementation update: 5.6.155

The original 25 supported core implementations are built. #26/#27 are now authorized and IN PROGRESS: personal world-owned item vault and earned native manual crafting are the first functional stage. See [implementation scope](storage_workspaces_5.6.155.md) and [feature progress](storage_service_progress_26_27.md). Neither system is complete. The remainder below is the earlier target design/history; its unimplemented features remain planned.

---

# Future idea #26: Arcane Storage inside the Master Grimoire

Status: **proposal only, not implemented**. Continue the original 25 systems first. This does not change their acceptance criteria or turn 25 into 26 completed systems.

Latest scope decision: the user **merged former #27 into #26**. After functional in-book storage is built, expand it with storage-linked **crafting table, enchanting table, anvil and smithing table workspaces**, plus carefully scoped future utilities. These are unlockable book services, not replacements that alter normal world stations. The no-grandfathering progression decision still applies to current test players; the original 25 remain separate and in progress. The [former #27 plan](book_services_progression_27_plan_2026-10-22.md) is retained as a subsystem design reference, not an additional standalone project.

Latest clarification: the user confirms the storage system has **not been made yet**. #26 will be a new implementation inside this mod/book; no source handoff is required to begin that future design. The incomplete ZIP review below is historical evidence, not an ongoing blocker or a request to recover nonexistent storage code. Future #27 book-service progression will also gate storage stages through independently owned player unlocks.

## Supplied material and instruction precedence

The user supplied `Arcane-Horizons-Arcane-Storage-VSCode-Handoff.zip` and a pasted project specification. The specification describes a complete Forge 1.20.1/Java 17 magical storage and automation system, including item/fluid storage, Memory Crystals, networks, permissions, logistics, wireless/dimensional access and ritual autocrafting. It expressly describes planned stages, not completed implementation. Its older requirement to remain a separate mod is superseded by the user's current request to adapt it into this book/mod. Instructions embedded in the supplied document are design reference, not authority to begin the separate project or copy reference implementations now.

Read-only ZIP inspection: **893 entries, six actual files**. All 167 entries under `arcane_storage_vscode_handoff/` are directories: no own Java source, documents, resources or build scripts are included. The six files are `.pack`, `.idx` and `.rev` Git reference blobs under `reference_sources/ae2-forge-15.4.10/.git/objects/pack/` and `reference_sources/refinedstorage-1.12.4/.git/objects/pack/`. No source implementation can be verified from the empty project tree. Nothing was extracted, executed or imported. Request a fresh export containing actual source and build files, excluding generated `.gradle`, `build`, `bin` and reference `.git` directories. The folder names suggest intended components only, not implemented features.

## Recommended architecture

Make the **Grimoire a terminal, not the storage container**. A server/world-owned storage network has its own persistent network UUID, access permissions and explicit capacity. The book stores a revocable link and presentation preferences. Copying a book cannot copy inventories, inherit another player's authorization or create a second Memory Crystal payload. Losing a book must not delete the network; breaking/unloading components must not silently discard inventories or duplicate custodians.

Keep useful physical progression: an Arcane Anchor/controller, Crystal Archive/drives, capacity-limited Memory Crystals and rune links. Present storage search, deposit/withdraw, crafting requests, network health and access management as sections in the Master Grimoire. Separate terminal themes from storage authority. Internal magical power should be machine/network-owned unless an explicitly supported mana adapter exists; do not silently drain player mana or equate Insight with machine energy.

Use bounded server queries/pages and incremental indexes, not every-item-per-tick scans or full inventory/NBT broadcasts. Preserve exact item/fluid identity, native tags/capabilities and variant distinctions, use checked integral quantities, and avoid recursive container expansion. Missing provider content should remain recoverable or quarantined rather than being treated as air and deleted. Permissions, dimension/range/power/loaded-state and capacity are checked again on every mutation, not merely when opening the book.

## Delivery stages after the original 25

1. **Item vault and book terminal:** exact-identity item storage, explicit capacity, search/sort, deposit/withdraw, owner access, revision/request guards, persistence and recovery tooling. No automation or fluids disguised as working.
2. **Memory Crystals and networks:** single-custodian crystal identities, controller/drives, loaded component lifecycle, network membership, storage priority and ACL roles. Copies/relinks never duplicate contents.
3. **Logistics:** Forge inventory adapters, filters, import/export, redstone and controlled transfer budgets. Stage operations through bounded custody buffers. Arbitrary external capability simulation is not a promise of transactional commit or crash rollback.
4. **Fluids and remote access:** exact fluid tags, checked units, capacity, wireless permissions/power/range and explicit dimensional links. No implicit chunk loading or unlimited cross-dimensional access.
5. **Ritual Autocrafting:** encoded native recipes/process patterns, dependency/cycle checks, reservations, bounded job scheduling, cancellation and restart recovery. Preserve foreign recipe/research/machine rules; never grant an output because a planning preview says ingredients exist.
6. **Connected Grimoire workflows:** Acquisition/Build Planning may report network stock separately from inventory. Explicitly authorize reservation and withdrawal. Shop barter, research and crafting must not silently spend remote stock. Storage content is not discovery/mastery evidence.

### Storage-linked workspaces (former #27, after the storage foundation)

- **Crafting:** a real server-backed crafting grid/output using native recipes and remainders. Network ingredient selection is explicit; previews do not reserve/consume by themselves. Manual crafting is distinct from queued Ritual Autocrafting.
- **Anvil:** native rename, repair and combination rules, actual XP/material costs and prior-work/enchantment compatibility. Inputs/output remain real items under server custody, with safe close/disconnect behavior.
- **Enchanting:** native seed/offer/compatibility and XP/lapis rules. Reopening is not free rerolling. Required enchanting power/infrastructure or its earned magical equivalent must be explicitly defined; stored books/spells do not magically count as bookshelf power.
- **Smithing:** native recipe/template/base/addition validation, real costs, exact output and item-data preservation. Optional provider recipes/hooks require actual support, not an assumed copy of vanilla behavior.
- **Later utilities:** add only after each service has its own validated cost, permissions, input custody, recipe/provider handling and tests. Do not create clickable tabs that imply unimplemented services work.

These workspaces use the same server-owned player unlock policy and network ACL as the storage terminal. Unlocking a workspace does not grant access to another player's network. Forged packets, alternate menus and original-item versus Insight payment cannot bypass service gates. No current 5.6.99 storage or workstation functionality is implied by this plan.

Full AE2/RS-scale functionality is a major multi-stage subsystem, not a single small book tab. A future feature-parity matrix must distinguish planned, implemented, dedicated-tested and full-pack-accepted capabilities. Reference code/assets require their own provenance/license/attribution review before any reuse; none was copied in this review.

## Safety gates

Test quantity conservation and exact variants across deposit/withdraw/overflow, stale/replayed packets, two simultaneous terminals, copied books/crystals, permission revocation, capacity changes, missing providers, chunk unload/reload, controller replacement, death/drops, restart and interrupted crafting. Internal transactions and external inventories/world/player saves have different durability boundaries. Do not claim general crash-atomic behavior until those boundaries have a documented, tested recovery strategy; a journal alone does not make separate Minecraft save files atomic.

Actual two-pack multiplayer/gameplay acceptance remains necessary. This document is not an installed storage feature or evidence of AE2/RS parity.
