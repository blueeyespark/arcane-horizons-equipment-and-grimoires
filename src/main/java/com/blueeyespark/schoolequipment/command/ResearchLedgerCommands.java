package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.research.ResearchLedger;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Read-only inspection of the server-owned Research Ledger. */
public final class ResearchLedgerCommands {
   private ResearchLedgerCommands() {}

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcane_horizons")
         .then(Commands.literal("ledger").requires(source->IndexCommandAccess.allowed(source,com.blueeyespark.schoolequipment.research.IndexFeature.FIELD_NOTES))
            .executes(ctx -> show(ctx.getSource(), null))
            .then(Commands.literal("recent").executes(ctx -> show(ctx.getSource(), null))
               .then(Commands.argument("domain", StringArgumentType.word())
                  .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                     java.util.Arrays.stream(ResearchLedger.Domain.values()).map(value -> value.name().toLowerCase()), builder))
                  .executes(ctx -> show(ctx.getSource(), StringArgumentType.getString(ctx, "domain")))))));
   }

   private static int show(CommandSourceStack source, String requested) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException();
      ResearchLedger.Domain domain = null;
      if (requested != null) {
         try { domain = ResearchLedger.Domain.valueOf(requested.toUpperCase(java.util.Locale.ROOT)); }
         catch (IllegalArgumentException invalid) {
            source.sendFailure(Component.literal("Unknown ledger domain: " + requested));
            return 0;
         }
      }
      var entries = domain == null ? ResearchLedger.get(player.serverLevel()).recent(player.getUUID(), 12)
         : ResearchLedger.get(player.serverLevel()).recent(player.getUUID(), domain, 12);
      String label = domain == null ? "all domains" : domain.name().toLowerCase(java.util.Locale.ROOT);
      source.sendSuccess(() -> Component.literal("Research Ledger: " + entries.size() + " recent entries for " + label), false);
      for (var entry : entries) source.sendSuccess(() -> Component.literal("[" + entry.domain().name().toLowerCase(java.util.Locale.ROOT)
         + "] " + entry.action() + " | " + entry.subject() + " | " + entry.provider()
         + (entry.amount() == 0 ? "" : " | " + entry.amount()) + " | " + entry.evidence()), false);
      return entries.size();
   }
}
