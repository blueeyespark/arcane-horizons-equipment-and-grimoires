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
public final class TrophyTitlesGameTests {
   private static List<ResearchTrophies.Trophy> earned(){
      var d=new ResearchContracts.Definition("test:title","Title test","Fixture",1,ResearchContracts.Objective.CAST_VARIETY,"",1,0);
      return ResearchTrophies.observe(List.of(new ResearchContracts.Row(d,true,1,true)));
   }
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Invalid title input accepted");}
   @GameTest(template="empty") public static void selectedEarnedTitleSurvivesReload(GameTestHelper h){
      var d=new ResearchCosmetics();var id=UUID.randomUUID();
      h.assertTrue(d.change(id,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.SPELL_SCHOLAR,earned()),"Earned selection refused");
      var reload=ResearchCosmetics.load(d.save(new CompoundTag()));
      h.assertTrue(reload.selected(id,earned())==ResearchTrophies.Badge.SPELL_SCHOLAR,"Title lost on reload");h.succeed();
   }
   @GameTest(template="empty") public static void unearnedTitleIsRejectedAndDoesNotEraseSelection(GameTestHelper h){
      var d=new ResearchCosmetics();var id=UUID.randomUUID();d.change(id,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned());
      var before=d.save(new CompoundTag());
      h.assertTrue(!d.change(id,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.EXPEDITIONER,earned()) && before.equals(d.save(new CompoundTag())),"Unearned title changed preference");h.succeed();
   }
   @GameTest(template="empty") public static void playerIdentitySeparatesCosmeticPreference(GameTestHelper h){
      var d=new ResearchCosmetics();var id=UUID.randomUUID();d.change(id,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned());
      h.assertTrue(d.selected(UUID.randomUUID(),earned())==null,"Another player inherited title");h.succeed();
   }
   @GameTest(template="empty") public static void lostOrFutureCompletionEvidenceHidesSavedTitle(GameTestHelper h){
      var d=new ResearchCosmetics();var id=UUID.randomUUID();d.change(id,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned());
      var future=new CompoundTag();future.putInt("Version",999);var evidence=ResearchTrophies.observe(ResearchContracts.load(future).rows(id));
      h.assertTrue(d.selected(id,evidence)==null && d.selected(id,ResearchTrophies.observe(List.of()))==null,"Missing authority invented displayed title");h.succeed();
   }
   @GameTest(template="empty") public static void clearIsIdempotentAndDoesNotNeedEvidence(GameTestHelper h){
      var d=new ResearchCosmetics();var id=UUID.randomUUID();d.change(id,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned());
      h.assertTrue(d.change(id,ResearchCosmetics.Action.CLEAR,null,List.of()) && d.change(id,ResearchCosmetics.Action.CLEAR,null,List.of()) && d.selected(id,earned())==null,"Clear failed");h.succeed();
   }
   @GameTest(template="empty") public static void readOnlyRequestsNeverStorePlayerRows(GameTestHelper h){
      var d=new ResearchCosmetics();var before=d.save(new CompoundTag());d.change(UUID.randomUUID(),ResearchCosmetics.Action.REQUEST,null,earned());
      h.assertTrue(before.equals(d.save(new CompoundTag())),"Request stored a preference");h.succeed();
   }
   @GameTest(template="empty") public static void futureAndMalformedCosmeticsArePreservedReadOnly(GameTestHelper h){
      for(int variant=0;variant<4;variant++){
         var root=new ResearchCosmetics().save(new CompoundTag());
         if(variant==0)root.putInt("Version",999);if(variant==1)root.putString("Players","bad");if(variant==2)root.putString("Unknown","preserve");if(variant==3)root.remove("Version");
         var d=ResearchCosmetics.load(root);var id=UUID.randomUUID();
         h.assertTrue(d.readOnly() && !d.change(id,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned()) && !d.change(id,ResearchCosmetics.Action.CLEAR,null,earned()) && d.selected(id,earned())==null && d.save(new CompoundTag()).equals(root),"Malformed preference was rewritten");
      }h.succeed();
   }
   @GameTest(template="empty") public static void duplicateAndUnknownBadgeRowsFailClosed(GameTestHelper h){
      for(boolean duplicate:new boolean[]{true,false}){
         var root=new CompoundTag();root.putInt("Version",1);var rows=new ListTag();var row=new CompoundTag();row.putUUID("Player",UUID.randomUUID());row.putString("Badge",duplicate?"RESEARCHER":"FORGED");rows.add(row);if(duplicate)rows.add(row.copy());root.put("Players",rows);
         var d=ResearchCosmetics.load(root);h.assertTrue(d.readOnly() && d.save(new CompoundTag()).equals(root),"Bad stored badge accepted");
      }h.succeed();
   }
   @GameTest(template="empty") public static void boundedPreferencesNeverEvictExistingPlayers(GameTestHelper h){
      var d=new ResearchCosmetics();var first=UUID.randomUUID();d.change(first,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned());
      for(int i=1;i<ResearchCosmetics.MAX_PLAYERS;i++)h.assertTrue(d.change(new UUID(42,i),ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned()),"Capacity refused early");
      h.assertTrue(!d.change(UUID.randomUUID(),ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned()) && d.selected(first,earned())==ResearchTrophies.Badge.RESEARCHER,"Capacity evicted a player");
      h.assertTrue(d.change(first,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.SPELL_SCHOLAR,earned()),"Existing preference blocked at cap");h.succeed();
   }
   @GameTest(template="empty") public static void selectionDoesNotMutateBookOrGrantInsight(GameTestHelper h){
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());var before=book.copy();
      new ResearchCosmetics().change(UUID.randomUUID(),ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,earned());
      h.assertTrue(ItemStack.matches(book,before),"Cosmetic selection mutated book");h.succeed();
   }
   @GameTest(template="empty") public static void titleActionPacketsAndSelectedSnapshotRoundTrip(GameTestHelper h){
      var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{
         for(var action:ResearchCosmetics.Action.values()){
            var p=new RequestResearchTrophiesPacket(UUID.randomUUID(),UUID.randomUUID(),action,ResearchCosmetics.selection(action)?ResearchTrophies.Badge.SPELL_SCHOLAR:null);
            RequestResearchTrophiesPacket.encode(p,b);h.assertTrue(p.equals(RequestResearchTrophiesPacket.decode(b)),"Title action changed on wire");b.clear();
         }
         var p=new ResearchTrophiesSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),earned(),ResearchTrophies.Badge.SPELL_SCHOLAR);ResearchTrophiesSnapshotPacket.encode(p,b);
         h.assertTrue(p.equals(ResearchTrophiesSnapshotPacket.decode(b)),"Selected title changed on wire");
      }finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void packetsRejectContradictoryTitleActionsAndUnearnedSelection(GameTestHelper h){
      var id=UUID.randomUUID();rejects(h,()->new RequestResearchTrophiesPacket(id,id,ResearchCosmetics.Action.SELECT,null));
      rejects(h,()->new RequestResearchTrophiesPacket(id,id,ResearchCosmetics.Action.CLEAR,ResearchTrophies.Badge.RESEARCHER));
      rejects(h,()->new ResearchTrophiesSnapshotPacket(id,id,earned(),ResearchTrophies.Badge.EXPEDITIONER));h.succeed();
   }
   @GameTest(template="empty") public static void titleButtonsNeverOverlapEvidenceRequirementsOrFooter(GameTestHelper h){
      for(int width=224;width<=650;width++)for(int height=170;height<=420;height++){
         var l=new TrophyCabinetLayout(width,height);
         h.assertTrue(l.titleButtonX()>=10+l.evidenceWidth()+8 && l.titleButtonX()+l.titleButtonWidth()<=l.cardWidth()-10
            && l.titleButtonY()>=25+9+5 && l.titleButtonY()+20<=TrophyCabinetLayout.CARD_HEIGHT-5,"Title button overlaps evidence/card bounds");
      }h.succeed();
   }
}
