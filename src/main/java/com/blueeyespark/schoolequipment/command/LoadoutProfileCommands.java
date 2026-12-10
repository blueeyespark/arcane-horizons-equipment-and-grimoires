package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLoadoutProfiles;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Player-facing, server-authoritative controls for reusable class/loadout profiles. */
public final class LoadoutProfileCommands {
   private LoadoutProfileCommands() {}

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("arcane_horizons")
         .then(Commands.literal("profile")
            .then(Commands.literal("list").executes(ctx -> list(ctx.getSource())))
            .then(Commands.literal("save")
               .then(Commands.argument("name", StringArgumentType.greedyString())
                  .executes(ctx -> save(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
            .then(Commands.literal("apply")
               .then(Commands.argument("name", StringArgumentType.greedyString())
                  .executes(ctx -> apply(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
            .then(Commands.literal("delete")
               .then(Commands.argument("name", StringArgumentType.greedyString())
                  .executes(ctx -> delete(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))));
   }

   private static int list(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ItemStack master = master(source);
      if (master.isEmpty()) return 0;
      var profiles = GrimoireLoadoutProfiles.list(master);
      source.sendSuccess(() -> Component.literal("Saved Grimoire profiles: " + profiles.size() + "/" + GrimoireLoadoutProfiles.MAX_PROFILES), false);
      profiles.forEach(profile -> source.sendSuccess(() -> Component.literal("- " + profile.name() + " | "
         + profile.school() + " | " + profile.slots().size() + " spells"), false));
      return profiles.size();
   }

   private static int save(CommandSourceStack source, String name) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException(); ItemStack master = master(source);
      if (master.isEmpty()) return 0;
      return report(source, "save", name, GrimoireLoadoutProfiles.save(player, master, name));
   }

   private static int apply(CommandSourceStack source, String name) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException(); ItemStack master = master(source);
      if (master.isEmpty()) return 0;
      var profile = GrimoireLoadoutProfiles.find(master, name);
      if (profile.isEmpty()) return report(source, "apply", name, GrimoireLoadoutProfiles.Result.NOT_FOUND);
      return report(source, "apply", profile.get().name(), GrimoireLoadoutProfiles.apply(player, master, profile.get().id()));
   }

   private static int delete(CommandSourceStack source, String name) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException(); ItemStack master = master(source);
      if (master.isEmpty()) return 0;
      var profile = GrimoireLoadoutProfiles.find(master, name);
      if (profile.isEmpty()) return report(source, "delete", name, GrimoireLoadoutProfiles.Result.NOT_FOUND);
      return report(source, "delete", profile.get().name(), GrimoireLoadoutProfiles.delete(player, master, profile.get().id()));
   }

   private static ItemStack master(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ItemStack master = GrimoireLocator.findMaster(source.getPlayerOrException()).orElse(ItemStack.EMPTY);
      if (master.isEmpty()) source.sendFailure(Component.literal("No Master Grimoire found in your hands, Curios slots, or inventory."));
      return master;
   }

   private static int report(CommandSourceStack source, String action, String name, GrimoireLoadoutProfiles.Result result) {
      if (result != GrimoireLoadoutProfiles.Result.SUCCESS) {
         source.sendFailure(Component.literal("Could not " + action + " profile '" + name + "': " + result.name().toLowerCase().replace('_', ' ') + "."));
         return 0;
      }
      String completed = action.equals("save") ? "saved" : action.equals("apply") ? "applied" : "deleted";
      source.sendSuccess(() -> Component.literal("Grimoire profile '" + name + "' " + completed + "."), false);
      return 1;
   }
}
