package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record BuildPlanSnapshotPacket(UUID bookId, UUID requestId, BuildPlanProgress.Snapshot snapshot, String message) {
   public BuildPlanSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(snapshot);Objects.requireNonNull(message);
      if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE)||message.length()>256)throw new IllegalArgumentException("Invalid planning snapshot identity/message");
   }
   /** Revision alone cannot distinguish an old refresh from the current edit. */
   public boolean matches(UUID expectedBook, UUID expectedRequest, int minimumRevision) {
      return expectedRequest != null && bookId.equals(expectedBook) && requestId.equals(expectedRequest)
         && (snapshot.readOnly()||snapshot.revision() >= minimumRevision);
   }
   public static void encode(BuildPlanSnapshotPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId); b.writeVarInt(p.snapshot.revision()); b.writeUUID(p.snapshot.pinned());
      b.writeUtf(p.message, 256);b.writeBoolean(p.snapshot.readOnly()); b.writeVarInt(p.snapshot.plans().size());
      for (var plan : p.snapshot.plans()) {
         b.writeUUID(plan.id()); b.writeUtf(plan.name(), GrimoireBuildPlans.MAX_NAME); b.writeVarInt(plan.rows().size());
         for (var row : plan.rows()) {
            var t = row.target(); b.writeEnum(t.kind()); b.writeResourceLocation(t.id());
            b.writeBoolean(t.school() != null); if (t.school() != null) b.writeResourceLocation(t.school());
            b.writeVarInt(t.amount()); b.writeVarInt(row.owned()); b.writeBoolean(row.available()); b.writeUtf(row.route(), 1024);
         }
      }
   }
   private static int bounded(FriendlyByteBuf b, int min, int max) {
      int n = b.readVarInt(); if (n < min || n > max) throw new IllegalArgumentException("Invalid plan snapshot bound"); return n;
   }
   public static BuildPlanSnapshotPacket decode(FriendlyByteBuf b) {
      UUID book = b.readUUID(), request = b.readUUID(); int revision = bounded(b, 0, Integer.MAX_VALUE); UUID pinned = b.readUUID();
      String message = b.readUtf(256);boolean readOnly=b.readBoolean(); int count = bounded(b, 0, GrimoireBuildPlans.MAX_PLANS);
      List<BuildPlanProgress.View> plans = new ArrayList<>();
      for (int i = 0; i < count; i++) {
         UUID id = b.readUUID(); String name = b.readUtf(GrimoireBuildPlans.MAX_NAME);
         int targets = bounded(b, 0, GrimoireBuildPlans.MAX_TARGETS); List<BuildPlanProgress.Row> rows = new ArrayList<>();
         for (int j = 0; j < targets; j++) {
            var kind = b.readEnum(GrimoireBuildPlans.Kind.class); var item = b.readResourceLocation();
            var school = b.readBoolean() ? b.readResourceLocation() : null;
            int amount = bounded(b, 1, 64), owned = bounded(b, 0, Integer.MAX_VALUE);
            if (kind != GrimoireBuildPlans.Kind.ITEM && school == null) throw new IllegalArgumentException("Spell school or orb definition required");
            rows.add(new BuildPlanProgress.Row(new GrimoireBuildPlans.Target(kind, item, school, amount), owned, b.readBoolean(), b.readUtf(1024)));
         }
         plans.add(new BuildPlanProgress.View(id, name, rows));
      }
      return new BuildPlanSnapshotPacket(book, request, new BuildPlanProgress.Snapshot(revision, pinned, plans,readOnly), message);
   }
   public static void handle(BuildPlanSnapshotPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
         if (net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.BuildPlanningScreen screen
               && screen.matches(p.bookId)) screen.apply(p);
         else if (net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.EquipmentPlanningScreen screen)
            screen.applyPlanChanges(p);
      }));
      context.setPacketHandled(true);
   }
}
