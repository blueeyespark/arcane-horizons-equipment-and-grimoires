package com.blueeyespark.schoolequipment.client;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
/** One explicit requirements/checkout page for every Index feature and inherited subfeature. */
public final class IndexFeatureUnlockScreen extends CompactBookScreen {
   private final Screen parent;private final UUID book;private final IndexFeature feature;private final Runnable resume;
   private UUID request;private IndexFeatureSnapshotPacket snapshot;private BookUnlockRules.Payment payment=BookUnlockRules.Payment.ITEMS;
   private int page,pending,cooldown;private Button action,refresh,pay,prerequisite,previous,next;private String status="Checking this feature's server-owned requirements...";
   public IndexFeatureUnlockScreen(Screen parent,UUID book,IndexFeature feature,Runnable resume){super(Component.literal("Unlock "+feature.title()));this.parent=parent;this.book=book;this.feature=feature;this.resume=resume;}
   @Override public String chapterLabel(){return "INDEX UNLOCKS";}
   private void send(boolean purchase){if(pending>0||cooldown>0)return;request=UUID.randomUUID();pending=60;cooldown=4;status=purchase?"Checking the selected payment and current prerequisite...":"Refreshing requirements and available payment...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(new IndexFeatureRequestPacket(book,request,feature,purchase,payment,snapshot==null?0:snapshot.revision()));}
   public void apply(IndexFeatureSnapshotPacket p){if(pending<=0||!book.equals(p.book())||feature!=p.feature()||!Objects.equals(request,p.request()))return;snapshot=p;pending=0;request=null;status=p.notice();}
   private boolean owned(){return snapshot!=null&&(snapshot.mask()&feature.bit())!=0;}
   private boolean parentMet(){return snapshot!=null&&(feature.parent()==null||(snapshot.mask()&feature.parent().bit())!=0);}
   private String blocked(){return snapshot==null?"Refresh to check your balance and requirements.":IndexUnlockStatus.blocked(feature,snapshot.mask(),snapshot.readOnly(),payment,snapshot.insightAvailable(),snapshot.insight(),snapshot.materials());}
   private boolean affordable(){return snapshot!=null&&blocked().isEmpty();}
   private void use(){if(owned()){if(ClientFeatureAccess.owned(feature))resume.run();return;}if(!hasShiftDown()){status="Hold Shift and click UNLOCK to confirm the selected payment.";return;}if(snapshot!=null&&!snapshot.readOnly()&&parentMet()&&affordable()&&!feature.automatic())send(true);}
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;if(pending>0&&--pending==0){request=null;snapshot=null;status="No response. Refresh before trying again; no purchase is confirmed.";}}
   @Override public void onClose(){request=null;pending=0;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override protected void initPage(){
      beginBook();bookButton("RETURN",17,255,76,this::onClose);
      prerequisite=bookButton("VIEW PREREQUISITE",17,91,168,()->{var needed=feature.parent();if(needed!=null)minecraft.setScreen(new IndexFeatureUnlockScreen(this,book,needed,()->minecraft.setScreen(this)));else minecraft.setScreen(new IndexMilestoneScreen(this,book,false));});
      pay=bookTab("PAY: ITEMS",17,143,168,()->payment==BookUnlockRules.Payment.INSIGHT,()->{payment=payment==BookUnlockRules.Payment.ITEMS?BookUnlockRules.Payment.INSIGHT:BookUnlockRules.Payment.ITEMS;page=0;status="Payment selected. Nothing has been spent.";});
      refresh=bookButton("REFRESH",17,231,168,()->send(false));action=bookButton("UNLOCK (SHIFT)",211,231,168,this::use);
      previous=bookButton("<",211,255,22,()->page=CompactLeafLayout.page(page-1,feature.costs().size(),3));next=bookButton(">",357,255,22,()->page=CompactLeafLayout.page(page+1,feature.costs().size(),3));
      if(pending==0){cooldown=0;send(false);}
   }
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Unlock a book section",payment==BookUnlockRules.Payment.ITEMS?"Inventory + Storage":"Requirements");copy(g,feature.title(),17,45,33,BookVisualRules.ACCENT);
      prerequisite.active=pending==0&&!parentMet();copy(g,feature.parent()==null?"Requires the earned Index":("Requires "+feature.parent().title())+(parentMet()?" (met)":""),17,115,22,BookVisualRules.MUTED);
      pay.visible=!owned()&&!feature.automatic();pay.active=pending==0&&cooldown==0;pay.setMessage(Component.literal(payment==BookUnlockRules.Payment.ITEMS?"PAY: ITEMS":"PAY: INSIGHT"));
      copy(g,owned()?"Unlocked for you in this world.":"Choose one payment. Hold Shift to confirm unlocking this section.",17,174,33,BookVisualRules.MUTED);
      copy(g,status,17,207,22,BookVisualRules.MUTED);
      if(visualHover(bookX+17,bookY+207,168,22))deferVisualTooltip(font.split(Component.literal(status),210));
      if(owned())copy(g,"This section is unlocked. Open it to continue.",211,45,66,BookVisualRules.READY);
      else if(feature.automatic())copy(g,"No extra payment. This entry unlocks with its prerequisite. Storage retains its own item or Insight unlocks.",211,45,110,BookVisualRules.MUTED);
      else if(payment==BookUnlockRules.Payment.INSIGHT){copy(g,feature.insight()+" Insight",211,45,22,BookVisualRules.ACCENT);copy(g,snapshot==null?"Awaiting server balance":snapshot.insightAvailable()?"Available: "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(snapshot.insight())+" Insight":"Carry this book to use Insight. Lecterns can use items.",211,82,66,BookVisualRules.MUTED);}
      else{page=CompactLeafLayout.page(page,feature.costs().size(),3);for(int i=page*3;i<CompactLeafLayout.end(page,feature.costs().size(),3);i++){
         var cost=feature.costs().get(i);var box=CompactLeafLayout.catalogRow(i-page*3);int rx=bookX+box.x(),ry=bookY+box.y();g.renderItem(new ItemStack(cost.item()),rx+2,ry+7);int have=snapshot==null?0:snapshot.materials().get(i);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,cost.item().getDescription().getString(),141),rx+24,ry+4,BookVisualRules.MUTED,false);g.drawString(font,UnlockMaterials.display(have)+" / "+cost.count(),rx+24,ry+19,have>=cost.count()?BookVisualRules.READY:BookVisualRules.MUTED,false);
         if(visualHover(rx,ry,168,36))deferVisualTooltip(font.split(Component.literal(cost.item().getDescription().getString()+"\n"+UnlockMaterials.display(have)+" / "+cost.count()+"\nPlain materials in inventory + your Arcane Storage. Inventory is used first; named, tagged and equipped items are kept."),210));
      }}
      String reason=blocked();
      if(!owned()&&pending==0){if(payment!=BookUnlockRules.Payment.ITEMS)rule(g,211,156);copy(g,reason.isEmpty()?"Ready. Hold Shift and click UNLOCK. Only your selected payment is spent.":reason,211,payment==BookUnlockRules.Payment.ITEMS?198:166,payment==BookUnlockRules.Payment.ITEMS?30:55,reason.isEmpty()?BookVisualRules.READY:BookVisualRules.ACCENT);}
      action.setMessage(Component.literal(owned()?"OPEN SECTION":pending>0?"CHECKING...":!parentMet()?"PREREQUISITE NEEDED":"UNLOCK (SHIFT)"));action.active=pending==0&&cooldown==0&&snapshot!=null&&(owned()||affordable());refresh.active=pending==0&&cooldown==0;
      if(visualHover(bookX+211,bookY+231,168,19)&&!reason.isEmpty())deferVisualTooltip(font.split(Component.literal(reason),210));
      previous.active=!owned()&&!feature.automatic()&&payment==BookUnlockRules.Payment.ITEMS&&page>0;next.active=!owned()&&!feature.automatic()&&payment==BookUnlockRules.Payment.ITEMS&&(page+1)*3<feature.costs().size();
      pageNumber(g,page,feature.costs().size(),3);super.renderPage(g,mx,my,tick);
   }
}
