package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import io.redspace.ironsspellbooks.item.armor.ExtendedArmorMaterials;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

/** Register fixtures during the real lifecycle; never unfreeze a live registry for tests. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NativeEquipmentFixtures {
    public static final ResourceLocation BOOK = new ResourceLocation("ah_native_fixture", "book");
    public static final ResourceLocation ARMOR = new ResourceLocation("ah_native_fixture", "armor");
    private NativeEquipmentFixtures() {}
    @SubscribeEvent public static void register(RegisterEvent event) {
        if (net.minecraftforge.fml.loading.FMLEnvironment.production || System.getProperty("forge.enabledGameTestNamespaces") == null) return;
        event.register(ForgeRegistries.Keys.ITEMS, helper -> {
            helper.register(BOOK, new NativeSpellBook(12, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC))
                .withSpellbookBonuses(new SpellbookBonus(() -> Attributes.LUCK, 2, AttributeModifier.Operation.ADDITION),
                    new SpellbookBonus(() -> Attributes.ARMOR, .125, AttributeModifier.Operation.MULTIPLY_BASE)));
            helper.register(ARMOR, new NativeImbuableArmorItem(ExtendedArmorMaterials.SHADOWWALKER, ArmorItem.Type.CHESTPLATE,
                new Item.Properties().stacksTo(1).fireResistant()) {
                public software.bernie.geckolib.renderer.GeoArmorRenderer<?> supplyRenderer() { return null; }
            });
        });
    }
}
