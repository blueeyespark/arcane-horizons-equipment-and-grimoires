package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.compat.magic.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class NativeCastEvidenceGameTests {
   /** Registered fixtures become unavailable after each test; they never claim another provider's IDs. */
   private static final class Fixture implements MagicProvider, AutoCloseable {
      final String namespace="test_native_"+UUID.randomUUID().toString().replace("-","");
      final ResourceLocation school=ResourceLocation.tryParse(namespace+":school"), a=ResourceLocation.tryParse(namespace+":a"), b=ResourceLocation.tryParse(namespace+":b");
      final ServerPlayer player; final ItemStack book; boolean enabled=true,success=true; int failure,calls;
      Fixture(GameTestHelper h){
         player=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"NativeEvidence"));
         MagicProviderRegistry.register(this);book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());
         GrimoireData.learnSpell(book,school,a,1);GrimoireData.learnSpell(book,school,b,1);GrimoireData.setActiveSchool(book,school);
         GrimoireData.setActiveLoadout(book,school,List.of(a,b),10);GrimoireData.setInsight(book,1000);player.setItemInHand(InteractionHand.MAIN_HAND,book);
      }
      public String id(){return namespace;}
      public boolean available(){return enabled;}
      public boolean owns(ResourceLocation id){return id!=null&&namespace.equals(id.getNamespace());}
      public Optional<ImportedSpell> read(ItemStack source){return Optional.empty();}
      public String displayName(ResourceLocation id,ItemStack payload){return "Fixture";}
      public boolean validForPage(ResourceLocation id,ResourceLocation page){if(failure==4)throw new IllegalStateException("fixture page failure");return school.equals(page)&&owns(id);}
      public boolean canCastNatively(){if(failure==1)throw new IllegalStateException("fixture capability failure");return true;}
      public boolean cast(Player p,InteractionHand hand,ItemStack master,ResourceLocation id){calls++;if(failure==2)throw new IllegalStateException("fixture execution failure");if(failure==3)throw new NoClassDefFoundError("fixture optional provider class");return success;}
      void use(){book.getItem().use(player.level(),player,InteractionHand.MAIN_HAND);}
      List<ResearchLedger.Entry> nativeEvents(){return ResearchLedger.get(player.serverLevel()).recent(player.getUUID(),128).stream().filter(e->e.action().equals("native_spell_cast")).toList();}
      public void close(){enabled=false;}
   }
   @GameTest(template="empty") public static void successfulNativeUseRecordsOneCastAndOnePersonalLedgerObservation(GameTestHelper h){
      try(var f=new Fixture(h)){f.use();var events=f.nativeEvents();
         h.assertTrue(f.calls==1&&GrimoireData.castCount(f.book,f.school,f.a)==1&&events.size()==1&&events.get(0).subject().equals(f.a.toString())
            &&events.get(0).amount()==1&&events.get(0).domain()==ResearchLedger.Domain.CASTING&&events.get(0).provider().equals(f.namespace)
            &&GrimoireData.insight(f.book)==1000,"Native success lost/duplicated evidence or invented study currency");}h.succeed();
   }
   @GameTest(template="empty") public static void failedNativeUseDoesNotAwardAnyAHCastEvidence(GameTestHelper h){
      try(var f=new Fixture(h)){f.success=false;var before=f.book.save(new CompoundTag());f.use();
         h.assertTrue(f.calls==1&&GrimoireData.totalCasts(f.book)==0&&f.nativeEvents().isEmpty()&&before.equals(f.book.save(new CompoundTag())),"Native false result awarded counters or changed AH book data");}h.succeed();
   }
   @GameTest(template="empty") public static void nativeRuntimeFailureIsContainedWithoutMasteryOrLedgerCredit(GameTestHelper h){
      try(var f=new Fixture(h)){f.failure=2;var before=f.book.save(new CompoundTag());f.use();
         h.assertTrue(f.calls==1&&GrimoireData.totalCasts(f.book)==0&&f.nativeEvents().isEmpty()&&before.equals(f.book.save(new CompoundTag())),"Provider exception crashed use or awarded AH credit");}h.succeed();
   }
   @GameTest(template="empty") public static void nativeOptionalClassFailureIsContained(GameTestHelper h){
      try(var f=new Fixture(h)){f.failure=3;f.use();h.assertTrue(f.calls==1&&GrimoireData.totalCasts(f.book)==0&&f.nativeEvents().isEmpty(),"Missing optional provider class escaped or awarded mastery");}h.succeed();
   }
   @GameTest(template="empty") public static void throwingCapabilityCannotCrashNativeWheelSelection(GameTestHelper h){
      try(var f=new Fixture(h)){f.failure=1;h.assertTrue(!MagicProviderRegistry.canCastNatively(f.a)&&GrimoireData.selectedNativeSpell(f.book,f.school)==null
         &&GrimoireData.cycleNativeSpell(f.book,f.school,1)==null&&!MagicProviderRegistry.cast(f.player,InteractionHand.MAIN_HAND,f.book,f.a)&&f.calls==0,
         "Throwing native capability escaped selection/cast guards");}h.succeed();
   }
   @GameTest(template="empty") public static void throwingPageValidationReturnsNoValidNativeLoadout(GameTestHelper h){
      try(var f=new Fixture(h)){f.failure=4;h.assertTrue(!MagicProviderRegistry.validForPage(f.a,f.school)&&GrimoireData.activeLoadout(f.book,f.school).isEmpty(),"Provider page-validation exception escaped");}h.succeed();
   }
   @GameTest(template="empty") public static void missingProviderAndInvalidCastArgumentsDoNotInvokeNativeCode(GameTestHelper h){
      try(var f=new Fixture(h)){f.enabled=false;h.assertTrue(!MagicProviderRegistry.cast(f.player,InteractionHand.MAIN_HAND,f.book,f.a)
         &&!MagicProviderRegistry.cast(null,InteractionHand.MAIN_HAND,f.book,f.a)&&!MagicProviderRegistry.cast(f.player,null,f.book,f.a)
         &&!MagicProviderRegistry.cast(f.player,InteractionHand.MAIN_HAND,ItemStack.EMPTY,f.a)&&!MagicProviderRegistry.cast(f.player,InteractionHand.MAIN_HAND,f.book,null)
         &&f.calls==0,"Absent/invalid cast invoked a provider");}h.succeed();
   }
   @GameTest(template="empty") public static void offhandNativeUseRecordsTheActualHandWithoutDoubleCounting(GameTestHelper h){
      try(var f=new Fixture(h)){f.player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);f.player.setItemInHand(InteractionHand.OFF_HAND,f.book);
         f.book.getItem().use(f.player.level(),f.player,InteractionHand.OFF_HAND);
         h.assertTrue(f.calls==1&&GrimoireData.totalCasts(f.book)==1&&f.nativeEvents().size()==1&&f.nativeEvents().get(0).evidence().contains("OFF_HAND"),"Offhand cast credited wrong source or doubled");}h.succeed();
   }
   @GameTest(template="empty") public static void nativeSuccessContributesCastFieldworkButNotDiscoveryOrIronPractice(GameTestHelper h){
      try(var f=new Fixture(h)){
         var position=h.absolutePos(BlockPos.ZERO).offset(100000,0,100000);f.player.moveTo(position.getX(),position.getY(),position.getZ());
         var cast=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.CAST,f.school,position,2,1000);
         var discovery=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.DISCOVER,f.school,position,2,1000);
         var contracts=ResearchContracts.get(h.getLevel());contracts.accept(f.player.getUUID(),"practice",h.getLevel().getGameTime());f.use();
         h.assertTrue(cast.currentProgress()==1&&discovery.currentProgress()==0&&contracts.rows(f.player.getUUID()).stream().filter(r->r.id().equals("practice")).findFirst().orElseThrow().progress()==0,
            "Native cast lost applicable field progress or became discovery/explicit Iron practice evidence");
         FieldResearchService.cancel(h.getLevel(),cast.id());FieldResearchService.cancel(h.getLevel(),discovery.id());
      }h.succeed();
   }
   @GameTest(template="empty") public static void nativeLedgerEvidenceSurvivesReloadWithoutReplayingBookCounters(GameTestHelper h){
      try(var f=new Fixture(h)){f.use();int count=GrimoireData.totalCasts(f.book);var ledger=ResearchLedger.get(h.getLevel());var restored=ResearchLedger.load(ledger.save(new CompoundTag()));
         h.assertTrue(restored.recent(f.player.getUUID(),128).stream().anyMatch(e->e.action().equals("native_spell_cast")&&e.subject().equals(f.a.toString()))&&GrimoireData.totalCasts(f.book)==count,"Reload lost native evidence or replayed counters");}h.succeed();
   }
   @GameTest(template="empty") public static void notebookIncludesMixedNativeAndIronObservationsWithoutInventingSynergy(GameTestHelper h){
      var nativeEvent=new ResearchLedger.Entry(20,ResearchLedger.Domain.CASTING,"native_spell_cast","wizardry","wizardry:magic_missile",1,"minecraft:overworld","confirmed fixture");
      var ironEvent=new ResearchLedger.Entry(1,ResearchLedger.Domain.CASTING,"spell_cast","irons_spellbooks","irons_spellbooks:firebolt",1,"minecraft:overworld","fixture");
      var patterns=SpellCombinationNotebook.observe(List.of(nativeEvent,ironEvent),20);
      h.assertTrue(patterns.size()==1&&patterns.get(0).gaps().equals(List.of(19))&&patterns.get(0).spells().get(1).equals(ResourceLocation.tryParse("wizardry:magic_missile")),"Confirmed native observation excluded from mixed notebook");h.succeed();
   }
   @GameTest(template="empty") public static void invalidNativeNotebookEvidenceStillBreaksChains(GameTestHelper h){
      var a=new ResearchLedger.Entry(1,ResearchLedger.Domain.CASTING,"spell_cast","test","test:a",1,"minecraft:overworld","");
      var bad=new ResearchLedger.Entry(2,ResearchLedger.Domain.CASTING,"native_spell_cast","test","test:unconfirmed",0,"minecraft:overworld","");
      var b=new ResearchLedger.Entry(3,ResearchLedger.Domain.CASTING,"spell_cast","test","test:b",1,"minecraft:overworld","");
      h.assertTrue(SpellCombinationNotebook.observe(List.of(b,bad,a),3).isEmpty(),"Unconfirmed native cast was credited or filtered into false adjacency");h.succeed();
   }
   @GameTest(template="empty") public static void castFieldworkBookkeepingDoesNotEraseOrInflateNotebookSequences(GameTestHelper h){
      var a=new ResearchLedger.Entry(1,ResearchLedger.Domain.CASTING,"native_spell_cast","test","test:a",1,"minecraft:overworld","");
      var field=new ResearchLedger.Entry(1,ResearchLedger.Domain.CASTING,"field_research_contribution","test","test:field_definition",1,"minecraft:overworld","");
      var b=new ResearchLedger.Entry(3,ResearchLedger.Domain.CASTING,"native_spell_cast","test","test:b",1,"minecraft:overworld","");
      var patterns=SpellCombinationNotebook.observe(List.of(b,field,a),3);
      h.assertTrue(patterns.size()==1&&patterns.get(0).spells().equals(List.of(ResourceLocation.tryParse("test:a"),ResourceLocation.tryParse("test:b")))
         &&patterns.get(0).observations()==1,"CAST field bookkeeping became a spell or incorrectly broke native sequence evidence");h.succeed();
   }
}
