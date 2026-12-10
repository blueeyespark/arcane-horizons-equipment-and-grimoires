package com.blueeyespark.schoolequipment.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

/** Local help only: reads live bindings and never changes controls or book records. */
public final class GrimoireControlsScreen extends CompactBookScreen {
   private final Screen parent;
   private static final String[] ACTIONS={"Open Grimoire","Open Arcane Storage","Previous school","Next school","Absorb held spellbook"};
   private static final KeyMapping[] KEYS={GrimoireKeybinds.OPEN_GRIMOIRE,GrimoireKeybinds.OPEN_STORAGE,GrimoireKeybinds.PREVIOUS_PAGE,GrimoireKeybinds.CYCLE_PAGE,GrimoireKeybinds.BIND_BOOK};
   public GrimoireControlsScreen(Screen parent){super(Component.literal("Grimoire controls"));this.parent=parent;}
   @Override public Screen unlockParent(){return parent;}
   @Override protected void initPage(){
      beginBook();bookButton("RETURN",17,255,76,this::onClose);
      bookButton("CHANGE KEY BINDS",211,231,168,()->minecraft.setScreen(new KeyBindsScreen(this,minecraft.options)));
   }
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Using your Grimoire","Your current controls");
      copy(g,"Reading the book",17,45,22,0xFF743568);
      copy(g,"Use the page arrows to move backward or forward. Arrow keys and Page Up / Down also turn pages when you are not typing.",17,66,66,0xFF3B2118);
      rule(g,17,140);
      copy(g,"Finding your way",17,151,22,0xFF743568);
      copy(g,"Escape returns to the previous section. Hover shortened text to read it in full. Press F1 to open this guide from any book page.",17,172,66,0xFF3B2118);
      for(int i=0;i<KEYS.length;i++){
         int y=bookY+46+i*35;
         g.drawString(font,ACTIONS[i],bookX+211,y,0xFF3B2118,false);
         String binding=KEYS[i].isUnbound()?"Not assigned":KEYS[i].getTranslatedKeyMessage().getString();
         GrimoirePageStyle.status(g,font,binding,bookX+211,y+12,168,KEYS[i].isUnbound()?0xFF71533A:0xFF743568);
         g.fill(bookX+211,y+27,bookX+379,y+28,0x55CAB585);
      }
      super.renderPage(g,mx,my,tick);
   }
}
