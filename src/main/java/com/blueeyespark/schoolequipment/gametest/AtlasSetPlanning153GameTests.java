package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class AtlasSetPlanning153GameTests {
   private static ResourceLocation id(String value){return ResourceLocation.tryParse(value);}
   private static AtlasSetPreview.SetDefinition set(List<AtlasSetPreview.Tier> tiers){return new AtlasSetPreview.SetDefinition(id("test:planning"),List.of(id("minecraft:book"),id("minecraft:stick"),id("minecraft:diamond_helmet"),id("minecraft:diamond_boots")),tiers);}
   private static AtlasSetPreview.Tier tier(int pieces,double power,double mana){return new AtlasSetPreview.Tier(pieces,"",BuiltInRegistries.ATTRIBUTE.getKey(AttributeRegistry.SPELL_POWER.get()),power,mana,0.05);}
   private static Map<EquipmentSlot,ItemStack> two(){return Map.of(EquipmentSlot.MAINHAND,new ItemStack(Items.BOOK),EquipmentSlot.OFFHAND,new ItemStack(Items.STICK));}
   private static int nativeCount(Player actor,List<String> items)throws ReflectiveOperationException{
      var gear=Class.forName("dev.kubas.spellatlas.SetBonuses$GearSet");var value=gear.getConstructor(String.class,List.class,List.class).newInstance("test:count",items,List.of());return (Integer)Class.forName("dev.kubas.spellatlas.SetBonuses").getMethod("worn",Player.class,gear).invoke(null,actor,value);
   }
   @GameTest(template="empty") public static void installedNativeSetDefinitionsAndConfigurationCanBeCaptured(GameTestHelper h){
      var snapshot=AtlasSetPreview.capture();h.assertTrue(snapshot.state()==AtlasSetPreview.State.SUPPORTED&&!snapshot.sets().isEmpty(),"Active native set adapter unavailable: "+snapshot);h.assertTrue(snapshot.equals(AtlasSetPreview.capture()),"Native set snapshot drifted without reload");h.succeed();
   }
   @GameTest(template="empty") public static void nativeSlotCountsIncludeHandsAndRetainDeclaredDuplicateSemantics(GameTestHelper h)throws ReflectiveOperationException{
      var actor=h.makeMockPlayer();actor.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOOK));actor.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.BOOK));var definition=new AtlasSetPreview.SetDefinition(id("test:duplicates"),List.of(id("minecraft:book"),id("minecraft:book")),List.of(tier(2,.1,20)));
      int count=AtlasSetPreview.count(definition,Map.of(EquipmentSlot.MAINHAND,actor.getMainHandItem(),EquipmentSlot.OFFHAND,actor.getOffhandItem()));
      h.assertTrue(count==2&&count==nativeCount(actor,List.of("minecraft:book","minecraft:book")),"Preview counts differ from native worn() semantics");h.succeed();
   }
   @GameTest(template="empty") public static void inventoryAndStackQuantityDoNotCreateWornSetMatches(GameTestHelper h)throws ReflectiveOperationException{
      var actor=h.makeMockPlayer();actor.getInventory().setItem(1,new ItemStack(Items.STICK,32));actor.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.BOOK,32));var definition=set(List.of(tier(2,.1,20)));
      int count=AtlasSetPreview.count(definition,Map.of(EquipmentSlot.OFFHAND,actor.getOffhandItem()));h.assertTrue(count==1&&count==nativeCount(actor,definition.items().stream().map(Object::toString).toList()),"Inventory or quantity counted as additional native set pieces");h.succeed();
   }
   @GameTest(template="empty") public static void plannedSetRemovalShowsDeactivationRatherThanRetainedBonus(GameTestHelper h){
      var snapshot=new AtlasSetPreview.Snapshot(AtlasSetPreview.State.SUPPORTED,true,List.of(set(List.of(tier(2,.1,20)))));var planned=Map.of(EquipmentSlot.MAINHAND,new ItemStack(Items.BOOK));String text=String.join("\n",AtlasSetPreview.describe(snapshot,two(),planned));
      h.assertTrue(text.contains("native matching entries 2 -> 1")&&text.contains("ACTIVE -> inactive")&&text.contains("0.1000 -> 0.0000")&&text.contains("20.0000 -> 0.0000")&&text.contains("do not add these tier amounts again"),"Set deactivation/total scope missing: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void allReachedNativeTiersAreShownNotOnlyTheHighest(GameTestHelper h){
      var definition=set(List.of(tier(2,.08,10),tier(4,.12,50)));var planned=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);planned.putAll(two());planned.put(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));planned.put(EquipmentSlot.FEET,new ItemStack(Items.DIAMOND_BOOTS));
      String text=String.join("\n",AtlasSetPreview.describe(new AtlasSetPreview.Snapshot(AtlasSetPreview.State.SUPPORTED,true,List.of(definition)),Map.of(),planned));h.assertTrue(text.contains("Tier 2 | inactive -> ACTIVE")&&text.contains("Tier 4 | inactive -> ACTIVE")&&text.contains("0.0000 -> 0.0800")&&text.contains("0.0000 -> 0.1200"),"Native cumulative tiers collapsed into a highest-only bonus: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void disabledNativeConfigurationRetainsCountsButGrantsNoPreviewBonus(GameTestHelper h){
      String text=String.join("\n",AtlasSetPreview.describe(new AtlasSetPreview.Snapshot(AtlasSetPreview.State.SUPPORTED,false,List.of(set(List.of(tier(2,.1,20))))),Map.of(),two()));
      h.assertTrue(text.contains("DISABLED by configuration")&&text.contains("0 -> 2")&&text.contains("inactive -> inactive")&&!text.contains("-> 0.1000")&&!text.contains("-> 20.0000"),"Disabled set was represented as active: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void absentOrUnsupportedAdapterNeverInventsSetAmounts(GameTestHelper h){
      for(var state:List.of(AtlasSetPreview.State.ABSENT,AtlasSetPreview.State.UNAVAILABLE)){String text=String.join("\n",AtlasSetPreview.describe(new AtlasSetPreview.Snapshot(state,false,List.of()),two(),two()));h.assertTrue(!text.contains("MULTIPLY_BASE")&&!text.contains("Tier ")&&(text.contains("not installed")||text.contains("integration is needed")),"Missing native adapter fabricated set data");}h.succeed();
   }
   @GameTest(template="empty") public static void invalidNativeDefinitionsAreRejected(GameTestHelper h){
      int rejected=0;for(double n:new double[]{Double.NaN,Double.POSITIVE_INFINITY,1E20})try{tier(2,n,20);}catch(IllegalArgumentException expected){rejected++;}
      h.assertTrue(rejected==3,"Non-finite/unsafe native tier amount accepted");boolean invalid=false;try{new AtlasSetPreview.Snapshot(AtlasSetPreview.State.SUPPORTED,true,List.of(set(List.of()),set(List.of())));}catch(IllegalArgumentException expected){invalid=true;}h.assertTrue(invalid,"Duplicate native set ID accepted");h.succeed();
   }
   @GameTest(template="empty") public static void nativeReadOnlyInspectionLeavesItemsAttributesAndConfigurationUnchanged(GameTestHelper h){
      var actor=h.makeMockPlayer();var snapshot=AtlasSetPreview.capture();h.assertTrue(snapshot.state()==AtlasSetPreview.State.SUPPORTED,"Native fixture unavailable");var item=snapshot.sets().get(0).items().get(0);var target=new ItemStack(BuiltInRegistries.ITEM.get(item));var targetBefore=target.copy();var slots=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);for(var slot:EquipmentSlot.values())slots.put(slot,actor.getItemBySlot(slot).copy());var attributes=actor.getAttributes().save();
      String text=String.join("\n",AtlasSetPreview.inspect(actor,Map.of(EquipmentSlot.MAINHAND,target)));h.assertTrue(!text.contains("UNAVAILABLE")&&text.contains("native matching entries")&&ItemStack.matches(targetBefore,target)&&attributes.equals(actor.getAttributes().save())&&snapshot.equals(AtlasSetPreview.capture()),"Set inspection unavailable or changed native state: "+text);for(var slot:EquipmentSlot.values())h.assertTrue(ItemStack.matches(slots.get(slot),actor.getItemBySlot(slot)),"Inspection equipped gear");h.succeed();
   }
   @GameTest(template="empty") public static void appraiseAndConditionsReaderRetainSameNativeSetScenario(GameTestHelper h){
      var actor=h.makeMockPlayer();var snapshot=AtlasSetPreview.capture();h.assertTrue(snapshot.state()==AtlasSetPreview.State.SUPPORTED,"Native fixture unavailable");var target=new ItemStack(BuiltInRegistries.ITEM.get(snapshot.sets().get(0).items().get(0)));
      var report=EquipmentPlanning.inspect(actor,target,ItemStack.EMPTY,EquipmentSlot.MAINHAND,1,2,"Owned native set item");String conditions=String.join("\n",BookReportSections.equipment(report,BookReportSections.Equipment.CONDITIONS));String attributes=String.join("\n",BookReportSections.equipment(report,BookReportSections.Equipment.ATTRIBUTES));
      h.assertTrue(conditions.contains(AtlasSetPreview.HEADING)&&conditions.contains("native matching entries")&&!attributes.contains(AtlasSetPreview.HEADING),"Appraisal/set evidence was dropped or mixed into attribute totals: "+conditions);h.succeed();
   }
   @GameTest(template="empty") public static void setTotalScopePrecedesNumbersEvenWhenReportIsBounded(GameTestHelper h){
      var definitions=new ArrayList<AtlasSetPreview.SetDefinition>();for(int n=0;n<13;n++)definitions.add(new AtlasSetPreview.SetDefinition(id("test:set_"+n),List.of(id("minecraft:book")),List.of(tier(1,.1,20))));
      var lines=AtlasSetPreview.describe(new AtlasSetPreview.Snapshot(AtlasSetPreview.State.SUPPORTED,true,definitions),Map.of(),two());int scope=-1,first=-1;for(int n=0;n<lines.size();n++){if(lines.get(n).contains("do not add these tier amounts again"))scope=n;if(first<0&&lines.get(n).startsWith("SET "))first=n;}
      h.assertTrue(scope>=0&&scope<first&&lines.stream().anyMatch(v->v.contains("Additional matching sets omitted")),"A bounded native report hid its separate-total scope or omitted sets silently");h.succeed();
   }

}
