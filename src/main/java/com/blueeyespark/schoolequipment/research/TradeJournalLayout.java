package com.blueeyespark.schoolequipment.research;

/** Bounded full-report journal geometry, shared across market, relic orders and Insight views. */
public record TradeJournalLayout(boolean usable,int rows,int tabWidth,int rangeWidth) {
   public static TradeJournalLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<192)return new TradeJournalLayout(false,0,0,0);
      return new TradeJournalLayout(true,Math.max(1,(h-160)/12),(w-40)/3,Math.max(1,w-218));
   }
}
