package com.blueeyespark.schoolequipment.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public final class AccessorySlotUpgradeItem extends Item {
   private static final String LEGACY_SLOT_TAG = "SecSelectedCurioSlot";
   private static final String SLOT_TAG = "SecSelectedCurioSlotId";
   private static final String[] SLOT_TYPES = new String[]{"ring", "necklace", "belt", "bracelet", "charm", "head", "body", "hands", "feet", "back", "curio", "spellbook", "talent", "petrolpark_badge"};

   public AccessorySlotUpgradeItem() {
      super((new Item.Properties()).stacksTo(16).rarity(Rarity.RARE));
   }

   private static String selected(ItemStack stack) {
      if (stack.hasTag() && stack.getTag().contains("SecSelectedCurioSlotId")) {
         return stack.getTag().getString("SecSelectedCurioSlotId");
      } else {
         int legacy = stack.hasTag() ? Math.floorMod(stack.getTag().getInt("SecSelectedCurioSlot"), SLOT_TYPES.length) : 0;
         return SLOT_TYPES[legacy];
      }
   }

   private static Component slotName(ItemStack stack) {
      return displayName(selected(stack));
   }

   private static Component displayName(String slot) {
      String[] words = slot.split("_");
      StringJoiner text = new StringJoiner(" ");

      for(String word : words) {
         text.add(word.isEmpty() ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
      }

      return Component.literal(text.toString());
   }

   private static List<String> availableSlots(Player player) {
      Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player).resolve();
      if (inventory.isEmpty()) {
         return List.of();
      } else {
         Set<String> actual = ((ICuriosItemHandler)inventory.get()).getCurios().keySet();
         List<String> ordered = new ArrayList();

         for(String preferred : SLOT_TYPES) {
            if (actual.contains(preferred)) {
               ordered.add(preferred);
            }
         }

         actual.stream().filter((slot) -> !ordered.contains(slot)).sorted().forEach(ordered::add);
         return ordered;
      }
   }

   private static String validSelection(ItemStack stack, List<String> available) {
      String selected = selected(stack);
      return available.contains(selected) ? selected : (String)available.get(0);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isShiftKeyDown()) {
         if (!level.isClientSide) {
            List<String> available = availableSlots(player);
            if (available.isEmpty()) {
               player.displayClientMessage(Component.translatable("message.school_equipment_complements.curios_unavailable").withStyle(ChatFormatting.RED), true);
               return InteractionResultHolder.fail(stack);
            }

            String current = validSelection(stack, available);
            String next = (String)available.get((available.indexOf(current) + 1) % available.size());
            stack.getOrCreateTag().putString("SecSelectedCurioSlotId", next);
            stack.getTag().remove("SecSelectedCurioSlot");
            player.displayClientMessage(Component.translatable("message.school_equipment_complements.slot_selected_popup", new Object[]{displayName(next)}).withStyle(ChatFormatting.AQUA), true);
            level.playSound((Player)null, player.blockPosition(), (SoundEvent)SoundEvents.UI_BUTTON_CLICK.get(), SoundSource.PLAYERS, 0.5F, 1.15F);
         }

         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      } else {
         if (!level.isClientSide && player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(serverPlayer).resolve();
            if (inventory.isEmpty()) {
               serverPlayer.displayClientMessage(Component.translatable("message.school_equipment_complements.curios_unavailable").withStyle(ChatFormatting.RED), true);
               return InteractionResultHolder.fail(stack);
            }

            List<String> available = availableSlots(serverPlayer);
            if (available.isEmpty()) {
               serverPlayer.displayClientMessage(Component.translatable("message.school_equipment_complements.curios_unavailable").withStyle(ChatFormatting.RED), true);
               return InteractionResultHolder.fail(stack);
            }

            String slot = validSelection(stack, available);
            stack.getOrCreateTag().putString("SecSelectedCurioSlotId", slot);
            Optional<ICurioStacksHandler> slotHandler = ((ICuriosItemHandler)inventory.get()).getStacksHandler(slot);
            if (slotHandler.isEmpty()) {
               return InteractionResultHolder.fail(stack);
            }

            int previousSlots = ((ICurioStacksHandler)slotHandler.get()).getSlots();
            UUID modifierId = SlotUpgradeIdentity.newInstallationId(((ICurioStacksHandler)slotHandler.get()).getModifiers().keySet());
            ((ICuriosItemHandler)inventory.get()).addPermanentSlotModifier(slot, modifierId, "Arcane Horizons accessory slot upgrade", 1.0D, Operation.ADDITION);
            Optional<ICurioStacksHandler> updatedHandler = ((ICuriosItemHandler)inventory.get()).getStacksHandler(slot);
            boolean committed = updatedHandler.isPresent() && ((ICurioStacksHandler)updatedHandler.get()).getModifiers().containsKey(modifierId) && ((ICurioStacksHandler)updatedHandler.get()).getSlots() > previousSlots;
            if (!committed) {
               ((ICuriosItemHandler)inventory.get()).removeSlotModifier(slot, modifierId);
               serverPlayer.displayClientMessage(Component.translatable("message.school_equipment_complements.slot_upgrade_failed").withStyle(ChatFormatting.RED), true);
               return InteractionResultHolder.fail(stack);
            }

            SlotUpgradeReclamation.rememberInstalledUpgrade(serverPlayer, modifierId, stack);
            if (!serverPlayer.getAbilities().instabuild) {
               stack.shrink(1);
            }

            serverPlayer.getCooldowns().addCooldown(this, 10);
            level.playSound((Player)null, serverPlayer.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.65F, 1.35F);
            serverPlayer.displayClientMessage(Component.translatable("message.school_equipment_complements.slot_unlocked_count", new Object[]{displayName(slot), ((ICurioStacksHandler)updatedHandler.get()).getSlots()}).withStyle(ChatFormatting.GREEN), true);
         }

         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      }
   }

   public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
      lines.add(Component.translatable("tooltip.school_equipment_complements.slot_type", new Object[]{slotName(stack)}).withStyle(ChatFormatting.AQUA));
      lines.add(Component.translatable("tooltip.school_equipment_complements.slot_use").withStyle(ChatFormatting.GRAY));
      lines.add(Component.translatable("tooltip.school_equipment_complements.slot_cycle").withStyle(ChatFormatting.DARK_GRAY));
      lines.add(Component.translatable("tooltip.school_equipment_complements.slot_available_only").withStyle(ChatFormatting.DARK_GRAY));
      lines.add(Component.translatable("tooltip.school_equipment_complements.slot_trade").withStyle(ChatFormatting.DARK_PURPLE));
   }
}
