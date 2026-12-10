package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import top.theillusivec4.curios.api.CuriosApi;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class PlanAllocation146GameTests {
   @GameTest(template="empty") public static void retainedHandCannotAlsoSupplyAnotherPlannedSlot(GameTestHelper h){
      var p=h.makeMockPlayer();var stack=new ItemStack(Items.STICK);p.setItemSlot(EquipmentSlot.MAINHAND,stack);var before=stack.save(new CompoundTag());
      h.assertTrue(!PlanGearAllocation.available(p,Map.of(EquipmentSlot.OFFHAND,stack.copy())),"One retained item was counted twice");
      p.getInventory().setItem(1,stack.copy());h.assertTrue(PlanGearAllocation.available(p,Map.of(EquipmentSlot.OFFHAND,stack.copy())),"A second matching owned copy was not available");
      h.assertTrue(before.equals(stack.save(new CompoundTag()))&&p.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty(),"Allocation inspection moved or tagged gear");h.succeed();
   }
   @GameTest(template="empty") public static void unchangedSelectedSlotUsesItsOwnCopyExactlyOnce(GameTestHelper h){
      var p=h.makeMockPlayer();var stack=new ItemStack(Items.DIAMOND_HELMET);p.setItemSlot(EquipmentSlot.HEAD,stack);
      h.assertTrue(PlanGearAllocation.available(p,Map.of(EquipmentSlot.HEAD,stack.copy())),"Same-slot choice demanded an unnecessary spare");h.succeed();
   }
   @GameTest(template="empty") public static void retainedStackReservesAllUnitsAndDifferentMetadataIsNotASpare(GameTestHelper h){
      var p=h.makeMockPlayer();var stack=new ItemStack(Items.BOOKSHELF,64);p.setItemSlot(EquipmentSlot.OFFHAND,stack);
      var unit=stack.copy();unit.setCount(1);h.assertTrue(!PlanGearAllocation.available(p,Map.of(EquipmentSlot.MAINHAND,unit)),"Retained stack was partially spent by a hypothetical preview");
      var different=unit.copy();different.getOrCreateTag().putString("variant","different");p.getInventory().setItem(1,different);
      h.assertTrue(!PlanGearAllocation.available(p,Map.of(EquipmentSlot.MAINHAND,unit)),"Different metadata supplied a matching spare");
      p.getInventory().setItem(2,unit.copy());h.assertTrue(PlanGearAllocation.available(p,Map.of(EquipmentSlot.MAINHAND,unit)),"Exact extra unit was ignored");h.succeed();
   }
   @GameTest(template="empty") public static void unavailableAllocationWithholdsWholeOverviewTotals(GameTestHelper h){
      var p=h.makeMockPlayer();var stack=new ItemStack(Items.DIAMOND_HELMET);p.setItemSlot(EquipmentSlot.OFFHAND,stack);
      var target=new GrimoireBuildPlans.Target(GrimoireBuildPlans.Kind.ITEM,ResourceLocation.tryParse("minecraft:diamond_helmet"),null,1);var plan=new GrimoireBuildPlans.Plan(UUID.randomUUID(),"No duplicate",List.of(target));
      var view=new BuildPlanProgress.View(plan.id(),plan.name(),List.of(new BuildPlanProgress.Row(target,1,true,"Native")));
      var report=BuildPlanOverview.describe(p,plan,view,BuildPlanOverview.Mode.OWNED_UNIQUE);String text=String.join("\n",report.lines());
      h.assertTrue(text.contains("OWNED COPY CONFLICT")&&text.contains("JOINT ATTRIBUTES UNAVAILABLE")&&!text.contains(" | projected "),"Unsatisfied copy allocation produced partial totals: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void ownedInventoryReturnsSnapshotsInsteadOfLiveItemReferences(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.BOOKSHELF,12));var snapshots=GrimoireBuildPlans.ownedStacks(p);snapshots.get(0).setCount(1);
      h.assertTrue(p.getInventory().getItem(0).getCount()==12,"Read-only owned inspection exposed a live stack");h.succeed();
   }
   @GameTest(template="empty") public static void retainedFunctionalCurioCannotSupplyAStandardRole(GameTestHelper h){
      var p=h.makeMockPlayer();var inventory=CuriosApi.getCuriosInventory(p).resolve().orElseThrow();var group=inventory.getCurios().values().stream().filter(g->g.getSlots()>0).findFirst().orElseThrow();
      var stack=new ItemStack(Items.STICK);group.getStacks().setStackInSlot(0,stack);
      h.assertTrue(!PlanGearAllocation.available(p,Map.of(EquipmentSlot.MAINHAND,stack.copy())),"Retained functional Curio was also allocated to a hand");
      var snapshots=CurioPlanInspection.slots(p);snapshots.stream().filter(s->s.stack().is(Items.STICK)).findFirst().orElseThrow().stack().setCount(12);
      h.assertTrue(group.getStacks().getStackInSlot(0).getCount()==1,"Curio snapshot exposed live gear");h.succeed();
   }
   @GameTest(template="empty") public static void nativeCurioAttributeReaderIsStableAndDoesNotChangeItems(GameTestHelper h){
      var p=h.makeMockPlayer();var slot=CurioPlanInspection.slots(p).stream().findFirst().orElseThrow();var stack=new ItemStack(Items.STICK);UUID id=UUID.randomUUID();
      CuriosApi.addModifier(stack,Attributes.LUCK,"Planning fixture",id,2,AttributeModifier.Operation.ADDITION,slot.address().identifier());var before=stack.save(new CompoundTag());
      var reading=CurioPlanInspection.read(p,slot,stack);h.assertTrue(reading.attributes().getOrDefault(Attributes.LUCK,List.of()).stream().anyMatch(m->m.id().equals(id)&&m.amount()==2)&&before.equals(stack.save(new CompoundTag())),"Native Curio attribute was lost or item changed: "+reading);h.succeed();
   }
   @GameTest(template="empty") public static void retainedCurioUuidCollisionWithholdsStandardProjection(GameTestHelper h){
      var p=h.makeMockPlayer();var inventory=CuriosApi.getCuriosInventory(p).resolve().orElseThrow();var entry=inventory.getCurios().entrySet().stream().filter(e->e.getValue().getSlots()>0).findFirst().orElseThrow();var curio=new ItemStack(Items.STICK);UUID id=UUID.randomUUID();
      CuriosApi.addModifier(curio,Attributes.LUCK,"Retained fixture",id,1,AttributeModifier.Operation.ADDITION,entry.getKey());entry.getValue().getStacks().setStackInSlot(0,curio);
      p.getAttribute(Attributes.LUCK).addTransientModifier(new AttributeModifier(id,"Retained fixture",1,AttributeModifier.Operation.ADDITION));
      var candidate=new ItemStack(Items.STICK);var row=new CompoundTag();row.putString("AttributeName","minecraft:generic.luck");row.putString("Name","Incoming collision");row.putDouble("Amount",3);row.putInt("Operation",0);row.putUUID("UUID",id);row.putString("Slot","mainhand");var rows=new ListTag();rows.add(row);candidate.getOrCreateTag().put("AttributeModifiers",rows);
      var lines=BuildPlanOverview.combined(p,Map.of(EquipmentSlot.MAINHAND,candidate));h.assertTrue(lines.stream().anyMatch(s->s.contains("UNAVAILABLE"))&&lines.stream().noneMatch(s->s.contains(" | projected "))&&p.getAttributeValue(Attributes.LUCK)==1,"Retained Curio UUID was replaced or fake totals published: "+lines);h.succeed();
   }
}
