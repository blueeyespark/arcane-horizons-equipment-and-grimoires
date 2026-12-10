package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import java.util.function.Supplier;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record ToggleGrimoireSpellPacket(UUID bookId, ResourceLocation school, ResourceLocation spell, boolean equipped) {
   public static void encode(ToggleGrimoireSpellPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeResourceLocation(packet.school);
      buffer.writeResourceLocation(packet.spell);
      buffer.writeBoolean(packet.equipped);
   }

   public static ToggleGrimoireSpellPacket decode(FriendlyByteBuf buffer) {
      return new ToggleGrimoireSpellPacket(buffer.readUUID(), buffer.readResourceLocation(), buffer.readResourceLocation(), buffer.readBoolean());
   }

   public static void handle(ToggleGrimoireSpellPacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), packet.bookId).ifPresent(master -> {
            GrimoireData.persistBookId(master, packet.bookId);
            if (!GrimoireData.schools(master).contains(packet.school)
               || GrimoireData.spellLevel(master, packet.school, packet.spell) <= 0
               || !GrimoireData.validForPage(packet.spell, packet.school)) {
               GrimoireSync.send(context.getSender(), master, false); return;
            }
            boolean changed = packet.equipped
               ? !GrimoireData.activeLoadout(master, packet.school).contains(packet.spell)
                  && GrimoireData.addToActiveLoadout(master, packet.school, packet.spell, GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT)
               : GrimoireData.removeFromActiveLoadout(master, packet.school, packet.spell, GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT);
            if (!changed) { GrimoireSync.send(context.getSender(), master, false); return; }
            if (packet.school.equals(GrimoireData.activeSchool(master))) {
               GrimoireCastingAdapter.materialize(master);
            }
            GrimoireData.touch(master);
            GrimoireSync.send(context.getSender(), master, false);
         });
      });
      context.setPacketHandled(true);
   }
}
