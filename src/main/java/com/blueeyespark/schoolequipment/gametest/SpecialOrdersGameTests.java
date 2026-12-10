package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SpecialOrdersGameTests{
   private record Fixture(FakePlayer player,ItemStack book,UUID id){}
   private static Fixture fixture(GameTestHelper h){
      var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SpecialOrderTest"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();
      GrimoireData.persistBookId(book,id);GrimoireData.setInsight(book,900000);player.getInventory().setItem(0,book);return new Fixture(player,book,id);
   }
   private static SpecialOrders.Report quote(Fixture f,long tick){return SpecialOrders.preview(f.player,f.book,f.id,ArcaneHorizons.MODID,SpecialOrders.Package.ARMOR_SET,tick);}
   private static String buy(Fixture f,SpecialOrders.Report q,long tick){return SpecialOrders.buy(f.player,f.book,f.id,q.token(),tick);}
   private static ListTag inventory(Fixture f){return f.player.getInventory().save(new ListTag());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Invalid special-order terms accepted");}
   private static GrimoireRelicShop.Offer offer(String id,int cost,GrimoireRelicShop.Kind kind){return new GrimoireRelicShop.Offer(ResourceLocation.tryParse(id),kind,cost,id,"");}
   @GameTest(template="empty") public static void specialOrderPreviewDoesNotChargeOrDeliver(GameTestHelper h){
      var f=fixture(h);var before=inventory(f);var q=quote(f,10);
      h.assertTrue(q.quoted()&&q.lines().size()==4&&q.price()==q.lines().stream().mapToInt(SpecialOrders.Line::price).sum()+q.fee()&&before.equals(inventory(f)),"Quote changed inventory or lacked exact package: "+q.notice());h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderDeliversExactManifestWithOnePayment(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);int revision=GrimoireData.revision(f.book);String result=buy(f,q,11);
      h.assertTrue(result.startsWith("Special Order delivered")&&GrimoireData.insight(f.book)==900000-q.price()&&GrimoireData.revision(f.book)==revision+1,"Order not paid/delivered exactly once: "+result);
      for(int i=0;i<q.lines().size();i++){var delivered=f.player.getInventory().getItem(i+1);h.assertTrue(delivered.getCount()==1&&BuiltInRegistries.ITEM.getKey(delivered.getItem()).equals(q.lines().get(i).item())&&RelicBuybackService.isOrdered(delivered),"Quoted item or receipt changed");}
      var journal=BookShopJournal.read(f.book).entries();h.assertTrue(journal.size()==1&&journal.get(0).action()==BookShopJournal.Action.COMMISSION&&journal.get(0).insightDelta()==-q.price()&&journal.get(0).items().size()==4,"Exact purchase journal missing");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderReplayCannotDeliverOrChargeTwice(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);buy(f,q,11);var paid=inventory(f);buy(f,q,12);h.assertTrue(paid.equals(inventory(f)),"Replayed order changed inventory");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderFullInventoryRejectsBeforePayment(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);for(int i=1;i<36;i++)f.player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
      var before=inventory(f);String result=buy(f,q,11);h.assertTrue(before.equals(inventory(f))&&result.contains("empty main-inventory"),"Full inventory was charged or dropped gear");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderDoesNotCountArmorOrOffhandAsDeliverySpace(GameTestHelper h){
      var f=fixture(h);for(int i=1;i<33;i++)f.player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));var q=quote(f,10);var before=inventory(f);
      buy(f,q,11);h.assertTrue(before.equals(inventory(f)),"Only three free main slots allowed a four-item package");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderInsufficientFundsCannotPartiallyDeliver(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);GrimoireData.setInsight(f.book,q.price()-1);var before=inventory(f);buy(f,q,11);h.assertTrue(before.equals(inventory(f)),"Unfunded order partially delivered");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderExpiryRollbackAndWrongBookReject(GameTestHelper h){
      for(long now:new long[]{9,611}){var f=fixture(h);var q=quote(f,10);var before=inventory(f);buy(f,q,now);h.assertTrue(before.equals(inventory(f)),"Invalid-time order was paid");}
      var f=fixture(h);var q=quote(f,10);var before=inventory(f);SpecialOrders.buy(f.player,f.book,UUID.randomUUID(),q.token(),11);h.assertTrue(before.equals(inventory(f)),"Wrong book bought package");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderOtherActorCannotUseQuote(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);var other=fixture(h);var before=inventory(other);SpecialOrders.buy(other.player,other.book,f.id,q.token(),11);h.assertTrue(before.equals(inventory(other)),"Another actor consumed quote");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderRefreshReplacesQuoteAndRejectionConsumesIt(GameTestHelper h){
      var f=fixture(h);var old=quote(f,10);var current=quote(f,11);var before=inventory(f);buy(f,old,12);buy(f,current,13);h.assertTrue(before.equals(inventory(f)),"Stale confirmation kept replacement token armed");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderUnsupportedFinanceIsPreserved(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);GrimoireData.root(f.book).putInt("Format",999);var before=inventory(f);buy(f,q,11);
      h.assertTrue(before.equals(inventory(f))&&!quote(f,12).quoted()&&before.equals(inventory(f)),"Unsupported financial data was charged or overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderIncompleteAndMissingProvidersNeverCharge(GameTestHelper h){
      var f=fixture(h);var before=inventory(f);
      h.assertTrue(!SpecialOrders.preview(f.player,f.book,f.id,"absent_provider",SpecialOrders.Package.ARMOR_SET,10).quoted()
         &&!SpecialOrders.preview(f.player,f.book,f.id,"INVALID:provider",SpecialOrders.Package.ARMOR_SET,11).quoted()&&before.equals(inventory(f)),"Missing/invalid provider changed inventory");
      rejects(h,()->SpecialOrders.select(List.of(offer("test:single_ring",600,GrimoireRelicShop.Kind.ACCESSORY)),"test",SpecialOrders.Package.ACCESSORY_PAIR));h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderSelectionIsDeterministicAndProviderScoped(GameTestHelper h){
      var a=offer("test:a",700,GrimoireRelicShop.Kind.ACCESSORY);var b=offer("test:b",700,GrimoireRelicShop.Kind.ACCESSORY);var c=offer("test:c",900,GrimoireRelicShop.Kind.ACCESSORY);
      var other=offer("other:cheap",1,GrimoireRelicShop.Kind.ACCESSORY);var service=offer("test:service",1,GrimoireRelicShop.Kind.SERVICE);
      var selected=SpecialOrders.select(List.of(c,b,other,service,a),"test",SpecialOrders.Package.ACCESSORY_PAIR);
      h.assertTrue(selected.equals(List.of(a,b)),"Selection was random, cross-provider or included a service");
      var book=offer("test:book",900,GrimoireRelicShop.Kind.SPELLBOOK);var weapon=offer("test:weapon",800,GrimoireRelicShop.Kind.WEAPON);
      h.assertTrue(SpecialOrders.select(List.of(a,weapon,book),"test",SpecialOrders.Package.SPELLBLADE).equals(List.of(book,weapon,a)),"Spellblade package missing a category");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderSelectionAndFeesAreBounded(GameTestHelper h){
      List<GrimoireRelicShop.Offer> pool=new ArrayList<>();for(int i=0;i<513;i++)pool.add(offer("test:ring_"+i,700,GrimoireRelicShop.Kind.ACCESSORY));
      rejects(h,()->SpecialOrders.select(pool,"test",SpecialOrders.Package.ACCESSORY_PAIR));
      h.assertTrue(SpecialOrders.fee(1)==100&&SpecialOrders.fee(1001)==101&&SpecialOrders.fee(1000000)==100000,"Fee rounding changed");rejects(h,()->SpecialOrders.fee(Long.MAX_VALUE));h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderPacketsRoundTripAndRejectInventedTotals(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);var snapshot=new SpecialOrderSnapshotPacket(f.id,UUID.randomUUID(),q);var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{
         SpecialOrderSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(SpecialOrderSnapshotPacket.decode(b))&&b.readableBytes()==0,"Quote changed on wire");b.clear();
         var request=new RequestSpecialOrderPacket(f.id,UUID.randomUUID(),RequestSpecialOrderPacket.Action.BUY,"",SpecialOrders.Package.ARMOR_SET,q.token());RequestSpecialOrderPacket.encode(request,b);h.assertTrue(request.equals(RequestSpecialOrderPacket.decode(b))&&b.readableBytes()==0,"Confirmation changed on wire");
      }finally{b.release();}
      h.assertTrue(!snapshot.matches(f.id,null)&&!snapshot.matches(f.id,UUID.randomUUID()),"Late reply accepted");
      rejects(h,()->new SpecialOrders.Report(q.token(),q.provider(),q.kind(),q.lines(),q.fee(),q.price()-1,q.balance(),true,""));
      rejects(h,()->new RequestSpecialOrderPacket(f.id,UUID.randomUUID(),RequestSpecialOrderPacket.Action.BUY,"test",SpecialOrders.Package.ARMOR_SET,q.token()));
      rejects(h,()->new RequestSpecialOrderPacket(f.id,UUID.randomUUID(),RequestSpecialOrderPacket.Action.QUOTE,"test",SpecialOrders.Package.ARMOR_SET,q.token()));h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderFeeCreatesNoSalvageEntitlement(GameTestHelper h){
      var f=fixture(h);var q=quote(f,10);buy(f,q,11);long refunds=0;for(int i=1;i<=4;i++)refunds+=RelicBuybackService.quote(f.player.getInventory().getItem(i));
      h.assertTrue(refunds<=q.lines().stream().mapToLong(SpecialOrders.Line::price).sum()/2&&refunds<q.price(),"Fee multiplied refunds or package made salvage profit");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderCompactReportFitsBeforeFooter(GameTestHelper h){
      for(int width:new int[]{320,480,650})for(int height:new int[]{224,242,300,410}){
         var layout=SpecialOrderLayout.of(width,height);h.assertTrue(layout.supported()&&layout.rows()>0&&112+(layout.rows()-1)*11+9<=height-52,"Report overlaps footer");
      }
      h.assertTrue(!SpecialOrderLayout.of(319,410).supported()&&!SpecialOrderLayout.of(650,223).supported(),"Unsupported controls allowed");h.succeed();
   }
}
