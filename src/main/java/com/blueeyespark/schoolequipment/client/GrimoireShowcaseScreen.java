package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Earned bookmark ribbon and three in-book display seals, never item or power rewards. */
public final class GrimoireShowcaseScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return book;}

   private final Screen parent;private final UUID book;private UUID request,painted;private ResearchTrophiesSnapshotPacket snapshot;private int pending,cooldown,mode,paintedMode,offset;
   private Button clear,refresh,previous,next;private final List<Button> badges=new ArrayList<>();private String status="Reading your earned cosmetic evidence...";
   public GrimoireShowcaseScreen(Screen parent,UUID book){super(Component.literal("Grimoire Showcase"));this.parent=parent;this.book=book;}
   public void apply(ResearchTrophiesSnapshotPacket reply){if(pending<=0||!reply.matches(book,request))return;pending=0;request=null;painted=null;snapshot=reply;status=reply.notice().isEmpty()?"Choose an earned ribbon or display seal. Presentation only; no item or power is granted.":reply.notice();BookCoverTheme.confirmed(reply.selectedCover());BookAdornmentTheme.confirmed(reply.selectedBookmark(),reply.display());}
   private ResearchTrophies.Badge selected(int role){return snapshot==null?null:role==0?snapshot.selectedBookmark():snapshot.display().stream().filter(d->d.slot()==role-1).map(ResearchCosmetics.Display::badge).findFirst().orElse(null);}
   private ResearchCosmetics.Action action(boolean clearing){return switch(mode){case 0->clearing?ResearchCosmetics.Action.CLEAR_BOOKMARK:ResearchCosmetics.Action.SELECT_BOOKMARK;case 1->clearing?ResearchCosmetics.Action.CLEAR_DISPLAY_1:ResearchCosmetics.Action.SELECT_DISPLAY_1;case 2->clearing?ResearchCosmetics.Action.CLEAR_DISPLAY_2:ResearchCosmetics.Action.SELECT_DISPLAY_2;default->clearing?ResearchCosmetics.Action.CLEAR_DISPLAY_3:ResearchCosmetics.Action.SELECT_DISPLAY_3;};}
   private void send(ResearchCosmetics.Action action,ResearchTrophies.Badge badge){if(pending>0||cooldown>0)return;if(action!=ResearchCosmetics.Action.REQUEST&&(snapshot==null||!snapshot.requestId().equals(painted)||mode!=paintedMode))return;request=UUID.randomUUID();pending=60;cooldown=4;painted=null;snapshot=null;status="Waiting for server-confirmed cosmetics...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestResearchTrophiesPacket(book,request,action,badge));}
   @Override protected void initPage(){
      beginBook();painted=null;badges.clear();bookButton("RETURN",17,255,76,this::onClose);
      for(int i=0;i<4;i++){int at=i;bookTab(i==0?"BOOKMARK RIBBON":"DISPLAY SEAL "+i,17,45+i*25,168,()->mode==at,()->{mode=at;painted=null;});}
      clear=bookButton("CLEAR",17,205,168,()->send(action(true),null));refresh=bookButton("REFRESH COSMETICS",17,231,168,()->send(ResearchCosmetics.Action.REQUEST,null));
      for(int i=0;i<4;i++){int row=i;var box=CompactLeafLayout.catalogRow(i);
         badges.add(addRenderableWidget(new Button(Button.builder(Component.literal("Earned badge"),b->{int at=offset+row;if(snapshot==null||at>=snapshot.trophies().size())return;send(action(false),snapshot.trophies().get(at).badge());}).bounds(bookX+box.x(),bookY+box.y(),168,36)){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){int at=offset+row;if(at>=ResearchTrophies.MAX_TROPHIES)return;var badge=ResearchTrophies.Badge.values()[at];var proof=snapshot==null?null:snapshot.trophies().get(at);boolean chosen=selected(mode)==badge,elsewhere=snapshot!=null&&mode>0&&snapshot.display().stream().anyMatch(d->d.slot()!=mode-1&&d.badge()==badge);int x=getX(),y=getY();if(chosen||isHoveredOrFocused())g.fill(x,y,x+168,y+36,chosen?0x33743568:0x33B99155);g.renderItem(new ItemStack(BookAdornmentTheme.icon(badge)),x+2,y+9);g.drawString(font,GrimoirePageStyle.ellipsis(font,badge.title(),140),x+24,y+4,0xFF3B2118,false);g.drawString(font,proof==null?"Awaiting":chosen?"SELECTED":elsewhere?"DISPLAYED":proof.earned()?"USE BADGE":"LOCKED",x+24,y+20,0xFF743568,false);g.fill(x+24,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(badge.title()+"\n"+badge.requirement()+"\n"+(proof==null?"Awaiting server evidence":proof.earned()?proof.evidence():"No retained completion proof.")+(elsewhere?"\nClear the other display slot before moving this seal.":"")),210));}
         }));
      }
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));if(snapshot==null&&pending==0&&cooldown==0)send(ResearchCosmetics.Action.REQUEST,null);
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/4+delta,ResearchTrophies.MAX_TROPHIES,4)*4;painted=null;}
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;if(pending>0&&--pending==0){request=null;painted=null;snapshot=null;status="No response. REFRESH before selecting cosmetics; late replies are ignored.";}}
   @Override public void onClose(){request=null;pending=0;snapshot=null;painted=null;if(parent instanceof MasterGrimoireScreen master)master.resumeAfterShopService();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/4,CompactLeafLayout.pages(ResearchTrophies.MAX_TROPHIES,4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Grimoire Showcase","Earned badges");boolean ready=pending==0&&snapshot!=null;var current=selected(mode);String label=mode==0?"Page-edge ribbon":"Index display seal "+mode;
      copy(g,label,211,45,11,0xFF743568);g.renderItem(new ItemStack(current==null?Items.ITEM_FRAME:BookAdornmentTheme.icon(current)),bookX+17,bookY+155);
      GrimoirePageStyle.wrapped(g,font,!ready?"Awaiting evidence":current==null?"No badge selected":current.title(),bookX+41,bookY+155,144,33,0xFF743568);
      for(int i=0;i<badges.size();i++){var b=badges.get(i);int at=offset+i;b.visible=at<ResearchTrophies.MAX_TROPHIES;if(!b.visible)continue;var badge=ResearchTrophies.Badge.values()[at];var proof=ready?snapshot.trophies().get(at):null;boolean elsewhere=ready&&mode>0&&snapshot.display().stream().anyMatch(d->d.slot()!=mode-1&&d.badge()==badge);b.active=ready&&cooldown==0&&proof.earned()&&selected(mode)!=badge&&!elsewhere;}
      painted=ready?snapshot.requestId():null;paintedMode=mode;clear.active=ready&&cooldown==0&&current!=null;clear.setMessage(Component.literal(mode==0?"CLEAR RIBBON":"CLEAR SEAL "+mode));refresh.active=pending==0&&cooldown==0;previous.active=offset>0;next.active=offset+4<ResearchTrophies.MAX_TROPHIES;pageNumber(g,offset/4,ResearchTrophies.MAX_TROPHIES,4);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+150,168,43))deferVisualTooltip(font.split(Component.literal(label+" | "+(current==null?"None":current.title())+"\nCosmetic only. No physical display block, item or power is granted."),210));
      if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
