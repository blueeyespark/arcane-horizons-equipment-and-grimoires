package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.RelicProvenance;
import com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries;
import java.util.*;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Bounded descriptive evidence only: never repairs, normalizes, sells or applies upgrades. */
public final class RelicAppraisal {
   public static final int MAX_RECORDS = 32, MAX_TEXT = 384;
   private RelicAppraisal() {}

   public static List<String> inspect(Player player, ItemStack original, boolean owned) {
      if (player.level().isClientSide) throw new IllegalStateException("Appraisal belongs to the server");
      ItemStack item = original.copy();
      List<String> out = new ArrayList<>();
      out.add(owned ? "APPRAISAL: owned variant, read-only snapshot."
         : "APPRAISAL: base example only; no ownership, purchase receipt or salvage entitlement is inferred.");
      out.add("Foreign affixes, set effects, spell storage and native progression are not decoded. Unknown data is preserved, not treated as absent.");
      if (owned && !item.isEmpty()) {
         try {
            int quote = RelicBuybackService.quote(item.copy());
            out.add(quote > 0 ? "One-item " + (RelicBuybackService.isOrdered(item) ? "exchange return" : "salvage") + " estimate: " + quote + " Insight."
               : "No positive one-item buyback/salvage quote under current AH rules.");
         } catch (RuntimeException | LinkageError unsafeQuote) { out.add("Buyback/salvage estimate unavailable for this provider data."); }
         out.add("Estimate only: move equipped gear to normal inventory/offhand and use Shop > Reclaim. Checkout revalidates the exact stack and price; appraisal never sells it.");
      } else out.add("Buyback/salvage estimate withheld for a base example. NEXT VARIANT selects an actual owned copy, if available.");
      if (RelicBuybackService.isOrdered(item)) {
         var receipt = item.getTag().getCompound(RelicBuybackService.ROOT);
         if (receipt.contains("Version", Tag.TAG_INT) && receipt.getInt("Version") == 2)
            out.add("Receipt: pooled stackable return entitlement; original order/source identity is not retained on this item.");
         else if (!receipt.contains("Version"))
            out.add("Receipt: legacy/nonstackable order data present. This is a local AH record, not proof of foreign acquisition or ownership history.");
         else out.add("Receipt: unrecognized version; no original purchase history is inferred.");
      } else out.add("Receipt: no AH exchange-order record. Native crafting/trading/loot history is unknown.");

      try {
         var data = EquipmentPlanning.upgradesForPlanning(item.copy(), player.level().registryAccess());
         List<String> installed = new ArrayList<>();
         for (var entry : NativeUpgradeEntries.read(data, player.level().registryAccess())) {
            installed.add("Installed orb: " + entry.id() + " | count " + entry.count());
         }
         installed.sort(String::compareTo);
         out.add(installed.isEmpty() ? "Installed orbs: none reported by the native upgrade data."
            : "Installed orbs: " + installed.size() + " definitions. Active counts below are separate from historical provenance.");
         out.addAll(installed.subList(0, Math.min(MAX_RECORDS, installed.size())));
         if (installed.size() > MAX_RECORDS) out.add("Additional installed orb definitions omitted by the appraisal limit.");
      } catch (RuntimeException | LinkageError unsafeUpgrade) {
         out.add("Installed orb data unresolved or malformed, or exceeds inspection limits. No active counts, empty-upgrade claim or remaining capacity is inferred.");
      }
      var history = RelicProvenance.read(item);
      out.add(history.isEmpty() ? "AH provenance: no retained records; this does not prove the item was never upgraded."
         : "AH provenance: " + history.size() + " retained records, at most the latest 32. Historical checkpoints, NOT extra active upgrade counts.");
      for (var entry : history) out.add("Provenance: " + text(entry.orb()) + " | recorded count " + entry.appliedCount()
         + " | provider " + text(entry.provider()) + " | reagent " + text(entry.reagent()) + " | " + text(entry.decision()));
      return out.stream().map(RelicAppraisal::text).toList();
   }
   /** Provider/tag text is descriptive, never Minecraft formatting or an executable action. */
   private static String text(String value) {
      StringBuilder clean = new StringBuilder();
      for (int i = 0; i < value.length() && clean.length() < MAX_TEXT; i++) {
         char c = value.charAt(i);
         if (c == '\u00a7') { if (i + 1 < value.length()) i++; continue; }
         clean.append(Character.isISOControl(c) || Character.getType(c) == Character.FORMAT ? ' ' : c);
      }
      if (value.length() > MAX_TEXT && clean.length() == MAX_TEXT) clean.replace(MAX_TEXT-3,MAX_TEXT,"...");
      return clean.toString();
   }
}
