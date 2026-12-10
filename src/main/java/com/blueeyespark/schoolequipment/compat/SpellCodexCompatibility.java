package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Method;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Optional bridge for Spell Codex's second, player-scoped unlock gate.
 *
 * <p>All references are reflective so Spell Codex remains an optional addon. A
 * failed or changed addon API must never prevent Arcane Horizons from loading or
 * completing its own purchase.</p>
 */
public final class SpellCodexCompatibility {
   private static final Logger LOGGER = LoggerFactory.getLogger("Arcane Horizons/Spell Codex");
   private static final String MOD_ID = "specs_irons_spellbooks";
   private static boolean warned;

   private SpellCodexCompatibility() {
   }

   public record ClientStatus(boolean available, boolean discovered, int tier,
                              boolean schoolUnlocked, boolean spellBlacklisted,
                              boolean schoolBlacklisted, long investedXp, long projectedRefund) {
      public static final ClientStatus ABSENT = new ClientStatus(false, false, 0, true, false, false, 0L, 0L);
      public String accessLabel() {
         if (!available) return "";
         if (schoolBlacklisted) return "school excluded by Codex server config";
         if (spellBlacklisted) return "spell excluded by Codex server config";
         if (!schoolUnlocked) return "school locked in Spell Codex";
         if (!discovered) return "not discovered in Spell Codex";
         return "Codex tier " + tier;
      }
   }

   /** Client-only state is accessed by name so this class stays safe on a
    * dedicated server and when Spell Codex is absent or changes its API. */
   public static ClientStatus clientStatus(ResourceLocation schoolId, ResourceLocation spellId) {
      if (schoolId == null || spellId == null || !ModList.get().isLoaded(MOD_ID)) return ClientStatus.ABSENT;
      try {
         ClassLoader loader = SpellCodexCompatibility.class.getClassLoader();
         Class<?> unlocks = Class.forName("com.specs.irons_spellbooks.unlock.ClientUnlockData", false, loader);
         Class<?> config = Class.forName("com.specs.irons_spellbooks.config.ClientModConfigCache", false, loader);
         boolean discovered = (boolean)unlocks.getMethod("isSpellUnlocked", ResourceLocation.class).invoke(null, spellId);
         int tier = ((Number)unlocks.getMethod("getUnlockedTier", ResourceLocation.class).invoke(null, spellId)).intValue();
         boolean schoolUnlocked = (boolean)unlocks.getMethod("isSchoolUnlocked", ResourceLocation.class).invoke(null, schoolId);
         boolean spellBlacklisted = (boolean)config.getMethod("isBlacklisted", ResourceLocation.class).invoke(null, spellId);
         boolean schoolBlacklisted = (boolean)config.getMethod("isSchoolBlacklisted", ResourceLocation.class).invoke(null, schoolId);
         long invested = ((Number)unlocks.getMethod("getXpInvested").invoke(null)).longValue();
         long refund = ((Number)unlocks.getMethod("getProjectedRefund").invoke(null)).longValue();
         return new ClientStatus(true, discovered, tier, schoolUnlocked, spellBlacklisted, schoolBlacklisted, invested, refund);
      } catch (Throwable ignored) {
         return new ClientStatus(true, false, 0, true, false, false, 0L, 0L);
      }
   }

   public static void synchronizeUnlock(ServerPlayer player, ResourceLocation schoolId,
                                        ResourceLocation spellId, int level) {
      if (player == null || schoolId == null || spellId == null || level < 1
         || !ModList.get().isLoaded(MOD_ID)) return;

      try {
         ClassLoader loader = SpellCodexCompatibility.class.getClassLoader();
         Class<?> capabilities = Class.forName(
            "com.specs.irons_spellbooks.unlock.SpellUnlockCapabilities", false, loader);
         Class<?> dataType = Class.forName(
            "com.specs.irons_spellbooks.unlock.SpellUnlockData", false, loader);
         Object data = capabilities.getMethod("get", Player.class).invoke(null, player);
         if (data == null) return;

         Method getTier = dataType.getMethod("getUnlockedTier", ResourceLocation.class);
         Method setTier = dataType.getMethod("setUnlockedTier", ResourceLocation.class, int.class);
         Method setUnlocked = dataType.getMethod("setSpellUnlocked", ResourceLocation.class, boolean.class);
         Method setSchoolUnlocked = dataType.getMethod("setSchoolUnlocked", ResourceLocation.class, boolean.class);
         setSchoolUnlocked.invoke(data, schoolId, true);
         setUnlocked.invoke(data, spellId, true);
         int oldTier = ((Number)getTier.invoke(data, spellId)).intValue();
         setTier.invoke(data, spellId, Math.max(oldTier, level));

         Class<?> networking = Class.forName(
            "com.specs.irons_spellbooks.unlock.UnlockNetworking", false, loader);
         networking.getMethod("syncToPlayer", ServerPlayer.class).invoke(null, player);
      } catch (Throwable problem) {
         if (!warned) {
            warned = true;
            LOGGER.warn("Spell Codex is installed, but its optional unlock bridge could not be applied. "
               + "Arcane Horizons will continue without changing the addon.", problem);
         }
      }
   }
}
