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
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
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
public final class TrainingSupport143GameTests {
   private record Fixture(FakePlayer actor,UUID book){}
   private static Fixture fixture(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SupportPractice"));UUID book=UUID.randomUUID();var stack=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(stack,book);actor.getInventory().setItem(0,stack);
      var pos=h.absolutePos(BlockPos.ZERO).atY(h.getLevel().getMaxBuildHeight()-24);
      for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){h.getLevel().setBlock(pos.offset(x,-1,z),Blocks.STONE.defaultBlockState(),3);for(int y=0;y<3;y++)h.getLevel().setBlock(pos.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);}
      actor.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);MagicData.getPlayerMagicData(actor).setMana(100);
      TrainingChamber.start(actor,book,TrainingChamber.NONE);h.assertTrue(TrainingChamber.view(actor).active(),"Support practice failed to start");return new Fixture(actor,book);
   }
   private static void close(Fixture f){TrainingChamber.logout(new PlayerEvent.PlayerLoggedOutEvent(f.actor));}
   private static TrainingSupportMeasurements.Stats stats(Fixture f){return TrainingChamber.view(f.actor).support();}
   private static io.redspace.ironsspellbooks.api.spells.AbstractSpell spell(){return SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:heal"));}
   private static void nativeHeal(Fixture f){spell().onCast(f.actor.level(),1,f.actor,CastSource.SPELLBOOK,MagicData.getPlayerMagicData(f.actor));}
   private static void proposal(Fixture f,float n){MinecraftForge.EVENT_BUS.post(new SpellHealEvent(f.actor,f.actor,n,spell().getSchoolType()));}
   private static void sample(GameTestHelper h){TrainingChamber.finishTick(h.getLevel().getServer());}
   private static void rejects(GameTestHelper h,Runnable r){boolean fail=false;try{r.run();}catch(RuntimeException expected){fail=true;}h.assertTrue(fail,"Impossible support measurement accepted");}
   @GameTest(template="empty") public static void actualNativeHealRequiresAndRecordsRealHealthRestoration(GameTestHelper h){
      var f=fixture(h);try{f.actor.setHealth(1);float before=f.actor.getHealth();nativeHeal(f);float restored=f.actor.getHealth()-before;
         h.assertTrue(restored>0&&stats(f).heals()==0,"Native heal failed or credited before sampler");sample(h);var s=stats(f);
         h.assertTrue(s.heals()==1&&Math.abs(s.healing()-restored)<.001&&s.lastSchool().equals(spell().getSchoolType().getId().toString()),"Actual native healing was not measured");sample(h);h.assertTrue(stats(f).heals()==1,"Repeated sampler replayed healing");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void fullHealthAndGenericHealingDoNotBecomeNativeHealing(GameTestHelper h){
      var f=fixture(h);try{f.actor.setHealth(f.actor.getMaxHealth());nativeHeal(f);sample(h);f.actor.setHealth(1);f.actor.heal(4);sample(h);h.assertTrue(stats(f).heals()==0&&stats(f).healing()==0,"Full-health/native-less heal counted");}finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void canceledForgeHealingNeverBecomesProgress(GameTestHelper h){
      var f=fixture(h);java.util.function.Consumer<LivingHealEvent> listener=e->{if(e.getEntity()==f.actor)e.setCanceled(true);};MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST,listener);
      try{f.actor.setHealth(1);nativeHeal(f);sample(h);h.assertTrue(f.actor.getHealth()==1&&stats(f).heals()==0,"Canceled heal became actual health evidence");}finally{MinecraftForge.EVENT_BUS.unregister(listener);close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void mixedAndDuplicateHealingProposalsAreNotGuessed(GameTestHelper h){
      var f=fixture(h);try{f.actor.setHealth(1);proposal(f,2);f.actor.heal(2);f.actor.heal(1);sample(h);h.assertTrue(stats(f).heals()==0,"Additional heal was assigned to native proposal");
         f.actor.setHealth(1);proposal(f,2);proposal(f,2);f.actor.heal(2);sample(h);h.assertTrue(stats(f).heals()==0,"Duplicate native proposals got counted");
         f.actor.setHealth(1);proposal(f,2);f.actor.heal(2);TrainingChamber.mixedHealingDamage(new LivingDamageEvent(f.actor,f.actor.damageSources().generic(),1));sample(h);h.assertTrue(stats(f).heals()==0,"Mixed damage/healing window guessed attribution");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void healthChangedWithoutMatchingHealEventDoesNotCount(GameTestHelper h){
      var f=fixture(h);try{f.actor.setHealth(1);proposal(f,3);f.actor.setHealth(4);sample(h);h.assertTrue(stats(f).heals()==0,"Direct health edit became a native heal");}finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void lostBookAndStoppedSessionsDiscardPendingHealing(GameTestHelper h){
      var f=fixture(h);try{f.actor.setHealth(1);nativeHeal(f);var stack=f.actor.getInventory().getItem(0);f.actor.getInventory().setItem(0,ItemStack.EMPTY);sample(h);h.assertTrue(!TrainingChamber.view(f.actor).active()&&stats(f).heals()==0,"Missing book retained pending health evidence");f.actor.getInventory().setItem(0,stack);
         TrainingChamber.start(f.actor,f.book,TrainingChamber.view(f.actor).session());f.actor.setHealth(1);nativeHeal(f);TrainingChamber.stop(f.actor,TrainingChamber.view(f.actor).session());var stopped=stats(f);sample(h);h.assertTrue(stopped.equals(stats(f))&&stopped.heals()==0,"Stop committed pending or later healing");
      }finally{close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void nativeManaPoolChangesAreSampledOnceAndFreezeOnStop(GameTestHelper h){
      var f=fixture(h);MagicData.getPlayerMagicData(f.actor).setMana(70);
      h.runAfterDelay(1,()->{try{sample(h);var s=stats(f);h.assertTrue(s.manaSamples()==1&&Math.abs(s.manaSpent()-30)<.001&&s.manaGained()==0&&s.manaComplete(),"Actual native mana decrease was not sampled once: "+s);sample(h);h.assertTrue(stats(f).equals(s),"Same tick replayed mana sampling");MagicData.getPlayerMagicData(f.actor).setMana(80);}catch(Throwable failure){close(f);throw failure;}});
      h.runAfterDelay(2,()->{try{sample(h);var s=stats(f);h.assertTrue(s.manaSamples()==2&&Math.abs(s.manaGained()-10)<.001&&Math.abs(s.manaSpent()-30)<.001,"Actual pool increase was mislabeled as spell spending");TrainingChamber.stop(f.actor,TrainingChamber.view(f.actor).session());MagicData.getPlayerMagicData(f.actor).setMana(0);sample(h);h.assertTrue(stats(f).equals(s),"Stopped session continued sampling mana");h.succeed();}finally{close(f);}});
   }
   @GameTest(template="empty") public static void malformedSupportStatisticsAndOrphanSnapshotsAreRejected(GameTestHelper h){
      rejects(h,()->new TrainingSupportMeasurements.Stats(0,1,"",0,0,0,false));rejects(h,()->new TrainingSupportMeasurements.Stats(1,1,"",0,0,0,false));rejects(h,()->new TrainingSupportMeasurements.Stats(0,0,"",0,1,0,true));rejects(h,()->new TrainingSupportMeasurements.Stats(0,0,"",1,Double.NaN,0,true));
      rejects(h,()->new TrainingChamber.View(TrainingChamber.NONE,false,0,0,0,"","",true,0,0,TrainingChamber.Settings.DEFAULT,0,new TrainingSupportMeasurements.Stats(1,1,"irons_spellbooks:holy",0,0,0,true)));h.succeed();
   }
   @GameTest(template="empty") public static void supportSnapshotRoundTripsWithoutClientEvidenceFields(GameTestHelper h){
      var stats=new TrainingSupportMeasurements.Stats(2,7,"irons_spellbooks:holy",4,25,3,true);var packet=new TrainingChamberSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),new TrainingChamber.View(UUID.randomUUID(),true,1,5,1196,"irons_spellbooks:firebolt","Practice",true,3,2,TrainingChamber.Settings.DEFAULT,4,stats));
      FriendlyByteBuf b=new FriendlyByteBuf(Unpooled.buffer());try{TrainingChamberSnapshotPacket.encode(packet,b);h.assertTrue(TrainingChamberSnapshotPacket.decode(b).equals(packet),"Support statistics lost in wire round-trip");var reply=packet.view().withNotice("Server action confirmed");h.assertTrue(reply.support().equals(stats)&&reply.session().equals(packet.view().session())&&reply.elapsedTicks()==4,"Request response notice lost confirmed support measurements");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void loadedRecipientHealingIsCreditedOnlyToItsNativeCaster(GameTestHelper h){
      var f=fixture(h);var other=fixture(h);var recipient=net.minecraft.world.entity.EntityType.COW.create(h.getLevel());try{recipient.moveTo(f.actor.getX()+1,f.actor.getY(),f.actor.getZ(),0,0);h.assertTrue(h.getLevel().addFreshEntity(recipient),"Healing recipient not loaded");recipient.setHealth(1);
         MinecraftForge.EVENT_BUS.post(new SpellHealEvent(other.actor,recipient,3,spell().getSchoolType()));recipient.heal(3);sample(h);
         h.assertTrue(stats(f).heals()==0&&stats(other).heals()==1&&Math.abs(stats(other).healing()-3)<.001,"Recipient was mistaken for native healer");
      }finally{if(recipient!=null)recipient.discard();close(f);close(other);}h.succeed();
   }
   @GameTest(template="empty") public static void unloadedRecipientAndChangedMaximumHealthCannotConfirmHealing(GameTestHelper h){
      var f=fixture(h);var cow=net.minecraft.world.entity.EntityType.COW.create(h.getLevel());
      try{cow.moveTo(f.actor.getX()+1,f.actor.getY(),f.actor.getZ(),0,0);h.assertTrue(h.getLevel().addFreshEntity(cow),"Recipient fixture not loaded");cow.setHealth(1);
         MinecraftForge.EVENT_BUS.post(new SpellHealEvent(f.actor,cow,3,spell().getSchoolType()));cow.heal(3);cow.discard();sample(h);h.assertTrue(stats(f).heals()==0,"Unloaded recipient confirmed evidence");
         f.actor.setHealth(1);proposal(f,3);f.actor.heal(3);f.actor.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(22);sample(h);h.assertTrue(stats(f).heals()==0,"Changed health scale counted healing");
      }finally{if(cow!=null)cow.discard();close(f);}h.succeed();
   }
   @GameTest(template="empty") public static void manaRollbackDoesNotReplayIntervalsOrInventPoolChanges(GameTestHelper h){
      var f=fixture(h);try{var state=new TrainingSupportMeasurements.State(f.actor);long now=f.actor.level().getGameTime();
         state.sample(now-1);MagicData.getPlayerMagicData(f.actor).setMana(50);state.sample(now+1);var s=state.stats();
         h.assertTrue(!s.manaComplete()&&s.manaSamples()==0&&s.manaSpent()==0,"Rollback attributed an unobserved mana interval");
         MagicData.getPlayerMagicData(f.actor).setMana(40);state.sample(now+2);h.assertTrue(state.stats().manaSamples()==1&&Math.abs(state.stats().manaSpent()-10)<.001,"Sampling did not resume from a fresh baseline");
      }finally{close(f);}h.succeed();
   }
}
