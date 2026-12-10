package com.blueeyespark.schoolequipment.client;

import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Presentation only: native slots, rename fields, recipe errors and armor previews remain native. */
public final class BookCombinerStyle {
   private BookCombinerStyle(){}
   public static boolean applies(AbstractContainerScreen<?> screen){return WorkshopReturnContext.book()!=null&&((screen.getMenu() instanceof SmithingMenu&&screen.getTitle().getString().equals("Master Grimoire - Smithing"))||(screen.getMenu() instanceof AnvilMenu&&screen.getTitle().getString().equals("Master Grimoire - Anvil")));}
   public static void background(GuiGraphics g,AbstractContainerScreen<?> screen,Font font){
      int x=screen.getGuiLeft(),y=screen.getGuiTop(),w=screen.getXSize(),h=screen.getYSize();
      g.fill(x-3,y-3,x+w+3,y+h+3,0xFF191426);
      g.fill(x-2,y-2,x+w+2,y+h+2,BookCoverTheme.palette().border());
      g.fillGradient(x,y,x+w,y+h,0xFFF5E9CC,0xFFE9DAB4);
      g.fill(x,y,x+w,y+19,BookCoverTheme.palette().header());
      g.fill(x,y+19,x+w,y+20,BookCoverTheme.palette().border());
      for(var slot:screen.getMenu().slots){
         g.fill(x+slot.x-1,y+slot.y-1,x+slot.x+17,y+slot.y+17,0xFFBDA77E);
         g.fillGradient(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xFFF5E9CC,0xFFE2D0A7);
      }
      boolean smith=screen.getMenu() instanceof SmithingMenu;
      g.drawString(font,smith?">":"+",x+(smith?81:62),y+49,0xFF743568,false);
      if(!smith)g.drawString(font,">",x+110,y+49,0xFF743568,false);
      var menu=screen.getMenu();int result=smith?3:2;
      boolean error=!menu.getSlot(result).hasItem()&&(smith?menu.getSlot(0).hasItem()&&menu.getSlot(1).hasItem()&&menu.getSlot(2).hasItem():menu.getSlot(0).hasItem()||menu.getSlot(1).hasItem());
      if(error)g.drawString(font,"x",x+(smith?81:110),y+49,0xFFAA3333,false);
   }
   /** Called in native label coordinates; the long server menu identity is never drawn as a title. */
   public static void labels(GuiGraphics g,AbstractContainerScreen<?> screen,Font font){
      g.drawString(font,screen.getMenu() instanceof SmithingMenu?"Smithing":"Anvil",8,6,0xFFFFEAB4,false);
      g.drawString(font,"Inventory",8,screen.getYSize()-94,0xFF743568,false);
   }
}
