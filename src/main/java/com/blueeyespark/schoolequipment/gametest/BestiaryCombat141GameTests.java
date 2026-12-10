package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.registry.*;
import io.redspace.ironsspellbooks.damage.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.*;
import io.netty.buffer.Unpooled;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BestiaryCombat141GameTests {
   private record Fixture(FakePlayer actor,Zombie victim,ObservedBestiary studies,BestiaryCombatEvidence combat){}
   private static ResourceLocation id(String raw){return ResourceLocation.tryParse(raw);}
   private static Fixture fixture(GameTestHelper h,boolean study){return fixture(h,study,1.5);}
   private static Fixture fixture(GameTestHelper h,boolean study,double resistance){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"CombatReader"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());actor.getInventory().setItem(0,book);
      var victim=new Zombie(EntityType.ZOMBIE,h.getLevel()){@Override public double getAttributeValue(Attribute attribute){return attribute==AttributeRegistry.SPELL_RESIST.get()?resistance:super.getAttributeValue(attribute);}};
      victim.setNoAi(true);victim.setNoGravity(true);victim.moveTo(h.absolutePos(net.minecraft.core.BlockPos.ZERO).getX(),h.getLevel().getMaxBuildHeight()-15,h.absolutePos(net.minecraft.core.BlockPos.ZERO).getZ());h.getLevel().addFreshEntity(victim);
      var studies=ObservedBestiary.get(h.getLevel());if(study)studies.study(actor.getUUID(),id("minecraft:zombie"),new ObservedBestiary.Specimen(victim.getUUID(),h.getLevel().getGameTime(),false,ObservedBestiary.MobKind.UNDEAD,20,2));
      return new Fixture(actor,victim,studies,BestiaryCombatEvidence.get(h.getLevel()));
   }
   private static SpellDamageSource source(Fixture f){return SpellDamageSource.source(f.actor,SpellRegistry.getSpell(id("irons_spellbooks:firebolt")));}
   private static void drain(GameTestHelper h){BestiaryCombatEvents.tick(new TickEvent.ServerTickEvent(TickEvent.Phase.END,()->true,h.getLevel().getServer()));}
   private static void cleanup(Fixture f){BestiaryCombatEvents.logout(new PlayerEvent.PlayerLoggedOutEvent(f.actor));f.victim.discard();}
   private static BestiaryCombatEvidence.Evidence evidence(UUID specimen,int school,long tick){return new BestiaryCombatEvidence.Evidence(specimen,id("minecraft:zombie"),id("test:school_"+school),id("irons_spellbooks:firebolt"),tick,.75F,4,4);}
   private static ObservedBestiary.Entry studied(UUID specimen){return new ObservedBestiary.Entry(id("minecraft:zombie"),List.of(new ObservedBestiary.Specimen(specimen,10,false,ObservedBestiary.MobKind.UNDEAD,20,2)));}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid combat state accepted");}
   @GameTest(template="empty") public static void actualNativeSpellHitRecordsOnlyAfterConfirmedHealthLoss(GameTestHelper h){
      var f=fixture(h,true);try{float before=f.victim.getHealth();var spell=SpellRegistry.getSpell(id("irons_spellbooks:firebolt"));float multiplier=DamageSources.getResist(f.victim,spell.getSchoolType());var frozen=f.studies.save(new CompoundTag());
         h.assertTrue(DamageSources.applyDamage(f.victim,4,source(f))&&f.victim.getHealth()<before,"Actual native spell fixture did not damage creature");h.assertTrue(f.combat.rows(f.actor.getUUID()).isEmpty(),"Damage proposal recorded before confirmation");drain(h);
         var rows=f.combat.rows(f.actor.getUUID());h.assertTrue(rows.size()==1&&rows.get(0).multiplier()==multiplier&&Math.abs(rows.get(0).healthLost()-(before-f.victim.getHealth()))<.0001&&rows.get(0).spell().equals(spell.getSpellResource())&&frozen.equals(f.studies.save(new CompoundTag())),"Real combat proof missing, guessed, or overwrote frozen study: "+rows);
      }finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void unstudiedNativeHitCreatesNoCombatOwnerOrSpecimen(GameTestHelper h){
      var f=fixture(h,false);try{f.victim.hurt(source(f),4);drain(h);h.assertTrue(f.combat.rows(f.actor.getUUID()).isEmpty()&&f.studies.rows(f.actor.getUUID()).isEmpty(),"Unstudied combat created knowledge");}finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void canceledHealedAndMixedSourceDamageCannotSupplyProof(GameTestHelper h){
      for(int mode=0;mode<3;mode++){var f=fixture(h,true);try{float before=f.victim.getHealth();var event=new LivingDamageEvent(f.victim,source(f),4);BestiaryCombatEvents.damage(event);f.victim.setHealth(before-4);
         if(mode==0)event.setCanceled(true);if(mode==1)f.victim.setHealth(before);if(mode==2)BestiaryCombatEvents.damage(new LivingDamageEvent(f.victim,f.actor.damageSources().playerAttack(f.actor),2));drain(h);h.assertTrue(f.combat.rows(f.actor.getUUID()).isEmpty(),"Canceled/healed/mixed proposal became evidence: "+mode);
      }finally{cleanup(f);}}h.succeed();
   }
   @GameTest(template="empty") public static void bookLossLogoutAndStudyRevisionChangeInvalidatePendingHit(GameTestHelper h){
      for(int mode=0;mode<3;mode++){var f=fixture(h,true);try{var event=new LivingDamageEvent(f.victim,source(f),4);BestiaryCombatEvents.damage(event);f.victim.setHealth(f.victim.getHealth()-4);
         if(mode==0)f.actor.getInventory().setItem(0,ItemStack.EMPTY);if(mode==1)BestiaryCombatEvents.logout(new PlayerEvent.PlayerLoggedOutEvent(f.actor));if(mode==2)f.studies.remove(f.actor.getUUID(),f.studies.revision(f.actor.getUUID()),id("minecraft:zombie"));drain(h);h.assertTrue(f.combat.rows(f.actor.getUUID()).isEmpty(),"Missing actor/book or changed study authorized proof: "+mode);
      }finally{cleanup(f);}}h.succeed();
   }
   @GameTest(template="empty") public static void mismatchedHealthLossAndNonSpellDamageCannotEstablishNativeResponse(GameTestHelper h){
      for(boolean ordinary:new boolean[]{true,false}){var f=fixture(h,true);try{var event=new LivingDamageEvent(f.victim,ordinary?f.actor.damageSources().playerAttack(f.actor):source(f),4);BestiaryCombatEvents.damage(event);f.victim.setHealth(f.victim.getHealth()-2);drain(h);h.assertTrue(f.combat.rows(f.actor.getUUID()).isEmpty(),"Unrelated or unreconciled health loss established native response");}finally{cleanup(f);}}h.succeed();
   }
   @GameTest(template="empty") public static void repeatedSchoolKeepsFirstCombatObservation(GameTestHelper h){
      var f=fixture(h,true);try{f.victim.hurt(source(f),4);drain(h);var first=f.combat.rows(f.actor.getUUID());h.assertTrue(first.size()==1,"First proof fixture missing");f.victim.invulnerableTime=0;f.victim.hurt(source(f),5);drain(h);h.assertTrue(first.equals(f.combat.rows(f.actor.getUUID())),"Repeated school overwrote historical evidence");}finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void storageRequiresOwnedPriorStudyAndRetainsPrivateProofAcrossReload(GameTestHelper h){
      UUID actor=UUID.randomUUID(),specimen=UUID.randomUUID();var data=new BestiaryCombatEvidence();var row=evidence(specimen,1,11);h.assertTrue(!data.record(actor,row,List.of()),"Missing study accepted");h.assertTrue(!data.record(actor,evidence(specimen,1,9),List.of(studied(specimen))),"Pre-study combat accepted");h.assertTrue(data.record(actor,row,List.of(studied(specimen))),"Owned study could not retain proof");var loaded=BestiaryCombatEvidence.load(data.save(new CompoundTag()));h.assertTrue(!loaded.readOnly()&&loaded.rows(actor).equals(List.of(row))&&loaded.rows(UUID.randomUUID()).isEmpty()&&loaded.visible(actor,List.of()).isEmpty(),"Reload leaked private proof or displayed deleted specimens");h.succeed();
   }
   @GameTest(template="empty") public static void corruptFutureAndDuplicateCombatStoragePreservesOriginalReadOnly(GameTestHelper h){
      UUID owner=UUID.randomUUID(),specimen=UUID.randomUUID();var data=new BestiaryCombatEvidence();data.record(owner,evidence(specimen,1,11),List.of(studied(specimen)));var valid=data.save(new CompoundTag());
      for(int mode=0;mode<4;mode++){var root=valid.copy();var rows=root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Evidence",Tag.TAG_COMPOUND);if(mode==0)root.putInt("Version",99);if(mode==1)rows.getCompound(0).putFloat("HealthLost",Float.NaN);if(mode==2)rows.add(rows.getCompound(0).copy());if(mode==3)rows.getCompound(0).putString("Unexpected","preserve");var loaded=BestiaryCombatEvidence.load(root);h.assertTrue(loaded.readOnly()&&loaded.rows(owner).isEmpty()&&root.equals(loaded.save(new CompoundTag()))&&!loaded.record(owner,evidence(specimen,2,11),List.of(studied(specimen))),"Unsupported evidence exposed or discarded");}h.succeed();
   }
   @GameTest(template="empty") public static void combatCapacityDoesNotEvictExistingProofAndForgettingTypeFreesItsRecords(GameTestHelper h){
      UUID owner=UUID.randomUUID(),specimen=UUID.randomUUID();var study=List.of(studied(specimen));var data=new BestiaryCombatEvidence();for(int i=0;i<64;i++)h.assertTrue(data.record(owner,evidence(specimen,i,11),study),"Valid school proof rejected");var before=data.save(new CompoundTag());h.assertTrue(!data.record(owner,evidence(specimen,64,11),study)&&before.equals(data.save(new CompoundTag())),"Capacity evicted previous proof");data.forget(owner,id("minecraft:zombie"));h.assertTrue(data.rows(owner).isEmpty()&&data.record(owner,evidence(specimen,64,11),study),"Forgotten type retained stale proof/capacity");h.succeed();
   }
   @GameTest(template="empty") public static void proofSnapshotRoundTripsAndRejectsUnownedOrUnavailableEvidence(GameTestHelper h){
      UUID specimen=UUID.randomUUID();var entries=List.of(studied(specimen));var row=evidence(specimen,1,11);var packet=new BestiarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),1,entries,false,"Confirmed",List.of(row),true);var b=new FriendlyByteBuf(Unpooled.buffer());try{BestiarySnapshotPacket.encode(packet,b);h.assertTrue(packet.equals(BestiarySnapshotPacket.decode(b))&&b.readableBytes()==0,"Combat snapshot changed on wire");}finally{b.release();}
      rejects(h,()->new BestiarySnapshotPacket(packet.bookId(),packet.requestId(),1,entries,false,"",List.of(evidence(UUID.randomUUID(),1,11)),true));rejects(h,()->new BestiarySnapshotPacket(packet.bookId(),packet.requestId(),1,entries,false,"",List.of(row),false));rejects(h,()->new BestiarySnapshotPacket(packet.bookId(),packet.requestId(),1,entries,false,"",List.of(row,row),true));h.succeed();
   }
   @GameTest(template="empty") public static void proofBoundsRejectImpossibleDamageAndRenderingSeparatesMeasuredLossFromCoefficient(GameTestHelper h){
      UUID specimen=UUID.randomUUID();rejects(h,()->new BestiaryCombatEvidence.Evidence(specimen,id("minecraft:zombie"),id("test:school"),id("test:spell"),0,.75F,2,3));rejects(h,()->new BestiaryCombatEvidence.Evidence(specimen,id("minecraft:zombie"),id("test:school"),id("test:spell"),0,Float.NaN,2,1));String text=BestiaryCombatEvidence.text(evidence(specimen,1,11));h.assertTrue(text.contains("confirmed health lost")&&text.contains("not a multiplier inferred from damage")&&text.contains("native resistance"),"Combat evidence wording falsely inferred all damage causes");h.succeed();
   }
   @GameTest(template="empty") public static void realNativeVulnerabilityHitRetainsCoefficientAndMeasuredLoss(GameTestHelper h){
      var f=fixture(h,true,.5);try{DamageSources.applyDamage(f.victim,4,source(f));drain(h);var rows=f.combat.rows(f.actor.getUUID());h.assertTrue(rows.size()==1&&rows.get(0).multiplier()>1&&rows.get(0).healthLost()>0&&BestiaryCombatEvidence.text(rows.get(0)).contains("native vulnerability"),"Native vulnerability hit was not retained as measured combat plus native reading");}finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void ownedProjectileDiscardedAfterHitRemainsConfirmableButOwnerChangesDoNot(GameTestHelper h){
      for(boolean changeOwner:new boolean[]{false,true}){var f=fixture(h,true);var arrow=EntityType.ARROW.create(h.getLevel());arrow.setOwner(f.actor);arrow.setPos(f.victim.getX(),f.victim.getY()+1,f.victim.getZ());h.getLevel().addFreshEntity(arrow);
         try{var source=SpellDamageSource.source(arrow,f.actor,SpellRegistry.getSpell(id("irons_spellbooks:firebolt")));var event=new LivingDamageEvent(f.victim,source,4);BestiaryCombatEvents.damage(event);f.victim.setHealth(f.victim.getHealth()-4);if(changeOwner)arrow.setOwner(new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"OtherOwner")));arrow.discard();drain(h);h.assertTrue(f.combat.rows(f.actor.getUUID()).size()==(changeOwner?0:1),"Discarded native projectile lost proof or changed owner was accepted");}finally{arrow.discard();cleanup(f);}
      }h.succeed();
   }
   @GameTest(template="empty") public static void removingObservedTypeAlsoForgetsItsCombatEvidence(GameTestHelper h){
      var f=fixture(h,true);try{f.victim.hurt(source(f),4);drain(h);h.assertTrue(f.combat.rows(f.actor.getUUID()).size()==1,"Removal fixture has no proof");var result=RequestBestiaryPacket.removeOwned(f.actor,f.studies,f.studies.revision(f.actor.getUUID()),id("minecraft:zombie"));h.assertTrue(result.changed()&&f.combat.rows(f.actor.getUUID()).isEmpty()&&f.studies.rows(f.actor.getUUID()).isEmpty(),"Explicit removal retained combat records");}finally{cleanup(f);}h.succeed();
   }
   @GameTest(template="empty") public static void combinedMaximumBestiaryAndProofPayloadStaysBounded(GameTestHelper h){
      var readings=new ArrayList<NativeDefenseReadings.Reading>();for(int i=0;i<32;i++)readings.add(new NativeDefenseReadings.Reading(id("test:"+"s".repeat(184)+String.format(Locale.ROOT,"%03d",i)),.75F));var entries=new ArrayList<ObservedBestiary.Entry>();var proofs=new ArrayList<BestiaryCombatEvidence.Evidence>();
      for(int i=0;i<64;i++){var samples=new ArrayList<ObservedBestiary.Specimen>();var creature=id("test:"+"c".repeat(184)+String.format(Locale.ROOT,"%03d",i));for(int j=0;j<8;j++)samples.add(new ObservedBestiary.Specimen(UUID.randomUUID(),10,false,ObservedBestiary.MobKind.OTHER,20,2,new NativeDefenseReadings.Snapshot(true,readings,0)));entries.add(new ObservedBestiary.Entry(creature,samples));proofs.add(new BestiaryCombatEvidence.Evidence(samples.get(0).entityId(),creature,readings.get(0).school(),id("test:"+"p".repeat(187)),11,.75F,4,4));}
      var packet=new BestiarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),512,BestiarySnapshotPacket.boundedEntries(entries),false,"",proofs,true);var b=new FriendlyByteBuf(Unpooled.buffer());try{BestiarySnapshotPacket.encode(packet,b);h.assertTrue(b.readableBytes()<=BestiarySnapshotPacket.MAX_WIRE_BYTES&&packet.equals(BestiarySnapshotPacket.decode(b)),"Combined maximum evidence payload exceeded bound or lost data");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void nativeApiResistanceReducesActualDamageWithoutInferringItsCoefficientFromRatio(GameTestHelper h){
      var resistant=fixture(h,true,1.5);var baseline=fixture(h,true,1);try{float rBefore=resistant.victim.getHealth(),bBefore=baseline.victim.getHealth();h.assertTrue(DamageSources.applyDamage(resistant.victim,4,source(resistant))&&DamageSources.applyDamage(baseline.victim,4,source(baseline)),"Native API damage fixture rejected");drain(h);
         var r=resistant.combat.rows(resistant.actor.getUUID());var b=baseline.combat.rows(baseline.actor.getUUID());h.assertTrue(r.size()==1&&b.size()==1&&r.get(0).multiplier()<b.get(0).multiplier()&&r.get(0).healthLost()<b.get(0).healthLost()&&Math.abs(r.get(0).healthLost()-(rBefore-resistant.victim.getHealth()))<.0001&&Math.abs(b.get(0).healthLost()-(bBefore-baseline.victim.getHealth()))<.0001,"Native resistance effect was not measured alongside the engine coefficient: "+r+" / "+b);
      }finally{cleanup(resistant);cleanup(baseline);}h.succeed();
   }
}
