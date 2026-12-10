package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class MentorshipKindsGameTests{
   private record Fixture(Mentorship data,PracticalTrials finisher,PracticalTrials marksman,UUID mentor,UUID student){}
   private static PracticalTrials.Proof proof(String creature,long tick){return new PracticalTrials.Proof(UUID.randomUUID(),ResourceLocation.tryParse(creature),ResourceLocation.tryParse("irons_spellbooks:firebolt"),tick);}
   private static void complete(PracticalTrials data,UUID owner){data.accept(owner,0,0);data.recordDefeat(owner,proof("minecraft:zombie",1));data.recordDefeat(owner,proof("minecraft:skeleton",2));data.recordDefeat(owner,proof("minecraft:spider",3));}
   private static Fixture fixture(){var f=new Fixture(new Mentorship(),new PracticalTrials(),new PracticalTrials(),UUID.randomUUID(),UUID.randomUUID());complete(f.finisher,f.mentor);complete(f.marksman,f.mentor);return f;}
   private static UUID invite(Fixture f,PracticalTrials.Kind kind){f.data.invite(f.mentor,"Mentor",f.student,"Student",f.data.revision(f.mentor),kind,f.finisher,f.marksman,10);return f.data.rows(f.student).stream().filter(row->row.kind()==kind).findFirst().orElseThrow().id();}
   private static UUID activeMarksman(Fixture f){f.marksman.accept(f.student,0,5);f.marksman.recordDefeat(f.student,proof("minecraft:zombie",6));UUID id=invite(f,PracticalTrials.Kind.MARKSMAN);f.data.accept(f.student,id,f.data.revision(f.student),f.finisher,f.marksman,20);return id;}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid mentorship kind authority accepted");}
   @GameTest(template="empty") public static void marksmanMentorMustCompleteMarksmanRatherThanOnlyFinisher(GameTestHelper h){
      var f=new Fixture(new Mentorship(),new PracticalTrials(),new PracticalTrials(),UUID.randomUUID(),UUID.randomUUID());complete(f.finisher,f.mentor);var before=f.data.save(new CompoundTag());
      f.data.invite(f.mentor,"Mentor",f.student,"Student",0,PracticalTrials.Kind.MARKSMAN,f.finisher,f.marksman,10);
      h.assertTrue(before.equals(f.data.save(new CompoundTag()))&&Mentorship.eligible(PracticalTrials.Kind.FINISHER,f.finisher,f.marksman,f.mentor)&&!Mentorship.eligible(PracticalTrials.Kind.MARKSMAN,f.finisher,f.marksman,f.mentor),"Cross-kind practical eligibility authorized a Marksman mentor");
      complete(f.marksman,f.mentor);UUID id=invite(f,PracticalTrials.Kind.MARKSMAN);h.assertTrue(f.data.find(f.student,id).kind()==PracticalTrials.Kind.MARKSMAN,"Matching completed source could not invite");h.succeed();
   }
   @GameTest(template="empty") public static void marksmanLessonRequiresFreshMatchingStudentProofAndLeavesSourcesUnchanged(GameTestHelper h){
      var f=fixture();f.finisher.accept(f.student,0,5);UUID id=activeMarksman(f);f.finisher.recordDefeat(f.student,proof("minecraft:zombie",21));var before=f.data.save(new CompoundTag());
      f.data.review(f.mentor,id,f.data.revision(f.mentor),f.finisher,f.marksman,22);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Finisher outcome completed a Marksman lesson");
      var fresh=proof("minecraft:skeleton",23);f.marksman.recordDefeat(f.student,fresh);var source=f.marksman.save(new CompoundTag());
      f.data.review(f.mentor,id,f.data.revision(f.mentor),f.finisher,f.marksman,24);var done=f.data.find(f.student,id);var saved=f.data.save(new CompoundTag());
      f.data.review(f.mentor,id,f.data.revision(f.mentor),f.finisher,f.marksman,25);f.data.leave(f.student,id,f.data.revision(f.student));
      h.assertTrue(done.phase()==Mentorship.Phase.COMPLETE&&done.kind()==PracticalTrials.Kind.MARKSMAN&&done.proof().equals(fresh)&&source.equals(f.marksman.save(new CompoundTag()))&&saved.equals(f.data.save(new CompoundTag())),"Marksman completion mutated source, lost kind or replayed a retained lesson");h.succeed();
   }
   @GameTest(template="empty") public static void legacyFinisherApiCannotAccidentallyAcceptOrReviewMarksmanLesson(GameTestHelper h){
      var f=fixture();f.marksman.accept(f.student,0,5);UUID id=invite(f,PracticalTrials.Kind.MARKSMAN);var before=f.data.save(new CompoundTag());
      f.data.accept(f.student,id,f.data.revision(f.student),f.finisher,20);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Legacy Finisher-only API accepted Marksman consent against wrong source");
      f.data.accept(f.student,id,f.data.revision(f.student),f.finisher,f.marksman,20);f.marksman.recordDefeat(f.student,proof("minecraft:zombie",21));before=f.data.save(new CompoundTag());
      f.data.review(f.mentor,id,f.data.revision(f.mentor),f.finisher,22);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Legacy Finisher-only API reviewed Marksman proof");h.succeed();
   }
   @GameTest(template="empty") public static void studentMayRetainOneLessonPerKindWithoutDuplicateKindReset(GameTestHelper h){
      var f=fixture();UUID finisher=invite(f,PracticalTrials.Kind.FINISHER),marksman=invite(f,PracticalTrials.Kind.MARKSMAN);var before=f.data.save(new CompoundTag());
      f.data.invite(f.mentor,"Mentor",f.student,"Student",f.data.revision(f.mentor),PracticalTrials.Kind.MARKSMAN,f.finisher,f.marksman,11);
      var loaded=Mentorship.load(before);h.assertTrue(!finisher.equals(marksman)&&f.data.rows(f.student).size()==2&&before.equals(f.data.save(new CompoundTag()))&&!loaded.readOnly()&&loaded.rows(f.student).equals(f.data.rows(f.student)),"Per-kind student lessons were blocked, duplicated, reset or lost on reload");h.succeed();
   }
   @GameTest(template="empty") public static void marksmanBaselineAndEnrollmentChangesStillRejectLessonCompletion(GameTestHelper h){
      for(boolean lost:new boolean[]{false,true}){var f=fixture();UUID id=activeMarksman(f);f.marksman.recordDefeat(f.student,proof("minecraft:skeleton",21));var root=f.marksman.save(new CompoundTag());
         for(Tag raw:root.getList("Players",Tag.TAG_COMPOUND)){var row=(CompoundTag)raw;if(!row.getUUID("Player").equals(f.student))continue;if(lost){var proofs=row.getList("Proofs",Tag.TAG_COMPOUND);proofs.remove(0);row.putInt("Revision",1+proofs.size());}else row.putLong("AcceptedAt",4);}
         var changed=PracticalTrials.load(root);h.assertTrue(!changed.readOnly(),"Changed source fixture invalid");var before=f.data.save(new CompoundTag());
         f.data.review(f.mentor,id,f.data.revision(f.mentor),f.finisher,changed,22);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Marksman baseline loss/enrollment rollback authorized completion");
      }h.succeed();
   }
   @GameTest(template="empty") public static void legacyVersionOneLessonsMigrateAsFinisherWithoutLosingConsentProofOrRevision(GameTestHelper h){
      var f=fixture();f.finisher.accept(f.student,0,5);f.finisher.recordDefeat(f.student,proof("minecraft:zombie",6));UUID id=invite(f,PracticalTrials.Kind.FINISHER);
      f.data.accept(f.student,id,f.data.revision(f.student),f.finisher,20);f.finisher.recordDefeat(f.student,proof("minecraft:skeleton",21));f.data.review(f.mentor,id,f.data.revision(f.mentor),f.finisher,22);
      var legacy=f.data.save(new CompoundTag());legacy.putInt("Version",1);legacy.remove("Rewards");for(Tag raw:legacy.getList("Lessons",Tag.TAG_COMPOUND))((CompoundTag)raw).remove("Kind");
      var loaded=Mentorship.load(legacy);h.assertTrue(!loaded.readOnly()&&loaded.find(f.student,id).kind()==PracticalTrials.Kind.FINISHER&&loaded.rows(f.student).equals(f.data.rows(f.student))&&loaded.revision(f.student)==f.data.revision(f.student)&&loaded.find(f.student,id).baseline().equals(f.data.find(f.student,id).baseline())&&loaded.save(new CompoundTag()).getInt("Version")==Mentorship.VERSION,"Legacy consent, proof, baseline or revisions changed during migration");h.succeed();
   }
   @GameTest(template="empty") public static void unknownMissingAndWrongTypedLessonKindsPreserveOriginalSaveReadOnly(GameTestHelper h){
      var f=fixture();invite(f,PracticalTrials.Kind.MARKSMAN);var valid=f.data.save(new CompoundTag());
      for(int mode=0;mode<3;mode++){var root=valid.copy();var row=root.getList("Lessons",Tag.TAG_COMPOUND).getCompound(0);if(mode==0)row.putString("Kind","UNKNOWN");if(mode==1)row.remove("Kind");if(mode==2)row.putInt("Kind",1);
         var loaded=Mentorship.load(root);h.assertTrue(loaded.readOnly()&&loaded.rows(f.student).isEmpty()&&root.equals(loaded.save(new CompoundTag())),"Unsupported lesson kind was downgraded, exposed or discarded");
      }h.succeed();
   }
   @GameTest(template="empty") public static void kindAwarePacketsRoundTripWithoutSharingEarlierStudentProofs(GameTestHelper h){
      var f=fixture();activeMarksman(f);var rows=f.data.rows(f.mentor);h.assertTrue(rows.get(0).proof()==null,"Earlier Marksman baseline history leaked into a lesson row");
      var packet=new MentorshipSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),f.data.revision(f.mentor),rows,false,true,true,"Marksman confirmed",PracticalTrials.Kind.MARKSMAN);var buffer=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{MentorshipSnapshotPacket.encode(packet,buffer);h.assertTrue(packet.equals(MentorshipSnapshotPacket.decode(buffer))&&buffer.readableBytes()==0,"Kind/lesson changed on snapshot wire");buffer.clear();
         var request=new RequestMentorshipPacket(packet.bookId(),UUID.randomUUID(),RequestMentorshipPacket.Action.INVITE,packet.revision(),Mentorship.NONE,"Student",PracticalTrials.Kind.MARKSMAN);RequestMentorshipPacket.encode(request,buffer);h.assertTrue(request.equals(RequestMentorshipPacket.decode(buffer))&&buffer.readableBytes()==0,"Selected kind changed on request wire");
      }finally{buffer.release();}
      rejects(h,()->new MentorshipSnapshotPacket(packet.bookId(),packet.requestId(),packet.revision(),rows,false,true,true,"Wrong selected kind",PracticalTrials.Kind.FINISHER));h.succeed();
   }
   @GameTest(template="empty") public static void marksmanStaleConsentAndSameTickEvidenceDoNotChangeLesson(GameTestHelper h){
      var f=fixture();f.marksman.accept(f.student,0,5);UUID id=invite(f,PracticalTrials.Kind.MARKSMAN);var before=f.data.save(new CompoundTag());
      f.data.accept(f.student,id,0,f.finisher,f.marksman,20);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Stale Marksman consent changed lesson");
      f.data.accept(f.student,id,f.data.revision(f.student),f.finisher,f.marksman,20);f.marksman.recordDefeat(f.student,proof("minecraft:zombie",20));before=f.data.save(new CompoundTag());
      f.data.review(f.mentor,id,f.data.revision(f.mentor),f.finisher,f.marksman,21);h.assertTrue(before.equals(f.data.save(new CompoundTag())),"Same-tick Marksman outcome became post-consent evidence");h.succeed();
   }
}
