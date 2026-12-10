package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

/** Server-authoritative portable favourite stored on the exact physical Grimoire. */
public record FavouriteGrimoireSpellPacket(UUID bookId, ResourceLocation school, ResourceLocation spell, boolean favourite) {
   public static void encode(FavouriteGrimoireSpellPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeResourceLocation(p.school); b.writeResourceLocation(p.spell); b.writeBoolean(p.favourite);
   }

   public static FavouriteGrimoireSpellPacket decode(FriendlyByteBuf b) {
      return new FavouriteGrimoireSpellPacket(b.readUUID(), b.readResourceLocation(), b.readResourceLocation(), b.readBoolean());
   }

   public static void handle(FavouriteGrimoireSpellPacket p, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), p.bookId).ifPresent(master -> {
            GrimoireData.persistBookId(master, p.bookId);
            if (!GrimoireData.schools(master).contains(p.school)
               || !GrimoireCatalog.valid(SpellRegistry.getSpell(p.spell), p.school)) {
               GrimoireSync.send(context.getSender(), master, false); return;
            }
            if (GrimoireData.setFavourite(master, p.school, p.spell, p.favourite)) {
               GrimoireData.touch(master);
               GrimoireSync.send(context.getSender(), master, false);
            }
         });
      });
      context.setPacketHandled(true);
   }
}
