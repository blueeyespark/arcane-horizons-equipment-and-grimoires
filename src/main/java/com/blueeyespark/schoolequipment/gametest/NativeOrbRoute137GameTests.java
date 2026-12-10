package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class NativeOrbRoute137GameTests {
   @GameTest(template="empty") public static void nativeAnvilPreviewValidatesRealOutputWithoutSpendingItemsOrXp(GameTestHelper h){
      var p=h.makeMockPlayer();p.experienceLevel=12;p.getInventory().setItem(8,new ItemStack(Items.DIAMOND,17));
      var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      var type=registry.holders().filter(holder->OrbUpgrades.cap(holder.value())>=0&&holder.value().containerItem().isPresent()).findFirst().orElseThrow();
      var orb=type.unwrapKey().orElseThrow().location();var reagent=type.value().containerItem().orElseThrow().copy();var base=new ItemStack(Items.DIAMOND_HELMET);var baseBefore=base.save(new CompoundTag());var reagentBefore=reagent.save(new CompoundTag());var inventory=p.getInventory().save(new ListTag()).copy();
      var result=NativeOrbRoutePlanning.previewStep(p,base,reagent,orb);
      h.assertTrue(!result.isEmpty()&&UpgradeGoalProgress.exactCount(EquipmentPlanning.upgradesForPlanning(result,h.getLevel().registryAccess()),orb)==1&&baseBefore.equals(base.save(new CompoundTag()))&&reagentBefore.equals(reagent.save(new CompoundTag()))&&inventory.equals(p.getInventory().save(new ListTag()))&&p.experienceLevel==12,"Native preview changed original inputs, inventory or XP");h.succeed();
   }
   @GameTest(template="empty") public static void nativeRouteCountsMissingExactReagentsAndDoesNotGrantThem(GameTestHelper h){
      var p=h.makeMockPlayer();var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);var type=registry.holders().filter(holder->OrbUpgrades.cap(holder.value())>=0&&holder.value().containerItem().isPresent()).findFirst().orElseThrow();
      var target=new GrimoireBuildPlans.Target(GrimoireBuildPlans.Kind.UPGRADE,ResourceLocation.tryParse("minecraft:diamond_helmet"),type.unwrapKey().orElseThrow().location(),1);
      var result=NativeOrbRoutePlanning.describe(p,new ItemStack(Items.DIAMOND_HELMET),List.of(target),false);
      h.assertTrue(result.status()==NativeOrbRoutePlanning.Status.VALIDATED&&result.applications()==1&&result.missingReagents()==1&&p.getInventory().isEmpty(),"Native route lost deficit or falsely delivered reagents: "+result);h.succeed();
   }
   @GameTest(template="empty") public static void nativeXpCostIsUnknownOutsideAuditedProviderVersion(GameTestHelper h){
      h.assertTrue(NativeOrbRoutePlanning.nativeXpLevels("1.20.1-3.16.3",3).orElse(-1)==0&&NativeOrbRoutePlanning.nativeXpLevels("future",3).isEmpty()&&NativeOrbRoutePlanning.nativeXpLevels("future",0).orElse(-1)==0&&NativeOrbRoutePlanning.nativeXpLevels("1.20.1-3.16.3",129).isEmpty(),"Native XP cost was invented or inspection bound bypassed");h.succeed();
   }
   @GameTest(template="empty") public static void wrongReagentCannotCertifyAnOrbApplication(GameTestHelper h){
      var p=h.makeMockPlayer();boolean rejected=false;try{NativeOrbRoutePlanning.previewStep(p,new ItemStack(Items.DIAMOND_HELMET),new ItemStack(Items.DIRT),ResourceLocation.tryParse("test:wrong"));}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected&&p.getInventory().isEmpty(),"Wrong reagent produced certified output");h.succeed();
   }
}
