package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Server-listed orb definitions only. Save still revalidates on the server. */
public final class OrbGoalPickerScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}

   private final EquipmentPlanningScreen parent;
   private final List<EquipmentPlanning.OrbChoice> choices;
   private List<EquipmentPlanning.OrbChoice> filtered = List.of();
   private final List<Button> buttons = new ArrayList<>();
   private final PlanningTargetSearch.PageBinding binding = new PlanningTargetSearch.PageBinding();
   private Button previous, next;
   private EditBox search, amount;
   private int offset;
   private String message = "Desired TOTAL on one item. Existing installed copies count; nothing is applied.";
   public OrbGoalPickerScreen(EquipmentPlanningScreen parent, List<EquipmentPlanning.OrbChoice> choices) {
      super(Component.literal("Save an orb goal")); this.parent = parent; this.choices = List.copyOf(choices);
   }
   private int rows(){return 4;}
   @Override protected void initPage(){
      binding.clear();String query=search==null?"":search.getValue(),quantity=amount==null?"1":amount.getValue();beginBook();
      search=new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Search orbs"));search.setMaxLength(96);search.setHint(Component.literal("Search orb name or ID..."));parchment(search);search.setValue(query);search.setResponder(value->{offset=0;filter(value);});addRenderableWidget(search);
      amount=new GrimoireEditBox(font,bookX+23,bookY+91,46,16,Component.literal("Desired total"));amount.setMaxLength(2);amount.setValue(quantity);parchment(amount);addRenderableWidget(amount);
      bookButton("RETURN",17,255,76,this::onClose);buttons.clear();
      for(int i=0;i<4;i++){int row=i;buttons.add(bookButton("SAVE GOAL",305,83+i*42,74,()->{var choice=binding.choose(row);if(choice==null)return;int count;try{count=Integer.parseInt(amount.getValue());}catch(NumberFormatException invalid){message="Enter a desired total of 1-64.";return;}if(count<1||count>Math.min(64,choice.maximum())){message="Choose a total from 1 to "+Math.min(64,choice.maximum())+" for this definition.";return;}binding.clear();onClose();parent.saveOrbGoal(choice.id(),count);}));}
      previous=bookButton("<",211,255,22,()->page(-1));next=bookButton(">",357,255,22,()->page(1));filter(query);setInitialFocus(search);
   }
   private void parchment(EditBox box){box.setBordered(false);box.setTextColor(0xFF3B2118);box.setTextColorUneditable(0xFF71533A);}
   private void page(int direction){binding.clear();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+direction,filtered.size(),4)*4;}
   private void filter(String query) {
      binding.clear();
      var entries = choices.stream().map(c -> new PlanningTargetSearch.Entry(c.id(), c.name(), c.maximum())).toList();
      var sorted = PlanningTargetSearch.filter(entries, query); Map<net.minecraft.resources.ResourceLocation,EquipmentPlanning.OrbChoice> byId = new HashMap<>();
      choices.forEach(c -> byId.put(c.id(), c)); filtered = sorted.stream().map(c -> byId.get(c.id())).toList();
   }
   @Override public void onClose() { binding.clear(); minecraft.setScreen(parent); }
   @Override public boolean isPauseScreen() { return false; }
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::page,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(filtered.size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;page(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Orb Goal","Supported definitions");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);GrimoirePageStyle.panel(g,bookX+17,bookY+85,58,27);
      copy(g,"Desired total",83,91,11,0xFF743568);copy(g,"Plan the total copies on one item. Installed copies already count.\n\nGoals share capacity limits. Saving applies no upgrade and grants no item.",17,130,88,0xFF71533A);
      offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,filtered.size(),4)*4;binding.paint(filtered.stream().map(c->new PlanningTargetSearch.Entry(c.id(),c.name(),c.maximum())).toList(),offset,4);
      for(int i=0;i<4;i++){var button=buttons.get(i);button.visible=offset+i<filtered.size();if(!button.visible)continue;var choice=filtered.get(offset+i);int ry=bookY+66+i*42;
         g.drawString(font,GrimoirePageStyle.ellipsis(font,choice.name(),168),bookX+211,ry+3,0xFF3B2118,false);g.drawString(font,"Max "+choice.maximum(),bookX+211,ry+21,0xFF743568,false);g.fill(bookX+211,ry+39,bookX+379,ry+40,0x55CAB585);
         if(visualHover(bookX+211,ry,168,16))deferVisualTooltip(font.split(Component.literal(choice.name()+"\n"+choice.id()+"\nFresh-item maximum: "+choice.maximum()+"\n"+message),210));
      }
      copy(g,filtered.size()+" definitions",211,45,11,0xFF743568);if(filtered.isEmpty())copy(g,"No matching orb definitions. Try a shorter search.",211,79,99,0xFF71533A);
      previous.active=offset>0;next.active=offset+4<filtered.size();pageNumber(g,offset/4,filtered.size(),4);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+85,168,27))deferVisualTooltip(font.split(Component.literal(message),210));
   }
}
