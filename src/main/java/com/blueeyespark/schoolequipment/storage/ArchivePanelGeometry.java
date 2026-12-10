package com.blueeyespark.schoolequipment.storage;
import java.util.*;
/** Shared geometry used by rendering, hit testing and headless bounds checks. */
public final class ArchivePanelGeometry {
   public enum Kind { TOOLS, CRAFTING, ANVIL, SMITHING, VAULT, FURNACE, UNCRAFTING, GRINDSTONE, STONECUTTER, ENCHANTING, CARTOGRAPHY, LOOM, BLAST_FURNACE, SMOKER, BREWING, CAMPFIRE, COMPOSTER }
   public static final int WIDTH=124,HEADER=20,BUTTON=16;
   public static final WorkshopDockLayout.Box RECIPE=new WorkshopDockLayout.Box(76,64,40,14);
   private ArchivePanelGeometry(){}
   /** Empty-slot guidance is separate from custody: preview cells remain non-interactive. */
   public static String hint(Kind k,int index){return switch(k){
      case CRAFTING->index==36?"Crafted result. Click to take; Shift-click to move.":"Crafting ingredient. Use recipe transfer to load a complete set from inventory and storage.";
      case SMITHING->index==75?"Smithing template":index==76?"Equipment to upgrade or trim":index==77?"Upgrade or trim material":"Smithing result. Native template and material costs apply.";
      case ANVIL->index==72?"Item to repair, combine or rename":index==73?"Repair material, compatible equipment or enchanted book":"Anvil result. Native experience costs apply.";
      case UNCRAFTING->index==49?"Plain crafted item to recover. RECIPE: UNCRAFT lets recipe transfer load it from inventory and storage.":"Recovered material preview only. Choose RECOVER to exchange the required input items for these materials.";
      case GRINDSTONE->index<61?"Equipment to disenchant or repair":"Recovery preview only. Removed enchantments become separate stored books after RECOVER.";
      case STONECUTTER->index==70?"Stonecutting input. Recipe transfer selects the requested output.":"Stonecutting preview. Choose STORE to consume input and store the result.";
      case FURNACE->index==46?"Smelting input":index==47?"Furnace fuel":"Smelted output. Click to take or STORE to archive it.";
      default->"";
   };}
   public static BookStation station(Kind k){try{return BookStation.valueOf(k.name());}catch(IllegalArgumentException absent){return null;}}
   public static int actionY(Kind k,boolean owned){return k==Kind.TOOLS?96:!owned?54:k==Kind.ENCHANTING||k==Kind.CRAFTING||k==Kind.UNCRAFTING?102:k==Kind.VAULT?58:82;}
   public static int height(Kind k,boolean owned){return actionY(k,owned)+24;}
   public static List<Integer> slots(Kind k){var s=station(k);int first,end;if(s!=null){first=ArchiveStations.first(s);end=first+ArchiveStations.count(s);}else{first=switch(k){case CRAFTING->36;case ANVIL->72;case SMITHING->75;case FURNACE->46;case UNCRAFTING->49;case GRINDSTONE->59;case STONECUTTER->70;default->0;};end=switch(k){case CRAFTING->46;case ANVIL->75;case SMITHING->79;case FURNACE->49;case UNCRAFTING->59;case GRINDSTONE->70;case STONECUTTER->72;default->0;};}var out=new ArrayList<Integer>();for(int i=first;i<end;i++)if(s==null||ArchiveStations.visible(i))out.add(i);return List.copyOf(out);}
   public static WorkshopDockLayout.Box slot(Kind k,int index){int x,y;var s=station(k);
      if(s!=null){int i=index-ArchiveStations.first(s);x=ArchiveStations.result(index)?94:s==BookStation.BREWING?(i<3?8+i*22:i==3?30:82):(s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER)&&i==1?8:8+i*(s==BookStation.LOOM?22:36);y=s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER?(i==0?26:i==1?55:39):s==BookStation.BREWING?(i<3?47:24):s==BookStation.ENCHANTING?24:s==BookStation.LOOM?26:39;}
      else if(k==Kind.CRAFTING){x=index==36?94:8+(index-37)%3*18;y=index==36?44:26+(index-37)/3*18;}
      else if(k==Kind.ANVIL||k==Kind.SMITHING){boolean smith=k==Kind.SMITHING;int i=index-(smith?75:72);x=index==(smith?78:74)?94:8+i*(smith?22:36);y=smith?37:43;}
      else if(k==Kind.FURNACE){x=index==48?94:8;y=index==46?26:index==47?55:39;}
      else if(k==Kind.STONECUTTER){x=index==70?8:94;y=39;}
      else{int start=k==Kind.GRINDSTONE?61:50;boolean input=index<start;x=input?8:64+(index-start)%3*18;y=input?(k==Kind.GRINDSTONE?(index==59?28:57):43):26+(index-start)/3*18;}
      return new WorkshopDockLayout.Box(x,y,16,16);
   }
   public static List<WorkshopDockLayout.Box> controls(Kind k,boolean owned){var out=new ArrayList<WorkshopDockLayout.Box>();int y=actionY(k,owned);if(k==Kind.TOOLS){for(int top:new int[]{24,42,60,78,96})out.add(new WorkshopDockLayout.Box(7,top,110,16));return out;}if(owned&&k==Kind.ENCHANTING)for(int i=0;i<3;i++)out.add(new WorkshopDockLayout.Box(7,44+i*18,110,16));if(owned&&k==Kind.LOOM)out.add(new WorkshopDockLayout.Box(7,56,110,16));if(owned&&k==Kind.CRAFTING)out.add(RECIPE);if(owned&&(k==Kind.CRAFTING||k==Kind.UNCRAFTING))out.add(new WorkshopDockLayout.Box(7,82,110,16));out.add(new WorkshopDockLayout.Box(7,y,110,16));return List.copyOf(out);}
}
