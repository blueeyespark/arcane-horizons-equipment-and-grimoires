package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.research.training.TrainingDummy;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class TrainingPresetGameTests{
   private record Fixture(FakePlayer player,UUID book){}
   private static Fixture fixture(GameTestHelper h){
      var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"TrainingPreset"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();GrimoireData.persistBookId(book,id);player.getInventory().setItem(0,book);
      var base=h.absolutePos(BlockPos.ZERO);var origin=new BlockPos(base.getX(),h.getLevel().getMaxBuildHeight()-22,base.getZ());
      for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){h.getLevel().setBlock(origin.offset(dx,-1,dz),Blocks.STONE.defaultBlockState(),3);for(int dy=0;dy<3;dy++)h.getLevel().setBlock(origin.offset(dx,dy,dz),Blocks.AIR.defaultBlockState(),3);}
      player.moveTo(origin.getX()+.5,origin.getY(),origin.getZ()+.5,0,0);return new Fixture(player,id);
   }
   private static TrainingDummy start(GameTestHelper h,Fixture f,TrainingChamber.Settings settings){
      var before=TrainingChamber.view(f.player);String result=TrainingChamber.start(f.player,f.book,before.session(),settings);h.assertTrue(TrainingChamber.view(f.player).active(),"Preset could not start: "+result);
      return h.getLevel().getEntitiesOfClass(TrainingDummy.class,f.player.getBoundingBox().inflate(8)).stream().filter(d->d.owner().equals(f.player.getUUID())).findFirst().orElseThrow();
   }
   private static void cleanup(Fixture f){TrainingChamber.logout(new PlayerEvent.PlayerLoggedOutEvent(f.player));}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid training settings accepted");}
   @GameTest(template="empty") public static void trainingPresetsConfigureNativeHealthArmorAndToughness(GameTestHelper h){
      for(var preset:TrainingChamber.Preset.values()){var f=fixture(h);try{var settings=new TrainingChamber.Settings(preset,30);var dummy=start(h,f,settings);var view=TrainingChamber.view(f.player);
         h.assertTrue(view.settings().equals(settings)&&view.remaining()==600&&view.elapsedTicks()==0&&dummy.getMaxHealth()==preset.health&&dummy.getHealth()==dummy.getMaxHealth()
            &&dummy.getAttributeValue(Attributes.ARMOR)==preset.armor&&dummy.getAttributeValue(Attributes.ARMOR_TOUGHNESS)==preset.toughness,"Preset did not configure confirmed native target attributes");
      }finally{cleanup(f);}}h.succeed();
   }
   @GameTest(template="empty") public static void trainingDurationSelectionIsServerBoundAndCannotReconfigureActiveSession(GameTestHelper h){
      var f=fixture(h);try{var settings=new TrainingChamber.Settings(TrainingChamber.Preset.ARMORED,120);start(h,f,settings);var before=TrainingChamber.view(f.player);
         TrainingChamber.start(f.player,f.book,before.session(),new TrainingChamber.Settings(TrainingChamber.Preset.BURST,30));
         h.assertTrue(before.equals(TrainingChamber.view(f.player))&&before.remaining()==2400,"Active session changed preset or duration");
         TrainingChamber.stop(f.player,before.session());var stopped=TrainingChamber.view(f.player);h.assertTrue(!stopped.active()&&stopped.settings().equals(settings)&&stopped.remaining()==0,"Stop lost confirmed settings");
         start(h,f,new TrainingChamber.Settings(TrainingChamber.Preset.BURST,30));h.assertTrue(TrainingChamber.view(f.player).settings().seconds()==30&&TrainingChamber.view(f.player).elapsedTicks()==0,"Successful replacement did not apply/reset selected settings");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty",batch="training_preset_clock") public static void trainingElapsedClockFreezesWhenStopped(GameTestHelper h){
      var f=fixture(h);start(h,f,new TrainingChamber.Settings(TrainingChamber.Preset.BARE,30));
      h.runAfterDelay(2,()->{var before=TrainingChamber.view(f.player);h.assertTrue(before.elapsedTicks()>=2&&before.remaining()+before.elapsedTicks()==600,"Server snapshot clock is inconsistent");TrainingChamber.stop(f.player,before.session());var stopped=TrainingChamber.view(f.player);
         h.runAfterDelay(2,()->{try{h.assertTrue(stopped.equals(TrainingChamber.view(f.player)),"Stopped training clock or settings changed without a new session");h.succeed();}finally{cleanup(f);}});
      });
   }
   @GameTest(template="empty") public static void burstPresetRetainsActualLethalLossAndEndsWithoutInventingDamage(GameTestHelper h){
      var f=fixture(h);try{var dummy=start(h,f,new TrainingChamber.Settings(TrainingChamber.Preset.BURST,60));float before=dummy.getHealth();
         dummy.hurt(SpellDamageSource.source(f.player,SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:firebolt"))),1000);TrainingChamber.finishTick(h.getLevel().getServer());var view=TrainingChamber.view(f.player);
         h.assertTrue(!view.active()&&view.hits()==1&&Math.abs(view.damage()-before)<.01&&view.settings().preset()==TrainingChamber.Preset.BURST&&dummy.isRemoved(),"Burst preset lost terminal actual loss or continued after defeat");
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void rejectedPresetSpawnKeepsPreviousSessionResultsAndSettings(GameTestHelper h){
      var f=fixture(h);try{start(h,f,new TrainingChamber.Settings(TrainingChamber.Preset.ARMORED,30));TrainingChamber.stop(f.player,TrainingChamber.view(f.player).session());var before=TrainingChamber.view(f.player);
         java.util.function.Consumer<EntityJoinLevelEvent> reject=event->{if(event.getEntity() instanceof TrainingDummy)event.setCanceled(true);};MinecraftForge.EVENT_BUS.addListener(reject);
         try{TrainingChamber.start(f.player,f.book,before.session(),new TrainingChamber.Settings(TrainingChamber.Preset.BURST,120));h.assertTrue(before.equals(TrainingChamber.view(f.player)),"Rejected new preset replaced previous confirmed results");}finally{MinecraftForge.EVENT_BUS.unregister(reject);}
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void trainingSettingsAndTimedSnapshotRoundTripWithStrictBounds(GameTestHelper h){
      var settings=new TrainingChamber.Settings(TrainingChamber.Preset.ARMORED,120);UUID book=UUID.randomUUID(),request=UUID.randomUUID(),session=UUID.randomUUID();var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{var packet=new RequestTrainingChamberPacket(book,request,RequestTrainingChamberPacket.Action.START,TrainingChamber.NONE,settings);RequestTrainingChamberPacket.encode(packet,b);h.assertTrue(packet.equals(RequestTrainingChamberPacket.decode(b))&&b.readableBytes()==0,"Training preset request changed on wire");b.clear();
         var view=new TrainingChamber.View(session,true,1,4,2380,"irons_spellbooks:firebolt","Confirmed",true,2,1,settings,20);var snapshot=new TrainingChamberSnapshotPacket(book,request,view);TrainingChamberSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(TrainingChamberSnapshotPacket.decode(b))&&b.readableBytes()==0,"Timed preset snapshot changed on wire");
      }finally{b.release();}
      for(int seconds:new int[]{-1,0,1,29,31,61,121,Integer.MAX_VALUE})rejects(h,()->new TrainingChamber.Settings(TrainingChamber.Preset.BARE,seconds));
      rejects(h,()->new RequestTrainingChamberPacket(book,request,RequestTrainingChamberPacket.Action.REQUEST,TrainingChamber.NONE,settings));
      rejects(h,()->new RequestTrainingChamberPacket(book,request,RequestTrainingChamberPacket.Action.STOP,session,settings));
      rejects(h,()->new TrainingChamber.View(session,true,0,0,2400,"","",true,0,0,settings,1));
      rejects(h,()->new TrainingChamber.View(TrainingChamber.NONE,false,0,0,0,"","",true,0,0,settings,0));h.succeed();
   }
   /** Single-callback isolated fixture: restore time before the GameTest scheduler runs again. */
   private static void clock(GameTestHelper h,long tick){((net.minecraft.world.level.storage.ServerLevelData)h.getLevel().getLevelData()).setGameTime(tick);}
   private static SpellDamageSource spell(Fixture f){return SpellDamageSource.source(f.player,SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:firebolt")));}
   @GameTest(template="empty",batch="training_deadline_boundary") public static void trainingFinalTickLateEndHitIsConfirmedAtDeadline(GameTestHelper h){
      long original=h.getLevel().getGameTime();var f=fixture(h);
      try{var settings=new TrainingChamber.Settings(TrainingChamber.Preset.BARE,30);var dummy=start(h,f,settings);
         clock(h,original+settings.ticks()-1);TrainingChamber.finishTick(h.getLevel().getServer());
         float before=dummy.getHealth();h.assertTrue(dummy.hurt(spell(f),10),"Final allowed tick fixture did not accept native hit");double loss=before-dummy.getHealth();
         h.assertTrue(loss>0&&TrainingChamber.view(f.player).damage()==0,"Late-END loss was not provisional before its next sampler");
         clock(h,original+settings.ticks());TrainingChamber.finishTick(h.getLevel().getServer());var view=TrainingChamber.view(f.player);
         h.assertTrue(!view.active()&&view.hits()==1&&Math.abs(view.damage()-loss)<.01&&view.elapsedTicks()==settings.ticks()&&view.remaining()==0&&dummy.isRemoved(),"Last valid native hit was lost at duration expiry or target remained active");
      }finally{cleanup(f);clock(h,original);}h.succeed();
   }
   @GameTest(template="empty",batch="training_deadline_boundary") public static void trainingHitsAndCastsAtDeadlineRemainRejected(GameTestHelper h){
      long original=h.getLevel().getGameTime();var f=fixture(h);
      try{var settings=new TrainingChamber.Settings(TrainingChamber.Preset.BARE,30);var dummy=start(h,f,settings);clock(h,original+settings.ticks());
         var nativeSpell=SpellRegistry.getSpell(ResourceLocation.tryParse("irons_spellbooks:firebolt"));float health=dummy.getHealth();
         boolean accepted=dummy.hurt(spell(f),10);
         TrainingChamber.cast(new io.redspace.ironsspellbooks.api.events.SpellOnCastEvent(f.player,"irons_spellbooks:firebolt",1,0,nativeSpell.getSchoolType(),io.redspace.ironsspellbooks.api.spells.CastSource.SPELLBOOK));
         TrainingChamber.finishTick(h.getLevel().getServer());var view=TrainingChamber.view(f.player);
         h.assertTrue(!accepted&&dummy.getHealth()==health&&!view.active()&&view.hits()==0&&view.damage()==0&&view.casts()==0,"Deadline grace incorrectly admitted a new hit or cast");
      }finally{cleanup(f);clock(h,original);}h.succeed();
   }
   @GameTest(template="empty",batch="training_deadline_boundary") public static void trainingDeadlineDoesNotRelaxBookOwnerRangeOrProposalAgeGuards(GameTestHelper h){
      long original=h.getLevel().getGameTime();
      for(int mode=0;mode<4;mode++){clock(h,original);var f=fixture(h);
         try{var settings=new TrainingChamber.Settings(TrainingChamber.Preset.BARE,30);var dummy=start(h,f,settings);clock(h,original+settings.ticks()-1);TrainingChamber.finishTick(h.getLevel().getServer());
            h.assertTrue(dummy.hurt(spell(f),10),"Guard fixture did not create a pending actual hit");
            if(mode==0)f.player.getInventory().setItem(0,ItemStack.EMPTY);
            if(mode==1)f.player.setHealth(0);
            if(mode==2)f.player.moveTo(f.player.getX()+30,f.player.getY(),f.player.getZ());
            clock(h,original+settings.ticks()+(mode==3?1:0));TrainingChamber.finishTick(h.getLevel().getServer());var view=TrainingChamber.view(f.player);
            h.assertTrue(!view.active()&&view.hits()==0&&view.damage()==0&&dummy.isRemoved(),"Deadline confirmed invalid book/owner/range/expired proposal: "+mode);
         }finally{cleanup(f);clock(h,original);}
      }h.succeed();
   }
}
