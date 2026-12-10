package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Read-only, player-owned book-market standing. Never represents native villager gossip. */
public final class MarketReputationScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;
   private final UUID bookId;
   private UUID requestId;
   private MarketReputationSnapshotPacket snapshot;
   private int pending,page;
   private Button previous,next,refresh;
   private List<FormattedCharSequence> lines=List.of();
   private String status="Requesting your book-market reputation...";

   public MarketReputationScreen(Screen parent,UUID bookId){super(Component.literal("Book-Market Reputation"));this.parent=parent;this.bookId=Objects.requireNonNull(bookId);}
   public void applySnapshot(MarketReputationSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId))return;
      requestId=null;pending=0;snapshot=packet;page=0;
      status=ResearchTrophies.clean(packet.notice());
      if(status.isEmpty())status=packet.readOnly()?"Reputation unavailable or preserved read-only.":"Server-confirmed book-market standing for this player and world.";
      rebuildLines();
   }
   private void request(){
      if(pending>0)return;UUID nextRequest=UUID.randomUUID();
      var packet=new RequestMarketReputationPacket(bookId,nextRequest);
      requestId=nextRequest;pending=60;snapshot=null;page=0;lines=List.of();status="Requesting your book-market reputation...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private String report(){
      if(snapshot==null||snapshot.readOnly())return status+"\n\nNo points, daily allowance or discount are confirmed. REFRESH to verify your current standing.";
      return "CURRENT BENEFIT\nUp to "+snapshot.discountPercent()+"% off eligible book-market Insight prices. Rounding and the resale floor may limit savings.\nOriginal trade items and emerald prices stay unchanged.\n\nTODAY\n"
         +snapshot.earnedToday()+" / 4 distinct offers credited; "+snapshot.remaining()+" more point(s) available.\n\nMILESTONES\n10 points: Regular - up to 1%\n30 points: Trusted - up to 2%\n60 points: Patron - up to 3%\n100 points: reputation cap\n\nHOW IT WORKS\nSuccessful book-market purchases can earn one point for a different offer, up to four per game day. Repeated purchases of that same offer do not add more points that day.\n\nBoth original-item and Insight payments can build standing. Failed purchases, buybacks and normal villagers do not. Progress before this system was installed is not reconstructed.\n\nDiscounts subtract the integer part of the percentage saving, so a small price may stay the same. The resale floor can also limit savings. A positive Insight price stays at least 1. Refresh offers after your standing changes.\n\nStanding belongs to this player and world, not the book item. Copying or swapping books does not grant another player's reputation. Daily windows use game time; rolling time backwards does not reset the allowance.";
   }
   @Override public void tick(){
      super.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;page=0;status="Response not received. REFRESH to verify; late replies are ignored.";rebuildLines();}
   }
   @Override public void onClose(){requestId=null;pending=0;snapshot=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void rebuildLines(){if(font==null)return;lines=font.split(Component.literal(report()),168);page=CompactLeafLayout.page(page,lines.size(),18);}
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,lines.size(),18);}
   @Override protected void initPage(){beginBook();bookButton("RETURN",17,255,76,this::onClose);refresh=bookButton("REFRESH STANDING",17,231,168,this::request);previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));rebuildLines();if(snapshot==null&&requestId==null&&pending==0)request();}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Market Reputation","Benefits & rules");boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly();
      copy(g,ready?snapshot.rank()+" | "+snapshot.points()+" / 100 points":"Standing not confirmed",17,45,33,0xFF743568);
      copy(g,ready?"Up to "+snapshot.discountPercent()+"% off eligible Insight prices.\n\n"+snapshot.remaining()+" / 4 daily credits remain.\n\nOriginal trade prices and normal villagers stay unchanged.":"Refresh to read your player-owned standing and current benefit. No balance or allowance is confirmed yet.",17,99,110,0xFF71533A);
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+213,168,0xFF743568);int start=page*18,end=Math.min(lines.size(),start+18);for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      previous.active=page>0;next.active=end<lines.size();refresh.active=pending==0;pageNumber(g,page,lines.size(),18);super.renderPage(g,mx,my,tick);
   }
}
