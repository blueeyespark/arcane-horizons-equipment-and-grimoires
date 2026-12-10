package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.NetworkEvent;

/** Scroll-wheel selection for native-provider spells such as Wizardry. */
public record CycleNativeSpellPacket(UUID bookId, int direction) {
   public static void encode(CycleNativeSpellPacket p, FriendlyByteBuf b) { b.writeUUID(p.bookId); b.writeByte(p.direction); }
   public static CycleNativeSpellPacket decode(FriendlyByteBuf b) { return new CycleNativeSpellPacket(b.readUUID(), b.readByte()); }
   public static void handle(CycleNativeSpellPacket p, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), p.bookId).ifPresent(stack -> {
            var school = GrimoireData.activeSchool(stack);
            var selected = GrimoireData.cycleNativeSpell(stack, school, p.direction);
            if (selected != null) {
               GrimoireData.touch(stack);
               context.getSender().displayClientMessage(Component.literal("Active spell: " +
                  MagicProviderRegistry.displayName(selected, GrimoireData.externalPayload(stack, selected))), true);
               GrimoireSync.send(context.getSender(), stack, false);
            }
         });
      });
      context.setPacketHandled(true);
   }
}
