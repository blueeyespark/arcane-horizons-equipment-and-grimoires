package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.events.SpellHealEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SupportLessons144GameTests {
   private static ResourceLocation id(String value){return ResourceLocation.tryParse(value);}
   private record Fixture(FakePlayer actor,UUID book,List<Entity> spawned){}
   private static Fixture fixture(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SupportLesson")){@Override public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source){return false;}};
      try{net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(net.minecraft.server.level.ServerPlayer.class,actor,0,"f_8921_");}catch(RuntimeException failure){throw new IllegalStateException("Cannot configure a damageable test player",failure);}
      UUID book=UUID.randomUUID();var stack=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(stack,book);actor.getInventory().setItem(0,stack);
      var pos=h.absolutePos(BlockPos.ZERO).atY(h.getLevel().getMaxBuildHeight()-24);
      for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){h.getLevel().setBlock(pos.offset(x,-1,z),Blocks.STONE.defaultBlockState(),3);for(int y=0;y<3;y++)h.getLevel().setBlock(pos.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);}
      actor.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);return new Fixture(actor,book,new ArrayList<>());
   }
   private static void close(Fixture f){SupportLessonEvents.logout(new PlayerEvent.PlayerLoggedOutEvent(f.actor));f.spawned.forEach(Entity::discard);}
   private static SupportLessons data(Fixture f,SupportLessons.Kind kind){return SupportLessons.get(f.actor.serverLevel(),kind);}
   private static SupportLessons.View view(Fixture f,SupportLessons.Kind kind){return data(f,kind).view(f.actor.getUUID());}
   private static void enroll(Fixture f,SupportLessons.Kind kind){data(f,kind).accept(f.actor.getUUID(),0,f.actor.level().getGameTime());}
   private static void cast(Fixture f,String name){SpellRegistry.getSpell(id("irons_spellbooks:"+name)).onCast(f.actor.level(),name.equals("heal")?3:1,f.actor,CastSource.SPELLBOOK,MagicData.getPlayerMagicData(f.actor));}
   private static LivingEntity spawn(GameTestHelper h,Fixture f,EntityType<? extends LivingEntity> type){var target=type.create(h.getLevel());target.moveTo(f.actor.getX()+1,f.actor.getY(),f.actor.getZ(),0,0);h.assertTrue(h.getLevel().addFreshEntity(target),"Recipient/attacker not loaded");f.spawned.add(target);return target;}
   private static void heal(Fixture f,LivingEntity target,float amount){MinecraftForge.EVENT_BUS.post(new SpellHealEvent(f.actor,target,amount,SpellRegistry.getSpell(id("irons_spellbooks:heal")).getSchoolType()));target.heal(amount);}
   private static void finish(GameTestHelper h){SupportLessonEvents.finishTick(h.getLevel().getServer());}
   private static void attack(GameTestHelper h,Fixture f,LivingEntity enemy){f.actor.invulnerableTime=0;f.actor.setHealth(f.actor.getMaxHealth());float before=f.actor.getHealth();h.assertTrue(f.actor.hurt(f.actor.damageSources().mobAttack(enemy),6)&&f.actor.getHealth()<before,"Actual hostile damage did not resolve");}
   private static SupportLessons.Proof proof(int n,long tick){return new SupportLessons.Proof(new UUID(1,n+1),id("test:creature"+n),id("irons_spellbooks:holy"),tick,4);}
   private static void rejects(GameTestHelper h,Runnable r){boolean rejected=false;try{r.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Malformed support evidence accepted");}
   @GameTest(template="empty") public static void healerUsesActualNativeCastAndDurableEnrollment(GameTestHelper h){
      var f=fixture(h);try{f.actor.setHealth(1);cast(f,"heal");finish(h);h.assertTrue(view(f,SupportLessons.Kind.HEALER).phase()==SupportLessons.Phase.NOT_STARTED,"Unenrolled native heal allocated progress");enroll(f,SupportLessons.Kind.HEALER);f.actor.setHealth(1);float before=f.actor.getHealth();cast(f,"heal");float restored=f.actor.getHealth()-before;h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Heal credited before confirmation");finish(h);
         var v=view(f,SupportLessons.Kind.HEALER);h.assertTrue(v.proofs().size()==1&&v.proofs().get(0).source().equals(SpellRegistry.getSpell(id("irons_spellbooks:heal")).getSchoolType().getId())&&v.proofs().get(0).amount()>=4,"Actual native healing did not supply durable school/HP evidence: restored="+restored+", view="+v+", max="+f.actor.getMaxHealth());
         var reloaded=SupportLessons.load(data(f,SupportLessons.Kind.HEALER).save(new CompoundTag()));h.assertTrue(reloaded.view(f.actor.getUUID()).equals(v),"Reload lost healer evidence");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void healerRequiresMeaningfulMissingHealthAndDistinctNonHostileTypes(GameTestHelper h){
      var f=fixture(h);try{enroll(f,SupportLessons.Kind.HEALER);var cow=spawn(h,f,EntityType.COW);cow.setHealth(cow.getMaxHealth()-1);heal(f,cow,4);finish(h);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Tiny missing-health repair advanced practical lesson");
         cow.setHealth(1);heal(f,cow,1);finish(h);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Trivial restoration advanced practical lesson");
         for(var type:List.of(EntityType.COW,EntityType.PIG,EntityType.SHEEP)){var target=spawn(h,f,type);target.setHealth(1);heal(f,target,4);finish(h);}
         var v=view(f,SupportLessons.Kind.HEALER);h.assertTrue(v.phase()==SupportLessons.Phase.COMPLETE&&v.proofs().size()==3,"Three distinct real support outcomes did not complete lesson");var saved=data(f,SupportLessons.Kind.HEALER).save(new CompoundTag());
         data(f,SupportLessons.Kind.HEALER).accept(f.actor.getUUID(),v.revision(),f.actor.level().getGameTime());h.assertTrue(saved.equals(data(f,SupportLessons.Kind.HEALER).save(new CompoundTag())),"Completed lesson could be reset through enrollment");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void repeatedTypeHostileHealingAndGenericHealingDoNotAdvanceLesson(GameTestHelper h){
      var f=fixture(h);try{enroll(f,SupportLessons.Kind.HEALER);var hostile=spawn(h,f,EntityType.ZOMBIE);hostile.setHealth(1);heal(f,hostile,4);finish(h);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Healing a hostile advanced support lesson");
         var cow=spawn(h,f,EntityType.COW);cow.setHealth(1);cow.heal(4);finish(h);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Generic heal became native spell evidence");
         for(int i=0;i<2;i++){var target=spawn(h,f,EntityType.COW);target.setHealth(1);heal(f,target,4);finish(h);}h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().size()==1,"Repeated creature type farmed lesson completion");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void healerDropsCanceledMixedLostBookAndUnloadedRecipientEvidence(GameTestHelper h){
      var f=fixture(h);java.util.function.Consumer<LivingHealEvent> cancel=e->{if(e.getEntity()==f.actor)e.setCanceled(true);};
      try{enroll(f,SupportLessons.Kind.HEALER);f.actor.setHealth(1);MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST,cancel);cast(f,"heal");finish(h);MinecraftForge.EVENT_BUS.unregister(cancel);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Canceled heal counted");
         f.actor.setHealth(1);heal(f,f.actor,4);f.actor.heal(1);finish(h);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Mixed healing window counted");
         f.actor.setHealth(1);cast(f,"heal");var book=f.actor.getInventory().getItem(0);f.actor.getInventory().setItem(0,ItemStack.EMPTY);finish(h);f.actor.getInventory().setItem(0,book);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Lost identified book retained proof");
         var cow=spawn(h,f,EntityType.COW);cow.setHealth(1);heal(f,cow,4);cow.discard();finish(h);h.assertTrue(view(f,SupportLessons.Kind.HEALER).proofs().isEmpty(),"Unloaded target became durable evidence");
      }finally{MinecraftForge.EVENT_BUS.unregister(cancel);close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void nativeOakskinCastAndActualHostileHitSupplyWardenEvidence(GameTestHelper h){
      var f=fixture(h);try{enroll(f,SupportLessons.Kind.WARDEN);cast(f,"oakskin");var enemy=spawn(h,f,EntityType.ZOMBIE);attack(h,f,enemy);h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"Defense credited before real hit confirmation");finish(h);
         var v=view(f,SupportLessons.Kind.WARDEN);h.assertTrue(v.proofs().size()==1&&v.proofs().get(0).source().equals(SupportLessonEvents.OAKSKIN)&&v.proofs().get(0).amount()>0,"Actual native Oakskin reduction was not retained");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void potionBuffAndCanceledHostileHitDoNotProveOwnedDefensiveCast(GameTestHelper h){
      var f=fixture(h);java.util.function.Consumer<LivingHurtEvent> cancel=e->{if(e.getEntity()==f.actor)e.setCanceled(true);};
      try{enroll(f,SupportLessons.Kind.WARDEN);f.actor.addEffect(new MobEffectInstance(MobEffectRegistry.OAKSKIN.get(),1200,0));var enemy=spawn(h,f,EntityType.ZOMBIE);attack(h,f,enemy);finish(h);h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"Potion-granted native buff became owned cast evidence");
         cast(f,"oakskin");MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST,cancel);f.actor.invulnerableTime=0;f.actor.hurt(f.actor.damageSources().mobAttack(enemy),6);finish(h);h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"Canceled attack became defense proof");
      }finally{MinecraftForge.EVENT_BUS.unregister(cancel);close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void wardenRequiresDistinctRealAttacksAndDoesNotChangeNativeProgress(GameTestHelper h){
      var f=fixture(h);try{enroll(f,SupportLessons.Kind.WARDEN);
         for(var type:List.of(EntityType.ZOMBIE,EntityType.SKELETON,EntityType.CREEPER)){cast(f,"oakskin");var enemy=spawn(h,f,type);attack(h,f,enemy);finish(h);}
         h.assertTrue(view(f,SupportLessons.Kind.WARDEN).phase()==SupportLessons.Phase.COMPLETE&&view(f,SupportLessons.Kind.HEALER).phase()==SupportLessons.Phase.NOT_STARTED,"Distinct defensive attacks did not complete their independent lesson");
         h.assertTrue(PracticalTrials.get(h.getLevel()).view(f.actor.getUUID()).phase()==PracticalTrials.Phase.NOT_STARTED,"Support evidence altered Finisher enrollment");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void wardenRejectsAmbiguousHitsAndMissingBookAtConfirmation(GameTestHelper h){
      var f=fixture(h);try{enroll(f,SupportLessons.Kind.WARDEN);cast(f,"oakskin");var enemy=spawn(h,f,EntityType.ZOMBIE);attack(h,f,enemy);f.actor.heal(1);finish(h);h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"Mixed healing/damage counted defense");
         cast(f,"oakskin");attack(h,f,enemy);f.actor.getInventory().setItem(0,ItemStack.EMPTY);finish(h);h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"Missing book retained defensive evidence");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void supportStorageRetainsEnrollmentChronologyAndDistinctness(GameTestHelper h){
      var data=new SupportLessons();UUID owner=UUID.randomUUID();data.accept(owner,0,10);h.assertTrue(!data.recordOutcome(owner,proof(0,9))&&data.recordOutcome(owner,proof(0,10))&&!data.recordOutcome(owner,proof(0,11)),"Enrollment time/subject dedup failed");
      var repeatType=new SupportLessons.Proof(UUID.randomUUID(),proof(0,10).creature(),id("irons_spellbooks:holy"),11,4);h.assertTrue(!data.recordOutcome(owner,repeatType)&&data.recordOutcome(owner,proof(1,11))&&data.recordOutcome(owner,proof(2,12)),"Distinctness or chronological completion failed");var encoded=data.save(new CompoundTag());h.assertTrue(SupportLessons.load(encoded).view(owner).equals(data.view(owner))&&!data.recordOutcome(owner,proof(3,13)),"Reload/replay changed completion");h.succeed();
   }
   @GameTest(template="empty") public static void nativeReductionWithoutAnActualAttackDoesNotCompleteDefense(GameTestHelper h){
      var f=fixture(h);try{enroll(f,SupportLessons.Kind.WARDEN);cast(f,"oakskin");var enemy=spawn(h,f,EntityType.ZOMBIE);
         var event=new LivingHurtEvent(f.actor,f.actor.damageSources().mobAttack(enemy),6);io.redspace.ironsspellbooks.effect.OakskinEffect.reduceDamage(event);h.assertTrue(event.getAmount()<6,"Native reduction fixture did not run");finish(h);
         h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"A reduced proposal without health loss became defensive proof");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void replacedNativeEffectAndDifferentBookInvalidateWardOwnership(GameTestHelper h){
      var f=fixture(h);try{enroll(f,SupportLessons.Kind.WARDEN);cast(f,"oakskin");f.actor.removeEffect(MobEffectRegistry.OAKSKIN.get());f.actor.addEffect(new MobEffectInstance(MobEffectRegistry.OAKSKIN.get(),1200,0));var enemy=spawn(h,f,EntityType.ZOMBIE);attack(h,f,enemy);finish(h);h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"Replacement buff inherited owned cast attribution");
         cast(f,"oakskin");var original=f.actor.getInventory().getItem(0);var other=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(other,UUID.randomUUID());f.actor.getInventory().setItem(0,other);attack(h,f,enemy);finish(h);f.actor.getInventory().setItem(0,original);h.assertTrue(view(f,SupportLessons.Kind.WARDEN).proofs().isEmpty(),"Different book inherited the original ward's proof");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void malformedFutureAndCorruptSupportStorageIsPreservedReadOnly(GameTestHelper h){
      var valid=new SupportLessons();UUID owner=UUID.randomUUID();valid.accept(owner,0,10);valid.recordOutcome(owner,proof(0,10));
      var future=valid.save(new CompoundTag());future.putInt("Version",99);var corrupt=valid.save(new CompoundTag());corrupt.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Proofs",Tag.TAG_COMPOUND).getCompound(0).putDouble("Amount",Double.NaN);
      for(var input:List.of(future,corrupt)){var before=input.copy();var loaded=SupportLessons.load(input);loaded.accept(owner,0,20);h.assertTrue(loaded.readOnly()&&loaded.view(owner).phase()==SupportLessons.Phase.UNAVAILABLE&&loaded.save(new CompoundTag()).equals(before),"Unsupported support data was rewritten or treated as completion");}h.succeed();
   }
   @GameTest(template="empty") public static void supportPacketsRoundTripAndRejectUnboundedOrImpossibleProof(GameTestHelper h){
      var request=new RequestSupportLessonsPacket(UUID.randomUUID(),UUID.randomUUID(),RequestSupportLessonsPacket.Action.ACCEPT,0,SupportLessons.Kind.HEALER);var reply=new SupportLessonsSnapshotPacket(request.bookId(),request.requestId(),new SupportLessons.View(2,SupportLessons.Phase.ACTIVE,10,List.of(proof(0,10))),"Confirmed",SupportLessons.Kind.HEALER);
      FriendlyByteBuf b=new FriendlyByteBuf(Unpooled.buffer());try{RequestSupportLessonsPacket.encode(request,b);h.assertTrue(RequestSupportLessonsPacket.decode(b).equals(request),"Support request round trip failed");b.clear();SupportLessonsSnapshotPacket.encode(reply,b);h.assertTrue(SupportLessonsSnapshotPacket.decode(b).equals(reply)&&reply.matches(request.bookId(),request.requestId())&&!reply.matches(request.bookId(),UUID.randomUUID()),"Support reply correlation failed");b.clear();b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(1);b.writeEnum(SupportLessons.Phase.ACTIVE);b.writeLong(10);b.writeVarInt(4);rejects(h,()->SupportLessonsSnapshotPacket.decode(b));}finally{b.release();}
      rejects(h,()->new SupportLessons.Proof(UUID.randomUUID(),id("test:creature"),id("irons_spellbooks:holy"),10,Double.NaN));rejects(h,()->new RequestSupportLessonsPacket(UUID.randomUUID(),UUID.randomUUID(),RequestSupportLessonsPacket.Action.REQUEST,1,SupportLessons.Kind.HEALER));h.succeed();
   }
}
