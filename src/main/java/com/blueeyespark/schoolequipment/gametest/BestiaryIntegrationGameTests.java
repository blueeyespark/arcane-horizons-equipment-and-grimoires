package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BestiaryIntegrationGameTests {
   private static FakePlayer actor(GameTestHelper h){
      var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"BestiaryTester"));var pos=h.absolutePos(new BlockPos(1,1,1));
      // The tiny empty structure does not clear terrain twenty blocks above its underground origin.
      // Use a loaded sky corridor and initialize head rotation as well as body rotation.
      p.setPos(pos.getX()+0.5,h.getLevel().getMaxBuildHeight()-16,pos.getZ()+0.5);p.setYRot(-90);p.setYHeadRot(-90);p.setXRot(0);p.yRotO=-90;p.xRotO=0;
      for(int dx=0;dx<7;dx++)for(int dy=0;dy<3;dy++)h.getLevel().setBlockAndUpdate(BlockPos.containing(p.getX()+dx,p.getY()+dy,p.getZ()),Blocks.AIR.defaultBlockState());
      return p;
   }
   private static Zombie target(GameTestHelper h,FakePlayer p,double distance){var z=new Zombie(EntityType.ZOMBIE,h.getLevel());z.setPos(p.getX()+distance,p.getY(),p.getZ());return z;}
   private static ObservedBestiary.Specimen sample(){return new ObservedBestiary.Specimen(UUID.randomUUID(),10,true,ObservedBestiary.MobKind.UNDEAD,20F,2);}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid bestiary payload accepted");}
   @GameTest(template="empty") public static void bestiaryRequestsRoundTripWithoutTargetEvidence(GameTestHelper h){
      var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{for(var action:RequestBestiaryPacket.Action.values()){
         var p=new RequestBestiaryPacket(UUID.randomUUID(),UUID.randomUUID(),action,3,action==RequestBestiaryPacket.Action.REMOVE?"minecraft:zombie":"");
         RequestBestiaryPacket.encode(p,b);h.assertTrue(p.equals(RequestBestiaryPacket.decode(b))&&b.readableBytes()==0,"Bestiary request changed on wire");b.clear();
      }}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void bestiaryRequestsRejectContradictoryOrNoncanonicalTargets(GameTestHelper h){
      rejects(h,()->new RequestBestiaryPacket(UUID.randomUUID(),UUID.randomUUID(),RequestBestiaryPacket.Action.STUDY,0,"minecraft:zombie"));
      rejects(h,()->new RequestBestiaryPacket(UUID.randomUUID(),UUID.randomUUID(),RequestBestiaryPacket.Action.REMOVE,0,"zombie"));
      rejects(h,()->new RequestBestiaryPacket(new UUID(0,0),UUID.randomUUID(),RequestBestiaryPacket.Action.REQUEST));h.succeed();
   }
   @GameTest(template="empty") public static void bestiarySnapshotsRoundTripAndRequireExactOutstandingIdentity(GameTestHelper h){
      var entry=new ObservedBestiary.Entry(ResourceLocation.tryParse("minecraft:zombie"),List.of(sample()));var p=new BestiarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),1,List.of(entry),false,"");
      var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{BestiarySnapshotPacket.encode(p,b);h.assertTrue(p.equals(BestiarySnapshotPacket.decode(b))&&b.readableBytes()==0,"Snapshot changed on wire");}finally{b.release();}
      h.assertTrue(p.matches(p.bookId(),p.requestId())&&!p.matches(UUID.randomUUID(),p.requestId())&&!p.matches(p.bookId(),UUID.randomUUID())&&!p.matches(p.bookId(),null),"Unrelated response matched");
      rejects(h,()->new BestiarySnapshotPacket(p.bookId(),p.requestId(),1,List.of(entry),true,"Unavailable"));
      rejects(h,()->new BestiarySnapshotPacket(p.bookId(),p.requestId(),0,List.of(entry),false,""));
      rejects(h,()->new BestiarySnapshotPacket(p.bookId(),p.requestId(),2,List.of(entry,entry),false,""));h.succeed();
   }
   @GameTest(template="empty") public static void bestiaryNativeStudyFreezesTraitsWithoutChangingCreatureOrInventory(GameTestHelper h){
      var p=actor(h);var z=target(h,p,3);var data=new ObservedBestiary();float health=z.getHealth();var inventory=p.getInventory().save(new net.minecraft.nbt.ListTag());
      var result=BestiaryStudyService.studyTarget(p,data,z);
      h.assertTrue(result.changed(),"Visible native specimen not recorded: "+result.message()+" actorAlive="+p.isAlive()+" targetAlive="+z.isAlive()+" pickable="+z.isPickable()+" los="+p.hasLineOfSight(z));
      var sample=data.rows(p.getUUID()).get(0).specimens().get(0);
      h.assertTrue(sample.entityId().equals(z.getUUID())&&sample.mobKind()==ObservedBestiary.MobKind.UNDEAD&&sample.fireImmune()==z.fireImmune()&&sample.maxHealth()==z.getMaxHealth()
         &&sample.armor()==z.getArmorValue()&&z.getHealth()==health&&inventory.equals(p.getInventory().save(new net.minecraft.nbt.ListTag())),"Study fabricated traits or changed native state");
      z.setHealth(1);h.assertTrue(!BestiaryStudyService.studyTarget(p,data,z).changed()&&data.rows(p.getUUID()).get(0).specimens().get(0).equals(sample),"Restudy rewrote frozen specimen");h.succeed();
   }
   @GameTest(template="empty") public static void bestiaryStudyRejectsPlayersDistanceAndDeadTargets(GameTestHelper h){
      var p=actor(h);var data=new ObservedBestiary();var z=target(h,p,10);var other=actor(h);
      h.assertTrue(!BestiaryStudyService.studyTarget(p,data,z).changed()&&!BestiaryStudyService.studyTarget(p,data,other).changed(),"Invalid study target recorded");
      z.setPos(p.getX()+3,p.getY(),p.getZ());z.setHealth(0);
      h.assertTrue(!BestiaryStudyService.studyTarget(p,data,z).changed()&&data.rows(p.getUUID()).isEmpty(),"Dead specimen recorded");p.setHealth(0);
      h.assertTrue(!BestiaryStudyService.study(p,data).changed(),"Dead actor studied");h.succeed();
   }
   @GameTest(template="empty") public static void bestiaryLiveAimChoosesNearestBeforeBlockingWall(GameTestHelper h){
      var p=actor(h);var near=target(h,p,3);var far=target(h,p,5);h.getLevel().addFreshEntity(near);h.getLevel().addFreshEntity(far);
      var wall=BlockPos.containing(p.getX()+1,p.getEyeY(),p.getZ());var original=h.getLevel().getBlockState(wall);
      try{var selected=BestiaryStudyService.aimedTarget(p);h.assertTrue(selected==near,"Live aim did not choose nearest creature: selected="+selected+" alive="+near.isAlive()+" pick="+near.isPickable()+" view="+p.getViewVector(1F)+" eye="+p.getEyePosition()+" target="+near.position());h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
         h.assertTrue(BestiaryStudyService.aimedTarget(p)==null&&!BestiaryStudyService.studyTarget(p,new ObservedBestiary(),near).changed(),"Study saw through obstruction");
      }finally{h.getLevel().setBlockAndUpdate(wall,original);near.discard();far.discard();}h.succeed();
   }
   @GameTest(template="empty") public static void bestiaryUnsupportedProviderCannotPartiallySave(GameTestHelper h){
      var p=actor(h);var z=new Zombie(EntityType.ZOMBIE,h.getLevel()){@Override public int getArmorValue(){throw new IllegalStateException("Unsafe native trait callback");}};
      z.setPos(p.getX()+3,p.getY(),p.getZ());var data=new ObservedBestiary();var before=data.save(new CompoundTag());
      h.assertTrue(!BestiaryStudyService.studyTarget(p,data,z).changed()&&data.save(new CompoundTag()).equals(before),"Provider failure saved partial traits");h.succeed();
   }
   @GameTest(template="empty") public static void bestiaryRemovalUsesActorAndRevisionWithoutExposingAnotherOwner(GameTestHelper h){
      var p=actor(h);var other=actor(h);var data=new ObservedBestiary();var type=ResourceLocation.tryParse("minecraft:zombie");data.study(p.getUUID(),type,sample());
      h.assertTrue(!RequestBestiaryPacket.removeOwned(other,data,1,type).changed()&&!RequestBestiaryPacket.removeOwned(p,data,0,type).changed()&&RequestBestiaryPacket.removeOwned(p,data,1,type).changed()
         &&data.rows(p.getUUID()).isEmpty()&&data.revision(p.getUUID())==2,"Removal bypassed owner/revision checks");h.succeed();
   }
}
