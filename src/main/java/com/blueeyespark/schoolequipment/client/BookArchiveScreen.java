package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Scrollable aggregate archive. Every icon operation resolves a server-owned entry identity. */
public final class BookArchiveScreen extends AbstractContainerScreen<ArchiveMenu> {
   private static java.lang.ref.WeakReference<BookArchiveScreen> live=new java.lang.ref.WeakReference<>(null);
   public static BookArchiveScreen liveScreen(ArchiveMenu menu){var screen=live.get();return screen!=null&&screen.menu==menu&&screen.activeMenu()?screen:null;}
   public static void acceptLive(ArchiveSnapshotPacket p){var screen=live.get();if(screen!=null&&screen.activeMenu())screen.apply(p);}
   private EditBox anvilName;private boolean settingAnvilName;private int renameDelay=-1;private net.minecraft.nbt.CompoundTag renameInput=new net.minecraft.nbt.CompoundTag();
   private ArchiveSnapshotPacket snapshot;private EditBox search;private Button sortButton,refresh,tools,clearSearch;
   private String query="",notice="Loading your archive...";private ArchiveGrid.Sort sort=ArchiveGrid.Sort.NAME;
   private final ArchiveRecipeQueue recipeQueue=new ArchiveRecipeQueue();private ArchiveRecipeRoute queuedRoute;private boolean recoveryRecipes;
   public boolean recoveryRecipes(){return recoveryRecipes;}
   public void recipeTarget(boolean recovery){if(recipeQueue.pending())return;recoveryRecipes=recovery;notice=recovery?"Recipe target: Uncrafting. REI transfer loads a recoverable output item for review.":"Recipe target: Crafting. REI transfer loads the matching workstation ingredients.";feedbackTicks=100;}
   private final ArchiveReplyGate replies=new ArchiveReplyGate();
   private int debounce,desiredRow,requestedRow;private boolean dragging,customPress;private double scrollGrab;private ArchiveSidePanels panels;private boolean overlayTransition,initialWorkspaceShown;
   private int feedbackTicks,inventoryTransferCooldown;
   public BookArchiveScreen(ArchiveMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=216;imageHeight=240;inventoryLabelY=146;}
   private Button button(String text,int dx,int dy,int w,int h,Runnable action){return addRenderableWidget(new Button(Button.builder(Component.literal(text),b->action.run()).bounds(leftPos+dx,topPos+dy,w,h)){
      @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){GrimoirePageStyle.button(g,font,this,false);}
   });}
   @Override protected void init(){
      String retainedName=anvilName==null?"":anvilName.getValue();live=new java.lang.ref.WeakReference<>(this);
      super.init();leftPos=Math.max(2,Math.min(width-imageWidth-2,(width-184)/2));search=new GrimoireEditBox(font,leftPos+10,topPos+21,76,12,Component.literal("Search names, enchantments, #tags or @mod"));search.setBordered(false);search.setMaxLength(64);search.setTextColor(0xFF3B2118);search.setHint(Component.literal("Search / @mod"));search.setValue(query);search.setTooltip(Tooltip.create(Component.literal("Search names or enchantments. Use @mod for a mod or #tag for an item tag. Ctrl+F focuses search.")));search.setResponder(value->{query=value;debounce=5;desiredRow=0;});addRenderableWidget(search);
      clearSearch=button("X",89,20,16,12,()->search.setValue(""));clearSearch.setTooltip(Tooltip.create(Component.literal("Clear search. Escape also clears a focused search.")));
      sortButton=button("NAME",110,18,34,16,this::cycleSort);sortButton.setTooltip(Tooltip.create(Component.literal("Sort every matching item by name, amount or mod.")));
      tools=button("TABS",148,18,32,16,()->panels.openPicker());tools.setTooltip(Tooltip.create(Component.literal("Choose any workstation by name. Open cards remain arranged beside storage. Ctrl+1: Tools. Ctrl+S: Quick Stack. Ctrl+U: Upgrades.")));
      refresh=button("SYNC",143,1,40,13,this::refreshArchive);refresh.setTooltip(Tooltip.create(Component.literal("Refresh storage")));
      button("X",190,1,21,13,this::returnToBook).setTooltip(Tooltip.create(Component.literal("Close Storage and return to the book")));
      anvilName=new GrimoireEditBox(font,0,0,108,14,Component.literal("Anvil item name"));anvilName.setMaxLength(50);anvilName.setTextColor(0xFF3B2118);anvilName.setValue(retainedName);anvilName.setResponder(v->{if(!settingAnvilName)renameDelay=5;});anvilName.visible=false;addWidget(anvilName);
      panels=new ArchiveSidePanels(this);if(!initialWorkspaceShown){initialWorkspaceShown=true;panels.showWorkspace(menu.initialWorkspace);}
      if(!replies.busy())request(ArchiveRequestPacket.Action.VIEW,new UUID(0,0));
   }
   public net.minecraft.client.Minecraft minecraftClient(){return minecraft;}
   public void stationMode(BookStation station,boolean open){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,32+station.ordinal()*3+(open?0:1));}
   public void stationAction(BookStation station){workButton(34+station.ordinal()*3);}
   public void combinerMode(boolean smith,boolean open){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,smith?(open?26:27):(open?24:25));}
   void renderAnvilName(GuiGraphics g,int mx,int my,WorkshopDockLayout.Box box){
      anvilName.visible=box!=null&&menu.combinerOpen(false);
      if(!anvilName.visible){anvilName.setFocused(false);return;}
      anvilName.setX(box.x()+8);anvilName.setY(box.y()+24);anvilName.render(g,mx,my,0);
   }
   public boolean anvilNameReady(){return renameDelay<0&&!replies.busy();}
   public boolean craftingReady(){return menu.craftingOpen();}
   public int craftingRecipes(){return menu.recipeCount();}
   public int craftingRecipePosition(){return menu.recipePosition();}
   public void nextCraftingRecipe(){if(minecraft!=null&&minecraft.gameMode!=null&&menu.craftingOpen()&&menu.recipeCount()>1)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,3);}
   public void craftingMode(boolean open){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,open?0:1);}
   public void clearCrafting(){if(minecraft!=null&&minecraft.gameMode!=null&&menu.craftingOpen())minecraft.gameMode.handleInventoryButtonClick(menu.containerId,2);}
   public void restockCrafting(){if(menu.craftingOpen()&&inventoryTransfersReady()){inventoryTransferCooldown=10;request(hasShiftDown()?ArchiveRequestPacket.Action.RESTOCK_CRAFTING_MAX:ArchiveRequestPacket.Action.RESTOCK_CRAFTING,new UUID(0,0));}}
   public net.minecraft.world.item.ItemStack craftingItem(int index){return menu.slots.get(index).getItem();}
   public void craftClick(int index,int button){if(index==ArchiveCombiners.ANVIL_RESULT&&!anvilNameReady())return;if((index>=ArchiveMenu.FURNACE_START||menu.craftingOpen())&&(button==0||button==1))slotClicked(menu.slots.get(index),index,button,hasShiftDown()?net.minecraft.world.inventory.ClickType.QUICK_MOVE:net.minecraft.world.inventory.ClickType.PICKUP);}
   public boolean activeMenu(){return minecraft!=null&&minecraft.player!=null&&minecraft.player.containerMenu==menu;}
   public boolean menuCursorEmpty(){return menu.getCarried().isEmpty();}
   public UUID menuBook(){return menu.book;}
   public boolean requestsBusy(){return replies.busy();}
   public boolean inventoryTransfersReady(){return !replies.busy()&&!replies.needsRefresh()&&snapshot!=null&&!snapshot.readOnly()&&menu.getCarried().isEmpty()&&inventoryTransferCooldown==0;}
   public void workMode(boolean furnace,boolean open){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,furnace?(open?4:5):(open?6:7));}
   public void workButton(int id){if(id==9){if(inventoryTransfersReady())request(hasShiftDown()?ArchiveRequestPacket.Action.RECOVER_UNCRAFT_MAX:ArchiveRequestPacket.Action.RECOVER_UNCRAFT,menu.uncraftToken());return;}if(minecraft!=null&&minecraft.gameMode!=null&&menu.getCarried().isEmpty())minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
   public boolean stationOwned(BookStation station){return WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)&&ClientFeatureAccess.owned(station.feature());}
   public void stationRequirements(BookStation station){if(!WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)){openServiceRequirements(BookServices.Service.CRAFTING);return;}showOverlay(new IndexFeatureUnlockScreen(this,menu.book,station.feature(),()->minecraft.setScreen(this)));}
   public void furnaceAction(boolean output){if(inventoryTransfersReady())request(output?ArchiveRequestPacket.Action.STORE_FURNACE_OUTPUT:ArchiveRequestPacket.Action.RESTOCK_FURNACE,new UUID(0,0));}
   public boolean workOwned(boolean furnace){return WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)&&ClientFeatureAccess.owned(furnace?com.blueeyespark.schoolequipment.research.IndexFeature.FURNACE:com.blueeyespark.schoolequipment.research.IndexFeature.UNCRAFTING);}
   public void workRequirements(boolean furnace){if(!WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)){openServiceRequirements(BookServices.Service.CRAFTING);return;}var feature=furnace?com.blueeyespark.schoolequipment.research.IndexFeature.FURNACE:com.blueeyespark.schoolequipment.research.IndexFeature.UNCRAFTING;showOverlay(new IndexFeatureUnlockScreen(this,menu.book,feature,()->minecraft.setScreen(this)));}
   public void processingMode(boolean grinding,boolean open){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,grinding?(open?10:11):(open?12:13));}
   public boolean processingOwned(boolean grinding){return WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)&&ClientFeatureAccess.owned(grinding?com.blueeyespark.schoolequipment.research.IndexFeature.GRINDSTONE:com.blueeyespark.schoolequipment.research.IndexFeature.STONECUTTER);}
   public void processingRequirements(boolean grinding){if(!WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING)){openServiceRequirements(BookServices.Service.CRAFTING);return;}var feature=grinding?com.blueeyespark.schoolequipment.research.IndexFeature.GRINDSTONE:com.blueeyespark.schoolequipment.research.IndexFeature.STONECUTTER;showOverlay(new IndexFeatureUnlockScreen(this,menu.book,feature,()->minecraft.setScreen(this)));}
   public void processingAction(boolean grinding,boolean cycle){if(cycle){workButton(grinding?14:15);return;}if(inventoryTransfersReady())request(grinding?ArchiveRequestPacket.Action.RECOVER_ENCHANTMENTS:ArchiveRequestPacket.Action.CUT_STONE,menu.processingToken(grinding));}
   public void quickStack(){if(inventoryTransfersReady()){inventoryTransferCooldown=10;request(ArchiveRequestPacket.Action.QUICK_STACK,new UUID(0,0));}}
   public void depositInventory(){
      if(!hasShiftDown()){notice="Hold Shift and click Deposit to move main-inventory items. Your hotbar stays put.";feedbackTicks=80;return;}
      if(inventoryTransfersReady()){inventoryTransferCooldown=10;request(ArchiveRequestPacket.Action.DEPOSIT_INVENTORY,new UUID(0,0));}
   }
   public void openCapacityShop(){showOverlay(new ArchiveCapacityScreen(this,menu.containerId,menu.session,snapshot==null?ArchiveCapacityTier.K4:snapshot.tier()));}
   private void showOverlay(net.minecraft.client.gui.screens.Screen overlay){overlayTransition=true;try{minecraft.setScreen(overlay);}finally{overlayTransition=false;}}
   public void openServiceRequirements(BookServices.Service service){showOverlay(new BookStorageScreen(this,menu.book,service,false));}
   // Recipe browsers temporarily replace this screen while retaining the same server container.
   @Override public void removed(){if(!overlayTransition&&!activeMenu())super.removed();}
   public String sortName(){return sort.name();}
   public void cycleSort(){if(replies.busy())return;sort=ArchiveGrid.Sort.values()[(sort.ordinal()+1)%ArchiveGrid.Sort.values().length];desiredRow=0;debounce=0;request(ArchiveRequestPacket.Action.VIEW,new UUID(0,0));}
   public void refreshArchive(){request(ArchiveRequestPacket.Action.VIEW,new UUID(0,0));}
   public void returnToBook(){var parent=WorkshopReturnContext.parent();onClose();minecraft.setScreen(parent);}
   private void request(ArchiveRequestPacket.Action action,UUID entry){request(action,entry,query);}
   private void request(ArchiveRequestPacket.Action action,UUID entry,String payload){
      if(replies.busy()||minecraft==null||minecraft.gameMode==null)return;
      int sequence=replies.begin();if(sequence==0)return;requestedRow=desiredRow;
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ArchiveRequestPacket(menu.containerId,menu.session,sequence,action,snapshot==null?0:snapshot.revision(),desiredRow,sort,payload,entry));
   }
   public void apply(ArchiveSnapshotPacket p){
      if(p.menu()!=menu.containerId||!p.session().equals(menu.session)||!replies.accept(p.sequence()))return;
      if(desiredRow==requestedRow)desiredRow=p.row();snapshot=p;
      if(p.readOnly())notice="Archive data is preserved read-only.";
      else if(!p.notice().isEmpty()){notice=p.notice();feedbackTicks=80;}
      else if(feedbackTicks==0)notice="Shift-click inventory to deposit; Shift-click an entry to withdraw.";
   }
   @Override protected void containerTick(){
      super.containerTick();if(snapshot!=null&&WorkshopReturnContext.consumeCapacity(menu.book)){openCapacityShop();return;}if(debounce>0)debounce--;
      if(feedbackTicks>0)feedbackTicks--;if(inventoryTransferCooldown>0)inventoryTransferCooldown--;
      if(replies.tick()){notice="No response. Refresh before trying again.";}
      if(!replies.busy()&&!replies.needsRefresh()&&debounce==0&&snapshot!=null&&(desiredRow!=snapshot.row()||!query.equals(snapshot.query())||sort!=snapshot.sort()))request(ArchiveRequestPacket.Action.VIEW,new UUID(0,0));
      var input=menu.slots.get(ArchiveCombiners.ANVIL).getItem();var inputKey=input.isEmpty()?new net.minecraft.nbt.CompoundTag():input.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag());
      if(!inputKey.equals(renameInput)){renameInput=inputKey;settingAnvilName=true;anvilName.setValue(input.isEmpty()?"":input.getHoverName().getString());settingAnvilName=false;renameDelay=-1;}
      if(renameDelay>0)renameDelay--;if(renameDelay==0&&!replies.busy()&&!replies.needsRefresh()&&snapshot!=null&&menu.combinerOpen(false)){renameDelay=-1;request(ArchiveRequestPacket.Action.RENAME_ANVIL,new UUID(0,0),anvilName.getValue());}
      if(panels!=null)panels.refreshAccess();
      var intent=recipeQueue.tick(inventoryTransfersReady()&&queuedRoute!=null&&queuedRoute.open(menu));
      if(intent!=null)request(intent.recovery()?(intent.maximum()?ArchiveRequestPacket.Action.FILL_UNCRAFT_RECIPE_MAX:ArchiveRequestPacket.Action.FILL_UNCRAFT_RECIPE):(intent.maximum()?ArchiveRequestPacket.Action.FILL_RECIPE_MAX:ArchiveRequestPacket.Action.FILL_RECIPE),new UUID(0,0),intent.recipe().toString());
      if(recipeQueue.consumeExpired()){notice="Recipe transfer timed out. Synchronize storage and try again.";feedbackTicks=80;queuedRoute=null;}

      boolean modal=panels!=null&&panels.modal();
      sortButton.setMessage(Component.literal(sort==ArchiveGrid.Sort.NAME?"NAME":sort==ArchiveGrid.Sort.QUANTITY?"QTY":"MOD"));sortButton.active=!modal&&!replies.busy();refresh.active=!modal&&!replies.busy();tools.active=!modal;tools.setMessage(Component.literal("TABS"));clearSearch.active=!modal&&!query.isEmpty();search.setEditable(!modal);if(modal)search.setFocused(false);
   }
   /** Browser adapters receive copies and screen-space rectangles, never custody handles. */
   public java.util.List<WorkshopDockLayout.Box> recipeBrowserAreas(){return panels==null?java.util.List.of():panels.browserAreas();}
   public record BrowserItem(net.minecraft.world.item.ItemStack stack,WorkshopDockLayout.Box area){}
   public BrowserItem recipeBrowserItem(double mx,double my){
      if(panels!=null&&panels.contains(mx,my)){var area=panels.itemArea(mx,my);int slot=panels.browserSlot(mx,my);return area==null||slot<0||craftingItem(slot).isEmpty()?null:new BrowserItem(craftingItem(slot).copy(),area);}
      if(snapshot!=null&&overGrid(mx,my)){int i=index(mx,my);if(i<snapshot.items().size())return new BrowserItem(snapshot.items().get(i).sample(),new WorkshopDockLayout.Box(leftPos+8+i%9*18,topPos+36+i/9*18,16,16));}return null;
   }
   public String recipeTransferProblem(net.minecraft.resources.ResourceLocation id){
      if(!activeMenu()||minecraft.level==null)return "Return to Arcane Storage first.";
      var recipe=minecraft.level.getRecipeManager().byKey(id).orElse(null);var route=recipeRoute(recipe);if(route==null)return "This recipe needs its own workstation.";
      boolean owned=switch(route){case CRAFTING->WorkshopReturnContext.unlocked(BookServices.Service.CRAFTING);case UNCRAFTING->workOwned(false);case SMITHING->WorkshopReturnContext.unlocked(BookServices.Service.SMITHING);case FURNACE->workOwned(true);case STONECUTTER->processingOwned(false);default->stationOwned(BookStation.valueOf(route.name()));};
      if(!owned)return "Unlock "+route.name().toLowerCase(Locale.ROOT).replace('_',' ')+" first.";
      if(!menuCursorEmpty())return "Put down the cursor stack first.";
      if(snapshot==null||snapshot.readOnly()||replies.needsRefresh())return "Synchronize writable storage first.";
      if(recipeQueue.pending())return "An ingredient transfer is already waiting for synchronization.";
      for(int i:route.inputs())if(!craftingItem(i).isEmpty())return "Return the current workstation inputs before choosing a new recipe.";
      return id.toString().length()>64?"This recipe identifier is too long for storage transfer.":"";
   }
   public void transferRecipe(net.minecraft.resources.ResourceLocation recipe,boolean maximum){
      if(!recipeTransferProblem(recipe).isEmpty())return;queuedRoute=recipeRoute(minecraft.level.getRecipeManager().byKey(recipe).orElse(null));
      if(recipeQueue.offer(recipe,maximum,queuedRoute==ArchiveRecipeRoute.UNCRAFTING))panels.showRoute(queuedRoute);
   }
   private ArchiveRecipeRoute recipeRoute(net.minecraft.world.item.crafting.Recipe<?> recipe){var route=ArchiveRecipeRoute.of(recipe);return recoveryRecipes&&route==ArchiveRecipeRoute.CRAFTING?ArchiveRecipeRoute.UNCRAFTING:route;}
   private boolean overGrid(double mx,double my){return mx>=leftPos+8&&mx<leftPos+170&&my>=topPos+36&&my<topPos+144;}
   private int index(double mx,double my){return ((int)my-topPos-36)/18*9+((int)mx-leftPos-8)/18;}
   private int thumb(){return snapshot==null||ArchiveGrid.maxRow(snapshot.total())==0?108:Math.max(12,108*6/((snapshot.total()+8)/9));}
   private void scrollAt(double my){if(snapshot==null)return;desiredRow=TerminalPanelLayout.row(my,scrollGrab,topPos+36,108,thumb(),ArchiveGrid.maxRow(snapshot.total()));}
   @Override public boolean mouseScrolled(double mx,double my,double delta){if(panels!=null&&panels.pickerScroll(delta))return true;if(panels!=null&&panels.contains(mx,my))return true;if(overGrid(mx,my)||mx>=leftPos+172&&mx<leftPos+183&&my>=topPos+36&&my<topPos+144){if(snapshot!=null&&delta!=0)desiredRow=Math.max(0,Math.min(ArchiveGrid.maxRow(snapshot.total()),desiredRow-(delta>0?1:-1)));return true;}return super.mouseScrolled(mx,my,delta);}
   @Override public boolean mouseClicked(double mx,double my,int button){
      customPress=false;
      if(panels!=null&&panels.pickerOpen()){customPress=true;return panels.click(mx,my,button);}
      if(anvilName!=null&&anvilName.visible){if(anvilName.isMouseOver(mx,my)){setFocused(anvilName);anvilName.setFocused(true);return anvilName.mouseClicked(mx,my,button);}anvilName.setFocused(false);}
      if(search!=null&&!search.isMouseOver(mx,my))search.setFocused(false);
      if(panels!=null){int craft=panels.craftingSlot(mx,my);if(craft>=0){customPress=true;craftClick(craft,button);return true;}if(panels.click(mx,my,button)){customPress=true;return true;}}
      if(button==0&&mx>=leftPos+172&&mx<leftPos+183&&my>=topPos+36&&my<topPos+144){customPress=true;dragging=true;int max=snapshot==null?0:ArchiveGrid.maxRow(snapshot.total());int sy=topPos+36+(max==0?0:(108-thumb())*snapshot.row()/max);scrollGrab=my>=sy&&my<sy+thumb()?my-sy:thumb()/2d;scrollAt(my);return true;}
      if(overGrid(mx,my)){customPress=true;
         if(replies.busy()||replies.needsRefresh()||snapshot==null||snapshot.readOnly()||debounce>0||!query.equals(snapshot.query())||sort!=snapshot.sort()||desiredRow!=snapshot.row())return true;
         if(button!=0&&button!=1)return true;int i=index(mx,my);UUID entry=i<snapshot.items().size()?snapshot.items().get(i).id():new UUID(0,0);
         var action=!menu.getCarried().isEmpty()?(button==1?ArchiveRequestPacket.Action.DEPOSIT_ONE:ArchiveRequestPacket.Action.DEPOSIT):hasShiftDown()?ArchiveRequestPacket.Action.TO_INVENTORY:button==1?ArchiveRequestPacket.Action.WITHDRAW_ONE:ArchiveRequestPacket.Action.WITHDRAW;
         request(action,entry);return true;
      }
      if(replies.busy()&&my>=topPos+154&&my<topPos+234&&mx>=leftPos+6&&mx<leftPos+171){customPress=true;return true;}
      return super.mouseClicked(mx,my,button);
   }
   @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){if(panels!=null&&panels.drag(mx,my))return true;if(dragging){scrollAt(my);return true;}if(customPress)return true;return super.mouseDragged(mx,my,button,dx,dy);}
   @Override public boolean mouseReleased(double mx,double my,int button){dragging=false;if(panels!=null)panels.release();if(customPress){customPress=false;return true;}return super.mouseReleased(mx,my,button);}
   @Override public boolean charTyped(char codePoint,int modifiers){if(panels!=null&&panels.pickerOpen())return true;return anvilName!=null&&anvilName.visible&&anvilName.isFocused()?anvilName.charTyped(codePoint,modifiers):panels!=null&&panels.modal()||super.charTyped(codePoint,modifiers);}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(panels!=null&&panels.pickerKey(key))return true;if(anvilName!=null&&anvilName.visible&&anvilName.isFocused()){if(key==256){anvilName.setFocused(false);return true;}if(anvilName.keyPressed(key,scan,modifiers)||anvilName.canConsumeInput())return true;}if(key==256&&search.isFocused()&&!query.isEmpty()&&(panels==null||!panels.modal())){search.setValue("");return true;}if(key==256&&panels!=null&&panels.closeTop())return true;if(panels!=null&&panels.modal())return true;if(key>=49&&key<=57&&hasControlDown()){panels.shortcut(key-49);return true;}if(key==70&&hasControlDown()){setFocused(search);search.setFocused(true);return true;}if(search.isFocused()&&key!=256){if(search.keyPressed(key,scan,modifiers)||search.canConsumeInput())return true;}if(hasControlDown()&&!search.isFocused()){if(key==83){quickStack();return true;}if(key==68&&hasShiftDown()){depositInventory();return true;}if(key==85){if(!requestsBusy())openCapacityShop();return true;}}if(key>=266&&key<=269&&snapshot!=null){desiredRow=ArchiveGrid.readingKey(key,desiredRow,snapshot.total());return true;}return super.keyPressed(key,scan,modifiers);}
   private static String amount(long count){return count>=1099511627776L?String.format(Locale.ROOT,"%.1fT",count/1099511627776d):count>=1073741824L?String.format(Locale.ROOT,"%.1fG",count/1073741824d):count>=1048576?String.format(Locale.ROOT,"%.1fM",count/1048576d):count>=1024?String.format(Locale.ROOT,"%.1fK",count/1024d):Long.toString(count);}
   @Override protected void renderBg(GuiGraphics g,float tick,int mx,int my){
      int x=leftPos,y=topPos;g.fill(x-5,y-5,x+221,y+245,0x99000000);g.fill(x-3,y-3,x+219,y+243,0xFF191426);g.fill(x-2,y-2,x+218,y+242,BookCoverTheme.palette().border());g.fillGradient(x,y,x+216,y+240,0xFFF5E9CC,0xFFE9DAB4);g.fill(x,y,x+216,y+15,BookCoverTheme.palette().header());g.fill(x,y+15,x+216,y+16,BookCoverTheme.palette().border());for(int spine=y+22;spine<y+232;spine+=16)g.fill(x+2,spine,x+4,spine+5,0xFF977096);GrimoirePageStyle.panel(g,x+7,y+18,99,16);g.fill(x+184,y+16,x+185,y+240,0xFFCAB78D);
      for(int i=0;i<54;i++){int sx=x+8+i%9*18,sy=y+36+i/9*18;g.fill(sx-1,sy-1,sx+17,sy+17,0xFFCAB78D);g.fillGradient(sx,sy,sx+16,sy+16,i/9%2==0?0xFFF5E9CC:0xFFF0E3C4,0xFFEADBB9);if(overGrid(mx,my)&&index(mx,my)==i&&(panels==null||!panels.contains(mx,my)))g.fill(sx,sy,sx+16,sy+16,0x44FFFFFF);
         if(snapshot!=null&&i<snapshot.items().size()){var item=snapshot.items().get(i);g.renderItem(item.sample(),sx,sy);g.pose().pushPose();g.pose().translate(sx+16,sy+11,200);g.pose().scale(.75f,.75f,1);String count=amount(item.amount());g.drawString(font,count,-font.width(count),0,0xFFFFFFFF,true);g.pose().popPose();}}
      g.fill(x+174,y+36,x+180,y+144,0xFFD0BE96);if(snapshot!=null){int max=ArchiveGrid.maxRow(snapshot.total()),thumb=max==0?108:Math.max(12,108*6/((snapshot.total()+8)/9));int sy=y+36+(max==0?0:(108-thumb)*snapshot.row()/max);g.fill(x+174,sy,x+180,sy+thumb,max==0?0xFFB6A27C:0xFFB79558);if(max>0)g.fill(x+175,sy+1,x+179,sy+thumb-1,0xFF743568);}
      for(var slot:menu.slots){if(slot.x<0)continue;g.fill(x+slot.x-1,y+slot.y-1,x+slot.x+17,y+slot.y+17,0xFFBDA77E);g.fillGradient(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xFFEFE1BF,0xFFE2D0A7);}
      g.fill(x+8,y+235,x+86,y+237,0xFFD0BE96);g.fill(x+90,y+235,x+170,y+237,0xFFD0BE96);if(snapshot!=null){g.fill(x+8,y+235,x+8+(int)(78*Math.min(snapshot.capacity(),snapshot.stored())/snapshot.capacity()),y+237,0xFF977096);g.fill(x+90,y+235,x+90+80*snapshot.types()/ArchiveCapacityTier.variants(snapshot.capacity()),y+237,0xFFB79558);}
      if(snapshot!=null&&snapshot.total()==0)g.drawString(font,query.isBlank()?"Deposit items to begin":"No matching items",x+12,y+80,0xFF743568,false);
   }
   @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,GrimoirePageStyle.ellipsis(font,replies.needsRefresh()?"REFRESH NEEDED":snapshot!=null&&snapshot.readOnly()?"STORAGE READ-ONLY":feedbackTicks>0?notice:"ARCANE STORAGE",100),8,5,0xFFFFD86A,false);String count=snapshot==null?"Loading...":amount(snapshot.stored())+" / "+amount(snapshot.capacity());String types=snapshot==null?"Inventory":com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(snapshot.types())+" types";g.drawString(font,GrimoirePageStyle.ellipsis(font,types,154-font.width(count)),8,146,0xFF743568,false);g.drawString(font,count,170-font.width(count),146,0xFF71533A,false);}
   @Override public void render(GuiGraphics g,int mx,int my,float tick){
      renderBackground(g);super.render(g,mx,my,tick);if(panels==null||!panels.contains(mx,my))renderTooltip(g,mx,my);
      if(snapshot!=null&&overGrid(mx,my)&&(panels==null||!panels.contains(mx,my))){int i=index(mx,my);if(i<snapshot.items().size()){var item=snapshot.items().get(i);var lines=new ArrayList<Component>(getTooltipFromItem(minecraft,item.sample()));lines.add(Component.literal(String.format(Locale.ROOT,"%,d stored",item.amount())));lines.add(Component.literal("Click: stack | Right-click: one"));lines.add(Component.literal("Shift-click: move to inventory"));g.renderTooltip(font,lines,item.sample().getTooltipImage(),mx,my);}}
      if(my>=topPos&&my<topPos+16&&mx>=leftPos&&mx<leftPos+110&&(panels==null||!panels.contains(mx,my))){String info=(snapshot==null?"Loading...":snapshot.stored()+" / "+snapshot.capacity()+" items | "+snapshot.types()+" / "+ArchiveCapacityTier.variants(snapshot.capacity())+" variants | "+snapshot.total()+" matches")+"\n"+notice+"\nScroll or drag the item rail; Page Up / Down and Home / End browse all matches. Ctrl+F searches.";g.renderTooltip(font,font.split(Component.literal(info),240),mx,my);}
      if(snapshot!=null&&(panels==null||!panels.contains(mx,my))){if((my>=topPos+234&&my<topPos+240||my>=topPos+145&&my<topPos+155)&&mx>=leftPos+8&&mx<leftPos+170){String limits=String.format(Locale.ROOT,"Items: %,d / %,d\nExact variants: %,d / %,d\nMetadata budget: %,d KiB\nItem count and item variety are separate limits.",snapshot.stored(),snapshot.capacity(),snapshot.types(),ArchiveCapacityTier.variants(snapshot.capacity()),ArchiveCapacityTier.metadata(snapshot.capacity())/1024);g.renderTooltip(font,font.split(Component.literal(limits),240),mx,my);}if(mx>=leftPos+172&&mx<leftPos+183&&my>=topPos+36&&my<topPos+144){String range=snapshot.total()==0?"No matching items":(snapshot.row()*9+1)+"-"+Math.min(snapshot.total(),snapshot.row()*9+54)+" / "+snapshot.total()+" matches";g.renderTooltip(font,Component.literal(range),mx,my);}}
      if(panels!=null){panels.render(g,font,mx,my);int craft=panels.browserSlot(mx,my);
         if(craft>=0){hoveredSlot=menu.slots.get(craft);if(menu.getCarried().isEmpty()&&hoveredSlot.hasItem()){g.pose().pushPose();g.pose().translate(0,0,500);g.renderTooltip(font,hoveredSlot.getItem(),mx,my);g.pose().popPose();}}
         if(panels.contains(mx,my)&&!menu.getCarried().isEmpty()){g.pose().pushPose();g.pose().translate(0,0,panels.pickerOpen()?1100:600);g.renderItem(menu.getCarried(),mx-8,my-8);g.renderItemDecorations(font,menu.getCarried(),mx-8,my-8);g.pose().popPose();}
      }
   }
}
