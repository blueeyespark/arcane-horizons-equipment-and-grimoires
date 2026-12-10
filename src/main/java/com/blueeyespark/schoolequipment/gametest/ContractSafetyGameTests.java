package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.ResearchContractsSnapshotPacket;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ContractSafetyGameTests {
   private static ResearchContracts.Definition rule(){return new ResearchContracts.Definition("test:award","Award","Observe worn equipment",1,ResearchContracts.Objective.WORN_EQUIPMENT,"test:hat",1,50);}
   private static Map<String,ResearchContracts.Definition> catalog(){var d=rule();return Map.of(d.id(),d);}
   private static CompoundTag paidSave(UUID player){
      var d=rule();var data=new ResearchContracts();data.accept(player,d.id(),0,catalog());
      data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed","test:hat",1,1,catalog());
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());data.claim(player,d.id(),d.ruleToken(),book,catalog());return data.save(new CompoundTag());
   }
   private static CompoundTag owner(CompoundTag root){return root.getList("Players",Tag.TAG_COMPOUND).getCompound(0);}
   private static CompoundTag entry(CompoundTag root){return owner(root).getList("Contracts",Tag.TAG_COMPOUND).getCompound(0);}
   private static void cannotPay(GameTestHelper h,ResearchContracts data,UUID player){
      var d=rule();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());data.accept(player,d.id(),2,catalog());
      data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed","test:hat",1,3,catalog());
      h.assertTrue(data.claim(player,d.id(),d.ruleToken(),book,catalog()).paid()==0 && GrimoireData.insight(book)==0,"Damaged record reopened paid award");
   }
   @GameTest(template="empty") public static void missingDistinctEvidenceDoesNotErasePaymentReceipt(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);entry(saved).remove("Equipment");var data=ResearchContracts.load(saved);var row=data.rows(player,catalog()).get(0);
      h.assertTrue(row.progress()==0 && row.claimed(),"Missing evidence erased receipt or fabricated completion");cannotPay(h,data,player);h.succeed();
   }
   @GameTest(template="empty") public static void malformedDefinitionCannotEraseLegacyVersionFourReceipt(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);saved.putInt("Version",4);owner(saved).remove("PaidContracts");entry(saved).getCompound("Definition").putString("Objective","FUTURE_OR_DAMAGED");
      var data=ResearchContracts.load(saved);var row=data.rows(player,catalog()).get(0);
      h.assertTrue(row.claimed() && !row.active() && row.progress()==0,"Legacy receipt required readable progress");cannotPay(h,data,player);h.succeed();
   }
   @GameTest(template="empty") public static void paymentReceiptsSurviveMissingProgressAndRepeatedReloads(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);owner(saved).put("Contracts",new ListTag());var data=ResearchContracts.load(saved);
      for(int i=0;i<3;i++)data=ResearchContracts.load(data.save(new CompoundTag()));
      h.assertTrue(data.rows(player,catalog()).get(0).claimed() && !data.rows(player,catalog()).get(0).active(),"Orphan receipt lost or fabricated acceptance");cannotPay(h,data,player);h.succeed();
   }
   @GameTest(template="empty") public static void orphanReceiptsDoNotLeakAcrossPlayerIdentities(GameTestHelper h){
      var owner=UUID.randomUUID();var saved=paidSave(owner);owner(saved).put("Contracts",new ListTag());var data=ResearchContracts.load(saved);var other=UUID.randomUUID();
      h.assertTrue(!data.rows(other,catalog()).get(0).claimed(),"Another player's receipt leaked");data.accept(other,rule().id(),2,catalog());
      h.assertTrue(data.rows(other,catalog()).get(0).active(),"Receipt blocked another player");h.succeed();
   }
   @GameTest(template="empty") public static void orphanReceiptsStillConsumeOwnershipCapacity(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);owner(saved).put("Contracts",new ListTag());var receipts=new ListTag();
      for(int i=0;i<ResearchContracts.MAX_CONTRACTS;i++)receipts.add(StringTag.valueOf("test:paid_"+i));owner(saved).put("PaidContracts",receipts);var data=ResearchContracts.load(saved);
      data.accept(player,rule().id(),2,catalog());h.assertTrue(!data.rows(player,catalog()).get(0).active(),"Receipt-only capacity was evicted or overflowed");h.succeed();
   }
   @GameTest(template="empty") public static void malformedReceiptListsArePreservedReadOnly(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);var bad=new ListTag();bad.add(new CompoundTag());owner(saved).put("PaidContracts",bad);var data=ResearchContracts.load(saved);
      cannotPay(h,data,player);h.assertTrue(data.save(new CompoundTag()).equals(saved),"Wrong-typed receipt list rewritten/lost");h.succeed();
   }
   @GameTest(template="empty") public static void invalidReceiptIdsArePreservedReadOnly(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);var bad=new ListTag();bad.add(StringTag.valueOf("not a valid id!"));owner(saved).put("PaidContracts",bad);var data=ResearchContracts.load(saved);
      cannotPay(h,data,player);h.assertTrue(data.save(new CompoundTag()).equals(saved),"Invalid receipt rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateOwnersCannotDropTheLaterPaymentReceipt(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);var owners=saved.getList("Players",Tag.TAG_COMPOUND);var first=owner(saved).copy();first.put("PaidContracts",new ListTag());first.put("Contracts",new ListTag());owners.add(0,first);
      var data=ResearchContracts.load(saved);cannotPay(h,data,player);h.assertTrue(data.save(new CompoundTag()).equals(saved),"Duplicate owner silently dropped receipt");h.succeed();
   }
   @GameTest(template="empty") public static void oversizedReceiptStorageDoesNotTruncatePaymentHistory(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);var receipts=new ListTag();for(int i=0;i<=ResearchContracts.MAX_CONTRACTS;i++)receipts.add(StringTag.valueOf("test:paid_"+i));
      owner(saved).put("PaidContracts",receipts);var data=ResearchContracts.load(saved);cannotPay(h,data,player);
      h.assertTrue(data.save(new CompoundTag()).equals(saved),"Oversized paid history truncated");h.succeed();
   }
   @GameTest(template="empty") public static void wrongTypedLegacyOwnerAndContractListsAreReadOnly(GameTestHelper h){
      for(String key:List.of("Players","Contracts")){
         var player=UUID.randomUUID();var saved=paidSave(player);saved.putInt("Version",4);owner(saved).remove("PaidContracts");
         var wrong=new ListTag();wrong.add(StringTag.valueOf("damaged"));
         if(key.equals("Players"))saved.put(key,wrong);else owner(saved).put(key,wrong);
         var data=ResearchContracts.load(saved);cannotPay(h,data,player);h.assertTrue(data.save(new CompoundTag()).equals(saved),"Wrong-typed "+key+" lost legacy claims");
      }h.succeed();
   }
   @GameTest(template="empty") public static void wrongSubjectEvidenceDoesNotSatisfyExactEquipmentRule(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);owner(saved).remove("PaidContracts");entry(saved).putBoolean("Claimed",false);
      var equipment=new ListTag();equipment.add(StringTag.valueOf("test:wrong_hat"));entry(saved).put("Equipment",equipment);entry(saved).putString("Subject","test:wrong_hat");
      var row=ResearchContracts.load(saved).rows(player,catalog()).get(0);h.assertTrue(row.progress()==0 && row.evidence().gain()==0,"Wrong saved subject satisfied exact filter or fabricated receipt");h.succeed();
   }
   @GameTest(template="empty") public static void claimedReceiptWithoutProgressRoundTripsOnWire(GameTestHelper h){
      var player=UUID.randomUUID();var saved=paidSave(player);owner(saved).put("Contracts",new ListTag());var rows=ResearchContracts.load(saved).rows(player,catalog());
      var packet=new ResearchContractsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),rows,"Receipt retained");var buffer=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ResearchContractsSnapshotPacket.encode(packet,buffer);h.assertTrue(packet.equals(ResearchContractsSnapshotPacket.decode(buffer)),"Receipt-only row rejected/lost on wire");}finally{buffer.release();}h.succeed();
   }
   private static ResearchContracts.Row row(boolean active,int progress,boolean available,boolean claimed){return new ResearchContracts.Row(rule(),active,progress,available,ResearchContracts.Evidence.NONE,claimed);}
   @GameTest(template="empty") public static void readyFilterExcludesPausedClaimedIncompleteAndOptionalRows(GameTestHelper h){
      var ready=row(true,1,true,false);var all=List.of(ready,row(true,0,true,false),row(false,0,true,false),row(true,1,false,false),row(false,0,true,true));
      h.assertTrue(ContractBoard.select(all,ContractBoard.Filter.READY).equals(List.of(ready)),"READY view included unclaimable rows");h.succeed();
   }
   @GameTest(template="empty") public static void doneFilterIncludesReceiptsWithoutInventingProgress(GameTestHelper h){
      var receipt=row(false,0,true,true);h.assertTrue(ContractBoard.matches(receipt,ContractBoard.Filter.DONE) && !ContractBoard.ready(receipt)
         && !ContractBoard.matches(receipt,ContractBoard.Filter.ACTIVE) && ContractBoard.status(receipt).contains("CLAIMED"),"Receipt-only state misrepresented");h.succeed();
   }
   @GameTest(template="empty") public static void pausedContractsAreSeparatedFromActiveAndReady(GameTestHelper h){
      var paused=row(true,0,false,false);h.assertTrue(ContractBoard.matches(paused,ContractBoard.Filter.PAUSED)
         && !ContractBoard.matches(paused,ContractBoard.Filter.ACTIVE) && !ContractBoard.ready(paused),"Paused rules offered an action");h.succeed();
   }
   @GameTest(template="empty") public static void boardSortingUsesStableIdentityAfterPriorityAndTitle(GameTestHelper h){
      var ready=row(true,1,true,false);var active=row(true,0,true,false);var optional=row(false,0,true,false);var done=row(true,1,true,true);
      var source=List.of(done,optional,active,ready);h.assertTrue(ContractBoard.select(source,ContractBoard.Filter.ALL).equals(List.of(ready,active,optional,done))
         && source.get(0)==done,"Board mutated source rows or sorted ready reward last");h.succeed();
   }
}
