package com.blueeyespark.schoolequipment.policy;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class MedievalEquipmentLootModifier extends LootModifier {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> TYPES =
        DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ArcaneHorizons.MODID);
    public static final Supplier<Codec<MedievalEquipmentLootModifier>> CODEC = Suppliers.memoize(() ->
        RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, MedievalEquipmentLootModifier::new)));
    static { TYPES.register("medieval_equipment", CODEC); }
    public MedievalEquipmentLootModifier(LootItemCondition[] conditions) { super(conditions); }
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generated, LootContext context) {
        var rule = MedievalEquipmentPolicy.serverSnapshot();
        generated.removeIf(stack -> MedievalEquipmentPolicy.isBlocked(stack, rule));
        return generated;
    }
    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }
}
