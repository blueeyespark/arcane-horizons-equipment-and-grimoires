package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.ArcaneHorizonsNetwork;
import com.blueeyespark.schoolequipment.network.BindGrimoireBookPacket;
import com.blueeyespark.schoolequipment.network.CycleGrimoirePagePacket;
import com.blueeyespark.schoolequipment.network.RequestGrimoireSnapshotPacket;
import com.blueeyespark.schoolequipment.network.CycleNativeSpellPacket;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

public final class GrimoireKeybinds {
   public static final KeyMapping CYCLE_PAGE = new KeyMapping("key.school_equipment_complements.cycle_page", Type.KEYSYM, 71, "key.categories.school_equipment_complements");
   public static final KeyMapping PREVIOUS_PAGE = new KeyMapping("key.school_equipment_complements.previous_page", Type.KEYSYM, org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_BRACKET, "key.categories.school_equipment_complements");
   public static final KeyMapping BIND_BOOK = new KeyMapping("key.school_equipment_complements.bind_book", Type.KEYSYM, 66, "key.categories.school_equipment_complements");
   public static final KeyMapping OPEN_GRIMOIRE = new KeyMapping("key.school_equipment_complements.open_grimoire", Type.KEYSYM, 72, "key.categories.school_equipment_complements");

   public static final KeyMapping OPEN_STORAGE = new KeyMapping("key.school_equipment_complements.open_storage", Type.KEYSYM, -1, "key.categories.school_equipment_complements");

   @EventBusSubscriber(
      modid = "school_equipment_complements",
      value = {Dist.CLIENT},
      bus = Bus.FORGE
   )
   public static final class Input {
      @SubscribeEvent
      public static void tick(TickEvent.ClientTickEvent event) {
         if (event.phase != Phase.END) return;
         var client = net.minecraft.client.Minecraft.getInstance();
         // Drain presses in menus without activating gameplay shortcuts while typing.
         if (client.player == null || client.getConnection() == null || client.screen != null) {
            while (CYCLE_PAGE.consumeClick()) {} while (PREVIOUS_PAGE.consumeClick()) {} while (BIND_BOOK.consumeClick()) {}
            while (OPEN_GRIMOIRE.consumeClick()) {} while (OPEN_STORAGE.consumeClick()) {}
            return;
         }
         while (PREVIOUS_PAGE.consumeClick()) {
            com.blueeyespark.schoolequipment.grimoire.GrimoireLocator.findMaster(client.player)
               .ifPresent(stack -> ArcaneHorizonsNetwork.CHANNEL.sendToServer(new CycleGrimoirePagePacket(GrimoireData.bookId(stack),-1)));
         }
         while (OPEN_STORAGE.consumeClick()) {
            com.blueeyespark.schoolequipment.grimoire.GrimoireLocator.findMaster(client.player)
               .ifPresentOrElse(stack -> client.setScreen(new BookStorageScreen(null, GrimoireData.bookId(stack))),
                  () -> client.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Carry or equip your Master Grimoire to open Storage & Workshop."), true));
         }
         if (event.phase == Phase.END) {
            while(GrimoireKeybinds.CYCLE_PAGE.consumeClick()) {
               net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
               if (minecraft.player != null) {
                  com.blueeyespark.schoolequipment.grimoire.GrimoireLocator.findMaster(minecraft.player)
                     .ifPresent(stack -> ArcaneHorizonsNetwork.CHANNEL.sendToServer(new CycleGrimoirePagePacket(GrimoireData.bookId(stack),1)));
               }
            }
         }

         if (event.phase == Phase.END) {
            while(GrimoireKeybinds.BIND_BOOK.consumeClick()) {
               ArcaneHorizonsNetwork.CHANNEL.sendToServer(new BindGrimoireBookPacket());
            }
         }

         if (event.phase == Phase.END) {
            while(GrimoireKeybinds.OPEN_GRIMOIRE.consumeClick()) {
               net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
               if (minecraft.player != null) {
                  com.blueeyespark.schoolequipment.grimoire.GrimoireLocator.findMaster(minecraft.player)
                     .ifPresent(stack -> ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestGrimoireSnapshotPacket(GrimoireData.bookId(stack), true)));
               }
            }
         }

      }
   }

   @EventBusSubscriber(
      modid = "school_equipment_complements",
      value = {Dist.CLIENT},
      bus = Bus.MOD
   )
   public static final class Registration {
      @SubscribeEvent
      public static void register(RegisterKeyMappingsEvent event) {
         event.register(GrimoireKeybinds.CYCLE_PAGE);
         event.register(GrimoireKeybinds.PREVIOUS_PAGE);
         event.register(GrimoireKeybinds.BIND_BOOK);
         event.register(GrimoireKeybinds.OPEN_GRIMOIRE);
         event.register(GrimoireKeybinds.OPEN_STORAGE);
      }
   }
}
