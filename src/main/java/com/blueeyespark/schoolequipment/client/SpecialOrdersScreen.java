package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.SpecialOrders;
import com.blueeyespark.schoolequipment.grimoire.SpecialOrderLayout;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Exact packages with explicit fees, inventory requirements and no optimistic delivery. */
public final class SpecialOrdersScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private SpecialOrders.Package kind=SpecialOrders.Package.ARMOR_SET;
   private final List<String> providers;private int providerIndex;
   private Button provider,quote,buy,category,previous,next;
   private UUID requestId,paintedToken;private SpecialOrders.Report report;
   private int pending,quoteTicks,page;
   private String status="Choose a provider and package, then QUOTE. Nothing is purchased by inspection.";
   private List<FormattedCharSequence> lines=List.of();
   public SpecialOrdersScreen(Screen parent,UUID bookId,List<String> providers){
      super(Component.literal("Special Orders"));this.parent=parent;this.bookId=bookId;
      this.providers=providers.stream().filter(SpecialOrders::validProvider).distinct().sorted().limit(512).toList();
      if(this.providers.isEmpty())throw new IllegalArgumentException("No server catalog providers");
      providerIndex=Math.max(0,this.providers.indexOf("school_equipment_complements"));
   }
   private String selectedProvider(){return providers.get(providerIndex);}
   private String providerName(){return selectedProvider().equals("school_equipment_complements")?"Arcane Horizons":selectedProvider().replace('_',' ');}
   private boolean supported(){return true;}
   private int rows(){return 18;}
   public void applySnapshot(SpecialOrderSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId))return;
      pending=0;requestId=null;paintedToken=null;report=packet.report();quoteTicks=report.quoted()?580:0;page=0;status=report.notice();
      if(report.quoted()&&(!report.provider().equals(selectedProvider())||report.kind()!=kind))invalidate("Selection changed. QUOTE again.");
   }
   private void invalidate(String notice){report=null;paintedToken=null;quoteTicks=0;page=0;status=notice;}
   private void send(boolean purchase){
      if(pending>0)return;UUID token=SpecialOrders.NONE;
      if(purchase){
         if(!hasShiftDown()){status="Hold Shift and click ORDER to pay the exact quoted total.";return;}
         if(report==null||!report.quoted()||quoteTicks<=0||!report.token().equals(paintedToken)||report.balance()<report.price())return;
         token=paintedToken;
      }
      requestId=UUID.randomUUID();pending=60;
      var packet=new RequestSpecialOrderPacket(bookId,requestId,purchase?RequestSpecialOrderPacket.Action.BUY:RequestSpecialOrderPacket.Action.QUOTE,
         purchase?"":selectedProvider(),purchase?SpecialOrders.Package.ARMOR_SET:kind,token);
      invalidate(purchase?"Waiting for server confirmation. Inspect inventory if the response is lost.":"Preparing an exact provider package...");
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private String text(){
      String help="\n\nHOW ORDERS WORK\nClick the provider button to cycle available catalog providers; Shift-click cycles backward. Click the package button to change categories. The server selects the lowest catalog-price eligible items, with item ID as a tie-breaker. QUOTE shows every exact item before payment.\n\nARMOR SET: one item for each armor slot. SPELLBLADE: a spellbook, weapon and accessory. ACCESSORY PAIR: two distinct accessories. Every item comes from the chosen provider; incomplete packages are unavailable.\n\nHandling costs 10% of the item subtotal, rounded up, with a 100 Insight minimum. It is included in the total and never increases salvage receipts.\n\nKeep one empty main-inventory slot per listed item. Delivery uses those empty slots without dropping gear. Quotes expire after up to 30 game seconds and do not reserve items or currency.\n\nThese packages use existing eligible catalog gear. They do not grant native research, spells, upgrades or crafting permissions. No stock reservation or asynchronous crafting job is created.";
      if(report==null||!report.quoted())return "NO ACTIVE ORDER QUOTE\n"+status+help;
      StringBuilder out=new StringBuilder(report.provider()+" / "+report.kind().name().replace('_',' ')+"\n\nEXACT DELIVERY\n");
      for(var line:report.lines())out.append("1 x ").append(line.name()).append(" | ").append(line.price()).append(" Insight\n").append(line.item()).append("\n\n");
      return out+"HANDLING: "+report.fee()+" Insight\nTOTAL: "+report.price()+" Insight\nConfirmed balance: "+report.balance()+"\nEmpty inventory slots needed: "+report.lines().size()+"\n\n"+status+help;
   }
   @Override public void tick(){
      super.tick();if(quoteTicks>0&&--quoteTicks==0){paintedToken=null;status="Quote expired. QUOTE again before ordering.";}
      if(pending>0&&--pending==0){requestId=null;invalidate("No response received. Inspect inventory, then QUOTE again. Late replies are ignored.");}
   }
   @Override public void onClose(){requestId=null;pending=0;invalidate("");if(parent instanceof MasterGrimoireScreen screen)screen.resumeAfterShopService();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void turn(int delta){page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,lines.size(),18);}
   @Override protected void initPage(){beginBook();paintedToken=null;bookButton("RETURN",17,255,76,this::onClose);
      provider=bookButton(providerName(),17,45,168,()->{if(pending>0)return;providerIndex=Math.floorMod(providerIndex+(hasShiftDown()?-1:1),providers.size());provider.setMessage(Component.literal(providerName()));invalidate("Provider changed. QUOTE again.");});
      category=bookButton(kind.name().replace('_',' '),17,70,168,()->{if(pending>0)return;kind=SpecialOrders.Package.values()[(kind.ordinal()+1)%SpecialOrders.Package.values().length];invalidate("Package changed. QUOTE again.");category.setMessage(Component.literal(kind.name().replace('_',' ')));});
      quote=bookButton("QUOTE PACKAGE",17,105,168,()->send(false));buy=bookButton("ORDER (SHIFT)",17,130,168,()->send(true));previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){bookFrame(g,"Special Orders","Exact delivery quote");
      boolean ready=pending==0&&report!=null&&report.quoted()&&quoteTicks>0;paintedToken=ready?report.token():null;
      copy(g,ready?report.price()+" Insight total\nBalance: "+report.balance()+"\nQuote: ~"+((quoteTicks+19)/20)+" seconds":"Choose a provider and package. Inspect the exact quote before paying.",17,166,44,0xFF71533A);
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+213,168,0xFF743568);lines=font.split(Component.literal(text()),168);page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,lines.size(),18);int start=page*18,end=Math.min(lines.size(),start+18);for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      buy.active=ready&&report.balance()>=report.price();quote.active=pending==0;category.active=pending==0;provider.active=pending==0;previous.active=page>0;next.active=end<lines.size();pageNumber(g,page,lines.size(),18);super.renderPage(g,mx,my,tick);
      if(provider.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(providerName()+" | "+(providerIndex+1)+" / "+providers.size()+" | Shift-click for previous provider"),210));
   }
}
