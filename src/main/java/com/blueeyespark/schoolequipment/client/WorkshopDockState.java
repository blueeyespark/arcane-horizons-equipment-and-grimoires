package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.storage.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import java.util.UUID;

/** Client navigation/request state only; every station open is authenticated again on the server. */
public final class WorkshopDockState {
   private static UUID pending,requestedBook;private static long deadline,lastRequest;
   private static BookServices.Service requestedService;
   private static String notice="";private static double fx=-1,fy=-1;private static boolean horizontal;
   private WorkshopDockState(){}
   public static boolean busy(){if(pending!=null&&System.nanoTime()>deadline){pending=null;notice="No response. Try the tab again.";}return pending!=null;}
   public static String notice(){busy();return notice;}
   public static Integer savedX(int width){return fx<0?null:(int)Math.round(fx*width);}
   public static Integer savedY(int height){return fy<0?null:(int)Math.round(fy*height);}
   public static boolean horizontal(){return horizontal;}
   public static void moved(WorkshopDockLayout.Placement placement,int width,int height){fx=placement.box().x()/(double)Math.max(1,width);fy=placement.box().y()/(double)Math.max(1,height);horizontal=placement.horizontal();}
   public static void open(BookServices.Service service){open(service,WorkshopReturnContext.archive());}
   public static void openVault(){open(BookServices.Service.VAULT,false);}
   private static void open(BookServices.Service service,boolean archive){
      UUID book=WorkshopReturnContext.book();long now=System.nanoTime();if(book==null||busy()||lastRequest!=0&&now-lastRequest<250_000_000L)return;
      if(!WorkshopReturnContext.unlocked(service)){notice="Locked. Unlock this service in Workshop.";return;}
      pending=UUID.randomUUID();requestedBook=book;requestedService=service;deadline=now+3_000_000_000L;lastRequest=now;notice="Opening "+service.name().toLowerCase(java.util.Locale.ROOT)+"...";
      var action=WorkshopDockRoute.action(service,archive);
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestBookStoragePacket(book,pending,action,0,BookServices.RULE_VERSION));
   }
   public static void accept(BookStorageSnapshotPacket packet){
      if(!busy()||!packet.request().equals(pending)||!packet.book().equals(requestedBook)||!packet.book().equals(WorkshopReturnContext.book()))return;
      pending=null;WorkshopReturnContext.confirm(packet);notice=packet.notice();
   }
   public static void resetRequests(){pending=null;requestedBook=null;requestedService=null;notice="";lastRequest=0;}
   public static void opened(BookServices.Service service){if(service==requestedService){pending=null;notice="";}}
   public static void home(Screen screen){UUID book=WorkshopReturnContext.book();if(book==null||busy())return;var parent=WorkshopReturnContext.parent();screen.onClose();Minecraft.getInstance().setScreen(new BookStorageScreen(parent,book));}
}
