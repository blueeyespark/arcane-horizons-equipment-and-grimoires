package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.compat.CompatibilityObservatory;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Operator-only diagnostics; registration is self-contained to avoid coupling
 * the observatory to the main mod initializer. */
@Mod.EventBusSubscriber(modid = ArcaneHorizons.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CompatibilityAuditCommands {
   private CompatibilityAuditCommands() {}

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcane_horizons")
         .then(Commands.literal("compatibility")
            .then(Commands.literal("audit")
               .requires(source -> source.hasPermission(2))
               .executes(context -> audit(context.getSource())))));
   }

   private static int audit(net.minecraft.commands.CommandSourceStack source) {
      CompatibilityObservatory.Report report = CompatibilityObservatory.inspect();
      source.sendSuccess(() -> Component.literal("Compatibility Observatory")
         .withStyle(ChatFormatting.GOLD), false);
      source.sendSuccess(() -> Component.literal(report.spells() + " spells, " + report.schools()
         + " schools, " + report.providers().size() + " provider namespaces, "
         + report.sourceBooks().size() + " candidate sources, " + report.orbTypes().size() + " orb types"), false);
      for (CompatibilityObservatory.Provider provider : report.providers()) {
         source.sendSuccess(() -> Component.literal("  " + provider.namespace() + ": " + provider.spells()
            + " spells | " + provider.sourceBooks() + " sources | " + provider.orbTypes() + " orbs")
            .withStyle(ChatFormatting.GRAY), false);
      }
      for (CompatibilityObservatory.Integration integration : report.integrations()) {
         ChatFormatting color = integration.compatibleApi() ? ChatFormatting.GREEN
            : integration.installed() ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY;
         source.sendSuccess(() -> Component.literal("  " + integration.displayName() + ": "
            + integration.health().name().toLowerCase() + " - " + integration.detail()).withStyle(color), false);
      }
      int rejected = report.rejected().size();
      source.sendSuccess(() -> Component.literal(rejected == 0 ? "No malformed registry entries were rejected."
         : "Safely rejected " + report.rejectedSpellCount() + " spells and "
            + report.rejectedItemCount() + " candidate items; see server log for identifiers.")
         .withStyle(rejected == 0 ? ChatFormatting.GREEN : ChatFormatting.YELLOW), false);
      if (rejected > 0) for (CompatibilityObservatory.Rejection value : report.rejected()) {
         source.sendFailure(Component.literal("  " + value.kind() + " " + value.id() + ": " + value.reason()));
      }
      return Math.max(1, report.providers().size());
   }
}
