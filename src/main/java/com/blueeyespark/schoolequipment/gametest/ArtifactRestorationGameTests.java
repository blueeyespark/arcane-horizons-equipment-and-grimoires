package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ArtifactRestorationGameTests {
   private record Fixture(FakePlayer player,ItemStack book,UUID id,ResearchContracts contracts){}
   private static Fixture fixture(GameTestHelper h,boolean unlocked){
      var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"RestorationTest"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();
      GrimoireData.persistBookId(book,id);GrimoireData.setInsight(book,10000);p.getInventory().setItem(0,book);p.getInventory().setItem(1,new ItemStack(Items.AMETHYST_SHARD,10));
      var armor=new ItemStack(ModItems.ELDRITCH_HELMET.get());armor.setDamageValue(Math.max(1,armor.getMaxDamage()/2));armor.enchant(Enchantments.ALL_DAMAGE_PROTECTION,2);armor.setHoverName(Component.literal("Personal artifact"));armor.getOrCreateTag().putString("CustomEvidence","retain");p.getInventory().setItem(40,armor);
      var contracts=new ResearchContracts();if(unlocked){contracts.accept(p.getUUID(),ArtifactRestoration.CONTRACT,0);int tick=1;for(String type:List.of("minecraft:iron_helmet","minecraft:iron_chestplate","minecraft:iron_boots"))contracts.observe(p.getUUID(),ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed",type,1,tick++);}
      return new Fixture(p,book,id,contracts);
   }
   private static ArtifactRestoration.Report preview(Fixture f,long tick){return ArtifactRestoration.preview(f.player,f.book,f.id,f.contracts,tick);}
   private static String restore(Fixture f,ArtifactRestoration.Report q,long tick){return ArtifactRestoration.restore(f.player,f.book,f.id,q.token(),f.contracts,tick);}
   private static ListTag inventory(Fixture f){return f.player.getInventory().save(new ListTag());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid restoration terms accepted");}
   @GameTest(template="empty") public static void restorationRequiresCompletedCurrentEquipmentResearch(GameTestHelper h){
      var f=fixture(h,false);var before=inventory(f);h.assertTrue(!preview(f,10).quoted()&&before.equals(inventory(f)),"Locked restoration changed inventory");
      var future=new CompoundTag();future.putInt("Version",99);h.assertTrue(!ArtifactRestoration.preview(f.player,f.book,f.id,ResearchContracts.load(future),10).quoted(),"Unsupported research authorized restoration");h.succeed();
   }
   @GameTest(template="empty") public static void restorationCommitsExactCostsAndPreservesOtherArtifactData(GameTestHelper h){
      var f=fixture(h,true);var original=f.player.getOffhandItem().save(new CompoundTag());var q=preview(f,10);h.assertTrue(q.quoted(),"Valid own-artifact quote unavailable: "+q.notice());
      var result=restore(f,q,11);var restored=f.player.getOffhandItem().save(new CompoundTag());original.getCompound("tag").remove("Damage");restored.getCompound("tag").remove("Damage");
      h.assertTrue(f.player.getOffhandItem().getDamageValue()==0&&original.equals(restored)&&GrimoireData.insight(f.book)==10000-q.price()&&ArtifactRestoration.materials(f.player)==10-q.shards()&&result.startsWith("Artifact restored"),"Repair lost data or charged different terms");h.succeed();
   }
   @GameTest(template="empty") public static void restorationReplayCannotChargeAgain(GameTestHelper h){
      var f=fixture(h,true);var q=preview(f,10);restore(f,q,11);var paid=inventory(f);restore(f,q,12);h.assertTrue(paid.equals(inventory(f)),"Replay repeated payment or delivery");h.succeed();
   }
   @GameTest(template="empty") public static void changedDamageOrArtifactTagsInvalidateRestoration(GameTestHelper h){
      for(boolean tags:new boolean[]{false,true}){var f=fixture(h,true);var q=preview(f,10);if(tags)f.player.getOffhandItem().getOrCreateTag().putString("Changed","yes");else f.player.getOffhandItem().setDamageValue(f.player.getOffhandItem().getDamageValue()+1);var before=inventory(f);restore(f,q,11);h.assertTrue(before.equals(inventory(f)),"Changed artifact was charged/repaired");}h.succeed();
   }
   @GameTest(template="empty") public static void expiredRollbackAndWrongBookQuotesCannotCharge(GameTestHelper h){
      for(long tick:new long[]{9,611}){var f=fixture(h,true);var q=preview(f,10);var before=inventory(f);restore(f,q,tick);h.assertTrue(before.equals(inventory(f)),"Invalid-time quote charged");}
      var f=fixture(h,true);var q=preview(f,10);var before=inventory(f);ArtifactRestoration.restore(f.player,f.book,UUID.randomUUID(),q.token(),f.contracts,11);h.assertTrue(before.equals(inventory(f)),"Wrong book consumed resources");h.succeed();
   }
   @GameTest(template="empty") public static void missingMaterialsOrBalanceCannotPartiallyPay(GameTestHelper h){
      for(boolean funds:new boolean[]{false,true}){var f=fixture(h,true);var q=preview(f,10);if(funds)GrimoireData.setInsight(f.book,0);else f.player.getInventory().setItem(1,ItemStack.EMPTY);var before=inventory(f);restore(f,q,11);h.assertTrue(before.equals(inventory(f)),"Missing resources caused partial payment");}h.succeed();
   }
   @GameTest(template="empty") public static void restorationRejectsForeignUndamagedAndStackedGear(GameTestHelper h){
      var f=fixture(h,true);var foreign=new ItemStack(Items.DIAMOND_HELMET);foreign.setDamageValue(20);f.player.getInventory().setItem(40,foreign);h.assertTrue(!preview(f,10).quoted(),"Foreign armor authorized");
      var own=new ItemStack(ModItems.ELDRITCH_HELMET.get());f.player.getInventory().setItem(40,own);h.assertTrue(!preview(f,10).quoted(),"Undamaged item authorized");own.setDamageValue(20);own.setCount(2);h.assertTrue(!preview(f,10).quoted(),"Stacked artifact authorized");h.succeed();
   }
   @GameTest(template="empty") public static void restorationNeverConsumesNamedOrTaggedMaterials(GameTestHelper h){
      var f=fixture(h,true);f.player.getInventory().setItem(1,ItemStack.EMPTY);var shards=new ItemStack(Items.AMETHYST_SHARD,64);shards.setHoverName(Component.literal("Research keepsake"));f.player.getInventory().setItem(2,shards);var q=preview(f,10);var before=inventory(f);restore(f,q,11);
      h.assertTrue(q.quoted()&&q.available()==0&&before.equals(inventory(f)),"Named materials were consumed");h.succeed();
   }
   @GameTest(template="empty") public static void restorationPreservesCapabilityBearingShards(GameTestHelper h){
      var f=fixture(h,true);f.player.getInventory().setItem(1,ItemStack.EMPTY);
      var attached=new java.util.concurrent.atomic.AtomicBoolean();
      java.util.function.Consumer<net.minecraftforge.event.AttachCapabilitiesEvent<ItemStack>> listener=event->{
         if(event.getObject().is(Items.AMETHYST_SHARD)&&attached.compareAndSet(false,true)){
            event.addCapability(new ResourceLocation(ArcaneHorizons.MODID,"restoration_test"),new net.minecraftforge.common.capabilities.ICapabilitySerializable<CompoundTag>(){
               public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap,net.minecraft.core.Direction side){return net.minecraftforge.common.util.LazyOptional.empty();}
               public CompoundTag serializeNBT(){var data=new CompoundTag();data.putString("Research","preserve");return data;}
               public void deserializeNBT(CompoundTag data){}
            });
         }
      };
      net.minecraftforge.common.MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class,listener);
      try{
         var special=new ItemStack(Items.AMETHYST_SHARD,8);f.player.getInventory().setItem(2,special);
         special.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER); // Force lazy attachment; save alone retains only existing data.
         var serialized=special.save(new CompoundTag());
         h.assertTrue(attached.get()&&!special.hasTag()&&serialized.contains("ForgeCaps"),"Capability fixture missing its non-tag data: attached="+attached.get()+", data="+serialized);
         var q=preview(f,10);var before=inventory(f);restore(f,q,11);
         h.assertTrue(q.quoted()&&q.available()==0&&before.equals(inventory(f)),"Capability-bearing shards were consumed");
      }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(listener);}
      h.succeed();
   }
   @GameTest(template="empty") public static void restorationDebitsPlainMaterialsAcrossSlotsWithoutTouchingKeepsakes(GameTestHelper h){
      var f=fixture(h,true);f.player.getInventory().setItem(1,new ItemStack(Items.AMETHYST_SHARD));
      f.player.getInventory().setItem(4,new ItemStack(Items.AMETHYST_SHARD));
      var named=new ItemStack(Items.AMETHYST_SHARD,5);named.setHoverName(Component.literal("Keepsake"));f.player.getInventory().setItem(2,named);
      var keepsake=named.save(new CompoundTag());var q=preview(f,10);restore(f,q,11);
      h.assertTrue(q.quoted()&&q.shards()==2&&f.player.getInventory().getItem(1).isEmpty()&&f.player.getInventory().getItem(4).isEmpty()
         &&keepsake.equals(f.player.getInventory().getItem(2).save(new CompoundTag()))&&f.player.getOffhandItem().getDamageValue()==0,"Staged material debit lost or consumed the wrong shards");h.succeed();
   }
   @GameTest(template="empty") public static void restorationAcceptsMatchingDefaultCapabilityMaterials(GameTestHelper h){
      var f=fixture(h,true);
      java.util.function.Consumer<net.minecraftforge.event.AttachCapabilitiesEvent<ItemStack>> listener=event->{
         if(event.getObject().is(Items.AMETHYST_SHARD))event.addCapability(new ResourceLocation(ArcaneHorizons.MODID,"restoration_default_test"),new net.minecraftforge.common.capabilities.ICapabilitySerializable<CompoundTag>(){
            public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap,net.minecraft.core.Direction side){return net.minecraftforge.common.util.LazyOptional.empty();}
            public CompoundTag serializeNBT(){var data=new CompoundTag();data.putInt("Default",1);return data;}
            public void deserializeNBT(CompoundTag data){}
         });
      };
      net.minecraftforge.common.MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class,listener);
      try{
         var plain=new ItemStack(Items.AMETHYST_SHARD,8);plain.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER);
         f.player.getInventory().setItem(1,plain);var q=preview(f,10);restore(f,q,11);
         h.assertTrue(q.quoted()&&q.available()==8&&plain.getCount()==8-q.shards()&&f.player.getOffhandItem().getDamageValue()==0,"Matching default capabilities made plain materials unusable");
      }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(listener);}
      h.succeed();
   }
   @GameTest(template="empty") public static void restorationQuoteRefreshAndOtherOwnerInvalidateOldTokens(GameTestHelper h){
      var f=fixture(h,true);var q=preview(f,10);var current=preview(f,11);var other=fixture(h,true);var before=inventory(other);ArtifactRestoration.restore(other.player,other.book,other.id,current.token(),other.contracts,12);h.assertTrue(before.equals(inventory(other)),"Another actor spent a quote");
      before=inventory(f);restore(f,q,12);h.assertTrue(before.equals(inventory(f)),"Old refreshed token charged");h.succeed();
   }
   @GameTest(template="empty") public static void restorationFinancialOrResearchChangesPreventPayment(GameTestHelper h){
      var f=fixture(h,true);var q=preview(f,10);GrimoireData.root(f.book).putInt("Format",999);var before=inventory(f);restore(f,q,11);h.assertTrue(before.equals(inventory(f)),"Unsupported book changed");
      f=fixture(h,true);q=preview(f,10);var root=new CompoundTag();root.putInt("Version",99);before=inventory(f);ArtifactRestoration.restore(f.player,f.book,f.id,q.token(),ResearchContracts.load(root),11);h.assertTrue(before.equals(inventory(f)),"Unsupported research changed resources");h.succeed();
   }
   @GameTest(template="empty") public static void restorationCostCoversIncreasedSalvageAndRoundsMaterialsSafely(GameTestHelper h){
      var f=fixture(h,true);var before=RelicBuybackService.quote(f.player.getOffhandItem());var q=preview(f,10);restore(f,q,11);int gain=RelicBuybackService.quote(f.player.getOffhandItem())-before;
      h.assertTrue(q.price()>gain&&ArtifactRestoration.shards(1,100)==1&&ArtifactRestoration.shards(25,100)==1&&ArtifactRestoration.shards(26,100)==2&&ArtifactRestoration.shards(Integer.MAX_VALUE,Integer.MAX_VALUE)==4,"Unsafe restoration rounding or salvage profit");h.succeed();
   }
   @GameTest(template="empty") public static void restorationPacketsRoundTripAndRejectInventedAuthority(GameTestHelper h){
      var f=fixture(h,true);var q=preview(f,10);var snapshot=new ArtifactRestorationSnapshotPacket(f.id,UUID.randomUUID(),q);var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ArtifactRestorationSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(ArtifactRestorationSnapshotPacket.decode(b))&&b.readableBytes()==0,"Restoration quote changed on wire");b.clear();var request=new RequestArtifactRestorationPacket(f.id,UUID.randomUUID(),RequestArtifactRestorationPacket.Action.RESTORE,q.token());RequestArtifactRestorationPacket.encode(request,b);h.assertTrue(request.equals(RequestArtifactRestorationPacket.decode(b)),"Confirmation changed on wire");}finally{b.release();}
      h.assertTrue(!snapshot.matches(f.id,null)&&!snapshot.matches(f.id,UUID.randomUUID()),"Late response accepted");rejects(h,()->new RequestArtifactRestorationPacket(f.id,UUID.randomUUID(),RequestArtifactRestorationPacket.Action.REQUEST,q.token()));rejects(h,()->new RequestArtifactRestorationPacket(f.id,UUID.randomUUID(),RequestArtifactRestorationPacket.Action.RESTORE,ArtifactRestoration.NONE));
      rejects(h,()->new ArtifactRestoration.Report(UUID.randomUUID(),ResourceLocation.tryParse("minecraft:air"),"",0,0,0,0,0,0,true,""));h.succeed();
   }
}
