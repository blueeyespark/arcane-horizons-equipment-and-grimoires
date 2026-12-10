package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.upgrade.*;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.gametest.*;
@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class EquipmentBonus139GameTests {
   private static EquipmentBonusBreakdown.Result inspect(GameTestHelper h,ItemStack stack){return EquipmentBonusBreakdown.inspect(stack,EquipmentSlot.HEAD,h.getLevel().registryAccess());}
   private static ItemStack convergence(GameTestHelper h){
      var types=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).holders().filter(holder->{var id=OrbUpgrades.id(holder.value());return id!=null&&OrbLimits.rule(id.toString()).category()==OrbLimits.Category.SCHOOL_POWER;}).toList();
      var seen=new HashSet<ResourceLocation>();var counts=new CompoundTag();for(var holder:types)if(seen.add(OrbUpgrades.id(holder.value()))){counts.putInt(holder.unwrapKey().orElseThrow().location().toString(),1);if(seen.size()==3)break;}
      h.assertTrue(seen.size()==3,"Convergence fixture needs three native school types");var root=new CompoundTag();root.put(UpgradeData.UPGRADES,counts);root.putString(UpgradeData.SLOT,"head");var stack=new ItemStack(Items.DIAMOND_HELMET);stack.getOrCreateTag().put(UpgradeData.NBT,root);return stack;
   }
   private static void withNativeCache(GameTestHelper h,Runnable action){
      // Native API fixture precondition, scoped to this synchronous test. Never repair global caches in production inspection.
      var cache=io.redspace.ironsspellbooks.api.backwards_compat.UpgradeTypeCache.CACHE;var before=new HashMap<>(cache);
      try{h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).holders().forEach(holder->cache.put(holder.unwrapKey().orElseThrow(),holder));action.run();}
      finally{cache.clear();cache.putAll(before);}
   }
   @GameTest(template="empty") public static void plainNativeArmorHasNoInventedAhBonus(GameTestHelper h){
      var stack=new ItemStack(Items.DIAMOND_HELMET);var before=stack.save(new CompoundTag());var report=inspect(h,stack);h.assertTrue(report.available()&&report.rows().stream().allMatch(row->row.difference()==0)&&report.rows().stream().anyMatch(row->row.attribute().id().toString().equals("minecraft:generic.armor")&&row.baseline()==3)&&before.equals(stack.save(new CompoundTag()))&&!OrbAttributeInspection.baseline(),"Plain native armor gained AH attribution or was changed");h.succeed();
   }
   @GameTest(template="empty") public static void actualConvergenceSeparatesNativeBaselineAndRestoresLiveBehavior(GameTestHelper h){withNativeCache(h,()->{
      var stack=convergence(h);var before=stack.save(new CompoundTag());var live=EquipmentPlanning.attributes(stack,EquipmentSlot.HEAD);double expectedMana=OrbUpgrades.convergenceMana(OrbUpgrades.effective(EquipmentPlanning.upgradesForPlanning(stack,h.getLevel().registryAccess())));var report=inspect(h,stack);
      h.assertTrue(report.available()&&report.rows().stream().anyMatch(row->row.attribute().id().getPath().equals("max_mana")&&row.difference()==expectedMana&&expectedMana>0)&&report.rows().stream().anyMatch(row->row.attribute().id().getPath().equals("spell_power")&&row.difference()>0)&&live.equals(EquipmentPlanning.attributes(stack,EquipmentSlot.HEAD))&&before.equals(stack.save(new CompoundTag()))&&!OrbAttributeInspection.baseline(),"AH convergence was not separated or native behavior/state leaked: "+report);});h.succeed();
   }
   @GameTest(template="empty") public static void namingAModifierLikeOurFeatureDoesNotClaimOwnership(GameTestHelper h){
      var stack=new ItemStack(Items.STICK);stack.addAttributeModifier(Attributes.LUCK,new AttributeModifier(UUID.randomUUID(),"Master Class Convergence",2,AttributeModifier.Operation.ADDITION),EquipmentSlot.HEAD);var report=inspect(h,stack);
      h.assertTrue(report.available()&&report.rows().size()==1&&report.rows().get(0).baseline()==2&&report.rows().get(0).difference()==0,"Modifier name spoof fabricated AH ownership");h.succeed();
   }
   @GameTest(template="empty") public static void nestedBaselineScopeRestoresStateAfterExceptions(GameTestHelper h){
      h.assertTrue(!OrbAttributeInspection.baseline(),"Baseline leaked before inspection");OrbAttributeInspection.providerBaseline(()->{h.assertTrue(OrbAttributeInspection.baseline(),"Outer scope missing");try{OrbAttributeInspection.providerBaseline(()->{throw new IllegalArgumentException("Fixture");});}catch(IllegalArgumentException expected){}h.assertTrue(OrbAttributeInspection.baseline(),"Nested exception removed outer scope");return null;});h.assertTrue(!OrbAttributeInspection.baseline(),"Baseline leaked after nested inspection");h.succeed();
   }
   @GameTest(template="empty") public static void changingProviderValuesAreUnknownRatherThanOurBonus(GameTestHelper h){
      var stack=new ItemStack(Items.STICK);String marker=UUID.randomUUID().toString();stack.getOrCreateTag().putString("fixture",marker);var counter=new java.util.concurrent.atomic.AtomicInteger();UUID uuid=UUID.randomUUID();
      java.util.function.Consumer<ItemAttributeModifierEvent> listener=event->{if(event.getItemStack().hasTag()&&event.getItemStack().getTag().getString("fixture").equals(marker))event.addModifier(Attributes.LUCK,new AttributeModifier(uuid,"Dynamic fixture",counter.incrementAndGet(),AttributeModifier.Operation.ADDITION));};
      MinecraftForge.EVENT_BUS.addListener(listener);try{var report=inspect(h,stack);h.assertTrue(!report.available()&&report.rows().isEmpty()&&!OrbAttributeInspection.baseline(),"Provider drift became AH attribution");}finally{MinecraftForge.EVENT_BUS.unregister(listener);}h.succeed();
   }
   @GameTest(template="empty") public static void malformedOrUnknownOrbDataNeverBecomesCleanNativeBaseline(GameTestHelper h){
      for(boolean malformed:new boolean[]{false,true}){var stack=new ItemStack(Items.DIAMOND_HELMET);if(malformed)stack.getOrCreateTag().putString(UpgradeData.NBT,"invalid");else{var root=new CompoundTag();var counts=new CompoundTag();counts.putInt("missing:orb",1);root.put(UpgradeData.UPGRADES,counts);stack.getOrCreateTag().put(UpgradeData.NBT,root);}var before=stack.save(new CompoundTag());var report=inspect(h,stack);h.assertTrue(!report.available()&&report.rows().isEmpty()&&before.equals(stack.save(new CompoundTag()))&&!OrbAttributeInspection.baseline(),"Unknown investment became native baseline");}h.succeed();
   }
   @GameTest(template="empty") public static void inspectorConnectsBreakdownForTargetAndEquippedWithoutMutatingPlayer(GameTestHelper h){withNativeCache(h,()->{
      var p=h.makeMockPlayer();var target=convergence(h);var worn=new ItemStack(Items.IRON_HELMET);var before=target.save(new CompoundTag());var report=EquipmentPlanning.inspect(p,target,worn,EquipmentSlot.HEAD,0,1,"Comparison fixture");
      h.assertTrue(report.comparison().stream().anyMatch(line->line.equals("NATIVE / AH ORB BREAKDOWN"))&&report.comparison().stream().anyMatch(line->line.startsWith("TARGET |")&&line.contains("AH-dependent change"))&&report.comparison().stream().anyMatch(line->line.startsWith("EQUIPPED |")&&line.contains("AH-dependent change"))&&before.equals(target.save(new CompoundTag()))&&p.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),"Planning/appraisal comparison missed attribution or changed live items");});h.succeed();
   }
   @GameTest(template="empty") public static void multiplierBreakdownKeepsCoefficientOperationsSeparate(GameTestHelper h){
      var stack=new ItemStack(Items.STICK);for(var entry:List.of(new AttributeModifier(UUID.randomUUID(),"Base",.2,AttributeModifier.Operation.MULTIPLY_BASE),new AttributeModifier(UUID.randomUUID(),"Total",.5,AttributeModifier.Operation.MULTIPLY_TOTAL)))stack.addAttributeModifier(Attributes.LUCK,entry,EquipmentSlot.HEAD);
      var report=inspect(h,stack);h.assertTrue(report.available()&&report.rows().size()==2&&report.rows().stream().allMatch(row->row.difference()==0)&&report.rows().stream().anyMatch(row->row.attribute().operation()==AttributeModifier.Operation.MULTIPLY_TOTAL&&row.baseline()==.5),"Multiplier sources flattened or assigned fabricated AH contribution");h.succeed();
   }
   @GameTest(template="empty") public static void nativeDeduplicatedUuidDoesNotInventAnAhContribution(GameTestHelper h){
      var stack=new ItemStack(Items.STICK);UUID same=UUID.randomUUID();stack.addAttributeModifier(Attributes.LUCK,new AttributeModifier(same,"Duplicate A",2,AttributeModifier.Operation.ADDITION),EquipmentSlot.HEAD);stack.addAttributeModifier(Attributes.LUCK,new AttributeModifier(same,"Duplicate B",.2,AttributeModifier.Operation.MULTIPLY_BASE),EquipmentSlot.HEAD);
      var report=inspect(h,stack);h.assertTrue(report.available()&&report.rows().size()==1&&report.rows().stream().allMatch(row->row.difference()==0)&&!OrbAttributeInspection.baseline(),"Native modifier UUID deduplication was misrepresented as an AH bonus");h.succeed();
   }
   @GameTest(template="empty") public static void coldNativeCacheRemainsUnavailableWithoutFabricatingOrChangingState(GameTestHelper h){
      var stack=convergence(h);var before=stack.save(new CompoundTag());var cache=io.redspace.ironsspellbooks.api.backwards_compat.UpgradeTypeCache.CACHE;var cached=new HashMap<>(cache);try{cache.clear();var report=inspect(h,stack);h.assertTrue(!report.available()&&report.rows().isEmpty()&&before.equals(stack.save(new CompoundTag()))&&cache.isEmpty()&&!OrbAttributeInspection.baseline(),"Cold native cache became guessed attribution or was globally repaired");}finally{cache.clear();cache.putAll(cached);}h.succeed();
   }
}
