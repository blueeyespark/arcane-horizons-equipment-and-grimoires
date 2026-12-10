package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.ResearchTrophies;
import com.blueeyespark.schoolequipment.research.ResearchCosmetics;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Server-confirmed earned title preference. No item rewards or power bonuses. */
public final class ResearchTrophiesScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;
   private final UUID bookId;
   private UUID requestId;
   private ResearchTrophiesSnapshotPacket snapshot;
   private int offset,pending;private UUID painted;
   private Button previous,next,refreshButton,clearTitle,mode;
   private boolean coverMode,paintedCoverMode;
   private final List<Button> titleButtons=new ArrayList<>();
   private String status="Requesting your world-owned contract evidence...";
   public ResearchTrophiesScreen(Screen parent,UUID bookId){super(Component.literal("Research Trophy Cabinet"));this.parent=parent;this.bookId=Objects.requireNonNull(bookId);}
   public void apply(ResearchTrophiesSnapshotPacket packet){
      if(!packet.matches(bookId,requestId))return;
      requestId=null;pending=0;snapshot=packet;offset=0;BookCoverTheme.confirmed(packet.selectedCover());BookAdornmentTheme.confirmed(packet.selectedBookmark(),packet.display());
      long earned=packet.trophies().stream().filter(ResearchTrophies.Trophy::earned).count();
      status=earned+" / 6 earned | Title: "+(packet.selectedBadge()==null?"none":packet.selectedBadge().title())+" | Cover: "+(packet.selectedCover()==null?"default":packet.selectedCover().title())+" | cosmetic only";
      if(!packet.notice().isEmpty())status+=" | "+packet.notice();
   }
   private void refresh(){
      send(ResearchCosmetics.Action.REQUEST,null);
   }
   private void send(ResearchCosmetics.Action action,ResearchTrophies.Badge badge){
      if(pending>0)return;if(action!=ResearchCosmetics.Action.REQUEST&&(snapshot==null||!snapshot.requestId().equals(painted)||coverMode!=paintedCoverMode))return;requestId=UUID.randomUUID();pending=60;snapshot=null;painted=null;
      status="Waiting for your server-owned research records...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestResearchTrophiesPacket(bookId,requestId,action,badge));
   }
   @Override protected void initPage(){
      beginBook();painted=null;bookButton("RETURN",17,255,76,this::onClose);
      mode=bookTab("TITLES / COVERS",17,45,168,()->coverMode,()->{coverMode=!coverMode;painted=null;});
      clearTitle=bookButton("CLEAR TITLE",17,80,168,()->send(paintedCoverMode?ResearchCosmetics.Action.CLEAR_COVER:ResearchCosmetics.Action.CLEAR,null));
      bookButton("SHOWCASE",17,105,168,()->{requestId=null;pending=0;snapshot=null;painted=null;minecraft.setScreen(new GrimoireShowcaseScreen(this,bookId));});
      refreshButton=bookButton("REFRESH EVIDENCE",17,231,168,this::refresh);previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      titleButtons.clear();for(var badge:ResearchTrophies.Badge.values())titleButtons.add(bookButton("USE TITLE",303,83,76,()->send(paintedCoverMode?ResearchCosmetics.Action.SELECT_COVER:ResearchCosmetics.Action.SELECT,badge)));
      offset=Math.min(offset,lastPage());if(snapshot==null&&requestId==null&&pending==0)refresh();
   }
   private int lastPage(){return (ResearchTrophies.MAX_TROPHIES-1)/4*4;}
   private void turn(int delta){offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+delta,ResearchTrophies.MAX_TROPHIES,4)*4;painted=null;}
   @Override public void tick(){if(pending>0 && --pending==0){requestId=null;status="No response. REFRESH to retry; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void details(ResearchTrophies.Trophy trophy){minecraft.setScreen(new GrimoireReadingScreen(this,trophy.badge().title(),(trophy.earned()?"EARNED":"LOCKED")+" | "+trophy.badge().title()+"\n\nREQUIREMENT\n"+trophy.badge().requirement()+"\n\nEVIDENCE\n"+(trophy.earned()?trophy.evidence():"No retained completion proof yet.")+"\n\nEarned through completed, accepted research contracts in this world. Claiming a reward is not required; payment alone is not proof.\n\nReturn to use this earned title or cover. SHOWCASE sets bookmark accents and three distinct display seals. No item or power is granted."));}
   @Override public boolean clickPage(double mx,double my,int button){if(button==0&&snapshot!=null&&pending==0&&mx>=bookX+211&&mx<bookX+379){for(int i=offset;i<Math.min(snapshot.trophies().size(),offset+4);i++){int y=bookY+66+(i-offset)*42;if(my>=y&&my<y+16){details(snapshot.trophies().get(i));return true;}}}return super.clickPage(mx,my,button);}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(ResearchTrophies.MAX_TROPHIES,4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Research Trophies",coverMode?"Earned covers":"Earned titles");mode.setMessage(Component.literal(coverMode?"VIEW: COVERS":"VIEW: TITLES"));clearTitle.setMessage(Component.literal(coverMode?"CLEAR COVER":"CLEAR TITLE"));
      mode.active=pending==0;refreshButton.active=pending==0;clearTitle.active=pending==0&&snapshot!=null&&(coverMode?snapshot.selectedCover():snapshot.selectedBadge())!=null;
      String selection=snapshot==null?"Awaiting server evidence.":"Title: "+(snapshot.selectedBadge()==null?"none":snapshot.selectedBadge().title())+"\nCover: "+(snapshot.selectedCover()==null?"default":snapshot.selectedCover().title());
      copy(g,"Earned through completed research. Select a name for its complete requirements and retained proof. Cosmetic choices grant no power.",17,145,66,0xFF71533A);
      GrimoirePageStyle.status(g,font,selection,bookX+17,bookY+215,168,0xFF743568);for(var b:titleButtons)b.visible=false;
      var trophies=snapshot==null?ResearchTrophies.observe(List.of()):snapshot.trophies();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,trophies.size(),4)*4;
      for(int i=offset;i<Math.min(trophies.size(),offset+4);i++){var trophy=trophies.get(i);int ry=bookY+66+(i-offset)*42;boolean earned=snapshot!=null&&trophy.earned(),selected=snapshot!=null&&(coverMode?snapshot.selectedCover():snapshot.selectedBadge())==trophy.badge();
         g.drawString(font,GrimoirePageStyle.ellipsis(font,trophy.badge().title(),168),bookX+211,ry+3,0xFF3B2118,false);g.drawString(font,snapshot==null?"Awaiting":earned?"EARNED":"LOCKED",bookX+211,ry+21,earned?0xFF47733A:0xFF743568,false);g.fill(bookX+211,ry+39,bookX+379,ry+40,0x55CAB585);
         var b=titleButtons.get(trophy.badge().ordinal());b.visible=true;b.setX(bookX+303);b.setY(ry+17);b.active=pending==0&&earned&&!selected;b.setMessage(Component.literal(selected?"SELECTED":coverMode?"USE COVER":"USE TITLE"));
         if(visualHover(bookX+211,ry,168,16))deferVisualTooltip(font.split(Component.literal(trophy.badge().title()+"\n"+trophy.badge().requirement()+"\n"+(snapshot==null?"Awaiting server evidence":earned?trophy.evidence():"No retained completion proof.")+"\nClick the name for full details."),210));
      }
      paintedCoverMode=coverMode;painted=snapshot==null?null:snapshot.requestId();previous.active=offset>0;next.active=offset+4<trophies.size();pageNumber(g,offset/4,trophies.size(),4);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+211,168,15))deferVisualTooltip(font.split(Component.literal(selection),210));if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
