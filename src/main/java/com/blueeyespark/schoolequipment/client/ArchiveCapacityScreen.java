package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.IndexFeature;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Book-styled catalog over the live terminal. Only the server can grant capacity or debit Insight. */
public final class ArchiveCapacityScreen extends Screen {
   private final BookArchiveScreen parent;
   private final int menu;
   private final UUID session;
   private ArchiveCapacityTier target=ArchiveCapacityTier.K4;
   private ArchiveUpgradeSnapshotPacket quote;
   private UUID request;
   private int pending,cooldown;
   private boolean purchaseIntent;
   private String notice="Checking current capacity...";
   private ArchiveUpgradeLayout layout;
   private Button buy,refresh,limits;
   private final Map<ArchiveCapacityTier,Button> choices=new EnumMap<>(ArchiveCapacityTier.class);

   public ArchiveCapacityScreen(BookArchiveScreen parent,int menu,UUID session,ArchiveCapacityTier current) {
      super(Component.literal("Storage expansions"));this.parent=parent;this.menu=menu;this.session=session;
   }
   private Button button(String label,WorkshopDockLayout.Box bounds,Runnable action,ArchiveCapacityTier pack) {
      return addRenderableWidget(new Button(Button.builder(Component.literal(label),b->action.run())
         .bounds(bounds.x(),bounds.y(),bounds.width(),bounds.height())) {
         @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick) {
            GrimoirePageStyle.button(g,font,this,pack!=null&&pack==target);
         }
      });
   }
   @Override protected void init() {
      layout=ArchiveUpgradeLayout.at(width,height);choices.clear();var frame=layout.frame();
      button("X",new WorkshopDockLayout.Box(frame.x()+frame.width()-29,frame.y()+8,20,19),this::onClose,null)
         .setTooltip(Tooltip.create(Component.literal("Return to the live storage terminal")));
      for(var pack:ArchiveCapacityTier.values()) {
         var choice=button(pack.label(),layout.sizes().get(pack.ordinal()),()->select(pack),pack);
         choice.setTooltip(Tooltip.create(Component.literal("Add "+exact(pack.capacity())+" item capacity. Repeatable purchase; inspect the server quote before paying.")));
         choices.put(pack,choice);
      }
      limits=button("?",layout.help(),()->{},null);
      updateLimitsTooltip();
      refresh=button("REFRESH",layout.refresh(),()->send(false),null);
      buy=button("CHECKING...",layout.buy(),this::purchase,null);
      buy.setTooltip(Tooltip.create(Component.literal("Hold Shift to buy the selected expansion once. Each fresh confirmation adds capacity and spends its quoted price.")));
      if(pending==0){cooldown=0;send(false);}
   }
   private static String exact(long value){return String.format(Locale.ROOT,"%,d",value);}
   private void updateLimitsTooltip(){if(limits!=null)limits.setTooltip(Tooltip.create(Component.literal(quote==null?"Every expansion grows item capacity, item variety and metadata together.":"Capacity: "+exact(quote.capacity())+" items\nStored: "+exact(quote.stored())+" items\nExact variants: "+quote.types()+" / "+ArchiveCapacityTier.variants(quote.capacity())+"\nMetadata limit: "+ArchiveCapacityTier.metadata(quote.capacity())/1024+" KiB\nAfter purchase: "+(quote.capacity()<=BookArchiveData.MAX_CAPACITY-target.capacity()?ArchiveCapacityTier.variants(quote.capacity()+target.capacity()):ArchiveCapacityTier.variants(quote.capacity()))+" variants\nEvery expansion is repeatable. Variety and metadata grow with capacity, within runtime safety bounds.")));}
   private void select(ArchiveCapacityTier pack){if(pending>0||cooldown>0)return;target=pack;send(false);}
   private void send(boolean purchase) {
      if(pending>0||cooldown>0||purchase&&quote==null)return;
      purchaseIntent=purchase;request=UUID.randomUUID();pending=60;cooldown=4;
      notice=purchase?"Confirming purchase...":"Checking storage and price...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ArchiveUpgradeRequestPacket(menu,session,request,target,quote==null?0:quote.revision(),purchase));
   }
   private void purchase() {
      if(quote==null)return;
      if(!quote.shopUnlocked()){
         minecraft.setScreen(new IndexFeatureUnlockScreen(this,parent.menuBook(),IndexFeature.INSIGHT_SHOP,()->minecraft.setScreen(this)));return;
      }
      if(!hasShiftDown()){notice="Hold Shift to confirm this permanent expansion.";return;}
      send(true);
   }
   public void applyArchive(ArchiveSnapshotPacket packet){parent.apply(packet);}
   public void apply(ArchiveUpgradeSnapshotPacket packet) {
      if(pending<=0||packet.menu()!=menu||!packet.session().equals(session)||!packet.request().equals(request)||packet.target()!=target)return;
      pending=0;request=null;quote=packet;updateLimitsTooltip();
      notice=packet.readOnly()?"Storage is read-only. No purchase is available.":!packet.shopUnlocked()?"Unlock Insight Shop to buy storage expansions.":!packet.paymentAvailable()?"Carry or equip this same Grimoire to pay Insight.":
         !purchaseIntent&&packet.capacity()>BookArchiveData.MAX_CAPACITY-target.capacity()?"This addition exceeds the 1T limit. Select a smaller expansion.":
         !purchaseIntent&&packet.insight()<packet.price()?"Not enough Insight. Select a smaller expansion or earn more.":packet.notice();
   }
   @Override public void tick() {
      if(!parent.activeMenu()){minecraft.setScreen(null);return;}
      if(cooldown>0)cooldown--;
      if(pending>0&&--pending==0){request=null;quote=null;notice="No response. Refresh before retrying; purchases are never retried automatically.";}
   }
   @Override public boolean isPauseScreen(){return false;}
   @Override public void onClose(){request=null;pending=0;minecraft.setScreen(parent);}
   @Override public boolean mouseClicked(double mx,double my,int button) {
      if(!layout.frame().contains(mx,my)){onClose();return true;}super.mouseClicked(mx,my,button);return true;
   }
   @Override public boolean mouseScrolled(double mx,double my,double delta) {
      if(layout.catalog().contains(mx,my)&&delta!=0)select(target.step(delta>0?-1:1));return true;
   }
   private void fact(GuiGraphics g,WorkshopDockLayout.Box box,int row,String label,String value,int color) {
      int step=(box.height()-8)/4,top=box.y()+5+row*step;
      if(step<21){String prefix=switch(row){case 0->"Now: ";case 1->"After: ";case 2->"Cost: ";default->"Have: ";};g.drawString(font,GrimoirePageStyle.ellipsis(font,prefix+value,box.width()-12),box.x()+6,top+3,color,false);return;}
      g.drawString(font,GrimoirePageStyle.ellipsis(font,label,box.width()-12),box.x()+6,top,0xFF743568,false);
      g.drawString(font,GrimoirePageStyle.ellipsis(font,value,box.width()-12),box.x()+6,top+11,color,false);
   }
   @Override public void render(GuiGraphics g,int mx,int my,float tick) {
      parent.render(g,-1000,-1000,tick);g.flush();g.pose().pushPose();g.pose().translate(0,0,BookModalLayers.DIALOG);g.fill(0,0,width,height,0x99000000);
      var frame=layout.frame();var catalog=layout.catalog();var details=layout.details();
      GrimoirePageStyle.frame(g,frame.x(),frame.y(),frame.width(),frame.height());
      g.renderItem(new ItemStack(Items.ENDER_CHEST),frame.x()+11,frame.y()+9);
      g.drawString(font,"GRIMOIRE / STORAGE",frame.x()+34,frame.y()+6,0xFFBBA3CB,false);
      g.drawString(font,"CAPACITY EXPANSIONS",frame.x()+34,frame.y()+20,0xFFFFD86A,false);
      g.drawString(font,"CHOOSE AN ADDITION",catalog.x(),catalog.y()+3,0xFF743568,false);
      GrimoirePageStyle.panel(g,details.x(),details.y(),details.width(),details.height());
      fact(g,details,0,"CURRENT CAPACITY",quote==null?"Checking...":exact(quote.capacity())+" items",0xFF3B2118);
      boolean fits=quote!=null&&quote.capacity()<=BookArchiveData.MAX_CAPACITY-target.capacity();
      fact(g,details,1,"AFTER +"+target.label(),quote==null?"Checking...":fits?exact(quote.capacity()+target.capacity())+" items":"Exceeds 1T limit",fits?0xFF4A713B:0xFF99523E);
      fact(g,details,2,"PRICE PER PURCHASE",quote==null||pending>0?"Checking...":exact(quote.price())+" Insight",0xFF3B2118);
      fact(g,details,3,"AVAILABLE INSIGHT",quote==null?"Checking...":quote.paymentAvailable()?exact(quote.insight()):"Carry this Grimoire",0xFF71533A);
      var status=layout.status();g.fill(status.x(),status.y(),status.x()+2,status.y()+status.height(),0xFF977096);
      GrimoirePageStyle.wrapped(g,font,notice,status.x()+6,status.y()+3,status.width()-8,status.height()-3,0xFF71533A);
      boolean idle=pending==0&&cooldown==0;refresh.active=idle;
      for(var choice:choices.values())choice.active=idle;
      buy.active=idle&&quote!=null&&!quote.readOnly()&&(!quote.shopUnlocked()||fits&&quote.paymentAvailable()&&quote.insight()>=quote.price());
      buy.setMessage(Component.literal(pending>0?"CHECKING...":quote!=null&&!quote.shopUnlocked()?"UNLOCK SHOP":"SHIFT: BUY +"+target.label()));
      super.render(g,mx,my,tick);
      if(status.contains(mx,my))g.renderTooltip(font,font.split(Component.literal(notice),Math.min(300,width-32)),mx,my);
      g.pose().popPose();
   }
}
