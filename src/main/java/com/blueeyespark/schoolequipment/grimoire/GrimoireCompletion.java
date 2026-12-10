package com.blueeyespark.schoolequipment.grimoire;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/** One-time, server-authoritative archive completion feedback. */
public final class GrimoireCompletion {
   private GrimoireCompletion() {}

   public static boolean celebrateIfComplete(ServerPlayer player, ItemStack master, ResourceLocation school) {
      var entries = GrimoireCatalog.entries(master, school);
      if (entries.isEmpty() || entries.stream().anyMatch(entry -> !entry.learned())) return false;
      if (!GrimoireData.markSchoolCompletionCelebrated(master, school)) return false;
      String name = school.getPath().replace('_', ' ');
      player.displayClientMessage(Component.literal("Archive completed: " + title(name) + " — every inscription is now castable.")
         .withStyle(ChatFormatting.GOLD), false);
      player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.15F);
      return true;
   }

   private static String title(String value) {
      StringBuilder result = new StringBuilder();
      for (String word : value.split(" ")) {
         if (!result.isEmpty()) result.append(' ');
         result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
      }
      return result.toString();
   }
}
