package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.EquipmentPlanningSnapshotPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.upgrade.RelicProvenance;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class RelicAppraisalGameTests {
   private static boolean has(List<String> lines, String text) { return lines.stream().anyMatch(s -> s.contains(text)); }
   private static CompoundTag historyEntry(String orb, int count) {
      var entry = new CompoundTag(); entry.putString("Orb", orb); entry.putInt("AppliedCount", count);
      entry.putString("Provider", "test"); entry.putString("Reagent", "minecraft:amethyst_shard");
      entry.putString("Decision", "historical checkpoint"); return entry;
   }
   @GameTest(template="empty") public static void baseAppraisalDoesNotInventSalvageEntitlement(GameTestHelper h) {
      var lines = RelicAppraisal.inspect(h.makeMockPlayer(), new ItemStack(Items.DIAMOND_CHESTPLATE), false);
      h.assertTrue(has(lines,"base example") && has(lines,"estimate withheld") && !has(lines,"Insight."), "Synthetic example advertised a return entitlement"); h.succeed();
   }
   @GameTest(template="empty") public static void ownedStackQuoteIsOneItemNotTheWholePurchase(GameTestHelper h) {
      var item = new ItemStack(Items.BOOKSHELF,16); RelicBuybackService.markPurchase(item,1600,"test:market");
      var before = item.save(new CompoundTag()); var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
      h.assertTrue(has(lines,"One-item exchange return estimate: 50 Insight") && has(lines,"pooled stackable")
         && before.equals(item.save(new CompoundTag())) && item.getCount()==16,"Appraisal multiplied refund or rewrote receipt/stack"); h.succeed();
   }
   @GameTest(template="empty") public static void damagedEquipmentEstimateMatchesCurrentTransactionQuote(GameTestHelper h) {
      var item=new ItemStack(Items.IRON_SWORD); item.setDamageValue(item.getMaxDamage()/2);
      int expected=RelicBuybackService.quote(item); var before=item.save(new CompoundTag());
      var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
      h.assertTrue(has(lines,"One-item salvage estimate: "+expected+" Insight") && has(lines,"Checkout revalidates")
         && before.equals(item.save(new CompoundTag())),"Appraisal used a different durability/value rule or mutated equipment"); h.succeed();
   }
   @GameTest(template="empty") public static void historicalProvenanceDoesNotBecomeActiveUpgrades(GameTestHelper h) {
      var item=new ItemStack(Items.IRON_HELMET); var history=new ListTag();history.add(historyEntry("test:old_orb",8));item.getOrCreateTag().put(RelicProvenance.ROOT,history);
      var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
      h.assertTrue(has(lines,"Installed orbs: none reported") && has(lines,"NOT extra active upgrade counts")
         && has(lines,"recorded count 8") && !has(lines,"Installed orb: test:old_orb"),"Provenance was conflated with installed investment");h.succeed();
   }
   @GameTest(template="empty") public static void actualInstalledDefinitionIsReportedSeparately(GameTestHelper h) {
      var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      var orb=registry.keySet().stream().sorted(Comparator.comparing(Object::toString)).findFirst().orElseThrow();
      var item=new ItemStack(Items.IRON_HELMET);var root=new CompoundTag();var upgrades=new CompoundTag();upgrades.putInt(orb.toString(),2);
      root.put(UpgradeData.UPGRADES,upgrades);root.putString(UpgradeData.SLOT,"head");item.getOrCreateTag().put(UpgradeData.NBT,root);
      var before=item.save(new CompoundTag());var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
      h.assertTrue(has(lines,"Installed orb: "+orb+" | count 2") && has(lines,"no retained records")
         && before.equals(item.save(new CompoundTag())),"Actual native counts lost or fabricated provenance");h.succeed();
   }
   @GameTest(template="empty") public static void unknownOrbCannotBeAppraisedAsAnEmptyFreshItem(GameTestHelper h) {
      var item=new ItemStack(Items.IRON_HELMET);var root=new CompoundTag();var upgrades=new CompoundTag();upgrades.putInt("missing:orb",3);
      root.put(UpgradeData.UPGRADES,upgrades);item.getOrCreateTag().put(UpgradeData.NBT,root);var before=item.save(new CompoundTag());
      var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
      h.assertTrue(has(lines,"unresolved or malformed") && !has(lines,"Installed orbs: none") && before.equals(item.save(new CompoundTag())),"Missing definition silently discarded");h.succeed();
   }
   @GameTest(template="empty") public static void malformedUpgradeContainersRejectFreshCapacityClaims(GameTestHelper h) {
      for(boolean badRoot:List.of(true,false)) {
         var item=new ItemStack(Items.IRON_HELMET);
         if(badRoot)item.getOrCreateTag().putString(UpgradeData.NBT,"not a compound");
         else {var root=new CompoundTag();root.putString(UpgradeData.UPGRADES,"not a map");item.getOrCreateTag().put(UpgradeData.NBT,root);}
         var before=item.save(new CompoundTag());boolean rejected=false;
         try{EquipmentPlanning.upgradesForPlanning(item,h.getLevel().registryAccess());}catch(IllegalArgumentException expected){rejected=true;}
         var report=EquipmentPlanning.inspect(h.makeMockPlayer(),item,ItemStack.EMPTY,EquipmentSlot.HEAD,1,2,"Owned fixture");
         h.assertTrue(rejected && has(report.details(),"unresolved or malformed") && has(report.orbs(),"Upgrade data unavailable")
            && before.equals(item.save(new CompoundTag())),"Malformed upgrade structure became a fresh capacity budget");
      }h.succeed();
   }
   @GameTest(template="empty") public static void excessiveSavedOrbMapsStayUnresolvedAndUntouched(GameTestHelper h) {
      var item=new ItemStack(Items.IRON_HELMET);var root=new CompoundTag();var upgrades=new CompoundTag();
      for(int i=0;i<=EquipmentPlanning.MAX_SAVED_ORBS;i++)upgrades.putInt("test:orb_"+i,1);
      root.put(UpgradeData.UPGRADES,upgrades);item.getOrCreateTag().put(UpgradeData.NBT,root);var before=item.save(new CompoundTag());
      boolean rejected=false;
      try{EquipmentPlanning.upgradesForPlanning(item,h.getLevel().registryAccess());}catch(IllegalArgumentException expected){rejected=expected.getMessage().contains("inspection limit");}
      var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
      h.assertTrue(rejected && has(lines,"exceeds inspection limits") && !has(lines,"Installed orbs: none") && before.equals(item.save(new CompoundTag())),"Oversized saved map was decoded as empty investment or rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void overflowingNativeUpgradeTotalsCannotBecomeFreshCapacity(GameTestHelper h) {
      var ids=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).keySet().stream()
         .sorted(Comparator.comparing(Object::toString)).limit(2).toList();
      h.assertTrue(ids.size()==2,"Fixture needs two installed orb definitions");
      var item=new ItemStack(Items.IRON_HELMET);var root=new CompoundTag();var upgrades=new CompoundTag();
      for(var id:ids)upgrades.putInt(id.toString(),Integer.MAX_VALUE);
      root.put(UpgradeData.UPGRADES,upgrades);root.putString(UpgradeData.SLOT,"head");item.getOrCreateTag().put(UpgradeData.NBT,root);
      var before=item.save(new CompoundTag());boolean rejected=false;
      try{EquipmentPlanning.upgradesForPlanning(item,h.getLevel().registryAccess());}catch(IllegalArgumentException expected){rejected=expected.getMessage().contains("integer range");}
      var report=EquipmentPlanning.inspect(h.makeMockPlayer(),item,ItemStack.EMPTY,EquipmentSlot.HEAD,1,2,"Owned fixture");
      h.assertTrue(rejected && has(report.orbs(),"Upgrade data unavailable") && has(report.details(),"unresolved or malformed")
         && before.equals(item.save(new CompoundTag())),"Overflowed native total claimed fresh capacity or rewrote item");h.succeed();
   }
   @GameTest(template="empty") public static void historicalTextIsBoundedAndCannotInjectFormatting(GameTestHelper h) {
      var item=new ItemStack(Items.IRON_HELMET);var history=new ListTag();
      for(int i=0;i<50;i++)history.add(historyEntry("test:orb_"+i+"\n\u00a7c"+"x".repeat(1000),i));
      item.getOrCreateTag().put(RelicProvenance.ROOT,history);var before=item.save(new CompoundTag());
      var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
      h.assertTrue(lines.size()<80 && lines.stream().allMatch(s->s.length()<=RelicAppraisal.MAX_TEXT && !s.contains("\n") && !s.contains("\u00a7"))
         && lines.stream().filter(s->s.startsWith("Provenance:")).count()==32 && !has(lines,"test:orb_0\n")
         && before.equals(item.save(new CompoundTag())),"Unbounded/formatted provenance reached report or rewrote item");h.succeed();
   }
   @GameTest(template="empty") public static void appraisalReportRetainsWireCorrelationAndBounds(GameTestHelper h) {
      var report=EquipmentPlanning.inspect(h.makeMockPlayer(),new ItemStack(Items.IRON_CHESTPLATE),ItemStack.EMPTY,EquipmentSlot.CHEST,1,2,"Owned fixture");
      var packet=new EquipmentPlanningSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),report);
      var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{EquipmentPlanningSnapshotPacket.encode(packet,buf);var decoded=EquipmentPlanningSnapshotPacket.decode(buf);
         h.assertTrue(decoded.equals(packet) && has(decoded.report().details(),"APPRAISAL: owned variant"),"Appraisal/correlation lost in existing report packet");
      }finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void appraisalProtectsBooksAndShowsOrdinaryItemQuotes(GameTestHelper h) {
      for(var item:List.of(new ItemStack(ModItems.MASTER_GRIMOIRE.get()))) {
         var lines=RelicAppraisal.inspect(h.makeMockPlayer(),item,true);
         h.assertTrue(has(lines,"No positive one-item") && !has(lines,"One-item salvage estimate:"),"Appraisal invented a salvage path for protected/ineligible item");
      }
      var ordinary=RelicAppraisal.inspect(h.makeMockPlayer(),new ItemStack(Items.DIRT),true);
      h.assertTrue(has(ordinary,"One-item salvage estimate:") && RelicBuybackService.quote(new ItemStack(Items.DIRT))==1,"Appraisal omitted ordinary item buyback");h.succeed();
   }
   @GameTest(template="empty") public static void appraisalNeverNormalizesOldReceiptsOrChangesPlayerState(GameTestHelper h) {
      var p=h.makeMockPlayer();var item=new ItemStack(Items.BOOKSHELF,4);var receipt=new CompoundTag();
      receipt.putInt("Paid",100);receipt.putInt("Buyback",50);receipt.putString("Source","test:old");receipt.putString("Order",UUID.randomUUID().toString());
      item.getOrCreateTag().put(RelicBuybackService.ROOT,receipt);item.getOrCreateTag().putString("ForeignData","preserve");p.getInventory().setItem(0,item);
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.setInsight(book,777);p.getInventory().setItem(1,book);
      var before=item.save(new CompoundTag());var bookBefore=book.save(new CompoundTag());
      var lines=RelicAppraisal.inspect(p,item,true);
      h.assertTrue(has(lines,"legacy/nonstackable") && before.equals(item.save(new CompoundTag())) && bookBefore.equals(book.save(new CompoundTag()))
         && p.getInventory().getItem(0)==item && item.getCount()==4,"Read-only appraisal normalized a receipt, moved gear or charged currency");h.succeed();
   }
}
