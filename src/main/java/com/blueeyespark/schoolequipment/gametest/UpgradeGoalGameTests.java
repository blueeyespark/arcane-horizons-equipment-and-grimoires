package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;
import static com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class UpgradeGoalGameTests {
   private static final ResourceLocation ITEM = ResourceLocation.tryParse("minecraft:diamond_helmet");
   private static ResourceLocation orb(GameTestHelper h) {
      var registry = h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      return registry.keySet().stream().filter(id -> EquipmentPlanning.remaining(UpgradeData.NONE, registry.get(id)) >= 1).findFirst().orElseThrow();
   }
   private static ItemStack fixture(GameTestHelper h) {
      ItemStack b = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.persistBookId(b, UUID.randomUUID()); GrimoireData.setInsight(b, 1000);
      change(h.makeMockPlayer(), b, 0, Action.CREATE, NONE, "Orb plan", 0);
      change(h.makeMockPlayer(), b, revision(b), Action.ADD_ITEM, list(b).get(0).id(), ITEM.toString(), 1); return b;
   }
   private static Result save(GameTestHelper h, ItemStack b, String id, int amount) {
      return change(h.makeMockPlayer(), b, revision(b), Action.ADD_UPGRADE, list(b).get(0).id(), ITEM + "|" + id, amount);
   }
   @GameTest(template="empty")
   public static void orbGoalPersistsWithoutSpendingOrGranting(GameTestHelper h) {
      ItemStack b = fixture(h); var id = orb(h);
      h.assertTrue(save(h,b,id.toString(),1).success(), "Valid goal rejected");
      var restored = ItemStack.of(b.save(new CompoundTag())); var goals = list(restored).get(0).targets();
      h.assertTrue(goals.size()==2 && goals.get(1).kind()==Kind.UPGRADE && goals.get(1).orb().equals(id)
         && GrimoireData.insight(restored)==1000, "Goal lost exact orb reference or spent Insight"); h.succeed();
   }
   @GameTest(template="empty")
   public static void invalidOrbGoalsDoNotMutateBook(GameTestHelper h) {
      ItemStack b=fixture(h); var before=b.save(new CompoundTag()); var id=orb(h).toString();
      h.assertTrue(!save(h,b,id,0).success() && !save(h,b,id,65).success()
         && !save(h,b,"missing_provider:orb",1).success()
         && !change(h.makeMockPlayer(),b,revision(b),Action.ADD_UPGRADE,list(b).get(0).id(),"minecraft:stone|"+id,1).success()
         && before.equals(b.save(new CompoundTag())), "Invalid goal changed state"); h.succeed();
   }
   @GameTest(template="empty")
   public static void staleOrbGoalCannotReplay(GameTestHelper h) {
      ItemStack b=fixture(h); int rev=revision(b); String text=ITEM+"|"+orb(h);
      h.assertTrue(save(h,b,orb(h).toString(),1).success(), "Goal failed"); var before=b.save(new CompoundTag());
      h.assertTrue(!change(h.makeMockPlayer(),b,rev,Action.ADD_UPGRADE,list(b).get(0).id(),text,1).success()
         && before.equals(b.save(new CompoundTag())), "Stale goal mutated state"); h.succeed();
   }
   @GameTest(template="empty")
   public static void reagentsAloneNeverCompleteInstalledGoal(GameTestHelper h) {
      var goal=new Target(Kind.UPGRADE,ITEM,orb(h),1);
      var row=UpgradeGoalProgress.observe(h.makeMockPlayer(),goal,Map.of(ITEM,64));
      h.assertTrue(row.available() && !row.ready() && row.owned()==0 && row.route().contains("Acquire"), "Inventory counts became installed upgrades"); h.succeed();
   }
   @GameTest(template="empty")
   public static void installedExactOrbCompletesWithoutChangingItem(GameTestHelper h) {
      var p=h.makeMockPlayer(); var id=orb(h); ItemStack item=new ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET);
      CompoundTag data=new CompoundTag(), upgrades=new CompoundTag(); upgrades.putInt(id.toString(),1);
      data.put(UpgradeData.UPGRADES,upgrades); data.putString(UpgradeData.SLOT,"head"); item.getOrCreateTag().put(UpgradeData.NBT,data);
      p.getInventory().setItem(0,item); var before=item.save(new CompoundTag());
      var row=UpgradeGoalProgress.observe(p,new Target(Kind.UPGRADE,ITEM,id,1),Map.of());
      h.assertTrue(row.ready() && row.owned()==1 && before.equals(item.save(new CompoundTag())), "Installed goal miscounted or mutated gear");
      var parsed=EquipmentPlanning.upgradesForPlanning(item,h.getLevel().registryAccess());
      h.assertTrue(UpgradeGoalProgress.exactCount(parsed,ResourceLocation.tryParse("missing_provider:other"))==0, "Different orb definition counted"); h.succeed();
   }
   @GameTest(template="empty")
   public static void unavailableOrbRemainsIncomplete(GameTestHelper h) {
      var goal=new Target(Kind.UPGRADE,ITEM,ResourceLocation.tryParse("missing_provider:orb"),1);
      var row=UpgradeGoalProgress.observe(h.makeMockPlayer(),goal,Map.of());
      h.assertTrue(!row.available() && !row.ready() && row.target().equals(goal), "Unavailable goal became ready or lost reference"); h.succeed();
   }
   @GameTest(template="empty")
   public static void removingParentItemRemovesItsOrbGoals(GameTestHelper h) {
      ItemStack b=fixture(h); h.assertTrue(save(h,b,orb(h).toString(),1).success(), "Goal failed");
      change(h.makeMockPlayer(),b,revision(b),Action.REMOVE,list(b).get(0).id(),"",0);
      h.assertTrue(list(b).get(0).targets().isEmpty(), "Deleted item retained orphan goal"); h.succeed();
   }
   @GameTest(template="empty")
   public static void orbChoicesSurviveBoundedPacketRoundTrip(GameTestHelper h) {
      var report=new EquipmentPlanning.Report("Item","Base",0,1,"head",List.of(),List.of(),List.of(),
         List.of(new EquipmentPlanning.OrbChoice(orb(h),"Orb",3)));
      var packet=new EquipmentPlanningSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),report);
      FriendlyByteBuf buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try { EquipmentPlanningSnapshotPacket.encode(packet,buf);
         h.assertTrue(packet.equals(EquipmentPlanningSnapshotPacket.decode(buf)), "Orb choices lost on wire");
      } finally { buf.release(); } h.succeed();
   }
   @GameTest(template="empty")
   public static void goalSnapshotBoundsLongProviderRoutes(GameTestHelper h) {
      var row=new BuildPlanProgress.Row(new Target(Kind.UPGRADE,ITEM,orb(h),1),0,true,"x".repeat(3000));
      var view=new BuildPlanProgress.View(UUID.randomUUID(),"Goal",List.of(row));
      var packet=new BuildPlanSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),new BuildPlanProgress.Snapshot(3,NONE,List.of(view)),"Saved");
      FriendlyByteBuf buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try { BuildPlanSnapshotPacket.encode(packet,buf);
         h.assertTrue(packet.equals(BuildPlanSnapshotPacket.decode(buf)) && row.route().length()<=1024, "Goal or bounded route lost on wire");
      } finally { buf.release(); } h.succeed();
   }
   @GameTest(template="empty")
   public static void unknownInstalledOrbNeverBecomesFreshCapacity(GameTestHelper h) {
      var p=h.makeMockPlayer(); ItemStack item=new ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET);
      CompoundTag data=new CompoundTag(), upgrades=new CompoundTag(); upgrades.putInt("missing_provider:orb",2);
      data.put(UpgradeData.UPGRADES,upgrades); data.putString(UpgradeData.SLOT,"head"); item.getOrCreateTag().put(UpgradeData.NBT,data);
      p.getInventory().setItem(0,item); var before=item.save(new CompoundTag());
      var row=UpgradeGoalProgress.observe(p,new Target(Kind.UPGRADE,ITEM,orb(h),1),Map.of());
      h.assertTrue(!row.available() && !row.ready() && before.equals(item.save(new CompoundTag())), "Unknown installed investment was discarded"); h.succeed();
   }
}
