package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.storage.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Five compact item tabs. Only the visible rail grip starts a drag; slot areas stay uncovered. */
public final class WorkshopDockWidget extends AbstractWidget {
   private WorkshopDockLayout.Placement placement;private WorkshopDockLayout.Box menu;
   private final Screen screen;private final BookServices.Service current;private boolean dragging;private int focusedTab;private double grabX,grabY;
   private static final Item[] ICONS={Items.BOOK,Items.CHEST,Items.CRAFTING_TABLE,Items.SMITHING_TABLE,Items.ANVIL};
   private static final String[] NAMES={"Storage","Vault","Crafting","Smithing","Anvil"};
   public WorkshopDockWidget(Screen screen,BookServices.Service current,WorkshopDockLayout.Placement placement,WorkshopDockLayout.Box menu){
      super(placement.box().x(),placement.box().y(),placement.box().width(),placement.box().height(),Component.literal("Workshop tabs"));this.screen=screen;this.current=current;this.placement=placement;this.menu=menu;
   }
   private boolean grip(double mx,double my){return placement.box().contains(mx,my)&&(placement.horizontal()?my>=getY()+22:mx>=getX()+22);}
   private boolean enabled(int tab){return tab==0?WorkshopReturnContext.book()!=null:WorkshopReturnContext.unlocked(BookServices.Service.values()[tab-1]);}
   private void activate(int tab){if(tab<0||tab>4||!enabled(tab)||WorkshopDockState.busy())return;if(tab==0)WorkshopDockState.home(screen);else{var service=BookServices.Service.values()[tab-1];if(service!=current)WorkshopDockState.open(service);}}
   @Override public void onClick(double mx,double my){dragging=grip(mx,my);grabX=mx-getX();grabY=my-getY();if(!dragging){focusedTab=WorkshopDockLayout.tab(placement,mx,my);activate(focusedTab);}}
   @Override protected void onDrag(double mx,double my,double dx,double dy){
      if(!dragging)return;var moved=WorkshopDockLayout.drag(placement.box(),menu,screen.width,screen.height,(int)Math.round(mx-grabX),(int)Math.round(my-grabY));
      placement=new WorkshopDockLayout.Placement(moved,placement.horizontal(),placement.embedded()&&moved.equals(placement.box()));setX(moved.x());setY(moved.y());if(screen instanceof GrimoireVaultScreen vault)vault.setEmbeddedDock(placement.embedded());WorkshopDockState.moved(placement,screen.width,screen.height);
   }
   @Override public void onRelease(double mx,double my){dragging=false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(key==263||key==265){focusedTab=(focusedTab+4)%5;return true;}if(key==262||key==264){focusedTab=(focusedTab+1)%5;return true;}if(key==257||key==32){activate(focusedTab);return true;}return super.keyPressed(key,scan,modifiers);
   }
   @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){
      if(screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> container){
         var now=WorkshopDockEvents.bounds(container);
         if(!now.equals(menu)||!placement.embedded()&&!WorkshopDockLayout.safe(placement.box(),now,screen.width,screen.height)){
            menu=now;var embedded=screen instanceof GrimoireVaultScreen vault?vault.embeddedDockArea():null;
            var next=WorkshopDockLayout.choose(screen.width,screen.height,menu,embedded,getX(),getY(),placement.horizontal());
            if(next==null){active=false;return;}active=true;placement=next;setX(next.box().x());setY(next.box().y());if(screen instanceof GrimoireVaultScreen vault)vault.setEmbeddedDock(next.embedded());
         }
      }
      int x=getX(),y=getY();g.fill(x-1,y-1,x+width+1,y+height+1,BookCoverTheme.palette().border());g.fill(x,y,x+width,y+height,0xFF30223F);
      for(int tab=0;tab<5;tab++){int tx=x+(placement.horizontal()?2+tab*20:2),ty=y+(placement.horizontal()?2:2+tab*20);boolean selected=tab>0&&BookServices.Service.values()[tab-1]==current,allowed=enabled(tab);
         g.fill(tx,ty,tx+20,ty+20,selected?0xFF713A70:0xFF4B3156);if(selected)g.fill(tx,ty+18,tx+20,ty+20,0xFFFFD86A);
         g.renderItem(new ItemStack(ICONS[tab]),tx+2,ty+2);if(!allowed)g.fill(tx,ty,tx+20,ty+20,0x88756669);
         if(isFocused()&&focusedTab==tab){g.fill(tx,ty,tx+20,ty+1,0xFFFFEAB4);g.fill(tx,ty,tx+1,ty+20,0xFFFFEAB4);}
      }
      if(placement.horizontal())g.fill(x+3,y+23,x+width-3,y+25,grip(mx,my)||dragging?0xFFFFD86A:0xFFB79558);else g.fill(x+23,y+3,x+25,y+height-3,grip(mx,my)||dragging?0xFFFFD86A:0xFFB79558);
      int hovered=WorkshopDockLayout.tab(placement,mx,my);int narrated=hovered>=0?hovered:focusedTab;
      String label=grip(mx,my)?"Drag the gold rail grip to move tabs. Tabs stay clear of inventory slots.":(narrated==1&&WorkshopReturnContext.archive()?"Archive":NAMES[Math.max(0,narrated)])+(enabled(Math.max(0,narrated))?"":" ? locked; open Storage for requirements");
      if(WorkshopDockState.busy())label+=" | Opening...";else if(!WorkshopDockState.notice().isEmpty())label+="\n"+WorkshopDockState.notice();setMessage(Component.literal(label));setTooltip(Tooltip.create(Component.literal(label)));
   }
   @Override protected void updateWidgetNarration(NarrationElementOutput output){defaultButtonNarrationText(output);}
}
