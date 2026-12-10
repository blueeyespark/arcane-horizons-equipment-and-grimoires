package com.blueeyespark.schoolequipment.loot;

import com.blueeyespark.schoolequipment.registry.ModLootEntries;
import com.google.gson.*;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** Keep a native reward optional across Iron versions without replacing missing items. */
public final class OptionalNativeItemLootEntry extends LootPoolSingletonContainer {
    private final ResourceLocation itemId;

    private OptionalNativeItemLootEntry(ResourceLocation id, int weight, int quality,
            LootItemCondition[] conditions, LootItemFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.itemId = id;
    }

    @Override public LootPoolEntryType getType() { return ModLootEntries.OPTIONAL_NATIVE_ITEM.get(); }

    @Override protected void createItemStack(Consumer<ItemStack> output, LootContext context) {
        BuiltInRegistries.ITEM.getOptional(itemId).filter(item -> item != Items.AIR)
                .ifPresent(item -> output.accept(new ItemStack(item)));
    }

    public static final class Serializer extends LootPoolSingletonContainer.Serializer<OptionalNativeItemLootEntry> {
        @Override public void serializeCustom(JsonObject json, OptionalNativeItemLootEntry entry,
                JsonSerializationContext context) {
            super.serializeCustom(json, entry, context);
            json.addProperty("name", entry.itemId.toString());
        }

        @Override protected OptionalNativeItemLootEntry deserialize(JsonObject json,
                JsonDeserializationContext context, int weight, int quality,
                LootItemCondition[] conditions, LootItemFunction[] functions) {
            String name = GsonHelper.getAsString(json, "name");
            ResourceLocation id = name.length() <= 256 ? ResourceLocation.tryParse(name) : null;
            if (id == null) throw new JsonSyntaxException("Invalid optional native item ID");
            return new OptionalNativeItemLootEntry(id, weight, quality, conditions, functions);
        }
    }
}
