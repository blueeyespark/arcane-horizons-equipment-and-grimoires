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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class MarksmanTrialGameTests{
   private record Fixture(FakePlayer player,PracticalTrials data,Arrow arrow){}
   private static Fixture fixture(GameTestHelper h,boolean enroll){
      var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Marksman"));
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());player.getInventory().setItem(0,book);
      var arrow=EntityType.ARROW.create(h.getLevel());arrow.setOwner(player);arrow.setNoGravity(true);arrow.moveTo(h.absolutePos(net.minecraft.core.BlockPos.ZERO).getX(),h.getLevel().getMaxBuildHeight()-15,h.absolutePos(net.minecraft.core.BlockPos.ZERO).getZ());h.getLevel().addFreshEntity(arrow);
      var data=PracticalTrials.get(h.getLevel(),PracticalTrials.Kind.MARKSMAN);if(enroll)data.accept(player.getUUID(),0,h.getLevel().getGameTime());return new Fixture(player,data,arrow);
   }
   private static LivingEntity target(GameTestHelper h,EntityType<?> type){
      var victim=(LivingEntity)type.create(h.getLevel());victim.setNoGravity(true);if(victim instanceof Mob mob)mob.setNoAi(true);
      victim.moveTo(h.absolutePos(net.minecraft.core.BlockPos.ZERO).getX()+1,h.getLevel().getMaxBuildHeight()-15,h.absolutePos(net.minecraft.core.BlockPos.ZERO).getZ()+1);h.getLevel().addFreshEntity(victim);return victim;
   }
   private static SpellDamageSource source(Fixture f){return SpellDamageSource.source(f.arrow,f.player,SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:firebolt")));}
   private static void drain(GameTestHelper h){MarksmanTrialEvents.tick(new TickEvent.ServerTickEvent(TickEvent.Phase.END,()->true,h.getLevel().getServer()));}
   private static void cleanup(Fixture f){MarksmanTrialEvents.logout(new PlayerEvent.PlayerLoggedOutEvent(f.player));f.arrow.discard();}
   @GameTest(template="empty") public static void marksmanActualNonlethalProjectileDamageIsDeferredAndIndependent(GameTestHelper h){
      var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);
      try{float before=victim.getHealth();h.assertTrue(victim.hurt(source(f),4)&&victim.isAlive()&&victim.getHealth()<before,"Native projectile damage fixture did not damage a living target");
         h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Proposed damage was credited immediately");drain(h);
         h.assertTrue(f.data.view(f.player.getUUID()).proofs().size()==1&&PracticalTrials.get(h.getLevel()).view(f.player.getUUID()).phase()==PracticalTrials.Phase.NOT_STARTED,"Confirmed projectile hit missing or Finisher state modified");
      }finally{cleanup(f);victim.discard();}h.succeed();
   }
   @GameTest(template="empty") public static void marksmanThreeDistinctHostileTypesCompleteAndSurviveReload(GameTestHelper h){
      var f=fixture(h,true);List<LivingEntity> victims=new ArrayList<>();
      try{for(var type:List.of(EntityType.ZOMBIE,EntityType.SKELETON,EntityType.SPIDER)){var victim=target(h,type);victims.add(victim);victim.hurt(source(f),4);drain(h);}
         var view=f.data.view(f.player.getUUID());var root=f.data.save(new CompoundTag());var loaded=PracticalTrials.load(root);
         h.assertTrue(view.phase()==PracticalTrials.Phase.COMPLETE&&view.proofs().size()==3&&view.equals(loaded.view(f.player.getUUID()))&&!loaded.readOnly(),"Distinct projectile outcomes did not complete or survive storage reload");
      }finally{cleanup(f);victims.forEach(Entity::discard);}h.succeed();
   }
   @GameTest(template="empty") public static void marksmanRepeatedTypesAndPreEnrollmentHitsCannotAdvance(GameTestHelper h){
      var f=fixture(h,false);List<LivingEntity> victims=new ArrayList<>();
      try{var first=target(h,EntityType.ZOMBIE);victims.add(first);first.hurt(source(f),4);drain(h);
         h.assertTrue(f.data.view(f.player.getUUID()).phase()==PracticalTrials.Phase.NOT_STARTED,"Unenrolled hit allocated progress");
         f.data.accept(f.player.getUUID(),0,h.getLevel().getGameTime());
         for(int i=0;i<2;i++){var victim=target(h,EntityType.ZOMBIE);victims.add(victim);victim.hurt(source(f),4);drain(h);}
         h.assertTrue(f.data.view(f.player.getUUID()).proofs().size()==1,"Repeat hostile type supplied distinct proof");
      }finally{cleanup(f);victims.forEach(Entity::discard);}h.succeed();
   }
   @GameTest(template="empty") public static void marksmanLateCancellationHealingAndAmbiguousDamageAreRejected(GameTestHelper h){
      for(int mode=0;mode<3;mode++){var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);
         try{float before=victim.getHealth();var event=new LivingDamageEvent(victim,source(f),4);MarksmanTrialEvents.damage(event);
            victim.setHealth(before-4);
            if(mode==0)event.setCanceled(true);
            if(mode==1)victim.setHealth(before);
            if(mode==2)MarksmanTrialEvents.damage(new LivingDamageEvent(victim,f.player.damageSources().playerAttack(f.player),2));
            drain(h);h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Canceled/healed/mixed-source damage supplied projectile evidence: "+mode);
         }finally{cleanup(f);victim.discard();}
      }h.succeed();
   }
   @GameTest(template="empty") public static void marksmanOwnerBookAndNativeProjectileAttributionAreRequired(GameTestHelper h){
      for(int mode=0;mode<4;mode++){var f=fixture(h,true);var victim=target(h,EntityType.ZOMBIE);
         try{var source=source(f);
            if(mode==0)source=SpellDamageSource.source(f.player,SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:firebolt")));
            if(mode==1)f.arrow.setOwner(new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"OtherArcher")));
            if(mode==2)f.arrow.discard();
            var event=new LivingDamageEvent(victim,source,4);MarksmanTrialEvents.damage(event);victim.setHealth(victim.getHealth()-4);
            if(mode==3)f.player.getInventory().setItem(0,ItemStack.EMPTY);
            drain(h);h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Missing projectile/owner/book supplied evidence: "+mode);
         }finally{cleanup(f);victim.discard();}
      }h.succeed();
   }
   @GameTest(template="empty") public static void marksmanFriendlyCreatureAndLogoutCannotSupplyProof(GameTestHelper h){
      for(boolean friendly:new boolean[]{true,false}){var f=fixture(h,true);var victim=target(h,friendly?EntityType.COW:EntityType.ZOMBIE);
         try{var event=new LivingDamageEvent(victim,source(f),4);MarksmanTrialEvents.damage(event);victim.setHealth(victim.getHealth()-4);
            if(!friendly)MarksmanTrialEvents.logout(new PlayerEvent.PlayerLoggedOutEvent(f.player));drain(h);
            h.assertTrue(f.data.view(f.player.getUUID()).proofs().isEmpty(),"Friendly creature or disconnected owner supplied trial evidence");
         }finally{cleanup(f);victim.discard();}
      }h.succeed();
   }
   @GameTest(template="empty") public static void practicalTrialKindsRoundTripWithoutSharingEnrollment(GameTestHelper h){
      for(var kind:PracticalTrials.Kind.values()){
         var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());var owner=UUID.randomUUID();var request=UUID.randomUUID();
         try{var packet=new RequestPracticalTrialsPacket(owner,request,RequestPracticalTrialsPacket.Action.ACCEPT,0,kind);RequestPracticalTrialsPacket.encode(packet,b);h.assertTrue(packet.equals(RequestPracticalTrialsPacket.decode(b))&&b.readableBytes()==0,"Trial choice lost on request wire");b.clear();
            var snapshot=new PracticalTrialsSnapshotPacket(owner,request,new PracticalTrials.View(1,PracticalTrials.Phase.ACTIVE,0,List.of()),"Enrolled",kind);PracticalTrialsSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(PracticalTrialsSnapshotPacket.decode(b))&&b.readableBytes()==0,"Trial choice lost on snapshot wire");
         }finally{b.release();}
      }h.succeed();
   }
}
