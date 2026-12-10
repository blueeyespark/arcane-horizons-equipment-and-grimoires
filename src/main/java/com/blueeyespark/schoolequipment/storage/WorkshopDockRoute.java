package com.blueeyespark.schoolequipment.storage;

import com.blueeyespark.schoolequipment.network.RequestBookStoragePacket;

/** Keep the selected storage destination while moving between native workspaces. */
public final class WorkshopDockRoute {
   private WorkshopDockRoute(){}
   public static RequestBookStoragePacket.Action action(BookServices.Service service,boolean archive){return switch(service){
      case VAULT->RequestBookStoragePacket.Action.OPEN_ARCHIVE;
      case CRAFTING->RequestBookStoragePacket.Action.OPEN_CRAFTING;
      case SMITHING->RequestBookStoragePacket.Action.OPEN_SMITHING;
      case ANVIL->RequestBookStoragePacket.Action.OPEN_ANVIL;
   };}
}
