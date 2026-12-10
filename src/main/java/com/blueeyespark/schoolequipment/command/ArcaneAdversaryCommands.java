package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.adversary.ArcaneAdversaryRecord;
import com.blueeyespark.schoolequipment.adversary.ArcaneAdversaryService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Comparator;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Read-only field diagnostics and guarded operator controls for Arcane Adversaries. */
public final class ArcaneAdversaryCommands {
   private static final double PROMOTION_RADIUS = 48.0D;
   private ArcaneAdversaryCommands() {}

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcane_horizons")
         .then(Commands.literal("adversary").requires(source->IndexCommandAccess.allowed(source,com.blueeyespark.schoolequipment.research.IndexFeature.FIELD_NOTES))
            .then(Commands.literal("list").executes(ctx -> list(ctx.getSource())))
            .then(Commands.literal("nearest").executes(ctx -> nearest(ctx.getSource())))
            .then(Commands.literal("inspect")
               .then(Commands.argument("id", StringArgumentType.word())
                  .executes(ctx -> inspect(ctx.getSource(), StringArgumentType.getString(ctx, "id"), false))))
            .then(Commands.literal("explain")
               .then(Commands.argument("id", StringArgumentType.word())
                  .executes(ctx -> inspect(ctx.getSource(), StringArgumentType.getString(ctx, "id"), true))))
            .then(Commands.literal("promote").requires(source -> source.hasPermission(2))
               .then(Commands.argument("school", StringArgumentType.word())
                  .executes(ctx -> promoteNearest(ctx.getSource(), StringArgumentType.getString(ctx, "school")))
                  .then(Commands.argument("target", EntityArgument.entity())
                     .executes(ctx -> promote(ctx.getSource(), StringArgumentType.getString(ctx, "school"),
                        EntityArgument.getEntity(ctx, "target"))))))
            .then(Commands.literal("retire").requires(source -> source.hasPermission(2))
               .then(Commands.argument("id", StringArgumentType.word())
                  .executes(ctx -> retire(ctx.getSource(), StringArgumentType.getString(ctx, "id")))))
            .then(Commands.literal("repair").requires(source -> source.hasPermission(2))
               .executes(ctx -> repair(ctx.getSource(), 300))
               .then(Commands.argument("minimum_age_seconds", IntegerArgumentType.integer(60, 86400))
                  .executes(ctx -> repair(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "minimum_age_seconds")))))));
   }

   private static int list(CommandSourceStack source) {
      var records = ArcaneAdversaryService.list(source.getLevel()).stream()
         .sorted(Comparator.comparing((ArcaneAdversaryRecord r) -> r.status() != ArcaneAdversaryRecord.Status.ACTIVE)
            .thenComparing(Comparator.comparingLong(ArcaneAdversaryRecord::updated).reversed())).toList();
      long active = records.stream().filter(r -> r.status() == ArcaneAdversaryRecord.Status.ACTIVE).count();
      source.sendSuccess(() -> Component.literal("Arcane Adversaries: " + active + " active / " + records.size() + " recorded."), false);
      records.stream().filter(r -> r.status() == ArcaneAdversaryRecord.Status.ACTIVE).limit(20)
         .forEach(r -> source.sendSuccess(() -> Component.literal(summary(r)), false));
      return (int)Math.min(Integer.MAX_VALUE, active);
   }

   private static int nearest(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      var player = source.getPlayerOrException();
      var record = ArcaneAdversaryService.nearest(source.getLevel(), player.blockPosition(), 4096.0D).orElse(null);
      if (record == null) { source.sendFailure(Component.literal("No active Arcane Adversary within 4096 blocks.")); return 0; }
      source.sendSuccess(() -> Component.literal("Nearest " + summary(record)), false);
      return 1;
   }

   private static int inspect(CommandSourceStack source, String text, boolean explanation) {
      UUID id = id(source, text); if (id == null) return 0;
      var record = ArcaneAdversaryService.inspect(source.getLevel(), id).orElse(null);
      if (record == null) { source.sendFailure(Component.literal("Unknown Arcane Adversary record.")); return 0; }
      source.sendSuccess(() -> Component.literal(summary(record)), false);
      source.sendSuccess(() -> Component.literal("Entity " + record.entityId() + " | type " + record.entityType()
         + " | created " + record.created() + " | updated " + record.updated() + " | participants " + record.participants().size()), false);
      if (explanation) {
         source.sendSuccess(() -> Component.literal("Why tracked: " + record.explanation()), false);
         source.sendSuccess(() -> Component.literal("Clues: " + joined(record.clues())), false);
         source.sendSuccess(() -> Component.literal("Testable weaknesses: " + joined(record.weaknesses())), false);
         source.sendSuccess(() -> Component.literal("Compatibility policy: observation only; native AI, attributes, drops, and progression remain authoritative."), false);
      } else source.sendSuccess(() -> Component.literal("Use /arcane_horizons adversary explain " + record.id() + " for evidence and compatibility policy."), false);
      return 1;
   }

   private static int promoteNearest(CommandSourceStack source, String schoolText)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      var player = source.getPlayerOrException();
      AABB area = player.getBoundingBox().inflate(PROMOTION_RADIUS);
      Mob target = source.getLevel().getEntitiesOfClass(Mob.class, area,
         mob -> mob instanceof Monster && mob.isAlive() && !ArcaneAdversaryService.excluded(mob)).stream()
         .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
      if (target == null) { source.sendFailure(Component.literal("No eligible hostile within " + (int)PROMOTION_RADIUS + " blocks.")); return 0; }
      return promote(source, schoolText, target);
   }

   private static int promote(CommandSourceStack source, String schoolText, Entity entity) {
      ResourceLocation school = ResourceLocation.tryParse(schoolText);
      if (school == null) { source.sendFailure(Component.literal("School must use namespace:path.")); return 0; }
      if (!(entity instanceof Mob mob) || !(mob instanceof Monster)) {
         source.sendFailure(Component.literal("The target must be a living hostile mob.")); return 0;
      }
      if (ArcaneAdversaryService.excluded(mob)) {
         source.sendFailure(Component.literal("Promotion refused: another encounter system owns this mob, or it carries an exclusion tag.")); return 0;
      }
      ServerLevel level = source.getLevel();
      if (mob.level() != level) { source.sendFailure(Component.literal("The target must be in this dimension.")); return 0; }
      var record = ArcaneAdversaryService.promote(level, mob, school, school.getNamespace(), "operator command").orElse(null);
      if (record == null) { source.sendFailure(Component.literal("Promotion refused: target is invalid, removed, excluded, or already tagged.")); return 0; }
      source.sendSuccess(() -> Component.literal("Promoted " + summary(record)), true);
      return 1;
   }

   private static int retire(CommandSourceStack source, String text) {
      UUID id = id(source, text); if (id == null) return 0;
      if (!ArcaneAdversaryService.retire(source.getLevel(), id, "operator command")) {
         source.sendFailure(Component.literal("Record is missing or no longer active.")); return 0;
      }
      source.sendSuccess(() -> Component.literal("Retired Arcane Adversary record " + id + ". The underlying mob and foreign progression were not modified."), true);
      return 1;
   }

   private static int repair(CommandSourceStack source, int seconds) {
      int repaired = ArcaneAdversaryService.reconcile(source.getLevel(), Math.multiplyExact((long)seconds, 20L));
      source.sendSuccess(() -> Component.literal("Reconciled " + repaired + " stale adversary record(s); loaded mobs and recent records were preserved."), true);
      return repaired;
   }

   private static UUID id(CommandSourceStack source, String text) {
      try { return UUID.fromString(text); }
      catch (IllegalArgumentException ignored) { source.sendFailure(Component.literal("Invalid adversary UUID.")); return null; }
   }

   private static String joined(java.util.List<String> values) { return values.isEmpty() ? "none recorded" : String.join("; ", values); }
   private static String summary(ArcaneAdversaryRecord r) {
      return r.id() + " | " + r.name() + " | " + r.school() + " via " + r.provider() + " | "
         + r.dimension() + " " + r.lastPosition().toShortString() + " | " + r.status().name().toLowerCase(Locale.ROOT);
   }
}
