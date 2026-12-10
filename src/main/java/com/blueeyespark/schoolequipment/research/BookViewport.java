package com.blueeyespark.schoolequipment.research;

/** Keeps secondary reading pages at the same useful density as the opening book. */
public record BookViewport(float scale,int width,int height){
   public static BookViewport of(int physicalWidth,int physicalHeight){
      int w=Math.max(1,physicalWidth),h=Math.max(1,physicalHeight);
      float scale=Math.max(0.65f,Math.min(1f,Math.min(w/700f,h/390f)));
      return new BookViewport(scale,(int)(w/scale),(int)(h/scale));
   }
   public double local(double coordinate){return coordinate/scale;}
   /** The compact Index uses the Archive's exact 392x286 book and header allowance. */
   public static BookViewport codex(int physicalWidth,int physicalHeight){
      int w=Math.max(1,physicalWidth),h=Math.max(1,physicalHeight);
      float scale=Math.max(0.01f,Math.min(1f,Math.min((w-24)/408f,(h-24)/328f)));
      return new BookViewport(scale,(int)(w/scale),(int)(h/scale));
   }
}
