package com.blueeyespark.schoolequipment.grimoire;

import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.item.ISpellbook;
import io.redspace.ironsspellbooks.item.CastingItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Resolves the physical source of an Iron cast-key or quick-cast invocation. */
public final class GrimoireCastSource {
   private GrimoireCastSource() {}

   public static ItemStack findMaster(Player player, ItemStack castingItem, String equipmentSlot,
                                     CastSource source, ResourceLocation school, ResourceLocation spell) {
      if (source != CastSource.SPELLBOOK || school == null || spell == null) return ItemStack.EMPTY;
      // Direct item-use supplies the stack. Cast-key and quick-cast supply EMPTY
      // and put the authoritative source in MagicData#getCastingEquipmentSlot.
      if (castingItem != null && GrimoireLocator.isMaster(castingItem)) {
         return owned(GrimoireLocator.findMaster(player, GrimoireData.bookId(castingItem))
            .orElse(ItemStack.EMPTY), school, spell);
      }
      if (equipmentSlot != null && !equipmentSlot.isBlank()) {
         if (isHandCastingTool(player, castingItem, equipmentSlot)) {
            return selectedMaster(player, source, school, spell);
         }
         return owned(stackAt(player, equipmentSlot), school, spell);
      }
      // Some public addon casting paths omit the slot. Resolve Iron's selected
      // spell only when no concrete source was supplied; an explicit foreign
      // item/slot must never credit an unrelated Master carried nearby.
      if (castingItem != null && !castingItem.isEmpty()) return ItemStack.EMPTY;
      return selectedMaster(player, source, school, spell);
   }

   public static ItemStack selectedMaster(Player player, CastSource source,
                                          ResourceLocation school, ResourceLocation spell) {
      if (source != CastSource.SPELLBOOK || school == null || spell == null) return ItemStack.EMPTY;
      var selected = new SpellSelectionManager(player).getSelection();
      if (selected == null || selected.getCastSource() != source
         || !spell.equals(selected.spellData.getSpell().getSpellResource())) return ItemStack.EMPTY;
      return owned(stackAt(player, selected.slot), school, spell);
   }

   /** CastingItem#use reports the hand holding the staff, not its supplying book. */
   public static boolean isHandCastingTool(Player player, ItemStack castingItem, String slot) {
      if (!"mainhand".equals(slot) && !"offhand".equals(slot)) return false;
      ItemStack held = stackAt(player, slot);
      return held.getItem() instanceof CastingItem && !(held.getItem() instanceof ISpellbook)
         && (castingItem == null || castingItem.isEmpty() || ItemStack.isSameItemSameTags(held, castingItem));
   }

   private static ItemStack owned(ItemStack stack, ResourceLocation school, ResourceLocation spell) {
      return GrimoireLocator.isMaster(stack) && GrimoireData.spellLevel(stack, school, spell) > 0
         ? stack : ItemStack.EMPTY;
   }

   private static ItemStack stackAt(Player player, String slot) {
      // Restrict this lookup to vanilla names; ArsCurios may add synthetic enum entries.
      EquipmentSlot vanilla = switch (slot) {
         case "mainhand" -> EquipmentSlot.MAINHAND;
         case "offhand" -> EquipmentSlot.OFFHAND;
         case "head" -> EquipmentSlot.HEAD;
         case "chest" -> EquipmentSlot.CHEST;
         case "legs" -> EquipmentSlot.LEGS;
         case "feet" -> EquipmentSlot.FEET;
         default -> null;
      };
      if (vanilla != null) return player.getItemBySlot(vanilla);
      return CuriosApi.getCuriosInventory(player).resolve().flatMap(handler -> handler
         .findCurios(stack -> !stack.isEmpty()).stream()
         .filter(result -> {
            var context = result.slotContext();
            // Iron names the first spellbook slot specially and other Curios
            // slots with identifier_index, including identifiers containing '_'.
            return ("spellbook".equals(slot) && "spellbook".equals(context.identifier()) && context.index() == 0)
               || slot.equals(context.identifier() + "_" + context.index());
         }).map(result -> result.stack()).findFirst()).orElse(ItemStack.EMPTY);
   }
}
