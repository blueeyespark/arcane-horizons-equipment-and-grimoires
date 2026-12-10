package com.blueeyespark.schoolequipment.upgrade;

import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Bounded evidence attached to an upgraded item. It describes provenance and never controls the upgrade. */
public final class RelicProvenance {
   public static final String ROOT = "ArcaneHorizonsRelicProvenance";
   private static final int MAX_ENTRIES = 32;
   private RelicProvenance() {}

   public record Entry(String orb, String provider, String attribute, String reagent, int appliedCount, String decision) {}

   public static void record(ItemStack result, ItemStack reagent, Holder<?> type, int appliedCount) {
      if (result == null || result.isEmpty() || reagent == null || reagent.isEmpty() || type == null || appliedCount <= 0) return;
      ResourceLocation orb = type.unwrapKey().map(key -> key.location()).orElse(null);
      ResourceLocation attribute = OrbUpgrades.id(type.value());
      ResourceLocation reagentId = BuiltInRegistries.ITEM.getKey(reagent.getItem());
      if (orb == null) orb = ResourceLocation.tryParse((reagentId == null ? "unknown" : reagentId.toString()) + "_resolved");
      if (orb == null) return;
      CompoundTag root = result.getOrCreateTag();
      ListTag history = root.getList(ROOT, Tag.TAG_COMPOUND);
      String orbText = orb.toString();
      for (int i = 0; i < history.size(); i++) {
         CompoundTag existing = history.getCompound(i);
         if (orbText.equals(existing.getString("Orb")) && existing.getInt("AppliedCount") >= appliedCount) return;
      }
      CompoundTag entry = new CompoundTag();
      entry.putString("Orb", orbText); entry.putString("Provider", orb.getNamespace());
      entry.putString("Attribute", attribute == null ? "unregistered" : attribute.toString());
      entry.putString("Reagent", reagentId == null ? "unknown" : reagentId.toString());
      entry.putInt("AppliedCount", appliedCount);
      entry.putString("Decision", OrbUpgrades.cap(type.value()) < 0 ? "provider-controlled native limit" : "Arcane Horizons adaptive cap accepted");
      history.add(entry);
      while (history.size() > MAX_ENTRIES) history.remove(0);
      root.put(ROOT, history);
   }

   public static List<Entry> read(ItemStack stack) {
      if (stack == null || !stack.hasTag()) return List.of();
      ListTag history = stack.getTag().getList(ROOT, Tag.TAG_COMPOUND); List<Entry> out = new ArrayList<>();
      for (int i = Math.max(0, history.size() - MAX_ENTRIES); i < history.size(); i++) {
         CompoundTag entry = history.getCompound(i);
         out.add(new Entry(entry.getString("Orb"), entry.getString("Provider"), entry.getString("Attribute"),
            entry.getString("Reagent"), Math.max(0, entry.getInt("AppliedCount")), entry.getString("Decision")));
      }
      return List.copyOf(out);
   }
}
