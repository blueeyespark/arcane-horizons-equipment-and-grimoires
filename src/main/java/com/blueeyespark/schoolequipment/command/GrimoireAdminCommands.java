package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireRepairService;
import com.blueeyespark.schoolequipment.grimoire.GrimoireValidation;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;

public final class GrimoireAdminCommands {
   private GrimoireAdminCommands() {}

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcanehorizonsadmin").requires(source -> source.hasPermission(2))
         .then(Commands.literal("inspect").executes(ctx -> inspect(ctx.getSource())))
         .then(Commands.literal("set_insight").then(Commands.argument("amount", IntegerArgumentType.integer(0))
            .executes(ctx -> setInsight(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "amount")))))
         .then(Commands.literal("set_level")
            .then(Commands.argument("school", StringArgumentType.word())
            .then(Commands.argument("spell", StringArgumentType.word())
            .then(Commands.argument("level", IntegerArgumentType.integer(0, 100))
            .executes(ctx -> setLevel(ctx.getSource(), StringArgumentType.getString(ctx, "school"), StringArgumentType.getString(ctx, "spell"), IntegerArgumentType.getInteger(ctx, "level")))))))
         .then(Commands.literal("repair").executes(ctx -> repair(ctx.getSource()))));
      event.getDispatcher().register(Commands.literal("arcanehorizonsadmin").requires(source -> source.hasPermission(2))
         .then(Commands.literal("validate").executes(ctx -> validate(ctx.getSource()))));
   }

   private static ItemStack held(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ItemStack stack = source.getPlayerOrException().getMainHandItem();
      if (!GrimoireLocator.isMaster(stack)) source.sendFailure(Component.literal("Hold the Master Grimoire in your main hand."));
      return GrimoireLocator.isMaster(stack) ? stack : ItemStack.EMPTY;
   }

   private static int inspect(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ItemStack stack = held(source); if (stack.isEmpty()) return 0;
      int spells = GrimoireData.schools(stack).stream().mapToInt(s -> GrimoireData.learnedSpells(stack, s).size()).sum();
      source.sendSuccess(() -> Component.literal("Book " + GrimoireData.bookId(stack) + " | rev " + GrimoireData.revision(stack) + " | Insight " + GrimoireData.insight(stack)), false);
      source.sendSuccess(() -> Component.literal(GrimoireData.schools(stack).size() + " schools | " + spells + " spells | active " + GrimoireData.activeSchool(stack)), false);
      return spells;
   }

   private static int setInsight(CommandSourceStack source, int amount) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ItemStack stack = held(source); if (stack.isEmpty()) return 0;
      GrimoireData.setInsight(stack, amount); GrimoireData.touch(stack);
      source.sendSuccess(() -> Component.literal("Set Grimoire Insight to " + amount + "."), true); return 1;
   }

   private static int setLevel(CommandSourceStack source, String schoolText, String spellText, int level) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ItemStack stack = held(source); if (stack.isEmpty()) return 0;
      ResourceLocation school = ResourceLocation.tryParse(schoolText), spellId = ResourceLocation.tryParse(spellText);
      AbstractSpell spell = spellId == null ? null : SpellRegistry.getSpell(spellId);
      if (school == null || spell == null || !school.equals(spell.getSchoolType().getId())) { source.sendFailure(Component.literal("Unknown spell or mismatched school ID.")); return 0; }
      int fixed = level <= 0 ? 0 : Math.min(level, spell.getMaxLevel());
      GrimoireData.setSpellLevel(stack, school, spellId, fixed); GrimoireData.clearPurchaseLedger(stack, school, spellId);
      if (fixed <= 0) GrimoireData.removeFromActiveLoadout(stack, school, spellId, GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT);
      GrimoireCastingAdapter.materialize(stack); GrimoireData.touch(stack);
      source.sendSuccess(() -> Component.literal("Set " + spellId + " to level " + fixed + ". Purchase ledger cleared."), true); return 1;
   }

   private static int repair(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ItemStack stack = held(source); if (stack.isEmpty()) return 0;
      GrimoireRepairService.Result result = GrimoireRepairService.repair(stack); GrimoireCastingAdapter.materialize(stack);
      source.sendSuccess(() -> Component.literal("Repair complete: " + result.removedSpells() + " invalid spells removed, " + result.clampedLevels() + " levels clamped, " + result.repairedLoadouts() + " loadouts repaired, " + result.removedDiscoveries() + " invalid revelations removed."), true);
      return 1;
   }

   private static int validate(CommandSourceStack source) {
      var problems = GrimoireValidation.check();
      if (problems.isEmpty()) { source.sendSuccess(() -> Component.literal("Arcane Horizons validation passed."), false); return 1; }
      source.sendFailure(Component.literal("Arcane Horizons found " + problems.size() + " problem(s):"));
      problems.stream().limit(20).forEach(problem -> source.sendFailure(Component.literal("- " + problem)));
      return 0;
   }
}
