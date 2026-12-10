package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.CompatibilitySnapshotPacket;
import java.util.List;
import java.util.UUID;

/** Client display cache populated exclusively by an authorized server snapshot. */
public final class ClientCompatibilitySync {
   private static volatile Snapshot snapshot = Snapshot.EMPTY;
   private ClientCompatibilitySync() {}

   public static void apply(CompatibilitySnapshotPacket packet) {
      snapshot = new Snapshot(packet.bookId(), packet.serverGameTime(), packet.providers(), packet.conflicts());
   }
   public static Snapshot snapshot(UUID bookId) {
      Snapshot value = snapshot;
      return value.bookId().equals(bookId) ? value : Snapshot.EMPTY;
   }
   public static void clear() { snapshot = Snapshot.EMPTY; }

   public record Snapshot(UUID bookId, long serverGameTime, List<String> providers,
                          List<CompatibilitySnapshotPacket.Conflict> conflicts) {
      private static final Snapshot EMPTY = new Snapshot(new UUID(0L, 0L), 0L, List.of(), List.of());
      public Snapshot { providers = List.copyOf(providers); conflicts = List.copyOf(conflicts); }
      public long warnings() {
         return conflicts.stream().filter(c -> c.severity() == com.blueeyespark.schoolequipment.compat.CompatibilityConflictEngine.Severity.WARNING).count();
      }
      public boolean received() { return serverGameTime > 0L; }
   }
}
