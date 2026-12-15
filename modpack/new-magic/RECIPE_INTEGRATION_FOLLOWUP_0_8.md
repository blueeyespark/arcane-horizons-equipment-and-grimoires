# Recipe integration follow-up — identified during 0.8 review

The previous 0.7 loading repair passed startup but did not claim all recipe or gameplay coverage. The 0.8 review compared production recipe diagnostics with that exact baseline.

Baseline: 59 unique recipe diagnostics. Current: 55. New diagnostics introduced by this installed batch: 0. Prior diagnostics resolved by supplying themed partners: 4.

Arcanist’s Equipage was held; the Galosphere 1.5.1 pin and Born in Chaos partner address the rejected trial inputs’ additional missing ingredients. Remaining baseline recipe integrations need a separate source-owned repair or reviewed partner selection. They are tracked as future work rather than treated as completed casting/crafting acceptance.

## Remaining baseline diagnostics

- `dungeons_and_combat:cobalt_dagger_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:cobalt_ingot'`
- `dungeons_and_combat:cobalt_greataxe_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:cobalt_ingot'`
- `dungeons_and_combat:cobalt_long_sword_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:cobalt_ingot'`
- `dungeons_and_combat:cobalt_shield_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:cobalt_ingot'`
- `dungeons_and_combat:crystal_fist_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:crystal_smithing_template'`
- `dungeons_and_combat:crystal_greatsword_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:crystal_smithing_template'`
- `dungeons_and_combat:crystal_lance_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:crystal_smithing_template'`
- `dungeons_and_combat:crystal_shield_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:crystal_smithing_template'`
- `dungeons_and_combat:light_upgrade_blazing_halberd: com.google.gson.JsonSyntaxException: Unknown item 'dungeons_and_combat:deleted_mod_element'`
- `dungeons_and_combat:light_upgrade_molten_bone_greatsword: com.google.gson.JsonSyntaxException: Unknown item 'dungeons_and_combat:deleted_mod_element'`
- `dungeons_and_combat:neptunium_boots: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_boots'`
- `dungeons_and_combat:neptunium_chestplate: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_chestplate'`
- `dungeons_and_combat:neptunium_dagger_recipe: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_ingot'`
- `dungeons_and_combat:neptunium_greatanchor_recipe: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_ingot'`
- `dungeons_and_combat:neptunium_helmet: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_helmet'`
- `dungeons_and_combat:neptunium_leggings: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_leggings'`
- `dungeons_and_combat:neptunium_shield_recipe: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_ingot'`
- `dungeons_and_combat:neptunium_trident_recipe: com.google.gson.JsonSyntaxException: Unknown item 'aquaculture:neptunium_ingot'`
- `dungeons_and_combat:tin_dagger_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:tin_ingot'`
- `dungeons_and_combat:tin_greathammer_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:tin_ingot'`
- `dungeons_and_combat:tin_mace_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:tin_ingot'`
- `dungeons_and_combat:tin_shield_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:tin_ingot'`
- `dungeons_and_combat:wulfrum_greatsword_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:wulfrum_ingot'`
- `dungeons_and_combat:wulfrum_rapier_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:wulfrum_ingot'`
- `dungeons_and_combat:wulfrum_shield_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:wulfrum_ingot'`
- `dungeons_and_combat:wulfrum_uchigatana_recipe: com.google.gson.JsonSyntaxException: Unknown item 'tohiro_ores:wulfrum_ingot'`
- `irons_restrictions:ancient_upgrade: com.google.gson.JsonSyntaxException: Unknown item 'forbidden_tiers:ancient_ink'`
- `irons_restrictions:mythic_upgrade: com.google.gson.JsonSyntaxException: Unknown item 'forbidden_tiers:mythic_ink'`
- `irons_spellbooks:possession_scroll: com.google.gson.JsonSyntaxException: Invalid or unsupported recipe type 'irons_spellbooks:scroll_forge'`
- `irons_spellbooks:puppeteer_dominion_scroll: com.google.gson.JsonSyntaxException: Invalid or unsupported recipe type 'irons_spellbooks:scroll_forge'`
- `irons_spellbooks:soul_sever_scroll: com.google.gson.JsonSyntaxException: Invalid or unsupported recipe type 'irons_spellbooks:scroll_forge'`
- `isa:items/2x_hazenstuff_chlorophyte: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:chlorophyte_ingot'`
- `isa:items/2x_hazenstuff_cosmic_gold: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:cosmic_gold_ingot'`
- `isa:items/2x_hazenstuff_demonite: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:demonite_ingot'`
- `isa:items/2x_hazenstuff_dreadsteel: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:dreadsteel_ingot'`
- `isa:items/2x_hazenstuff_hallowed: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:hallowed_ingot'`
- `isa:items/2x_hazenstuff_rose_gold: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:rose_gold_ingot'`
- `isa:items/2x_isac_emberstained_netherite: com.google.gson.JsonSyntaxException: Unknown item 'apprenticecodex:emberstained_netherite_ingot'`
- `isa:items/2x_isac_spellstained_arcane: com.google.gson.JsonSyntaxException: Unknown item 'apprenticecodex:spellstained_arcane_ingot'`
- `isa:items/2x_isac_spellstained_diamond: com.google.gson.JsonSyntaxException: Unknown item 'apprenticecodex:spellstained_diamond'`
- `isa:items/2x_traveloptics_hullbraker: com.google.gson.JsonSyntaxException: Unknown item 'traveloptics:hullbraker_steel'`
- `isa:items/2x_twilightforest_steeleaf: com.google.gson.JsonSyntaxException: Unknown item 'twilightforest:steeleaf'`
- `isa:items/equip_isb_claymore: com.google.gson.JsonSyntaxException: Unknown item 'irons_spellbooks:iron_ingot'`
- `isa:items/ore_hazenstuff_chlorophyte: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:chlorophyte_ingot'`
- `isa:items/ore_hazenstuff_cosmic_gold: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:cosmic_gold_ingot'`
- `isa:items/ore_hazenstuff_demonite: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:demonite_ingot'`
- `isa:items/ore_hazenstuff_dreadsteel: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:dreadsteel_ingot'`
- `isa:items/ore_hazenstuff_hallowed: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:hallowed_ingot'`
- `isa:items/ore_hazenstuff_rose_gold: com.google.gson.JsonSyntaxException: Unknown item 'hazennstuff:rose_gold_ingot'`
- `possession_addon:possession_scroll: com.google.gson.JsonSyntaxException: Invalid or unsupported recipe type 'irons_spellbooks:scroll_forge'`
- `possession_addon:puppeteer_dominion_scroll: com.google.gson.JsonSyntaxException: Invalid or unsupported recipe type 'irons_spellbooks:scroll_forge'`
- `possession_addon:soul_sever_scroll: com.google.gson.JsonSyntaxException: Invalid or unsupported recipe type 'irons_spellbooks:scroll_forge'`
- `spirit_mediumship_spell:alexscaves/summoned_alexcaves_atlatitan: com.google.gson.JsonParseException: Too many ingredients for shapeless recipe. The maximum is 9`
- `spirit_mediumship_spell:goetyawaken/sorcerer_iron_2: com.google.gson.JsonParseException: Too many ingredients for shapeless recipe. The maximum is 9`
- `tempest_almanac:wind_staff_from_lightning: com.google.gson.JsonSyntaxException: Unknown item 'minecraft:breeze_rod'`
