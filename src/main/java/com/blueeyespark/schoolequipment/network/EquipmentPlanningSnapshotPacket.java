package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.EquipmentPlanning;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record EquipmentPlanningSnapshotPacket(UUID bookId, UUID requestId, EquipmentPlanning.Report report) {
   public static void encode(EquipmentPlanningSnapshotPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId);
      b.writeUtf(p.report.title(), 128); b.writeUtf(p.report.basis(), 256);
      b.writeVarInt(p.report.variant()); b.writeVarInt(p.report.variants()); b.writeUtf(p.report.slot(), 32);
      write(b, p.report.comparison()); write(b, p.report.orbs()); write(b, p.report.details());write(b,p.report.acquisition());
      b.writeVarInt(p.report.choices().size());
      for (var choice : p.report.choices()) { b.writeResourceLocation(choice.id()); b.writeUtf(choice.name(), 128); b.writeVarInt(choice.maximum()); }
   }
   private static void write(FriendlyByteBuf b, List<String> lines) {
      b.writeVarInt(lines.size()); for (String line : lines) b.writeUtf(line, EquipmentPlanning.MAX_LINE_LENGTH);
   }
   private static int bounded(FriendlyByteBuf b, int min, int max) {
      int n = b.readVarInt(); if (n < min || n > max) throw new IllegalArgumentException("Invalid equipment report bound"); return n;
   }
   private static List<String> read(FriendlyByteBuf b) {
      int n = bounded(b, 0, EquipmentPlanning.MAX_LINES); List<String> lines = new ArrayList<>();
      for (int i = 0; i < n; i++) lines.add(b.readUtf(EquipmentPlanning.MAX_LINE_LENGTH)); return lines;
   }
   public static EquipmentPlanningSnapshotPacket decode(FriendlyByteBuf b) {
      UUID book = b.readUUID(), request = b.readUUID(); String title = b.readUtf(128), basis = b.readUtf(256);
      int variant = bounded(b, 0, EquipmentPlanning.MAX_VARIANTS), variants = bounded(b, 1, EquipmentPlanning.MAX_VARIANTS + 1);
      if (variant >= variants) throw new IllegalArgumentException("Invalid equipment variant");
      String slot = b.readUtf(32);
      var comparison = read(b); var orbs = read(b); var details = read(b);var acquisition=read(b);
      int count = bounded(b, 0, EquipmentPlanning.MAX_ORBS); List<EquipmentPlanning.OrbChoice> choices = new ArrayList<>();
      for (int i = 0; i < count; i++) choices.add(new EquipmentPlanning.OrbChoice(b.readResourceLocation(), b.readUtf(128), bounded(b, 1, 64)));
      return new EquipmentPlanningSnapshotPacket(book, request,
         new EquipmentPlanning.Report(title, basis, variant, variants, slot, comparison, orbs, details, choices, acquisition));
   }
   public static void handle(EquipmentPlanningSnapshotPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
         if (net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.EquipmentPlanningScreen screen)
            screen.apply(p.bookId, p.requestId, p.report);
      })); context.setPacketHandled(true);
   }
}
