package com.blueeyespark.schoolequipment.research;

/** Space for the full historical report stays separate from editing and navigation. */
public record SharedLibraryReaderLayout(boolean usable,int rows,int bodyBottom,int editorY,int editorWidth) {
   public static SharedLibraryReaderLayout of(int width,int height,boolean editing){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<220)return new SharedLibraryReaderLayout(false,0,0,0,0);
      int bottom=h-(editing?110:64);
      return new SharedLibraryReaderLayout(true,Math.max(1,(bottom-48)/11),bottom,h-86,w-132);
   }
}
