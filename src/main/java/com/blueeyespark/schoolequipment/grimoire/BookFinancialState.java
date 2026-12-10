package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.compat.legacy.LegacyGrimoireMigration;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;

/** Read-only checkout/journal gate. It never repairs or adopts unknown book financial data. */
public final class BookFinancialState {
   public static final int MAX_HISTORY=256;
   private BookFinancialState(){}
   public static boolean supported(ItemStack book){
      try {
         if(book==null||!GrimoireLocator.isMaster(book))return false;
         CompoundTag item=book.getTag();
         if(item!=null&&item.contains(GrimoireData.ROOT)){
            if(!item.contains(GrimoireData.ROOT,Tag.TAG_COMPOUND))return false;
            CompoundTag root=item.getCompound(GrimoireData.ROOT);
            if(root.contains("Format")&&(!root.contains("Format",Tag.TAG_INT)||root.getInt("Format")<0||root.getInt("Format")>GrimoireData.FORMAT))return false;
            if(root.contains("ArcaneInsight")&&(!root.contains("ArcaneInsight",Tag.TAG_INT)||root.getInt("ArcaneInsight")<0))return false;
            if(root.contains("InsightEconomyVersion")&&(!root.contains("InsightEconomyVersion",Tag.TAG_INT)||root.getInt("InsightEconomyVersion")<0||root.getInt("InsightEconomyVersion")>2))return false;
            if(root.contains("InsightHistory")){
               if(!(root.get("InsightHistory") instanceof ListTag history)||history.size()>MAX_HISTORY||!history.isEmpty()&&history.getElementType()!=Tag.TAG_COMPOUND)return false;
               for(Tag raw:history){var entry=(CompoundTag)raw;if(!entry.contains("Amount",Tag.TAG_INT)||!entry.contains("Reason",Tag.TAG_STRING))return false;}
            }
         }
         // Legacy migration is permitted only when its copy-based preservation checks succeed.
         return LegacyGrimoireMigration.migrate(book.copy().getOrCreateTag()).usable();
      }catch(RuntimeException|LinkageError unsupportedProvider){return false;}
   }
}
