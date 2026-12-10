package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Compact catalogue with explicit selected-offer checkout and the original server transactions. */
public final class CompactShopScreen extends CompactBookScreen {
   private static final String[] MODES={"INSCRIPTIONS","RELIC ORDERS","COMMISSIONS","ITEM BUYBACK","SLOT UNDO","VILLAGER MARKET"};
   private final MasterGrimoireScreen owner;private final Screen parent;private final UUID book;
   private int mode,page,pending,periodic,revision,inventoryTicks;
   private final ShopInventoryObservation inventory=new ShopInventoryObservation();private long epoch;private boolean services,rebuild,initialized,needsRefresh;
   private String query,selected,painted,status="Select an offer. Server validates every checkout.";
   private EditBox search;private Button previous,next,primary,secondary,details,groupPrevious,groupNext,group,refresh;
   private List<MasterGrimoireScreen.IndexShopRow> rows=List.of();
   public CompactShopScreen(MasterGrimoireScreen owner,Screen parent,UUID book,int mode,String query){super(Component.literal("Insight Shop"));this.owner=owner;this.parent=parent;this.book=book;this.mode=mode;this.query=query;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   public boolean matches(UUID id){return book.equals(id);}
   public static MasterGrimoireScreen ownerFor(Screen screen,UUID id){if(screen instanceof MasterGrimoireScreen main&&main.matches(id))return main;if(screen instanceof CompactShopScreen shop&&shop.matches(id))return shop.owner;return null;}
   public void acceptSnapshot(ItemStack stack,int revision){owner.indexShopAcceptSnapshot(stack,revision);pending=0;painted=null;selected=null;status="Book state updated. Refreshing current offers...";owner.indexShopRefresh(mode);rebuild=true;}
   private IndexFeature feature(){return switch(mode){case 1,2->IndexFeature.RELIC_ORDERS;case 3,4->IndexFeature.RECLAIM;case 5->IndexFeature.VILLAGER_MARKET;default->IndexFeature.INSIGHT_SHOP;};}
   private boolean gate(IndexFeature feature,Runnable resume){if(ClientFeatureAccess.owned(feature)){resume.run();return true;}minecraft.setScreen(new IndexFeatureUnlockScreen(this,book,feature,()->{minecraft.setScreen(this);resume.run();}));return false;}
   private void changeMode(){chooseMode((mode+1)%MODES.length);}
   private void chooseMode(int target){if(pending>0)return;IndexFeature feature=switch(target){case 1,2->IndexFeature.RELIC_ORDERS;case 3,4->IndexFeature.RECLAIM;case 5->IndexFeature.VILLAGER_MARKET;default->IndexFeature.INSIGHT_SHOP;};gate(feature,()->{mode=target;page=0;selected=null;painted=null;services=false;query="";refresh();rebuild=true;});}
   private void refresh(){if(pending>0)return;painted=null;selected=null;periodic=0;if(ClientFeatureAccess.owned(feature()))owner.indexShopRefresh(mode);rebuild=true;}
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,rows.size(),4);selected=null;painted=null;rebuild=true;}
   private MasterGrimoireScreen.IndexShopRow selected(){return rows.stream().filter(row->row.key().equals(selected)).findFirst().orElse(null);}
   private void group(int delta){if(pending>0)return;owner.indexShopGroup(mode,delta);page=0;refresh();}
   private void filter(int type){owner.indexShopCycleFilter(type,mode);selected=null;painted=null;page=0;rebuild=true;}
   private void service(int choice){if(pending>0)return;IndexFeature feature=switch(choice){case 0->IndexFeature.TRADE_JOURNAL;case 1->IndexFeature.WISHLIST;case 2->IndexFeature.REPUTATION;case 3->IndexFeature.SPECIAL_ORDERS;case 4->IndexFeature.STORAGE;case 6->IndexFeature.BARTER;default->IndexFeature.INSIGHT_SHOP;};gate(feature,()->{painted=null;owner.indexShopServices(choice,this,selected());});}
   private void checkout(boolean second){var row=selected();if(pending>0||row==null||!row.key().equals(painted)||!ClientFeatureAccess.owned(feature()))return;if(owner.indexShopCheckout(row,second)){pending=60;painted=null;status="Waiting for server checkout confirmation...";rebuild=true;}else status="Hold Shift for commissions or sales. Recheck balance, materials, stock and upgrade eligibility; REFRESH if needed.";}
   @Override protected void initPage(){
      beginBook();painted=null;revision=GrimoireData.revision(owner.indexBookStack());
      if(!initialized||needsRefresh&&pending==0){initialized=true;needsRefresh=false;owner.indexShopRefresh(mode);}
      if(mode==3)inventory.observe(owner.indexShopInventory());epoch=owner.indexShopEpoch();rows=ClientFeatureAccess.owned(feature())?owner.indexShopRows(mode,query):List.of();page=CompactLeafLayout.page(page,rows.size(),4);
      if(selected!=null&&rows.stream().noneMatch(row->row.key().equals(selected)))selected=null;
      bookButton(MODES[mode]+" >",17,45,168,this::changeMode);
      if(services){
         bookButton("BACK TO OFFERS",17,70,168,()->{services=false;rebuild=true;});
         if(mode<=2)bookButton(owner.indexShopFilter(0,mode),17,95,168,()->filter(0));if(mode==1)bookButton(owner.indexShopFilter(1,mode),17,120,168,()->filter(1));if(mode==1||mode==2)bookButton(owner.indexShopFilter(2,mode),17,145,168,()->filter(2));
         bookButton("TRADE JOURNAL",17,175,168,()->service(0));bookButton("WISHLIST",17,200,168,()->service(1));bookButton("REPUTATION",17,231,168,()->service(2));
         for(int i=0;i<MODES.length;i++){int target=i;bookTab(MODES[i],211,45+i*25,168,()->mode==target,()->chooseMode(target));}
         bookButton("SPECIAL ORDERS",211,195,168,()->service(3));bookButton("STORAGE UPGRADES",211,220,168,()->service(4));bookButton("INSIGHT CURRENCY",211,255,168,()->service(5));
         bookButton("RETURN",17,255,76,this::onClose);return;
      }
      search=addRenderableWidget(new GrimoireEditBox(font,bookX+23,bookY+76,156,16,Component.literal("Search shop names, mods and IDs")));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setHint(Component.literal("Search name, mod or ID"));search.setMaxLength(96);search.setValue(query);search.setResponder(value->{query=value;page=0;selected=null;painted=null;rebuild=true;});
      groupPrevious=bookButton("<",17,103,22,()->group(-1));group=bookButton("GROUP",43,103,116,()->group(1));groupNext=bookButton(">",163,103,22,()->group(1));
      bookButton("OPTIONS & SERVICES",17,130,168,()->{services=true;painted=null;rebuild=true;});
      details=bookButton("FULL DETAILS",17,155,168,()->{var row=selected();if(row!=null){painted=null;minecraft.setScreen(new GrimoireReadingScreen(this,row.title(),row.report()));}});
      primary=bookButton("SELECT AN OFFER",17,180,168,()->checkout(false));secondary=bookButton("SECOND PAYMENT",17,205,168,()->checkout(true));
      refresh=bookButton("REFRESH OFFERS",17,231,168,this::refresh);bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=page*4;i<CompactLeafLayout.end(page,rows.size(),4);i++){
         var row=rows.get(i);var box=CompactLeafLayout.catalogRow(i-page*4);
         addRenderableWidget(new Button(Button.builder(Component.literal(row.title()+". "+row.summary()),b->{selected=row.key();painted=null;}).bounds(bookX+box.x(),bookY+box.y(),168,36)){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){int x=getX(),y=getY();boolean active=row.key().equals(selected);if(active||isHoveredOrFocused())g.fill(x,y,x+168,y+36,active?0x33743568:0x33B99155);if(row.mode()==0&&row.source() instanceof GrimoireCatalog.Entry spell)owner.indexSpellIcon(g,spell.id(),x+2,y+8,16);else {g.renderItem(row.icon(),x+2,y+8);g.renderItemDecorations(font,row.icon(),x+2,y+8);}g.drawString(font,GrimoirePageStyle.ellipsis(font,row.title(),142),x+24,y+3,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,row.summary(),142),x+24,y+19,0xFF743568,false);g.fill(x+24,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(row.title()+"\n"+row.summary()+"\nSelect, then read FULL DETAILS before checkout."),210));if(row.mode()!=0&&visualHover(x+1,y+7,20,20)&&!row.icon().isEmpty())deferVisualTooltip(Screen.getTooltipFromItem(minecraft,row.icon()).stream().flatMap(line->font.split(line,210).stream()).toList());}
         });
      }
      if(mode==5)bookButton("BARTER PLAN",105,255,80,()->service(6));
   }
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(mode==3&&pending==0&&++inventoryTicks>=10){inventoryTicks=0;if(inventory.observe(owner.indexShopInventory())){selected=null;painted=null;status="Inventory changed. Review the refreshed buyback items before selling.";rebuild=true;}}if(pending>0&&--pending==0){status="Checkout response timed out. Refreshing; no purchase is claimed as confirmed.";refresh();}if(pending==0&&(mode==4||mode==5||!owner.indexShopReady(mode))&&selected==null&&!services&&++periodic>=40){periodic=0;owner.indexShopRefresh(mode);rebuild=true;}if(epoch!=owner.indexShopEpoch()||revision!=GrimoireData.revision(owner.indexBookStack())){selected=null;painted=null;rebuild=true;}if(rebuild){rebuild=false;boolean focus=search!=null&&search.isFocused();int cursor=search==null?0:search.getCursorPosition();rebuildWidgets();if(!services&&focus&&search!=null){setFocused(search);search.setFocused(true);search.setCursorPosition(Math.min(cursor,query.length()));}}}
   @Override public void removed(){painted=null;needsRefresh=true;super.removed();}
   @Override public void onClose(){painted=null;pending=0;owner.resumeAfterShopService();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!services&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!services&&!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,CompactLeafLayout.pages(rows.size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(services||delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Insight Shop",services?"Options & services":MODES[mode]);
      if(services){if(mode>=3)copy(g,mode==3?"Items follow your inventory slots.":mode==4?"Review the slot upgrades you have installed.":"Trades follow the selected profession and trade level.",17,103,55,0xFF71533A);super.renderPage(g,mx,my,tick);for(int i=0;i<3;i++)if((i==0&&mode<=2||i==1&&mode==1||i==2&&(mode==1||mode==2))&&visualHover(bookX+17,bookY+95+i*25,168,19))deferVisualTooltip(font.split(Component.literal(owner.indexShopFilter(i,mode)),210));return;}
      GrimoirePageStyle.panel(g,bookX+17,bookY+70,168,27);boolean groups=mode==0||mode==5;group.visible=groupPrevious.visible=groupNext.visible=groups;group.setMessage(Component.literal(GrimoirePageStyle.ellipsis(font,owner.indexShopGroup(mode),104)));group.active=groupPrevious.active=groupNext.active=pending==0;
      if(!groups)copy(g,"Choose an offer on the facing page.",17,103,22,0xFF71533A);
      var row=selected();details.active=row!=null&&pending==0;primary.active=pending==0&&owner.indexShopCanBuy(row,false);primary.setMessage(Component.literal(row==null?"SELECT AN OFFER":row.primary()));secondary.visible=row!=null&&!row.secondary().isEmpty();secondary.active=pending==0&&owner.indexShopCanBuy(row,true);secondary.setMessage(Component.literal(row==null?"":row.secondary()));refresh.active=pending==0;search.active=pending==0;search.setEditable(search.active);
      GrimoirePageStyle.status(g,font,com.blueeyespark.schoolequipment.grimoire.InsightAmounts.compact(owner.indexShopBalance())+" Insight | "+rows.size()+" offers",bookX+211,bookY+45,168,0xFF743568);if(visualHover(bookX+211,bookY+45,168,11))deferVisualTooltip(font.split(Component.literal("Balance: "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(owner.indexShopBalance())+" Insight\n"+rows.size()+" matching offers"),210));if(rows.isEmpty())copy(g,ClientFeatureAccess.owned(feature())?"No matching offers are available. Wait for a server reply, clear search or change the filters in OPTIONS & SERVICES.":"This service is locked. Choose its mode to review unlock requirements.",211,79,132,0xFF71533A);
      GrimoirePageStyle.status(g,font,status,bookX+211,bookY+237,168,0xFF71533A);previous.active=pending==0&&page>0;next.active=pending==0&&(page+1)*4<rows.size();pageNumber(g,page,rows.size(),4);painted=pending==0&&row!=null&&row.epoch()==owner.indexShopEpoch()?row.key():null;
      super.renderPage(g,mx,my,tick);if(visualHover(bookX+211,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));if(visualHover(bookX+43,bookY+103,116,19)&&groups)deferVisualTooltip(font.split(Component.literal(owner.indexShopGroup(mode)),210));
   }
}
