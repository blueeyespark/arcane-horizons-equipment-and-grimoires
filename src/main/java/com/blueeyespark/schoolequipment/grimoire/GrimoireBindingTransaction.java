package com.blueeyespark.schoolequipment.grimoire;

import net.minecraft.world.item.ItemStack;

public final class GrimoireBindingTransaction {
   private GrimoireBindingTransaction() {
   }

   public static GrimoireBindingTransaction.Preview preview(ItemStack master, ItemStack source) {
      if (master != null && !master.isEmpty()) {
         if (source != null && !source.isEmpty()) {
            GrimoireImportService.ImportResult imported = GrimoireImportService.importBook(master, source);
            String failure = GrimoireImportService.hasLockedSchool(master,source)?"school_locked": imported.duplicate() ? "duplicate_source" : imported.noProgress() ? "no_progress" : "unknown_school_or_not_spellbook";
            return imported.pagesTouched() <= 0
               ? new GrimoireBindingTransaction.Preview(false, master.copy(), imported.spellsRead(), imported.discovered(), imported.upgraded(), imported.insight(), 0, failure)
               : new GrimoireBindingTransaction.Preview(true, imported.result(), imported.spellsRead(), imported.discovered(), imported.upgraded(), imported.insight(), imported.pagesTouched(), "ok");
         } else {
            return new GrimoireBindingTransaction.Preview(false, master.copy(), 0, 0, 0, 0, 0, "missing_source");
         }
      } else {
         return new GrimoireBindingTransaction.Preview(false, ItemStack.EMPTY, 0, 0, 0, 0, 0, "missing_master");
      }
   }

   public static record Preview(boolean success, ItemStack result, int spellsImported, int discovered, int upgraded, int insight, int pagesTouched, String reason) {
   }
}
