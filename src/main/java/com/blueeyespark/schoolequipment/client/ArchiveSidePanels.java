package com.blueeyespark.schoolequipment.client;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.storage.ArchivePanelGeometry.Kind;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Independent, collapsible workspace cards. Only native menus ever own station input/output slots. */
final class ArchiveSidePanels {

   private static final EnumMap<Kind,double[]> SAVED=new EnumMap<>(Kind.class);
   private static final EnumMap<Kind,double[]> TAB_SAVED=new EnumMap<>(Kind.class);
   private static final EnumSet<Kind> OPEN=EnumSet.noneOf(Kind.class);
   private boolean picker;private int pickerPage;
   private int page;private int pointerX,pointerY;private final BookArchiveScreen screen;private final EnumMap<Kind,WorkshopDockLayout.Box> boxes=new EnumMap<>(Kind.class);
   private final EnumSet<Kind> expanded=EnumSet.noneOf(Kind.class),activated=EnumSet.noneOf(Kind.class);private Kind modal,dragging;private double grabX,grabY;
   ArchiveSidePanels(BookArchiveScreen screen){this.screen=screen;layout();reflowClosed();for(var kind:EnumSet.copyOf(OPEN))toggle(kind);}
   private boolean visible(Kind k){return k!=Kind.VAULT&&(expanded.contains(k)||k==dragging||ArchiveWorkspaceLayout.index(k)/8==page);}
   static void reset(){SAVED.clear();TAB_SAVED.clear();OPEN.clear();}
   private WorkshopDockLayout.Box terminal(){return new WorkshopDockLayout.Box(screen.getGuiLeft()-3,screen.getGuiTop()-3,screen.getXSize()+6,screen.getYSize()+6);}
   private void layout(){int i=0;for(var kind:Kind.values()){var saved=TAB_SAVED.get(kind);var box=new WorkshopDockLayout.Box(screen.getGuiLeft()-31,screen.getGuiTop()+i++*30,26,26);
      if(saved!=null)box=TerminalPanelLayout.move(box,terminal(),List.of(),screen.width,screen.height,(int)(saved[0]*screen.width),(int)(saved[1]*screen.height));
      if(!box.fits(screen.width,screen.height)||box.overlaps(terminal()))box=new WorkshopDockLayout.Box(screen.getGuiLeft()+screen.getXSize()+5,screen.getGuiTop()+(i-1)*30,26,26);boxes.put(kind,box);}}
   private List<WorkshopDockLayout.Box> others(Kind except){var list=new ArrayList<WorkshopDockLayout.Box>();for(var k:Kind.values())if(k!=except&&expanded.contains(k)&&k!=modal)list.add(boxes.get(k));return list;}
   private BookServices.Service service(Kind k){return switch(k){case CRAFTING->BookServices.Service.CRAFTING;case ANVIL->BookServices.Service.ANVIL;case SMITHING->BookServices.Service.SMITHING;default->BookServices.Service.VAULT;};}
   private boolean combiner(Kind k){return k==Kind.ANVIL||k==Kind.SMITHING;}
   private boolean work(Kind k){return k==Kind.FURNACE||k==Kind.UNCRAFTING||k==Kind.GRINDSTONE||k==Kind.STONECUTTER;}
   private BookStation station(Kind k){try{return BookStation.valueOf(k.name());}catch(IllegalArgumentException absent){return null;}}
   private boolean owned(Kind k){if(station(k)!=null)return screen.stationOwned(station(k));return k==Kind.GRINDSTONE||k==Kind.STONECUTTER?screen.processingOwned(k==Kind.GRINDSTONE):work(k)?screen.workOwned(k==Kind.FURNACE):WorkshopReturnContext.unlocked(service(k));}
   private String lockedReason(Kind k){
      if(k!=Kind.VAULT&&!WorkshopReturnContext.unlocked(BookServices.Service.VAULT))return "Unlock Arcane Storage first. Items and Insight are kept.";
      if(k!=Kind.VAULT&&k!=Kind.CRAFTING&&!WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING))return "Unlock Crafting first, then this workspace.";
      return "View this workspace's item or Insight cost. Nothing is spent until you confirm.";
   }
   private void mode(Kind k,boolean open){if(k==Kind.GRINDSTONE||k==Kind.STONECUTTER)screen.processingMode(k==Kind.GRINDSTONE,open);else screen.workMode(k==Kind.FURNACE,open);}
   private String title(Kind k){if(station(k)!=null)return station(k).title();return k==Kind.GRINDSTONE?"Grindstone":k==Kind.STONECUTTER?"Stonecutter":k==Kind.FURNACE?"Furnace":k==Kind.UNCRAFTING?"Uncrafting":k==Kind.TOOLS?"Tools":k==Kind.VAULT?"Arcane Storage":BookStorageScreen.name(service(k));}
   private Item icon(Kind k){if(station(k)!=null)return station(k).icon();return k==Kind.GRINDSTONE?Items.GRINDSTONE:k==Kind.STONECUTTER?Items.STONECUTTER:k==Kind.FURNACE?Items.FURNACE:k==Kind.UNCRAFTING?Items.CRAFTING_TABLE:k==Kind.TOOLS?Items.COMPASS:k==Kind.VAULT?Items.CHEST:BookStorageScreen.icon(service(k));}
   private int actionY(Kind k){return ArchivePanelGeometry.actionY(k,owned(k));}
   private int cardHeight(Kind k){return ArchivePanelGeometry.height(k,owned(k));}
   private void toggle(Kind k){if(k==Kind.VAULT)return;if(expanded.remove(k)){activated.remove(k);if(station(k)!=null)screen.stationMode(station(k),false);if(combiner(k))screen.combinerMode(k==Kind.SMITHING,false);if(work(k))mode(k,false);if(k==Kind.CRAFTING)screen.craftingMode(false);OPEN.remove(k);if(modal==k)modal=null;restore(k);reflowClosed();return;}var saved=SAVED.get(k);var anchor=saved==null?boxes.get(k):new WorkshopDockLayout.Box((int)(saved[0]*screen.width),(int)(saved[1]*screen.height),26,26);var next=TerminalPanelLayout.expand(anchor,terminal(),others(k),screen.width,screen.height,cardHeight(k));boxes.put(k,next.box());expanded.add(k);OPEN.add(k);activate(k);if(next.modal())modal=k;reflowClosed();}
   private void activate(Kind k){if(!owned(k)||!activated.add(k))return;if(station(k)!=null)screen.stationMode(station(k),true);else if(combiner(k))screen.combinerMode(k==Kind.SMITHING,true);else if(work(k))mode(k,true);else if(k==Kind.CRAFTING)screen.craftingMode(true);}
   void refreshAccess(){for(var k:expanded){if(!owned(k))activated.remove(k);else activate(k);var old=boxes.get(k);if(old.height()!=cardHeight(k)){var next=TerminalPanelLayout.expand(old,terminal(),others(k),screen.width,screen.height,cardHeight(k));boxes.put(k,next.box());if(next.modal())modal=k;else if(modal==k)modal=null;}}reflowClosed();}
   private void restore(Kind k){var saved=TAB_SAVED.get(k);int i=k.ordinal();var box=new WorkshopDockLayout.Box(screen.getGuiLeft()-31,screen.getGuiTop()+i*30,26,26);if(saved!=null)box=TerminalPanelLayout.move(box,terminal(),List.of(),screen.width,screen.height,(int)(saved[0]*screen.width),(int)(saved[1]*screen.height));boxes.put(k,box);}
   private void reflowClosed(){
      if(modal!=null)return;var occupied=new ArrayList<WorkshopDockLayout.Box>();for(var k:Kind.values())if(expanded.contains(k)||k==dragging)occupied.add(boxes.get(k));
      var automatic=new ArrayList<Kind>();
      for(var k:Kind.values())if(visible(k)&&!expanded.contains(k)&&k!=dragging){
         var saved=TAB_SAVED.get(k);var pinned=boxes.get(k);
         if(saved!=null&&TerminalPanelLayout.clear(pinned,terminal(),occupied,screen.width,screen.height))occupied.add(pinned);else automatic.add(k);
      }
      var rail=TerminalPanelLayout.insetRail(screen.getGuiLeft(),screen.getGuiTop(),8);
      for(var k:automatic){
         var target=rail.stream().filter(b->occupied.stream().noneMatch(b::overlaps)).findFirst();
         if(target.isPresent()){boxes.put(k,target.get());occupied.add(target.get());}
      }
   }

   private void resetLayout(){boolean craft=expanded.contains(Kind.CRAFTING);for(var k:expanded){if(station(k)!=null)screen.stationMode(station(k),false);if(work(k))mode(k,false);if(combiner(k))screen.combinerMode(k==Kind.SMITHING,false);}SAVED.clear();TAB_SAVED.clear();OPEN.clear();expanded.clear();activated.clear();modal=null;dragging=null;if(craft)screen.craftingMode(false);layout();reflowClosed();}
   void shortcut(int index){if(index>=0&&index<ArchiveWorkspaceLayout.workspaces().length){page=index/8;toggle(ArchiveWorkspaceLayout.workspaces()[index]);}}
   boolean pickerOpen(){return picker;}
   void openPicker(){dragging=null;pickerPage=0;picker=true;}
   boolean pickerKey(int key){
      if(!picker)return false;
      if(key==256){picker=false;return true;}
      var layout=pickerLayout();
      if(key==263||key==266)pickerPage=Math.max(0,layout.page()-1);
      if(key==262||key==267)pickerPage=Math.min(layout.pages()-1,layout.page()+1);
      if(key==268)pickerPage=0;if(key==269)pickerPage=layout.pages()-1;
      return true;
   }
   boolean pickerScroll(double delta){if(!picker)return false;if(delta!=0)pickerKey(delta>0?266:267);return true;}
   private ArchiveWorkspaceLayout.Page pickerLayout(){return ArchiveWorkspaceLayout.page(screen.width,screen.height,pickerPage);}
   boolean modal(){return picker||modal!=null;}
   boolean contains(double mx,double my){return picker||modal!=null||java.util.Arrays.stream(Kind.values()).filter(this::visible).anyMatch(k->boxes.get(k).contains(mx,my));}
   java.util.List<WorkshopDockLayout.Box> browserAreas(){
      if(modal())return java.util.List.of(new WorkshopDockLayout.Box(0,0,screen.width,screen.height));
      var result=new java.util.ArrayList<WorkshopDockLayout.Box>();result.add(terminal());for(var k:Kind.values())if(visible(k))result.add(boxes.get(k));return java.util.List.copyOf(result);
   }
   void showRoute(ArchiveRecipeRoute route){showWorkspace(Kind.valueOf(route.name()));}
   void showWorkspace(Kind kind){if(kind==Kind.VAULT)return;picker=false;page=ArchiveWorkspaceLayout.index(kind)/8;if(!expanded.contains(kind))toggle(kind);else activate(kind);}
   int browserSlot(double mx,double my){if(picker)return -1;for(var k:Kind.values())if(expanded.contains(k)&&owned(k)&&(modal==null||modal==k)){var b=boxes.get(k);for(int index:ArchivePanelGeometry.slots(k)){var s=ArchivePanelGeometry.slot(k,index);if(mx>=b.x()+s.x()&&mx<b.x()+s.x()+16&&my>=b.y()+s.y()&&my<b.y()+s.y()+16)return index;}}return -1;}
   WorkshopDockLayout.Box itemArea(double mx,double my){int index=browserSlot(mx,my);if(index<0)return null;for(var k:expanded)if((modal==null||modal==k)&&ArchivePanelGeometry.slots(k).contains(index)){var b=boxes.get(k);var s=ArchivePanelGeometry.slot(k,index);return new WorkshopDockLayout.Box(b.x()+s.x(),b.y()+s.y(),16,16);}return null;}
   private int slotX(int index){return ArchivePanelGeometry.slot(Kind.CRAFTING,index).x();}
   private int slotY(int index){return ArchivePanelGeometry.slot(Kind.CRAFTING,index).y();}
   WorkshopDockLayout.Box anvilBox(){return !picker&&expanded.contains(Kind.ANVIL)&&owned(Kind.ANVIL)&&(modal==null||modal==Kind.ANVIL)?boxes.get(Kind.ANVIL):null;}
   private int combinerX(boolean smith,int index){return ArchivePanelGeometry.slot(smith?Kind.SMITHING:Kind.ANVIL,index).x();}
   private int combinerY(boolean smith){return smith?37:43;}
   private int stationX(BookStation s,int slot){return ArchivePanelGeometry.slot(Kind.valueOf(s.name()),slot).x();}
   private int stationY(BookStation s,int slot){return ArchivePanelGeometry.slot(Kind.valueOf(s.name()),slot).y();}
   int craftingSlot(double mx,double my){
      if(picker)return -1;
      for(var k:Kind.values())if(station(k)!=null&&expanded.contains(k)&&owned(k)&&(modal==null||modal==k)){
         var s=station(k);if(!screen.getMenu().stations().open(s))continue;var b=boxes.get(k);for(int i=ArchiveStations.first(s);i<ArchiveStations.first(s)+ArchiveStations.count(s);i++){if(!ArchiveStations.visible(i))continue;int x=b.x()+stationX(s,i),y=b.y()+stationY(s,i);if(mx>=x&&mx<x+16&&my>=y&&my<y+16)return i;}
      }
      for(var k:new Kind[]{Kind.ANVIL,Kind.SMITHING})if(expanded.contains(k)&&owned(k)&&(modal==null||modal==k)&&screen.getMenu().combinerOpen(k==Kind.SMITHING)){
         boolean smith=k==Kind.SMITHING;var b=boxes.get(k);for(int i=smith?ArchiveCombiners.SMITHING:ArchiveCombiners.ANVIL;i<(smith?ArchiveCombiners.END:ArchiveCombiners.SMITHING);i++){int x=b.x()+combinerX(smith,i),y=b.y()+combinerY(smith);if(mx>=x&&mx<x+16&&my>=y&&my<y+16)return i;}
      }
      for(var k:new Kind[]{Kind.FURNACE,Kind.UNCRAFTING,Kind.GRINDSTONE,Kind.STONECUTTER})if(expanded.contains(k)&&(modal==null||modal==k)&&owned(k)){
         var box=boxes.get(k);int first=workFirst(k),last=workLast(k);
         for(int i=first;i<last;i++)if(mx>=box.x()+workX(k,i)&&mx<box.x()+workX(k,i)+16&&my>=box.y()+workY(k,i)&&my<box.y()+workY(k,i)+16)return k==Kind.FURNACE||k==Kind.UNCRAFTING&&i==ArchiveMenu.UNCRAFT_INPUT||k==Kind.GRINDSTONE&&i<ArchiveMenu.GRIND_PREVIEW||k==Kind.STONECUTTER&&i==ArchiveMenu.CUT_INPUT?i:-1;
      }
      if(!expanded.contains(Kind.CRAFTING)||modal!=null&&modal!=Kind.CRAFTING||!screen.craftingReady())return -1;var box=boxes.get(Kind.CRAFTING);
      for(int i=ArchiveMenu.CRAFT_RESULT;i<ArchiveMenu.CRAFT_END;i++)if(mx>=box.x()+slotX(i)&&mx<box.x()+slotX(i)+16&&my>=box.y()+slotY(i)&&my<box.y()+slotY(i)+16)return i;
      return -1;
   }
   private void renderCrafting(GuiGraphics g,Font font,WorkshopDockLayout.Box box,int mx,int my){
      if(!screen.craftingReady()){GrimoirePageStyle.wrapped(g,font,"Checking crafting access...",box.x()+8,box.y()+35,box.width()-16,44,0xFF71533A);return;}
      for(int i=ArchiveMenu.CRAFT_RESULT;i<ArchiveMenu.CRAFT_END;i++){int x=box.x()+slotX(i),y=box.y()+slotY(i);g.fill(x-1,y-1,x+17,y+17,0xFFBDA77E);g.fill(x,y,x+16,y+16,0xFFE4D4AD);var item=screen.craftingItem(i);if(!item.isEmpty()){g.renderItem(item,x,y);g.renderItemDecorations(font,item,x,y);}if(craftingSlot(mx,my)==i)g.fill(x,y,x+16,y+16,0x55FFFFFF);}
      g.drawString(font,">",box.x()+74,box.y()+48,0xFF743568,false);
      boolean hover=mx>=box.x()+76&&mx<box.x()+116&&my>=box.y()+64&&my<box.y()+78;
      GrimoirePageStyle.control(g,box.x()+76,box.y()+64,40,14,false,hover,screen.craftingRecipes()>1);
      String position=screen.craftingRecipes()==0?"Empty":screen.craftingRecipePosition()+"/"+screen.craftingRecipes();g.drawString(font,position,box.x()+96-font.width(position)/2,box.y()+67,screen.craftingRecipes()>1?0xFFFFEAB4:0xFF78674C,false);
      int half=(box.width()-18)/2;
      drawButton(g,font,net.minecraft.client.gui.screens.Screen.hasShiftDown()?"FILL":"RESTOCK",box.x()+7,box.y()+82,half,screen.inventoryTransfersReady());
      drawButton(g,font,"RETURN",box.x()+11+half,box.y()+82,half,screen.menuCursorEmpty());
      drawButton(g,font,screen.recoveryRecipes()?"RECIPE: UNCRAFT":"RECIPE: CRAFT",box.x()+7,box.y()+102,box.width()-14,!screen.requestsBusy());
   }
   private void renderCombiner(GuiGraphics g,Font font,WorkshopDockLayout.Box b,boolean smith){
      if(!screen.getMenu().combinerOpen(smith)){g.drawString(font,"Checking access...",b.x()+8,b.y()+34,0xFF71533A,false);return;}
      for(int i=smith?ArchiveCombiners.SMITHING:ArchiveCombiners.ANVIL;i<(smith?ArchiveCombiners.END:ArchiveCombiners.SMITHING);i++){int x=b.x()+combinerX(smith,i),y=b.y()+combinerY(smith);g.fill(x-1,y-1,x+17,y+17,0xFFBDA77E);g.fill(x,y,x+16,y+16,0xFFE4D4AD);var item=screen.craftingItem(i);if(!item.isEmpty()){g.renderItem(item,x,y);g.renderItemDecorations(font,item,x,y);}}
      g.drawString(font,">",b.x()+77,b.y()+combinerY(smith)+4,0xFF743568,false);
      if(smith){g.drawString(font,"Template + gear",b.x()+8,b.y()+24,0xFF71533A,false);g.drawString(font,"Shift result: store",b.x()+8,b.y()+64,0xFF71533A,false);}
      else g.drawString(font,screen.anvilNameReady()?"Cost: "+(screen.getMenu().anvilCost()>=32767?"32767+":screen.getMenu().anvilCost())+" levels":"Updating name...",b.x()+8,b.y()+66,0xFF71533A,false);
      drawButton(g,font,"RETURN INPUTS",b.x()+7,b.y()+82,b.width()-14,screen.menuCursorEmpty());
   }
   private void renderStation(GuiGraphics g,Font font,WorkshopDockLayout.Box b,BookStation s){
      var state=screen.getMenu().stations();if(!state.open(s)){g.drawString(font,"Checking access...",b.x()+8,b.y()+34,0xFF71533A,false);return;}
      for(int i=ArchiveStations.first(s);i<ArchiveStations.first(s)+ArchiveStations.count(s);i++){if(!ArchiveStations.visible(i))continue;int x=b.x()+stationX(s,i),y=b.y()+stationY(s,i);g.fill(x-1,y-1,x+17,y+17,0xFFBDA77E);g.fill(x,y,x+16,y+16,0xFFE4D4AD);var stack=screen.craftingItem(i);if(!stack.isEmpty()){g.renderItem(stack,x,y);g.renderItemDecorations(font,stack,x,y);}}
      if(s==BookStation.ENCHANTING){for(int i=0;i<3;i++)drawButton(g,font,state.cost(i)>0?(i+1)+": "+state.cost(i)+" levels":"No offer",b.x()+7,b.y()+44+i*18,b.width()-14,16,state.cost(i)>0);drawButton(g,font,"RETURN INPUTS",b.x()+7,b.y()+102,b.width()-14,screen.menuCursorEmpty());}
      else if(s==BookStation.LOOM){drawButton(g,font,state.patterns()>0?"Pattern "+(state.pattern()+1)+"/"+state.patterns():"No patterns",b.x()+7,b.y()+56,b.width()-14,16,state.patterns()>0);drawButton(g,font,"RETURN INPUTS",b.x()+7,b.y()+82,b.width()-14,screen.menuCursorEmpty());}
      else{if(s==BookStation.CARTOGRAPHY)g.drawString(font,">",b.x()+78,b.y()+43,0xFF743568,false);else{String text=state.percent(s)+"%";g.drawString(font,text,b.x()+(s==BookStation.BREWING?76:50),b.y()+(s==BookStation.BREWING?51:43),0xFF743568,false);g.fill(b.x()+8,b.y()+70,b.x()+116,b.y()+73,0xFFD0BE96);g.fill(b.x()+8,b.y()+70,b.x()+8+108*state.percent(s)/100,b.y()+73,0xFF977096);}
         drawButton(g,font,s.ordinal()<3?"RETURN INPUTS":s==BookStation.BREWING?"STORE BOTTLES":"STORE OUTPUT",b.x()+7,b.y()+82,b.width()-14,screen.menuCursorEmpty());}
   }
   private int workFirst(Kind k){return k==Kind.FURNACE?ArchiveMenu.FURNACE_START:k==Kind.GRINDSTONE?ArchiveMenu.GRIND_START:k==Kind.STONECUTTER?ArchiveMenu.CUT_INPUT:ArchiveMenu.UNCRAFT_INPUT;}
   private int workLast(Kind k){return k==Kind.FURNACE?ArchiveMenu.FURNACE_END:k==Kind.GRINDSTONE?ArchiveMenu.GRIND_END:k==Kind.STONECUTTER?ArchiveMenu.WORK_END:ArchiveMenu.UNCRAFT_END;}
   private int workX(Kind k,int slot){return ArchivePanelGeometry.slot(k,slot).x();}
   private int workY(Kind k,int slot){return ArchivePanelGeometry.slot(k,slot).y();}
   private void renderWork(GuiGraphics g,Font font,WorkshopDockLayout.Box box,Kind k){
      int first=workFirst(k),last=workLast(k);
      for(int i=first;i<last;i++){int x=box.x()+workX(k,i),y=box.y()+workY(k,i);g.fill(x-1,y-1,x+17,y+17,0xFFBDA77E);g.fill(x,y,x+16,y+16,0xFFE4D4AD);var item=screen.craftingItem(i);if(!item.isEmpty()){g.renderItem(item,x,y);g.renderItemDecorations(font,item,x,y);}}
      int half=(box.width()-18)/2;
      if(k==Kind.GRINDSTONE){g.drawString(font,"B:"+screen.getMenu().grindingBooks(),box.x()+32,box.y()+33,0xFF743568,false);g.drawString(font,"XP",box.x()+32,box.y()+53,0xFF743568,false);g.drawString(font,""+screen.getMenu().grindingXp(),box.x()+32,box.y()+65,0xFF71533A,false);drawButton(g,font,screen.getMenu().grindingBooks()==0?"None":(screen.getMenu().grindingPage()+1)+"/"+Math.max(1,(screen.getMenu().grindingBooks()+7)/8),box.x()+7,box.y()+82,half,screen.getMenu().grindingBooks()>8);drawButton(g,font,"RECOVER",box.x()+11+half,box.y()+82,half,!screen.getMenu().processingToken(true).equals(new UUID(0,0))&&screen.inventoryTransfersReady());}
      else if(k==Kind.STONECUTTER){g.drawString(font,">",box.x()+62,box.y()+47,0xFF743568,false);drawButton(g,font,screen.getMenu().cuttingCount()==0?"None":screen.getMenu().cuttingPosition()+"/"+screen.getMenu().cuttingCount(),box.x()+7,box.y()+82,half,screen.getMenu().cuttingCount()>1);drawButton(g,font,"STORE",box.x()+11+half,box.y()+82,half,screen.getMenu().cuttingCount()>0&&screen.inventoryTransfersReady());}
      else if(k==Kind.FURNACE){g.drawString(font,screen.getMenu().cookPercent()+"%",box.x()+50,box.y()+39,0xFF743568,false);g.fill(box.x()+42,box.y()+58,box.x()+42+screen.getMenu().burnPercent()/2,box.y()+61,0xFFB79558);drawButton(g,font,"RESTOCK",box.x()+7,box.y()+82,half,screen.inventoryTransfersReady());drawButton(g,font,"STORE",box.x()+11+half,box.y()+82,half,screen.inventoryTransfersReady());}
      else{g.drawString(font,screen.craftingItem(ArchiveMenu.UNCRAFT_INPUT).isEmpty()?"Add item":screen.getMenu().uncraftCount()==0?"No recipe":"Use "+screen.getMenu().uncraftCost(),box.x()+8,box.y()+64,0xFF743568,false);drawButton(g,font,screen.getMenu().uncraftCount()==0?"None":screen.getMenu().uncraftPosition()+"/"+screen.getMenu().uncraftCount(),box.x()+7,box.y()+82,half,screen.getMenu().uncraftCount()>1&&screen.menuCursorEmpty());drawButton(g,font,net.minecraft.client.gui.screens.Screen.hasShiftDown()?"ALL":"RECOVER",box.x()+11+half,box.y()+82,half,screen.getMenu().uncraftCount()>0&&screen.inventoryTransfersReady());}
      if(k==Kind.UNCRAFTING)drawButton(g,font,screen.recoveryRecipes()?"RECIPE: UNCRAFT":"RECIPE: CRAFT",box.x()+7,box.y()+102,box.width()-14,!screen.requestsBusy());
   }
   boolean click(double mx,double my,int button){
      if(picker){
         if(button!=0)return true;var layout=pickerLayout();
         if(layout.close().contains(mx,my)||!layout.bounds().contains(mx,my)){picker=false;return true;}
         if(layout.previous().contains(mx,my)){pickerPage=Math.max(0,layout.page()-1);return true;}
         if(layout.next().contains(mx,my)){pickerPage=Math.min(layout.pages()-1,layout.page()+1);return true;}
         layout.at(mx,my).ifPresent(k->{picker=false;page=ArchiveWorkspaceLayout.index(k)/8;toggle(k);});return true;
      }
      if(button!=0)return contains(mx,my);
      if(modal!=null&&!boxes.get(modal).contains(mx,my)){toggle(modal);return true;}
      var kinds=new ArrayList<>(List.of(Kind.values()));Collections.reverse(kinds);if(modal!=null){kinds.clear();kinds.add(modal);}
      for(var k:kinds){if(!visible(k))continue;var b=boxes.get(k);if(!b.contains(mx,my))continue;
         if(!expanded.contains(k)){if(mx>=b.x()+21){dragging=k;grabX=mx-b.x();grabY=my-b.y();}else toggle(k);return true;}
         if(my<b.y()+20){if(mx>=b.x()+b.width()-22)toggle(k);else{dragging=k;grabX=mx-b.x();grabY=my-b.y();}return true;}
         int yy=(int)my-b.y();
         if((k==Kind.CRAFTING||k==Kind.UNCRAFTING)&&owned(k)&&yy>=102&&yy<118&&mx>=b.x()+7&&mx<b.x()+b.width()-7){screen.recipeTarget(!screen.recoveryRecipes());return true;}
         if(combiner(k)&&owned(k)){if(yy>=82&&yy<98&&mx>=b.x()+7&&mx<b.x()+b.width()-7)screen.workButton(k==Kind.SMITHING?29:28);return true;}
         if(station(k)!=null){var station=station(k);if(owned(k)&&mx>=b.x()+7&&mx<b.x()+b.width()-7){if(station==BookStation.ENCHANTING&&yy>=44&&yy<98){int choice=(yy-44)/18;if(yy<44+choice*18+16)screen.workButton(64+choice);return true;}if(station==BookStation.LOOM&&yy>=56&&yy<72){screen.workButton(67);return true;}}
            if(yy>=actionY(k)&&yy<actionY(k)+16&&mx>=b.x()+7&&mx<b.x()+b.width()-7){if(owned(k))screen.stationAction(station);else screen.stationRequirements(station);}return true;}
         if(work(k)){
            int workAction=owned(k)?82:actionY(k);if(yy>=workAction&&yy<workAction+16&&mx>=b.x()+7&&mx<b.x()+b.width()-7){
               if(!owned(k)){if(k==Kind.GRINDSTONE||k==Kind.STONECUTTER)screen.processingRequirements(k==Kind.GRINDSTONE);else screen.workRequirements(k==Kind.FURNACE);}
               else if(k==Kind.GRINDSTONE||k==Kind.STONECUTTER)screen.processingAction(k==Kind.GRINDSTONE,mx<b.x()+11+(b.width()-18)/2);
               else if(k==Kind.FURNACE)screen.furnaceAction(mx>=b.x()+11+(b.width()-18)/2);
               else screen.workButton(mx>=b.x()+11+(b.width()-18)/2?9:8);
            }return true;
         }
         if(k==Kind.CRAFTING&&WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)&&yy>=82&&yy<98&&mx>=b.x()+7&&mx<b.x()+7+(b.width()-18)/2){screen.restockCrafting();return true;}
         if(k==Kind.CRAFTING&&WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)&&yy>=64&&yy<78&&mx>=b.x()+76&&mx<b.x()+116){screen.nextCraftingRecipe();return true;}
         if(k==Kind.TOOLS){
            if(mx<b.x()+7||mx>=b.x()+b.width()-7)return true;
            if(yy>=24&&yy<40&&screen.inventoryTransfersReady())screen.quickStack();
            else if(yy>=42&&yy<58&&screen.inventoryTransfersReady())screen.depositInventory();
            else if(yy>=60&&yy<76&&!screen.requestsBusy())screen.openCapacityShop();
            else if(yy>=78&&yy<94)resetLayout();
            else if(yy>=96&&yy<112)screen.recipeTarget(!screen.recoveryRecipes());
         }
         else if(yy>=(k==Kind.CRAFTING&&owned(k)?82:actionY(k))&&yy<(k==Kind.CRAFTING&&owned(k)?98:actionY(k)+16)&&mx>=b.x()+7&&mx<b.x()+b.width()-7){if(WorkshopDockState.busy())return true;if(k==Kind.CRAFTING&&WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)){if(mx>=b.x()+11+(b.width()-18)/2&&screen.menuCursorEmpty())screen.clearCrafting();return true;}if(!WorkshopReturnContext.unlocked(service(k)))screen.openServiceRequirements(service(k));else if(k==Kind.VAULT)WorkshopDockState.openVault();else WorkshopDockState.open(service(k));}
         return true;
      }return false;
   }
   boolean drag(double mx,double my){if(picker)return true;if(dragging==null)return false;var b=boxes.get(dragging);if(dragging==modal)return true;
      b=TerminalPanelLayout.move(b,terminal(),others(dragging),screen.width,screen.height,(int)Math.round(mx-grabX),(int)Math.round(my-grabY));boxes.put(dragging,b);(expanded.contains(dragging)?SAVED:TAB_SAVED).put(dragging,new double[]{b.x()/(double)screen.width,b.y()/(double)screen.height});reflowClosed();return true;}
   void release(){dragging=null;}
   boolean closeTop(){if(picker){picker=false;return true;}if(modal!=null){toggle(modal);return true;}for(var k:Kind.values())if(expanded.contains(k)){toggle(k);return true;}return false;}
   private void drawButton(GuiGraphics g,Font f,String label,int x,int y,int width,boolean enabled){drawButton(g,f,label,x,y,width,16,enabled);}
   private void drawButton(GuiGraphics g,Font f,String label,int x,int y,int width,int height,boolean enabled){boolean hover=pointerX>=x&&pointerX<x+width&&pointerY>=y&&pointerY<y+height;GrimoirePageStyle.control(g,x,y,width,height,false,hover,enabled);String text=GrimoirePageStyle.ellipsis(f,label,width-8);g.drawString(f,text,x+(width-f.width(text))/2,y+(height-f.lineHeight)/2,enabled?0xFFFFEAB4:0xFF78674C,false);}
   private void renderPicker(GuiGraphics g,Font font,int mx,int my){
      var layout=pickerLayout();var b=layout.bounds();
      g.pose().pushPose();g.pose().translate(0,0,BookModalLayers.DIALOG);
      g.fill(0,0,screen.width,screen.height,0xAA100C19);GrimoirePageStyle.panel(g,b.x(),b.y(),b.width(),b.height());
      g.fill(b.x()+1,b.y()+1,b.x()+b.width()-1,b.y()+22,BookCoverTheme.palette().header());
      g.drawString(font,GrimoirePageStyle.ellipsis(font,"WORKSTATIONS",b.width()-40),b.x()+8,b.y()+8,0xFFFFD86A,false);
      var close=layout.close();drawButton(g,font,"x",close.x(),close.y(),close.width(),close.height(),true);
      for(var entry:layout.entries()){
         var k=entry.kind();var row=entry.bounds();boolean open=expanded.contains(k),available=k==Kind.TOOLS||owned(k),hover=row.contains(mx,my);
         g.fill(row.x(),row.y(),row.x()+row.width(),row.y()+row.height(),open?0xFF663664:hover?0xFFE1C992:0xFFEADBB7);
         g.fill(row.x(),row.y(),row.x()+2,row.y()+row.height(),open?0xFFFFD86A:available?0xFF977096:0xFF9C8E72);
         g.renderItem(new ItemStack(icon(k)),row.x()+4,row.y()+1);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,title(k),row.width()-35),row.x()+24,row.y()+5,open?0xFFFFEAB4:0xFF503421,false);
         g.drawString(font,open?"-":available?"+":"*",row.x()+row.width()-9,row.y()+5,open?0xFFFFD86A:0xFF743568,false);
      }
      var prev=layout.previous();var next=layout.next();drawButton(g,font,"<",prev.x(),prev.y(),prev.width(),prev.height(),layout.page()>0);drawButton(g,font,">",next.x(),next.y(),next.width(),next.height(),layout.page()+1<layout.pages());
      String footer=layout.pages()==1?"Choose a tab | * locked":(layout.page()+1)+" / "+layout.pages()+" | * locked";
      g.drawString(font,GrimoirePageStyle.ellipsis(font,footer,b.width()-80),b.x()+40,b.y()+b.height()-18,0xFF743568,false);
      for(var entry:layout.entries())if(entry.bounds().contains(mx,my)){
         var k=entry.kind();String hint=expanded.contains(k)?"Click to close this card. Its inputs follow normal recovery rules.":k==Kind.TOOLS||owned(k)?"Click to open. Drag the card header to arrange it beside storage.":lockedReason(k)+" Click to view its requirements card.";
         g.renderTooltip(font,font.split(Component.literal(title(k)+"\n"+hint),220),mx,my);break;
      }
      g.pose().popPose();
   }
   void render(GuiGraphics g,Font font,int mx,int my){pointerX=mx;pointerY=my;if(picker){screen.renderAnvilName(g,mx,my,null);renderPicker(g,font,mx,my);return;}if(modal!=null)g.fill(0,0,screen.width,screen.height,0x88000000);g.pose().pushPose();g.pose().translate(0,0,350);
      for(var k:Kind.values()){if(!visible(k)||modal!=null&&modal!=k)continue;var b=boxes.get(k);boolean open=expanded.contains(k);GrimoirePageStyle.panel(g,b.x(),b.y(),b.width(),b.height());if(open){g.fill(b.x()+1,b.y()+1,b.x()+b.width()-1,b.y()+20,BookCoverTheme.palette().header());g.fill(b.x()+1,b.y()+20,b.x()+b.width()-1,b.y()+21,0xFFB79558);}else{boolean hovered=b.contains(mx,my);g.fill(b.x(),b.y(),b.x()+b.width(),b.y()+2,hovered?0xFFFFD86A:0xFF977096);if(hovered)g.fill(b.x()+1,b.y()+2,b.x()+b.width()-1,b.y()+b.height()-1,0x33FFFFFF);}g.renderItem(new ItemStack(icon(k)),b.x()+4,b.y()+(open?2:5));
         if(!open){
            if(k!=Kind.TOOLS&&!owned(k))g.fill(b.x()+4,b.y()+5,b.x()+20,b.y()+21,0x667B6D6A);
            g.fill(b.x()+23,b.y()+5,b.x()+25,b.y()+22,0xFFD4AA4B);g.fill(b.x()+23,b.y()+10,b.x()+25,b.y()+11,0xFF977096);g.fill(b.x()+23,b.y()+16,b.x()+25,b.y()+17,0xFF977096);continue;}
         g.drawString(font,GrimoirePageStyle.ellipsis(font,title(k),b.width()-48),b.x()+24,b.y()+6,0xFFFFEAB4,false);g.drawString(font,"x",b.x()+b.width()-12,b.y()+6,0xFFFFEAB4,false);
         if(k==Kind.TOOLS){
            drawButton(g,font,"QUICK STACK",b.x()+7,b.y()+24,b.width()-14,16,screen.inventoryTransfersReady());
            drawButton(g,font,"SHIFT: DEPOSIT",b.x()+7,b.y()+42,b.width()-14,16,screen.inventoryTransfersReady());
            drawButton(g,font,"UPGRADE STORAGE",b.x()+7,b.y()+60,b.width()-14,16,!screen.requestsBusy());
            drawButton(g,font,"RESET TAB LAYOUT",b.x()+7,b.y()+78,b.width()-14,16,true);
            drawButton(g,font,screen.recoveryRecipes()?"RECIPE: UNCRAFT":"RECIPE: CRAFT",b.x()+7,b.y()+96,b.width()-14,16,!screen.requestsBusy());
         }
         else if(station(k)!=null){if(owned(k))renderStation(g,font,b,station(k));else{GrimoirePageStyle.wrapped(g,font,lockedReason(k),b.x()+8,b.y()+27,b.width()-16,actionY(k)-31,0xFF71533A);drawButton(g,font,"REQUIREMENTS",b.x()+7,b.y()+actionY(k),b.width()-14,screen.menuCursorEmpty());}}
         else if(combiner(k)&&owned(k))renderCombiner(g,font,b,k==Kind.SMITHING);
         else if(work(k)&&owned(k))renderWork(g,font,b,k);
         else if(k==Kind.CRAFTING&&WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING))renderCrafting(g,font,b,mx,my);
         else{boolean owned=owned(k);String body=owned&&WorkshopDockState.busy()?"Opening workspace...":owned&&!WorkshopDockState.notice().isEmpty()?WorkshopDockState.notice():!owned?lockedReason(k):k==Kind.VAULT?"Items are stored in the main terminal.":"Native workspace: real inputs, recipes and XP rules. Inputs return on close.";
            GrimoirePageStyle.wrapped(g,font,body,b.x()+8,b.y()+27,b.width()-16,actionY(k)-31,0xFF71533A);drawButton(g,font,owned?"OPEN WORKSPACE":"REQUIREMENTS",b.x()+7,b.y()+actionY(k),b.width()-14,!WorkshopDockState.busy());}
      }
      screen.renderAnvilName(g,mx,my,anvilBox());
      g.pose().popPose();g.pose().pushPose();g.pose().translate(0,0,BookModalLayers.DIALOG);
      if(expanded.contains(Kind.TOOLS)&&(modal==null||modal==Kind.TOOLS)){
         var b=boxes.get(Kind.TOOLS);int yy=my-b.y();
         if(mx>=b.x()+7&&mx<b.x()+b.width()-7&&yy>=24&&yy<58){
            String help=yy<40?"Quick Stack moves main-inventory items whose exact variants already exist anywhere in storage. Your hotbar, equipment and cursor stay put. Search does not restrict this action.":"Hold Shift and click to deposit the main inventory. Your hotbar and equipment stay put. Unsupported items and anything that cannot fit remain in their original slots. Search does not restrict this action.";
            g.renderTooltip(font,font.split(Component.literal(help),210),mx,my);
         }
      }
      for(var k:new Kind[]{Kind.TOOLS,Kind.CRAFTING,Kind.UNCRAFTING})if(expanded.contains(k)&&(modal==null||modal==k)&&owned(k)){var b=boxes.get(k);int y=k==Kind.TOOLS?96:102;if(mx>=b.x()+7&&mx<b.x()+b.width()-7&&my>=b.y()+y&&my<b.y()+y+16)g.renderTooltip(font,font.split(Component.literal("Recipe transfer target. Craft loads ingredients into the matching workstation. Uncraft loads the selected crafting recipe's plain output item for recovery preview. Click to switch. Tag materials use the displayed representative. Container leftovers need a dedicated reverse rule."),210),mx,my);}
      if(expanded.contains(Kind.CRAFTING)&&WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)&&screen.craftingReady()&&(modal==null||modal==Kind.CRAFTING)){var b=boxes.get(Kind.CRAFTING);if(mx>=b.x()+76&&mx<b.x()+116&&my>=b.y()+64&&my<b.y()+78)g.renderTooltip(font,font.split(Component.literal(screen.craftingRecipes()>1?"Next matching recipe. Changes the preview without consuming ingredients. Up to 64 native recipe choices.":screen.craftingRecipes()==1?"One compatible recipe matches these ingredients. Take the result to craft; native ingredient costs and leftovers apply.":"No compatible recipe preview. Add ingredients, or check recipe unlocks and matching leftovers."),190),mx,my);}
      if(expanded.contains(Kind.CRAFTING)&&WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)&&screen.craftingReady()&&(modal==null||modal==Kind.CRAFTING)){
         var b=boxes.get(Kind.CRAFTING);if(mx>=b.x()+7&&mx<b.x()+b.width()-7&&my>=b.y()+82&&my<b.y()+98)
            g.renderTooltip(font,font.split(Component.literal(mx<b.x()+7+(b.width()-18)/2?"Click: add one complete ingredient set from storage. Shift-click: fill as many complete sets as stock and grid space allow. Exact variants only; empty slots stay empty. Take the native result to craft.":"Return the real crafting inputs to your inventory using native recovery rules. Put down the cursor stack first."),210),mx,my);
      }
      for(var k:new Kind[]{Kind.FURNACE,Kind.UNCRAFTING,Kind.GRINDSTONE,Kind.STONECUTTER})if(expanded.contains(k)&&owned(k)&&(modal==null||modal==k)){
         var box=boxes.get(k);int first=workFirst(k),last=workLast(k);
         for(int i=first;i<last;i++){int xx=box.x()+workX(k,i),yy=box.y()+workY(k,i);var item=screen.craftingItem(i);if(mx>=xx&&mx<xx+16&&my>=yy&&my<yy+16&&!item.isEmpty())g.renderTooltip(font,item,mx,my);}
         if(mx>=box.x()+7&&mx<box.x()+box.width()-7&&my>=box.y()+82&&my<box.y()+98)g.renderTooltip(font,font.split(Component.literal(k==Kind.GRINDSTONE?"Put enchanted equipment in either input, or two matching damaged items for repair. Enchanted books are not processed: recycling their recovered copies would generate free books and XP. Preview: cleaned item first, then one stored book per removed enchantment, including curses. Curses grant no XP. B is total books; use the left button to page. RECOVER returns the cleaned item to your empty cursor and sends every book to storage. Full storage keeps both inputs untouched.":k==Kind.STONECUTTER?"Cycle native stonecutting recipes, then STORE to consume one input and deposit its complete output into Arcane Storage. Stale previews, occupied cursors and full storage keep the source unchanged.":k==Kind.FURNACE?"RESTOCK: seed an input, then fill its exact variant and fuel from storage (coal when empty). STORE: move the entire finished stack into storage and claim its XP. Furnace work continues after closing; fuel, inputs, outputs and progress are saved.":"Preview the recovered materials, then RECOVER one recipe batch. Hold Shift for ALL complete batches. Tags use the displayed material representative, preferring matching wood. Custom data, damaged items and container leftovers require dedicated recovery rules. All outputs must fit or the input stays untouched."),220),mx,my);
      }
      for(var k:Kind.values())if(station(k)!=null&&expanded.contains(k)&&owned(k)&&(modal==null||modal==k)){
         var b=boxes.get(k);var st=station(k);if(mx>=b.x()+7&&mx<b.x()+b.width()-7){int yy=my-b.y();
            if(st==BookStation.ENCHANTING&&yy>=44&&yy<98){int choice=(yy-44)/18;var state=screen.getMenu().stations();var enchant=net.minecraft.core.registries.BuiltInRegistries.ENCHANTMENT.byId(state.clue(choice));String clue=enchant==null?"No enchantment clue":enchant.getFullname(state.clueLevel(choice)).getString();g.renderTooltip(font,font.split(Component.literal(clue+". Requires the displayed XP level; native fuel, XP costs and nearby bookshelf power apply."),200),mx,my);}
            else if(yy>=actionY(k)&&yy<actionY(k)+16)g.renderTooltip(font,font.split(Component.literal(st.ordinal()<3?"Return unfinished inputs to inventory. Take the native result normally, then deposit it into the storage grid. Shift-click results to inventory. Native map and banner data stay intact.":st==BookStation.BREWING?"Store all three bottle slots when brewing is idle. Full storage leaves them unchanged. Brewing ingredients, fuel and progress remain saved when this card closes.":"Store the complete finished stack. Cooking XP is claimed once. Full storage keeps the result. Inputs, fuel and progress remain saved when this card closes."),210),mx,my);
         }
      }
      int hovered=craftingSlot(mx,my);if(hovered>=ArchiveStations.START&&screen.craftingItem(hovered).isEmpty()){
         var st=ArchiveStations.station(hovered);int local=hovered-ArchiveStations.first(st);String hint=ArchiveStations.result(hovered)?"Result: click to take; Shift-click to move.":switch(st){
            case ENCHANTING->local==0?"Equipment or book to enchant":"Enchanting fuel, such as lapis lazuli";
            case CARTOGRAPHY->local==0?"Filled map":"Paper to scale; glass pane to lock; empty map to copy";
            case LOOM->local==0?"Banner":local==1?"Dye":"Optional banner pattern";
            case BREWING->local<3?"Brewing bottle":local==3?"Brewing ingredient":"Blaze powder fuel";
            case COMPOSTER->"Compostable item";
            case CAMPFIRE->"Campfire cooking input";
            default->local==1?"Fuel":"Cooking input";};g.renderTooltip(font,font.split(Component.literal(hint),190),mx,my);
      }
      int empty=browserSlot(mx,my);if(empty>=0&&empty<ArchiveStations.START&&screen.craftingItem(empty).isEmpty())for(var k:expanded)if((modal==null||modal==k)&&ArchivePanelGeometry.slots(k).contains(empty)){String hint=ArchivePanelGeometry.hint(k,empty);if(!hint.isEmpty())g.renderTooltip(font,font.split(Component.literal(hint),210),mx,my);break;}
      if(modal==null)for(var k:Kind.values()){var b=boxes.get(k);if(visible(k)&&b.contains(mx,my)&&!expanded.contains(k))g.renderTooltip(font,font.split(Component.literal(title(k)+(k==Kind.TOOLS?"":owned(k)?" - unlocked":" - locked")+". Click to open or close. Drag the gold edge to move. Ctrl+1 through Ctrl+9 toggle cards."),180),mx,my);}
      g.pose().popPose();
   }
}
