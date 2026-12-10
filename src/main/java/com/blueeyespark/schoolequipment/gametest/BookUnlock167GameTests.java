package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookUnlock167GameTests {
   private record Fixture(FakePlayer actor,ItemStack book,UUID id,BookVaults data){}
   private static Fixture fixture(GameTestHelper h,int insight){var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"UnlockChoice"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();GrimoireData.persistBookId(book,id);GrimoireData.addInsight(book,insight);actor.getInventory().setItem(0,book);return new Fixture(actor,book,id,new BookVaults());}
   private static BookServices.Result pay(Fixture f,BookServices.Service service,int revision){return BookServices.unlockInsight(f.actor,f.id,service,revision,BookServices.RULE_VERSION,f.data);}
   private static void supplies(Fixture f,BookServices.Service service){int slot=1;for(var cost:BookServices.costs(service))f.actor.getInventory().setItem(slot++,new ItemStack(cost.item(),cost.count()));}
   @GameTest(template="empty") public static void insightAlternativePreservesItemsAndRejectsReplay(GameTestHelper h){
      var f=fixture(h,1000);supplies(f,BookServices.Service.VAULT);var inventory=f.actor.getInventory().save(new ListTag());var chest=f.actor.getInventory().getItem(1).copy();int before=GrimoireData.insight(f.book);
      var result=pay(f,BookServices.Service.VAULT,0);h.assertTrue(result.success()&&f.data.view(f.actor.getUUID()).vault()&&GrimoireData.insight(f.book)==before-BookServices.insightCost(BookServices.Service.VAULT)&&ItemStack.matches(chest,f.actor.getInventory().getItem(1))&&f.actor.getInventory().getItem(2).getCount()==8,"Insight route failed or also consumed items");
      var paid=f.book.save(new CompoundTag());h.assertTrue(!pay(f,BookServices.Service.VAULT,0).success()&&paid.equals(f.book.save(new CompoundTag())),"Stale replay charged again");h.assertTrue(pay(f,BookServices.Service.VAULT,f.data.view(f.actor.getUUID()).revision()).success()&&paid.equals(f.book.save(new CompoundTag())),"Owned service charged again");h.succeed();
   }
   @GameTest(template="empty") public static void itemRouteKeepsChestRecipeAndDoesNotSpendInsight(GameTestHelper h){
      var f=fixture(h,1000);supplies(f,BookServices.Service.VAULT);int before=GrimoireData.insight(f.book);var result=BookServices.unlock(f.actor,f.id,BookServices.Service.VAULT,0,1,f.data);
      h.assertTrue(BookServices.costs(BookServices.Service.VAULT).equals(List.of(new BookServices.Cost(Items.CHEST,1),new BookServices.Cost(Items.AMETHYST_SHARD,8)))&&result.success()&&GrimoireData.insight(f.book)==before&&f.actor.getInventory().getItem(1).isEmpty()&&f.actor.getInventory().getItem(2).isEmpty(),"Item recipe changed or also debited Insight");h.succeed();
   }
   @GameTest(template="empty") public static void failedInsightPaymentNeverFallsBackToItems(GameTestHelper h){
      var f=fixture(h,BookServices.insightCost(BookServices.Service.VAULT)-1);supplies(f,BookServices.Service.VAULT);var before=f.actor.getInventory().save(new ListTag());
      h.assertTrue(!pay(f,BookServices.Service.VAULT,0).success()&&before.equals(f.actor.getInventory().save(new ListTag()))&&!f.data.view(f.actor.getUUID()).vault(),"Insufficient Insight spent items or granted access");h.succeed();
   }
   @GameTest(template="empty") public static void insightDoesNotSkipPrerequisiteAndMixedPaymentChainWorks(GameTestHelper h){
      var f=fixture(h,2000);var before=f.book.save(new CompoundTag());h.assertTrue(!pay(f,BookServices.Service.SMITHING,0).success()&&before.equals(f.book.save(new CompoundTag())),"Insight bypassed crafting prerequisite");
      supplies(f,BookServices.Service.VAULT);h.assertTrue(BookServices.unlock(f.actor,f.id,BookServices.Service.VAULT,0,1,f.data).success(),"Item vault failed");
      for(var service:List.of(BookServices.Service.CRAFTING,BookServices.Service.SMITHING,BookServices.Service.ANVIL)){var result=pay(f,service,f.data.view(f.actor.getUUID()).revision());h.assertTrue(result.success(),result.notice());}
      var v=f.data.view(f.actor.getUUID());h.assertTrue(v.crafting()&&v.smithing()&&v.anvil()&&GrimoireData.insight(f.book)==1050,"Mixed route chain or exact prices failed");h.succeed();
   }
   @GameTest(template="empty") public static void wrongBookAndUnsupportedFinancialDataCannotBeCharged(GameTestHelper h){
      var f=fixture(h,1000);var before=f.book.save(new CompoundTag());h.assertTrue(!BookServices.unlockInsight(f.actor,UUID.randomUUID(),BookServices.Service.VAULT,0,1,f.data).success()&&before.equals(f.book.save(new CompoundTag())),"Wrong book debited");
      GrimoireData.root(f.book).putInt("InsightEconomyVersion",99);before=f.book.save(new CompoundTag());h.assertTrue(!pay(f,BookServices.Service.VAULT,0).success()&&before.equals(f.book.save(new CompoundTag()))&&!f.data.view(f.actor.getUUID()).vault(),"Future finances rewritten or spent");h.succeed();
   }
   @GameTest(template="empty") public static void preservedVaultDataCannotConsumeInsight(GameTestHelper h){
      var f=fixture(h,1000);var root=new CompoundTag();root.putInt("Version",99);var data=BookVaults.load(root);var before=f.book.save(new CompoundTag());h.assertTrue(!BookServices.unlockInsight(f.actor,f.id,BookServices.Service.VAULT,0,1,data).success()&&before.equals(f.book.save(new CompoundTag()))&&data.save(new CompoundTag()).equals(root),"Read-only storage consumed currency or was overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void wealthCannotPurchaseTheIndexMilestone(GameTestHelper h){
      var f=fixture(h,100000);var before=f.actor.getInventory().save(new ListTag());h.assertTrue(!BookServices.unlock(f.actor,f.id,BookServices.Service.VAULT,0,1,BookUnlockRules.Payment.INSIGHT).success()&&before.equals(f.actor.getInventory().save(new ListTag())),"Insight bypassed spell/mastery milestone");h.succeed();
   }
   @GameTest(template="empty") public static void paymentAndCanonicalBalanceRoundTrip(GameTestHelper h){
      var request=new RequestBookStoragePacket(UUID.randomUUID(),UUID.randomUUID(),RequestBookStoragePacket.Action.UNLOCK_VAULT,0,1,BookUnlockRules.Payment.INSIGHT);var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{RequestBookStoragePacket.encode(request,b);h.assertTrue(request.equals(RequestBookStoragePacket.decode(b)),"Payment changed on wire");}finally{b.release();}
      var p=new BookStorageSnapshotPacket(request.book(),request.request(),false,false,false,false,false,0,0,Collections.nCopies(11,0),"ready",1234,true);b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{BookStorageSnapshotPacket.encode(p,b);h.assertTrue(p.equals(BookStorageSnapshotPacket.decode(b)),"Server balance changed on wire");}finally{b.release();}h.succeed();
   }
}
