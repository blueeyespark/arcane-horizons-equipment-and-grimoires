package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class AtlasSetTotals154GameTests {
   private static ResourceLocation id(String text){return ResourceLocation.tryParse(text);}
   private static Attribute mana(){return AttributeRegistry.MAX_MANA.get();}
   private static Map<EquipmentSlot,ItemStack> worn(Player actor){var map=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);for(var slot:EquipmentSlot.values())map.put(slot,actor.getItemBySlot(slot).copy());return map;}
   private static AtlasSetPreview.Snapshot fixture(boolean enabled,boolean four){var tiers=new ArrayList<AtlasSetPreview.Tier>();tiers.add(new AtlasSetPreview.Tier(2,"",BuiltInRegistries.ATTRIBUTE.getKey(AttributeRegistry.SPELL_POWER.get()),.1,20,.05));if(four)tiers.add(new AtlasSetPreview.Tier(4,"",BuiltInRegistries.ATTRIBUTE.getKey(AttributeRegistry.SPELL_POWER.get()),.2,50,.1));return new AtlasSetPreview.Snapshot(AtlasSetPreview.State.SUPPORTED,enabled,List.of(new AtlasSetPreview.SetDefinition(id("test:totals"),List.of(id("minecraft:book"),id("minecraft:stick"),id("minecraft:diamond_helmet"),id("minecraft:diamond_boots")),tiers)));}
   private static void equip(Player actor,boolean two,boolean four){actor.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOOK));if(two)actor.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.STICK));if(four){actor.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));actor.setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.DIAMOND_BOOTS));}}
   private static void syncSets(Player actor,AtlasSetPreview.Snapshot snapshot){for(var expected:AtlasSetProjection.expected(snapshot,worn(actor)))if(expected.modifier().getAmount()!=0){var instance=actor.getAttribute(expected.attribute());if(instance==null)throw new IllegalArgumentException("Native fixture attribute missing");instance.addTransientModifier(expected.modifier());}}
   private static double detached(Player actor,Attribute attribute,AtlasSetProjection.Delta delta){var instance=actor.getAttribute(attribute);var copy=new AttributeInstance(attribute,v->{});copy.setBaseValue(instance.getBaseValue());instance.getModifiers().forEach(copy::addTransientModifier);for(var old:delta.outgoing().getOrDefault(attribute,List.of()))copy.removeModifier(old.id());for(var next:delta.incoming().getOrDefault(attribute,List.of()))copy.addTransientModifier(new AttributeModifier(next.id(),"Detached native result",next.amount(),next.operation()));return copy.getValue();}
   private static void rejects(GameTestHelper h,Runnable task,String message){boolean rejected=false;try{task.run();}catch(AtlasSetProjection.Unresolved expected){rejected=true;}h.assertTrue(rejected,message);}
   @GameTest(template="empty") public static void nativeModifierFactoryIdentityAndOperationsAreRetained(GameTestHelper h)throws ReflectiveOperationException{
      var values=AtlasSetProjection.expected(fixture(true,false),Map.of(EquipmentSlot.MAINHAND,new ItemStack(Items.BOOK),EquipmentSlot.OFFHAND,new ItemStack(Items.STICK)));var api=Class.forName("dev.kubas.spellatlas.port.Mods");
      h.assertTrue(values.size()==3,"Three native tier components missing");for(var value:values){h.assertTrue(value.modifier().getId().equals(api.getMethod("uuid",ResourceLocation.class).invoke(null,value.nativeId()))&&value.modifier().getName().equals(value.nativeId().toString()),"Native UUID/name changed");h.assertTrue(value.modifier().getOperation()==(value.attribute()==mana()?AttributeModifier.Operation.ADDITION:AttributeModifier.Operation.MULTIPLY_BASE),"Native operation changed");}h.succeed();
   }
   @GameTest(template="empty") public static void activationAddsSetBonusToNativeDetachedTotalWithoutEquipping(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,false,false);actor.getAttribute(mana()).setBaseValue(100);var before=worn(actor);var delta=AtlasSetProjection.reconcile(actor,Map.of(EquipmentSlot.OFFHAND,new ItemStack(Items.STICK)),fixture(true,false));
      h.assertTrue(detached(actor,mana(),delta)==120&&actor.getAttributeValue(mana())==100&&actor.getOffhandItem().isEmpty()&&ItemStack.matches(before.get(EquipmentSlot.MAINHAND),actor.getMainHandItem()),"Native activation double-counted, equipped or changed live mana");h.succeed();
   }
   @GameTest(template="empty") public static void removalDeletesOutgoingSetModifierAndKeepsUnrelatedBonuses(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,true,false);actor.getAttribute(mana()).setBaseValue(100);syncSets(actor,fixture(true,false));actor.getAttribute(mana()).addTransientModifier(new AttributeModifier(UUID.randomUUID(),"Unrelated bonus",7,AttributeModifier.Operation.ADDITION));var delta=AtlasSetProjection.reconcile(actor,Map.of(EquipmentSlot.OFFHAND,ItemStack.EMPTY),fixture(true,false));
      h.assertTrue(actor.getAttributeValue(mana())==127&&detached(actor,mana(),delta)==107&&delta.incoming().getOrDefault(mana(),List.of()).isEmpty(),"Outgoing set remained, unrelated modifier was lost or live mana changed");h.succeed();
   }
   @GameTest(template="empty") public static void unchangedTierIsReplacedOnceRatherThanAddedAgain(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,true,false);actor.getAttribute(mana()).setBaseValue(100);syncSets(actor,fixture(true,false));var delta=AtlasSetProjection.reconcile(actor,Map.of(),fixture(true,false));h.assertTrue(detached(actor,mana(),delta)==120&&delta.outgoing().get(mana()).size()==1&&delta.incoming().get(mana()).size()==1,"Unchanged tier doubled or lost its native identity");h.succeed();
   }
   @GameTest(template="empty") public static void cumulativeTiersRemoveOnlyTheThresholdLost(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,true,true);actor.getAttribute(mana()).setBaseValue(100);syncSets(actor,fixture(true,true));var delta=AtlasSetProjection.reconcile(actor,Map.of(EquipmentSlot.HEAD,ItemStack.EMPTY),fixture(true,true));h.assertTrue(actor.getAttributeValue(mana())==170&&detached(actor,mana(),delta)==120&&delta.outgoing().get(mana()).size()==2&&delta.incoming().get(mana()).size()==1,"Losing tier four removed tier two or retained the old full-set amount");h.succeed();
   }
   @GameTest(template="empty") public static void missingNativeTickSynchronizationRejectsTotals(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,true,false);rejects(h,()->AtlasSetProjection.reconcile(actor,Map.of(),fixture(true,false)),"Missing current native modifiers became a zero-baseline prediction");h.succeed();
   }
   @GameTest(template="empty") public static void staleDisabledSetCannotBeSilentlyRetained(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,true,false);syncSets(actor,fixture(true,false));rejects(h,()->AtlasSetProjection.reconcile(actor,Map.of(),fixture(false,false)),"Disabled configuration retained old native bonuses in projected totals");h.succeed();
   }
   @GameTest(template="empty") public static void disabledAndSynchronizedConfigurationAddsNoModifiers(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,true,false);var delta=AtlasSetProjection.reconcile(actor,Map.of(),fixture(false,false));h.assertTrue(delta.incoming().isEmpty()&&delta.outgoing().isEmpty(),"Disabled native sets generated modifiers");h.succeed();
   }
   @GameTest(template="empty") public static void removedDefinitionAndUnexpectedNativeUuidAreRejected(GameTestHelper h){
      var actor=h.makeMockPlayer();equip(actor,true,false);syncSets(actor,fixture(true,false));rejects(h,()->AtlasSetProjection.reconcile(actor,Map.of(),new AtlasSetPreview.Snapshot(AtlasSetPreview.State.SUPPORTED,true,List.of())),"Removed definition left an unrecognized native modifier in totals");h.succeed();
   }
   @GameTest(template="empty") public static void wrongNativeAmountOperationOrNameCannotMasqueradeAsSynced(GameTestHelper h){
      for(int kind=0;kind<3;kind++){var actor=h.makeMockPlayer();equip(actor,true,false);var snapshot=fixture(true,false);syncSets(actor,snapshot);var value=AtlasSetProjection.expected(snapshot,worn(actor)).stream().filter(v->v.attribute()==mana()).findFirst().orElseThrow();var instance=actor.getAttribute(mana());instance.removeModifier(value.modifier().getId());instance.addTransientModifier(new AttributeModifier(value.modifier().getId(),kind==2?"Wrong owner":value.modifier().getName(),kind==0?99:value.modifier().getAmount(),kind==1?AttributeModifier.Operation.MULTIPLY_BASE:value.modifier().getOperation()));rejects(h,()->AtlasSetProjection.reconcile(actor,Map.of(),snapshot),"Mismatched native set identity was accepted");}h.succeed();
   }
   private record NativeFixture(Player actor,EquipmentSlot removed,AtlasSetPreview.Snapshot snapshot){}
   private static NativeFixture nativeFixture(GameTestHelper h){
      var snapshot=AtlasSetPreview.capture();h.assertTrue(snapshot.state()==AtlasSetPreview.State.SUPPORTED,"Native set API unavailable");
      for(var set:snapshot.sets()){
         if(set.items().size()<2||set.items().size()>6||set.tiers().stream().noneMatch(t->t.mana()>0&&t.pieces()<=set.items().size()))continue;var assigned=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);boolean valid=true;
         for(var id:set.items()){var stack=new ItemStack(BuiltInRegistries.ITEM.get(id));EquipmentSlot slot=stack.getItem() instanceof ArmorItem armor?armor.getEquipmentSlot():!assigned.containsKey(EquipmentSlot.MAINHAND)?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND;if(assigned.putIfAbsent(slot,stack)!=null){valid=false;break;}}
         if(!valid)continue;var actor=h.makeMockPlayer();assigned.forEach(actor::setItemSlot);for(var entry:assigned.entrySet())entry.getValue().getAttributeModifiers(entry.getKey()).forEach((attribute,modifier)->{var instance=actor.getAttribute(attribute);if(instance.getModifier(modifier.getId())==null)instance.addTransientModifier(modifier);});syncSets(actor,snapshot);return new NativeFixture(actor,assigned.keySet().iterator().next(),snapshot);
      }throw new IllegalArgumentException("No native wearable set fixture available");
   }
   @GameTest(template="empty") public static void productionJointAndSingleSlotReportsAgreeOnNativeSetAdjustedTotals(GameTestHelper h){
      var f=nativeFixture(h);var actor=f.actor();var equipped=actor.getItemBySlot(f.removed()).copy();var standardBefore=worn(actor);var before=actor.getAttributeValue(mana());var direct=AtlasSetProjection.inspect(actor,Map.of(f.removed(),ItemStack.EMPTY));var detached=new AttributeInstance(mana(),v->{});detached.setBaseValue(actor.getAttribute(mana()).getBaseValue());actor.getAttribute(mana()).getModifiers().forEach(detached::addTransientModifier);equipped.getAttributeModifiers(f.removed()).get(mana()).forEach(m->detached.removeModifier(m.getId()));for(var old:direct.outgoing().getOrDefault(mana(),List.of()))detached.removeModifier(old.id());for(var value:direct.incoming().getOrDefault(mana(),List.of()))detached.addTransientModifier(new AttributeModifier(value.id(),"Native detached integration",value.amount(),value.operation()));double expected=detached.getValue();
      String joint=String.join("\n",BuildPlanOverview.combined(actor,Map.of(f.removed(),ItemStack.EMPTY)));String single=String.join("\n",PlayerAttributeProjection.inspect(actor,ItemStack.EMPTY,equipped,f.removed()));String row=BuiltInRegistries.ATTRIBUTE.getKey(mana())+" | current "+String.format(Locale.ROOT,"%.4f",before)+" | projected "+String.format(Locale.ROOT,"%.4f",expected);
      h.assertTrue(joint.contains("VERIFIED ATLAS SET REPLACEMENT")&&single.contains("VERIFIED ATLAS SET REPLACEMENT")&&joint.contains(row)&&single.contains(row)&&actor.getAttributeValue(mana())==before,"Joint and single-slot set results disagree: "+joint+" / "+single);for(var slot:EquipmentSlot.values())h.assertTrue(ItemStack.matches(standardBefore.get(slot),actor.getItemBySlot(slot)),"Preview equipped planned gear");h.succeed();
   }
   @GameTest(template="empty") public static void productionPendingNativeSetsWithholdEveryJointNumericRow(GameTestHelper h){
      var f=nativeFixture(h);var active=AtlasSetProjection.expected(f.snapshot(),worn(f.actor())).stream().filter(v->v.modifier().getAmount()!=0).findFirst().orElseThrow();f.actor().getAttribute(active.attribute()).removeModifier(active.modifier().getId());String text=String.join("\n",BuildPlanOverview.combined(f.actor(),Map.of(f.removed(),ItemStack.EMPTY)));
      h.assertTrue(text.contains("Wait one second")&&!text.contains(" | projected "),"Unsynchronized set produced partial joint totals: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void changedEquipmentInvalidatesPreviouslyCapturedSetDelta(GameTestHelper h){
      var actor=h.makeMockPlayer();var delta=AtlasSetProjection.inspect(actor,Map.of());actor.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.STICK));rejects(h,()->delta.verify(actor),"Changed equipment passed final native reconciliation");h.succeed();
   }
   @GameTest(template="empty") public static void setSnapshotsOutsideSupportedScopeWithholdNumericIntegration(GameTestHelper h){
      var actor=h.makeMockPlayer();rejects(h,()->AtlasSetProjection.reconcile(actor,Map.of(),new AtlasSetPreview.Snapshot(AtlasSetPreview.State.UNAVAILABLE,false,List.of())),"Unknown native API was treated as an empty set catalog");h.succeed();
   }
   @GameTest(template="empty") public static void savedPlanStandardCurioAndAtlasSetsUseOneVerifiedPreview(GameTestHelper h){
      var f=nativeFixture(h);var actor=f.actor();var book=new ItemStack(com.blueeyespark.schoolequipment.registry.ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());actor.getInventory().setItem(8,book);
      var helmet=new ItemStack(Items.DIAMOND_HELMET);actor.getInventory().setItem(7,helmet);var address=CurioPlanInspection.slots(actor).stream().map(CurioPlanInspection.Slot::address).filter(a->a.identifier().equals("spellbook")).findFirst().orElseThrow();
      var curioId=id("irons_spellbooks:iron_spell_book");var curio=new ItemStack(BuiltInRegistries.ITEM.get(curioId));top.theillusivec4.curios.api.CuriosApi.addModifier(curio,Attributes.LUCK,"Integrated plan",UUID.randomUUID(),2,AttributeModifier.Operation.ADDITION,address.identifier());actor.getInventory().setItem(6,curio);
      h.assertTrue(GrimoireBuildPlans.change(actor,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Integrated set plan",1).success(),"Create failed");var plan=GrimoireBuildPlans.list(book).get(0).id();
      h.assertTrue(GrimoireBuildPlans.change(actor,book,1,GrimoireBuildPlans.Action.ADD_ITEM,plan,"minecraft:diamond_helmet",1).success()&&GrimoireBuildPlans.change(actor,book,2,GrimoireBuildPlans.Action.ADD_ITEM,plan,curioId.toString(),1).success(),"Goals failed");
      h.assertTrue(PlanEquipmentChoices.save(actor,book,plan,3,0,id("minecraft:diamond_helmet"),helmet,EquipmentSlot.HEAD.ordinal()).success()&&PlanEquipmentChoices.save(actor,book,plan,3,1,curioId,curio,-1,address).success(),"Exact standard/Curio selection failed");
      var bookBefore=book.save(new net.minecraft.nbt.CompoundTag());var report=BuildPlanOverview.inspect(actor,book,plan,3,BuildPlanOverview.Mode.OWNED_UNIQUE);String text=String.join("\n",report.lines());
      h.assertTrue(report.available()&&text.contains("VERIFIED ATLAS SET REPLACEMENT")&&text.contains("minecraft:generic.luck | current 0.0000 | projected 2.0000")&&text.contains(AtlasSetPreview.HEADING)&&!text.contains("UNAVAILABLE")&&bookBefore.equals(book.save(new net.minecraft.nbt.CompoundTag()))&&CurioPlanInspection.slots(actor).stream().allMatch(v->v.stack().isEmpty()),"Saved plan components disagreed or preview mutated state: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void nativeTierAndIncomingItemUuidCollisionWithholdsWholeJointTotal(GameTestHelper h){
      var f=nativeFixture(h);var actor=f.actor();var nativeTier=AtlasSetProjection.expected(f.snapshot(),worn(actor)).stream().filter(v->v.modifier().getAmount()!=0).findFirst().orElseThrow();var role=f.removed();var candidate=actor.getItemBySlot(role).copy();candidate.addAttributeModifier(nativeTier.attribute(),new AttributeModifier(nativeTier.modifier().getId(),"Conflicting item UUID",1,nativeTier.modifier().getOperation()),role);
      String text=String.join("\n",BuildPlanOverview.combined(actor,Map.of(role,candidate)));h.assertTrue(text.contains("UNAVAILABLE")&&!text.contains(" | projected "),"Incoming item and native set UUID were counted together: "+text);h.succeed();
   }

   @GameTest(template="empty") public static void changedLiveSetModifiersFailFinalVerificationWithoutGearOrConfigChange(GameTestHelper h){
      var f=nativeFixture(h);var actor=f.actor();var delta=AtlasSetProjection.inspect(actor,Map.of());var active=AtlasSetProjection.expected(f.snapshot(),worn(actor)).stream().filter(v->v.modifier().getAmount()!=0).findFirst().orElseThrow();actor.getAttribute(active.attribute()).removeModifier(active.modifier().getId());rejects(h,()->delta.verify(actor),"Final verification accepted changed native modifiers with identical gear/configuration");h.succeed();
   }

}
