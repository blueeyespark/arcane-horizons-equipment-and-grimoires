package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PracticalTrialsGameTests{
   private static ResourceLocation id(String value){return ResourceLocation.tryParse(value);}
   private static PracticalTrials.Proof proof(String creature,long tick){return new PracticalTrials.Proof(UUID.randomUUID(),id(creature),id("irons_spellbooks:firebolt"),tick);}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid practical trial authority accepted");}
   private record Fixture(FakePlayer player,UUID book,PracticalTrials data){}
   private static Fixture fixture(GameTestHelper h,boolean enroll){
      UUID owner=UUID.randomUUID(),bookId=UUID.randomUUID();var player=new FakePlayer(h.getLevel(),new GameProfile(owner,"Trial"+owner.toString().substring(0,8)));
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,bookId);player.getInventory().setItem(0,book);
      var data=PracticalTrials.get(h.getLevel());if(enroll)data.accept(owner,0,h.getLevel().getGameTime());return new Fixture(player,bookId,data);
   }
   private static LivingEntity target(GameTestHelper h,EntityType<?> type){
      var target=(LivingEntity)type.create(h.getLevel());target.moveTo(h.absolutePos(net.minecraft.core.BlockPos.ZERO).getX()+0.5,h.getLevel().getMaxBuildHeight()-20,h.absolutePos(net.minecraft.core.BlockPos.ZERO).getZ()+0.5);h.getLevel().addFreshEntity(target);return target;
   }
   private static SpellDamageSource source(Fixture f){return SpellDamageSource.source(f.player,SpellRegistry.getSpell(id("irons_spellbooks:firebolt")));}
   private static void drain(GameTestHelper h){PracticalTrialEvents.onTick(new TickEvent.ServerTickEvent(TickEvent.Phase.END,()->true,h.getLevel().getServer()));}
   @GameTest(template="empty") public static void practicalTrialsRequireExplicitEnrollmentAndPostEnrollmentEvidence(GameTestHelper h){
      var data=new PracticalTrials();UUID owner=UUID.randomUUID();h.assertTrue(!data.recordDefeat(owner,proof("minecraft:zombie",10)),"Unenrolled proof credited");data.accept(owner,0,20);
      h.assertTrue(!data.recordDefeat(owner,proof("minecraft:zombie",19))&&data.view(owner).proofs().isEmpty(),"Pre-enrollment evidence credited");h.assertTrue(data.recordDefeat(owner,proof("minecraft:zombie",20)),"Current accepted evidence rejected");h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialsStaleAcceptCannotResetEnrollment(GameTestHelper h){
      var data=new PracticalTrials();UUID owner=UUID.randomUUID();data.accept(owner,0,20);var before=data.save(new CompoundTag());data.accept(owner,0,30);data.accept(owner,1,40);
      h.assertTrue(before.equals(data.save(new CompoundTag()))&&data.view(owner).acceptedAt()==20,"Repeated acceptance reset trial");h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialsRequireThreeDistinctVictimsAndTypes(GameTestHelper h){
      var data=new PracticalTrials();UUID owner=UUID.randomUUID();data.accept(owner,0,10);var first=proof("minecraft:zombie",11);data.recordDefeat(owner,first);
      h.assertTrue(!data.recordDefeat(owner,first)&&!data.recordDefeat(owner,proof("minecraft:zombie",12))&&!data.recordDefeat(owner,new PracticalTrials.Proof(first.victim(),id("minecraft:spider"),first.spell(),12)),"Duplicate victim or species inflated proof");
      data.recordDefeat(owner,proof("minecraft:spider",13));data.recordDefeat(owner,proof("minecraft:skeleton",14));var done=data.view(owner);
      h.assertTrue(done.phase()==PracticalTrials.Phase.COMPLETE&&done.revision()==4&&!data.recordDefeat(owner,proof("minecraft:creeper",15)),"Three-type completion did not freeze bounded evidence");h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialsSaveReloadAndPlayerIsolation(GameTestHelper h){
      var data=new PracticalTrials();UUID owner=UUID.randomUUID(),other=UUID.randomUUID();data.accept(owner,0,10);data.recordDefeat(owner,proof("minecraft:zombie",11));
      var loaded=PracticalTrials.load(data.save(new CompoundTag()));h.assertTrue(!loaded.readOnly()&&loaded.view(owner).equals(data.view(owner))&&loaded.view(other).phase()==PracticalTrials.Phase.NOT_STARTED,"Trial persistence leaked or lost evidence");h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialsRejectRollbackAndNonmonotonicSavedProofs(GameTestHelper h){
      var data=new PracticalTrials();UUID owner=UUID.randomUUID();data.accept(owner,0,10);data.recordDefeat(owner,proof("minecraft:zombie",20));var before=data.save(new CompoundTag());
      h.assertTrue(!data.recordDefeat(owner,proof("minecraft:spider",19))&&before.equals(data.save(new CompoundTag())),"Rollback evidence advanced trial");
      h.assertTrue(data.recordDefeat(owner,proof("minecraft:spider",20)),"Same-tick distinct outcome was rejected");
      var root=data.save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Proofs",Tag.TAG_COMPOUND).getCompound(1).putLong("Tick",19);
      var loaded=PracticalTrials.load(root);h.assertTrue(loaded.readOnly()&&root.equals(loaded.save(new CompoundTag())),"Nonmonotonic saved proofs exposed progress");h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialsPreserveUnknownAndMalformedSchemas(GameTestHelper h){
      var original=new PracticalTrials();UUID owner=UUID.randomUUID();original.accept(owner,0,10);original.recordDefeat(owner,proof("minecraft:zombie",11));
      for(boolean future:new boolean[]{false,true}){
         var root=original.save(new CompoundTag());if(future)root.putInt("Version",99);else root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Proofs",Tag.TAG_COMPOUND).getCompound(0).putString("Unknown","preserve");
         var loaded=PracticalTrials.load(root);loaded.accept(owner,0,20);loaded.recordDefeat(owner,proof("minecraft:spider",21));
         h.assertTrue(loaded.readOnly()&&loaded.view(owner).phase()==PracticalTrials.Phase.UNAVAILABLE&&root.equals(loaded.save(new CompoundTag())),"Unsupported proof exposed or overwritten");
      }h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialsRejectMalformedProofsAndInconsistentCompletion(GameTestHelper h){
      rejects(h,()->new PracticalTrials.Proof(PracticalTrials.NONE,id("minecraft:zombie"),id("irons_spellbooks:firebolt"),0));
      rejects(h,()->new PracticalTrials.Proof(UUID.randomUUID(),id("minecraft:zombie"),id("irons_spellbooks:firebolt"),-1));
      rejects(h,()->new PracticalTrials.View(1,PracticalTrials.Phase.COMPLETE,0,List.of()));
      rejects(h,()->new PracticalTrials.View(0,PracticalTrials.Phase.UNAVAILABLE,0,List.of(proof("minecraft:zombie",1))));h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialsOwnerCapacityRejectsWithoutEviction(GameTestHelper h){
      var data=new PracticalTrials();UUID first=UUID.randomUUID();data.accept(first,0,10);for(int i=1;i<PracticalTrials.MAX_PLAYERS;i++)data.accept(UUID.randomUUID(),0,10);
      var before=data.save(new CompoundTag());data.accept(UUID.randomUUID(),0,20);h.assertTrue(before.equals(data.save(new CompoundTag()))&&data.view(first).phase()==PracticalTrials.Phase.ACTIVE,"Capacity evicted accepted trial");h.succeed();
   }
   @GameTest(template="empty") public static void practicalNativeSpellDeathIsDeferredAndConfirmed(GameTestHelper h){
      var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);boolean hit=victim.hurt(source(f),10000);
      h.assertTrue(hit&&f.data.view(f.player.getUUID()).proofs().isEmpty(),"Native hurt failed or pre-death event immediately credited");drain(h);
      var view=f.data.view(f.player.getUUID());h.assertTrue(view.proofs().size()==1&&view.proofs().get(0).victim().equals(victim.getUUID())&&view.proofs().get(0).spell().equals(id("irons_spellbooks:firebolt")),"Actual attributed spell defeat was not confirmed");h.succeed();
   }
   @GameTest(template="empty") public static void practicalGenericWeaponDeathCannotBecomeSpellEvidence(GameTestHelper h){
      var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);victim.hurt(f.player.damageSources().playerAttack(f.player),10000);drain(h);
      h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Generic weapon death counted as practical spell mastery");h.succeed();
   }
   @GameTest(template="empty") public static void practicalCanceledAndRevivedDeathsDoNotCredit(GameTestHelper h){
      for(boolean canceled:new boolean[]{false,true}){
         var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);victim.setHealth(0);var event=new LivingDeathEvent(victim,source(f));PracticalTrialEvents.onDeath(event);
         if(canceled)event.setCanceled(true);else victim.setHealth(1);drain(h);h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Canceled/revived target credited");
      }h.succeed();
   }
   @GameTest(template="empty") public static void practicalDeathRequiresSameOwnedBookThroughConfirmation(GameTestHelper h){
      for(boolean persistent:new boolean[]{false,true}){
         var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);victim.hurt(source(f),10000);var replacement=new ItemStack(ModItems.MASTER_GRIMOIRE.get());if(persistent)GrimoireData.persistBookId(replacement,UUID.randomUUID());f.player.getInventory().setItem(0,replacement);drain(h);
         h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Replacing supplying book retained delayed proof authority");
      }h.succeed();
   }
   @GameTest(template="empty") public static void practicalReplacedCreatureCannotReceiveOriginalDeathProof(GameTestHelper h){
      var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);victim.setHealth(0);PracticalTrialEvents.onDeath(new LivingDeathEvent(victim,source(f)));UUID victimId=victim.getUUID();victim.remove(Entity.RemovalReason.KILLED);
      var replacement=EntityType.ZOMBIE.create(h.getLevel());replacement.setUUID(victimId);replacement.moveTo(victim.getX(),victim.getY(),victim.getZ());boolean added=h.getLevel().addFreshEntity(replacement);
      h.assertTrue(added&&h.getLevel().getEntity(victimId)==replacement,"Replacement fixture did not own victim UUID");drain(h);
      h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"A live replacement left removed-original proof authoritative");h.succeed();
   }
   @GameTest(template="empty") public static void practicalNeverLoadedSyntheticDeathCannotCredit(GameTestHelper h){
      var f=fixture(h,true);var victim=EntityType.ZOMBIE.create(h.getLevel());victim.setHealth(0);PracticalTrialEvents.onDeath(new LivingDeathEvent(victim,source(f)));victim.remove(Entity.RemovalReason.KILLED);drain(h);
      h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Never-loaded synthetic removed target credited");h.succeed();
   }
   @GameTest(template="empty") public static void practicalLogoutInvalidatesPendingNativeEvidence(GameTestHelper h){
      var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);victim.hurt(source(f),10000);
      PracticalTrialEvents.onLogout(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(f.player));drain(h);
      h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Logged-out actor retained pending evidence");h.succeed();
   }
   @GameTest(template="empty") public static void practicalUnenrolledAndFriendlyTargetsCannotCredit(GameTestHelper h){
      var f=fixture(h,false);var victim=target(h,EntityType.ZOMBIE);victim.hurt(source(f),10000);drain(h);h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Unenrolled death credited");
      var enrolled=fixture(h,true);var cow=target(h,EntityType.COW);cow.hurt(source(enrolled),10000);drain(h);h.assertTrue(enrolled.data.view(enrolled.player.getUUID()).proofs().isEmpty(),"Friendly creature credited");h.succeed();
   }
   @GameTest(template="empty") public static void practicalPacketsRoundTripAndRejectClientAuthority(GameTestHelper h){
      var data=new PracticalTrials();UUID owner=UUID.randomUUID(),book=UUID.randomUUID();data.accept(owner,0,0);data.recordDefeat(owner,proof("minecraft:zombie",1));
      var snapshot=new PracticalTrialsSnapshotPacket(book,UUID.randomUUID(),data.view(owner),"verified");var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{PracticalTrialsSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(PracticalTrialsSnapshotPacket.decode(b))&&b.readableBytes()==0,"Trial snapshot changed on wire");b.clear();var request=new RequestPracticalTrialsPacket(book,UUID.randomUUID(),RequestPracticalTrialsPacket.Action.ACCEPT,0);RequestPracticalTrialsPacket.encode(request,b);h.assertTrue(request.equals(RequestPracticalTrialsPacket.decode(b))&&b.readableBytes()==0,"Enrollment changed on wire");}finally{b.release();}
      h.assertTrue(!snapshot.matches(book,null)&&!snapshot.matches(book,UUID.randomUUID()),"Late reply matched");rejects(h,()->new RequestPracticalTrialsPacket(book,UUID.randomUUID(),RequestPracticalTrialsPacket.Action.REQUEST,1));rejects(h,()->new RequestPracticalTrialsPacket(book,UUID.randomUUID(),RequestPracticalTrialsPacket.Action.ACCEPT,-1));h.succeed();
   }
   @GameTest(template="empty") public static void practicalCompactReportStaysAboveFooter(GameTestHelper h){
      for(int width:new int[]{260,320,650})for(int height:new int[]{220,242,390}){var layout=PracticalTrialLayout.of(width,height);h.assertTrue(layout.supported()&&76+(layout.rows()-1)*11+9<=height-52,"Trial report overlaps footer");}
      h.assertTrue(!PracticalTrialLayout.of(259,390).supported()&&!PracticalTrialLayout.of(650,219).supported(),"Unsafe compact trial controls enabled");h.succeed();
   }
}
