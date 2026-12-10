# Buyback review of both full test packs

This is a read-only review of all active jar files in the two requested profiles, bundled jar resources, vanilla 1.20.1 resources, item models/translations, item tags, recipe inputs/outputs, loot outputs and configured custom trades. Each jar has a SHA-256 manifest. Each candidate ID has a CSV row with its evidence, source, tags, recommendation and conversion warnings.

**These are static item candidates, not a claim that every resource ID is a registered item.** Model variants, conditionally enabled integrations and unregistered references appear in assets. Actual live ItemStack capabilities, loaded recipe conditions, resource priority, world datapacks, dynamic items and NBT variants still require loaded-pack checks. No user saves, active pack files, pricing or mod jars were changed.

| Pack | Active mod jars | Static candidate IDs | Recipe definitions examined | Candidate conversions increasing output count |
|---|---:|---:|---:|---:|
| magic play test | 299 | 31,161 | 29,304 | 1,219 |
| yay  test pack | 154 | 23,885 | 22,139 | 1,375 |

Counts include vanilla resource references in each pack. Shared jars and IDs are not unique between profiles; see VALIDATION.json. Custom recipe types are inspected for references, not interpreted as equivalent to vanilla crafting. Output-count increases are **not proof of a repeatable profit loop**; catalysts, fuel, durability, chances and native currencies matter.

## What belongs in Buyback

| Group | Decision | Valuation approach |
|---|---|---|
| Rotten flesh, bones, string, ordinary mob drops | Accept | Keep the modest 1 Insight/item fallback already built. Renewable does not mean forbidden. |
| Ordinary blocks, plants, crops, basic food, decorative items | Accept | Keep baseline; high-yield crafted outputs and farmable blocks should not get rarity premiums. |
| Ingots, nuggets, gems, dusts, raw metals and compressed blocks | Accept, but calibrate richer prices together | Do not assign values independently. Account for packing/unpacking and every available alternative recipe. Fractional per-item values would require a clearly displayed batch sale mechanic; current sale is one item. |
| Weapons and armor | Accept under equipment rules | Existing durability/enchantment/catalog salvage and receipt precedence remain appropriate. Recipes must be considered before increasing these values. |
| Mod currencies and banking cards | No generic currency conversion | Six Numismatics coin denominations and banking/identity cards need explicit integration. A bank card is not worth only its blank physical item. Draft exclusions supplied separately. |
| Backpacks, disks/cells, filled tanks, charged/linked storage items | Inspect native state first | Never value stored belongings, fluids, energy or bank balance as a blank one-point item. Generic inventory handler checks already block many containers; other native storage APIs still require confirmation. |
| Keys, research records, quest objects, unique artifacts, scroll/book variants | Review individually | No automatic high price from a name or rarity. Many carry progress or unique data; some are ordinary saleable gear. Static flags are a review queue, not an automatic denylist. |
| Creative/operator/debug objects | Exclude from ordinary economy | Command blocks, barrier, jigsaw, structure controls, debug stick and similar operator objects should not mint Insight. Draft explicit exclusions supplied; no broad substring rule installed. |

## Concrete findings that affect prices

1. **ProjectE, Magic Play Test:** `data/projecte/recipes/conversions/gold_ingot_to_iron_ingot.json` yields 8 iron ingots from gold plus the Philosopher's Stone. `diamond_to_gold_ingot.json` yields 4 gold ingots from diamond plus that catalyst. Illustratively, any suggested iron payout of X implies a comparison with 8X for gold and 32X for diamond along these paths, before other recipes and native catalyst handling. This is a conversion constraint, not an endorsed final price or a guaranteed Insight profit loop.
2. **Vanilla packing:** metal/gem blocks can unpack into multiple units. A block and an ingot both receiving 1 Insight is a conservative fallback, not a complete material valuation system. Raising just one side would be misleading. Nuggets and other cheap units also expose the limits of integer-only single-item prices.
3. **Yay configured trades:** `config/custom trades/armorer.json` includes an offer of 3 dirt for 1 cobblestone. It also has native emerald/metal trades. Those terms affect acquisition cost; emeralds must not silently be treated as Insight. These are configured definitions; the effective loaded trade list still needs confirmation.
4. **Numismatics, Yay:** `spur`, `bevel`, `sprocket`, `cog`, `crown` and `sun` are coin items. The installed language data describes bank cards as links to a bank account and ID cards as access permissions. A generic low quote does not understand those semantics.
5. **Pack scripts:** Magic Play Test's three KubeJS example scripts only contain example logging; no item/recipe changes were found in those files. The scanned global datapack folders are empty. World-local datapacks were deliberately not opened or edited.

## Four parse failures retained for review

- Magic: Geomancy Plus `data/gtbcs_geomancy_plus/loot_tables/chests/test.json` is empty/invalid JSON.
- Magic: Shoulder Surfing `assets/shouldersurfing/lang/en_us.json` contains an invalid control character under strict JSON parsing.
- Yay: Create More Additions `data/createaddition/recipes/mixing/electrum.json` fails strict JSON parsing.
- Yay: TFMG `data/forge/tags/items/buckets/sulfuric_acid.json` is empty/invalid JSON.

These findings are not a claim that the game necessarily crashes: conditions, loader handling and client-only data matter. The source mods were not modified. Exact parser diagnostics are in each pack's parse_errors.json.

## Deliverables and remaining validation

- `magic_play_test/item_review.csv` and `yay__test_pack/item_review.csv`: one recommendation row per static candidate, with evidence and sources.
- `recipe_evidence.json`: all parsed recipes and exact definitions, including custom types and conditional metadata.
- `recipe_amplification.json`: exact standard crafting recipes with greater output counts than ingredient slots; no assumed reusable loop.
- `configured_trades.json`, `namespace_totals.csv`, `jar_manifest.json`, `summary.json`: coverage and native trade evidence.
- `PROPOSED_buyback_excluded_NOT_INSTALLED.json`: exact reviewed currency/card/operator candidates, optional IDs; outside all active resources.

Build 5.6.190 remains installed. The ordinary floor already accepts most ordinary registered items; these scan classifications do not secretly alter it. Before installing richer prices, obtain effective full-pack registry/recipe quotes, check native container/currency variants, compare purchase prices and receipt refunds, then exercise real sale transactions. Do not advertise every static candidate as live-tested or these provisional suggestions as final balanced prices.
