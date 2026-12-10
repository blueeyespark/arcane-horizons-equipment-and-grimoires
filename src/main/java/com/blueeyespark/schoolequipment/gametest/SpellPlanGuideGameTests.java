package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.netty.buffer.Unpooled;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SpellPlanGuideGameTests {
   private record Fixture(Player player,ItemStack book,UUID plan,AbstractSpell spell){
      int revision(){return GrimoireBuildPlans.revision(book);}
      SpellPlanGuide.Report inspect(){return SpellPlanGuide.inspect(player,book,plan,revision(),0);}
      CompoundTag savedTarget(){return book.getTag().getCompound(GrimoireData.ROOT).getCompound("BuildPlanning").getList("Plans",Tag.TAG_COMPOUND).getCompound(0).getList("Targets",Tag.TAG_COMPOUND).getCompound(0);}
   }
   private static Fixture fixture(GameTestHelper h){
      var player=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      var spell=SpellRegistry.REGISTRY.get().getValues().stream().filter(s->GrimoireCatalog.valid(s,GrimoireCatalog.schoolId(s))).findFirst().orElseThrow();
      GrimoireData.persistBookId(book,UUID.randomUUID());GrimoireData.setInsight(book,1000);
      GrimoireBuildPlans.change(player,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Spell guide",0);
      var id=GrimoireBuildPlans.list(book).get(0).id();
      h.assertTrue(GrimoireBuildPlans.change(player,book,GrimoireBuildPlans.revision(book),GrimoireBuildPlans.Action.ADD_SPELL,id,spell.getSpellResource().toString(),Math.min(2,spell.getMaxLevel())).success(),"Could not save spell target fixture");
      return new Fixture(player,book,id,spell);
   }
   private static boolean has(SpellPlanGuide.Report report,String text){return report.lines().stream().anyMatch(s->s.contains(text));}
   @GameTest(template="empty") public static void missingInscriptionGuidanceIsReadOnlyAndDoesNotInitializeSchool(GameTestHelper h){
      var f=fixture(h);var before=f.book.save(new CompoundTag());var report=f.inspect();
      h.assertTrue(has(report,"currently stored 0")&&has(report,"school page is not recorded")
         &&before.equals(f.book.save(new CompoundTag()))&&GrimoireData.insight(f.book)==1000,"Guide initialized a spell page/spent resources or omitted missing-page guidance");h.succeed();
   }
   @GameTest(template="empty") public static void upgradeGuidanceRespectsConfiguredMaximumAndLiveRequirements(GameTestHelper h){
      var f=fixture(h);var school=GrimoireCatalog.schoolId(f.spell);GrimoireData.learnSpell(f.book,school,f.spell.getSpellResource(),1);
      f.savedTarget().putInt("Amount",2);var before=f.book.save(new CompoundTag());var report=f.inspect();
      if(f.spell.getMaxLevel()>1){int cost=InsightEconomy.masteryUpgradeCost(f.spell,1,0);
         h.assertTrue(has(report,"Next step only: Archive level 2")&&has(report,"advisory cost "+cost+" Insight")
            &&has(report,"School mastery required "+InsightEconomy.requiredUpgradeMastery(f.spell,1))&&has(report,"Next-level material:"),"Guide disagrees with live next-level requirements");
      }else h.assertTrue(has(report,"exceeds the current provider limit")&&has(report,"No higher provider level")&&!has(report,"advisory cost"),"Single-level provider acquired an invented upgrade route");
      h.assertTrue(before.equals(f.book.save(new CompoundTag())),"Guide performed an upgrade");h.succeed();
   }
   @GameTest(template="empty") public static void completedLevelGoalDoesNotAdvertiseAnUnnecessaryUpgrade(GameTestHelper h){
      var f=fixture(h);GrimoireData.learnSpell(f.book,GrimoireCatalog.schoolId(f.spell),f.spell.getSpellResource(),2);var report=f.inspect();
      h.assertTrue(has(report,"Target already meets")&&!has(report,"Next step only:"),"Ready target advertised spending for another unnecessary level");h.succeed();
   }
   @GameTest(template="empty") public static void staleOrRemovedTargetsCannotInspectAnotherPlanRow(GameTestHelper h){
      var f=fixture(h);var before=f.book.save(new CompoundTag());
      h.assertTrue(has(SpellPlanGuide.inspect(f.player,f.book,f.plan,0,0),"Plan changed")
         &&has(SpellPlanGuide.inspect(f.player,f.book,UUID.randomUUID(),f.revision(),0),"no longer exists")
         &&has(SpellPlanGuide.inspect(f.player,f.book,f.plan,f.revision(),24),"no longer exists")
         &&before.equals(f.book.save(new CompoundTag())),"Stale guide rebound to a different row or wrote book data");h.succeed();
   }
   @GameTest(template="empty") public static void itemTargetNeverBecomesASpellGuide(GameTestHelper h){
      var f=fixture(h);var target=f.savedTarget();target.putString("Kind","ITEM");target.putString("Id","minecraft:stone");target.remove("School");
      h.assertTrue(has(f.inspect(),"not a spell"),"Item was inspected as a spell");h.succeed();
   }
   @GameTest(template="empty") public static void missingProviderAndWrongSchoolRemainUnknownWithoutFallback(GameTestHelper h){
      var f=fixture(h);f.savedTarget().putString("Id","missing_provider:spell");var before=f.book.save(new CompoundTag());
      h.assertTrue(has(f.inspect(),"Provider unavailable")&&before.equals(f.book.save(new CompoundTag())),"Missing provider became a substitute spell or modified the target");
      f.savedTarget().putString("Id",f.spell.getSpellResource().toString());f.savedTarget().putString("School","missing_provider:school");
      h.assertTrue(has(f.inspect(),"registered school no longer matches")&&!has(f.inspect(),"advisory cost"),"Wrong-school target advertised an actionable price");h.succeed();
   }
   @GameTest(template="empty") public static void sourceHistoryIsEvidenceNotAnInventoryOrLootClaim(GameTestHelper h){
      var f=fixture(h);var school=GrimoireCatalog.schoolId(f.spell);GrimoireData.learnSpell(f.book,school,f.spell.getSpellResource(),1);
      var entry=new CompoundTag();entry.putString("SourceItem","minecraft:paper");var spells=new ListTag();spells.add(StringTag.valueOf(f.spell.getSpellResource().toString()));entry.put("Spells",spells);
      var sources=new ListTag();sources.add(entry);f.book.getTag().getCompound(GrimoireData.ROOT).getCompound("Pages").getCompound(school.toString()).put("Sources",sources);
      var before=f.book.save(new CompoundTag());var report=f.inspect();
      h.assertTrue(has(report,"Source: minecraft:paper")&&has(report,"historical evidence")&&before.equals(f.book.save(new CompoundTag())),"Source history became owned loot or was rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void guideTextAndListsAreBoundedSanitizedAndImmutable(GameTestHelper h){
      var lines=new ArrayList<String>(Collections.nCopies(60,"\u00a7cTest\n\u202e"+"x".repeat(1000)));var report=new SpellPlanGuide.Report("\u00a7aTitle\n"+"x".repeat(200),lines);lines.clear();
      boolean immutable=false;try{report.lines().clear();}catch(UnsupportedOperationException expected){immutable=true;}
      h.assertTrue(immutable&&report.title().length()<=128&&report.lines().size()==48&&report.lines().get(47).contains("omitted")
         &&report.lines().stream().allMatch(s->s.length()<=384&&!s.contains("\u00a7")&&!s.contains("\n")&&!s.contains("\u202e")),"Report bounds/sanitizer/immutability failed");h.succeed();
   }
   @GameTest(template="empty") public static void spellGuideRequestsAndReportsRoundTripWithExactCorrelation(GameTestHelper h){
      var request=new RequestSpellPlanGuidePacket(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),2,3);var b=new FriendlyByteBuf(Unpooled.buffer());
      try{RequestSpellPlanGuidePacket.encode(request,b);h.assertTrue(request.equals(RequestSpellPlanGuidePacket.decode(b)),"Guide request lost row/revision identity");b.clear();
         var packet=new SpellPlanGuideSnapshotPacket(request.bookId(),request.requestId(),SpellPlanGuide.unavailable("Fixture"));SpellPlanGuideSnapshotPacket.encode(packet,b);var decoded=SpellPlanGuideSnapshotPacket.decode(b);
         h.assertTrue(packet.equals(decoded)&&decoded.matches(request.bookId(),request.requestId())&&!decoded.matches(request.bookId(),null)&&!decoded.matches(request.bookId(),UUID.randomUUID())&&!decoded.matches(UUID.randomUUID(),request.requestId()),"Guide accepted stale/wrong-book response");
      }finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void invalidRequestRowsAndOversizedWireReportsAreRejected(GameTestHelper h){
      int rejected=0;for(int row:new int[]{-1,24,Integer.MAX_VALUE})try{new RequestSpellPlanGuidePacket(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),0,row);}catch(IllegalArgumentException expected){rejected++;}
      try{new RequestSpellPlanGuidePacket(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),-1,0);}catch(IllegalArgumentException expected){rejected++;}
      var b=new FriendlyByteBuf(Unpooled.buffer());try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeUtf("Fixture",128);b.writeVarInt(49);SpellPlanGuideSnapshotPacket.decode(b);}catch(IllegalArgumentException expected){rejected++;}finally{b.release();}
      h.assertTrue(rejected==5,"Invalid spell guide wire bounds accepted");h.succeed();
   }
   @GameTest(template="empty") public static void oversizedInkStacksCannotOverflowToFalseMissingMaterials(GameTestHelper h){
      var p=h.makeMockPlayer();var rarity=SpellRarity.RARE;var first=new ItemStack(GrimoireUpgradeMaterials.ink(rarity));first.setCount(Integer.MAX_VALUE);var second=first.copy();
      p.getInventory().setItem(0,first);p.getInventory().setItem(1,second);var before=first.save(new CompoundTag());
      h.assertTrue(GrimoireUpgradeMaterials.count(p,rarity)==Integer.MAX_VALUE&&GrimoireUpgradeMaterials.has(p,rarity)&&before.equals(first.save(new CompoundTag())),"Ink supply overflowed or inspection consumed material");h.succeed();
   }
   @GameTest(template="empty") public static void futureBookAndImpossibleLevelRemainUnchangedDuringGuidance(GameTestHelper h){
      var f=fixture(h);f.savedTarget().putInt("Amount",64);f.book.getTag().getCompound(GrimoireData.ROOT).putInt("Format",GrimoireData.FORMAT+1);var before=f.book.save(new CompoundTag());var report=f.inspect();
      h.assertTrue(before.equals(f.book.save(new CompoundTag()))&&has(report,"newer data format")&&!has(report,"advisory cost"),"Read-only guide rewrote or interpreted future book data");h.succeed();
   }
   @GameTest(template="empty") public static void belowMinimumSpellGoalIsNotLabeledWithinProviderRange(GameTestHelper h){
      h.assertTrue(SpellPlanGuide.levelRangeStatus(1,3,5).contains("below the provider minimum")
         &&SpellPlanGuide.levelRangeStatus(6,3,5).contains("exceeds")&&SpellPlanGuide.levelRangeStatus(3,3,5).contains("within"),"Guide mislabels a below-minimum goal");h.succeed();
   }
   @GameTest(template="empty") public static void compactGuideFooterControlsDoNotOverlap(GameTestHelper h){
      for(int width:new int[]{224,304,650}){int controlWidth=SpellGuideLayout.controlWidth(width);for(int i=0;i<2;i++)h.assertTrue(SpellGuideLayout.controlX(width,i)+controlWidth<SpellGuideLayout.controlX(width,i+1),"Compact footer controls overlap");h.assertTrue(SpellGuideLayout.controlX(width,2)+controlWidth<=width-14,"Footer leaves the panel bounds");}h.succeed();
   }
}
