package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.IndexAccess;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Compact requirements dialog over the current page. Owned storage opens the terminal directly. */
public final class BookStorageScreen extends Screen {
   private final Screen parent;private final UUID book;private final BookServices.Service service;
   private boolean capacityAfterOpen;private boolean autoOpen,requestedStorage;private RequestBookStoragePacket.Action lastIntent;private int drawX,drawY,drawW,drawH;private int x,y,w,h,pending,cooldown;private UUID request;
   private List<BookServices.Service> resumeServices=List.of();
   private BookStorageSnapshotPacket snapshot;private BookUnlockRules.Payment payment=BookUnlockRules.Payment.ITEMS;
   private Button action,pay,refresh;private String status="Checking your access...";
   public BookStorageScreen(Screen parent,UUID book){this(parent,book,BookServices.Service.VAULT,true);}
   public BookStorageScreen(Screen parent,UUID book,BookServices.Service service,boolean autoOpen){super(Component.literal("Arcane Storage"));this.parent=parent;this.book=book;this.service=service;this.autoOpen=autoOpen;}
   public static BookStorageScreen capacity(Screen parent,UUID book){var screen=new BookStorageScreen(parent,book);screen.capacityAfterOpen=true;return screen;}
   public Screen unlockParent(){return parent;}public UUID unlockBook(){return book;}
   private boolean owned(){return snapshot!=null&&switch(service){case VAULT->snapshot.vault();case CRAFTING->snapshot.crafting();case SMITHING->snapshot.smithing();case ANVIL->snapshot.anvil();};}
   private boolean prerequisite(){return snapshot!=null&&BookUnlockRules.prerequisiteMet(service,snapshot.vault(),snapshot.crafting());}
   private int offset(){return service==BookServices.Service.VAULT?0:service==BookServices.Service.CRAFTING?2:service==BookServices.Service.SMITHING?5:8;}
   private boolean affordable(){if(snapshot==null)return false;if(payment==BookUnlockRules.Payment.INSIGHT)return snapshot.insightAvailable()&&snapshot.insight()>=BookServices.insightCost(service);var costs=BookServices.costs(service);for(int i=0;i<costs.size();i++)if(snapshot.materials().get(offset()+i)<costs.get(i).count())return false;return true;}
   public static String name(BookServices.Service s){return switch(s){case VAULT->"Arcane Storage";case CRAFTING->"Crafting";case SMITHING->"Smithing";case ANVIL->"Anvil";};}
   public static Item icon(BookServices.Service s){return switch(s){case VAULT->Items.ENDER_CHEST;case CRAFTING->Items.CRAFTING_TABLE;case SMITHING->Items.SMITHING_TABLE;case ANVIL->Items.ANVIL;};}
   private Button button(String text,int dx,int dy,int width,Runnable run){return addRenderableWidget(new Button(Button.builder(Component.literal(text),b->run.run()).bounds(x+dx,y+dy,width,20)){
      @Override protected void renderWidget(GuiGraphics g,int mx,int my,float t){GrimoirePageStyle.button(g,font,this,false);}
   });}
   @Override protected void init(){w=Math.min(264,width-16);h=Math.min(174,height-12);x=(width-w)/2;y=(height-h)/2;
      button("X",w-30,7,22,this::onClose);
      pay=button("PAY: ITEMS",12,h-56,(w-30)/2,()->{if(pending==0){payment=payment==BookUnlockRules.Payment.ITEMS?BookUnlockRules.Payment.INSIGHT:BookUnlockRules.Payment.ITEMS;}});
      refresh=button("REFRESH",18+(w-30)/2,h-56,(w-30)/2,this::refresh);
      action=button("CHECKING...",12,h-30,w-24,this::use);if(pending==0)refresh();
   }
   private void refresh(){if(pending>0||cooldown>0)return;if(!ClientIndexAccess.unlocked()){status="Earn the Index first: 10 learned spells and 4 spells at Rank 5.";cooldown=20;ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestGrimoireSnapshotPacket(book,false));return;}requestedStorage=true;send(service==BookServices.Service.VAULT&&(autoOpen||owned())?RequestBookStoragePacket.Action.OPEN_ARCHIVE:RequestBookStoragePacket.Action.REQUEST);}
   private void send(RequestBookStoragePacket.Action intent){if(pending>0||cooldown>0)return;lastIntent=intent;request=UUID.randomUUID();pending=60;cooldown=4;
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestBookStoragePacket(book,request,intent,snapshot==null?0:snapshot.revision(),BookServices.RULE_VERSION,payment));}
   public void apply(BookStorageSnapshotPacket packet){if(pending<=0||!book.equals(packet.book())||!Objects.equals(request,packet.request()))return;request=null;pending=0;snapshot=packet;status=packet.notice();if(lastIntent==RequestBookStoragePacket.Action.OPEN_ARCHIVE&&owned()){remember();autoOpen=false;}}
   private void remember(){boolean fromArchive=parent instanceof BookArchiveScreen;Screen returnTo=parent instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>?WorkshopReturnContext.parent():parent;WorkshopReturnContext.remember(book,returnTo,snapshot);if(capacityAfterOpen)WorkshopReturnContext.wantCapacity(book);if(fromArchive)WorkshopReturnContext.archive(true);}
   private void open(){if(!owned()||snapshot.readOnly())return;remember();autoOpen=false;if(resumeRequirements())return;if(parent instanceof BookArchiveScreen&&service==BookServices.Service.CRAFTING){minecraft.setScreen(parent);return;}send(switch(service){case VAULT->RequestBookStoragePacket.Action.OPEN_ARCHIVE;case CRAFTING->RequestBookStoragePacket.Action.OPEN_CRAFTING;case SMITHING->RequestBookStoragePacket.Action.OPEN_SMITHING;case ANVIL->RequestBookStoragePacket.Action.OPEN_ANVIL;});}
   private void use(){if(pending>0||cooldown>0)return;if(owned()){open();return;}if(!ClientIndexAccess.unlocked()){refresh();return;}if(snapshot!=null&&!snapshot.readOnly()&&!prerequisite()){viewPrerequisite();return;}if(!hasShiftDown()){status="Hold Shift to confirm your selected payment.";return;}if(snapshot==null||snapshot.readOnly()||!prerequisite()||!affordable())return;
      autoOpen=true;send(switch(service){case VAULT->RequestBookStoragePacket.Action.UNLOCK_VAULT;case CRAFTING->RequestBookStoragePacket.Action.UNLOCK_CRAFTING;case SMITHING->RequestBookStoragePacket.Action.UNLOCK_SMITHING;case ANVIL->RequestBookStoragePacket.Action.UNLOCK_ANVIL;});}
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;if(pending>0&&--pending==0){request=null;snapshot=null;autoOpen=false;status="No response. Refresh before retrying.";}if(!requestedStorage&&ClientIndexAccess.unlocked()&&pending==0&&cooldown==0)refresh();if(autoOpen&&owned()&&!snapshot.readOnly()&&pending==0&&cooldown==0)open();}
   @Override public boolean isPauseScreen(){return false;}
   private void viewPrerequisite(){
      var needed=BookUnlockRules.prerequisiteService(service);if(needed==null)return;
      var next=new BookStorageScreen(parent,book,needed,false);
      var chain=new ArrayList<BookServices.Service>();chain.add(service);chain.addAll(resumeServices);
      next.resumeServices=List.copyOf(chain);next.payment=payment;minecraft.setScreen(next);
   }
   private boolean resumeRequirements(){
      if(resumeServices.isEmpty())return false;
      var next=new BookStorageScreen(parent,book,resumeServices.get(0),false);
      next.resumeServices=List.copyOf(resumeServices.subList(1,resumeServices.size()));next.payment=payment;
      minecraft.setScreen(next);return true;
   }
   @Override public void onClose(){request=null;pending=0;autoOpen=false;if(!resumeRequirements())minecraft.setScreen(parent);}
   @Override public boolean mouseClicked(double mx,double my,int button){if(mx<drawX||mx>=drawX+drawW||my<drawY||my>=drawY+drawH){onClose();return true;}super.mouseClicked(mx,my,button);return true;}
   @Override public boolean mouseScrolled(double mx,double my,double d){return true;}
   @Override public void render(GuiGraphics g,int mx,int my,float tick){
      if(parent!=null)parent.render(g,-1000,-1000,tick);else renderBackground(g);g.flush();
      boolean loading=pending>0&&(snapshot==null||owned());boolean compact=loading||owned();
      drawW=compact?Math.min(238,width-16):w;drawH=compact?(loading?64:96):h;drawX=(width-drawW)/2;drawY=(height-drawH)/2;
      int dx=drawX,dy=drawY,dw=drawW,dh=drawH;g.pose().pushPose();g.pose().translate(0,0,BookModalLayers.DIALOG);g.fill(0,0,width,height,0x77000000);
      GrimoirePageStyle.panel(g,dx,dy,dw,dh);g.fill(dx,dy,dx+dw,dy+23,BookCoverTheme.palette().header());g.fill(dx,dy+22,dx+dw,dy+23,0xFFB79558);
      g.renderItem(new ItemStack(icon(service)),dx+8,dy+3);g.drawString(font,name(service),dx+30,dy+8,0xFFFFD86A,false);
      // Every visible control is placed against the actual compact dialog, never an invisible full page.
      for(var child:children())if(child instanceof Button close&&close!=pay&&close!=refresh&&close!=action){close.setX(dx+dw-24);close.setY(dy+3);close.setWidth(20);close.setHeight(17);}
      pay.visible=!compact&&ClientIndexAccess.unlocked()&&!owned();refresh.visible=!loading;action.visible=!loading;
      if(compact){
         GrimoirePageStyle.wrapped(g,font,loading?"Opening your storage...":status,dx+12,dy+32,dw-24,loading?22:25,0xFF71533A);
         refresh.setX(dx+12);refresh.setY(dy+dh-28);refresh.setWidth(74);refresh.setHeight(18);
         action.setX(dx+92);action.setY(dy+dh-28);action.setWidth(dw-104);action.setHeight(18);
      }else{
         boolean earned=ClientIndexAccess.unlocked();g.drawString(font,earned?(payment==BookUnlockRules.Payment.ITEMS?"Inventory + Arcane Storage":"Unlock requirements"):"Index milestone required",dx+12,dy+31,0xFF743568,false);int yy=dy+46;
         if(!earned){var stack=minecraft.player==null?ItemStack.EMPTY:GrimoireLocator.findMaster(minecraft.player,book).orElse(ItemStack.EMPTY);var progress=IndexAccess.progress(stack);GrimoirePageStyle.wrapped(g,font,"Learned spells: "+progress.spells()+" / 10\nSpells at Rank 5: "+progress.masters()+" / 4",dx+12,yy,dw-24,35,0xFF71533A);}
         else if(snapshot==null)GrimoirePageStyle.wrapped(g,font,"Refresh to check current requirements.",dx+12,yy,dw-24,34,0xFF71533A);
         else if(payment==BookUnlockRules.Payment.INSIGHT)GrimoirePageStyle.wrapped(g,font,"Cost: "+InsightAmounts.exact(BookServices.insightCost(service))+" Insight\n"+(snapshot.insightAvailable()?"Available: "+InsightAmounts.exact(snapshot.insight()):"Carry this book to pay Insight."),dx+12,yy,dw-24,36,0xFF71533A);
         else{var costs=BookServices.costs(service);for(int i=0;i<costs.size();i++){var c=costs.get(i);g.renderItem(new ItemStack(c.item()),dx+12,yy-3);g.drawString(font,GrimoirePageStyle.ellipsis(font,c.item().getDescription().getString()+": "+UnlockMaterials.display(snapshot.materials().get(offset()+i))+" / "+c.count(),dw-48),dx+34,yy,snapshot.materials().get(offset()+i)>=c.count()?0xFF4C7735:0xFF71533A,false);yy+=16;}}
         String hint=!earned?"Practise using Archive and Progress.":snapshot!=null&&snapshot.readOnly()?"Data preserved read-only.":!prerequisite()?service==BookServices.Service.CRAFTING?"Unlock Storage first.":service==BookServices.Service.VAULT?status:"Unlock Crafting first.":pending>0?"Checking your selected payment...":status;
         GrimoirePageStyle.wrapped(g,font,hint,dx+12,dy+98,dw-24,22,0xFF71533A);
         pay.setX(dx+12);pay.setY(dy+124);pay.setWidth((dw-30)/2);pay.setHeight(17);refresh.setX(dx+18+(dw-30)/2);refresh.setY(dy+124);refresh.setWidth((dw-30)/2);refresh.setHeight(17);
         action.setX(dx+12);action.setY(dy+148);action.setWidth(dw-24);action.setHeight(18);
      }
      pay.active=pending==0&&snapshot!=null&&!snapshot.readOnly();pay.setMessage(Component.literal(payment==BookUnlockRules.Payment.ITEMS?"PAY: ITEMS":"PAY: INSIGHT"));refresh.active=pending==0&&cooldown==0;
      action.active=pending==0&&cooldown==0&&snapshot!=null&&!snapshot.readOnly()&&(owned()||ClientIndexAccess.unlocked()&&(!prerequisite()||affordable()));action.setMessage(Component.literal(owned()?"OPEN "+name(service).toUpperCase(Locale.ROOT):pending>0?"CHECKING...":!prerequisite()&&BookUnlockRules.prerequisiteService(service)!=null?"VIEW "+name(BookUnlockRules.prerequisiteService(service)).toUpperCase(Locale.ROOT):"SHIFT: UNLOCK"));
      super.render(g,mx,my,tick);g.pose().popPose();
   }
}
