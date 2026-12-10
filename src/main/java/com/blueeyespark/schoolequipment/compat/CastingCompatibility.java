package com.blueeyespark.schoolequipment.compat;

import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Optional bridges for addons that replace Iron's normal casting entry path. */
public final class CastingCompatibility {
   private static final Logger LOGGER = LoggerFactory.getLogger("Arcane Horizons/Casting Compatibility");
   private static final Set<SpellPreCastEvent> MARKED_BY_US =
      Collections.newSetFromMap(new IdentityHashMap<>());
   private static Method actionbarIsMarked;
   private static Method actionbarMark;
   private static Method actionbarClear;
   private static boolean actionbarReflectionAttempted;

   private CastingCompatibility() {}

   /** Called after Forge has loaded common configs. */
   public static void configureOptionalAddons() {
      if (!ArcaneHorizonsConfig.DISABLE_STONES_REAGENT_GATE.get()
         || !ModList.get().isLoaded("stones_irons_bridge")) return;
      try {
         Class<?> config = Class.forName("net.stones_irons_bridge.config.BridgeServerConfig");
         Field useReagents = config.getField("useReagents");
         useReagents.setBoolean(null, false);
         LOGGER.info("Disabled Stones x Iron's reagent casting gate; other bridge features remain enabled");
      } catch (Throwable problem) {
         LOGGER.warn("Could not disable the optional Stones reagent casting gate", problem);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void beforeSpellGate(SpellPreCastEvent event) {
      if (!ArcaneHorizonsConfig.NORMAL_IRON_CASTING_WITH_SPECS.get()
         || event.getCastSource() != CastSource.SPELLBOOK
         || !ModList.get().isLoaded("specs_irons_spellbooks")
         || !ModList.get().isLoaded("spell_actionbar")) return;
      try {
         resolveActionbarGate();
         Player player = event.getEntity();
         if (actionbarIsMarked == null || (boolean)actionbarIsMarked.invoke(null, player)) return;
         actionbarMark.invoke(null, player, event.getSpellLevel());
         MARKED_BY_US.add(event);
      } catch (Throwable problem) {
         LOGGER.debug("Optional Spell Actionbar bridge was unavailable", problem);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public static void afterSpellGate(SpellPreCastEvent event) {
      if (!MARKED_BY_US.remove(event)) return;
      try {
         if (actionbarClear != null) actionbarClear.invoke(null, event.getEntity());
      } catch (Throwable problem) {
         LOGGER.debug("Could not clear the temporary Spell Actionbar cast marker", problem);
      }
   }

   private static synchronized void resolveActionbarGate() throws ReflectiveOperationException {
      if (actionbarReflectionAttempted) return;
      actionbarReflectionAttempted = true;
      Class<?> gate = Class.forName("com.these.spellactionbar.ActionbarCastGate");
      actionbarIsMarked = gate.getMethod("isMarked", Player.class);
      actionbarMark = gate.getMethod("mark", Player.class, int.class);
      actionbarClear = gate.getMethod("clear", Player.class);
   }
}
