package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.SpellPlanGuide;
import com.blueeyespark.schoolequipment.grimoire.SpellGuideLayout;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Navigation into evidence, not a shortcut around native research or checkout. */
public final class SpellPlanGuideScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId,planId;private final int revision,target;
   private UUID requestId;private SpellPlanGuide.Report report=SpellPlanGuide.unavailable("Loading current server evidence...");
   private EditBox search;private int page,pending;private boolean received;
   private String status="Read-only guidance; no plan, class or spell changes.";
   private List<net.minecraft.util.FormattedCharSequence> lines=List.of();private Button previous,next,refreshButton;
   public SpellPlanGuideScreen(Screen parent,UUID bookId,UUID planId,int revision,int target){super(Component.literal("Planned Spell Guide"));this.parent=parent;this.bookId=bookId;this.planId=planId;this.revision=revision;this.target=target;}
   public void apply(SpellPlanGuideSnapshotPacket packet){if(!packet.matches(bookId,requestId))return;requestId=null;pending=0;received=true;page=0;report=packet.report();status="Read-only server snapshot. Refresh after gear/book/rule changes; refresh the plan if its revision changed.";wrap();}
   private int rows(){return 18;}
   private void refresh(){if(pending>0)return;requestId=UUID.randomUUID();pending=60;page=0;report=SpellPlanGuide.unavailable("Waiting for current server evidence...");status="Requesting the exact planned spell and revision...";wrap();ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestSpellPlanGuidePacket(bookId,requestId,planId,revision,target));}
   private void wrap(){if(font==null)return;String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);List<net.minecraft.util.FormattedCharSequence> wrapped=new ArrayList<>();for(String line:report.lines())if(query.isEmpty()||line.toLowerCase(Locale.ROOT).contains(query)){wrapped.addAll(font.split(Component.literal(line),168));wrapped.add(net.minecraft.util.FormattedCharSequence.EMPTY);}if(wrapped.isEmpty())wrapped.addAll(font.split(Component.literal("No guide lines match this search."),168));lines=List.copyOf(wrapped);}
   @Override public void tick(){if(pending>0&&--pending==0){requestId=null;status="Response not received. REFRESH to retry; late replies are ignored.";}}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void turn(int delta){page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,lines.size(),18);}
   @Override protected void initPage(){
      String query=search==null?"":search.getValue();beginBook();
      search=addRenderableWidget(new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Filter report")));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Filter report..."));search.setValue(query);search.setResponder(value->{page=0;wrap();});
      bookButton("RETURN",17,255,76,this::onClose);refreshButton=bookButton("REFRESH REPORT",17,231,168,this::refresh);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));wrap();if(!received&&pending==0)refresh();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Planned Spell Guide","Confirmed report");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);copy(g,"Read the exact planned spell requirements, current research evidence and next-level guidance. Native rules remain authoritative.",17,95,99,0xFF71533A);GrimoirePageStyle.status(g,font,status,bookX+17,bookY+213,168,0xFF743568);
      page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,lines.size(),18);int start=page*18,end=Math.min(lines.size(),start+18);for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      previous.active=page>0;next.active=end<lines.size();refreshButton.active=pending==0;pageNumber(g,page,lines.size(),18);super.renderPage(g,mx,my,tick);
   }
}
