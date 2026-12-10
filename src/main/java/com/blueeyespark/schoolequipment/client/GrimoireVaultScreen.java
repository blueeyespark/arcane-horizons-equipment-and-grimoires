package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.storage.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import java.util.UUID;

/** Native slot interactions with non-destructive search highlights and workshop navigation. */
public final class GrimoireVaultScreen extends ContainerScreen {
   private VaultScreenLayout layout;private EditBox search;private String query="";private Button back;
   private boolean embeddedDock;
   public WorkshopDockLayout.Box embeddedDockArea(){return layout!=null&&layout.toolsVisible()?new WorkshopDockLayout.Box(layout.toolsX()+4,topPos+164,104,26):null;}
   public void setEmbeddedDock(boolean value){embeddedDock=value;}
   private final UUID book;private final net.minecraft.client.gui.screens.Screen parent;
   public GrimoireVaultScreen(ChestMenu menu,Inventory inventory,Component title){super(menu,inventory,title);book=WorkshopReturnContext.book();parent=WorkshopReturnContext.parent();}
   private Button tool(String label,int dy,Runnable action){return addRenderableWidget(new Button(Button.builder(Component.literal(label),b->action.run()).bounds(layout.toolsX()+8,topPos+dy,96,20)){
      @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){GrimoirePageStyle.button(g,font,this,false);}
   });}
   @Override protected void init(){
      super.init();layout=new VaultScreenLayout(width,height);imageWidth=layout.width();leftPos=layout.left();topPos=layout.top();
      if(!layout.toolsVisible())return;
      search=new GrimoireEditBox(font,layout.toolsX()+10,topPos+34,92,14,Component.literal("Search vault items"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setHint(Component.literal("Name or item ID"));search.setMaxLength(64);search.setValue(query);search.setResponder(value->query=value);addRenderableWidget(search);
      tool("CLEAR SEARCH",101,()->{search.setValue("");setFocused(search);search.setFocused(true);});
      back=tool("WORKSHOP",129,()->{super.onClose();minecraft.setScreen(new BookStorageScreen(parent,book));});back.active=book!=null;
      back.setTooltip(Tooltip.create(Component.literal(book==null?"Open this vault from Storage & Workshop to retain its return route.":"Close the native vault safely and return to Storage & Workshop.")));
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(search!=null&&layout.toolsVisible()&&key==70&&hasControlDown()){setFocused(search);search.setFocused(true);return true;}
      if(search!=null&&search.isFocused()&&key!=256){if(search.keyPressed(key,scan,modifiers)||search.canConsumeInput())return true;}
      return super.keyPressed(key,scan,modifiers);
   }
   @Override public boolean mouseClicked(double mx,double my,int button){if(search!=null&&!search.isMouseOver(mx,my))search.setFocused(false);return super.mouseClicked(mx,my,button);}
   @Override protected void renderBg(GuiGraphics g,float tick,int mx,int my){
      int x=leftPos,y=topPos,w=VaultScreenLayout.GRID_WIDTH,h=imageHeight;
      g.fill(x-4,y-4,x+w+4,y+h+4,0xB0000000);g.fill(x-2,y-2,x+w+2,y+h+2,BookCoverTheme.palette().border());
      g.fillGradient(x,y,x+w,y+h,0xFFF5E9CC,0xFFE9DAB4);g.fill(x,y,x+w,y+15,BookCoverTheme.palette().header());g.fill(x,y+15,x+w,y+16,BookCoverTheme.palette().border());g.fill(x+5,y+126,x+w-5,y+127,0xFFCAB388);
      boolean filtering=!VaultSearch.normalize(query).isEmpty();boolean[] found=new boolean[BookVaults.SLOTS];int matches=0,items=0;
      for(int i=0;i<BookVaults.SLOTS;i++){var stack=menu.slots.get(i).getItem();found[i]=VaultSearch.matches(stack,query);if(found[i]){matches++;items+=stack.getCount();}}
      for(int i=0;i<menu.slots.size();i++){var slot=menu.slots.get(i);int sx=x+slot.x-1,sy=y+slot.y-1;boolean match=filtering&&i<BookVaults.SLOTS&&found[i];
         g.fill(sx,sy,sx+18,sy+18,match?0xFF865E19:0xFFBDA77E);g.fill(sx+1,sy+1,sx+17,sy+17,match?0xFFFFD86A:0xFFE4D4AD);g.fill(sx+1,sy+16,sx+17,sy+17,match?0xFFFFF0AC:0xFFF8EDCE);
      }
      if(layout!=null&&layout.toolsVisible()){
         int tx=layout.toolsX();g.fill(tx-2,y-2,tx+114,y+h+2,BookCoverTheme.palette().border());g.fillGradient(tx,y,tx+112,y+h,0xFFF5E9CC,0xFFE9DAB4);g.fill(tx,y,tx+112,y+23,BookCoverTheme.palette().header());
         g.drawString(font,"VAULT TOOLS",tx+8,y+8,0xFFFFD86A,false);GrimoirePageStyle.panel(g,tx+6,y+29,100,23);

         g.drawString(font,matches+(matches==1?" stack found":" stacks found"),tx+8,y+64,0xFF743568,false);g.drawString(font,items+(items==1?" item":" items"),tx+8,y+79,0xFF71533A,false);
         if(embeddedDock)g.drawString(font,"Drag rail to move",tx+8,y+198,0xFF71533A,false);else GrimoirePageStyle.wrapped(g,font,"Search highlights matching slots. All slots remain usable.",tx+8,y+163,96,44,0xFF71533A);
         g.drawString(font,"Ctrl+F to search",tx+8,y+h-12,0xFF743568,false);
      }
   }
   @Override protected void renderLabels(GuiGraphics g,int mx,int my){
      int used=0;for(int i=0;i<BookVaults.SLOTS;i++)if(!menu.slots.get(i).getItem().isEmpty())used++;
      String count=used+"/54";int available=VaultScreenLayout.GRID_WIDTH-24-font.width(count);
      g.drawString(font,GrimoirePageStyle.ellipsis(font,"PERSONAL VAULT",available),8,5,0xFFFFD86A,false);g.drawString(font,count,VaultScreenLayout.GRID_WIDTH-8-font.width(count),5,0xFFE6D3ED,false);g.drawString(font,playerInventoryTitle,8,inventoryLabelY,0xFF743568,false);
   }
}
