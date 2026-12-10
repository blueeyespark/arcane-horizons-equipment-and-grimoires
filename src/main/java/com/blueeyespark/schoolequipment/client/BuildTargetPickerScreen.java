package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

/** Name-based local browser. Selecting a reference still requires explicit server-validated Add. */
public final class BuildTargetPickerScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}

   private final BuildPlanningScreen parent;
   private final GrimoireBuildPlans.Kind kind;
   private final List<PlanningTargetSearch.Entry> catalog = new ArrayList<>();
   private List<PlanningTargetSearch.Entry> matches = List.of();
   private final List<Button> choices = new ArrayList<>();
   private final PlanningTargetSearch.PageBinding binding = new PlanningTargetSearch.PageBinding();
   private Button previous, next;
   private EditBox search;
   private int offset, skipped;
   private boolean indexed;

   public BuildTargetPickerScreen(BuildPlanningScreen parent, GrimoireBuildPlans.Kind kind) {
      super(Component.literal("Choose a build target")); this.parent = parent; this.kind = kind;
   }
   private void index() {
      if (kind == GrimoireBuildPlans.Kind.ITEM) {
         for (var item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            try {
               // Do not construct every modded ItemStack or invoke creative-tab providers to search names.
               catalog.add(new PlanningTargetSearch.Entry(BuiltInRegistries.ITEM.getKey(item), item.getDescription().getString(), 64));
            } catch (RuntimeException | LinkageError unsafeItem) { skipped++; }
         }
      } else {
         for (var spell : io.redspace.ironsspellbooks.api.registry.SpellRegistry.REGISTRY.get().getValues()) {
            try {
               var school = GrimoireCatalog.schoolId(spell);
               if (!GrimoireCatalog.valid(spell, school) || spell.getMaxLevel() < 1) continue;
               catalog.add(new PlanningTargetSearch.Entry(spell.getSpellResource(), spell.getDisplayName(minecraft.player).getString(), spell.getMaxLevel()));
            } catch (RuntimeException | LinkageError unsafeSpell) { skipped++; }
         }
      }
   }
   private void page(int direction){binding.clear();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+direction,matches.size(),4)*4;}
   @Override protected void initPage(){
      binding.clear();String query=search==null?"":search.getValue();beginBook();if(!indexed){index();indexed=true;}
      search=new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Search name, mod or ID"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Search name, mod or ID..."));search.setValue(query);search.setResponder(value->{binding.clear();offset=0;matches=PlanningTargetSearch.filter(catalog,value);});addRenderableWidget(search);matches=PlanningTargetSearch.filter(catalog,query);
      bookButton("RETURN",17,255,76,this::onClose);choices.clear();
      for(int i=0;i<4;i++){int row=i;var box=com.blueeyespark.schoolequipment.research.CompactLeafLayout.catalogRow(i);choices.add(addRenderableWidget(new Button(Button.builder(Component.literal("Choose target"),button->{var entry=binding.choose(row);if(entry!=null){binding.clear();parent.chooseTarget(kind,entry);onClose();}}).bounds(bookX+box.x(),bookY+box.y(),168,36)){
         @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){if(offset+row>=matches.size())return;var entry=matches.get(offset+row);int x=getX(),y=getY();if(isHoveredOrFocused())g.fill(x,y,x+168,y+36,0x33B99155);g.drawString(font,GrimoirePageStyle.ellipsis(font,entry.name(),158),x+5,y+5,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,entry.id().toString(),158),x+5,y+20,0xFF71533A,false);g.fill(x+5,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(entry.name()+"\n"+entry.id()+"\nSelection grants nothing. Server validates availability and limits when added."),210));}
      }));}
      previous=bookButton("<",211,255,22,()->page(-1));next=bookButton(">",357,255,22,()->page(1));
   }
   @Override public void onClose(){binding.clear();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::page,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(matches.size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;page(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,kind==GrimoireBuildPlans.Kind.ITEM?"Plan an item":"Plan a spell","Choose a target");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);copy(g,"Choose a target on the facing page, then set the quantity or level and ADD in your plan. This saves a goal without granting anything.",17,95,110,0xFF71533A);if(skipped>0)copy(g,skipped+" unsafe entries skipped.",17,213,22,0xFF743568);
      offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,matches.size(),4)*4;binding.paint(matches,offset,4);for(int i=0;i<choices.size();i++)choices.get(i).visible=offset+i<matches.size();previous.active=offset>0;next.active=offset+4<matches.size();copy(g,matches.size()+" matching targets",211,45,11,0xFF743568);if(matches.isEmpty())copy(g,"No targets match your search.",211,79,77,0xFF71533A);pageNumber(g,offset/4,matches.size(),4);super.renderPage(g,mx,my,tick);
   }
}
