package com.blueeyespark.schoolequipment.grimoire;

/** Relative to the content page, never the global book header. Shared by drawing and hit testing. */
public final class LedgerServiceLayout {
   public static final int Y=78,HEIGHT=20;
   private LedgerServiceLayout(){}
   public static int x(int width,int service){return width-(service==0?94:182);}
   public static int width(int service){return service==0?80:82;}
   public static boolean shown(int width,int service){return width>=(service==0?240:360);}
   public static int headingWidth(int width){return Math.max(1,width-(shown(width,1)?206:118));}
   public static boolean contains(double mx,double my,int contentX,int contentY,int width,int service){return shown(width,service)&&mx>=contentX+x(width,service)&&mx<contentX+x(width,service)+width(service)&&my>=contentY+Y&&my<contentY+Y+HEIGHT;}
}
