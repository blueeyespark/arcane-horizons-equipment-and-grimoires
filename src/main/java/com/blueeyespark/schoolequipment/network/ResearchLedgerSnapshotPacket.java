package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.ClientResearchLedgerSync;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Immutable, bounded wire view of a player's server-owned Research Ledger. */
public record ResearchLedgerSnapshotPacket(UUID bookId, long serverGameTime, int filterOrdinal, List<Entry> entries) {
   private static final int MAX_ENTRIES = 48;
   public ResearchLedgerSnapshotPacket { entries = List.copyOf(entries.subList(0, Math.min(MAX_ENTRIES, entries.size()))); }

   public static ResearchLedgerSnapshotPacket from(UUID bookId, long time, ResearchLedger.Domain filter,
                                                     List<ResearchLedger.Entry> source) {
      return new ResearchLedgerSnapshotPacket(bookId, time, filter == null ? -1 : filter.ordinal(),
         source.stream().limit(MAX_ENTRIES).map(Entry::from).toList());
   }
   public static void encode(ResearchLedgerSnapshotPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeVarLong(p.serverGameTime); b.writeByte(p.filterOrdinal);
      b.writeVarInt(p.entries.size()); p.entries.forEach(e -> e.encode(b));
   }
   public static ResearchLedgerSnapshotPacket decode(FriendlyByteBuf b) {
      UUID id=b.readUUID(); long time=b.readVarLong(); int filter=b.readByte(); int count=b.readVarInt();
      if (count < 0 || count > MAX_ENTRIES) throw new IllegalArgumentException("Invalid ledger entry count: " + count);
      List<Entry> entries=new ArrayList<>(count); for(int i=0;i<count;i++) entries.add(Entry.decode(b));
      return new ResearchLedgerSnapshotPacket(id,time,filter,entries);
   }
   public static void handle(ResearchLedgerSnapshotPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context=supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientResearchLedgerSync.apply(p)));
      context.setPacketHandled(true);
   }

   public record Entry(long gameTime, ResearchLedger.Domain domain, String action, String provider,
                       String subject, int amount, String dimension, String evidence) {
      static Entry from(ResearchLedger.Entry e) { return new Entry(e.gameTime(),e.domain(),e.action(),e.provider(),e.subject(),e.amount(),e.dimension(),e.evidence()); }
      void encode(FriendlyByteBuf b) { b.writeVarLong(gameTime); b.writeEnum(domain); b.writeUtf(action,192); b.writeUtf(provider,192); b.writeUtf(subject,192); b.writeVarInt(amount); b.writeUtf(dimension,192); b.writeUtf(evidence,192); }
      static Entry decode(FriendlyByteBuf b) { return new Entry(b.readVarLong(),b.readEnum(ResearchLedger.Domain.class),b.readUtf(192),b.readUtf(192),b.readUtf(192),b.readVarInt(),b.readUtf(192),b.readUtf(192)); }
   }
}
