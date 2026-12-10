package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.compat.ArtificersAlmanacResearchBridge;
import com.blueeyespark.schoolequipment.compat.SpellAtlasCompatibility;
import com.blueeyespark.schoolequipment.compat.ResearchAuthorityProfile;
import com.blueeyespark.schoolequipment.compat.CompatibilityConflictEngine;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Read-only diagnostics for optional research peers. */
public final class ResearchCompatibilityCommands {
   private ResearchCompatibilityCommands() {}

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcane_horizons")
         .then(Commands.literal("compatibility").requires(source->IndexCommandAccess.allowed(source,com.blueeyespark.schoolequipment.research.IndexFeature.RELIC_LEDGER))
            .then(Commands.literal("schools").executes(ctx -> schoolDetails(ctx.getSource(), null))
               .then(Commands.argument("id", StringArgumentType.word())
                  .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                     com.blueeyespark.schoolequipment.bridge.IronSpellBridge.INSTANCE.schoolDefinitions().definitions().stream()
                        .map(school -> school.registeredId().toString()), builder))
                  .executes(ctx -> schoolDetails(ctx.getSource(), StringArgumentType.getString(ctx, "id")))))
            .then(Commands.literal("conflicts")
               .executes(ctx -> listConflicts(ctx.getSource(), null))
               .then(Commands.literal("domain")
                  .then(Commands.argument("domain", StringArgumentType.word())
                     .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                        java.util.Arrays.stream(CompatibilityConflictEngine.Domain.values())
                           .map(value -> value.name().toLowerCase(java.util.Locale.ROOT)), builder))
                     .executes(ctx -> listConflicts(ctx.getSource(), StringArgumentType.getString(ctx, "domain")))))
               .then(Commands.literal("explain")
                  .then(Commands.argument("id", StringArgumentType.word())
                     .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                        CompatibilityConflictEngine.inspect().conflicts().stream().map(CompatibilityConflictEngine.Conflict::id), builder))
                     .executes(ctx -> explainConflict(ctx.getSource(), StringArgumentType.getString(ctx, "id"))))))
            .then(Commands.literal("research").executes(ctx -> {
               var atlas = SpellAtlasCompatibility.snapshot();
               var almanac = ArtificersAlmanacResearchBridge.snapshot();
               var authority = ResearchAuthorityProfile.inspect();
               ctx.getSource().sendSuccess(() -> Component.literal("Spell's Atlas: " + atlas.health().name().toLowerCase()
                  + (atlas.available() ? " | " + atlas.discoveredCount() + " discoveries | " + atlas.points() + " points" : " | " + atlas.detail())), false);
               ctx.getSource().sendSuccess(() -> Component.literal("Artificer's Almanac: " + almanac.health().name().toLowerCase()
                  + (almanac.available() ? " | " + almanac.collected() + "/" + almanac.collectionSize() + " collected | API " + almanac.apiVersion()
                     : almanac.diagnostic().isBlank() ? "" : " | " + almanac.diagnostic())), false);
               ctx.getSource().sendSuccess(() -> Component.literal("Cooperation policy: external progression remains authoritative; foreign encounters and rewards are never claimed by Field Research."), false);
               for (var collision : authority.collisions())
                  ctx.getSource().sendSuccess(() -> Component.literal("  " + collision.feature() + " -> " + collision.owner() + ": " + collision.policy()), false);
               return (atlas.available() ? 1 : 0) + (almanac.available() ? 1 : 0);
            }))));
   }

   private static int listConflicts(net.minecraft.commands.CommandSourceStack source, String domainName) {
      var report = CompatibilityConflictEngine.inspect();
      CompatibilityConflictEngine.Domain domain = domainName == null ? null : CompatibilityConflictEngine.Domain.parse(domainName);
      if (domainName != null && domain == null) {
         source.sendFailure(Component.literal("Unknown conflict domain: " + domainName));
         return 0;
      }
      var conflicts = domain == null ? report.conflicts() : report.byDomain(domain);
      source.sendSuccess(() -> Component.literal("Compatibility Observatory: " + conflicts.size()
         + " overlap(s)" + (domain == null ? "" : " in " + domain.label()) + ", " + report.warnings() + " warning(s) total"), false);
      for (var conflict : conflicts) source.sendSuccess(() -> Component.literal("  " + conflict.id() + " ["
         + conflict.severity().name().toLowerCase(java.util.Locale.ROOT) + "] " + conflict.subject()), false);
      if (!conflicts.isEmpty()) source.sendSuccess(() -> Component.literal("Use /arcane_horizons compatibility conflicts explain <id> for evidence and policy."), false);
      return conflicts.size();
   }

   private static int schoolDetails(net.minecraft.commands.CommandSourceStack source, String name) {
      var snapshot = com.blueeyespark.schoolequipment.bridge.IronSpellBridge.INSTANCE.schoolDefinitions();
      if (name == null) {
         source.sendSuccess(() -> Component.literal("Native school definitions: " + snapshot.definitions().size()
            + ". Use /arcane_horizons compatibility schools <school_id> for exact observed attributes and flags."), false);
         source.sendSuccess(() -> Component.literal(String.join(", ", snapshot.definitions().stream()
            .limit(64).map(school -> school.registeredId().toString()).toList())), false);
         if (snapshot.definitions().size() > 64) source.sendSuccess(() -> Component.literal("First 64 shown; command completion includes every observed school."), false);
         if (!snapshot.rejected().isEmpty()) source.sendFailure(Component.literal("Unreadable definitions: " + snapshot.rejected()));
         return snapshot.definitions().size();
      }
      var id = net.minecraft.resources.ResourceLocation.tryParse(name);
      var match = snapshot.definitions().stream().filter(school -> school.registeredId().equals(id)).findFirst();
      if (match.isEmpty()) { source.sendFailure(Component.literal("No observed registered school: " + name)); return 0; }
      var school = match.get();
      java.util.List<String> lines = java.util.List.of(
         "Registered school: " + school.registeredId() + " | native ID: " + school.nativeId(),
         "Power attribute: " + school.power().map(Object::toString).orElse("not reported"),
         "Resistance attribute: " + school.resistance().map(Object::toString).orElse("not reported"),
         "Focus tag: " + school.focus().map(Object::toString).orElse("not reported"),
         "Damage type: " + school.damageType().map(Object::toString).orElse("not reported"),
         "Declared requiresLearning: " + school.requiresLearning().map(Object::toString).orElse("not exposed by this Iron API"),
         "Declared allowLooting: " + school.allowLooting().map(Object::toString).orElse("not exposed by this Iron API"),
         "Observed metadata only. Native casting hooks, player learning and server configuration remain authoritative.");
      for (String line : lines) source.sendSuccess(() -> Component.literal(line), false);
      if (!school.unresolved().isEmpty()) source.sendFailure(Component.literal("Unresolved metadata: " + school.unresolved()));
      return 1;
   }

   private static int explainConflict(net.minecraft.commands.CommandSourceStack source, String id) {
      var conflict = CompatibilityConflictEngine.inspect().conflicts().stream()
         .filter(value -> value.id().equals(id)).findFirst();
      if (conflict.isEmpty()) {
         source.sendFailure(Component.literal("Unknown compatibility overlap: " + id));
         return 0;
      }
      for (String line : CompatibilityConflictEngine.explain(conflict.get()))
         source.sendSuccess(() -> Component.literal(line), false);
      return 1;
   }
}
