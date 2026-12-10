package com.blueeyespark.schoolequipment.client;

import java.util.UUID;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;

/** A navigation hint, never access authority. Scoped to the current connection and player. */
public final class WorkshopReturnContext {
   private static WeakReference<Object> connection=new WeakReference<>(null);private static UUID actor,book;private static UUID capacityBook;private static int unlocked;private static boolean archive;private static net.minecraft.client.gui.screens.Screen parent;
   private WorkshopReturnContext(){}
   public static void remember(UUID id,net.minecraft.client.gui.screens.Screen returnTo,com.blueeyespark.schoolequipment.network.BookStorageSnapshotPacket snapshot){archive=false;parent=returnTo;var client=Minecraft.getInstance();if(connection.get()!=client.getConnection()||!java.util.Objects.equals(actor,client.player==null?null:client.player.getUUID()))WorkshopDockState.resetRequests();connection=new WeakReference<>(client.getConnection());actor=client.player==null?null:client.player.getUUID();book=id;confirm(snapshot);}
   public static UUID book(){var client=Minecraft.getInstance();if(book==null||client.getConnection()==null||connection.get()!=client.getConnection()||client.player==null||!client.player.getUUID().equals(actor))return null;return book;}
   public static net.minecraft.client.gui.screens.Screen parent(){return book()==null?null:parent;}
   public static void confirm(com.blueeyespark.schoolequipment.network.BookStorageSnapshotPacket snapshot){if(snapshot==null||book()==null||!book.equals(snapshot.book()))return;unlocked=snapshot.readOnly()?0:(snapshot.vault()?1:0)|(snapshot.crafting()?2:0)|(snapshot.smithing()?4:0)|(snapshot.anvil()?8:0);}
   public static void archive(boolean value){archive=value;}
   public static boolean archive(){return book()!=null&&archive;}
   public static boolean unlocked(com.blueeyespark.schoolequipment.storage.BookServices.Service service){return book()!=null&&(unlocked&(1<<service.ordinal()))!=0;}
   public static void wantCapacity(UUID id){capacityBook=id;}
   public static boolean consumeCapacity(UUID id){if(book()==null||!java.util.Objects.equals(capacityBook,id))return false;capacityBook=null;return true;}
   public static void clear(){capacityBook=null;connection=new WeakReference<>(null);actor=null;book=null;parent=null;unlocked=0;archive=false;WorkshopDockState.resetRequests();ArchiveSidePanels.reset();}
}

