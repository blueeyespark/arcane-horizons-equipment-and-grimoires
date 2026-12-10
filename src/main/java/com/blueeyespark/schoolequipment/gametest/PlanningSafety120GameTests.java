package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;
import static com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlanningSafety120GameTests{
   private record Fixture(ItemStack book,UUID plan){}
   private static Fixture fixture(GameTestHelper h){
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());
      var player=h.makeMockPlayer();h.assertTrue(change(player,book,0,Action.CREATE,NONE,"Safe plan",0).success(),"Plan fixture unavailable");var id=list(book).get(0).id();
      h.assertTrue(change(player,book,revision(book),Action.ADD_ITEM,id,"minecraft:stone",3).success(),"Item fixture unavailable");return new Fixture(book,id);
   }
   private static CompoundTag data(ItemStack book){return book.getTag().getCompound(GrimoireData.ROOT).getCompound("BuildPlanning");}
   private static CompoundTag plan(ItemStack book){return data(book).getList("Plans",Tag.TAG_COMPOUND).getCompound(0);}
   private static CompoundTag target(ItemStack book){return plan(book).getList("Targets",Tag.TAG_COMPOUND).getCompound(0);}
   private static void preserved(GameTestHelper h,Fixture f){
      var before=f.book.save(new CompoundTag());var progress=BuildPlanProgress.snapshot(h.makeMockPlayer(),f.book);
      h.assertTrue(!supported(f.book)&&list(f.book).isEmpty()&&progress.readOnly()&&progress.plans().isEmpty(),"Unsupported source exposed partial plan evidence");
      for(var action:Action.values())change(h.makeMockPlayer(),f.book,revision(f.book),action,f.plan,"Replacement",1);
      h.assertTrue(before.equals(f.book.save(new CompoundTag())),"Unsupported planning state changed during read or mutation");
   }
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Malformed planning wire authority accepted");}
   @GameTest(template="empty") public static void planningUnicodeNamesUseWriterEquality(GameTestHelper h){
      var f=fixture(h);var player=h.makeMockPlayer();
      h.assertTrue(change(player,f.book,revision(f.book),Action.RENAME,f.plan,"\u0130",0).success(),"First Unicode name rejected");
      h.assertTrue(change(player,f.book,revision(f.book),Action.CREATE,NONE,"i\u0307",0).success()&&supported(f.book)&&list(f.book).size()==2,"Distinct writer-valid Unicode names invalidated existing plans");h.succeed();
   }
   @GameTest(template="empty") public static void planningAbsentAndValidUnversionedStorageStayReadOnlyOnInspection(GameTestHelper h){
      var fresh=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var before=fresh.save(new CompoundTag());h.assertTrue(supported(fresh)&&list(fresh).isEmpty()&&before.equals(fresh.save(new CompoundTag())),"Fresh inspection wrote planning state");
      var f=fixture(h);var saved=f.book.save(new CompoundTag());h.assertTrue(supported(f.book)&&!data(f.book).contains("Version")&&list(ItemStack.of(saved)).equals(list(f.book))&&saved.equals(f.book.save(new CompoundTag())),"Valid unversioned state was migrated or lost");h.succeed();
   }
   @GameTest(template="empty") public static void planningUnknownRootPlanAndTargetFieldsCannotBeRewritten(GameTestHelper h){
      for(int location=0;location<3;location++){var f=fixture(h);(location==0?data(f.book):location==1?plan(f.book):target(f.book)).putString("FutureField","retain exactly");preserved(h,f);}h.succeed();
   }
   @GameTest(template="empty") public static void planningFutureVersionAndMalformedParentTypesArePreserved(GameTestHelper h){
      for(int variant=0;variant<6;variant++){
         var f=fixture(h);var root=f.book.getTag().getCompound(GrimoireData.ROOT);
         switch(variant){case 0->data(f.book).putInt("Version",99);case 1->root.putString("BuildPlanning","opaque");case 2->f.book.getTag().putString(GrimoireData.ROOT,"opaque root");case 3->root.putString("Format","future");case 4->root.putString("Revision","future");default->root.putInt("Revision",-1);}
         preserved(h,f);
      }h.succeed();
   }
   @GameTest(template="empty") public static void planningMalformedRequiredFieldTypesArePreserved(GameTestHelper h){
      for(int variant=0;variant<8;variant++){var f=fixture(h);
         switch(variant){case 0->data(f.book).putString("Revision","2");case 1->data(f.book).putString("Plans","opaque");case 2->data(f.book).putString("Pinned","not uuid");case 3->plan(f.book).putInt("Name",3);case 4->plan(f.book).putString("Targets","opaque");case 5->target(f.book).putString("Amount","3");case 6->target(f.book).putString("Kind","FUTURE");default->target(f.book).putString("Id","stone");}
         preserved(h,f);
      }h.succeed();
   }
   @GameTest(template="empty") public static void planningMalformedNamesAndAmountsArePreserved(GameTestHelper h){
      for(String name:List.of("", " padded ","duplicate\ncontrol","bad\u00a7color","x".repeat(33),"bad\uD800")){var f=fixture(h);plan(f.book).putString("Name",name);preserved(h,f);}
      for(int amount:new int[]{-1,0,65,Integer.MAX_VALUE}){var f=fixture(h);target(f.book).putInt("Amount",amount);preserved(h,f);}h.succeed();
   }
   @GameTest(template="empty") public static void planningDuplicateIdentityNameAndTargetRowsArePreserved(GameTestHelper h){
      for(int variant=0;variant<3;variant++){var f=fixture(h);
         if(variant==2)plan(f.book).getList("Targets",Tag.TAG_COMPOUND).add(target(f.book).copy());
         else{var duplicate=plan(f.book).copy();if(variant==1)duplicate.putUUID("Id",UUID.randomUUID());data(f.book).getList("Plans",Tag.TAG_COMPOUND).add(duplicate);}
         preserved(h,f);
      }h.succeed();
   }
   @GameTest(template="empty") public static void planningDanglingPinsAndUpgradeReferencesArePreserved(GameTestHelper h){
      var f=fixture(h);data(f.book).putUUID("Pinned",UUID.randomUUID());preserved(h,f);
      f=fixture(h);var t=target(f.book);t.putString("Kind","UPGRADE");t.putString("Orb","missing_provider:orb");preserved(h,f);h.succeed();
   }
   @GameTest(template="empty") public static void planningOverCapacityListsCannotBeSilentlyTruncated(GameTestHelper h){
      var f=fixture(h);var plans=data(f.book).getList("Plans",Tag.TAG_COMPOUND);for(int i=1;i<=MAX_PLANS;i++){var row=plan(f.book).copy();row.putUUID("Id",UUID.randomUUID());row.putString("Name","Other "+i);plans.add(row);}preserved(h,f);
      f=fixture(h);var targets=plan(f.book).getList("Targets",Tag.TAG_COMPOUND);for(int i=1;i<=MAX_TARGETS;i++){var row=target(f.book).copy();row.putString("Id","missing_provider:item_"+i);targets.add(row);}preserved(h,f);h.succeed();
   }
   @GameTest(template="empty") public static void planningRemovedProvidersRemainReferencesAcrossEdits(GameTestHelper h){
      var f=fixture(h);target(f.book).putString("Id","missing_provider:artifact");h.assertTrue(supported(f.book),"Removed provider made reference schema invalid");
      h.assertTrue(change(h.makeMockPlayer(),f.book,revision(f.book),Action.RENAME,f.plan,"Renamed",0).success()&&list(f.book).get(0).targets().get(0).id().equals(ResourceLocation.tryParse("missing_provider:artifact")),"Reference edit erased missing provider");
      var row=BuildPlanProgress.snapshot(h.makeMockPlayer(),f.book).plans().get(0).rows().get(0);h.assertTrue(!row.available()&&!row.ready(),"Missing provider was falsely ready");h.succeed();
   }
   @GameTest(template="empty") public static void planningRevisionOverflowNeverWrapsEitherCounter(GameTestHelper h){
      for(boolean bookRevision:new boolean[]{false,true}){var f=fixture(h);(bookRevision?f.book.getTag().getCompound(GrimoireData.ROOT):data(f.book)).putInt("Revision",Integer.MAX_VALUE);var before=f.book.save(new CompoundTag());
         h.assertTrue(!change(h.makeMockPlayer(),f.book,revision(f.book),Action.RENAME,f.plan,"Overflow",0).success()&&before.equals(f.book.save(new CompoundTag())),"Planning counter wrapped or mutated");
      }h.succeed();
   }
   @GameTest(template="empty") public static void planningIdenticalEditsDoNotConsumeRevisions(GameTestHelper h){
      var f=fixture(h);var before=f.book.save(new CompoundTag());var player=h.makeMockPlayer();
      h.assertTrue(change(player,f.book,revision(f.book),Action.RENAME,f.plan,"Safe plan",0).success()&&change(player,f.book,revision(f.book),Action.ADD_ITEM,f.plan,"minecraft:stone",3).success()&&before.equals(f.book.save(new CompoundTag())),"No-op edits changed revision/data");h.succeed();
   }
   @GameTest(template="empty") public static void planningProviderFailureWithholdsCountsWithoutChangingBook(GameTestHelper h){
      var f=fixture(h);var unsafe=new AtomicBoolean();var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"PlanSafety")){
         @Override public net.minecraft.world.entity.player.Inventory getInventory(){if(unsafe.get())throw new IllegalStateException("planning fixture");return super.getInventory();}
      };var before=f.book.save(new CompoundTag());unsafe.set(true);
      try{var snapshot=BuildPlanProgress.snapshot(actor,f.book);h.assertTrue(snapshot.readOnly()&&snapshot.plans().isEmpty()&&before.equals(f.book.save(new CompoundTag())),"Provider failure became zero inventory evidence");}finally{unsafe.set(false);}h.succeed();
   }
   @GameTest(template="empty") public static void planningInspectorsDoNotUsePartiallyDecodedTargets(GameTestHelper h){
      var f=fixture(h);data(f.book).putString("FutureField","preserve");var before=f.book.save(new CompoundTag());
      var item=EquipmentPlanning.inspectTarget(h.makeMockPlayer(),f.book,f.plan,0,0,0,-1);var spell=SpellPlanGuide.inspect(h.makeMockPlayer(),f.book,f.plan,0,0);
      h.assertTrue(item.details().stream().anyMatch(line->line.contains("read-only"))&&spell.lines().stream().anyMatch(line->line.contains("read-only"))&&before.equals(f.book.save(new CompoundTag())),"Inspector authorized unsupported selected target");h.succeed();
   }
   @GameTest(template="empty") public static void planningUnavailableRepliesConsumeExactRequestDespiteLowerRevision(GameTestHelper h){
      var f=fixture(h);UUID request=UUID.randomUUID();var packet=new BuildPlanSnapshotPacket(GrimoireData.bookId(f.book),request,BuildPlanProgress.unavailable(),"Preserved read-only");var wire=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{BuildPlanSnapshotPacket.encode(packet,wire);var decoded=BuildPlanSnapshotPacket.decode(wire);h.assertTrue(decoded.equals(packet)&&wire.readableBytes()==0&&decoded.matches(packet.bookId(),request,100)&&!decoded.matches(packet.bookId(),UUID.randomUUID(),0)&&!decoded.matches(UUID.randomUUID(),request,0),"Unavailable planning reply lost correlation or failed to clear pending");}finally{wire.release();}
      rejects(h,()->new BuildPlanProgress.Snapshot(1,NONE,List.of(),true));rejects(h,()->new ManageBuildPlanPacket(NONE,request,0,Action.REQUEST,NONE,"",0));h.succeed();
   }
}
