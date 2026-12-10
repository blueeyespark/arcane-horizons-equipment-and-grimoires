package com.blueeyespark.schoolequipment.storage;

/** Native 176x222 slot grid stays intact; optional tools sit beside it. */
public record VaultScreenLayout(int screenWidth,int screenHeight){
   public static final int GRID_WIDTH=176,GRID_HEIGHT=222,TOOLS_WIDTH=112,GAP=8;
   public boolean toolsVisible(){return screenWidth>=304&&screenHeight>=230;}
   public int width(){return GRID_WIDTH+(toolsVisible()?GAP+TOOLS_WIDTH:0);}
   public int left(){return (screenWidth-width())/2;}
   public int top(){return (screenHeight-GRID_HEIGHT)/2;}
   public int toolsX(){return left()+GRID_WIDTH+GAP;}
}
