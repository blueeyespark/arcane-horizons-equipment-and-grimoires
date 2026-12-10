package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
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
public final class ArchiveRepeat173GameTests {
   private record Fixture(FakePlayer actor,ItemStack book,UUID id,BookArchiveData data){}
   private static Fixture fixture(GameTestHelper h,int funds){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"RepeatCapacity"));var id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.persistBookId(book,id);GrimoireData.addInsight(book,funds);actor.getInventory().setItem(0,book);
      h.assertTrue(BookVaults.get(h.getLevel()).create(actor.getUUID()),"Vault fixture full");IndexAccess.get(h.getLevel()).earn(actor.getUUID(),new IndexAccess.Progress(10,4));
      var access=IndexFeatureAccess.get(h.getLevel());h.assertTrue(access.grant(actor.getUUID(),IndexFeature.INSIGHT_SHOP,access.revision(actor.getUUID())),"Shop fixture failed");
      var data=new BookArchiveData();data.ensure(actor.getUUID());return new Fixture(actor,book,id,data);
   }
   private static BookServices.Result buy(Fixture f,ArchiveCapacityTier pack,int revision){return ArchiveCapacityShop.purchase(f.actor,f.id,pack,revision,f.data);}

   @GameTest(template="empty") public static void allNineteenSizesCanBeBoughtTwiceWithExactDebits(GameTestHelper h){
      var f=fixture(h,50000000);long expected=4096;int balance=50000000;
      for(var pack:ArchiveCapacityTier.values())for(int repeat=0;repeat<2;repeat++){
         int revision=f.data.revision(f.actor.getUUID());h.assertTrue(buy(f,pack,revision).success(),"Repeat purchase failed for "+pack.label());expected+=pack.capacity();balance-=pack.purchasePrice();
         var view=f.data.view(f.actor.getUUID());h.assertTrue(view.capacity()==expected&&view.revision()==revision+1&&GrimoireData.insight(f.book)==balance,"Expansion quantity or payment mismatch: "+pack.label());
      }h.succeed();
   }
   @GameTest(template="empty") public static void versionTwoUpgradedSavesKeepPaidCapacityAndContents(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);data.upgrade(owner,1,ArchiveCapacityTier.M1);data.deposit(owner,data.revision(owner),new ItemStack(Items.BOOKSHELF,32));
      var old=data.save(new CompoundTag());old.putInt("Version",2);old.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).remove("Capacity");
      var copy=BookArchiveData.load(old);var before=copy.view(owner);h.assertTrue(!before.readOnly()&&before.capacity()==1048576&&before.stored()==32,"Migration reset previous paid capacity");
      h.assertTrue(copy.addCapacity(owner,before.revision(),ArchiveCapacityTier.K4)&&copy.view(owner).capacity()==1052672,"Small expansion after migration failed");
      h.assertTrue(copy.view(owner).items().get(0).id().equals(data.view(owner).items().get(0).id())&&copy.save(new CompoundTag()).getInt("Version")==BookArchiveData.VERSION,"Migration rewrote identity");h.succeed();
   }
   @GameTest(template="empty") public static void mixedRepeatExpansionsSurviveReloadAndGrowVariantAllowance(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);data.deposit(owner,1,new ItemStack(Items.DIAMOND,17));
      for(int n=0;n<3;n++)h.assertTrue(data.addCapacity(owner,data.revision(owner),ArchiveCapacityTier.K4),"Repeated small expansion failed");
      var view=data.view(owner);h.assertTrue(view.capacity()==16384&&view.tier().variants()==512&&view.stored()==17,"Repeated small packs did not grow allowance");
      var encoded=data.save(new CompoundTag());h.assertTrue(BookArchiveData.load(encoded).save(new CompoundTag()).equals(encoded),"Additive capacity lost on reload");h.succeed();
   }
   @GameTest(template="empty") public static void trillionLimitRefusesPurchaseBeforeDebit(GameTestHelper h){
      var f=fixture(h,3000000);var encoded=f.data.save(new CompoundTag());encoded.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).putLong("Capacity",1099511623680L);
      var data=BookArchiveData.load(encoded);h.assertTrue(!data.view(f.actor.getUUID()).readOnly(),"Valid high capacity rejected");
      h.assertTrue(!ArchiveCapacityShop.purchase(f.actor,f.id,ArchiveCapacityTier.K8,data.revision(f.actor.getUUID()),data).success()&&GrimoireData.insight(f.book)==3000000,"Over-limit purchase spent Insight");
      h.assertTrue(ArchiveCapacityShop.purchase(f.actor,f.id,ArchiveCapacityTier.K4,data.revision(f.actor.getUUID()),data).success()&&data.view(f.actor.getUUID()).capacity()==1099511627776L&&GrimoireData.insight(f.book)==2999900,"Exact final small expansion failed");
      h.assertTrue(!ArchiveCapacityShop.purchase(f.actor,f.id,ArchiveCapacityTier.K4,data.revision(f.actor.getUUID()),data).success()&&GrimoireData.insight(f.book)==2999900,"Full account charged again");h.succeed();
   }
   @GameTest(template="empty") public static void repeatedGigaCapacityUsesLongCountsOnWire(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);for(int n=0;n<3;n++)data.addCapacity(owner,data.revision(owner),ArchiveCapacityTier.G1);
      data.deposit(owner,data.revision(owner),new ItemStack(Items.STONE));var encoded=data.save(new CompoundTag());encoded.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).getList("Entries",Tag.TAG_COMPOUND).getCompound(0).putLong("Amount",3000000000L);
      var copy=BookArchiveData.load(encoded);var view=copy.view(owner);h.assertTrue(!view.readOnly()&&view.capacity()==3221229568L,"Capacity overflowed signed int");
      var snapshot=new ArchiveSnapshotPacket(1,UUID.randomUUID(),1,view.revision(),false,view.stored(),1,0,1,view.items(),"","",ArchiveGrid.Sort.NAME,view.tier(),view.capacity());
      var wire=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{ArchiveSnapshotPacket.encode(snapshot,wire);var decoded=ArchiveSnapshotPacket.decode(wire);h.assertTrue(decoded.capacity()==3221229568L&&decoded.stored()==3000000000L,"Large additive capacity lost on wire");}finally{wire.release();}
      h.assertTrue(copy.withdraw(owner,view.revision(),view.items().get(0).id(),64).getCount()==64&&copy.view(owner).stored()==2999999936L,"Large aggregate withdrawal was not a legal stack");h.succeed();
   }
   @GameTest(template="empty") public static void invalidAdditiveCapacityIsPreservedReadOnly(GameTestHelper h){
      for(long bad:new long[]{0,4097,-4096,1099511631872L}){var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);var encoded=data.save(new CompoundTag());encoded.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).putLong("Capacity",bad);var copy=BookArchiveData.load(encoded);h.assertTrue(copy.view(owner).readOnly()&&copy.save(new CompoundTag()).equals(encoded)&&!copy.addCapacity(owner,1,ArchiveCapacityTier.K4),"Malformed capacity discarded or writable");}h.succeed();
   }
}
