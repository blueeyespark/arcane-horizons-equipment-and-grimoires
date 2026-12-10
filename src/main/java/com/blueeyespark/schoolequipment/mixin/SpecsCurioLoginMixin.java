package com.blueeyespark.schoolequipment.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Specs checks packed spellbooks while Curios restores a player's saved slots.
 * At that point ServerPlayer.connection is not assigned yet, so its denial
 * message crashes player deserialization. Keep the denial itself, but delay the
 * informational message until an actual, connected in-game equip attempt.
 */
@Pseudo
@Mixin(targets = "com.specs.irons_spellbooks.gear.SpellGearEvents", remap = false)
public abstract class SpecsCurioLoginMixin {
   @Redirect(
      method = "onCurioCanEquip",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerPlayer;m_5661_(Lnet/minecraft/network/chat/Component;Z)V",
         remap = false
      ),
      require = 0
   )
   private static void sec$messageOnlyAfterLogin(ServerPlayer player, Component message, boolean actionBar) {
      if (player.connection != null) {
         player.displayClientMessage(message, actionBar);
      }
   }

   // ForgeGradle's development runtime uses Mojang names while the shipped
   // Specs JAR invokes the SRG name above. Supporting both lets GameTest prove
   // the guard and keeps the production patch independent of a refmap.
   @Redirect(
      method = "onCurioCanEquip",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerPlayer;displayClientMessage(Lnet/minecraft/network/chat/Component;Z)V",
         remap = false
      ),
      require = 0
   )
   private static void sec$messageOnlyAfterLoginDev(ServerPlayer player, Component message, boolean actionBar) {
      if (player.connection != null) {
         player.displayClientMessage(message, actionBar);
      }
   }
}
