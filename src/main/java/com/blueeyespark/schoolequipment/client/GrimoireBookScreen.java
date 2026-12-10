package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.research.BookViewport;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** One coordinate space for page furniture, widgets, tooltips and every pointer event. */
public abstract class GrimoireBookScreen extends Screen {
   public Screen unlockParent(){return null;}
   public java.util.UUID unlockBook(){var parent=unlockParent();return parent instanceof GrimoireBookScreen page?page.unlockBook():parent instanceof MasterGrimoireScreen main?main.unlockBook():null;}
   private java.util.List<net.minecraft.util.FormattedCharSequence> visualTooltip;
   public void deferVisualTooltip(java.util.List<net.minecraft.util.FormattedCharSequence> text){visualTooltip=java.util.List.copyOf(text);}
   private BookViewport viewport=BookViewport.of(700,390);
   private com.blueeyespark.schoolequipment.research.BookReadingScroll readingScroll;
   private java.util.function.IntConsumer readingPosition;
   private boolean draggingReading;
   private double readingGrab;
   private int visualMouseX,visualMouseY;
   public boolean visualHover(int x,int y,int w,int h){return visualMouseX>=x&&visualMouseX<x+w&&visualMouseY>=y&&visualMouseY<y+h;}
   /** Register only the report body. Widgets and footer controls retain their own hit areas. */
   protected final void readingScrollbar(GuiGraphics g,int x,int y,int height,int count,int rows,int offset,java.util.function.IntConsumer position){
      readingScroll=new com.blueeyespark.schoolequipment.research.BookReadingScroll(x,y,height,count,rows,offset);readingPosition=position;
      var bar=readingScroll;g.fill(x,y,x+6,y+bar.height(),0xFFD6C299);
      g.fill(x+1,bar.top(),x+5,bar.top()+bar.thumb(),bar.maximum()>0?0xFF977096:0xFFB9A782);
      if(bar.maximum()>0&&bar.contains(visualMouseX,visualMouseY)){g.fill(x+1,bar.top(),x+5,bar.top()+bar.thumb(),0xFF743568);deferVisualTooltip(font.split(Component.literal("Drag to read. Page Up / Down, Home / End also move through this report."),240));}
   }
   protected GrimoireBookScreen(Component title){super(title);}
   protected BookViewport pageViewport(int width,int height){return BookViewport.of(width,height);}
   public String chapterLabel(){return switch(getClass().getSimpleName()){
      case "BuildPlanningScreen","SavedPlanBrowserScreen","BuildTargetPickerScreen","EquipmentPlanningScreen","OrbGoalPickerScreen","SpellPlanGuideScreen","PlanMaterialsScreen","BuildOverviewScreen","PlanGearScreen"->"BUILD PLANNING";
      case "ObservedBestiaryScreen","ArcaneCaseFilesScreen","ResearchLeadsScreen","PersonalPlacesScreen","CartographyScreen"->"DISCOVERY";
      case "ResearchContractsScreen","SupportLessonsScreen","PracticalTrialsScreen","TrainingChamberScreen","CooperativeContractsScreen","MentorshipScreen"->"PRACTICE";
      case "WishlistScreen","TradeJournalScreen","SpecialOrdersScreen","BarterPlanningScreen","MarketReputationScreen"->"BOOK MARKET";
      case "SpellNotebookScreen","NotebookInteractionsScreen"->"SPELL NOTEBOOK";
      case "SharedLibraryScreen","SharedLibraryEntryScreen"->"SHARED LIBRARY";
      case "DiscoveryLibraryScreen"->"DISCOVERY";
      case "OwnedAppraisalScreen"->"RELIC APPRAISAL";
      case "ArtifactRestorationScreen"->"RESTORATION";
      case "GrimoireShowcaseScreen"->"SHOWCASE";
      case "ResearchTrophiesScreen"->"TROPHIES & TITLES";
      case "ExpeditionJourneyScreen"->"EXPEDITIONS";
      case "BookStorageScreen"->"ARCANE STORAGE";case "ResearchToolsScreen"->"BOOK INDEX";case "GrimoireReadingScreen"->"READING";default->"COLLECTIONS";
   };}
   public int headingReserve(){return switch(getClass().getSimpleName()){
      case "PracticalTrialsScreen"->284;case "BuildOverviewScreen"->116;case "SpellNotebookScreen"->width>=560?368:width>=480?284:200;case "BuildPlanningScreen","ResearchContractsScreen","CartographyScreen","ResearchToolsScreen","ResearchTrophiesScreen","MentorshipScreen"->200;
      case "OwnedAppraisalScreen","ArtifactRestorationScreen"->width>=336?200:116;default->116;
   };}
   /** The actual header widgets, including optional shortcuts, reserve their own space. */
   public int headerControlLeft(int frameX,int frameY,int frameWidth){
      int first=frameX+frameWidth-14;
      for(var child:children())if(child instanceof net.minecraft.client.gui.components.AbstractWidget widget&&widget.visible&&widget.getY()<frameY+35&&widget.getY()+widget.getHeight()>frameY&&widget.getX()>=frameX+32)first=Math.min(first,widget.getX());
      return first-frameX;
   }
   @Override protected final void init(){
      viewport=pageViewport(minecraft.getWindow().getGuiScaledWidth(),minecraft.getWindow().getGuiScaledHeight());
      width=viewport.width();height=viewport.height();readingScroll=null;readingPosition=null;draggingReading=false;initPage();
   }
   protected abstract void initPage();
   @Override public final void render(GuiGraphics source,int mouseX,int mouseY,float tick){
      source.flush();
      GuiGraphics page=new GuiGraphics(minecraft,source.bufferSource()){
         @Override public int guiWidth(){return viewport.width();}
         @Override public int guiHeight(){return viewport.height();}
      };
      page.pose().mulPoseMatrix(source.pose().last().pose());
      page.pose().scale(viewport.scale(),viewport.scale(),1f);
      visualTooltip=null;readingScroll=null;readingPosition=null;
      try{int mx=(int)Math.floor(viewport.local(mouseX)),my=(int)Math.floor(viewport.local(mouseY));visualMouseX=mx;visualMouseY=my;renderPage(page,mx,my,tick);if(visualTooltip!=null)page.renderTooltip(font,visualTooltip,mx,my);}
      finally{page.flush();}
   }
   public void renderPage(GuiGraphics g,int mx,int my,float tick){super.render(g,mx,my,tick);}
   @Override public final boolean mouseClicked(double x,double y,int button){double px=viewport.local(x),py=viewport.local(y);if(getFocused() instanceof net.minecraft.client.gui.components.EditBox edit&&!edit.isMouseOver(px,py)){edit.setFocused(false);setFocused(null);}if(button==0&&readingScroll!=null&&readingScroll.contains(px,py)){if(readingScroll.maximum()>0){draggingReading=true;readingGrab=readingScroll.grab(py);readingPosition.accept(readingScroll.dragged(py,readingGrab));}return true;}return clickPage(px,py,button);}
   protected boolean clickPage(double x,double y,int button){return super.mouseClicked(x,y,button);}
   @Override public final boolean mouseScrolled(double x,double y,double delta){return scrollPage(viewport.local(x),viewport.local(y),delta);}
   protected boolean scrollPage(double x,double y,double delta){return super.mouseScrolled(x,y,delta);}
   @Override public final boolean mouseReleased(double x,double y,int button){if(button==0&&draggingReading){draggingReading=false;return true;}return super.mouseReleased(viewport.local(x),viewport.local(y),button);}
   @Override public final boolean mouseDragged(double x,double y,int button,double dx,double dy){if(button==0&&draggingReading){if(readingScroll!=null&&readingPosition!=null)readingPosition.accept(readingScroll.dragged(viewport.local(y),readingGrab));return true;}return super.mouseDragged(viewport.local(x),viewport.local(y),button,viewport.local(dx),viewport.local(dy));}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_F1&&!(this instanceof GrimoireControlsScreen)){minecraft.setScreen(new GrimoireControlsScreen(this));return true;}if(readingScroll!=null&&readingPosition!=null&&!(getFocused() instanceof net.minecraft.client.gui.components.EditBox edit&&edit.isFocused())&&key>=266&&key<=269){readingPosition.accept(readingScroll.key(key));return true;}return super.keyPressed(key,scan,modifiers);}
   @Override public final void mouseMoved(double x,double y){super.mouseMoved(viewport.local(x),viewport.local(y));}
}
