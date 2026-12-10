package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.storage.BookUnlockRules;
import com.blueeyespark.schoolequipment.grimoire.InsightAmounts;
import java.util.List;

/** Explains checkout readiness using the server snapshot, without granting access. */
public final class IndexUnlockStatus {
   public static String blocked(IndexFeature feature,long mask,boolean readOnly,
         BookUnlockRules.Payment payment,boolean insightAvailable,int insight,List<Integer> materials) {
      if ((mask & feature.bit()) != 0) return "";
      if (readOnly) return "Access is read-only. Refresh or ask the world host to check this book.";
      if (feature.parent()!=null && (mask & feature.parent().bit())==0)
         return "Unlock "+feature.parent().title()+" first. Your Insight and items are kept.";
      if (feature.automatic()) return "This section opens with its prerequisite; no separate payment.";
      if (payment==BookUnlockRules.Payment.INSIGHT) {
         if (!insightAvailable) return "Carry or equip a supported Grimoire to pay Insight. Lecterns can use items.";
         if (insight<feature.insight()) return "Need "+InsightAmounts.exact((long)feature.insight()-insight)+" more Insight.";
      } else {
         for(int i=0;i<feature.costs().size();i++)
            if(i>=materials.size()||materials.get(i)<feature.costs().get(i).count())
               return "Missing materials. Check inventory + storage, or choose Insight.";
      }
      return "";
   }
   private IndexUnlockStatus(){}
}
