package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.ResearchLedgerSnapshotPacket;
import java.util.List;
import java.util.UUID;

/** Client-only immutable display cache. All content originates on the server. */
public final class ClientResearchLedgerSync {
   private static volatile Snapshot snapshot = Snapshot.EMPTY;
   private ClientResearchLedgerSync() {}
   public static void apply(ResearchLedgerSnapshotPacket packet) {
      snapshot = new Snapshot(packet.bookId(), packet.serverGameTime(), packet.filterOrdinal(), packet.entries());
   }
   public static Snapshot snapshot(UUID bookId) { Snapshot value=snapshot; return value.bookId.equals(bookId) ? value : Snapshot.EMPTY; }
   public static void clear() { snapshot=Snapshot.EMPTY; }
   public record Snapshot(UUID bookId, long serverGameTime, int filterOrdinal, List<ResearchLedgerSnapshotPacket.Entry> entries) {
      static final Snapshot EMPTY=new Snapshot(new UUID(0,0),0,-1,List.of());
      public Snapshot { entries=List.copyOf(entries); }
   }
}
