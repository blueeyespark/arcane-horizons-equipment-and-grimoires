package com.blueeyespark.schoolequipment.item;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.network.GrimoireSync;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** A physical, configurable source of Arcane Insight for one equipped Master Grimoire. */
public final class ArcaneInsightCrystalItem extends Item {
   private final int insightValue;
   private final String tierName;

   public ArcaneInsightCrystalItem(int insightValue, String tierName, Rarity rarity) {
      super(new Item.Properties().stacksTo(16).rarity(rarity));
      this.insightValue = Math.max(1, insightValue);
      this.tierName = tierName;
   }

   public int insightValue() {
      return insightValue;
   }

   @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      if (!level.isClientSide && player instanceof ServerPlayer server) {
         var found = GrimoireLocator.findMaster(player);
         if (found.isEmpty()) {
            player.displayClientMessage(Component.literal("Equip or hold a Master Grimoire first.").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(held);
         }
         ItemStack master = found.get();
         int amount = insightValue;
         if (!GrimoireData.tryAddInsightExact(master, amount, "Consumed Arcane Insight Crystal")) {
            player.displayClientMessage(Component.literal("Insight could not be credited in full. Spend some Insight first; your crystal was kept.")
               .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(held);
         }
         GrimoireData.touch(master);
         if (!player.getAbilities().instabuild) held.shrink(1);
         GrimoireSync.send(server, master, false);
         player.displayClientMessage(Component.literal("The Grimoire absorbs +" + amount + " Insight.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
      }
      return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
   }

   @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
      lines.add(Component.literal("Use while holding or equipping a Master Grimoire").withStyle(ChatFormatting.GRAY));
      lines.add(Component.literal(tierName + " crystal - " + insightValue + " Insight").withStyle(ChatFormatting.GOLD));
      lines.add(Component.literal("Grants " + insightValue + " Arcane Insight").withStyle(ChatFormatting.LIGHT_PURPLE));
      lines.add(Component.literal("Condensed study: bypasses no research requirements").withStyle(ChatFormatting.DARK_PURPLE));
   }
}
