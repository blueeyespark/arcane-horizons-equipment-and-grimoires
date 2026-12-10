package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.research.training.*;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class TrainingChamberGameTests{
   @GameTest(template="empty",batch="practice_late_sampling") public static void practiceLateEndHitAndNextTickHitKeepBothActualLosses(GameTestHelper h){
      var stage=new java.util.concurrent.atomic.AtomicInteger();double[] loss={0,0};long[] ticks={-1,-1};boolean[] provisional={false};
      Fixture[] fixture={null};TrainingDummy[] target={null};RuntimeException[] failure={null};TrainingChamber.View[] confirmed={null};
      java.util.function.Consumer<TickEvent.ServerTickEvent> listener=event->{
         if(event.getServer()!=h.getLevel().getServer()||stage.get()>=4)return;
         try{
            // Start before level/entity ticking so the native target is indexed before END sampling.
            // Late batches can otherwise create a queued target inside the previous batch's level tick.
            if(event.phase==TickEvent.Phase.START&&stage.get()==0){fixture[0]=fixture(h);target[0]=start(h,fixture[0]);stage.set(1);}
            else if(event.phase==TickEvent.Phase.END&&stage.get()==1){
               ticks[0]=h.getLevel().getGameTime();float before=target[0].getHealth();target[0].invulnerableTime=0;target[0].hurt(spell(fixture[0]),10);loss[0]=before-target[0].getHealth();stage.set(2);
               h.runAfterDelay(1,()->{
                  try{ticks[1]=h.getLevel().getGameTime();var pending=TrainingChamber.view(fixture[0].player);provisional[0]=pending.hits()==0&&pending.damage()==0;
                     float nextBefore=target[0].getHealth();target[0].invulnerableTime=0;target[0].hurt(spell(fixture[0]),10);loss[1]=nextBefore-target[0].getHealth();stage.set(3);
                  }catch(RuntimeException error){failure[0]=error;stage.set(4);}
               });
            }else if(event.phase==TickEvent.Phase.END&&stage.get()==3){confirmed[0]=TrainingChamber.view(fixture[0].player);stage.set(4);}
         }catch(RuntimeException error){failure[0]=error;stage.set(4);}
      };
      // Registered after TrainingChamber's LOWEST sampler: the first hit remains pending
      // until the following END, while the next scheduled hit precedes that confirmation.
      MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST,listener);
      h.runAfterDelay(5,()->{
         try{if(failure[0]!=null)throw failure[0];var view=confirmed[0];
            h.assertTrue(stage.get()==4&&view!=null&&ticks[1]==ticks[0]+1&&provisional[0]&&loss[0]>0&&loss[1]>0&&view.hits()==2&&Math.abs(view.damage()-loss[0]-loss[1])<0.01,
               "A late END hit was lost across tick boundary: actual="+(loss[0]+loss[1])+", confirmed="+(view==null?"missing":view.damage())+", ticks="+ticks[0]+"/"+ticks[1]+", provisional="+provisional[0]);h.succeed();
         }finally{MinecraftForge.EVENT_BUS.unregister(listener);if(fixture[0]!=null)cleanup(fixture[0]);}
      });
   }
   private static void cast(Fixture f,String id){
      var nativeSpell=SpellRegistry.getSpell(ResourceLocation.tryParse(id));
      TrainingChamber.cast(new io.redspace.ironsspellbooks.api.events.SpellOnCastEvent(f.player,id,1,0,nativeSpell.getSchoolType(),io.redspace.ironsspellbooks.api.spells.CastSource.SPELLBOOK));
   }
   @GameTest(template="empty") public static void practiceCountsCastsSeparatelyFromTargetHitsAndDeduplicatesVariety(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);
         cast(f,"irons_spellbooks:firebolt");cast(f,"irons_spellbooks:firebolt");cast(f,"irons_spellbooks:teleport");
         var view=TrainingChamber.view(f.player);h.assertTrue(view.casts()==3&&view.differentSpells()==2&&view.hits()==0&&view.damage()==0,"Completed casts invented hits or duplicate spell variety");
         target.hurt(spell(f),10);TrainingChamber.finishTick(h.getLevel().getServer());view=TrainingChamber.view(f.player);
         h.assertTrue(view.casts()==3&&view.differentSpells()==2&&view.hits()==1,"A damage event invented an additional cast");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceCastMeasurementsAreOwnerBoundAndFreezeOnStop(GameTestHelper h){
      var f=fixture(h);var other=fixture(h);try{start(h,f);cast(other,"irons_spellbooks:firebolt");
         h.assertTrue(TrainingChamber.view(f.player).casts()==0&&TrainingChamber.view(other.player).session().equals(TrainingChamber.NONE),"Another player supplied cast credit or allocated an unsolicited session");
         cast(f,"irons_spellbooks:firebolt");TrainingChamber.stop(f.player,TrainingChamber.view(f.player).session());var before=TrainingChamber.view(f.player);
         cast(f,"irons_spellbooks:teleport");h.assertTrue(before.equals(TrainingChamber.view(f.player)),"Stopped results continued counting casts");
         TrainingChamber.start(f.player,f.book,before.session());h.assertTrue(TrainingChamber.view(f.player).casts()==0&&TrainingChamber.view(f.player).differentSpells()==0,"New session inherited old cast measurements");
      }finally{cleanup(f);cleanup(other);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceInvalidSpellOrLostBookCannotSupplyCastCredit(GameTestHelper h){
      var f=fixture(h);try{start(h,f);
         TrainingChamber.cast(new io.redspace.ironsspellbooks.api.events.SpellOnCastEvent(f.player,"test:missing_spell",1,0,SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:firebolt")).getSchoolType(),io.redspace.ironsspellbooks.api.spells.CastSource.SPELLBOOK));
         h.assertTrue(TrainingChamber.view(f.player).casts()==0,"Unregistered spell supplied cast credit");
         f.player.getInventory().setItem(0,ItemStack.EMPTY);cast(f,"irons_spellbooks:firebolt");h.assertTrue(TrainingChamber.view(f.player).casts()==0,"Missing identified book supplied cast credit");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceCastSnapshotBoundsRejectImpossibleVariety(GameTestHelper h){
      for(int[] values:new int[][]{{-1,0},{1,-1},{1,2},{100001,1}})rejects(h,()->new TrainingChamber.View(UUID.randomUUID(),true,0,0,100,"","",true,values[0],values[1]));
      rejects(h,()->new TrainingChamber.View(TrainingChamber.NONE,false,0,0,0,"","",true,1,1));h.succeed();
   }
   private record Fixture(FakePlayer player,UUID book,BlockPos origin){}
   private static Fixture fixture(GameTestHelper h){return fixture(h,new java.util.concurrent.atomic.AtomicBoolean());}
   private static Fixture fixture(GameTestHelper h,java.util.concurrent.atomic.AtomicBoolean unsafe){
      var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"PracticeTest")){
         @Override public ItemStack getMainHandItem(){if(unsafe.get())throw new IllegalStateException("practice provider fixture");return super.getMainHandItem();}
      };UUID bookId=UUID.randomUUID();
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,bookId);player.getInventory().setItem(0,book);
      BlockPos base=h.absolutePos(BlockPos.ZERO);int floor=h.getLevel().getMaxBuildHeight()-24;
      var origin=new BlockPos(base.getX(),floor+1,base.getZ());
      for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){h.getLevel().setBlock(origin.offset(dx,-1,dz),Blocks.STONE.defaultBlockState(),3);for(int dy=0;dy<3;dy++)h.getLevel().setBlock(origin.offset(dx,dy,dz),Blocks.AIR.defaultBlockState(),3);}
      player.moveTo(origin.getX()+0.5,origin.getY(),origin.getZ()+0.5,0,0);return new Fixture(player,bookId,origin);
   }
   private static TrainingDummy start(GameTestHelper h,Fixture f){String result=TrainingChamber.start(f.player,f.book,TrainingChamber.NONE);h.assertTrue(TrainingChamber.view(f.player).active(),"Practice failed to start: "+result);
      return h.getLevel().getEntitiesOfClass(TrainingDummy.class,f.player.getBoundingBox().inflate(8)).stream().filter(e->e.owner().equals(f.player.getUUID())).findFirst().orElseThrow();}
   private static SpellDamageSource spell(Fixture f){return SpellDamageSource.source(f.player,SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:firebolt")));}
   private static void cleanup(Fixture f){var view=TrainingChamber.view(f.player);if(view.active())TrainingChamber.stop(f.player,view.session());TrainingChamber.logout(new PlayerEvent.PlayerLoggedOutEvent(f.player));}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid practice data accepted");}
   @GameTest(template="empty") public static void practiceLethalSpellMeasuresLossWithoutCreatureDeathOrKillAwards(GameTestHelper h){
      var seed=fixture(h);var killAwards=new java.util.concurrent.atomic.AtomicInteger();
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"PracticeLethal")){
         @Override public void awardKillScore(net.minecraft.world.entity.Entity victim,int score,net.minecraft.world.damagesource.DamageSource source){killAwards.incrementAndGet();}
      };
      actor.getInventory().setItem(0,seed.player.getInventory().getItem(0));seed.player.getInventory().setItem(0,ItemStack.EMPTY);actor.moveTo(seed.player.getX(),seed.player.getY(),seed.player.getZ(),0,0);
      var f=new Fixture(actor,seed.book,seed.origin);var deaths=new java.util.concurrent.atomic.AtomicInteger();
      java.util.function.Consumer<LivingDeathEvent> listener=event->{if(event.getEntity() instanceof TrainingDummy)deaths.incrementAndGet();};MinecraftForge.EVENT_BUS.addListener(listener);
      try{var target=start(h,f);float health=target.getHealth();target.hurt(spell(f),health*2);
         h.assertTrue(!target.isAlive()&&TrainingChamber.view(actor).damage()==0,"Lethal native hit did not remain a provisional terminal state");
         TrainingChamber.finishTick(h.getLevel().getServer());var view=TrainingChamber.view(actor);
         h.assertTrue(!view.active()&&view.hits()==1&&Math.abs(view.damage()-health)<0.01&&target.isRemoved()&&deaths.get()==0&&killAwards.get()==0,"Effigy death awarded creature kill/death authority or lost final health measurement");
      }finally{MinecraftForge.EVENT_BUS.unregister(listener);cleanup(f);cleanup(seed);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceRejectsInteractionsAndEquipmentConsumption(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);
         var event=new PlayerInteractEvent.EntityInteract(f.player,net.minecraft.world.InteractionHand.MAIN_HAND,target);TrainingChamber.interact(event);
         var specific=new PlayerInteractEvent.EntityInteractSpecific(f.player,net.minecraft.world.InteractionHand.MAIN_HAND,target,net.minecraft.world.phys.Vec3.ZERO);TrainingChamber.interactSpecific(specific);
         h.assertTrue(event.isCanceled()&&specific.isCanceled()&&!target.canTakeItem(new ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET))&&!target.canPickUpLoot(),"Ephemeral target accepted consumable interactions or equipment");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceRejectedCapacityReplacementKeepsOtherOwnersResults(GameTestHelper h){
      List<Fixture> owners=new ArrayList<>();var first=fixture(h);owners.add(first);
      try{
         for(int i=0;i<TrainingChamber.MAX_SESSIONS;i++){
            Fixture owner=first;
            if(i>0){var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"PracticeCap"));UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);actor.moveTo(first.player.getX(),first.player.getY(),first.player.getZ(),0,0);owner=new Fixture(actor,id,first.origin);owners.add(owner);}
            start(h,owner);TrainingChamber.stop(owner.player,TrainingChamber.view(owner.player).session());
         }
         var before=TrainingChamber.view(first.player);var extra=fixture(h);owners.add(extra);
         java.util.function.Consumer<EntityJoinLevelEvent> listener=event->{if(event.getEntity() instanceof TrainingDummy)event.setCanceled(true);};MinecraftForge.EVENT_BUS.addListener(listener);
         try{TrainingChamber.start(extra.player,extra.book,TrainingChamber.NONE);h.assertTrue(before.equals(TrainingChamber.view(first.player))&&!TrainingChamber.view(extra.player).active(),"Failed start evicted another owner's retained results");}
         finally{MinecraftForge.EVENT_BUS.unregister(listener);}
      }finally{owners.forEach(TrainingChamberGameTests::cleanup);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceUnsafeOwnerInspectionEndsOnlyAffectedSession(GameTestHelper h){
      var unsafe=new java.util.concurrent.atomic.AtomicBoolean();var broken=fixture(h,unsafe);var healthy=fixture(h);
      try{var brokenTarget=start(h,broken);var healthyTarget=start(h,healthy);unsafe.set(true);
         TrainingChamber.finishTick(h.getLevel().getServer());
         h.assertTrue(brokenTarget.isRemoved()&&!TrainingChamber.view(broken.player).active()&&!healthyTarget.isRemoved()&&TrainingChamber.view(healthy.player).active(),"One failing provider escaped tick or ended an unrelated session");
      }finally{unsafe.set(false);cleanup(broken);cleanup(healthy);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceCreatesOneOwnedUnsaveableNonHostileEffigy(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);var view=TrainingChamber.view(f.player);
         h.assertTrue(target.owner().equals(f.player.getUUID())&&target.session().equals(view.session())&&!((Object)target instanceof Enemy)&&!((Object)target instanceof Monster)
            &&!target.save(new CompoundTag())&&target.isNoAi()&&!target.getType().canSummon(),"Effigy is not isolated ephemeral practice instrumentation");
         TrainingChamber.start(f.player,f.book,view.session());h.assertTrue(TrainingChamber.view(f.player).session().equals(view.session()),"Repeated start replaced active target");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceRecordsActualNativeHealthLossOnlyAtEndTick(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);float before=target.getHealth();boolean hit=target.hurt(spell(f),10);float loss=before-target.getHealth();
         h.assertTrue(hit&&loss>0&&TrainingChamber.view(f.player).damage()==0&&TrainingChamber.view(f.player).lastSpell().isEmpty(),"Native hit did not remain provisional");
         TrainingChamber.finishTick(h.getLevel().getServer());var view=TrainingChamber.view(f.player);
         h.assertTrue(view.hits()==1&&Math.abs(view.damage()-loss)<0.01&&view.lastSpell().equals("irons_spellbooks:firebolt")&&target.getHealth()==target.getMaxHealth(),"Confirmed metrics do not match actual health loss");
         TrainingChamber.finishTick(h.getLevel().getServer());h.assertTrue(TrainingChamber.view(f.player).damage()==view.damage(),"Repeated sample duplicated damage");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceGenericAndOtherPlayerAttacksCannotCount(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);var other=fixture(h);float before=target.getHealth();
         h.assertTrue(!target.hurt(h.getLevel().damageSources().playerAttack(f.player),10)&&!target.hurt(spell(other),10)&&target.getHealth()==before,"Generic or foreign actor damage reached target");
         TrainingChamber.finishTick(h.getLevel().getServer());h.assertTrue(TrainingChamber.view(f.player).hits()==0&&TrainingChamber.view(f.player).damage()==0,"Unattributed damage was recorded");cleanup(other);
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceHealedDamageCannotBecomeConfirmedLoss(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);target.hurt(spell(f),10);target.setHealth(target.getMaxHealth());TrainingChamber.finishTick(h.getLevel().getServer());
         var view=TrainingChamber.view(f.player);h.assertTrue(view.damage()==0&&view.hits()==0&&view.lastSpell().isEmpty(),"Healing before confirmation still credited proposed damage");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceStopAndStaleStartCannotDuplicateTarget(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);var token=TrainingChamber.view(f.player).session();TrainingChamber.stop(f.player,UUID.randomUUID());h.assertTrue(!target.isRemoved(),"Wrong session stopped practice");
         TrainingChamber.stop(f.player,token);h.assertTrue(target.isRemoved()&&!TrainingChamber.view(f.player).active(),"STOP left a practice target");
         var ended=TrainingChamber.view(f.player);TrainingChamber.start(f.player,f.book,TrainingChamber.NONE);h.assertTrue(TrainingChamber.view(f.player).equals(ended),"Stale start replay created another target");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceBookLossAndOwnerRangeEndSession(GameTestHelper h){
      for(boolean removeBook:new boolean[]{false,true}){var f=fixture(h);try{var target=start(h,f);if(removeBook)f.player.getInventory().setItem(0,ItemStack.EMPTY);else f.player.setPos(f.player.getX()+30,f.player.getY(),f.player.getZ());
         TrainingChamber.finishTick(h.getLevel().getServer());h.assertTrue(target.isRemoved()&&!TrainingChamber.view(f.player).active(),"Missing book or absent actor kept practice target");
      }finally{cleanup(f);}}h.succeed();
   }
   @GameTest(template="empty") public static void practiceLogoutAndDeathCleanUpWithoutHistoricalAuthority(GameTestHelper h){
      for(boolean logout:new boolean[]{false,true}){var f=fixture(h);var target=start(h,f);if(logout)TrainingChamber.logout(new PlayerEvent.PlayerLoggedOutEvent(f.player));else{f.player.setHealth(0);TrainingChamber.finishTick(h.getLevel().getServer());}
         h.assertTrue(target.isRemoved()&&!TrainingChamber.view(f.player).active(),"Logout/death left a target alive");cleanup(f);
      }h.succeed();
   }
   @GameTest(template="empty") public static void practiceUnboundLegacyBookCannotAuthorizeTarget(GameTestHelper h){
      var f=fixture(h);try{f.player.getInventory().setItem(0,new ItemStack(ModItems.MASTER_GRIMOIRE.get()));TrainingChamber.start(f.player,f.book,TrainingChamber.NONE);
         h.assertTrue(!TrainingChamber.view(f.player).active(),"Unbound fallback book authorized identified practice");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceCanceledSpawnRetainsPreviousResults(GameTestHelper h){
      var f=fixture(h);try{start(h,f);TrainingChamber.stop(f.player,TrainingChamber.view(f.player).session());var before=TrainingChamber.view(f.player);
         java.util.function.Consumer<EntityJoinLevelEvent> listener=event->{if(event.getEntity() instanceof TrainingDummy)event.setCanceled(true);};MinecraftForge.EVENT_BUS.addListener(listener);
         try{TrainingChamber.start(f.player,f.book,before.session());h.assertTrue(before.equals(TrainingChamber.view(f.player)),"Rejected replacement lost prior results or left active authority");}
         finally{MinecraftForge.EVENT_BUS.unregister(listener);}
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practiceEffigyCannotSupplyBestiaryOrPracticalTrialEvidence(GameTestHelper h){
      var f=fixture(h);try{var target=start(h,f);var bestiary=new ObservedBestiary();var result=BestiaryStudyService.studyTarget(f.player,bestiary,target);
         h.assertTrue(!result.success()&&bestiary.rows(f.player.getUUID()).isEmpty(),"Synthetic target supplied creature discovery evidence");
         var trials=PracticalTrials.get(h.getLevel());trials.accept(f.player.getUUID(),0,h.getLevel().getGameTime());target.setHealth(0);
         PracticalTrialEvents.onDeath(new LivingDeathEvent(target,spell(f)));PracticalTrialEvents.onTick(new TickEvent.ServerTickEvent(TickEvent.Phase.END,()->true,h.getLevel().getServer()));
         FieldResearchEvents.livingDeath(new LivingDeathEvent(target,spell(f)));
         h.assertTrue(trials.view(f.player.getUUID()).proofs().isEmpty()&&!((Object)target instanceof Monster),"Synthetic target advanced hostile defense/trial evidence");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void practicePacketsRoundTripAndRejectForgedMeasurements(GameTestHelper h){
      UUID book=UUID.randomUUID(),request=UUID.randomUUID();var view=new TrainingChamber.View(UUID.randomUUID(),true,2,14.5,100,"irons_spellbooks:firebolt","Confirmed",true,5,2);var snapshot=new TrainingChamberSnapshotPacket(book,request,view);var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{TrainingChamberSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(TrainingChamberSnapshotPacket.decode(b))&&b.readableBytes()==0,"Practice snapshot changed on wire");b.clear();
         var packet=new RequestTrainingChamberPacket(book,request,RequestTrainingChamberPacket.Action.STOP,view.session());RequestTrainingChamberPacket.encode(packet,b);h.assertTrue(packet.equals(RequestTrainingChamberPacket.decode(b)),"Session confirmation changed on wire");
      }finally{b.release();}
      h.assertTrue(!snapshot.matches(book,null)&&!snapshot.matches(book,UUID.randomUUID()),"Late response accepted");
      rejects(h,()->new TrainingChamber.View(UUID.randomUUID(),true,1,Double.NaN,20,"","",true));rejects(h,()->new TrainingChamber.View(TrainingChamber.NONE,false,1,1,0,"","",false));
      rejects(h,()->new RequestTrainingChamberPacket(book,request,RequestTrainingChamberPacket.Action.REQUEST,UUID.randomUUID()));rejects(h,()->new RequestTrainingChamberPacket(book,request,RequestTrainingChamberPacket.Action.STOP,TrainingChamber.NONE));h.succeed();
   }
   @GameTest(template="empty") public static void practiceReportRowsClearFooterAtCompactGuiScales(GameTestHelper h){
      for(int height:new int[]{224,242,300,390}){var layout=TrainingChamberLayout.of(320,height);h.assertTrue(layout.supported()&&76+(layout.rows()-1)*11+9<=height-52,"Practice text overlaps footer");}
      h.assertTrue(!TrainingChamberLayout.of(319,390).supported()&&!TrainingChamberLayout.of(650,223).supported(),"Unsupported practice window allowed controls");h.succeed();
   }
}
