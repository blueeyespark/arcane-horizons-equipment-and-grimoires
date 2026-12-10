package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.research.CompactLeafLayout;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/** Whole-page school milestones; native progression remains authoritative. */
public final class CompactAdvancementScreen extends CompactBookScreen {
   private final MasterGrimoireScreen owner;private final Screen parent;private final UUID book;
   private ResourceLocation school;private int page,revision=-1;private List<FormattedCharSequence> lines=List.of();
   private Button previous,next,schoolPrevious,schoolNext;
   public CompactAdvancementScreen(MasterGrimoireScreen owner,Screen parent,UUID book,ResourceLocation school){super(Component.literal("Advancement"));this.owner=owner;this.parent=parent;this.book=book;this.school=school;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   private List<ResourceLocation> schools(){return new ArrayList<>(GrimoireData.schools(owner.indexBookStack()));}
   private void choose(int delta){var pages=schools();if(pages.isEmpty())return;school=pages.get(Math.floorMod(Math.max(0,pages.indexOf(school))+delta,pages.size()));page=0;rebuildWidgets();}
   @Override protected void initPage(){
      beginBook();revision=GrimoireData.revision(owner.indexBookStack());var pages=schools();if(!pages.contains(school))school=pages.isEmpty()?null:pages.get(0);
      lines=font.split(Component.literal(owner.indexAdvancementText(school)),168);page=CompactLeafLayout.page(page,lines.size(),18);
      schoolPrevious=bookButton("<",17,45,22,()->choose(-1));schoolNext=bookButton(">",163,45,22,()->choose(1));
      bookButton("CONTENTS",17,231,168,this::onClose);bookButton("ARCHIVE",17,205,168,()->{if(school!=null)owner.openSchoolFromIndex(school);});
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
   }
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,lines.size(),18);}
   @Override public void tick(){super.tick();if(GrimoireData.revision(owner.indexBookStack())!=revision)rebuildWidgets();}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Advancement","Milestones & evidence");var type=school==null?null:SchoolRegistry.getSchool(school);String label=type==null?school==null?"No schools":school.getPath():type.getDisplayName().getString();GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,label,112),bookX+101,bookY+50,0xFF743568);
      copy(g,"Follow your school's recorded practice, archive progress and mastery milestones on the facing page.\n\nChoose another school to compare its path. Native research requirements still apply.",17,80,118,0xFF71533A);
      int start=page*18,end=Math.min(lines.size(),start+18);for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      schoolPrevious.active=schools().size()>1;schoolNext.active=schoolPrevious.active;previous.active=page>0;next.active=end<lines.size();pageNumber(g,page,lines.size(),18);super.renderPage(g,mx,my,tick);
   }
}
