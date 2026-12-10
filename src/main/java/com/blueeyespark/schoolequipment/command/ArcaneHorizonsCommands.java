package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.network.GrimoireSync;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.RegisterCommandsEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public final class ArcaneHorizonsCommands {
   private ArcaneHorizonsCommands() {
   }

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(command("arcanehorizons"));
      event.getDispatcher().register(command("sec"));
   }

   private static LiteralArgumentBuilder<CommandSourceStack> command(String root) {
      return (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(root).then(Commands.literal("compat").requires(source->IndexCommandAccess.allowed(source,com.blueeyespark.schoolequipment.research.IndexFeature.RELIC_LEDGER)).executes((ctx) -> {
         IronSpellBridge bridge = IronSpellBridge.INSTANCE;
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Arcane Horizons compatibility: " + bridge.schools().size() + " schools, " + bridge.spellCount() + " spells, " + bridge.candidateBooks().size() + " spellbooks, " + bridge.orbTypes().size() + " orb types."), false);
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Spell namespaces: " + String.valueOf(bridge.spellsByNamespace())), false);
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Schools: " + String.valueOf(bridge.spellsBySchool())), false);
         if (!bridge.rejectedSpells().isEmpty())
            ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Rejected addon spells: " + bridge.rejectedSpells()));
         if (!bridge.rejectedItems().isEmpty())
            ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Unreadable addon items: " + bridge.rejectedItems()));
         if (!bridge.schoolDefinitions().rejected().isEmpty())
            ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Unreadable native schools: " + bridge.schoolDefinitions().rejected()));
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Native school details: /arcane_horizons compatibility schools <school_id>"), false);
         if (bridge.healthy())
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Registry health: all enabled spells and scanned spell containers are readable."), false);
         return bridge.schools().size();
      }))).then(Commands.literal("give_master").requires(source->source.hasPermission(2)).executes((ctx) -> {
         ItemStack stack = new ItemStack((ItemLike)ModItems.MASTER_GRIMOIRE.get());
         if (!((CommandSourceStack)ctx.getSource()).getPlayerOrException().addItem(stack)) {
            ((CommandSourceStack)ctx.getSource()).getPlayerOrException().drop(stack, false);
         }

         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Arcane Horizons: Master Grimoire given."), false);
         return 1;
      }))).then(Commands.literal("pages").executes((ctx) -> {
         ItemStack stack = ((CommandSourceStack)ctx.getSource()).getPlayerOrException().getMainHandItem();
         if (!stack.is((Item)ModItems.MASTER_GRIMOIRE.get())) {
            ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Hold the Master Grimoire in your main hand."));
            return 0;
         } else {
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Pages: " + String.join(", ", GrimoireData.pageIds(stack))), false);
            return 1;
         }
      }))).then(Commands.literal("absorb").executes((ctx) -> {
         ServerPlayer player = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
         ItemStack source = player.getMainHandItem();
         ItemStack master = player.getOffhandItem();
         if (source.is((Item)ModItems.MASTER_GRIMOIRE.get())) {
            ItemStack swap = master;
            master = source;
            source = swap;
         }

         if (!master.is((Item)ModItems.MASTER_GRIMOIRE.get())) {
            Optional<SlotResult> equipped = CuriosApi.getCuriosInventory(player).resolve().flatMap((handler) -> handler.findFirstCurio((Item)ModItems.MASTER_GRIMOIRE.get()));
            if (equipped.isEmpty()) {
               ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Equip or hold the Master Grimoire."));
               return 0;
            }

            master = ((SlotResult)equipped.get()).stack();
         }

         if (!source.isEmpty() && !source.is((Item)ModItems.MASTER_GRIMOIRE.get())) {
            boolean success = MasterGrimoireItem.bindBook(master, source, player);
            return success ? 1 : 0;
         } else {
            ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Hold the source spellbook in your main hand."));
            return 0;
         }
      }))).then(Commands.literal("test_spell").requires(source->source.hasPermission(2)).then(Commands.argument("school", StringArgumentType.word()).then(Commands.argument("spell", StringArgumentType.word()).then(Commands.argument("level", IntegerArgumentType.integer(1, 100)).executes((ctx) -> {
         ItemStack stack = ((CommandSourceStack)ctx.getSource()).getPlayerOrException().getMainHandItem();
         if (!stack.is((Item)ModItems.MASTER_GRIMOIRE.get())) {
            ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Hold the Master Grimoire in your main hand."));
            return 0;
         } else {
            ResourceLocation school = ResourceLocation.tryParse(StringArgumentType.getString(ctx, "school"));
            ResourceLocation spell = ResourceLocation.tryParse(StringArgumentType.getString(ctx, "spell"));
            if (school != null && spell != null) {
               int level = IntegerArgumentType.getInteger(ctx, "level");
               GrimoireData.rememberSpell(stack, school, spell, level);
               GrimoireCastingAdapter.materialize(stack);
               GrimoireData.touch(stack);
               GrimoireSync.send(((CommandSourceStack)ctx.getSource()).getPlayerOrException(), stack, false);
               ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Stored " + String.valueOf(spell) + " level " + level + " on " + String.valueOf(school)), false);
               return 1;
            } else {
               ((CommandSourceStack)ctx.getSource()).sendFailure(Component.literal("Use namespace:path IDs."));
               return 0;
            }
         }
      })))));
   }
}
