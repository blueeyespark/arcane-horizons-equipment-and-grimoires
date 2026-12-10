package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.research.FieldResearchSavedData;
import com.blueeyespark.schoolequipment.research.FieldResearchService;
import com.blueeyespark.schoolequipment.research.FieldResearchDefinitions;
import com.blueeyespark.schoolequipment.research.ResearchObjectiveType;
import com.blueeyespark.schoolequipment.research.ResearchSite;
import com.blueeyespark.schoolequipment.research.ProviderFieldResearchPlanner;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Operator controls and read-only diagnostics for the first Field Research slice. */
public final class FieldResearchCommands {
   private FieldResearchCommands() {}

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcane_horizons")
         .then(Commands.literal("field").requires(source->IndexCommandAccess.allowed(source,com.blueeyespark.schoolequipment.research.IndexFeature.FIELD_NOTES))
            .then(Commands.literal("list").executes(ctx -> list(ctx.getSource())))
            .then(Commands.literal("nearest").executes(ctx -> nearest(ctx.getSource())))
            .then(Commands.literal("providers").executes(ctx -> providers(ctx.getSource())))
            .then(Commands.literal("definitions").executes(ctx -> definitions(ctx.getSource())))
            .then(Commands.literal("generate").requires(source -> source.hasPermission(2))
               .executes(ctx -> generate(ctx.getSource(), 1))
               .then(Commands.argument("count", IntegerArgumentType.integer(1, 32))
                  .executes(ctx -> generate(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "count")))))
            .then(Commands.literal("start").requires(source -> source.hasPermission(2))
               .then(Commands.argument("objective", StringArgumentType.word())
               .then(Commands.argument("school", StringArgumentType.word())
               .then(Commands.argument("target", IntegerArgumentType.integer(1, 10000))
               .then(Commands.argument("minutes", IntegerArgumentType.integer(1, 10080))
                  .executes(ctx -> start(ctx.getSource(), StringArgumentType.getString(ctx, "objective"),
                     StringArgumentType.getString(ctx, "school"), IntegerArgumentType.getInteger(ctx, "target"),
                     IntegerArgumentType.getInteger(ctx, "minutes"))))))))
            .then(Commands.literal("inspect").requires(source -> source.hasPermission(2))
               .then(Commands.argument("site", StringArgumentType.word())
                  .executes(ctx -> inspect(ctx.getSource(), StringArgumentType.getString(ctx, "site")))))
            .then(Commands.literal("complete").requires(source -> source.hasPermission(2))
               .then(Commands.argument("site", StringArgumentType.word())
                  .executes(ctx -> transition(ctx.getSource(), StringArgumentType.getString(ctx, "site"), true))))
            .then(Commands.literal("cancel").requires(source -> source.hasPermission(2))
               .then(Commands.argument("site", StringArgumentType.word())
                  .executes(ctx -> transition(ctx.getSource(), StringArgumentType.getString(ctx, "site"), false))))));
   }

   private static int definitions(CommandSourceStack source) {
      var definitions = FieldResearchDefinitions.INSTANCE.all().values().stream()
         .sorted(java.util.Comparator.comparing(value -> value.id().toString())).toList();
      source.sendSuccess(() -> Component.literal("Field Research definitions: " + definitions.size()), false);
      definitions.stream().limit(80).forEach(value -> source.sendSuccess(() -> Component.literal("  "
         + value.id() + " | " + value.objective().name().toLowerCase(java.util.Locale.ROOT)
         + " | target=" + targetSummary(value) + " | " + value.requiredProgress() + " progress"), false));
      return definitions.size();
   }

   private static String targetSummary(com.blueeyespark.schoolequipment.research.FieldResearchDefinition value) {
      if (value.targetSpell() != null) return "spell " + value.targetSpell();
      if (value.targetItem() != null) return "item " + value.targetItem();
      if (value.targetItemTag() != null) return "tag #" + value.targetItemTag();
      if (!value.providers().isEmpty()) return "providers " + String.join(",", value.providers());
      return "any";
   }

   private static int providers(CommandSourceStack source) {
      var candidates = ProviderFieldResearchPlanner.candidates();
      long available = candidates.stream().filter(candidate -> candidate.definition() != null).count();
      source.sendSuccess(() -> Component.literal("Provider research: " + available + " creatable / "
         + candidates.size() + " detected school candidates."), false);
      candidates.stream().limit(40).forEach(candidate -> source.sendSuccess(() -> Component.literal("  "
         + candidate.school() + " | " + candidate.authority().name().toLowerCase(java.util.Locale.ROOT)
         + " | " + candidate.reason()), false));
      return (int) available;
   }

   private static int generate(CommandSourceStack source, int count)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerLevel level = source.getLevel();
      var storage=FieldResearchSavedData.get(level);
      if(!storage.canCreate()){source.sendFailure(Component.literal(storage.readOnly()?"Field Research storage is preserved read-only; inspect data or restore a matching backup.":"Field Research storage is full; existing sites and receipts were retained."));return 0;}
      var origin = source.getPlayerOrException().blockPosition();
      var activeSchools = FieldResearchService.active(level).stream().map(ResearchSite::school)
         .collect(java.util.stream.Collectors.toSet());
      var candidates = ProviderFieldResearchPlanner.creatable().stream()
         .filter(candidate -> !activeSchools.contains(candidate.school())).limit(Math.min(count,storage.remainingCapacity())).toList();
      int created = 0;
      for (var candidate : candidates) {
         int ring = created / 8 + 1;
         int spoke = created % 8;
         double angle = spoke * Math.PI / 4.0D;
         int distance = 24 * ring;
         var position = origin.offset((int)Math.round(Math.cos(angle) * distance), 0,
            (int)Math.round(Math.sin(angle) * distance));
         FieldResearchService.create(level, candidate.definition(), candidate.school(), position);
         created++;
      }
      final int result = created;
      if (created == 0) source.sendFailure(Component.literal("No new provider research candidates; active sites may already cover every provider."));
      else source.sendSuccess(() -> Component.literal("Generated " + result
         + " provider-aware observational research site(s). Foreign systems remain authoritative."), true);
      return created;
   }

   private static int list(CommandSourceStack source) {
      var storage=FieldResearchSavedData.get(source.getServer().overworld());
      if(storage.readOnly()){source.sendFailure(Component.literal("Field Research storage is unsupported or malformed and preserved read-only; no site records decoded."));return 0;}
      var sites = storage.sites();
      long active = sites.stream().filter(ResearchSite::active).count();
      source.sendSuccess(() -> Component.literal("Field Research: " + active + " active / " + sites.size() + " recorded sites."), false);
      sites.stream().filter(ResearchSite::active).limit(20).forEach(site ->
         source.sendSuccess(() -> Component.literal(summary(site)), false));
      return (int)active;
   }

   private static int nearest(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerLevel level = source.getLevel();
      var site = FieldResearchService.nearestActive(level, source.getPlayerOrException().blockPosition(), 4096.0D);
      if (site.isEmpty()) { source.sendFailure(Component.literal("No active Field Research site within 4096 blocks.")); return 0; }
      source.sendSuccess(() -> Component.literal("Nearest " + summary(site.get())), false);
      return 1;
   }

   private static int start(CommandSourceStack source, String objectiveText, String schoolText, int target, int minutes)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      var storage=FieldResearchSavedData.get(source.getLevel());
      if(!storage.canCreate()){source.sendFailure(Component.literal(storage.readOnly()?"Field Research storage is preserved read-only; inspect data or restore a matching backup.":"Field Research storage is full; existing sites and receipts were retained."));return 0;}
      ResourceLocation definitionId = ResourceLocation.tryParse(objectiveText.contains(":") ? objectiveText
         : "school_equipment_complements:" + objectiveText.toLowerCase(java.util.Locale.ROOT));
      var definition = definitionId == null ? null : FieldResearchDefinitions.INSTANCE.get(definitionId).orElse(null);
      if (definition == null) {
         source.sendFailure(Component.literal("Unknown objective definition. Available: "
            + String.join(", ", FieldResearchDefinitions.INSTANCE.all().keySet().stream().map(Object::toString).sorted().toList())));
         return 0;
      }
      ResourceLocation school = ResourceLocation.tryParse(schoolText);
      if (school == null) { source.sendFailure(Component.literal("School must use namespace:path.")); return 0; }
      ResearchSite site = FieldResearchService.create(source.getLevel(), definition.id(), definition.objective(), school,
         source.getPlayerOrException().blockPosition(), target, minutes * 1200L);
      source.sendSuccess(() -> Component.literal("Started " + summary(site)), true);
      return 1;
   }

   private static int inspect(CommandSourceStack source, String idText) {
      UUID id = parseId(source, idText); if (id == null) return 0;
      ResearchSite site = FieldResearchSavedData.get(source.getServer().overworld()).site(id).orElse(null);
      if (site == null) { source.sendFailure(Component.literal("Unknown Field Research site.")); return 0; }
      source.sendSuccess(() -> Component.literal(summary(site)), false);
      source.sendSuccess(() -> Component.literal("Created " + site.createdGameTime() + ", expires " + site.expiryGameTime()
         + ", stage " + site.stage() + ", contributors " + site.contributions().size()), false);
      var definition = FieldResearchDefinitions.INSTANCE.resolve(site.definitionId(), site.objective());
      source.sendSuccess(() -> Component.literal("Target " + targetSummary(definition)
         + "; allowed providers " + (definition.providers().isEmpty() ? "any" : String.join(",", definition.providers()))
         + "; excluded " + (definition.excludedProviders().isEmpty() ? "none" : String.join(",", definition.excludedProviders()))), false);
      return 1;
   }

   private static int transition(CommandSourceStack source, String idText, boolean complete) {
      UUID id = parseId(source, idText); if (id == null) return 0;
      boolean changed = complete ? FieldResearchService.complete(source.getLevel(), id) : FieldResearchService.cancel(source.getLevel(), id);
      if (!changed) { source.sendFailure(Component.literal("Site is missing or no longer active.")); return 0; }
      source.sendSuccess(() -> Component.literal((complete ? "Completed " : "Cancelled ") + id), true);
      return 1;
   }

   private static UUID parseId(CommandSourceStack source, String text) {
      try { return UUID.fromString(text); }
      catch (IllegalArgumentException problem) { source.sendFailure(Component.literal("Invalid site UUID.")); return null; }
   }

   private static String summary(ResearchSite site) {
      return site.id() + " | " + site.definitionId() + " (" + site.objective().name().toLowerCase(java.util.Locale.ROOT) + ") | " + site.school()
         + " | " + site.dimension() + " " + site.position().toShortString() + " | " + site.currentProgress() + "/" + site.requiredProgress()
         + " | " + site.status().name().toLowerCase(java.util.Locale.ROOT);
   }
}
