package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;

/** Archive-sized Index entrance. Page turns replace the visible range, never gameplay state. */
public final class CompactGrimoireIndexScreen extends GrimoireBookScreen {
   private final MasterGrimoireScreen parent;private final UUID bookId;
   private int left,top,contentsPage,schoolPage,selected;private boolean overview;
   private Button previous,next,open;private final List<Button> entries=new ArrayList<>();
   private static final Item[] ICONS={Items.WRITABLE_BOOK,Items.BOOKSHELF,Items.BLAZE_ROD,Items.CLOCK,Items.EMERALD,Items.ENCHANTED_BOOK,Items.EXPERIENCE_BOTTLE,Items.AMETHYST_SHARD,Items.COMPASS,Items.SPYGLASS,Items.WRITABLE_BOOK,Items.COMPASS,Items.FILLED_MAP,Items.COMPASS,Items.PAPER,Items.IRON_SWORD,Items.TARGET,Items.CHAIN,Items.EXPERIENCE_BOTTLE,Items.ENDER_CHEST,Items.BOOK,Items.BOOKSHELF,Items.AMETHYST_SHARD,Items.ANVIL,Items.ITEM_FRAME,Items.GOLDEN_HELMET,Items.MAP};
   private static final String[] DESCRIPTIONS={
      "Review your archive and practice. Turn the facing page to browse your schools of magic.",
      "Inspect the sources that taught your recorded inscriptions and follow them into the archive.",
      "Review equipped spells and manage saved casting profiles for the supplied wand.",
      "Read your verified spell casts, provenance and Insight ledger.",
      "Browse inscriptions, relic orders and the book's villager market using confirmed server prices.",
      "Inspect recorded spells and their stored levels, mastery and casting loadout.",
      "Follow school mastery milestones and plan the next stage of your progression.",
      "Review source volumes, upgrade orbs, addon coverage and compatibility decisions.",
      "Follow field sites, retained research evidence and recorded adversaries.",
      "Study creatures and review the traits and spell-hit evidence you have recorded.",
      "Assemble research clues and evidence into an investigation.",
      "Read earned leads and pin a research objective to follow.",
      "Name and revisit the locations you have personally recorded.",
      "Investigate sites, prepare a verified kit, resolve fieldwork and file a report.",
      "Accept optional research objectives and review progress before claiming rewards.",
      "Demonstrate meaningful spell outcomes through verified practical challenges.",
      "Create a practice target and review confirmed casts, hits, healing and sampled mana.",
      "Invite another mage to contribute distinct evidence toward shared research.",
      "Begin a consented practical lesson with another player.",
      "Open your personal storage and its workshop tabs. Locked services explain their requirements.",
      "Retain observed casting sequences and add your own notes.",
      "Share selected observations and review received notes without granting spells or mastery.",
      "Inspect owned equipment, installed upgrades, provenance and salvage quotes.",
      "Review materials and a server-confirmed restoration quote for supported artifacts.",
      "Choose earned bookmark accents and in-book trophy displays.",
      "Review earned distinctions and choose a title or cover accent.",
      "Plan spells, equipment, Curios and upgrades together before spending resources."};
   public CompactGrimoireIndexScreen(MasterGrimoireScreen parent,UUID bookId){super(Component.literal("Arcane Index"));this.parent=parent;this.bookId=bookId;}
   public CompactGrimoireIndexScreen schoolsPage(){overview=true;schoolPage=0;return this;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return bookId;}
   @Override protected BookViewport pageViewport(int width,int height){return BookViewport.codex(width,height);}
   private List<ResourceLocation> schools(){return new ArrayList<>(GrimoireData.schools(parent.indexBookStack()));}
   private int count(){return overview?schools().size():CompactIndexLayout.ENTRIES;}
   private int rows(){return overview?CompactIndexLayout.SCHOOL_ROWS:CompactIndexLayout.CONTENTS_ROWS;}
   private int page(){return overview?schoolPage:contentsPage;}
   private static String title(int id){var text=new StringBuilder();boolean word=true;for(char c:GrimoireIndexNavigation.LABELS[id].toLowerCase(Locale.ROOT).toCharArray()){text.append(word?Character.toUpperCase(c):c);word=Character.isWhitespace(c);}return text.toString();}
   private Button button(String title,int x,int y,int w,int h,Runnable action,boolean selected){return addRenderableWidget(new Button(Button.builder(Component.literal(title),b->action.run()).bounds(left+x,top+y,w,h)){
      @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){GrimoirePageStyle.button(g,font,this,selected);}
   });}
   private void turn(int delta){int nextPage=CompactIndexLayout.page(page()+delta,count(),rows());if(nextPage==page())return;if(overview)schoolPage=nextPage;else{contentsPage=nextPage;selected=CompactIndexLayout.entry(contentsPage,0);}rebuildWidgets();}
   private void activate(int destination){if(destination==0){overview=true;schoolPage=0;rebuildWidgets();}else parent.openIndexBookDestination(destination,this);}
   @Override protected void initPage(){
      left=Math.round(width/2f-196);top=Math.round(height/2f-131);entries.clear();
      button("ARCHIVE",207,13,54,18,()->parent.openBaseFromIndex(false),false);
      button("PROGRESS",264,13,58,18,()->parent.openBaseFromIndex(true),false);
      button("INDEX",325,13,57,18,()->{},true).active=false;
      if(overview)schoolPage=CompactIndexLayout.page(schoolPage,count(),rows());else contentsPage=CompactIndexLayout.page(contentsPage,count(),rows());
      var before=CompactIndexLayout.previous();previous=button("<",before.x(),before.y(),before.width(),before.height(),()->turn(-1),false);
      var after=CompactIndexLayout.next();next=button(">",after.x(),after.y(),after.width(),after.height(),()->turn(1),false);
      previous.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Previous page (Left / Page Up)")));
      next.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Next page (Right / Page Down)")));
      var action=CompactIndexLayout.open();open=button("OPEN SECTION",action.x(),action.y(),action.width(),action.height(),()->{if(overview){overview=false;rebuildWidgets();}else activate(selected);},false);
      var schoolList=schools();
      for(int row=0;row<rows();row++){
         int index=page()*rows()+row;if(index>=count())break;
         int destination=overview?-1:CompactIndexLayout.entry(contentsPage,row);ResourceLocation school=overview?schoolList.get(index):null;
         var box=overview?CompactIndexLayout.schoolRow(row):CompactIndexLayout.contentsRow(row);
         String label=overview?schoolTitle(school):title(destination);
         var entry=addRenderableWidget(new Button(Button.builder(Component.literal(label),b->{if(overview)parent.openSchoolFromIndex(school);else activate(destination);}).bounds(left+box.x(),top+box.y(),box.width(),box.height())){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){
               int x=getX(),y=getY();boolean hot=isHoveredOrFocused(),owned=overview||ClientFeatureAccess.owned(IndexFeature.sidebar(destination));
               if(hot)g.fill(x,y,x+getWidth(),y+getHeight(),0x33B99155);
               g.fill(x+23,y+getHeight()-1,x+getWidth(),y+getHeight(),0x55CAB585);
               g.renderItem(new ItemStack(overview?parent.indexSchoolMarker(school):ICONS[destination]),x+2,y+(getHeight()-16)/2);
               int available=getWidth()-29;
               g.drawString(font,GrimoirePageStyle.ellipsis(font,label,available),x+24,y+(overview?4:6),owned?0xFF3B2118:0xFF8A7656,false);
               if(overview){int casts=GrimoireData.schoolCasts(parent.indexBookStack(),school);String detail="Rank "+GrimoireData.masteryRank(casts)+" | "+BookVisualRules.quantity(casts,"cast","casts");g.drawString(font,GrimoirePageStyle.ellipsis(font,detail,available),x+24,y+18,0xFF743568,false);}
               else if(!owned)g.fill(x+getWidth()-3,y+3,x+getWidth(),y+6,0xFFB79558);
            }
         });entries.add(entry);
      }
   }
   private String schoolTitle(ResourceLocation id){var type=SchoolRegistry.getSchool(id);return type==null?id.getPath().replace('_',' '):type.getDisplayName().getString();}
   @Override public void tick(){super.tick();if(!ClientIndexAccess.unlocked())onClose();}
   @Override public void onClose(){parent.openBaseFromIndex(false);}
   @Override public boolean isPauseScreen(){return false;}
   @Override protected boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<left+207||mx>=left+382||my<top+40||my>=top+276)return false;turn(delta<0?1:-1);return true;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT||key==org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP){turn(-1);return true;}
      if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT||key==org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN){turn(1);return true;}
      if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_HOME){turn(-page());return true;}
      if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_END){turn(CompactIndexLayout.pages(count(),rows())-1-page());return true;}
      return super.keyPressed(key,scan,modifiers);
   }
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      renderBackground(g);GrimoirePageStyle.codexFrame(g,font,left,top,"ARCANE INDEX");
      for(int i=0;i<entries.size();i++)if(entries.get(i).isFocused()||entries.get(i).isMouseOver(mx,my)){if(!overview)selected=CompactIndexLayout.entry(contentsPage,i);}
      if(selected<0||selected>=CompactIndexLayout.ENTRIES)selected=CompactIndexLayout.entry(contentsPage,0);
      GrimoirePageStyle.centered(g,font,"Arcane Index",left+97,top+18,0xFF4B294E);
      String heading=overview?"Schools of magic":"Contents";GrimoirePageStyle.centered(g,font,heading,left+290,top+45,0xFF4B294E);g.fill(left+211,top+57,left+369,top+58,0xFFCAB585);
      GrimoirePageStyle.wrapped(g,font,overview?"Your Grimoire":title(selected),left+17,top+45,168,22,0xFF743568);
      String description=overview?"Choose a school on the facing page to open its Archive. Page turns reveal more schools without shrinking the text.":DESCRIPTIONS[selected];
      GrimoirePageStyle.wrapped(g,font,description,left+17,top+73,168,77,0xFF3B2118);
      boolean owned=overview||ClientFeatureAccess.owned(IndexFeature.sidebar(selected));
      g.drawString(font,overview?"Recorded schools":owned?"Available":"Locked",left+17,top+154,owned?0xFF52753A:0xFF8A5D34,false);
      GrimoirePageStyle.wrapped(g,font,overview?"Select a school to open its spell page.":owned?"Select a link or open this section.":"Open to review its unlock requirements.",left+17,top+169,168,22,0xFF71533A);
      var summary=parent.indexBookSummary();for(int i=0;i<Math.min(3,summary.size());i++)g.drawString(font,GrimoirePageStyle.ellipsis(font,summary.get(i),168),left+17,top+199+i*11,0xFF71533A,false);
      previous.active=page()>0;next.active=page()+1<CompactIndexLayout.pages(count(),rows());open.setMessage(Component.literal(overview?"CONTENTS":owned?"OPEN SECTION":"UNLOCK SECTION"));
      GrimoirePageStyle.centered(g,font,(page()+1)+" / "+CompactIndexLayout.pages(count(),rows()),left+290,top+261,0xFF71533A);
      if(overview&&entries.isEmpty())GrimoirePageStyle.empty(g,font,left+211,top+70,158,100,"No recorded schools","Discover spells to begin your archive.");
      super.renderPage(g,mx,my,tick);
      for(int i=0;i<entries.size();i++)if(entries.get(i).isMouseOver(mx,my)){
         String detail;
         if(overview){var list=schools();int index=schoolPage*CompactIndexLayout.SCHOOL_ROWS+i;if(index>=list.size())break;var id=list.get(index);detail=schoolTitle(id)+"\n"+BookVisualRules.quantity(GrimoireData.schoolCasts(parent.indexBookStack(),id),"cast","casts")+"\nOpen this school's Archive";}
         else{int id=CompactIndexLayout.entry(contentsPage,i);detail=title(id)+"\n"+(ClientFeatureAccess.owned(IndexFeature.sidebar(id))?"Open section":"Locked: open to review requirements");}
         deferVisualTooltip(font.split(Component.literal(detail),210));
      }
   }
}
