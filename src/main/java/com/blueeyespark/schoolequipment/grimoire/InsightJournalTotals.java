package com.blueeyespark.schoolequipment.grimoire;

import java.util.List;

/** Rolling retained entries, explicitly not lifetime totals. Long arithmetic avoids display overflow. */
public record InsightJournalTotals(long earned,long spent,int retained){
   public static InsightJournalTotals of(List<GrimoireData.InsightEntry> history){
      long earned=0,spent=0;
      for(var entry:history){if(entry.amount()>0)earned+=(long)entry.amount();else spent-=(long)entry.amount();}
      return new InsightJournalTotals(earned,spent,history.size());
   }
}
