package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.IndexAccess;
import com.blueeyespark.schoolequipment.network.*;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A visible route to the first Index milestone; the main spellbook stays usable. */
public final class IndexMilestoneScreen extends CompactBookScreen {
   private final Screen parent;private final UUID book;private final boolean storage;
   private int cooldown;private Button refresh,open;
   public IndexMilestoneScreen(Screen parent,UUID book,boolean storage){super(Component.literal("Index milestone"));this.parent=parent;this.book=book;this.storage=storage;}
   @Override public String chapterLabel(){return "INDEX MILESTONE";}
   private void refresh(){if(cooldown>0)return;cooldown=40;ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestGrimoireSnapshotPacket(book,false));}
   private void open(){if(!ClientIndexAccess.unlocked())return;
      if(storage){minecraft.setScreen(new BookStorageScreen(parent,book));return;}
      if(parent instanceof MasterGrimoireScreen screen){screen.openEarnedIndex();minecraft.setScreen(screen);return;}
      var stack=GrimoireLocator.findMaster(minecraft.player,book).orElse(ItemStack.EMPTY);if(!stack.isEmpty()){var screen=new MasterGrimoireScreen(stack);screen.openEarnedIndex();minecraft.setScreen(screen);}
   }
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override protected void initPage(){
      beginBook();bookButton("RETURN",17,255,76,this::onClose);refresh=bookButton("REFRESH PROGRESS",17,231,168,this::refresh);open=bookButton(storage?"OPEN STORAGE":"OPEN INDEX",211,231,168,this::open);refresh();
   }
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Earn the Arcane Index","Your progress");
      var stack=minecraft.player==null?ItemStack.EMPTY:GrimoireLocator.findMaster(minecraft.player,book).orElse(ItemStack.EMPTY);var progress=IndexAccess.progress(stack);boolean earned=ClientIndexAccess.unlocked();
      copy(g,earned?"Index unlocked for you in this world.":"Unlock 10 distinct spells and fully master 4 spells to open the Index.",17,45,66,0xFF743568);
      copy(g,"Use Archive and Progress to learn, equip and practise. School rank does not replace an individual spell's mastery.",17,128,77,0xFF71533A);
      int[] values={progress.spells(),progress.masters()},goals={10,4};String[] labels={"Unlocked spells","Spells at Rank 5"};
      for(int i=0;i<2;i++){int py=bookY+66+i*77;copy(g,labels[i],211,66+i*77,22,0xFF743568);g.drawString(font,values[i]+" / "+goals[i],bookX+211,py+25,0xFF3B2118,false);g.fill(bookX+211,py+43,bookX+379,py+49,0xFFD5C4A1);g.fill(bookX+211,py+43,bookX+211+168*Math.min(values[i],goals[i])/goals[i],py+49,0xFF977096);}
      open.active=earned;refresh.active=cooldown==0;super.renderPage(g,mx,my,tick);
   }
}
