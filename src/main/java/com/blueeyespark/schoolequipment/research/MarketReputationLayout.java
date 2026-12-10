package com.blueeyespark.schoolequipment.research;

/** Bounded reputation summary and scrollable explanation geometry. */
public record MarketReputationLayout(boolean usable,int rows,int bodyBottom) {
   public static final int BODY_Y=112;
   public static MarketReputationLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<220)return new MarketReputationLayout(false,0,0);
      int bottom=h-52;
      return new MarketReputationLayout(true,Math.max(1,(bottom-BODY_Y)/11),bottom);
   }
   public static int nextMilestone(int points){
      if(points<0||points>100)throw new IllegalArgumentException("Reputation points");
      return points<10?10:points<30?30:points<60?60:100;
   }
}
