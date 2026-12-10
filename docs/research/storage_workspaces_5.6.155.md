# Arcane Storage and workspaces: first functional stage - 5.6.155

User authorized starting #26/#27 after the original 25 supported core implementations. Former #27 remains the storage expansion's progression/workspace subsystem. This release is a usable starter stage, not completion or AE2/RS feature parity. No external reference code/assets were copied; the existing handoff/proposal is design reference. The project stays inside Arcane Horizons.

## Player path

Open Chapters > Collections > Arcane Storage. Everyone starts without these new entitlements, including existing test players. Hold Shift and click UNLOCK to spend the explicitly displayed plain materials from MAIN inventory only:

- Personal Vault: 1 chest + 8 amethyst shards. Opens 54 native stack slots.
- Crafting Workspace: personal vault prerequisite, then 1 crafting table + 4 iron ingots + 4 amethyst shards. Opens a native 3x3 crafting grid/recipe book.

Named/tagged/custom-capability materials and equipped/remote stock are not spent. Unlock flags are independently owned by the authenticated player in world SavedData, not copied/imported book tags or rolling research logs. Repeated/stale unlock requests cannot charge twice. Costs are starter rule version 1; author-configurable progression and research objectives remain future work.

## Storage custody

The book is a terminal, not an inventory payload. Personal vaults live in overworld SavedData `arcane_horizons_book_vaults`, schema 1, with separate owner/vault UUIDs, revisions and permanent crafting flag. Multiple books belonging to the same player reach the same vault. Another player holding a copied book gets no access to the original owner's contents or unlocks. Losing a book does not delete the vault.

The starter vault uses the native six-row chest menu protocol and server slot custody. Exact native item tags/capabilities are retained; ordinary identical items merge normally and no transaction/provenance tags are stamped onto stored items. Named/metadata variants remain distinct. No nested inventory expansion is performed. Master Grimoires, items that cannot fit inside container items, invalid counts and oversized/unstable metadata are refused before normal insertion. Native item/fluid item capabilities are initialized for safe serialization, without enumerating or transferring their inner contents.

Bounds: 54 slots per player, 128 vault owners per world, up to 64/native maximum items per stack, 8 KiB structural metadata budget, depth 16 / 2048 tag nodes. Capacity refuses new owners instead of evicting old data. These are explicit starter bounds, not expandable Memory Crystals or a network capacity system.

Missing provider items, invalid schemas, duplicate owners/vault IDs/slots, non-round-tripping item data or future data preserve the entire original store read-only. Native ItemStack decoding receives a copy so it cannot normalize/mutate the preserved original. Quarantine is currently whole-file; targeted recovery/admin tooling is future work. Serialization failures do not silently skip/drop items.

Every menu action checks the living, non-spectator actor, owner, carried persistent book identity and same opened level. Losing the book closes/revokes further actions. The vault retains contents on menu close. Native menu container/state synchronization owns actual transfers; the added packets carry only bounded service/capacity/material views, not arbitrary item NBT or a claimed owner UUID.

## Native crafting

Book crafting subclasses the native CraftingMenu with real level access for native recipe updates, recipe book handling, result/remainder hooks and returning inputs on close. Only the book menu bypasses a physical crafting-table proximity check, after permanent service unlock and current book/owner checks. Ordinary world crafting tables/villagers/anvils/enchanting are unchanged.

Crafting uses actual player/grid inputs. It does not auto-fill or silently consume vault contents, use planning readiness as ingredients, or implement queued autocrafting. Native close/disconnect/death input handling remains authoritative. Lapis, XP, enchanting power, anvil/smithing rules are not invented: those workstations are not implemented yet.

## Persistence and durability limits

Unlocks and storage are marked dirty on server mutations and use normal Minecraft SavedData saves. Native item transfers and unlock resource debits span world/player save boundaries; this stage does NOT claim arbitrary power-loss/crash atomicity across those files. Ephemeral native crafting grids have native close/recovery semantics, not an independent persistent crafting job journal. No fluids, external inventory capability automation, shared ACLs, networks, energy or chunk loading is implemented.

## Delivery scope

Implemented: persistent owner vault, native deposit/withdraw/stacking, exact variants, bounded persistence/quarantine, independent material unlocks, carried-book enforcement, native manual crafting and book entry/status page.

Still planned: indexed search/sort and larger terminal UX, expandable Memory Crystals/controller/drives/networks/ACLs, external inventories/logistics, fluid storage, powered wireless/dimensional networks, ritual autocrafting, explicit planner/shop stock integration, storage auto-fill, enchanting/anvil/smithing, research-based/datapack-defined unlocks and book-market/villager progression/capture. The personal starter vault is portable across the player's world; it is not a completed wireless storage network.

Original systems 1-25 remain supported core implementations; #26 and #27 remain IN PROGRESS. Live visual/input, multiplayer and full-pack gameplay acceptance remain pending.

Release verification: **1598/1598 required server tests passed**, final suite exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.155-final.log`). Twenty new tests cover locked starts, resource/replay/prerequisite guards, exact persistence and normalization-safe quarantine, future/missing/duplicate data, capacity/no eviction, native stack conservation and variant identity, self/oversized-item rejection, copied-book/owner checks, access loss/close retention, stale revisions, native crafting/result/remainders/close/revocation, no silent remote-stock debit, packet validation and page geometry. Final packaging after display-only read-only/limit clarification also passed (`build/package-5.6.155-final.log`); backend/menu logic is unchanged from the full suite. Metadata/new classes verified. Protocol 77. SHA256: 3429B8A4B22B79644D4DB37D759A552A4049006D0B17AA0B1718D235C942F779. Live visual/input, full-pack gameplay and real two-player acceptance remain pending.

Delivery verified: 5.6.155 installed and SHA256-checked in Magic Test, Yay Test Pack and Magic Play Test. Exactly one active jar per profile; SHA256 3429B8A4B22B79644D4DB37D759A552A4049006D0B17AA0B1718D235C942F779. Previous 5.6.154 jars retained and hash-verified under disabled_previous_versions. Restart matching clients/server for protocol 77. #26/#27 remain in progress, not complete; original 25 retain supported-core status and pending live acceptance.
