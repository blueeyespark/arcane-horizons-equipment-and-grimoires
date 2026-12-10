package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.network.GrimoireSync;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Server-authoritative administrative tools for the Insight stored in a
 * player's active Master Grimoire. The command deliberately uses
 * {@link GrimoireLocator}, so its target selection is identical to normal
 * Grimoire gameplay (hands, Curios, then inventory). */
public final class InsightCommands {
   private static final int ADMIN_PERMISSION = 2;

   private InsightCommands() {}

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcane_horizons")
         .then(Commands.literal("insight")
            .then(Commands.literal("query")
               .executes(ctx -> querySelf(ctx.getSource()))
               .then(Commands.argument("targets", EntityArgument.players())
                  .requires(source -> source.hasPermission(ADMIN_PERMISSION))
                  .executes(ctx -> query(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets")))))
            .then(Commands.literal("give").requires(source -> source.hasPermission(ADMIN_PERMISSION))
               .then(Commands.argument("targets", EntityArgument.players())
                  .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                     .executes(ctx -> give(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"),
                        IntegerArgumentType.getInteger(ctx, "amount"))))))
            .then(Commands.literal("set").requires(source -> source.hasPermission(ADMIN_PERMISSION))
               .then(Commands.argument("targets", EntityArgument.players())
                  .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                     .executes(ctx -> set(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"),
                        IntegerArgumentType.getInteger(ctx, "amount"))))))));
   }

   private static int querySelf(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      return query(source, java.util.List.of(source.getPlayerOrException()));
   }

   private static int query(CommandSourceStack source, Collection<ServerPlayer> targets) {
      int found = 0;
      for (ServerPlayer player : targets) {
         ItemStack master = GrimoireLocator.findMaster(player).orElse(ItemStack.EMPTY);
         if (master.isEmpty()) {
            source.sendFailure(Component.literal(player.getScoreboardName()
               + " has no Master Grimoire in their hands, Curios slots, or inventory."));
            continue;
         }
         int balance = GrimoireData.insight(master);
         source.sendSuccess(() -> Component.literal(player.getScoreboardName() + " has " + balance
            + " Insight in Master Grimoire " + GrimoireData.bookId(master) + ".")
            .withStyle(ChatFormatting.LIGHT_PURPLE), false);
         found++;
      }
      return found;
   }

   private static int give(CommandSourceStack source, Collection<ServerPlayer> targets, int amount) {
      int changed = 0;
      for (ServerPlayer player : targets) {
         ItemStack master = GrimoireLocator.findMaster(player).orElse(ItemStack.EMPTY);
         if (master.isEmpty()) {
            source.sendFailure(Component.literal("Could not give Insight to " + player.getScoreboardName()
               + ": no Master Grimoire found."));
            continue;
         }
         int before = GrimoireData.insight(master);
         if (!com.blueeyespark.schoolequipment.grimoire.BookFinancialState.supported(master)) {
            source.sendFailure(Component.literal("Could not give Insight: this book's financial data is unsupported. Nothing changed."));
            continue;
         }
         if ((long)before + amount > Integer.MAX_VALUE) {
            source.sendFailure(Component.literal("Could not give Insight to " + player.getScoreboardName()
               + ": " + before + " + " + amount + " exceeds " + Integer.MAX_VALUE + "."));
            continue;
         }
         if (amount > 0) {
            if (!GrimoireData.tryAddInsightExact(master, amount, "Granted by command")) {
               source.sendFailure(Component.literal("Insight grant was not committed. Nothing changed."));
               continue;
            }
            finishMutation(player, master);
         }
         int balance = GrimoireData.insight(master);
         player.displayClientMessage(Component.literal("Your Master Grimoire received " + amount
            + " Insight. Balance: " + balance + ".").withStyle(ChatFormatting.LIGHT_PURPLE), false);
         changed++;
      }
      final int count = changed;
      source.sendSuccess(() -> Component.literal("Granted " + amount + " Insight to " + count
         + " Master Grimoire" + (count == 1 ? "." : "s.")).withStyle(ChatFormatting.LIGHT_PURPLE), true);
      return changed;
   }

   private static int set(CommandSourceStack source, Collection<ServerPlayer> targets, int amount) {
      int changed = 0;
      for (ServerPlayer player : targets) {
         ItemStack master = GrimoireLocator.findMaster(player).orElse(ItemStack.EMPTY);
         if (master.isEmpty()) {
            source.sendFailure(Component.literal("Could not set Insight for " + player.getScoreboardName()
               + ": no Master Grimoire found."));
            continue;
         }
         int before = GrimoireData.insight(master);
         if (!com.blueeyespark.schoolequipment.grimoire.BookFinancialState.supported(master)
            || amount > before && !GrimoireData.tryAddInsightExact(master, amount - before, "Set by command")
            || amount < before && !GrimoireData.spendInsight(master, before - amount, "Set by command")
            || GrimoireData.insight(master) != amount) {
            source.sendFailure(Component.literal("Could not set Insight: no supported balance change was committed."));
            continue;
         }
         if (amount != before) finishMutation(player, master);
         player.displayClientMessage(Component.literal("Your Master Grimoire Insight was set to " + amount
            + ".").withStyle(ChatFormatting.LIGHT_PURPLE), false);
         changed++;
      }
      final int count = changed;
      source.sendSuccess(() -> Component.literal("Set Insight to " + amount + " for " + count
         + " Master Grimoire" + (count == 1 ? "." : "s.")).withStyle(ChatFormatting.LIGHT_PURPLE), true);
      return changed;
   }

   private static void finishMutation(ServerPlayer player, ItemStack master) {
      GrimoireData.touch(master);
      GrimoireSync.send(player, master, false);
      player.getInventory().setChanged();
   }
}
