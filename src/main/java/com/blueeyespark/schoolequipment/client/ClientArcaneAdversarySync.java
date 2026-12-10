package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.ArcaneAdversarySnapshotPacket;
import java.util.List;
import java.util.UUID;

/** Client-only cache of the server-filtered adversaries known to one Grimoire owner. */
public final class ClientArcaneAdversarySync {
   private static volatile Snapshot snapshot = Snapshot.EMPTY;

   private ClientArcaneAdversarySync() {}

   public static void apply(ArcaneAdversarySnapshotPacket packet) {
      snapshot = new Snapshot(packet.bookId(), packet.serverGameTime(), packet.entries());
   }

   public static Snapshot snapshot(UUID bookId) {
      Snapshot value = snapshot;
      return value.bookId().equals(bookId) ? value : Snapshot.EMPTY;
   }

   public static void clear() { snapshot = Snapshot.EMPTY; }

   public record Snapshot(UUID bookId, long serverGameTime,
                          List<ArcaneAdversarySnapshotPacket.Entry> entries) {
      private static final Snapshot EMPTY = new Snapshot(new UUID(0L, 0L), 0L, List.of());
      public Snapshot { entries = List.copyOf(entries); }
   }
}
