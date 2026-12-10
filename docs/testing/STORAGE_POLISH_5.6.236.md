# Arcane Horizons 5.6.236-beta â€” storage repairs

Replaces 5.6.235-beta. Main target: Yay, Minecraft 1.20.1, Forge 47.4.10, Iron's Spellbooks 3.15.6, IronsLib 1.0.2, REI 12.1.785 with Plugin Compatibilities 12.0.93. Preserve the pack's existing dependencies. Replace our previous jar instead of installing both. Back up the world before upgrading; protocol 99 requires matching client and server versions.

## Storage capacity

The old code capped all tiers above 64K at 2,048 exact item variants and 2 MiB of item metadata. Repeat purchases could increase total item count without increasing those limits. The save loader also rejected accounts above 2,048 entries. These were real restrictions in our implementation.

Allowances now derive from total purchased capacity, rather than just its named tier. Each additional 4K gives another 128 variant slots until the runtime ceiling. Metadata allowance also grows with total capacity. Existing purchased capacity benefits automatically:

| Total item capacity | Exact variant allowance |
| --- | --- |
| 4K | 128 |
| 64K | 2,048 |
| 128K | 4,096 |
| 1M | 32,768 |
| 8M and above | 262,144 |

The implementation remains bounded: 1T total items, 262,144 variants and 64 MiB serialized item metadata per account, plus existing per-item data limits. These are runtime safety ceilings, not an unlimited-storage claim. The expansion screen reports live allowances and the selected purchase's resulting variety allowance. Server deposits, transaction batches, saves, packet bounds, scrolling and client capacity indicators use the same rules.

Archive schema 4 reads schemas 1, 2 and 3 without rewriting item identities or amounts. Do not downgrade the jar after saving with this version without restoring the world backup; an old build cannot use schema 4.

## Uncrafting

Yay's installed Arda's Uncrafting Table 1.1 was inspected read-only as a behavior reference. No foreign code or jar was modified or bundled.

- Ordinary shaped/shapeless tag recipes now have visible representative-material previews. Oak stairs prefer oak planks. A generic chest previews oak planks. This is a displayed reverse-recipe choice, not a claim to remember the wood originally used.
- New tools with native default tags such as Damage:0 can be recovered. Named, enchanted, damaged or other custom-state equipment still needs a dedicated recovery rule; the item is not silently stripped of its data.
- RECOVER processes one complete recipe batch. Shift-click RECOVER (shown as ALL while Shift is held) processes all complete batches in the input stack. Partial output batches stay in the input.
- All recovered materials must fit before any input is consumed. Full storage rejects the whole recovery operation.
- Existing REI Craft/Uncraft targeting uses these same recovery rules. Container-leftover recipes, special recipe types and unsupported custom reverse mechanics remain unsupported.

## Tester checks

1. Check the live variety allowance after small repeated purchases and large additions. Existing large-capacity accounts should immediately gain the expanded allowance. Store more than 2,048 exact variants, save and reload.
2. Check normal storage scrolling/search and REI recipe transfer with open workstation tabs.
3. Recover a chest, four oak stairs and a pristine iron pickaxe. Inspect all material previews. Confirm a named or damaged tool is retained when recovery is unavailable.
4. Put nine polished andesite in Uncrafting. Shift-recovery should store eight andesite and leave one polished andesite. Fill storage and confirm recovery consumes nothing until enough space is available.
5. Report recipe ID, input/output counts, notice text, GUI scale, versions and repeatable steps. Include logs for crashes.

Exact-source native regression, optional browser API and package-scope receipts are under build/storage-polish-236. Live REI discovery, rendered UI, full installed-pack gameplay and multiplayer still require client testing. Experimental compatibility packs remain deferred and unchanged.

## December main-target delivery

5.6.236-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 98 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The user deferred that sweep and wider book polish to a later update. Live GUI/JEI and multiplayer acceptance remain pending.
