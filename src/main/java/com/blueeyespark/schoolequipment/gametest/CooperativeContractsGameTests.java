package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class CooperativeContractsGameTests{
   @GameTest(template="empty") public static void cooperativeLeadersCanRecoverCapacityFromCanceledUnacceptedInvites(GameTestHelper h){
      var data=new CooperativeContracts();
      for(int i=0;i<CooperativeContracts.MAX_CREATED;i++){
         h.assertTrue(data.invite(A,"Leader",B,"Partner",10+i*3).changed(),"Canceled sent history blocked too early");
         h.assertTrue(change(data,A,current(data),CooperativeContracts.Action.CANCEL,new ResearchContracts(),11+i*3).changed(),"Leader could not cancel own unaccepted invitation");
      }
      h.assertTrue(!data.invite(A,"Leader",B,"Partner",100).changed(),"Fixture did not fill creator history");
      var canceled=current(data);h.assertTrue(change(data,A,canceled,CooperativeContracts.Action.DISMISS,new ResearchContracts(),101).changed(),"Creator could not dismiss canceled proof-free history");
      h.assertTrue(data.invite(A,"Leader",B,"Partner",102).changed(),"Creator capacity stayed permanently blocked after cleanup");
      var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,canceled,CooperativeContracts.Action.DISMISS,new ResearchContracts(),103).changed()&&before.equals(data.save(new CompoundTag())),"Dismissed sent invitation replay changed a new record");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeEitherParticipantMayDismissOnlyTerminalUnacceptedHistory(GameTestHelper h){
      var data=invited();var expired=current(data);
      h.assertTrue(change(data,A,expired,CooperativeContracts.Action.DISMISS,new ResearchContracts(),10+CooperativeContracts.INVITE_TICKS+1).changed()&&data.rows(A).isEmpty(),"Leader could not clear expired sent invitation");
      data=invited();change(data,B,current(data),CooperativeContracts.Action.DECLINE,new ResearchContracts(),11);var declined=current(data);var before=data.save(new CompoundTag());
      h.assertTrue(!change(data,C,declined,CooperativeContracts.Action.DISMISS,new ResearchContracts(),12).changed()&&before.equals(data.save(new CompoundTag())),"Outsider dismissed terminal history");
      h.assertTrue(change(data,A,declined,CooperativeContracts.Action.DISMISS,new ResearchContracts(),12).changed(),"Leader could not clear declined sent invitation");
      data=accepted();before=data.save(new CompoundTag());h.assertTrue(!change(data,A,current(data),CooperativeContracts.Action.DISMISS,new ResearchContracts(),21).changed()&&before.equals(data.save(new CompoundTag())),"Creator erased accepted consent");
      data=complete();before=data.save(new CompoundTag());h.assertTrue(!change(data,A,current(data),CooperativeContracts.Action.DISMISS,new ResearchContracts(),40).changed()&&before.equals(data.save(new CompoundTag())),"Creator erased completed contributions");h.succeed();
   }
   private static final UUID A=new UUID(419,1),B=new UUID(419,2),C=new UUID(419,3);
   private static final ResearchContracts.Definition FIRST=new ResearchContracts.Definition("test:first","First contribution","One verified cast.",1,ResearchContracts.Objective.PRACTICE,"test:first_spell",1);
   private static final ResearchContracts.Definition SECOND=new ResearchContracts.Definition("test:second","Second contribution","One verified cast.",1,ResearchContracts.Objective.PRACTICE,"test:second_spell",1);
   private static final Map<String,ResearchContracts.Definition> CATALOG=Map.of(FIRST.id(),FIRST,SECOND.id(),SECOND);
   private static CooperativeContracts invited(){var data=new CooperativeContracts();data.invite(A,"Leader",B,"Partner",10);return data;}
   private static CooperativeContracts.Team current(CooperativeContracts data){return data.rows(A).get(0);}
   private static CooperativeContracts accepted(){var data=invited();var team=current(data);change(data,B,team,CooperativeContracts.Action.ACCEPT,new ResearchContracts(),20);return data;}
   private static CooperativeContracts.Result change(CooperativeContracts data,UUID actor,CooperativeContracts.Team team,CooperativeContracts.Action action,ResearchContracts contracts,long now){return data.change(actor,team.id(),team.revision(),action,contracts,CATALOG,now);}
   private static ResearchContracts completed(UUID actor,ResearchContracts.Definition definition,long accepted,long done){var data=new ResearchContracts();data.accept(actor,definition.id(),accepted,CATALOG);data.observe(actor,ResearchLedger.Domain.CASTING,"spell_cast",definition.subject(),1,done,CATALOG,null);return data;}
   private static CooperativeContracts complete(){var data=accepted();change(data,A,current(data),CooperativeContracts.Action.REVIEW,completed(A,FIRST,21,22),30);change(data,B,current(data),CooperativeContracts.Action.REVIEW,completed(B,SECOND,23,24),31);return data;}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Invalid cooperative authority accepted");}
   private static void preserved(GameTestHelper h,CompoundTag root){var before=root.copy();var loaded=CooperativeContracts.load(root);loaded.invite(A,"Leader",B,"Partner",10000);h.assertTrue(loaded.readOnly()&&loaded.rows(A).isEmpty()&&before.equals(loaded.save(new CompoundTag())),"Unsupported cooperative history exposed or overwritten");}
   @GameTest(template="empty") public static void cooperativeInvitationRequiresPartnerConsentAndRemainsPrivate(GameTestHelper h){
      var data=invited();var team=current(data);var before=data.save(new CompoundTag());
      h.assertTrue(team.phase()==CooperativeContracts.Phase.INVITED&&team.proofs().isEmpty()&&data.rows(C).isEmpty()&&!change(data,A,team,CooperativeContracts.Action.ACCEPT,new ResearchContracts(),11).changed()&&before.equals(data.save(new CompoundTag())),"Leader self-consented, fabricated proof or leaked partnership");
      h.assertTrue(change(data,B,team,CooperativeContracts.Action.ACCEPT,new ResearchContracts(),20).changed()&&current(data).startedAt()==20,"Invited partner could not consent");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeStaleAndOutsiderActionsCannotMutate(GameTestHelper h){
      var data=accepted();var team=current(data);var before=data.save(new CompoundTag());
      h.assertTrue(!data.change(A,team.id(),team.revision()-1,CooperativeContracts.Action.REVIEW,completed(A,FIRST,21,22),CATALOG,30).changed()&&!change(data,C,team,CooperativeContracts.Action.CANCEL,new ResearchContracts(),30).changed()&&before.equals(data.save(new CompoundTag())),"Stale or outsider changed a partnership");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeContributionsMustBeNewerThanJointConsent(GameTestHelper h){
      for(long accepted:new long[]{0,19,20}){var data=accepted();var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,current(data),CooperativeContracts.Action.REVIEW,completed(A,FIRST,accepted,22),30).changed()&&before.equals(data.save(new CompoundTag())),"Existing or same-tick contract credited after consent");}h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeReviewCitesOnlyActorsOwnResearch(GameTestHelper h){
      var data=accepted();var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,current(data),CooperativeContracts.Action.REVIEW,completed(B,FIRST,21,22),30).changed()&&before.equals(data.save(new CompoundTag())),"Leader cited partner's private research");
      h.assertTrue(change(data,A,current(data),CooperativeContracts.Action.REVIEW,completed(A,FIRST,21,22),30).changed()&&current(data).proofs().size()==1&&current(data).proofs().get(0).actor().equals(A),"Owned completion was not cited");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeNeedsBothMembersAndDifferentContractIdentities(GameTestHelper h){
      var data=accepted();change(data,A,current(data),CooperativeContracts.Action.REVIEW,completed(A,FIRST,21,22),30);var before=data.save(new CompoundTag());
      h.assertTrue(!change(data,A,current(data),CooperativeContracts.Action.REVIEW,completed(A,SECOND,23,24),31).changed()&&!change(data,B,current(data),CooperativeContracts.Action.REVIEW,completed(B,FIRST,23,24),31).changed()&&before.equals(data.save(new CompoundTag())),"One player or duplicate contract completed shared work");
      h.assertTrue(change(data,B,current(data),CooperativeContracts.Action.REVIEW,completed(B,SECOND,23,24),32).changed()&&current(data).phase()==CooperativeContracts.Phase.COMPLETE,"Distinct partner contribution did not complete team");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeCompletedHistoryCannotBeReplayedOrCanceled(GameTestHelper h){
      var data=complete();var before=data.save(new CompoundTag());var team=current(data);h.assertTrue(!change(data,A,team,CooperativeContracts.Action.REVIEW,completed(A,FIRST,21,22),40).changed()&&!change(data,B,team,CooperativeContracts.Action.CANCEL,new ResearchContracts(),40).changed()&&before.equals(data.save(new CompoundTag())),"Closed partnership replay altered retained proof");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeChangedOrUnsupportedSourceRulesCannotSupplyProof(GameTestHelper h){
      var data=accepted();var source=completed(A,FIRST,21,22);var changed=new ResearchContracts.Definition(FIRST.id(),FIRST.title(),FIRST.description(),1,FIRST.objective(),FIRST.subject(),2);var before=data.save(new CompoundTag());
      h.assertTrue(!data.change(A,current(data).id(),current(data).revision(),CooperativeContracts.Action.REVIEW,source,Map.of(changed.id(),changed),30).changed(),"Changed research rules supplied proof");
      var future=new CompoundTag();future.putInt("Version",999);h.assertTrue(!change(data,A,current(data),CooperativeContracts.Action.REVIEW,ResearchContracts.load(future),30).changed()&&before.equals(data.save(new CompoundTag())),"Unsupported research created contribution");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeFutureCompletionAndRollbackDoNotCount(GameTestHelper h){
      var data=accepted();var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,current(data),CooperativeContracts.Action.REVIEW,completed(A,FIRST,21,50),30).changed()&&!change(data,A,current(data),CooperativeContracts.Action.CANCEL,new ResearchContracts(),19).changed()&&before.equals(data.save(new CompoundTag())),"Future or backdated source changed team");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeDeclineAndCancelFollowParticipantRoles(GameTestHelper h){
      var data=invited();var team=current(data);h.assertTrue(!change(data,A,team,CooperativeContracts.Action.DECLINE,new ResearchContracts(),11).changed()&&change(data,B,team,CooperativeContracts.Action.DECLINE,new ResearchContracts(),11).changed()&&current(data).phase()==CooperativeContracts.Phase.DECLINED,"Decline role not enforced");
      data=invited();team=current(data);h.assertTrue(!change(data,B,team,CooperativeContracts.Action.CANCEL,new ResearchContracts(),11).changed()&&change(data,A,team,CooperativeContracts.Action.CANCEL,new ResearchContracts(),11).changed(),"Pending invitation cancel role not enforced");
      data=accepted();h.assertTrue(change(data,B,current(data),CooperativeContracts.Action.CANCEL,new ResearchContracts(),21).changed()&&current(data).phase()==CooperativeContracts.Phase.CANCELED,"Active partner could not cancel");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeExpiryAndBusyPlayersCannotBeBypassed(GameTestHelper h){
      var data=invited();var team=current(data);h.assertTrue(!data.invite(C,"Third",B,"Partner",11).changed()&&!change(data,B,team,CooperativeContracts.Action.ACCEPT,new ResearchContracts(),10+CooperativeContracts.INVITE_TICKS+1).changed(),"Busy/expired invitation was accepted");
      h.assertTrue(data.invite(C,"Third",B,"Partner",10+CooperativeContracts.INVITE_TICKS+1).changed(),"Expired invitation never released participant activity");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeRollbackCannotReviveAnOldInvitationOverNewerConsent(GameTestHelper h){
      var data=invited();var old=current(data);h.assertTrue(data.invite(A,"Leader",C,"Third",3000).changed(),"Expired invitation did not release future activity");var newer=data.rows(C).get(0);
      h.assertTrue(change(data,C,newer,CooperativeContracts.Action.ACCEPT,new ResearchContracts(),3001).changed(),"Newer consent setup failed");var before=data.save(new CompoundTag());
      h.assertTrue(!change(data,B,old,CooperativeContracts.Action.ACCEPT,new ResearchContracts(),1000).changed()&&before.equals(data.save(new CompoundTag()))&&!CooperativeContracts.load(before).readOnly(),"Rollback revived stale consent and created invalid overlapping teams");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeSaveReloadRetainsPrivateHistoricalCitations(GameTestHelper h){
      var data=complete();var saved=data.save(new CompoundTag());var loaded=CooperativeContracts.load(saved);h.assertTrue(!loaded.readOnly()&&data.rows(A).equals(loaded.rows(A))&&data.rows(B).equals(loaded.rows(B))&&loaded.rows(C).isEmpty()&&saved.equals(loaded.save(new CompoundTag())),"Reload lost proof or leaked private records");
      saved.getList("Teams",10).getCompound(0).putString("LeaderName","Caller changed");h.assertTrue(loaded.rows(A).get(0).leaderName().equals("Leader"),"Loaded team aliases caller NBT");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeUnknownMalformedAndDuplicateSavesRemainReadOnly(GameTestHelper h){
      var root=complete().save(new CompoundTag());root.putInt("Version",99);preserved(h,root);root=complete().save(new CompoundTag());root.putString("Future","keep");preserved(h,root);
      root=complete().save(new CompoundTag());root.getList("Teams",10).add(root.getList("Teams",10).getCompound(0).copy());preserved(h,root);
      root=complete().save(new CompoundTag());root.getList("Teams",10).getCompound(0).putLong("Revision",4);preserved(h,root);
      root=complete().save(new CompoundTag());root.getList("Teams",10).getCompound(0).getList("Proofs",10).getCompound(1).putLong("CitedAt",29);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeIncomingHistoryIsBoundedWithoutHidingTheActiveInvitation(GameTestHelper h){
      var data=new CooperativeContracts();for(int i=0;i<CooperativeContracts.MAX_ROWS-1;i++){UUID leader=new UUID(420,i+1);var result=data.invite(leader,"Leader"+i,B,"Partner",i*2);var team=data.rows(B).get(0);h.assertTrue(result.changed()&&change(data,B,team,CooperativeContracts.Action.DECLINE,new ResearchContracts(),i*2+1).changed(),"History setup rejected");}
      var finalInvite=data.invite(A,"Leader",B,"Partner",100);var before=data.save(new CompoundTag());
      h.assertTrue(finalInvite.changed()&&data.rows(B).size()==CooperativeContracts.MAX_ROWS&&data.rows(B).get(0).phase()==CooperativeContracts.Phase.INVITED&&!data.invite(C,"Third",B,"Partner",101).changed()&&before.equals(data.save(new CompoundTag())),"Incoming history hid or evicted a live invitation");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeOverCapacityLoadedIncomingHistoryIsPreserved(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",1);var rows=new ListTag();for(int i=0;i<=CooperativeContracts.MAX_ROWS;i++)rows.add(CooperativeContracts.teamTag(new CooperativeContracts.Team(new UUID(421,i+1),new UUID(422,i+1),"Leader"+i,B,"Partner",2,i*2,-1,i*2+1,CooperativeContracts.Phase.DECLINED,List.of())));root.put("Teams",rows);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeLoadedOverlappingActiveMembershipIsPreservedReadOnly(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",1);var rows=new ListTag();
      rows.add(CooperativeContracts.teamTag(new CooperativeContracts.Team(new UUID(424,1),A,"Leader",B,"Partner",2,10,20,20,CooperativeContracts.Phase.ACTIVE,List.of())));
      rows.add(CooperativeContracts.teamTag(new CooperativeContracts.Team(new UUID(424,2),A,"Leader",C,"Third",2,30,40,40,CooperativeContracts.Phase.ACTIVE,List.of())));
      root.put("Teams",rows);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeLoadedReusedContributionAcrossClosedTeamsIsPreserved(GameTestHelper h){
      var root=complete().save(new CompoundTag());var duplicate=root.getList("Teams",10).getCompound(0).copy();duplicate.putUUID("Id",new UUID(425,1));root.getList("Teams",10).add(duplicate);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeDeclinedAndExpiredInvitationsCanFreeRecipientCapacity(GameTestHelper h){
      var data=new CooperativeContracts();for(int i=0;i<CooperativeContracts.MAX_ROWS+5;i++){
         UUID leader=new UUID(423,i+1);h.assertTrue(data.invite(leader,"Leader"+i,B,"Partner",i*3).changed(),"Prior declined invitations permanently blocked recipient");var team=data.rows(B).get(0);
         h.assertTrue(change(data,B,team,CooperativeContracts.Action.DECLINE,new ResearchContracts(),i*3+1).changed(),"Recipient could not decline");team=data.rows(B).get(0);
         h.assertTrue(change(data,B,team,CooperativeContracts.Action.DISMISS,new ResearchContracts(),i*3+2).changed()&&data.rows(B).isEmpty(),"Unaccepted terminal invitation could not free capacity");
         h.assertTrue(!change(data,B,team,CooperativeContracts.Action.ACCEPT,new ResearchContracts(),i*3+2).changed(),"Dismissed invitation ID could be replayed");
      }
      h.assertTrue(data.invite(A,"Leader",B,"Partner",100).changed(),"Recipient remained blocked after cleanup");var expired=data.rows(B).get(0);h.assertTrue(change(data,B,expired,CooperativeContracts.Action.DISMISS,new ResearchContracts(),100+CooperativeContracts.INVITE_TICKS+1).changed(),"Expired invitation could not be dismissed");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeDismissCannotEraseAcceptedResearchOrAnotherPlayersInvitation(GameTestHelper h){
      var data=invited();var team=current(data);var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,team,CooperativeContracts.Action.DISMISS,new ResearchContracts(),11).changed()&&!change(data,C,team,CooperativeContracts.Action.DISMISS,new ResearchContracts(),11).changed()&&before.equals(data.save(new CompoundTag())),"Leader/outsider dismissed recipient's invitation");
      data=accepted();team=current(data);before=data.save(new CompoundTag());h.assertTrue(!change(data,B,team,CooperativeContracts.Action.DISMISS,new ResearchContracts(),21).changed()&&before.equals(data.save(new CompoundTag())),"Accepted partnership dismissed");
      data=complete();team=current(data);before=data.save(new CompoundTag());h.assertTrue(!change(data,B,team,CooperativeContracts.Action.DISMISS,new ResearchContracts(),40).changed()&&before.equals(data.save(new CompoundTag())),"Completed contribution evidence dismissed");h.succeed();
   }
   @GameTest(template="empty") public static void cooperativePacketsRoundTripAndRejectClientProofAuthority(GameTestHelper h){
      var data=complete();var snapshot=new CooperativeContractsSnapshotPacket(A,B,100,false,data.rows(A),"Confirmed team");var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{CooperativeContractsSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(CooperativeContractsSnapshotPacket.decode(b))&&b.readableBytes()==0,"Cooperative state changed on wire");b.clear();var team=current(data);var request=new RequestCooperativeContractsPacket(A,B,RequestCooperativeContractsPacket.Action.REVIEW,team.id(),team.revision(),"");RequestCooperativeContractsPacket.encode(request,b);h.assertTrue(request.equals(RequestCooperativeContractsPacket.decode(b))&&b.readableBytes()==0,"Cooperative request changed on wire");}finally{b.release();}
      h.assertTrue(!snapshot.matches(A,null)&&!snapshot.matches(A,C),"Late reply accepted");rejects(h,()->new RequestCooperativeContractsPacket(A,B,RequestCooperativeContractsPacket.Action.REVIEW,current(data).id(),current(data).revision(),"forged proof"));rejects(h,()->new RequestCooperativeContractsPacket(A,B,RequestCooperativeContractsPacket.Action.INVITE,CooperativeContracts.NONE,0,"bad player name"));h.succeed();
   }
   @GameTest(template="empty") public static void cooperativeReportLayoutClearsControlsAndFooter(GameTestHelper h){
      for(int width:new int[]{320,480,650})for(int height:new int[]{224,242,410}){var layout=CooperativeContractsLayout.of(width,height);h.assertTrue(layout.usable()&&CooperativeContractsLayout.BODY_Y>94&&CooperativeContractsLayout.BODY_Y+(layout.rows()-1)*11+9<=height-54,"Cooperative report overlaps controls/footer");}
      h.assertTrue(!CooperativeContractsLayout.of(319,410).usable()&&!CooperativeContractsLayout.of(650,223).usable(),"Unsupported cooperative layout accepted");h.succeed();
   }
}
