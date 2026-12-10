package com.blueeyespark.schoolequipment.grimoire;

/** Pixel geometry independent of the renderer, including the high-GUI-scale compact view. */
public record PlanningWorkspaceLayout(int listTop,int pagerY,int rows) {
   public static final int ROW_STEP=36, CARD_HEIGHT=32;
   public static boolean supported(int width,int height){return width>=320&&height>=224;}
   public boolean containsList(double x,double y,int width){
      return rows>0&&x>=14&&x<width-14&&y>=listTop&&y<listTop+rows*ROW_STEP-4;
   }
   public static PlanningWorkspaceLayout of(int height,boolean editing){
      int top=editing?208:94,pager=height-34;
      return new PlanningWorkspaceLayout(top,pager,Math.max(0,(pager-6-top+ROW_STEP-CARD_HEIGHT)/ROW_STEP));
   }
}
