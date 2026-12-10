package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Select an existing reference plan by name, without cycling blindly or changing server data. */
public final class SavedPlanBrowserScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}

   private final BuildPlanningScreen parent;private final BuildPlanProgress.Snapshot snapshot;private final UUID selected;
   private int offset;private EditBox search;private Button previous,next;private List<BuildPlanProgress.View> painted=List.of();
   private final List<Button> cards=new ArrayList<>();
   public SavedPlanBrowserScreen(BuildPlanningScreen parent,BuildPlanProgress.Snapshot snapshot,UUID selected){super(Component.literal("Saved Build Plans"));this.parent=parent;this.snapshot=snapshot;this.selected=selected;}
   private List<BuildPlanProgress.View> matches(){return snapshot.readOnly()?List.of():SavedPlanBrowser.filter(snapshot.plans(),search==null?"":search.getValue());}
   private void turn(int delta){offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+delta,matches().size(),4)*4;painted=List.of();}
   @Override protected void initPage(){
      String query=search==null?"":search.getValue();beginBook();painted=List.of();cards.clear();search=new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Search saved plans"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(32);search.setHint(Component.literal("Find a build by name..."));search.setValue(query);search.setResponder(value->{offset=0;painted=List.of();});addRenderableWidget(search);
      bookButton("RETURN",17,255,76,this::onClose);for(int i=0;i<4;i++){int row=i;var box=com.blueeyespark.schoolequipment.research.CompactLeafLayout.catalogRow(i);cards.add(addRenderableWidget(new Button(Button.builder(Component.literal("Choose plan"),button->{if(row<painted.size()&&parent.selectSavedPlan(painted.get(row).id(),snapshot.revision()))onClose();}).bounds(bookX+box.x(),bookY+box.y(),168,36)){
         @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){if(row>=painted.size())return;var plan=painted.get(row);int x=getX(),y=getY();boolean active=plan.id().equals(selected);if(active||isHoveredOrFocused())g.fill(x,y,x+168,y+36,active?0x33743568:0x33B99155);g.renderItem(new ItemStack(Items.WRITABLE_BOOK),x+2,y+10);g.drawString(font,GrimoirePageStyle.ellipsis(font,plan.name(),141),x+24,y+5,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,plan.rows().size()+" targets | "+plan.ready()+" ready",141),x+24,y+20,0xFF71533A,false);g.fill(x+24,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(plan.name()+"\n"+plan.rows().size()+" targets | "+plan.ready()+" ready"+(plan.id().equals(snapshot.pinned())?"\nPINNED":"")),210));}
      }));}previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
   }
   @Override public void onClose(){painted=List.of();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(matches().size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){bookFrame(g,"Saved Build Plans","Your plans");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);copy(g,"Select a saved plan on the facing page. Only the current reference changes; refresh after inventory changes to update readiness.",17,95,110,0xFF71533A);var plans=matches();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,plans.size(),4)*4;painted=List.copyOf(plans.subList(offset,Math.min(plans.size(),offset+4)));for(int i=0;i<cards.size();i++)cards.get(i).visible=i<painted.size();previous.active=offset>0;next.active=offset+4<plans.size();copy(g,plans.size()+" saved plans",211,45,11,0xFF743568);if(plans.isEmpty())copy(g,snapshot.readOnly()?"Records are preserved read-only. No selection is confirmed.":"No matching plans. Clear search or return to create a plan.",211,79,110,0xFF71533A);pageNumber(g,offset/4,plans.size(),4);super.renderPage(g,mx,my,tick);}
}
