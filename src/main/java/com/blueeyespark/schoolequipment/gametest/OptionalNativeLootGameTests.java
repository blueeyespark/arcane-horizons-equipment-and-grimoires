package com.blueeyespark.schoolequipment.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class OptionalNativeLootGameTests {
    @GameTest(template="empty") public static void optionalRewardsKeepNativeFunctionsAndMissingItemsSafe(GameTestHelper h) {
        var gson = Deserializers.createLootTableSerializer().create();
        String json = """
            {"pools":[
              {"rolls":1,"entries":[{"type":"school_equipment_complements:optional_native_item",
               "name":"irons_spellbooks:absent_compatibility_test_reward"}]},
              {"rolls":1,"entries":[{"type":"school_equipment_complements:optional_native_item",
               "name":"minecraft:diamond","functions":[{"function":"minecraft:set_count","count":3}]}]}
            ]}
            """;
        LootTable table = net.minecraftforge.common.ForgeHooks.loadLootTable(gson,
                new ResourceLocation("school_equipment_complements", "compat_optional_test"),
                com.google.gson.JsonParser.parseString(json), true);
        String saved = gson.toJson(table);
        h.assertTrue(saved.contains("absent_compatibility_test_reward"), "Missing ID was lost on round trip");
        var params = new LootParams.Builder(h.getLevel()).create(LootContextParamSets.EMPTY);
        var drops = net.minecraftforge.common.ForgeHooks.loadLootTable(gson,
                new ResourceLocation("school_equipment_complements", "compat_optional_roundtrip"),
                com.google.gson.JsonParser.parseString(saved), true).getRandomItems(params, 42L);
        h.assertTrue(drops.size() == 1 && drops.get(0).is(Items.DIAMOND) && drops.get(0).getCount() == 3,
                "Missing reward suppressed the table or native count function changed");
        h.succeed();
    }

    @GameTest(template="empty") public static void cryptLootLoadsOnInstalledIronVersion(GameTestHelper h) {
        var id = new ResourceLocation("irons_spellbooks", "chests/catacombs/crypt_loot");
        var data = h.getLevel().getServer().getLootData();
        h.assertTrue(data.getKeys(LootDataType.TABLE).contains(id), "Crypt loot failed to load");
        h.assertTrue(data.getElement(new LootDataId<>(LootDataType.TABLE, id)) != LootTable.EMPTY,
                "Crypt loot was replaced by an empty table");
        h.succeed();
    }
}
