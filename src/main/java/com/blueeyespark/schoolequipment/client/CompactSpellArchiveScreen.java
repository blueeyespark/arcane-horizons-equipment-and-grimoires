package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.*;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Index archive catalogue shares the native Archive for upgrades, casting and refunds. */
public final class CompactSpellArchiveScreen extends CompactBookScreen {
   private final MasterGrimoireScreen owner;private final Screen parent;private final UUID book;
   private ResourceLocation school,selected;private int page,revision=-1;private List<GrimoireCatalog.Entry> rows=List.of();private Button previous,next,schoolPrevious,schoolNext,open,details;
   public CompactSpellArchiveScreen(MasterGrimoireScreen owner,Screen parent,UUID book,ResourceLocation school){super(Component.literal("Spell Archive"));this.owner=owner;this.parent=parent;this.book=book;this.school=school;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private List<ResourceLocation> schools(){return new ArrayList<>(GrimoireData.schools(owner.indexBookStack()));}
   private boolean discovered(ResourceLocation id){return GrimoireData.isDiscovered(owner.indexBookStack(),school,id);}
   private String title(ResourceLocation id){return discovered(id)?owner.indexSpellName(id):"Unknown inscription";}
   private void school(int delta){var all=schools();if(all.isEmpty())return;school=all.get(Math.floorMod(Math.max(0,all.indexOf(school))+delta,all.size()));selected=null;page=0;rebuildWidgets();}
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,rows.size(),4);rebuildWidgets();}
   @Override protected void initPage(){
      beginBook();var stack=owner.indexBookStack();revision=GrimoireData.revision(stack);var all=schools();if(!all.contains(school))school=all.isEmpty()?null:all.get(0);
      rows=school==null?List.of():GrimoireCatalog.entries(stack,school).stream().sorted(Comparator.comparing((GrimoireCatalog.Entry e)->!e.learned()).thenComparing(e->!discovered(e.id())).thenComparing(e->discovered(e.id())?owner.indexSpellName(e.id()):e.id().toString(),String.CASE_INSENSITIVE_ORDER)).toList();page=CompactLeafLayout.page(page,rows.size(),4);
      if(selected==null||rows.stream().noneMatch(row->row.id().equals(selected)))selected=rows.isEmpty()?null:rows.get(0).id();
      schoolPrevious=bookButton("<",17,45,22,()->school(-1));schoolNext=bookButton(">",163,45,22,()->school(1));
      details=bookButton("FULL RECORD",17,180,168,()->{if(selected!=null)minecraft.setScreen(new GrimoireReadingScreen(this,title(selected),owner.indexArchiveReport(school,selected)));});
      open=bookButton("OPEN IN ARCHIVE",17,205,168,()->{if(selected!=null)owner.openArchiveSpellFromIndex(school,selected,this);});bookButton("CONTENTS",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=page*4;i<CompactLeafLayout.end(page,rows.size(),4);i++){var row=rows.get(i);var box=CompactLeafLayout.catalogRow(i-page*4);addRenderableWidget(new Button(Button.builder(Component.literal(title(row.id())),b->selected=row.id()).bounds(bookX+box.x(),bookY+box.y(),168,36)){
         @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){int x=getX(),y=getY();boolean active=row.id().equals(selected);if(active||isHoveredOrFocused())g.fill(x,y,x+168,y+36,active?0x33743568:0x33B99155);if(discovered(row.id()))owner.indexSpellIcon(g,row.id(),x+2,y+9,16);else g.drawString(font,"?",x+6,y+12,0xFF71533A,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,title(row.id()),142),x+24,y+4,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,row.learned()?"Stored tier "+row.level():discovered(row.id())?"Not yet inscribed":"Undiscovered",142),x+24,y+18,0xFF743568,false);g.fill(x+24,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(title(row.id())+"\nSelect to inspect this inscription."),210));}
      });}
   }
   @Override public void tick(){super.tick();if(revision!=GrimoireData.revision(owner.indexBookStack()))rebuildWidgets();}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,CompactLeafLayout.pages(rows.size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+45||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Spell Archive","Inscription catalogue");var type=school==null?null:SchoolRegistry.getSchool(school);GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,type==null?"No school":type.getDisplayName().getString(),112),bookX+101,bookY+50,0xFF743568);
      copy(g,selected==null?"No selected inscription":title(selected),17,80,33,0xFF743568);if(selected!=null){int casts=GrimoireData.castCount(owner.indexBookStack(),school,selected);copy(g,"Mastery "+GrimoireData.masteryRank(casts)+" | "+casts+" casts. Read provenance and provider rules in FULL RECORD.",17,125,44,0xFF71533A);}copy(g,"Archive provides inscription upgrades, loadout controls and refunds.",17,231,22,0xFF71533A);
      copy(g,rows.size()+" inscriptions",211,45,11,0xFF743568);if(rows.isEmpty())copy(g,"Absorb a compatible source to begin this school archive.",211,79,99,0xFF71533A);details.active=selected!=null;open.active=selected!=null;schoolPrevious.active=schools().size()>1;schoolNext.active=schoolPrevious.active;previous.active=page>0;next.active=(page+1)*4<rows.size();pageNumber(g,page,rows.size(),4);super.renderPage(g,mx,my,tick);
   }
}
