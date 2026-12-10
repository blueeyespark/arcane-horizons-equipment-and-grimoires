package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.ClientArcaneAdversarySync;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Bounded, discovery-filtered wire view of Arcane Adversaries. */
public record ArcaneAdversarySnapshotPacket(UUID bookId, long serverGameTime, List<Entry> entries) {
   public static final int MAX_ENTRIES = 64;
   private static final int MAX_LIST = 8;

   public ArcaneAdversarySnapshotPacket {
      entries = List.copyOf(entries.subList(0, Math.min(MAX_ENTRIES, entries.size())));
   }

   public static void encode(ArcaneAdversarySnapshotPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId);
      buffer.writeVarLong(packet.serverGameTime);
      buffer.writeVarInt(packet.entries.size());
      packet.entries.forEach(entry -> entry.encode(buffer));
   }

   public static ArcaneAdversarySnapshotPacket decode(FriendlyByteBuf buffer) {
      UUID bookId = buffer.readUUID();
      long time = buffer.readVarLong();
      int count = buffer.readVarInt();
      if (count < 0 || count > MAX_ENTRIES) throw new IllegalArgumentException("Invalid adversary count: " + count);
      List<Entry> entries = new ArrayList<>(count);
      for (int i = 0; i < count; i++) entries.add(Entry.decode(buffer));
      return new ArcaneAdversarySnapshotPacket(bookId, time, entries);
   }

   public static void handle(ArcaneAdversarySnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
         () -> () -> ClientArcaneAdversarySync.apply(packet)));
      context.setPacketHandled(true);
   }

   public record Entry(UUID id, String name, ResourceLocation provider, ResourceLocation school,
                       ResourceLocation entityType, ResourceLocation dimension, BlockPos position,
                       String status, List<String> traits, List<String> clues, List<String> weaknesses,
                       String explanation, double distance) {
      public Entry {
         name = bounded(name, 64, "Unknown adversary");
         status = bounded(status, 16, "UNKNOWN");
         traits = boundedList(traits, 48);
         clues = boundedList(clues, 96);
         weaknesses = boundedList(weaknesses, 96);
         explanation = bounded(explanation, 192, "Recorded through field observation.");
         distance = Double.isFinite(distance) ? Math.max(0, Math.min(30_000_000D, distance)) : -1D;
      }

      private void encode(FriendlyByteBuf b) {
         b.writeUUID(id); b.writeUtf(name, 64); b.writeResourceLocation(provider); b.writeResourceLocation(school);
         b.writeResourceLocation(entityType); b.writeResourceLocation(dimension); b.writeBlockPos(position);
         b.writeUtf(status, 16); writeList(b, traits, 48); writeList(b, clues, 96); writeList(b, weaknesses, 96);
         b.writeUtf(explanation, 192); b.writeDouble(distance);
      }

      private static Entry decode(FriendlyByteBuf b) {
         return new Entry(b.readUUID(), b.readUtf(64), b.readResourceLocation(), b.readResourceLocation(),
            b.readResourceLocation(), b.readResourceLocation(), b.readBlockPos(), b.readUtf(16),
            readList(b, 48), readList(b, 96), readList(b, 96), b.readUtf(192), b.readDouble());
      }

      private static void writeList(FriendlyByteBuf b, List<String> values, int maxLength) {
         b.writeVarInt(values.size());
         values.forEach(value -> b.writeUtf(value, maxLength));
      }

      private static List<String> readList(FriendlyByteBuf b, int maxLength) {
         int count = b.readVarInt();
         if (count < 0 || count > MAX_LIST) throw new IllegalArgumentException("Invalid adversary detail count: " + count);
         List<String> values = new ArrayList<>(count);
         for (int i = 0; i < count; i++) values.add(b.readUtf(maxLength));
         return values;
      }

      private static List<String> boundedList(List<String> values, int maxLength) {
         if (values == null) return List.of();
         return values.stream().limit(MAX_LIST).map(value -> bounded(value, maxLength, "Unknown")).toList();
      }

      private static String bounded(String value, int max, String fallback) {
         String clean = value == null ? "" : value.strip();
         if (clean.isEmpty()) clean = fallback;
         return clean.length() <= max ? clean : clean.substring(0, max);
      }
   }
}
