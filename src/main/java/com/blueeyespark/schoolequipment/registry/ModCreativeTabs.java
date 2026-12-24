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
            // The writing toolkit belongs together in Creative, separate
            // from the runestones and internal worldgen blocks.
            output.accept(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ARCANE_CHALK.get());
            output.accept(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.INFUSED_CHALK.get());
            output.accept(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ANCIENT_CHALK.get());
            output.accept(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ARCANE_BRUSH.get());
            // Wind has a verified dedicated rune item in the original
            // wind_spellbooks 1.0.3 JAR. Hide its OPTIONAL runestone when
            // that addon is absent, but leave the ID registered for save safety.
            if (net.minecraftforge.fml.ModList.get().isLoaded("wind_spellbooks"))
                output.accept(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.WIND_RUNESTONE_ITEM.get());
            // The large 361-state floor glyph is internal: keep its BlockItem
            // registry identity for old saves, not as another creative item.
            // Skip the tools already added above so no duplicates appear.
            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ITEMS.getEntries()
                .stream()
                .filter(item -> !java.util.Set.of("arcane_glyph", "arcane_chalk",
                        "infused_chalk", "ancient_chalk", "arcane_brush", "wind_runestone")
                        .contains(item.getId().getPath()))
                .forEach(item -> output.accept(item.get()));
            ModItems.INSIGHT_CRYSTALS.forEach(crystal -> output.accept((ItemLike)crystal.get()));
         }).build());
   }
}
