package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SpellNotebookGameTests {
   private static ResourceLocation id(String path){return ResourceLocation.tryParse("test:"+path);}
   private static ResearchLedger.Entry cast(String spell,long tick){return entry(ResearchLedger.Domain.CASTING,"spell_cast",spell,1,tick,"minecraft:overworld");}
   private static ResearchLedger.Entry entry(ResearchLedger.Domain domain,String action,String spell,int amount,long tick,String dimension){return new ResearchLedger.Entry(tick,domain,action,"test","test:"+spell,amount,dimension,"fixture");}
   private static List<SpellCombinationNotebook.Pattern> observe(ResearchLedger.Entry... chronological){var list=new ArrayList<>(Arrays.asList(chronological));Collections.reverse(list);return SpellCombinationNotebook.observe(list,10000);}
   @GameTest(template="empty") public static void orderedPairRecordsActualTickGap(GameTestHelper h){
      var patterns=observe(cast("a",1),cast("b",21));var p=patterns.get(0);
      h.assertTrue(patterns.size()==1&&p.spells().equals(List.of(id("a"),id("b")))&&p.gaps().equals(List.of(20))&&p.latestTick()==21&&p.observations()==1,"Observed chronology/gap was lost");h.succeed();
   }
   @GameTest(template="empty") public static void firstDiscoveryCastCountsWithoutInventingForeignCasts(GameTestHelper h){
      var discovery=entry(ResearchLedger.Domain.DISCOVERY,"spell_discovered","a",1,1,"minecraft:overworld");
      h.assertTrue(observe(discovery,cast("b",2)).size()==1&&observe(entry(ResearchLedger.Domain.DISCOVERY,"spell_discovered","a",0,1,"minecraft:overworld"),cast("b",2)).isEmpty(),"Discovery cast omitted or compatible-source observation counted");h.succeed();
   }
   @GameTest(template="empty") public static void foreignCastBreaksRatherThanFilteringIntoFakeAdjacency(GameTestHelper h){
      h.assertTrue(observe(cast("a",1),entry(ResearchLedger.Domain.CASTING,"spell_cast","foreign",0,2,"minecraft:overworld"),cast("b",3)).isEmpty(),"Foreign cast filtered away into a false adjacent pair");h.succeed();
   }
   @GameTest(template="empty") public static void dimensionAndTimingDiscontinuitiesBreakChains(GameTestHelper h){
      h.assertTrue(observe(cast("a",1),cast("b",102)).isEmpty()
         &&observe(cast("a",10),cast("b",9)).isEmpty()
         &&observe(cast("a",1),entry(ResearchLedger.Domain.CASTING,"spell_cast","b",1,2,"minecraft:the_nether")).isEmpty()
         &&observe(cast("a",-1),cast("b",2)).isEmpty(),"Gap/dimension/rollback boundaries were bridged");h.succeed();
   }
   @GameTest(template="empty") public static void gapBoundaryAndUncertainSameTickAreConservative(GameTestHelper h){
      h.assertTrue(observe(cast("a",1),cast("b",101)).size()==1&&observe(cast("a",1),cast("b",1)).isEmpty(),"Gap boundary or uncertain same-tick temporal order was misrepresented");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateSameTickCallbackDoesNotInflateObservedWindows(GameTestHelper h){
      var p=observe(cast("a",1),cast("a",1),cast("b",2));
      h.assertTrue(p.size()==1&&p.get(0).observations()==1&&p.get(0).spells().size()==2,"Duplicate event became an extra spell/window");h.succeed();
   }
   @GameTest(template="empty") public static void repeatedSingleSpellIsNotACombination(GameTestHelper h){
      h.assertTrue(observe(cast("a",1),cast("a",2),cast("a",3)).isEmpty(),"Single-spell practice was labeled a combination");h.succeed();
   }
   @GameTest(template="empty") public static void overlappingPatternCountsAndLatestGapsStayExplicit(GameTestHelper h){
      var patterns=observe(cast("a",1),cast("b",5),cast("a",10),cast("b",17));
      var pair=patterns.stream().filter(p->p.spells().equals(List.of(id("a"),id("b")))).findFirst().orElseThrow();
      h.assertTrue(pair.observations()==2&&pair.latestTick()==17&&pair.gaps().equals(List.of(7))&&patterns.stream().allMatch(p->p.spells().size()<=4),"Pattern count or latest gaps were inflated/reconstructed");h.succeed();
   }
   @GameTest(template="empty") public static void unrelatedActivityDoesNotPretendToBeCastEvidence(GameTestHelper h){
      var activity=entry(ResearchLedger.Domain.CRAFTING,"item_crafted","item",64,2,"minecraft:overworld");
      var unknown=entry(ResearchLedger.Domain.CASTING,"unknown_cast","unknown",1,2,"minecraft:overworld");
      h.assertTrue(observe(cast("a",1),activity,cast("b",3)).size()==1&&observe(cast("a",1),unknown,cast("b",3)).isEmpty(),"Noncast data became spell evidence or unknown cast was silently crossed");h.succeed();
   }
   @GameTest(template="empty") public static void futureInvalidAndMismatchedProviderEventsBreakChains(GameTestHelper h){
      var mismatch=new ResearchLedger.Entry(2,ResearchLedger.Domain.CASTING,"spell_cast","other","test:c",1,"minecraft:overworld","");
      var invalid=new ResearchLedger.Entry(2,ResearchLedger.Domain.CASTING,"spell_cast","test","bad id!",1,"minecraft:overworld","");
      h.assertTrue(observe(cast("a",1),cast("c",10001),cast("b",3)).isEmpty()
         &&observe(cast("a",1),mismatch,cast("b",3)).isEmpty()&&observe(cast("a",1),invalid,cast("b",3)).isEmpty(),"Untrusted chronology/provider/ID evidence crossed");h.succeed();
   }
   @GameTest(template="empty") public static void interveningNoncastTravelAndBrokenTimingBreakChains(GameTestHelper h){
      h.assertTrue(observe(cast("a",1),entry(ResearchLedger.Domain.EXPLORATION,"visited","site",0,2,"minecraft:the_nether"),cast("b",3)).isEmpty()
         &&observe(cast("a",2),entry(ResearchLedger.Domain.CRAFTING,"item_crafted","item",1,1,"minecraft:overworld"),cast("b",3)).isEmpty()
         &&observe(cast("a",1),entry(ResearchLedger.Domain.CRAFTING,"item_crafted","item",1,10001,"minecraft:overworld"),cast("b",3)).isEmpty(),
         "Intervening retained travel/timing evidence was ignored");h.succeed();
   }
   @GameTest(template="empty") public static void retainedInputAndOutputAreBoundedAndImmutable(GameTestHelper h){
      List<ResearchLedger.Entry> entries=new ArrayList<>();for(int i=0;i<200;i++)entries.add(cast("s"+i,200-i));
      var before=List.copyOf(entries);var result=SpellCombinationNotebook.observe(entries,200);
      h.assertTrue(result.size()==16&&result.stream().allMatch(p->p.spells().size()<=4&&p.spells().stream().noneMatch(s->Integer.parseInt(s.getPath().substring(1))>=128))&&entries.equals(before),"Retention bounds ignored or input mutated");
      boolean immutable=false;try{result.clear();}catch(UnsupportedOperationException expected){immutable=true;}
      h.assertTrue(immutable,"Pattern result is mutable");h.succeed();
   }
   @GameTest(template="empty") public static void notebookWireRoundTripsAndCorrelates(GameTestHelper h){
      var book=UUID.randomUUID();var request=UUID.randomUUID();var packet=new SpellNotebookSnapshotPacket(book,request,20,2,false,observe(cast("a",1),cast("b",2)));
      var b=new FriendlyByteBuf(Unpooled.buffer());try{SpellNotebookSnapshotPacket.encode(packet,b);var decoded=SpellNotebookSnapshotPacket.decode(b);
         h.assertTrue(packet.equals(decoded)&&decoded.matches(book,request)&&!decoded.matches(book,null)&&!decoded.matches(book,UUID.randomUUID())&&!decoded.matches(UUID.randomUUID(),request),"Notebook lost evidence or accepted stale identity");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void notebookWireRejectsOversizedRowsAndPatternLengths(GameTestHelper h){
      int rejected=0;for(int length:new int[]{1,5}){
         var b=new FriendlyByteBuf(Unpooled.buffer());try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarLong(10);b.writeVarInt(2);b.writeBoolean(false);b.writeVarInt(1);b.writeVarInt(length);SpellNotebookSnapshotPacket.decode(b);}
         catch(IllegalArgumentException expected){rejected++;}finally{b.release();}
      }
      var b=new FriendlyByteBuf(Unpooled.buffer());try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarLong(10);b.writeVarInt(2);b.writeBoolean(false);b.writeVarInt(17);SpellNotebookSnapshotPacket.decode(b);}
      catch(IllegalArgumentException expected){rejected++;}finally{b.release();}
      h.assertTrue(rejected==3,"Unbounded notebook wire sizes accepted");h.succeed();
   }
   @GameTest(template="empty") public static void notebookRefreshHasNoClientSuppliedObservation(GameTestHelper h){
      var p=new RequestSpellNotebookPacket(UUID.randomUUID(),UUID.randomUUID());var b=new FriendlyByteBuf(Unpooled.buffer());
      try{RequestSpellNotebookPacket.encode(p,b);h.assertTrue(b.readableBytes()==36&&RequestSpellNotebookPacket.decode(b).equals(p)&&b.readableBytes()==0&&p.action()==RequestSpellNotebookPacket.Action.REQUEST&&p.pattern()==null,"Refresh contains client-supplied history or observations");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void impossiblePatternEvidenceAndReadonlySnapshotsAreRejected(GameTestHelper h){
      int rejected=0;
      for(int gap:new int[]{0,101})try{new SpellCombinationNotebook.Pattern(List.of(id("a"),id("b")),List.of(gap),1,200,id("dimension"));}catch(IllegalArgumentException expected){rejected++;}
      try{new SpellCombinationNotebook.Pattern(List.of(id("a"),id("b")),List.of(10),1,5,id("dimension"));}catch(IllegalArgumentException expected){rejected++;}
      try{new SpellNotebookSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),10,1,true,List.of());}catch(IllegalArgumentException expected){rejected++;}
      h.assertTrue(rejected==4,"Impossible/unsupported evidence accepted");h.succeed();
   }
   @GameTest(template="empty") public static void ledgerHistoryIsPersonalAndSurvivesRoundTrip(GameTestHelper h){
      var ledger=new ResearchLedger();var a=UUID.randomUUID();var b=UUID.randomUUID();ledger.append(a,cast("a",1));ledger.append(a,cast("b",2));ledger.append(b,cast("foreign",3));
      var restored=ResearchLedger.load(ledger.save(new CompoundTag()));
      h.assertTrue(SpellCombinationNotebook.observe(restored.recent(a,128),3).size()==1&&SpellCombinationNotebook.observe(restored.recent(b,128),3).isEmpty()&&restored.recent(UUID.randomUUID(),128).isEmpty(),"History leaked between owners or lost on save");h.succeed();
   }
   @GameTest(template="empty") public static void futureLedgerStorageIsPreservedReadOnly(GameTestHelper h){
      var ledger=new ResearchLedger();var player=UUID.randomUUID();ledger.append(player,cast("a",1));var saved=ledger.save(new CompoundTag());saved.putInt("DataVersion",2);saved.putString("FutureField","untouched");var before=saved.copy();
      var restored=ResearchLedger.load(saved);saved.putString("FutureField","caller changed");
      h.assertTrue(restored.readOnly()&&!restored.append(player,cast("b",2))&&restored.recent(player,128).isEmpty()&&before.equals(restored.save(new CompoundTag())),"Future ledger silently reinterpreted or overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void invalidLedgerVersionAndRootContainersArePreserved(GameTestHelper h){
      for(int fixture=0;fixture<3;fixture++){
         var saved=new CompoundTag();saved.putInt("DataVersion",1);
         if(fixture==0)saved.putString("DataVersion","1");else if(fixture==1)saved.putInt("Players",7);else{var rows=new ListTag();rows.add(StringTag.valueOf("not a compound"));saved.put("Players",rows);}
         var before=saved.copy();var restored=ResearchLedger.load(saved);
         h.assertTrue(restored.readOnly()&&!restored.append(UUID.randomUUID(),cast("a",1))&&before.equals(restored.save(new CompoundTag())),"Malformed ledger root overwritten");
      }h.succeed();
   }
   @GameTest(template="empty") public static void legacyLedgerVersionRemainsReadableAndRetentionStaysBounded(GameTestHelper h){
      var ledger=new ResearchLedger();var player=UUID.randomUUID();for(int i=0;i<140;i++)ledger.append(player,cast("a",i));
      var saved=ledger.save(new CompoundTag());saved.remove("DataVersion");var restored=ResearchLedger.load(saved);
      h.assertTrue(!restored.readOnly()&&restored.recent(player,1000).size()==128&&restored.recent(player,1).get(0).gameTime()==139&&restored.append(player,cast("b",140)),"Legacy ledger rejected or retention changed");h.succeed();
   }
   @GameTest(template="empty") public static void ledgerTextIsSanitizedWithoutChangingCallerData(GameTestHelper h){
      var raw="\u00a7cText\n\t\u202e";var entry=new ResearchLedger.Entry(1,ResearchLedger.Domain.EXTERNAL,raw,raw,raw,0,raw,raw);
      h.assertTrue(List.of(entry.action(),entry.provider(),entry.subject(),entry.dimension(),entry.evidence()).stream().noneMatch(s->s.contains("\u00a7")||s.contains("\n")||s.contains("\u202e")||s.contains("\t")),"Unsafe ledger text retained formatting/control codes");h.succeed();
   }
}
