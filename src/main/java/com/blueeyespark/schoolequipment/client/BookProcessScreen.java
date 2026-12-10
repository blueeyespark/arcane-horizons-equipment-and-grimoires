package com.blueeyespark.schoolequipment.client;
import com.blueeyespark.schoolequipment.storage.BookProcessMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
/** Storage exception: a compact workstation, with real slots and an ordinary return dock. */
public final class BookProcessScreen extends AbstractContainerScreen<BookProcessMenu> {
   public BookProcessScreen(BookProcessMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=176;imageHeight=166;inventoryLabelY=73;}
   @Override protected void renderBg(GuiGraphics g,float tick,int mx,int my){GrimoirePageStyle.panel(g,leftPos,topPos,imageWidth,imageHeight);g.fill(leftPos+1,topPos+1,leftPos+175,topPos+20,BookCoverTheme.palette().header());g.drawString(font,menu.station.title(),leftPos+8,topPos+7,0xFFFFEAB4,false);for(var slot:menu.slots){g.fill(leftPos+slot.x-1,topPos+slot.y-1,leftPos+slot.x+17,topPos+slot.y+17,0xFFBDA77E);g.fill(leftPos+slot.x,topPos+slot.y,leftPos+slot.x+16,topPos+slot.y+16,0xFFE4D4AD);}g.drawString(font,">",leftPos+85,topPos+39,0xFF743568,false);int bar=(int)Math.min(60,(long)menu.progress()*60/menu.duration());g.fill(leftPos+57,topPos+62,leftPos+117,topPos+65,0xFFCDBB98);g.fill(leftPos+57,topPos+62,leftPos+57+bar,topPos+65,0xFF977096);}
   @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xFF71533A,false);}
   @Override public void render(GuiGraphics g,int mx,int my,float tick){renderBackground(g);super.render(g,mx,my,tick);renderTooltip(g,mx,my);}
}
