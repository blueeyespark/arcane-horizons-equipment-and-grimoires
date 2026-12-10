package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchTrophiesGameTests {
   @GameTest(template="empty") public static void compactCabinetGeometryNeverOverlapsCardsControlsOrFooter(GameTestHelper h){
      for(int width=224;width<=650;width++)for(int height=170;height<=420;height++){
         var l=new TrophyCabinetLayout(width,height);
         h.assertTrue(l.previousX()+l.buttonWidth()+6<=l.nextX() && l.nextX()+l.buttonWidth()+6<=l.refreshX()
            && l.refreshX()+l.buttonWidth()<=width-14,"Cabinet controls overlap at "+width+"x"+height);
         h.assertTrue(l.rows()==0 || TrophyCabinetLayout.CARD_TOP+(l.rows()-1)*TrophyCabinetLayout.CARD_STEP+TrophyCabinetLayout.CARD_HEIGHT<=l.controlsY()-8,
            "Cabinet card overlaps footer at "+width+"x"+height);
         h.assertTrue(l.controlsY()+20<=l.pageY() && l.pageY()+9<=l.statusY() && l.statusY()+9<=height,
            "Cabinet footer lines overlap");
         h.assertTrue(l.lastPage(6)>=0 && (l.capacity()!=0 || l.lastPage(6)==0),"Zero-capacity paging failed");
      }h.succeed();
   }
   private static ResearchContracts.Definition definition(ResearchContracts.Objective objective){
      return new ResearchContracts.Definition("test:"+objective.name().toLowerCase(Locale.ROOT),"Test Research","Fixture",objective==ResearchContracts.Objective.FIELD_EXPEDITION?3:1,objective,objective==ResearchContracts.Objective.PRACTICAL_TRIAL?PracticalTrialCitation.subject(PracticalTrials.Kind.FINISHER):"",1,0);
   }
   private static ResearchContracts.Row completed(ResearchContracts.Objective objective){var d=definition(objective);return new ResearchContracts.Row(d,true,d.target(),true);}
   private static long earned(List<ResearchTrophies.Trophy> trophies){return trophies.stream().filter(ResearchTrophies.Trophy::earned).count();}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Invalid trophy data accepted");}
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   @GameTest(template="empty") public static void emptyEvidenceIsSixLockedCosmetics(GameTestHelper h){
      var trophies=ResearchTrophies.observe(List.of());h.assertTrue(trophies.size()==6 && earned(trophies)==0,"Empty evidence granted trophies");h.succeed();
   }
   @GameTest(template="empty") public static void everySupportedObjectiveAwardsOnlyRelevantBadges(GameTestHelper h){
      for(var objective:ResearchContracts.Objective.values()){
         var trophies=ResearchTrophies.observe(List.of(completed(objective)));
         int expected=objective==ResearchContracts.Objective.PRACTICE || objective==ResearchContracts.Objective.DISCOVERIES || objective==ResearchContracts.Objective.PRACTICAL_TRIAL?1:2;
         h.assertTrue(earned(trophies)==expected && trophies.get(0).earned(),"Objective trophy mapping failed: "+objective);
      }h.succeed();
   }
   @GameTest(template="empty") public static void allSixRequireTheirOwnWorldEvidence(GameTestHelper h){
      var rows=Arrays.stream(ResearchContracts.Objective.values()).map(ResearchTrophiesGameTests::completed).toList();
      h.assertTrue(earned(ResearchTrophies.observe(rows))==6,"Completed objective omitted");h.succeed();
   }
   @GameTest(template="empty") public static void inactiveAndReceiptOnlyRowsNeverProveCompletion(GameTestHelper h){
      var d=definition(ResearchContracts.Objective.PRACTICE);
      var rows=List.of(new ResearchContracts.Row(d,false,0,true,ResearchContracts.Evidence.NONE,true),new ResearchContracts.Row(d,false,d.target(),true));
      h.assertTrue(earned(ResearchTrophies.observe(rows))==0,"Unaccepted/payment-only evidence granted badge");h.succeed();
   }
   @GameTest(template="empty") public static void unfinishedOrOverTargetRowsDoNotProveCompletion(GameTestHelper h){
      var d=definition(ResearchContracts.Objective.FIELD_EXPEDITION);
      h.assertTrue(earned(ResearchTrophies.observe(List.of(new ResearchContracts.Row(d,true,2,true),new ResearchContracts.Row(d,true,4,true))))==0,"Partial or corrupt progress counted");h.succeed();
   }
   @GameTest(template="empty") public static void pausedCompletedEvidenceRemainsEarnedWithoutClaim(GameTestHelper h){
      var d=definition(ResearchContracts.Objective.CAST_VARIETY);
      h.assertTrue(earned(ResearchTrophies.observe(List.of(new ResearchContracts.Row(d,true,1,false))))==2,"Removed definition erased completed trophy");h.succeed();
   }
   @GameTest(template="empty") public static void displaySanitizesAuthorFormattingAndControls(GameTestHelper h){
      var d=new ResearchContracts.Definition("test:unsafe","\u00a7cBold\n\u202EName","Fixture",1,ResearchContracts.Objective.PRACTICE,"",1);
      String evidence=ResearchTrophies.observe(List.of(new ResearchContracts.Row(d,true,1,true))).get(0).evidence();
      h.assertTrue(evidence.equals("Completed: BoldName [test:unsafe]"),"Untrusted formatting survived: "+evidence);h.succeed();
   }
   @GameTest(template="empty") public static void evidenceChoiceIsStableRegardlessOfRowOrder(GameTestHelper h){
      var a=completed(ResearchContracts.Objective.CRAFTED_ITEMS);var b=completed(ResearchContracts.Objective.CAST_VARIETY);
      h.assertTrue(ResearchTrophies.observe(List.of(a,b)).equals(ResearchTrophies.observe(List.of(b,a))),"Evidence changed with map iteration order");h.succeed();
   }
   @GameTest(template="empty") public static void trophyEvidenceRejectsContradictoryStatesAndFormatting(GameTestHelper h){
      rejects(h,()->new ResearchTrophies.Trophy(ResearchTrophies.Badge.RESEARCHER,true,""));
      rejects(h,()->new ResearchTrophies.Trophy(ResearchTrophies.Badge.RESEARCHER,false,"Completed"));
      rejects(h,()->new ResearchTrophies.Trophy(ResearchTrophies.Badge.RESEARCHER,true,"\u00a7cCompleted"));
      rejects(h,()->new ResearchTrophies.Trophy(ResearchTrophies.Badge.RESEARCHER,true,"x".repeat(193)));h.succeed();
   }
   @GameTest(template="empty") public static void excessiveEvidenceListIsRejected(GameTestHelper h){
      rejects(h,()->ResearchTrophies.observe(Collections.nCopies(ResearchContracts.MAX_ROWS+1,completed(ResearchContracts.Objective.PRACTICE))));h.succeed();
   }
   @GameTest(template="empty") public static void snapshotDefensivelyCopiesRows(GameTestHelper h){
      var list=new ArrayList<>(ResearchTrophies.observe(List.of()));var packet=new ResearchTrophiesSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),list);list.clear();
      h.assertTrue(packet.trophies().size()==6,"Caller mutated snapshot");boolean rejected=false;try{packet.trophies().clear();}catch(UnsupportedOperationException expected){rejected=true;}h.assertTrue(rejected,"Snapshot is mutable");h.succeed();
   }
   @GameTest(template="empty") public static void snapshotRejectsMissingDuplicateAndReorderedBadges(GameTestHelper h){
      var list=new ArrayList<>(ResearchTrophies.observe(List.of()));var book=UUID.randomUUID();var request=UUID.randomUUID();
      rejects(h,()->new ResearchTrophiesSnapshotPacket(book,request,List.of()));
      list.set(1,list.get(0));rejects(h,()->new ResearchTrophiesSnapshotPacket(book,request,list));
      var swapped=new ArrayList<>(ResearchTrophies.observe(List.of()));Collections.swap(swapped,0,1);rejects(h,()->new ResearchTrophiesSnapshotPacket(book,request,swapped));h.succeed();
   }
   @GameTest(template="empty") public static void requestAndSnapshotWireRoundTripPreserveOwnerCorrelation(GameTestHelper h){
      var request=new RequestResearchTrophiesPacket(UUID.randomUUID(),UUID.randomUUID());var b=buffer();
      try{RequestResearchTrophiesPacket.encode(request,b);h.assertTrue(request.equals(RequestResearchTrophiesPacket.decode(b)),"Request changed");b.clear();
         var packet=new ResearchTrophiesSnapshotPacket(request.bookId(),request.requestId(),ResearchTrophies.observe(List.of(completed(ResearchContracts.Objective.CAST_VARIETY))));
         ResearchTrophiesSnapshotPacket.encode(packet,b);h.assertTrue(packet.equals(ResearchTrophiesSnapshotPacket.decode(b)),"Snapshot changed");
      }finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void staleAndCrossBookResponsesAreRejected(GameTestHelper h){
      var p=new ResearchTrophiesSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),ResearchTrophies.observe(List.of()));
      h.assertTrue(p.matches(p.bookId(),p.requestId()) && !p.matches(p.bookId(),null) && !p.matches(UUID.randomUUID(),p.requestId()) && !p.matches(p.bookId(),UUID.randomUUID()),"Bad response correlation");h.succeed();
   }
   @GameTest(template="empty") public static void decodeRejectsBadRowCountBeforeAllocatingRows(GameTestHelper h){
      for(int count:new int[]{-1,0,7,Integer.MAX_VALUE}){var b=buffer();try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(count);rejects(h,()->ResearchTrophiesSnapshotPacket.decode(b));}finally{b.release();}}h.succeed();
   }
   @GameTest(template="empty") public static void decodeRejectsRepeatedBadgesAndFormatting(GameTestHelper h){
      for(boolean duplicate:new boolean[]{true,false}){var b=buffer();try{
         b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(6);
         for(var badge:ResearchTrophies.Badge.values()){b.writeEnum(duplicate?ResearchTrophies.Badge.RESEARCHER:badge);b.writeBoolean(!duplicate);b.writeUtf(duplicate?"":"\u00a7cforged",192);}
         b.writeBoolean(false); // No selected title in this deliberately invalid badge snapshot.
         b.writeUtf("",ResearchTrophiesSnapshotPacket.MAX_NOTICE);
         b.writeBoolean(false); // No selected cover.
         b.writeBoolean(false);b.writeVarInt(0); // No bookmark/showcase; validate the malformed trophy itself.
         rejects(h,()->ResearchTrophiesSnapshotPacket.decode(b));
      }finally{b.release();}}h.succeed();
   }
   @GameTest(template="empty") public static void worldOwnedCompletionCannotTransferThroughCopiedBook(GameTestHelper h){
      var owner=UUID.randomUUID();var other=UUID.randomUUID();var data=ResearchContracts.get(h.getLevel());data.accept(owner,"practice",0);
      for(int i=1;i<=10;i++)data.observe(owner,ResearchLedger.Domain.CASTING,"spell_cast","irons_spellbooks:firebolt",1,i);
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());book.getOrCreateTag().putBoolean("ForgedTrophies",true);var copy=book.copy();
      h.assertTrue(copy.getTag().getBoolean("ForgedTrophies") && earned(ResearchTrophies.observe(data.rows(owner)))==1 && earned(ResearchTrophies.observe(data.rows(other)))==0,"Copied book transferred world-owned trophy");h.succeed();
   }
   @GameTest(template="empty") public static void retainedCompletionSurvivesReloadAndRemovedCatalog(GameTestHelper h){
      var owner=UUID.randomUUID();var data=new ResearchContracts();var d=definition(ResearchContracts.Objective.CRAFTED_ITEMS);var catalog=Map.of(d.id(),d);data.accept(owner,d.id(),0,catalog);
      data.observe(owner,ResearchLedger.Domain.CRAFTING,"item_crafted","minecraft:bookshelf",1,1,catalog);
      var saved=data.save(new CompoundTag());var restored=ResearchContracts.load(saved);var before=restored.save(new CompoundTag());
      h.assertTrue(earned(ResearchTrophies.observe(restored.rows(owner,Map.of())))==2 && before.equals(restored.save(new CompoundTag())),"Reload/removed catalog erased trophy or appraisal mutated storage");h.succeed();
   }
   @GameTest(template="empty") public static void futureContractDataDoesNotInventBadges(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",999);root.putBoolean("AllTrophies",true);var data=ResearchContracts.load(root);
      h.assertTrue(earned(ResearchTrophies.observe(data.rows(UUID.randomUUID())))==0 && data.save(new CompoundTag()).equals(root),"Future data invented badges or was rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void realOwnedBookAuthorizationRejectsMissingAndWrongIdentity(GameTestHelper h){
      var player=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"TrophyAccess"));player.getInventory().clearContent();
      UUID requested=UUID.randomUUID();h.assertTrue(GrimoireLocator.findMaster(player,requested).isEmpty(),"Missing book authorized");
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var actual=UUID.randomUUID();GrimoireData.persistBookId(book,actual);player.getInventory().setItem(0,book);
      h.assertTrue(GrimoireLocator.findMaster(player,actual).isPresent() && GrimoireLocator.findMaster(player,requested).isEmpty(),"Book identity authorization failed");player.getInventory().clearContent();h.succeed();
   }
}
