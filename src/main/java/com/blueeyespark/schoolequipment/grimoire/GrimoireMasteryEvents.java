package com.blueeyespark.schoolequipment.grimoire;

import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Records every valid Iron's spell cast while a Master Grimoire is available.
 *
 * Addons are deliberately discovered through Iron's registry/event API.  No
 * addon class is linked here, so every addon remains optional.  Casting from
 * an addon book or scroll reveals the inscription and advances study, while
 * mastery is only awarded when the Master Grimoire itself performed the cast.
 */
public final class GrimoireMasteryEvents {
   private record SelectedSource(UUID bookId, ResourceLocation school, ResourceLocation spell, long startedAt) {}
   private static final Map<UUID, SelectedSource> SELECTED_SOURCES = new HashMap<>();
   private GrimoireMasteryEvents() {}

   /** Iron has not assigned the current MagicData casting item at this point.
    * Its spell selection is already valid, so retain the actual supplying book. */
   public static void onSpellPreCast(SpellPreCastEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) return;
      SELECTED_SOURCES.remove(player.getUUID());
      if (event.getCastSource() != CastSource.SPELLBOOK || event.getSchoolType() == null) return;
      ResourceLocation spell = ResourceLocation.tryParse(event.getSpellId());
      ResourceLocation school = event.getSchoolType().getId();
      if (spell == null || school == null) return;
      ItemStack supplier = GrimoireCastSource.selectedMaster(player, event.getCastSource(), school, spell);
      UUID bookId = null;
      if (!supplier.isEmpty()) {
         bookId = GrimoireData.bookId(supplier);
         GrimoireData.persistBookId(supplier, bookId);
      }
      // Retain negative evidence too: switching the wheel during a foreign-book
      // cast must not credit a Master selected only after that cast began.
      SELECTED_SOURCES.put(player.getUUID(), new SelectedSource(bookId, school, spell, player.level().getGameTime()));
   }

   public static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
      SELECTED_SOURCES.remove(event.getEntity().getUUID());
   }

   public static void onSpellCast(SpellOnCastEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) return;
      SelectedSource selected = SELECTED_SOURCES.remove(player.getUUID());
      ResourceLocation spell = ResourceLocation.tryParse(event.getSpellId());
      ResourceLocation school = event.getSchoolType() == null ? null : event.getSchoolType().getId();
      if (spell == null || school == null) return;
      var registered = SpellRegistry.getSpell(spell);
      if (!GrimoireCatalog.valid(registered, school)) return;

      MagicData magic = MagicData.getPlayerMagicData(player);
      ItemStack sourceMaster = GrimoireCastSource.findMaster(player, magic.getPlayerCastingItem(),
         magic.getCastingEquipmentSlot(), event.getCastSource(), school, spell);
      long elapsed = selected == null ? -1 : player.level().getGameTime() - selected.startedAt();
      if (event.getCastSource() == CastSource.SPELLBOOK && selected != null
         && selected.school().equals(school) && selected.spell().equals(spell)
         && elapsed >= 0 && elapsed <= Math.max(200L, (long)magic.getCastDuration() + 20L)
         && GrimoireCastSource.isHandCastingTool(player, magic.getPlayerCastingItem(), magic.getCastingEquipmentSlot())) {
         sourceMaster = selected.bookId() == null ? ItemStack.EMPTY
            : GrimoireLocator.findMaster(player, selected.bookId()).orElse(ItemStack.EMPTY);
         if (!sourceMaster.isEmpty() && GrimoireData.spellLevel(sourceMaster, school, spell) <= 0)
            sourceMaster = ItemStack.EMPTY;
      }
      boolean castFromMaster = !sourceMaster.isEmpty();
      ItemStack master = castFromMaster ? sourceMaster : GrimoireLocator.findMaster(player).orElse(ItemStack.EMPTY);
      if (master.isEmpty()) return;
      // Curios stacks do not receive Item#inventoryTick. Persist their identity
      // before counters change so the client can address the same physical book.
      GrimoireData.persistBookId(master, GrimoireData.bookId(master));

      boolean newlyDiscovered = GrimoireData.discoverSpell(master, school, spell);
      com.blueeyespark.schoolequipment.research.FieldResearchEvents.spellAction(player, spell, newlyDiscovered);
      com.blueeyespark.schoolequipment.research.ResearchLedger.record(player,
         newlyDiscovered ? com.blueeyespark.schoolequipment.research.ResearchLedger.Domain.DISCOVERY
            : com.blueeyespark.schoolequipment.research.ResearchLedger.Domain.CASTING,
         newlyDiscovered ? "spell_discovered" : "spell_cast", spell, castFromMaster ? 1 : 0,
         (castFromMaster ? "Cast through Master Grimoire" : "Observed through a compatible casting source")
            + "; source=" + event.getCastSource() + "; slot=" + magic.getCastingEquipmentSlot()
            + "; item=" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(magic.getPlayerCastingItem().getItem()));
      if (GrimoireData.activeSchool(master) == null) GrimoireData.setActiveSchool(master, school);

      if (castFromMaster) {
         GrimoireData.recordCast(master, school, spell);
      }

      int castLevel = Math.max(registered.getMinLevel(), event.getOriginalSpellLevel());
      int study = InsightEconomy.castStudyValue(registered, castLevel);
      int earned = GrimoireData.recordInsightCast(master, player.level().getGameTime(), study);
      GrimoireData.touch(master);
      com.blueeyespark.schoolequipment.network.GrimoireSync.send(player, master, false);
      if (earned > 0) {
         player.displayClientMessage(net.minecraft.network.chat.Component.literal("Spell study complete: +" + earned + " Insight").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE), true);
      } else if (newlyDiscovered) {
         player.displayClientMessage(net.minecraft.network.chat.Component.literal("Master Grimoire revealed " + registered.getDisplayName(player).getString() + ". Purchase it with Insight to cast it.").withStyle(net.minecraft.ChatFormatting.GREEN), true);
      }
   }
}
