package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookReportPolish152GameTests {
   @GameTest(template="empty") public static void conditionsStaySeparateFromAttributeAttributionAfterPacketRoundTrip(GameTestHelper h){
      var actor=h.makeMockPlayer();var sword=new ItemStack(Items.DIAMOND_SWORD);sword.enchant(Enchantments.SMITE,4);
      var report=EquipmentPlanning.inspect(actor,sword,ItemStack.EMPTY,EquipmentSlot.MAINHAND,1,2,"Owned sword snapshot");var packet=new EquipmentPlanningSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),report);var buf=new FriendlyByteBuf(Unpooled.buffer());
      try{EquipmentPlanningSnapshotPacket.encode(packet,buf);var decoded=EquipmentPlanningSnapshotPacket.decode(buf);h.assertTrue(packet.equals(decoded),"Report changed in transit");
         var attributes=BookReportSections.equipment(decoded.report(),BookReportSections.Equipment.ATTRIBUTES);var conditions=BookReportSections.equipment(decoded.report(),BookReportSections.Equipment.CONDITIONS);
         h.assertTrue(attributes.stream().noneMatch(s->s.contains("extra melee damage"))&&conditions.stream().anyMatch(s->s.equals("Undead | extra melee damage 0.00 -> 10.00"))&&conditions.stream().noneMatch(s->s.contains(" | target ")),"Conditional damage was lost or mixed with attribute deltas");
      }finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void orbAppraisalAndAcquisitionViewsKeepConfirmedServerEvidence(GameTestHelper h){
      var report=new EquipmentPlanning.Report("Gear","owned",1,2,"head",List.of("attributes"),List.of("Exact native orb limit"),List.of("Historical provenance"),List.of(),List.of("Missing native reagent"));
      h.assertTrue(BookReportSections.equipment(report,BookReportSections.Equipment.ORBS).equals(report.orbs())&&BookReportSections.equipment(report,BookReportSections.Equipment.APPRAISAL).equals(report.details())&&BookReportSections.equipment(report,BookReportSections.Equipment.ACQUISITION).equals(report.acquisition()),"A view replaced server evidence");h.succeed();
   }
   @GameTest(template="empty") public static void missingConditionalReportDoesNotInventValues(GameTestHelper h){
      var report=EquipmentPlanning.unavailable("Exact source expired; refresh the catalog.");String text=String.join("\n",BookReportSections.equipment(report,BookReportSections.Equipment.CONDITIONS));
      h.assertTrue(text.contains("Exact source expired")&&text.contains("unavailable")&&!text.contains("extra melee damage")&&!text.contains(" | remaining "),"Unavailable report became a numeric preview");h.succeed();
   }
   private static BuildPlanOverview.Report build(){return new BuildPlanOverview.Report(true,"Plan",BuildPlanOverview.Mode.BASE_EXAMPLES,List.of("NAMED BUILD | Spellblade","SCENARIO | BASE_EXAMPLES","JOINT STANDARD-SLOT ATTRIBUTE SNAPSHOT | head","native:attribute | current 0 | projected 1",BookReportSections.CONDITIONS,"Fire | protection 0 -> 8 | remaining 100 -> 80","Foreign effects require explicit integration.","SCOPE | hypothetical; no gear changes","No items granted.","ALL SAVED GOALS","1. SPELL | native:spell","ROUTE / RESTRICTIONS | native learning required"));}
   @GameTest(template="empty") public static void buildTabsPreserveScopeAndEveryTargetWithoutMixingComponents(GameTestHelper h){
      var report=build();String summary=String.join("\n",BookReportSections.build(report,BookReportSections.Build.SUMMARY));String attributes=String.join("\n",BookReportSections.build(report,BookReportSections.Build.ATTRIBUTES));String conditions=String.join("\n",BookReportSections.build(report,BookReportSections.Build.CONDITIONS));String targets=String.join("\n",BookReportSections.build(report,BookReportSections.Build.TARGETS));
      h.assertTrue(summary.contains("BASE_EXAMPLES")&&summary.contains("hypothetical")&&!summary.contains("projected 1")&&attributes.contains("projected 1")&&!attributes.contains("Fire |")&&conditions.contains("Foreign effects require")&&!conditions.contains("native:attribute")&&targets.contains("native:spell")&&targets.contains("native learning required")&&!targets.contains("Fire |")&&BookReportSections.build(report,BookReportSections.Build.ALL).equals(report.lines()),"Tabs hid scope/targets or mixed incompatible meanings");h.succeed();
   }
   @GameTest(template="empty") public static void unavailableBuildReasonIsVisibleInEveryTab(GameTestHelper h){
      var report=BuildPlanOverview.unavailable(BuildPlanOverview.Mode.OWNED_UNIQUE,"Saved metadata changed; reselect owned gear.");for(var section:BookReportSections.Build.values())h.assertTrue(BookReportSections.build(report,section).equals(report.lines()),"Failure reason hidden in "+section);h.succeed();
   }
   @GameTest(template="empty") public static void conflictedBuildShowsNoConditionalScenario(GameTestHelper h){
      var report=new BuildPlanOverview.Report(true,"Conflict",BuildPlanOverview.Mode.OWNED_UNIQUE,List.of("NAMED BUILD | Conflict","JOINT ATTRIBUTES UNAVAILABLE: missing selected copy","SCOPE | no partial totals","ALL SAVED GOALS","UNRESOLVED: exact item missing"));
      h.assertTrue(BookReportSections.build(report,BookReportSections.Build.ATTRIBUTES).stream().anyMatch(s->s.contains("UNAVAILABLE"))&&BookReportSections.build(report,BookReportSections.Build.CONDITIONS).stream().noneMatch(s->s.contains(" | remaining "))&&BookReportSections.build(report,BookReportSections.Build.TARGETS).stream().anyMatch(s->s.contains("UNRESOLVED")),"Conflict was replaced by a partial preview");h.succeed();
   }
   @GameTest(template="empty") public static void tabFiltersAndReadingPositionsAreIndependent(GameTestHelper h){
      var reading=new BookReportReading(0);reading.query("mana");reading.offset(40);reading.select(1);h.assertTrue(reading.query().isEmpty()&&reading.offset()==0,"New tab inherited filter/offset");reading.query("Fire");reading.offset(8);reading.select(0);h.assertTrue(reading.query().equals("mana")&&reading.offset()==40,"Original reading position was lost");reading.query("mana");h.assertTrue(reading.offset()==40,"Unchanged query reset scroll");reading.query("armor");h.assertTrue(reading.offset()==0,"Changed filter retained invalid offset");reading.select(1);h.assertTrue(reading.query().equals("Fire")&&reading.offset()==8,"Editing another tab destroyed reading state");h.succeed();
   }
   @GameTest(template="empty") public static void refreshedReportsClampSafelyWithoutErasingFilters(GameTestHelper h){
      var reading=new BookReportReading(3);reading.query("missing");reading.offset(200);reading.clamp(15,8);h.assertTrue(reading.offset()==7&&reading.query().equals("missing"),"Refresh lost query or left offset beyond report");reading.clamp(0,8);h.assertTrue(reading.offset()==0,"Empty report kept inaccessible page");reading.offset(-5);h.assertTrue(reading.offset()==0,"Negative offset retained");reading.select(2);reading.query("undead");reading.offset(12);reading.resetPositions();reading.select(3);h.assertTrue(reading.offset()==0&&reading.query().equals("missing"),"Variant change failed to reset positions or erased filters");h.succeed();
   }
   @GameTest(template="empty") public static void reportControlsAndRowsRemainSeparatedAtSupportedSizes(GameTestHelper h){
      for(int width:new int[]{320,400,540,650,1000})for(int height:new int[]{280,300,390,500}){var layout=BookReportLayout.of(width,height);h.assertTrue(layout.usable(),"Supported layout rejected");
         int edge=14;for(int i=0;i<5;i++){h.assertTrue(layout.tabX(i)>=edge&&layout.tabX(i)+layout.tabWidth()<=width-14,"Tabs overlap or leave page");edge=layout.tabX(i)+layout.tabWidth()+6;}
         h.assertTrue(68+20<109&&132<BookReportLayout.BODY_Y&&BookReportLayout.BODY_Y+(layout.rows()-1)*BookReportLayout.LINE_HEIGHT+9<layout.footerY()&&layout.footerY()+20<height-17,"Body, filter or footer overlap");
      }h.assertTrue(!BookReportLayout.of(319,390).usable()&&!BookReportLayout.of(650,279).usable(),"Undersized report created overlapping controls");h.succeed();
   }
   @GameTest(template="empty") public static void reportSectionViewsDoNotMutateSourceLists(GameTestHelper h){
      var report=build();var before=List.copyOf(report.lines());for(var section:BookReportSections.Build.values()){var view=BookReportSections.build(report,section);boolean rejected=false;try{view.add("forged row");}catch(UnsupportedOperationException expected){rejected=true;}h.assertTrue(rejected,"Mutable report view escaped");}h.assertTrue(before.equals(report.lines()),"Presentation changed confirmed report");h.succeed();
   }
}
