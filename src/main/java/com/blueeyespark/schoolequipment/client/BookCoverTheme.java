package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.research.*;
import java.util.UUID;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;

/** Only correlated server-confirmed preferences enter this connection/player-scoped display cache. */
public final class BookCoverTheme{
   private static WeakReference<Object> connection=new WeakReference<>(null);private static UUID player;
   private static ResearchTrophies.Badge selected;
   private BookCoverTheme(){}
   public static void confirmed(ResearchTrophies.Badge cover){
      var mc=Minecraft.getInstance();connection=new WeakReference<>(mc.getConnection());player=mc.player==null?null:mc.player.getUUID();selected=cover;
   }
   public static ResearchCovers.Palette palette(){
      var mc=Minecraft.getInstance();
      var confirmedConnection=connection.get();
      return confirmedConnection!=null&&confirmedConnection==mc.getConnection()&&mc.player!=null&&mc.player.getUUID().equals(player)?ResearchCovers.palette(selected):ResearchCovers.DEFAULT;
   }
}
