package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BuildOverview137GameTests {
   private static GrimoireBuildPlans.Target item(String id){return new GrimoireBuildPlans.Target(GrimoireBuildPlans.Kind.ITEM,ResourceLocation.tryParse(id),null,1);}
   private static GrimoireBuildPlans.Plan plan(GrimoireBuildPlans.Target... targets){return new GrimoireBuildPlans.Plan(UUID.randomUUID(),"Joint build",List.of(targets));}
   private static BuildPlanProgress.View view(GrimoireBuildPlans.Plan plan){return new BuildPlanProgress.View(plan.id(),plan.name(),plan.targets().stream().map(t->new BuildPlanProgress.Row(t,0,true,"Native route")).toList());}
   private static boolean has(BuildPlanOverview.Report report,String text){return report.lines().stream().anyMatch(line->line.contains(text));}
   @GameTest(template="empty") public static void jointPreviewCombinesTwoSlotsInOneNativeAttributeProjection(GameTestHelper h){
      var p=h.makeMockPlayer();var lines=BuildPlanOverview.combined(p,Map.of(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET),EquipmentSlot.CHEST,new ItemStack(Items.DIAMOND_CHESTPLATE)));
      h.assertTrue(lines.stream().anyMatch(line->line.contains("minecraft:generic.armor | current 0.0000 | projected 11.0000"))&&p.getArmorValue()==0&&p.getItemBySlot(EquipmentSlot.CHEST).isEmpty(),"Two-slot scenario was not combined or altered live equipment: "+lines);h.succeed();
   }
   @GameTest(template="empty") public static void jointPreviewRejectsDuplicateUuidsAcrossIncomingSlots(GameTestHelper h){
      var p=h.makeMockPlayer();var helm=new ItemStack(Items.DIAMOND_HELMET);var chest=new ItemStack(Items.DIAMOND_CHESTPLATE);UUID collision=UUID.randomUUID();
      for(var stack:List.of(helm,chest)){
         var modifier=new CompoundTag();modifier.putString("AttributeName","minecraft:generic.armor");modifier.putString("Name","Collision fixture");modifier.putDouble("Amount",2);modifier.putInt("Operation",0);modifier.putUUID("UUID",collision);modifier.putString("Slot",stack.is(Items.DIAMOND_HELMET)?"head":"chest");var list=new net.minecraft.nbt.ListTag();list.add(modifier);stack.getOrCreateTag().put("AttributeModifiers",list);
      }
      var lines=BuildPlanOverview.combined(p,Map.of(EquipmentSlot.HEAD,helm,EquipmentSlot.CHEST,chest));h.assertTrue(lines.stream().anyMatch(line->line.contains("UNAVAILABLE"))&&lines.stream().noneMatch(line->line.contains(" | projected ")),"Colliding incoming slot UUIDs became a combined total: "+lines);h.succeed();
   }
   @GameTest(template="empty") public static void jointBuildShowsAllKindsAndLeavesInventoryUntouched(GameTestHelper h){
      var p=h.makeMockPlayer();var stack=new ItemStack(Items.DIAMOND_HELMET);stack.setDamageValue(7);p.getInventory().setItem(1,stack);
      var before=stack.save(new CompoundTag());var goal=item("minecraft:diamond_helmet");var plan=plan(goal,new GrimoireBuildPlans.Target(GrimoireBuildPlans.Kind.SPELL,ResourceLocation.tryParse("irons_spellbooks:firebolt"),ResourceLocation.tryParse("irons_spellbooks:fire"),1));
      var report=BuildPlanOverview.describe(p,plan,view(plan),BuildPlanOverview.Mode.OWNED_UNIQUE);
      h.assertTrue(report.available()&&has(report,"Spells 1")&&has(report,"native standard role head")&&has(report,"ALL SAVED GOALS")&&has(report,"projected")&&before.equals(stack.save(new CompoundTag()))&&p.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),"Joint overview omitted goals, failed native projection, or equipped/changed a candidate: "+report);h.succeed();
   }
   @GameTest(template="empty") public static void ambiguousOwnedVariantsSuppressJointNumericTotals(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.DIAMOND_HELMET));var damaged=new ItemStack(Items.DIAMOND_HELMET);damaged.setDamageValue(1);p.getInventory().setItem(1,damaged);
      var plan=plan(item("minecraft:diamond_helmet"));var report=BuildPlanOverview.describe(p,plan,view(plan),BuildPlanOverview.Mode.OWNED_UNIQUE);
      h.assertTrue(has(report,"AMBIGUOUS")&&has(report,"JOINT ATTRIBUTES UNAVAILABLE")&&!has(report," | projected "),"Ambiguous variants silently selected a copy");h.succeed();
   }
   @GameTest(template="empty") public static void sameSlotGoalsDoNotBecomeCombinedEquipment(GameTestHelper h){
      var p=h.makeMockPlayer();var plan=plan(item("minecraft:diamond_helmet"),item("minecraft:iron_helmet"));var report=BuildPlanOverview.describe(p,plan,view(plan),BuildPlanOverview.Mode.BASE_EXAMPLES);
      h.assertTrue(has(report,"SLOT CONFLICT")&&!has(report," | projected ")&&has(report,"BASE EXAMPLE"),"Two head goals produced a fake simultaneous build");h.succeed();
   }
   @GameTest(template="empty") public static void missingOwnedItemsStayUnresolvedButBaseScenarioIsExplicit(GameTestHelper h){
      var p=h.makeMockPlayer();var plan=plan(item("minecraft:diamond_helmet"));var owned=BuildPlanOverview.describe(p,plan,view(plan),BuildPlanOverview.Mode.OWNED_UNIQUE);var base=BuildPlanOverview.describe(p,plan,view(plan),BuildPlanOverview.Mode.BASE_EXAMPLES);
      h.assertTrue(has(owned,"no owned copy")&&!has(owned," | projected ")&&has(base,"not an owned variant")&&has(base," | projected "),"Missing item became owned or hypothetical basis was hidden");h.succeed();
   }
   @GameTest(template="empty") public static void unassignedResourcesNeverBecomeInventedCurioSlots(GameTestHelper h){
      var p=h.makeMockPlayer();var plan=plan(item("minecraft:bookshelf"));var report=BuildPlanOverview.describe(p,plan,view(plan),BuildPlanOverview.Mode.BASE_EXAMPLES);
      h.assertTrue(has(report,"unassigned/nonstandard items 1")&&has(report,"No inferred standard equipment roles")&&!has(report," | projected "),"Resource goal acquired an invented equipment effect");h.succeed();
   }
   @GameTest(template="empty") public static void overviewRejectsStaleSavedPlanAndMismatchedProgress(GameTestHelper h){
      var p=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireBuildPlans.change(p,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Fresh",0);var plan=GrimoireBuildPlans.list(book).get(0);
      var before=book.save(new CompoundTag());var stale=BuildPlanOverview.inspect(p,book,plan.id(),0,BuildPlanOverview.Mode.OWNED_UNIQUE);
      var mismatched=BuildPlanOverview.describe(p,plan,new BuildPlanProgress.View(UUID.randomUUID(),"Wrong",List.of()),BuildPlanOverview.Mode.OWNED_UNIQUE);
      h.assertTrue(!stale.available()&&!mismatched.available()&&before.equals(book.save(new CompoundTag())),"Stale plan/progress accepted or book rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void overviewPacketsRoundTripModesAndRequireEveryCorrelationField(GameTestHelper h){
      UUID book=UUID.randomUUID(),request=UUID.randomUUID(),plan=UUID.randomUUID();
      for(var mode:BuildPlanOverview.Mode.values()){
         var b=new FriendlyByteBuf(Unpooled.buffer());try{var packet=new RequestBuildOverviewPacket(book,request,plan,3,mode);RequestBuildOverviewPacket.encode(packet,b);h.assertTrue(packet.equals(RequestBuildOverviewPacket.decode(b)),"Request mode changed");}finally{b.release();}
         var packet=new BuildOverviewSnapshotPacket(book,request,plan,3,new BuildPlanOverview.Report(true,"Joint",mode,List.of("A","B")));b=new FriendlyByteBuf(Unpooled.buffer());try{BuildOverviewSnapshotPacket.encode(packet,b);var decoded=BuildOverviewSnapshotPacket.decode(b);h.assertTrue(packet.equals(decoded)&&decoded.matches(book,request,plan,3)&&!decoded.matches(book,request,plan,4)&&!decoded.matches(book,null,plan,3)&&!decoded.matches(book,request,UUID.randomUUID(),3),"Report correlation/roundtrip failed");}finally{b.release();}
      }h.succeed();
   }
   @GameTest(template="empty") public static void overviewRejectsOversizedWireReportsBeforeAllocation(GameTestHelper h){
      var b=new FriendlyByteBuf(Unpooled.buffer());try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(1);b.writeEnum(BuildPlanOverview.Mode.OWNED_UNIQUE);b.writeBoolean(true);b.writeUtf("Invalid");b.writeVarInt(BuildPlanOverview.MAX_LINES+1);boolean rejected=false;try{BuildOverviewSnapshotPacket.decode(b);}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Unbounded overview packet accepted");}finally{b.release();}h.succeed();
   }
}
