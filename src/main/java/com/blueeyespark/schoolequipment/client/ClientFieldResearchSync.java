package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.FieldResearchSnapshotPacket;
import java.util.List;
import java.util.UUID;

/** Client-only immutable cache. Screens read snapshots; they never infer server progress. */
public final class ClientFieldResearchSync {
   private static volatile Snapshot snapshot = Snapshot.EMPTY;

   private ClientFieldResearchSync() {}

   public static void apply(FieldResearchSnapshotPacket packet) {
      snapshot = new Snapshot(packet.bookId(), packet.serverGameTime(), packet.sites(),packet.readOnly());
   }

   public static Snapshot snapshot(UUID bookId) {
      Snapshot current = snapshot;
      return current.bookId().equals(bookId) ? current : Snapshot.EMPTY;
   }

   public static void clear() {
      snapshot = Snapshot.EMPTY;
   }

   public record Snapshot(UUID bookId, long serverGameTime,
                          List<FieldResearchSnapshotPacket.Site> sites,boolean readOnly) {
      public Snapshot(UUID bookId,long serverGameTime,List<FieldResearchSnapshotPacket.Site> sites){this(bookId,serverGameTime,sites,false);}
      private static final Snapshot EMPTY = new Snapshot(new UUID(0L, 0L), 0L, List.of());

      public Snapshot {
         sites = List.copyOf(sites);
      }
   }
}
