package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.ArtifactRestoration;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** A server-quoted offhand service. The client never chooses repair data, price or materials. */
public final class ArtifactRestorationScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private UUID requestId,paintedToken;
   private ArtifactRestoration.Report report;
   private int pending,quoteTicks,page;
   private String status="Inspecting restoration requirements...";
   private Button restore,refresh,previous,next,appraiseShortcut;
   private List<FormattedCharSequence> lines=List.of();
   public ArtifactRestorationScreen(Screen parent,UUID bookId){super(Component.literal("Artifact Restoration"));this.parent=parent;this.bookId=bookId;}
   public void applySnapshot(ArtifactRestorationSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId))return;
      requestId=null;pending=0;paintedToken=null;report=packet.report();quoteTicks=report.quoted()?580:0;page=0;status=report.notice();
   }
   
   private int rows(){return com.blueeyespark.schoolequipment.research.CompactLeafLayout.REPORT_ROWS;}
   private String text(){
      if(report==null)return status+"\n\nNo quote, balance or material counts are confirmed.";
      String instructions="\n\nHOW TO PREPARE\nComplete the Equipment Field Study contract. Place one damaged Arcane Horizons Eldritch armor piece in your offhand, then REFRESH.\n\nPlain Amethyst Shards are taken only from your main inventory. Named or tagged shards are not consumed. Foreign gear, worn armor slots and installed Curios are not repaired by this service.\n\nOnly durability changes. Original enchantments, spells, upgrades, repair-cost tags and other item data are retained. No native research or foreign repair rule is bypassed.\n\nQuotes last up to 30 game seconds and do not reserve items or Insight. Changing the offhand copy, research requirements, book, or dimension invalidates confirmation. Hold Shift and click RESTORE to pay the displayed costs.";
      if(!report.quoted())return "NO ACTIVE RESTORATION QUOTE\n"+status+instructions;
      return report.name()+"\n"+report.item()+"\n\nDURABILITY REPAIR\nDamage: "+report.damage()+" / "+report.maximum()+" -> 0\n\nPAYMENT\n"+report.price()+" Insight | confirmed balance: "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(report.balance())+"\n"+report.shards()+" plain Amethyst Shard(s) | confirmed available: "+report.available()+"\n\n"+status+instructions;
   }
   private void send(RequestArtifactRestorationPacket.Action action){
      if(pending>0)return;
      UUID token=ArtifactRestoration.NONE;
      if(action==RequestArtifactRestorationPacket.Action.RESTORE){
         if(!hasShiftDown()){status="Hold Shift and click RESTORE to confirm paying the quoted costs.";return;}
         if(report==null||!report.quoted()||quoteTicks<=0||!report.token().equals(paintedToken)||report.balance()<report.price()||report.available()<report.shards())return;
         token=paintedToken;
      }
      UUID nextRequest=UUID.randomUUID();var packet=new RequestArtifactRestorationPacket(bookId,nextRequest,action,token);
      requestId=nextRequest;pending=60;report=null;paintedToken=null;quoteTicks=0;page=0;
      status=action==RequestArtifactRestorationPacket.Action.REQUEST?"Requesting an exact offhand restoration quote...":"Waiting for server confirmation; no local repair or payment is assumed.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private void turn(int delta){page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,lines.size(),rows());}
   @Override public void tick(){
      super.tick();if(quoteTicks>0&&--quoteTicks==0){paintedToken=null;status="Quote expired. REFRESH before restoring.";}
      if(pending>0&&--pending==0){requestId=null;report=null;paintedToken=null;status="Response not received. REFRESH and inspect inventory; late replies are ignored.";}
   }
   @Override public void onClose(){requestId=null;pending=0;report=null;paintedToken=null;if(parent instanceof MasterGrimoireScreen screen)screen.resumeAfterShopService();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override protected void initPage(){
      beginBook();paintedToken=null;
      bookButton("RETURN",17,255,76,this::onClose);
      appraiseShortcut=bookButton("APPRAISE",105,255,80,()->{if(pending==0){paintedToken=null;quoteTicks=0;minecraft.setScreen(new OwnedAppraisalScreen(this,bookId));}});
      refresh=bookButton("REFRESH QUOTE",17,207,168,()->send(RequestArtifactRestorationPacket.Action.REQUEST));
      restore=bookButton("RESTORE (SHIFT)",17,231,168,()->send(RequestArtifactRestorationPacket.Action.RESTORE));
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      if(pending==0)send(RequestArtifactRestorationPacket.Action.REQUEST);
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines.size(),rows())))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Artifact Restoration","Requirements & record");
      boolean quoted=report!=null&&report.quoted();
      if(!quoted){
         g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ANVIL),bookX+17,bookY+45);
         copy(g,"Prepare an artifact",17,70,22,0xFF743568);
         copy(g,"Complete Equipment Field Study. Put damaged Arcane Horizons armor in your offhand, then refresh the quote.",17,99,77,0xFF71533A);
      }else{
         GrimoirePageStyle.itemIcon(g,report.item(),bookX+17,bookY+45);
         GrimoirePageStyle.wrapped(g,font,report.name(),bookX+40,bookY+45,145,25,0xFF743568);
         rule(g,17,77);
         copy(g,report.damage()+" damage -> 0",17,88,11,0xFF3B2118);
         copy(g,report.price()+" Insight",17,110,11,0xFF3B2118);
         copy(g,report.shards()+" Amethyst Shard(s)",17,126,11,0xFF3B2118);
         copy(g,"Balance: "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(report.balance()),17,145,11,report.balance()>=report.price()?0xFF47733A:0xFF8A352E);
         copy(g,"Shards: "+report.available(),17,160,11,report.available()>=report.shards()?0xFF47733A:0xFF8A352E);
         copy(g,quoteTicks>0?"Quote: ~"+(quoteTicks+19)/20+" seconds":"Expired - refresh",17,176,11,0xFF71533A);
      }
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+191,168,0xFF743568);
      lines=font.split(Component.literal(text()),168);page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,lines.size(),rows());
      int start=page*rows(),end=Math.min(lines.size(),start+rows());
      for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      boolean ready=pending==0&&quoteTicks>0&&quoted;paintedToken=ready?report.token():null;
      restore.active=ready&&report.balance()>=report.price()&&report.available()>=report.shards();refresh.active=pending==0;appraiseShortcut.active=pending==0;
      previous.active=page>0;next.active=end<lines.size();pageNumber(g,page,lines.size(),rows());
      super.renderPage(g,mx,my,tick);
   }
}
