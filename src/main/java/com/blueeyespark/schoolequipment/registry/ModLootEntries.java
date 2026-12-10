package com.blueeyespark.schoolequipment.registry;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.loot.OptionalNativeItemLootEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModLootEntries {
    public static final DeferredRegister<LootPoolEntryType> TYPES =
            DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, ArcaneHorizons.MODID);
    public static final RegistryObject<LootPoolEntryType> OPTIONAL_NATIVE_ITEM = TYPES.register(
            "optional_native_item", () -> new LootPoolEntryType(new OptionalNativeItemLootEntry.Serializer()));
    private ModLootEntries() {}
}
