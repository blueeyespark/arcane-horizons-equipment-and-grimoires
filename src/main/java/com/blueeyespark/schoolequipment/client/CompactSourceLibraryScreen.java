package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.*;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Two real leaves: searchable proven sources and every inscription they taught. */
public final class CompactSourceLibraryScreen extends CompactBookScreen {
   private final MasterGrimoireScreen owner;private final Screen parent;private final UUID book;
   private ResourceLocation school,selected;private int sourcePage,spellPage,revision=-1;private String query="";private boolean rebuild;
   private EditBox search;private List<SourceLibraryCatalog.Source> sources=List.of();
   private Button sourcePrevious,sourceNext,spellPrevious,spellNext,schoolPrevious,schoolNext;
   public CompactSourceLibraryScreen(MasterGrimoireScreen owner,Screen parent,UUID book,ResourceLocation school,ResourceLocation selected){super(Component.literal("Source Library"));this.owner=owner;this.parent=parent;this.book=book;this.school=school;this.selected=selected;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   private List<ResourceLocation> schools(){return new ArrayList<>(GrimoireData.schools(owner.indexBookStack()));}
   private SourceLibraryCatalog.Source selectedSource(){return sources.stream().filter(row->row.item().equals(selected)).findFirst().orElse(null);}
   private List<ResourceLocation> spells(){var source=selectedSource();return source==null?List.of():source.spells().stream().sorted(Comparator.comparing(owner::indexSpellName,String.CASE_INSENSITIVE_ORDER).thenComparing(ResourceLocation::toString)).toList();}
   private void chooseSchool(int delta){var list=schools();if(list.isEmpty())return;int index=Math.max(0,list.indexOf(school));school=list.get(Math.floorMod(index+delta,list.size()));selected=null;sourcePage=0;spellPage=0;rebuildWidgets();}
   private void turnSource(int delta){int next=CompactLeafLayout.page(sourcePage+delta,sources.size(),4);if(next!=sourcePage){sourcePage=next;rebuildWidgets();}}
   private void turnSpells(int delta){int next=CompactLeafLayout.page(spellPage+delta,spells().size(),4);if(next!=spellPage){spellPage=next;rebuildWidgets();}}
   @Override protected void initPage(){
      boolean focused=search!=null&&search.isFocused();int cursor=search==null?query.length():search.getCursorPosition();beginBook();var stack=owner.indexBookStack();revision=GrimoireData.revision(stack);var pages=schools();if(!pages.contains(school))school=pages.isEmpty()?null:pages.get(0);
      sources=SourceLibraryCatalog.rows(stack,school).stream().filter(row->query.isBlank()||(SourcePresentation.name(row.item())+" "+row.item()).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))).toList();
      if(selected==null||sources.stream().noneMatch(row->row.item().equals(selected))){selected=sources.isEmpty()?null:sources.get(0).item();spellPage=0;}
      sourcePage=CompactLeafLayout.page(sourcePage,sources.size(),4);spellPage=CompactLeafLayout.page(spellPage,spells().size(),4);
      schoolPrevious=bookButton("<",17,45,22,()->chooseSchool(-1));schoolNext=bookButton(">",163,45,22,()->chooseSchool(1));
      search=new GrimoireEditBox(font,bookX+23,bookY+80,156,16,Component.literal("Search proven sources"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setHint(Component.literal("Search proven sources..."));search.setMaxLength(96);search.setValue(query);search.setResponder(value->{query=value;sourcePage=0;spellPage=0;rebuild=true;});addRenderableWidget(search);
      if(focused){setFocused(search);search.setFocused(true);search.setCursorPosition(Math.min(cursor,query.length()));}
      for(int i=sourcePage*4;i<CompactLeafLayout.end(sourcePage,sources.size(),4);i++){
         var row=sources.get(i);var box=CompactCoreSections.sourceRow(i-sourcePage*4);
         addRenderableWidget(new Button(Button.builder(Component.literal(SourcePresentation.name(row.item())),b->{selected=row.item();spellPage=0;rebuildWidgets();}).bounds(bookX+box.x(),bookY+box.y(),box.width(),box.height())){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){int x=getX(),y=getY();boolean active=row.item().equals(selected);if(active||isHoveredOrFocused())g.fill(x,y,x+168,y+26,active?0x33743568:0x33B99155);GrimoirePageStyle.itemIcon(g,row.item(),x+2,y+5);g.drawString(font,GrimoirePageStyle.ellipsis(font,SourcePresentation.name(row.item()),139),x+24,y+3,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,row.item().getNamespace()+" | "+row.spells().size(),139),x+24,y+15,0xFF71533A,false);g.fill(x+24,y+25,x+168,y+26,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(SourcePresentation.name(row.item())+"\n"+row.item()+"\n"+row.spells().size()+" taught inscriptions. Base-item provenance; original container NBT is not retained."),210));}
         });
      }
      var taught=spells();for(int i=spellPage*4;i<CompactLeafLayout.end(spellPage,taught.size(),4);i++){
         var spell=taught.get(i);var box=CompactLeafLayout.catalogRow(i-spellPage*4);
         addRenderableWidget(new Button(Button.builder(Component.literal(owner.indexSpellName(spell)),b->owner.openArchiveSpellFromIndex(school,spell,this)).bounds(bookX+box.x(),bookY+box.y(),box.width(),box.height())){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){int x=getX(),y=getY();if(isHoveredOrFocused())g.fill(x,y,x+168,y+36,0x33B99155);owner.indexSpellIcon(g,spell,x+2,y+10,16);GrimoirePageStyle.wrapped(g,font,owner.indexSpellName(spell),x+24,y+5,141,25,0xFF3B2118);g.fill(x+24,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(owner.indexSpellName(spell)+"\n"+spell+"\nOpen this exact inscription in Archive"),210));}
         });
      }
      bookButton("CONTENTS",17,231,168,this::onClose);
      sourcePrevious=bookButton("<",17,255,22,()->turnSource(-1));sourceNext=bookButton(">",163,255,22,()->turnSource(1));
      spellPrevious=bookButton("<",211,255,22,()->turnSpells(-1));spellNext=bookButton(">",357,255,22,()->turnSpells(1));
   }
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(rebuild||GrimoireData.revision(owner.indexBookStack())!=revision){rebuild=false;rebuildWidgets();}}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turnSpells,spellPage,CompactLeafLayout.pages(spells().size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||my<bookY+100||my>=bookY+230)return false;if(mx>=bookX+17&&mx<bookX+185){turnSource(delta<0?1:-1);return true;}if(mx>=bookX+211&&mx<bookX+379){turnSpells(delta<0?1:-1);return true;}return false;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Source Library","Taught inscriptions");var type=school==null?null:SchoolRegistry.getSchool(school);String label=type==null?school==null?"No schools":school.getPath():type.getDisplayName().getString();GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,label,112),bookX+101,bookY+50,0xFF743568);GrimoirePageStyle.panel(g,bookX+17,bookY+74,168,27);
      copy(g,selected==null?"Select a proven source":SourcePresentation.name(selected),211,45,11,0xFF743568);
      if(sources.isEmpty())copy(g,query.isBlank()?"No source provenance for this school yet. Absorb a supported source through the Codex.":"No matching sources. Clear search to show all proven sources.",17,115,99,0xFF71533A);
      var taught=spells();if(taught.isEmpty())copy(g,"A selected source's recorded inscriptions appear here. Compatible items alone do not create provenance.",211,79,110,0xFF71533A);
      copy(g,taught.size()+" taught inscription"+(taught.size()==1?"":"s"),211,237,11,0xFF47733A);
      schoolPrevious.active=schools().size()>1;schoolNext.active=schoolPrevious.active;sourcePrevious.active=sourcePage>0;sourceNext.active=(sourcePage+1)*4<sources.size();spellPrevious.active=spellPage>0;spellNext.active=(spellPage+1)*4<taught.size();
      GrimoirePageStyle.centered(g,font,(sourcePage+1)+" / "+CompactLeafLayout.pages(sources.size(),4),bookX+101,bookY+261,0xFF71533A);pageNumber(g,spellPage,taught.size(),4);super.renderPage(g,mx,my,tick);
   }
}
