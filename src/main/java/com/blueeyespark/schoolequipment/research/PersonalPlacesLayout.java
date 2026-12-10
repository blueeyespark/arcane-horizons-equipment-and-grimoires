package com.blueeyespark.schoolequipment.research;

/** Geometry only: short windows use compact rows; narrow windows use a list without a map. */
public record PersonalPlacesLayout(boolean usable,int rows,int stride,int rowHeight,int mapWidth,int mapHeight,int listX,int listWidth,int controlWidth,int labelWidth) {
   public static final int BODY_Y=132;
   public static PersonalPlacesLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<220)return new PersonalPlacesLayout(false,0,0,0,0,0,0,0,0,0);
      int available=h-52-BODY_Y;
      int stride=available<44?34:44,rowHeight=available<44?30:40;
      int mapWidth=w<480?0:Math.min(190,(w-44)/3);
      int listX=mapWidth==0?14:mapWidth+26;
      return new PersonalPlacesLayout(true,Math.max(1,available/stride),stride,rowHeight,mapWidth,
         mapWidth==0?0:Math.max(10,Math.min(mapWidth,available-14)),listX,w-14-listX,(w-40)/3,w-150);
   }
}
