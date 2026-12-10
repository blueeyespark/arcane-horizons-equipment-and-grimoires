package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.ClientCompatibilitySync;
import com.blueeyespark.schoolequipment.compat.CompatibilityConflictEngine;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Bounded wire representation of the server's Compatibility Observatory report. */
public record CompatibilitySnapshotPacket(UUID bookId, long serverGameTime,
                                           List<String> providers, List<Conflict> conflicts) {
   public static final int MAX_PROVIDERS = 128;
   public static final int MAX_CONFLICTS = 128;
   public static final int MAX_OWNERS = 16;
   public static final int MAX_EVIDENCE = 16;
   private static final int MAX_TEXT = 512;

   public CompatibilitySnapshotPacket {
      providers = List.copyOf(providers.subList(0, Math.min(MAX_PROVIDERS, providers.size())));
      conflicts = List.copyOf(conflicts.subList(0, Math.min(MAX_CONFLICTS, conflicts.size())));
   }

   public static CompatibilitySnapshotPacket from(UUID bookId, long time,
                                                    CompatibilityConflictEngine.Report report) {
      return new CompatibilitySnapshotPacket(bookId, time, report.installedMagicProviders(),
         report.conflicts().stream().limit(MAX_CONFLICTS).map(Conflict::from).toList());
   }

   public static void encode(CompatibilitySnapshotPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeVarLong(packet.serverGameTime);
      buffer.writeVarInt(packet.providers.size());
      packet.providers.forEach(provider -> buffer.writeUtf(provider, MAX_TEXT));
      buffer.writeVarInt(packet.conflicts.size());
      packet.conflicts.forEach(conflict -> conflict.encode(buffer));
   }

   public static CompatibilitySnapshotPacket decode(FriendlyByteBuf buffer) {
      UUID id = buffer.readUUID(); long time = buffer.readVarLong();
      int providerCount = bounded(buffer.readVarInt(), MAX_PROVIDERS, "provider");
      List<String> providers = new ArrayList<>(providerCount);
      for (int i = 0; i < providerCount; i++) providers.add(buffer.readUtf(MAX_TEXT));
      int conflictCount = bounded(buffer.readVarInt(), MAX_CONFLICTS, "conflict");
      List<Conflict> conflicts = new ArrayList<>(conflictCount);
      for (int i = 0; i < conflictCount; i++) conflicts.add(Conflict.decode(buffer));
      return new CompatibilitySnapshotPacket(id, time, providers, conflicts);
   }

   public static void handle(CompatibilitySnapshotPacket packet,
                             Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
         () -> () -> ClientCompatibilitySync.apply(packet)));
      context.setPacketHandled(true);
   }

   private static int bounded(int count, int maximum, String kind) {
      if (count < 0 || count > maximum) throw new IllegalArgumentException("Invalid " + kind + " count: " + count);
      return count;
   }

   public record Owner(String modId, String displayName, boolean authoritative) {
      static Owner from(CompatibilityConflictEngine.Owner owner) {
         return new Owner(owner.modId(), owner.displayName(), owner.authoritative());
      }
      void encode(FriendlyByteBuf buffer) {
         buffer.writeUtf(modId, MAX_TEXT); buffer.writeUtf(displayName, MAX_TEXT); buffer.writeBoolean(authoritative);
      }
      static Owner decode(FriendlyByteBuf buffer) {
         return new Owner(buffer.readUtf(MAX_TEXT), buffer.readUtf(MAX_TEXT), buffer.readBoolean());
      }
   }

   public record Conflict(String id, CompatibilityConflictEngine.Domain domain,
                          CompatibilityConflictEngine.Severity severity,
                          CompatibilityConflictEngine.Status status, String subject,
                          List<Owner> owners, List<String> evidence,
                          String decision, String playerImpact) {
      public Conflict {
         owners = List.copyOf(owners.subList(0, Math.min(MAX_OWNERS, owners.size())));
         evidence = List.copyOf(evidence.subList(0, Math.min(MAX_EVIDENCE, evidence.size())));
      }
      static Conflict from(CompatibilityConflictEngine.Conflict conflict) {
         return new Conflict(conflict.id(), conflict.domain(), conflict.severity(), conflict.status(),
            conflict.subject(), conflict.owners().stream().map(Owner::from).toList(),
            conflict.evidence(), conflict.decision(), conflict.playerImpact());
      }
      void encode(FriendlyByteBuf buffer) {
         buffer.writeUtf(id, MAX_TEXT); buffer.writeEnum(domain); buffer.writeEnum(severity); buffer.writeEnum(status);
         buffer.writeUtf(subject, MAX_TEXT); buffer.writeVarInt(owners.size());
         owners.forEach(owner -> owner.encode(buffer)); buffer.writeVarInt(evidence.size());
         evidence.forEach(line -> buffer.writeUtf(line, MAX_TEXT));
         buffer.writeUtf(decision, MAX_TEXT); buffer.writeUtf(playerImpact, MAX_TEXT);
      }
      static Conflict decode(FriendlyByteBuf buffer) {
         String id = buffer.readUtf(MAX_TEXT); var domain = buffer.readEnum(CompatibilityConflictEngine.Domain.class);
         var severity = buffer.readEnum(CompatibilityConflictEngine.Severity.class);
         var status = buffer.readEnum(CompatibilityConflictEngine.Status.class); String subject = buffer.readUtf(MAX_TEXT);
         int ownerCount = bounded(buffer.readVarInt(), MAX_OWNERS, "owner"); List<Owner> owners = new ArrayList<>(ownerCount);
         for (int i = 0; i < ownerCount; i++) owners.add(Owner.decode(buffer));
         int evidenceCount = bounded(buffer.readVarInt(), MAX_EVIDENCE, "evidence"); List<String> evidence = new ArrayList<>(evidenceCount);
         for (int i = 0; i < evidenceCount; i++) evidence.add(buffer.readUtf(MAX_TEXT));
         return new Conflict(id, domain, severity, status, subject, owners, evidence,
            buffer.readUtf(MAX_TEXT), buffer.readUtf(MAX_TEXT));
      }
   }
}
