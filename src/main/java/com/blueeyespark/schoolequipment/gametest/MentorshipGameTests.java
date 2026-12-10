package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class MentorshipGameTests{
   private record Fixture(Mentorship data,PracticalTrials trials,UUID mentor,UUID student){}
   private static PracticalTrials.Proof proof(String creature,long tick){return new PracticalTrials.Proof(UUID.randomUUID(),ResourceLocation.tryParse(creature),ResourceLocation.tryParse("irons_spellbooks:firebolt"),tick);}
   private static void complete(PracticalTrials trials,UUID actor){trials.accept(actor,0,0);trials.recordDefeat(actor,proof("minecraft:zombie",1));trials.recordDefeat(actor,proof("minecraft:spider",2));trials.recordDefeat(actor,proof("minecraft:skeleton",3));}
   private static Fixture fixture(int studentProofs){
      var f=new Fixture(new Mentorship(),new PracticalTrials(),UUID.randomUUID(),UUID.randomUUID());complete(f.trials,f.mentor);
      if(studentProofs>=0){f.trials.accept(f.student,0,5);if(studentProofs>0)f.trials.recordDefeat(f.student,proof("minecraft:zombie",6));if(studentProofs>1)f.trials.recordDefeat(f.student,proof("minecraft:spider",7));if(studentProofs>2)f.trials.recordDefeat(f.student,proof("minecraft:skeleton",8));}
      return f;
   }
   private static UUID invite(Fixture f,long now){f.data.invite(f.mentor,"Mentor",f.student,"Student",f.data.revision(f.mentor),f.trials,now);return f.data.rows(f.mentor).get(0).id();}
   private static UUID active(Fixture f){UUID id=invite(f,10);f.data.accept(f.student,id,f.data.revision(f.student),f.trials,20);return id;}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid mentorship authority accepted");}
   @GameTest(template="empty") public static void mentorsNeedActualCompletedPracticalEligibility(GameTestHelper h){
      var data=new Mentorship();var trials=new PracticalTrials();UUID mentor=UUID.randomUUID(),student=UUID.randomUUID();var before=data.save(new CompoundTag());
      data.invite(mentor,"Mentor",student,"Student",0,trials,10);trials.accept(mentor,0,1);data.invite(mentor,"Mentor",student,"Student",0,trials,10);
      h.assertTrue(before.equals(data.save(new CompoundTag())),"Unqualified or merely enrolled mentor invited a student");complete(trials,mentor); // Existing enrollment keeps its original time; three distinct proofs complete it.
      h.assertTrue(Mentorship.eligible(trials,mentor),"Completed native practical evidence not recognized");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipInvitationRequiresStudentConsentAndStaysParticipantPrivate(GameTestHelper h){
      var f=fixture(0);UUID id=invite(f,10);var lesson=f.data.find(f.student,id);
      h.assertTrue(lesson.phase()==Mentorship.Phase.INVITED&&f.data.rows(UUID.randomUUID()).isEmpty()&&f.data.find(UUID.randomUUID(),id)==null,"Invitation active without consent or leaked to another actor");
      f.data.accept(f.student,id,f.data.revision(f.student),f.trials,20);h.assertTrue(f.data.find(f.mentor,id).phase()==Mentorship.Phase.ACTIVE,"Student consent did not start lesson");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipWrongRolesCannotAcceptOrReview(GameTestHelper h){
      var f=fixture(0);UUID id=invite(f,10);var before=f.data.save(new CompoundTag());f.data.accept(f.mentor,id,f.data.revision(f.mentor),f.trials,20);
      h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Mentor accepted on student's behalf");f.data.accept(f.student,id,f.data.revision(f.student),f.trials,20);before=f.data.save(new CompoundTag());
      f.data.review(f.student,id,f.data.revision(f.student),f.trials,22);f.data.leave(UUID.randomUUID(),id,0);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Student reviewed or stranger changed a lesson");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipRequiresNewStudentProofAfterAcceptanceTick(GameTestHelper h){
      var f=fixture(1);UUID id=active(f);var before=f.data.save(new CompoundTag());f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,21);
      f.trials.recordDefeat(f.student,proof("minecraft:spider",20));f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,22);
      h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Existing or same-tick student evidence completed lesson");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipRecordsExactlyOneNewOwnedCitationWithoutResetOrReplay(GameTestHelper h){
      var f=fixture(1);UUID id=active(f);var sourceBefore=f.trials.save(new CompoundTag());var next=proof("minecraft:spider",21);f.trials.recordDefeat(f.student,next);
      var sourceAfter=f.trials.save(new CompoundTag());f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,22);var done=f.data.find(f.student,id);var before=f.data.save(new CompoundTag());
      f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,23);f.data.leave(f.student,id,f.data.revision(f.student));
      h.assertTrue(done.phase()==Mentorship.Phase.COMPLETE&&done.proof().equals(next)&&done.completedAt()==22&&before.equals(f.data.save(new CompoundTag()))&&sourceAfter.equals(f.trials.save(new CompoundTag()))&&!sourceBefore.equals(sourceAfter),"Completion changed original practical data or replay reset/duplicated lesson");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipAllowsStudentToEnrollAfterConsent(GameTestHelper h){
      var f=fixture(-1);UUID id=active(f);f.trials.accept(f.student,0,21);f.trials.recordDefeat(f.student,proof("minecraft:zombie",22));f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,23);
      h.assertTrue(f.data.find(f.student,id).phase()==Mentorship.Phase.COMPLETE,"New student could not enroll and learn after consent");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipRejectsStudentsWithNoRemainingPracticalEvidence(GameTestHelper h){
      var f=fixture(3);var before=f.data.save(new CompoundTag());f.data.invite(f.mentor,"Mentor",f.student,"Student",0,f.trials,10);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Already complete student received impossible lesson");
      f=fixture(2);UUID id=invite(f,10);f.trials.recordDefeat(f.student,proof("minecraft:skeleton",11));before=f.data.save(new CompoundTag());f.data.accept(f.student,id,f.data.revision(f.student),f.trials,20);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Student completed before consent entered impossible active lesson");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipUnsupportedPracticalSourceCannotAuthorizeChanges(GameTestHelper h){
      var f=fixture(0);UUID id=active(f);var root=f.trials.save(new CompoundTag());root.putInt("Version",99);var unsupported=PracticalTrials.load(root);var before=f.data.save(new CompoundTag());
      f.data.review(f.mentor,id,f.data.revision(f.mentor),unsupported,30);f.data.invite(f.mentor,"Mentor",UUID.randomUUID(),"Other",f.data.revision(f.mentor),unsupported,30);
      h.assertTrue(before.equals(f.data.save(new CompoundTag()))&&root.equals(unsupported.save(new CompoundTag())),"Unsupported source became eligibility or was overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipRejectsSourceEnrollmentRollbackAndLostBaselineEvidence(GameTestHelper h){
      for(boolean lost:new boolean[]{false,true}){var f=fixture(1);UUID id=active(f);f.trials.recordDefeat(f.student,proof("minecraft:spider",21));var root=f.trials.save(new CompoundTag());
         for(Tag raw:root.getList("Players",Tag.TAG_COMPOUND)){var row=(CompoundTag)raw;if(!row.getUUID("Player").equals(f.student))continue;if(lost){var proofs=row.getList("Proofs",Tag.TAG_COMPOUND);proofs.remove(0);row.putInt("Revision",1+proofs.size());}else row.putLong("AcceptedAt",4);}
         var changed=PracticalTrials.load(root);h.assertTrue(!changed.readOnly(),"Source-reset fixture invalid");var before=f.data.save(new CompoundTag());f.data.review(f.mentor,id,f.data.revision(f.mentor),changed,22);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Changed source enrollment/baseline authorized mentorship");
      }h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipRejectsStaleRevisionsBeforeEveryMutation(GameTestHelper h){
      var f=fixture(0);UUID id=invite(f,10);var before=f.data.save(new CompoundTag());f.data.accept(f.student,id,0,f.trials,20);f.data.leave(f.student,id,0);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Stale invitation selection changed state");
      f.data.accept(f.student,id,1,f.trials,20);f.trials.recordDefeat(f.student,proof("minecraft:zombie",21));before=f.data.save(new CompoundTag());f.data.review(f.mentor,id,1,f.trials,22);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Stale review accepted proof");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipExpiredOrRollbackInvitesCanBeDeclinedWithoutLockingStudent(GameTestHelper h){
      for(long now:new long[]{9,6011}){var f=fixture(0);UUID id=invite(f,10);var before=f.data.save(new CompoundTag());f.data.accept(f.student,id,f.data.revision(f.student),f.trials,now);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Expired/time-reversed invitation accepted");f.data.leave(f.student,id,f.data.revision(f.student));h.assertTrue(f.data.rows(f.student).isEmpty(),"Expired invitation could not be declined");f.data.invite(f.mentor,"Mentor",f.student,"Student",f.data.revision(f.mentor),f.trials,7000);h.assertTrue(f.data.rows(f.student).size()==1,"Declining invitation permanently locked student");}h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipCapsMentorRosterAndDuplicateStudentInvites(GameTestHelper h){
      var f=fixture(0);invite(f,10);var before=f.data.save(new CompoundTag());f.data.invite(f.mentor,"Mentor",f.student,"Student",f.data.revision(f.mentor),f.trials,11);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Duplicate student invitation retained");
      for(int i=1;i<4;i++)f.data.invite(f.mentor,"Mentor",UUID.randomUUID(),"Student"+i,f.data.revision(f.mentor),f.trials,11+i);before=f.data.save(new CompoundTag());f.data.invite(f.mentor,"Mentor",UUID.randomUUID(),"Overflow",f.data.revision(f.mentor),f.trials,20);
      h.assertTrue(f.data.rows(f.mentor).size()==4&&before.equals(f.data.save(new CompoundTag())),"Mentor capacity exceeded");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipPersistsPrivateCompletedEvidenceAcrossReload(GameTestHelper h){
      var f=fixture(1);UUID id=active(f);f.trials.recordDefeat(f.student,proof("minecraft:spider",21));f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,22);var root=f.data.save(new CompoundTag());var loaded=Mentorship.load(root);
      h.assertTrue(!loaded.readOnly()&&root.equals(loaded.save(new CompoundTag()))&&loaded.rows(f.mentor).equals(f.data.rows(f.mentor))&&loaded.rows(UUID.randomUUID()).isEmpty()&&loaded.find(f.student,id).baseline().size()==1,"Reload lost evidence, baseline or privacy");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipPreservesUnknownAndMalformedLessonDataReadOnly(GameTestHelper h){
      var f=fixture(1);UUID id=active(f);
      for(boolean future:new boolean[]{false,true}){var root=f.data.save(new CompoundTag());if(future)root.putInt("Version",99);else root.getList("Lessons",Tag.TAG_COMPOUND).getCompound(0).putLong("SourceAcceptedAt",-1);var loaded=Mentorship.load(root);
         loaded.leave(f.student,id,loaded.revision(f.student));loaded.invite(f.mentor,"Mentor",UUID.randomUUID(),"Other",0,f.trials,30);
         h.assertTrue(loaded.readOnly()&&loaded.rows(f.student).isEmpty()&&root.equals(loaded.save(new CompoundTag())),"Unknown schema exposed or rewrote partial lesson evidence");
      }h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipDoesNotCiteAnotherStudentsEvidence(GameTestHelper h){
      var f=fixture(0);UUID id=active(f),other=UUID.randomUUID();f.trials.accept(other,0,21);f.trials.recordDefeat(other,proof("minecraft:zombie",22));var before=f.data.save(new CompoundTag());f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,23);
      h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Another student's evidence completed this lesson");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipPacketsRoundTripWithoutSendingBaselineHistory(GameTestHelper h){
      var f=fixture(1);active(f);var rows=f.data.rows(f.mentor);h.assertTrue(rows.get(0).proof()==null,"Prior student trial proof leaked into mentor row");
      var packet=new MentorshipSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),f.data.revision(f.mentor),rows,false,true,true,"Confirmed");var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{MentorshipSnapshotPacket.encode(packet,b);h.assertTrue(packet.equals(MentorshipSnapshotPacket.decode(b))&&b.readableBytes()==0,"Lesson snapshot changed on wire");b.clear();var request=new RequestMentorshipPacket(packet.bookId(),UUID.randomUUID(),RequestMentorshipPacket.Action.INVITE,packet.revision(),Mentorship.NONE,"Student");RequestMentorshipPacket.encode(request,b);h.assertTrue(request.equals(RequestMentorshipPacket.decode(b)),"Invitation authority changed on wire");}finally{b.release();}
      h.assertTrue(!packet.matches(packet.bookId(),null)&&!packet.matches(packet.bookId(),UUID.randomUUID()),"Late mentorship reply accepted");
      rejects(h,()->new RequestMentorshipPacket(packet.bookId(),UUID.randomUUID(),RequestMentorshipPacket.Action.REVIEW,packet.revision(),Mentorship.NONE,""));rejects(h,()->new RequestMentorshipPacket(packet.bookId(),UUID.randomUUID(),RequestMentorshipPacket.Action.INVITE,0,Mentorship.NONE,"invented evidence"));
      rejects(h,()->new MentorshipSnapshotPacket(packet.bookId(),UUID.randomUUID(),1,rows,true,true,true,""));h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipRequiresNearbyLivingDistinctParticipants(GameTestHelper h){
      var a=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"MentorNear"));var b=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"StudentNear"));a.setPos(0,100,0);b.setPos(32,100,0);
      h.assertTrue(RequestMentorshipPacket.nearby(a,b)&&!RequestMentorshipPacket.nearby(a,a)&&!RequestMentorshipPacket.nearby(a,null),"Nearby participant boundary invalid");b.setPos(33,100,0);h.assertTrue(!RequestMentorshipPacket.nearby(a,b),"Distant partner accepted");b.setPos(1,100,0);b.setHealth(0);h.assertTrue(!RequestMentorshipPacket.nearby(a,b),"Dead partner accepted");h.succeed();
   }
   @GameTest(template="empty") public static void mentorshipReportNeverOverlapsControlsAtSupportedSizes(GameTestHelper h){
      for(int height=242;height<=410;height++){var layout=MentorshipLayout.of(320,height);h.assertTrue(layout.usable()&&layout.rows()>0&&MentorshipLayout.BODY_Y+(layout.rows()-1)*11+9<=height-52,"Mentorship report overlaps footer");}
      h.assertTrue(!MentorshipLayout.of(319,410).usable()&&!MentorshipLayout.of(650,241).usable()&&MentorshipLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).rows()==0&&MentorshipLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(MentorshipLayout.of(10000,10000)),"Mentorship tiny/extreme layout unsafe");h.succeed();
   }
}
