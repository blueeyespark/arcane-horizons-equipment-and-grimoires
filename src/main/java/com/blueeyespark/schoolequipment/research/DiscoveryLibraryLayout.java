package com.blueeyespark.schoolequipment.research;

/** Separate tab, search, action/note, entry and footer bands at supported scales. */
public record DiscoveryLibraryLayout(boolean usable,int bodyY,int rows,int rowHeight,int footerY){
   public static DiscoveryLibraryLayout of(int w,int h,boolean note){int body=note?156:130;boolean usable=w>=320&&h>=260;return new DiscoveryLibraryLayout(usable,body,usable?Math.max(1,(h-52-body)/34):0,30,h-42);}
}
