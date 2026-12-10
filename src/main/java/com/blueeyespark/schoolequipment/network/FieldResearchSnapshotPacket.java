package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.ClientFieldResearchSync;
import com.blueeyespark.schoolequipment.research.ResearchObjectiveType;
import com.blueeyespark.schoolequipment.research.ResearchSite;
import com.blueeyespark.schoolequipment.research.ResearchSiteStatus;
import com.blueeyespark.schoolequipment.research.FieldResearchDefinition;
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

/** Immutable wire representation of the server's bounded Field Research ledger. */
public record FieldResearchSnapshotPacket(UUID bookId, long serverGameTime, List<Site> sites,boolean readOnly) {
   private static final int MAX_SITES = 128;
   public FieldResearchSnapshotPacket(UUID bookId,long serverGameTime,List<Site> sites){this(bookId,serverGameTime,sites,false);}

   public FieldResearchSnapshotPacket {
      sites = List.copyOf(sites.subList(0, Math.min(MAX_SITES, sites.size())));
      if(readOnly && !sites.isEmpty())throw new IllegalArgumentException("Unsupported field data cannot expose interpreted sites");
   }

   public static void encode(FieldResearchSnapshotPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId);
      buffer.writeVarLong(packet.serverGameTime);
      buffer.writeBoolean(packet.readOnly);
      buffer.writeVarInt(packet.sites.size());
      packet.sites.forEach(site -> site.encode(buffer));
   }

   public static FieldResearchSnapshotPacket decode(FriendlyByteBuf buffer) {
      UUID bookId = buffer.readUUID();
      long gameTime = buffer.readVarLong();
      boolean readOnly=buffer.readBoolean();
      int count = buffer.readVarInt();
      if (count < 0 || count > MAX_SITES) throw new IllegalArgumentException("Invalid field site count: " + count);
      List<Site> sites = new ArrayList<>(count);
      for (int i = 0; i < count; i++) sites.add(Site.decode(buffer));
      return new FieldResearchSnapshotPacket(bookId, gameTime, sites,readOnly);
   }

   public static void handle(FieldResearchSnapshotPacket packet,
                             Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
         () -> () -> ClientFieldResearchSync.apply(packet)));
      context.setPacketHandled(true);
   }

   public record Site(UUID id, ResourceLocation definitionId, String title, String description,
                      ResearchObjectiveType objective, ResourceLocation school,
                      ResourceLocation dimension, BlockPos position, ResearchSiteStatus status,
                      int progress, int required, long expiryGameTime, int playerContribution,
                      double radius, int insightReward) {
      public Site {
         if (definitionId == null) definitionId = new ResourceLocation("school_equipment_complements", "unknown");
         title = bounded(title, 64, objective == null ? "Field Research" : objective.name());
         description = bounded(description, 256, "Field research objective");
         progress = Math.max(0, progress);
         required = Math.max(1, required);
         playerContribution = Math.max(0, playerContribution);
         radius = Double.isFinite(radius) ? Math.max(1.0D, Math.min(256.0D, radius)) : 1.0D;
         insightReward = Math.max(0, Math.min(100_000, insightReward));
      }

      public static Site from(ResearchSite site, FieldResearchDefinition definition, int contribution) {
         return new Site(site.id(), definition.id(), definition.title(), definition.description(),
            site.objective(), site.school(), site.dimension(), site.position(), site.status(),
            site.currentProgress(), site.requiredProgress(), site.expiryGameTime(), contribution,
            definition.radius(), definition.insightReward());
      }

      private void encode(FriendlyByteBuf buffer) {
         buffer.writeUUID(id);
         buffer.writeResourceLocation(definitionId);
         buffer.writeUtf(title, 64);
         buffer.writeUtf(description, 256);
         buffer.writeEnum(objective);
         buffer.writeResourceLocation(school);
         buffer.writeResourceLocation(dimension);
         buffer.writeBlockPos(position);
         buffer.writeEnum(status);
         buffer.writeVarInt(progress);
         buffer.writeVarInt(required);
         buffer.writeVarLong(expiryGameTime);
         buffer.writeVarInt(playerContribution);
         buffer.writeDouble(radius);
         buffer.writeVarInt(insightReward);
      }

      private static Site decode(FriendlyByteBuf buffer) {
         return new Site(buffer.readUUID(), buffer.readResourceLocation(), buffer.readUtf(64), buffer.readUtf(256),
            buffer.readEnum(ResearchObjectiveType.class),
            buffer.readResourceLocation(), buffer.readResourceLocation(), buffer.readBlockPos(),
            buffer.readEnum(ResearchSiteStatus.class), buffer.readVarInt(), buffer.readVarInt(),
            buffer.readVarLong(), buffer.readVarInt(), buffer.readDouble(), buffer.readVarInt());
      }

      private static String bounded(String value, int max, String fallback) {
         String clean = value == null ? "" : value.strip();
         if (clean.isEmpty()) clean = fallback;
         return clean.length() <= max ? clean : clean.substring(0, max);
      }
   }
}
