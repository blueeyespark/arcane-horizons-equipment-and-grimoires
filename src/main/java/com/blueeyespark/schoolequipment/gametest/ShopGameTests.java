package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.util.RandomSource;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ShopGameTests {
   private ShopGameTests() {}
   private static ItemStack book(int balance) {
      ItemStack book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());
      GrimoireData.setInsight(book,balance);GrimoireShopTransactions.ensureToken(book);return book;
   }
   private static ResourceLocation service() {return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());}

   @GameTest(template="empty")
   public static void sharedCheckoutDeliversOnceAndRejectsReplay(GameTestHelper h) {
      var player=h.makeMockPlayer();ItemStack book=book(2000);UUID token=GrimoireShopTransactions.token(book);
      int cost=GrimoireRelicShop.find(service()).orElseThrow().insightCost();
      var purchase=GrimoireShopTransactions.buyRelic(player,book,service(),token,cost);
      h.assertTrue(purchase.success()&&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==1
         &&GrimoireData.insight(book)==2000-cost,"Exact service order was not delivered/charged once");
      h.assertTrue(!GrimoireShopTransactions.buyRelic(player,book,service(),token,cost).success()
         &&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==1&&GrimoireData.insight(book)==2000-cost,
         "Replayed checkout bought another service");h.succeed();
   }

   @GameTest(template="empty")
   public static void changedPriceCannotChargeOrRotateCheckout(GameTestHelper h) {
      var player=h.makeMockPlayer();ItemStack book=book(2000);UUID token=GrimoireShopTransactions.token(book);
      var result=GrimoireShopTransactions.buyRelic(player,book,service(),token,1);
      h.assertTrue(!result.success()&&GrimoireData.insight(book)==2000&&GrimoireShopTransactions.token(book).equals(token)
         &&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==0,"Changed price was accepted or altered state");h.succeed();
   }

   @GameTest(template="empty")
   public static void insufficientBalanceAndForbiddenBooksStayUntouched(GameTestHelper h) {
      var player=h.makeMockPlayer();ItemStack book=book(0);UUID token=GrimoireShopTransactions.token(book);
      int cost=GrimoireRelicShop.find(service()).orElseThrow().insightCost();
      h.assertTrue(!GrimoireShopTransactions.buyRelic(player,book,service(),token,cost).success()&&GrimoireData.insight(book)==0,
         "Empty balance bought an item");
      var master=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ModItems.MASTER_GRIMOIRE.get());
      h.assertTrue(!GrimoireShopTransactions.buyRelic(player,book,master,token,0).success(),"Master Grimoire entered the shop");h.succeed();
   }

   @GameTest(template="empty")
   public static void catalogReadTokenDoesNotMutateBook(GameTestHelper h) {
      ItemStack fresh=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var before=fresh.save(new net.minecraft.nbt.CompoundTag());
      h.assertTrue(GrimoireShopTransactions.token(fresh).equals(GrimoireShopTransactions.NO_TOKEN)
         &&before.equals(fresh.save(new net.minecraft.nbt.CompoundTag())),"Client-style quote lookup mutated book NBT");
      UUID first=GrimoireShopTransactions.ensureToken(fresh);
      h.assertTrue(first.equals(GrimoireShopTransactions.ensureToken(fresh)),"Read refresh repeatedly invalidated quotes");h.succeed();
   }

   @GameTest(template="empty")
   public static void serverCatalogBatchesRoundTripAllRealOffers(GameTestHelper h) {
      var player=h.makeMockPlayer();ItemStack book=book(1000);
      var snapshot=GrimoireShopCatalog.snapshot(player,book);var packets=ShopCatalogSnapshotPacket.split(GrimoireData.bookId(book),snapshot);
      var assembler=new GrimoireShopCatalog.Assembler();GrimoireShopCatalog.Snapshot complete=null;
      for(var packet:packets) {
         FriendlyByteBuf b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
         try {
            ShopCatalogSnapshotPacket.encode(packet,b);
            h.assertTrue(b.readableBytes()<256*1024,"A shop batch can overflow the intended network budget");
            var decoded=ShopCatalogSnapshotPacket.decode(b);
            var assembled=assembler.accept(decoded.snapshotId(),decoded.part(),decoded.parts(),decoded.snapshot());
            if(assembled.isPresent())complete=assembled.get();
         }finally{b.release();}
      }
      h.assertTrue(complete!=null&&complete.relics().equals(snapshot.relics())&&complete.commissions().equals(snapshot.commissions())
         &&complete.token().equals(snapshot.token()),"Batched catalog lost server price or provider data");
      h.assertTrue(snapshot.relics().stream().noneMatch(o->o.itemId().equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ModItems.MASTER_GRIMOIRE.get()))),
         "Snapshot advertised a forbidden master book");h.succeed();
   }

   @GameTest(template="empty")
   public static void catalogAssemblerNeverAppliesPartialOrMixedQuotes(GameTestHelper h) {
      var empty=new GrimoireShopCatalog.Snapshot(UUID.randomUUID(),List.of(),List.of(),List.of());
      var assembler=new GrimoireShopCatalog.Assembler();UUID first=UUID.randomUUID(),second=UUID.randomUUID();
      h.assertTrue(assembler.accept(first,0,2,empty).isEmpty(),"Partial catalog became active");
      h.assertTrue(assembler.accept(second,1,2,empty).isEmpty(),"Different snapshots were mixed");
      h.assertTrue(assembler.accept(second,0,2,empty).isPresent(),"Out-of-order complete catalog never assembled");
      h.assertTrue(assembler.accept(UUID.randomUUID(),0,257,empty).isEmpty(),"Unbounded catalog batch count accepted");h.succeed();
   }

   @GameTest(template="empty")
   public static void inscriptionSnapshotUsesActualServerPrice(GameTestHelper h) {
      var player=h.makeMockPlayer();ItemStack book=book(1000);
      var spell=io.redspace.ironsspellbooks.api.registry.SpellRegistry.REGISTRY.get().getValues().stream()
         .filter(s->s.isEnabled()&&s.allowCrafting()).findFirst().orElseThrow();
      GrimoireData.page(book,GrimoireCatalog.schoolId(spell));
      var snapshot=GrimoireShopCatalog.snapshot(player,book);
      var quote=snapshot.inscriptions().stream().filter(q->q.spell().equals(spell.getSpellResource())).findFirst().orElseThrow();
      h.assertTrue(quote.price()==InsightEconomy.unlockCost(spell),"Inscription snapshot used a guessed price");h.succeed();
   }

   @GameTest(template="empty")
   public static void commissionMinimumsRejectPartialKits(GameTestHelper h) {
      var id=new ResourceLocation(ArcaneHorizons.MODID,"partial_test");
      var field=new GrimoireCommissionShop.Offer(id,"irons_spellbooks",GrimoireCommissionShop.Template.FIELD_KIT,false);
      var armor=GrimoireRelicShop.offers().stream().filter(o->o.itemId().getNamespace().equals("irons_spellbooks")
         &&o.kind()==GrimoireRelicShop.Kind.ARMOR).findFirst().orElseThrow().create();
      h.assertTrue(!GrimoireCommissionShop.complete(field,List.of(armor)),"One armor item satisfied a five-piece kit promise");
      var absent=new GrimoireCommissionShop.Offer(id,"missing_provider",GrimoireCommissionShop.Template.FIELD_KIT,false);
      h.assertTrue(GrimoireCommissionShop.fulfill(absent,h.getLevel().registryAccess(),RandomSource.create(4)).isEmpty(),"Absent provider fabricated a kit");h.succeed();
   }

   @GameTest(template="empty")
   public static void liveCommissionCheckoutEitherCompletesOrKeepsFullPayment(GameTestHelper h) {
      var player=h.makeMockPlayer();ItemStack book=book(1000000);int checked=0;
      for(var offer:GrimoireCommissionShop.offers()) {
         if(offer.template()!=GrimoireCommissionShop.Template.APPRENTICE_CACHE)continue;
         int before=GrimoireData.insight(book);UUID token=GrimoireShopTransactions.token(book);
         var result=GrimoireShopTransactions.buyCommission(player,book,offer.id(),token,offer.cost());
         h.assertTrue(result.success()&&result.delivered()>=2&&GrimoireData.insight(book)==before-offer.cost(),"Available apprentice commission was incomplete");
         h.assertTrue(!GrimoireShopTransactions.buyCommission(player,book,offer.id(),token,offer.cost()).success(),"Commission replay bought another kit");
         if(++checked==3)break;
      }
      h.assertTrue(checked>0,"No real commissions were available for checkout testing");h.succeed();
   }

   @GameTest(template="empty")
   public static void upgradedCommissionNeverReturnsUnupgradedAdvertisedRewards(GameTestHelper h) {
      int checked=0;
      for(var offer:GrimoireCommissionShop.offers()) {
         if(offer.template()!=GrimoireCommissionShop.Template.RELIC_EXPERIMENT)continue;
         var result=GrimoireCommissionShop.fulfill(offer,h.getLevel().registryAccess(),RandomSource.create(87));
         if(result.isEmpty())continue;
         h.assertTrue(GrimoireCommissionShop.complete(offer,result)&&result.stream().allMatch(io.redspace.ironsspellbooks.api.item.UpgradeData::hasUpgradeData),
            "Upgraded commission delivered equipment without orb data");if(++checked==3)break;
      }
      h.assertTrue(checked>0,"No real upgraded commissions fulfilled");h.succeed();
   }

   @GameTest(template="empty")
   public static void allShopPurchasePacketsPreservePriceAndCheckoutIdentity(GameTestHelper h) {
      UUID book=UUID.randomUUID(),token=UUID.randomUUID();var id=service();
      FriendlyByteBuf b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try {
         var relic=new PurchaseGrimoireRelicPacket(book,id,token,600);PurchaseGrimoireRelicPacket.encode(relic,b);
         h.assertTrue(relic.equals(PurchaseGrimoireRelicPacket.decode(b)),"Relic packet quote mismatch");b.clear();
         var commission=new PurchaseGrimoireCommissionPacket(book,id,token,6000);PurchaseGrimoireCommissionPacket.encode(commission,b);
         h.assertTrue(commission.equals(PurchaseGrimoireCommissionPacket.decode(b)),"Commission packet quote mismatch");b.clear();
         var inscription=new UnlockGrimoireSpellPacket(book,id,id,token,400);UnlockGrimoireSpellPacket.encode(inscription,b);
         h.assertTrue(inscription.equals(UnlockGrimoireSpellPacket.decode(b)),"Inscription packet quote mismatch");
      }finally{b.release();}h.succeed();
   }
}
