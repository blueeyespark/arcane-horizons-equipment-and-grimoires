package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class TrophyFeedbackGameTests {
   private static List<ResearchTrophies.Trophy> earned(){
      var definition=new ResearchContracts.Definition("test:feedback","Feedback test","Fixture",1,ResearchContracts.Objective.CAST_VARIETY,"",1,0);
      return ResearchTrophies.observe(List.of(new ResearchContracts.Row(definition,true,1,true)));
   }
   private static ResearchTrophiesSnapshotPacket packet(String notice){
      return new ResearchTrophiesSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),earned(),ResearchTrophies.Badge.RESEARCHER,notice);
   }
   @GameTest(template="empty") public static void noticeSanitizesFormattingControlsAndDirectionOverrides(GameTestHelper h){
      var p=packet("  \u00a7cTitle\n\u202E selected\u0000  ");
      h.assertTrue(p.notice().equals("Title selected"),"Untrusted notice controls survived");h.succeed();
   }
   @GameTest(template="empty") public static void longNoticeIsBoundedWithoutChangingSelectedTitle(GameTestHelper h){
      var p=packet("x".repeat(400));
      h.assertTrue(p.notice().length()==ResearchTrophiesSnapshotPacket.MAX_NOTICE && p.selectedBadge()==ResearchTrophies.Badge.RESEARCHER,"Notice bound changed authoritative selection");h.succeed();
   }
   @GameTest(template="empty") public static void legacyJavaConstructorsDefaultToEmptyNotice(GameTestHelper h){
      var id=UUID.randomUUID();var trophies=earned();
      h.assertTrue(new ResearchTrophiesSnapshotPacket(id,id,trophies).notice().isEmpty()
         && new ResearchTrophiesSnapshotPacket(id,id,trophies,ResearchTrophies.Badge.RESEARCHER).notice().isEmpty(),"Default snapshot notice not empty");h.succeed();
   }
   @GameTest(template="empty") public static void noticeAndSelectedTitleRoundTripTogether(GameTestHelper h){
      var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{var p=packet("Title change rejected; prior selection retained.");ResearchTrophiesSnapshotPacket.encode(p,b);
         h.assertTrue(p.equals(ResearchTrophiesSnapshotPacket.decode(b)) && b.readableBytes()==0,"Feedback wire lost selection or notice");
      }finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void noticeWireRejectsOversizedPayload(GameTestHelper h){
      var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{var p=packet("");ResearchTrophiesSnapshotPacket.encode(p,b);b.writerIndex(b.writerIndex()-2);b.writeUtf("x".repeat(193),193);b.writeBoolean(false);
         boolean rejected=false;try{ResearchTrophiesSnapshotPacket.decode(b);}catch(RuntimeException expected){rejected=true;}
         h.assertTrue(rejected,"Oversized wire notice accepted");
      }finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void normalRequestDoesNotInventActionConfirmation(GameTestHelper h){
      h.assertTrue(RequestResearchTrophiesPacket.actionNotice(ResearchCosmetics.Action.REQUEST,false,true,null).isEmpty(),"Refresh invented title action");h.succeed();
   }
   @GameTest(template="empty") public static void successfulActionsConfirmOnlyActualServerResult(GameTestHelper h){
      String select=RequestResearchTrophiesPacket.actionNotice(ResearchCosmetics.Action.SELECT,false,true,ResearchTrophies.Badge.SPELL_SCHOLAR);
      String clear=RequestResearchTrophiesPacket.actionNotice(ResearchCosmetics.Action.CLEAR,false,true,null);
      h.assertTrue(select.contains("Title selected: Spell Scholar") && clear.contains("Title cleared") && select.contains("cosmetic") && clear.contains("cosmetic"),"Missing bounded cosmetic confirmation");h.succeed();
   }
   @GameTest(template="empty") public static void rejectedActionExplainsFailureAndRetainsAuthoritativePriorSelection(GameTestHelper h){
      var data=new ResearchCosmetics();var owner=UUID.randomUUID();var proof=earned();data.change(owner,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,proof);
      var before=data.save(new CompoundTag());boolean changed=data.change(owner,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.EXPEDITIONER,proof);
      String notice=RequestResearchTrophiesPacket.actionNotice(ResearchCosmetics.Action.SELECT,data.readOnly(),changed,ResearchTrophies.Badge.EXPEDITIONER);
      var p=new ResearchTrophiesSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),proof,data.selected(owner,proof),notice);
      h.assertTrue(!changed && notice.contains("rejected") && notice.contains("evidence") && notice.contains("capacity") && notice.contains("prior selection is retained")
         && p.selectedBadge()==ResearchTrophies.Badge.RESEARCHER && before.equals(data.save(new CompoundTag())),"Rejected choice became a displayed success or erased prior state");h.succeed();
   }
   @GameTest(template="empty") public static void readOnlyPreferencesExplainPreservationForEveryAction(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",999);var data=ResearchCosmetics.load(root);
      for(var action:ResearchCosmetics.Action.values()){
         var badge=action==ResearchCosmetics.Action.SELECT?ResearchTrophies.Badge.RESEARCHER:null;
         boolean changed=data.change(UUID.randomUUID(),action,badge,earned());
         String notice=RequestResearchTrophiesPacket.actionNotice(action,data.readOnly(),changed,badge);
         h.assertTrue(!changed && notice.contains("preserved read-only") && notice.contains("No preference was changed") && notice.length()<=192 && root.equals(data.save(new CompoundTag())),"Read-only action hid preservation or modified storage");
      }h.succeed();
   }
   @GameTest(template="empty") public static void feedbackNeverWeakensBookAndRequestCorrelation(GameTestHelper h){
      var p=packet("Title selected: Researcher.");
      h.assertTrue(p.matches(p.bookId(),p.requestId()) && !p.matches(UUID.randomUUID(),p.requestId()) && !p.matches(p.bookId(),UUID.randomUUID()) && !p.matches(p.bookId(),null),"Notice bypassed response identity");h.succeed();
   }
}
