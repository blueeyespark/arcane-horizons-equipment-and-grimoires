package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLoadoutProfiles;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

/** Server-authoritative mutations for the compact profile controls in the Master Grimoire. */
public record ManageLoadoutProfilePacket(UUID bookId, Action action, UUID profileId,int revision) {
   public enum Action { SAVE_CURRENT, APPLY, DELETE }
   public ManageLoadoutProfilePacket{
      if(bookId==null||bookId.equals(new UUID(0,0))||action==null||revision<0||action!=Action.SAVE_CURRENT&&(profileId==null||profileId.equals(new UUID(0,0)))||action==Action.SAVE_CURRENT&&profileId!=null)throw new IllegalArgumentException("Invalid profile request");
   }

   public static void encode(ManageLoadoutProfilePacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId);
      buffer.writeEnum(packet.action);
      buffer.writeBoolean(packet.profileId != null);
      if (packet.profileId != null) buffer.writeUUID(packet.profileId);
      buffer.writeVarInt(packet.revision);
   }

   public static ManageLoadoutProfilePacket decode(FriendlyByteBuf buffer) {
      UUID bookId = buffer.readUUID();
      Action action = buffer.readEnum(Action.class);
      UUID profileId = buffer.readBoolean() ? buffer.readUUID() : null;
      return new ManageLoadoutProfilePacket(bookId, action, profileId,buffer.readVarInt());
   }

   public static void handle(ManageLoadoutProfilePacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player == null) return;
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> mutate(player, master, packet));
      });
      context.setPacketHandled(true);
   }

   private static void mutate(ServerPlayer player, ItemStack master, ManageLoadoutProfilePacket packet) {
      if(!player.isAlive()||player.isSpectator()||!GrimoireLoadoutProfiles.supported(master)){
         player.displayClientMessage(Component.literal("Profiles are unavailable or preserved read-only. Nothing changed."),true);return;
      }
      if(GrimoireData.revision(master)!=packet.revision){player.displayClientMessage(Component.literal("Book changed. Review the refreshed profiles before retrying."),true);GrimoireSync.send(player,master,false);return;}
      GrimoireData.persistBookId(master, packet.bookId);
      GrimoireLoadoutProfiles.Result result;
      String verb;
      if (packet.action == Action.SAVE_CURRENT) {
         verb = "saved";
         result = GrimoireLoadoutProfiles.save(player, master, nextName(master));
      } else if (packet.action == Action.APPLY && packet.profileId != null) {
         verb = "applied";
         result = GrimoireLoadoutProfiles.apply(player, master, packet.profileId);
      } else if (packet.action == Action.DELETE && packet.profileId != null) {
         verb = "deleted";
         result = GrimoireLoadoutProfiles.delete(player, master, packet.profileId);
      } else {
         result = GrimoireLoadoutProfiles.Result.NOT_FOUND;
         verb = "changed";
      }
      if (result == GrimoireLoadoutProfiles.Result.SUCCESS)
         player.displayClientMessage(Component.literal("Grimoire profile " + verb + "."), true);
      else {
         player.displayClientMessage(Component.literal("Profile was not changed: "
            + result.name().toLowerCase().replace('_', ' ') + "."), true);
         GrimoireSync.send(player, master, false);
      }
   }

   private static String nextName(ItemStack master) {
      ResourceLocation school = GrimoireData.activeSchool(master);
      String base = school == null ? "Loadout" : title(school.getPath()) + " Loadout";
      for (int number = 1; number <= GrimoireLoadoutProfiles.MAX_PROFILES + 1; number++) {
         String candidate = base + " " + number;
         if (GrimoireLoadoutProfiles.find(master, candidate).isEmpty()) return candidate;
      }
      return base;
   }

   private static String title(String path) {
      String[] words = path.replace('-', '_').split("_");
      StringBuilder result = new StringBuilder();
      for (String word : words) if (!word.isBlank()) {
         if (!result.isEmpty()) result.append(' ');
         result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
      }
      return result.isEmpty() ? "Class" : result.toString();
   }
}
