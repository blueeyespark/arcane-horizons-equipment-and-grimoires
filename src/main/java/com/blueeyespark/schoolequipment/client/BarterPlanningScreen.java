package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.ContractBoardLayout;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Display only. Original trade identity must survive server refresh; never silently follows a replacement. */
public final class BarterPlanningScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return returnScreen;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final MasterGrimoireScreen parent;private final Screen returnScreen;
   private final UUID bookId;
   private final VillagerInsightMarket.Entry selected;
   private VillagerInsightMarket.Entry offer;
   private BarterInputs.Plan inputs;
   private int page,pending,inventoryTicks,balance;
   private boolean confirmed,changed;
   private UUID requestId;
   private String status="Checking the selected offer with the server...";
   private Button previous,next;
   public BarterPlanningScreen(MasterGrimoireScreen parent,UUID bookId,VillagerInsightMarket.Entry offer){this(parent,bookId,offer,parent);}
   public BarterPlanningScreen(MasterGrimoireScreen parent,UUID bookId,VillagerInsightMarket.Entry offer,Screen returnScreen){
      super(Component.literal("Master Grimoire - Barter Planner"));this.parent=parent;this.returnScreen=returnScreen;this.bookId=bookId;this.selected=offer;this.offer=offer;
   }
   public boolean matches(UUID book){return bookId.equals(book);}
   public void apply(VillagerMarketSnapshotPacket packet){
      if(pending<=0 || !packet.matches(bookId,selected.profession(),requestId))return;
      requestId=null;parent.applyVillagerSnapshot(packet.professions(),packet.profession(),packet.entries());
      pending=0;var current=BarterOfferSelection.current(selected,packet.profession(),packet.entries());
      confirmed=current!=null;changed=current==null;
      if(current!=null)offer=current;
      status=changed?"Offer changed or disappeared. RETURN and reopen the desired row; no replacement was selected."
         :"Server offer snapshot confirmed. Inventory is a local preview; checkout always revalidates.";
      observe();page=0;
   }
   private void observe(){
      if(minecraft.player!=null){inputs=BarterInputs.plan(minecraft.player,offer.costA(),offer.costB());
         balance=GrimoireLocator.findMaster(minecraft.player,bookId).map(GrimoireData::insight).orElse(0);}
   }
   private void refresh(){
      if(pending>0)return;
      confirmed=false;pending=60;requestId=UUID.randomUUID();observe();status="Checking this exact offer with the server...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestVillagerMarketSnapshotPacket(bookId,selected.profession(),requestId));
   }
   @Override public void tick(){
      if(++inventoryTicks>=10){inventoryTicks=0;observe();}
      if(pending>0 && --pending==0){requestId=null;confirmed=false;status="No server response yet. REFRESH before relying on the offer snapshot.";}
   }
   @Override public boolean isPauseScreen(){return false;}
   @Override public void onClose(){minecraft.setScreen(returnScreen);}
   private static String name(ItemStack stack){
      if(stack.isEmpty())return "none";
      try{return stack.getCount()+" "+stack.copy().getHoverName().getString();}
      catch(RuntimeException | LinkageError unsafeProvider){return stack.getCount()+" "+BuiltInRegistries.ITEM.getKey(stack.getItem());}
   }
   private List<net.minecraft.util.FormattedCharSequence> lines(){
      List<String> text=new ArrayList<>();
      text.add(changed?"PREVIOUS OFFER ONLY: the selected token is no longer current.":!confirmed?"Offer not yet confirmed. Counts below describe the selected snapshot only.":"Selected server offer confirmed; this page cannot buy, reserve or consume anything.");
      text.add("Result: "+name(offer.result())+" | stock "+Math.max(0,offer.maxUses()-offer.uses())+" / "+offer.maxUses());
      if(inputs!=null){
         text.add("Input A: "+name(offer.costA()));
         text.add("Required "+inputs.requiredA()+" | allocated "+inputs.allocatedA()+" | missing "+inputs.missingA());
         text.add("Input B: "+name(offer.costB()));
         text.add("Required "+inputs.requiredB()+" | allocated "+inputs.allocatedB()+" | missing "+inputs.missingB());
         text.add(!inputs.issue().isEmpty()?inputs.issue():inputs.ready()?"Original inputs: sufficient in this inventory preview.":"Original inputs: incomplete in this inventory preview.");
      }
      text.add(offer.insightCost()<=0?"Insight alternative: unavailable; original items required by current offer/policy."
         :"Insight alternative: "+offer.insightCost()+" | book balance "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(balance)+" | shortfall "+Math.max(0,offer.insightCost()-balance));
      text.add("Original inputs OR the complete Insight price, never both. Both choices share stock. Sold-out or changed offers cannot be promised by this preview.");
      text.add("Matching counts inventory + offhand only, not worn armor, Curios, containers or remote storage. NBT-specific inputs must match their required tags; matching base IDs alone may not suffice.");
      text.add("Shared matches are allocated once, after exclusive matches. Per-input deficits reflect that allocation, not two independent inventory totals. Preview updates every half-second; REFRESH rechecks the server offer.");
      text.add("Return to the market to choose TRADE ITEMS or Insight. The server checks the exact current token, costs, stock and payment. Normal villagers are unchanged.");
      List<net.minecraft.util.FormattedCharSequence> out=new ArrayList<>();
      for(String line:text){out.addAll(font.split(Component.literal(line),168));out.add(net.minecraft.util.FormattedCharSequence.EMPTY);}
      return out;
   }
   private int rows(){return 18;}
   private void turn(int delta){page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,lines().size(),rows());}
   @Override protected void initPage(){beginBook();bookButton("RETURN",17,255,76,this::onClose);bookButton("REFRESH OFFER",17,231,168,this::refresh);previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));observe();if(!confirmed&&!changed&&pending==0)refresh();}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines().size(),rows())))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Barter Planner","Exact offer record");copy(g,selected.profession()+" | tier "+selected.level(),17,45,33,0xFF743568);
      copy(g,"Compare original inputs with the complete Insight alternative. This page only previews one exact trade; payment still happens in the market.",17,99,88,0xFF71533A);
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+213,168,0xFF743568);var text=lines();page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,text.size(),rows());int start=page*rows(),end=Math.min(text.size(),start+rows());
      for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,text.get(i),bookX+211,bookY+45+(i-start)*11);previous.active=page>0;next.active=end<text.size();pageNumber(g,page,text.size(),rows());super.renderPage(g,mx,my,tick);
   }
}
