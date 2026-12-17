package com.blueeyespark.schoolequipment.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

public final class ModCreativeTabs {
   private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "school_equipment_complements");

   private ModCreativeTabs() {
   }

   public static void register(IEventBus bus) {
      TABS.register(bus);
   }

   static {
      TABS.register("sec_items", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.school_equipment_complements.sec_items")).icon(() -> ((Item)ModItems.STORMBOUND_CODEX.get()).getDefaultInstance()).displayItems((parameters, output) -> {
            output.accept((ItemLike)ModItems.STORMBOUND_CODEX.get());
            output.accept((ItemLike)ModItems.FORBIDDEN_GRIMOIRE.get());
            output.accept((ItemLike)ModItems.ELDRITCH_HELMET.get());
            output.accept((ItemLike)ModItems.ELDRITCH_CHESTPLATE.get());
            output.accept((ItemLike)ModItems.ELDRITCH_LEGGINGS.get());
            output.accept((ItemLike)ModItems.ELDRITCH_BOOTS.get());
            output.accept((ItemLike)ModItems.ACCESSORY_SLOT_UPGRADE.get());
            output.accept((ItemLike)ModItems.MASTER_GRIMOIRE.get());
            // The large 361-state Arcane Glyph is an internal generated
            // floor marker, not a separate chalk tool. Keep its registered
            // BlockItem ID for existing worlds, but do not expose it as a
            // misleading creative inventory item. Players draw with chalk.
            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ITEMS.getEntries()
                .stream()
                .filter(item -> !item.getId().getPath().equals("arcane_glyph"))
                .forEach(item -> output.accept(item.get()));
            ModItems.INSIGHT_CRYSTALS.forEach(crystal -> output.accept((ItemLike)crystal.get()));
         }).build());
   }
}
