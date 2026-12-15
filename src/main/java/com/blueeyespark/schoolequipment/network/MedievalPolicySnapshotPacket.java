package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

/** Server-to-client policy snapshot; never authorizes a client to change the rule. */
public record MedievalPolicySnapshotPacket(boolean enabled, List<ResourceLocation> items) {
    public static final int MAX_ITEMS = 256;
    public MedievalPolicySnapshotPacket { items = List.copyOf(items); if (items.size() > MAX_ITEMS) throw new IllegalArgumentException("Too many policy items"); }
    public static void encode(MedievalPolicySnapshotPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.enabled()); buffer.writeVarInt(packet.items().size());
        for (var id : packet.items()) buffer.writeUtf(id.toString(), 256);
    }
    public static MedievalPolicySnapshotPacket decode(FriendlyByteBuf buffer) {
        boolean enabled = buffer.readBoolean(); int count = buffer.readVarInt();
        if (count < 0 || count > MAX_ITEMS) throw new IllegalArgumentException("Invalid policy item count");
        var items = new ArrayList<ResourceLocation>(count);
        for (int i = 0; i < count; i++) {
            var id = ResourceLocation.tryParse(buffer.readUtf(256));
            if (id == null) throw new IllegalArgumentException("Invalid policy item ID");
            items.add(id);
        }
        return new MedievalPolicySnapshotPacket(enabled, items);
    }
    public static void handle(MedievalPolicySnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> MedievalEquipmentPolicy.receiveClientSnapshot(packet.enabled(), packet.items()));
        context.setPacketHandled(true);
    }
}
