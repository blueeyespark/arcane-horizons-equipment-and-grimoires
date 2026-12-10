package com.blueeyespark.schoolequipment.client;

import java.util.*;
import com.blueeyespark.schoolequipment.research.ChapterDirectoryLayout;
import com.blueeyespark.schoolequipment.research.CompactLeafLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Compact chapter leaves; destinations retain all native records and actions. */
public final class ResearchToolsScreen extends CompactBookScreen {
   private final Screen parent;private final UUID bookId;private int page,chapter,selected;
   private final int[] chapterPages=new int[3];
   private EditBox search;private String query="";private boolean rebuildSearch;
   private record Entry(String title,String description,Item icon,Runnable open){}
   private Button previous,next;private List<Entry> entries=List.of();
   private final List<Button> cards=new ArrayList<>();
   public ResearchToolsScreen(Screen parent,UUID bookId){super(Component.literal("Grimoire Chapters"));this.parent=parent;this.bookId=bookId;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return bookId;}
   private List<Entry> chapterEntries(int section){return switch(section){
      case 0->List.of(
         new Entry("Observed Bestiary","Study creatures and review recorded traits.",Items.SPYGLASS,()->minecraft.setScreen(new ObservedBestiaryScreen(this,bookId))),
         new Entry("Arcane Case Files","Follow investigations through research evidence.",Items.WRITABLE_BOOK,()->minecraft.setScreen(new ArcaneCaseFilesScreen(this,bookId))),
         new Entry("Rumors & Leads","Read discovered clues and pin an objective.",Items.COMPASS,()->minecraft.setScreen(new ResearchLeadsScreen(this,bookId))),
         new Entry("My Research Places","Name and retain locations you have visited.",Items.FILLED_MAP,()->minecraft.setScreen(new PersonalPlacesScreen(this,bookId))));
      case 1->List.of(
         new Entry("Expedition Journey","Investigate, verify your kit, resolve fieldwork and file a report.",Items.COMPASS,()->minecraft.setScreen(new ExpeditionJourneyScreen(this,bookId))),
         new Entry("Research Contracts","Accept objectives, review progress and claim rewards.",Items.PAPER,()->{if(parent instanceof ResearchContractsScreen)minecraft.setScreen(parent);else minecraft.setScreen(new ResearchContractsScreen(this,bookId));}),
         new Entry("Practical Trials","Enroll in challenges with verified spell outcomes.",Items.IRON_SWORD,()->minecraft.setScreen(new PracticalTrialsScreen(this,bookId))),
         new Entry("Training Chamber","Start a practice target and measure spell hits.",Items.TARGET,()->minecraft.setScreen(new TrainingChamberScreen(this,bookId))),
         new Entry("Cooperative Research","Invite a partner and contribute your evidence.",Items.CHAIN,()->minecraft.setScreen(new CooperativeContractsScreen(this,bookId))),
         new Entry("Mentorship","Begin a consented lesson with a nearby player.",Items.EXPERIENCE_BOTTLE,()->minecraft.setScreen(new MentorshipScreen(this,bookId))));
      default->List.of(
         new Entry("Arcane Storage","Unlock your personal vault and native crafting workspace.",Items.ENDER_CHEST,()->minecraft.setScreen(new BookStorageScreen(this,bookId))),
         new Entry("Spell Notebook","Retain casting sequences and add your notes.",Items.BOOK,()->minecraft.setScreen(new SpellNotebookScreen(this,bookId))),
         new Entry("Shared Library","Read, keep and share saved observations.",Items.BOOKSHELF,()->minecraft.setScreen(new SharedLibraryScreen(this,bookId))),
         new Entry("Relic Appraisal","Inspect owned equipment, upgrades and provenance.",Items.AMETHYST_SHARD,()->minecraft.setScreen(new OwnedAppraisalScreen(this,bookId))),
         new Entry("Artifact Restoration","Preview repairs to supported Arcane Horizons gear.",Items.ANVIL,()->minecraft.setScreen(new ArtifactRestorationScreen(this,bookId))),
         new Entry("Grimoire Showcase","Choose an earned bookmark ribbon and three in-book display seals.",Items.ITEM_FRAME,()->minecraft.setScreen(new GrimoireShowcaseScreen(this,bookId))),
         new Entry("Trophies & Titles","Review earned distinctions and choose a title.",Items.GOLDEN_HELMET,()->minecraft.setScreen(new ResearchTrophiesScreen(this,bookId))));
   };}
   private List<Entry> matchingEntries(){
      if(query.isBlank())return chapterEntries(chapter);
      var matches=new ArrayList<Entry>();
      for(int section=0;section<3;section++)for(var entry:chapterEntries(section))
         if(ChapterDirectoryLayout.matches(entry.title(),entry.description(),query))matches.add(entry);
      return List.copyOf(matches);
   }
   private void turn(int delta){int value=CompactLeafLayout.page(page+delta,entries.size(),4);if(value!=page){page=value;selected=page*4;rebuildWidgets();}}
   @Override protected void initPage(){
      boolean focus=search!=null&&search.isFocused();int cursor=search==null?query.length():search.getCursorPosition();beginBook();cards.clear();
      String[] labels={"DISCOVERY","PRACTICE","COLLECTIONS"};
      for(int i=0;i<3;i++){int section=i;bookTab(labels[i],17,45+i*25,168,()->query.isBlank()&&chapter==section,()->{if(query.isBlank())chapterPages[chapter]=page;chapter=section;query="";page=chapterPages[chapter];selected=page*4;rebuildWidgets();});}
      search=new GrimoireEditBox(font,bookX+23,bookY+130,156,16,Component.literal("Search every chapter"));
      search.setBordered(false);search.setTextColor(0xFF3B2118);search.setHint(Component.literal("Search all chapters..."));search.setMaxLength(96);search.setValue(query);
      search.setResponder(value->{if(query.isBlank())chapterPages[chapter]=page;query=value;page=value.isBlank()?chapterPages[chapter]:0;selected=page*4;rebuildSearch=true;});addRenderableWidget(search);
      if(focus){setFocused(search);search.setFocused(true);search.setCursorPosition(Math.min(cursor,query.length()));}
      entries=matchingEntries();page=CompactLeafLayout.page(page,entries.size(),4);selected=Math.max(page*4,Math.min(selected,Math.max(0,entries.size()-1)));
      for(int i=page*4;i<CompactLeafLayout.end(page,entries.size(),4);i++){
         var entry=entries.get(i);var box=CompactLeafLayout.catalogRow(i-page*4);
         cards.add(addRenderableWidget(new Button(Button.builder(Component.literal(entry.title()+". "+entry.description()),b->entry.open().run()).bounds(bookX+box.x(),bookY+box.y(),box.width(),box.height())){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){
               boolean hot=isHoveredOrFocused();if(hot)g.fill(getX(),getY(),getX()+width,getY()+height,0x33B99155);
               g.renderItem(new ItemStack(entry.icon()),getX()+2,getY()+9);
               GrimoirePageStyle.wrapped(g,font,entry.title(),getX()+24,getY()+5,width-27,25,hot?0xFF743568:0xFF3B2118);
               g.fill(getX()+24,getY()+height-1,getX()+width,getY()+height,0x55CAB585);
            }
         }));
      }
      bookButton("SYSTEM GUIDE",17,231,168,()->minecraft.setScreen(new GrimoireReadingScreen(this,"Your Grimoire tools",com.blueeyespark.schoolequipment.research.GrimoireSystemGuide.text())));
      bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
   }
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(rebuildSearch){rebuildSearch=false;rebuildWidgets();}}
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(key==70&&hasControlDown()&&search!=null){setFocused(search);search.setFocused(true);return true;}
      if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,CompactLeafLayout.pages(entries.size(),4)))return true;
      return super.keyPressed(key,scan,modifiers);
   }
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void onClose(){if(parent instanceof MasterGrimoireScreen book)book.resumeAfterShopService();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Chapters",query.isBlank()?new String[]{"Discovery","Practice","Collections"}[chapter]:"Search results");
      for(int i=0;i<cards.size();i++)if(cards.get(i).isFocused()||cards.get(i).isMouseOver(mx,my))selected=page*4+i;
      GrimoirePageStyle.panel(g,bookX+17,bookY+124,168,27);
      rule(g,17,161);copy(g,"Read this chapter",17,170,11,0xFF743568);
      if(!entries.isEmpty()){var entry=entries.get(selected);copy(g,entry.description(),17,187,39,0xFF71533A);}
      else copy(g,"No matching entries. Clear search or try a shorter name.",17,187,39,0xFF71533A);
      copy(g,entries.size()+" entries",211,45,11,0xFF743568);
      if(entries.isEmpty())copy(g,"No matching chapters. Search includes every section.",211,75,77,0xFF71533A);
      previous.active=page>0;next.active=page+1<CompactLeafLayout.pages(entries.size(),4);pageNumber(g,page,entries.size(),4);
      super.renderPage(g,mx,my,tick);
      for(int i=0;i<cards.size();i++)if(cards.get(i).isMouseOver(mx,my)){var entry=entries.get(page*4+i);deferVisualTooltip(font.split(Component.literal(entry.title()+"\n"+entry.description()),210));break;}
   }
}
