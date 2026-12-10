package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import io.netty.buffer.Unpooled;
@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class MentorshipRewards138GameTests {
   private record Fixture(Mentorship data,PracticalTrials trials,UUID mentor,UUID student,UUID lesson){}
   private static PracticalTrials.Proof proof(String creature,long tick){return new PracticalTrials.Proof(UUID.randomUUID(),ResourceLocation.tryParse("minecraft:"+creature),ResourceLocation.tryParse("irons_spellbooks:firebolt"),tick);}
   private static void qualify(PracticalTrials trials,UUID actor){trials.accept(actor,0,0);trials.recordDefeat(actor,proof("zombie",1));trials.recordDefeat(actor,proof("skeleton",2));trials.recordDefeat(actor,proof("spider",3));}
   private static Fixture fixture(){var data=new Mentorship();var trials=new PracticalTrials();UUID mentor=UUID.randomUUID(),student=UUID.randomUUID();qualify(trials,mentor);UUID lesson=lesson(data,trials,mentor,student,10);return new Fixture(data,trials,mentor,student,lesson);}
   private static UUID lesson(Mentorship data,PracticalTrials trials,UUID mentor,UUID student,long tick){data.invite(mentor,"Mentor",student,"Student",data.revision(mentor),trials,tick);var id=data.rows(student).get(0).id();data.accept(student,id,data.revision(student),trials,tick+1);trials.accept(student,0,tick+2);trials.recordDefeat(student,proof("zombie",tick+3));data.review(mentor,id,data.revision(mentor),trials,tick+4);return id;}
   private static ItemStack book(){var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());return book;}
   @GameTest(template="empty") public static void mentorAndStudentClaimIndependentBoundedRewards(GameTestHelper h){
      var f=fixture();var mentorBook=book();var studentBook=book();var source=f.trials.save(new CompoundTag());
      var mentor=f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),mentorBook);var student=f.data.claim(f.student,f.lesson,f.data.revision(f.student),studentBook);
      h.assertTrue(mentor.paid()==25&&student.paid()==15&&GrimoireData.insight(mentorBook)==25&&GrimoireData.insight(studentBook)==15&&f.data.rewarded(f.mentor,f.lesson)&&f.data.rewarded(f.student,f.lesson)&&source.equals(f.trials.save(new CompoundTag())),"Role rewards missing, mixed, unbounded or changed native trial data");h.succeed();
   }
   @GameTest(template="empty") public static void rewardReceiptsBlockReplayAcrossBooksAndReload(GameTestHelper h){
      var f=fixture();var book=book();int revision=f.data.revision(f.mentor);f.data.claim(f.mentor,f.lesson,revision,book);var other=book();var saved=f.data.save(new CompoundTag());var loaded=Mentorship.load(saved);
      h.assertTrue(!loaded.readOnly()&&f.data.claim(f.mentor,f.lesson,revision,other).paid()==0&&loaded.claim(f.mentor,f.lesson,loaded.revision(f.mentor),other).paid()==0&&GrimoireData.insight(other)==0&&saved.equals(loaded.save(new CompoundTag())),"Replay, new book or reload repeated a reward");h.succeed();
   }
   @GameTest(template="empty") public static void multipleStudentsDoNotRepeatMentorRoleKindReward(GameTestHelper h){
      var f=fixture();var book=book();f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),book);UUID secondStudent=UUID.randomUUID();var second=lesson(f.data,f.trials,f.mentor,secondStudent,30);
      h.assertTrue(f.data.claim(f.mentor,second,f.data.revision(f.mentor),book).paid()==0&&f.data.rewarded(f.mentor,second)&&f.data.rewardedLessons(f.mentor).containsAll(Set.of(f.lesson,second))&&GrimoireData.insight(book)==25&&f.data.claim(secondStudent,second,f.data.revision(secondStudent),book()).paid()==15,"Additional student farmed mentor payout or lost independent student award");h.succeed();
   }
   @GameTest(template="empty") public static void incompleteAndNonparticipantLessonsCannotPay(GameTestHelper h){
      var f=fixture();var book=book();UUID stranger=UUID.randomUUID();var before=f.data.save(new CompoundTag());h.assertTrue(f.data.claim(stranger,f.lesson,0,book).paid()==0&&before.equals(f.data.save(new CompoundTag())),"Nonparticipant was paid");
      UUID student=UUID.randomUUID();f.data.invite(f.mentor,"Mentor",student,"Student",f.data.revision(f.mentor),f.trials,30);UUID pending=f.data.rows(student).get(0).id();before=f.data.save(new CompoundTag());h.assertTrue(f.data.claim(student,pending,f.data.revision(student),book).paid()==0&&before.equals(f.data.save(new CompoundTag()))&&GrimoireData.insight(book)==0,"Unaccepted lesson paid");h.succeed();
   }
   @GameTest(template="empty") public static void insufficientBalanceCapacityRetainsUnclaimedReward(GameTestHelper h){
      var f=fixture();var book=book();GrimoireData.setInsight(book,Integer.MAX_VALUE-10);var before=book.save(new CompoundTag());var data=f.data.save(new CompoundTag());h.assertTrue(f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),book).paid()==0&&before.equals(book.save(new CompoundTag()))&&data.equals(f.data.save(new CompoundTag()))&&!f.data.rewarded(f.mentor,f.lesson),"Overflow spent or discarded a claim");GrimoireData.setInsight(book,0);h.assertTrue(f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),book).paid()==25,"Retained reward could not be claimed later");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedBookEconomyDoesNotConsumeMentorshipAward(GameTestHelper h){
      var f=fixture();var book=book();GrimoireData.root(book).putInt("InsightEconomyVersion",99);var before=book.save(new CompoundTag());h.assertTrue(f.data.claim(f.student,f.lesson,f.data.revision(f.student),book).paid()==0&&!f.data.rewarded(f.student,f.lesson)&&before.equals(book.save(new CompoundTag())),"Unsupported book changed or consumed reward");h.succeed();
   }
   @GameTest(template="empty") public static void staleClaimAndWrongItemLeaveBothStoresUnchanged(GameTestHelper h){
      var f=fixture();var book=book();var before=book.save(new CompoundTag());var data=f.data.save(new CompoundTag());h.assertTrue(f.data.claim(f.mentor,f.lesson,0,book).paid()==0&&f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),new ItemStack(Items.BOOK)).paid()==0&&before.equals(book.save(new CompoundTag()))&&data.equals(f.data.save(new CompoundTag())),"Stale selection or ordinary book authorized payment");h.succeed();
   }
   @GameTest(template="empty") public static void legacyVersionTwoMigratesCompletedProofWithoutInventingPaidReceipts(GameTestHelper h){
      var f=fixture();var legacy=f.data.save(new CompoundTag());legacy.putInt("Version",2);legacy.remove("Rewards");var loaded=Mentorship.load(legacy);h.assertTrue(!loaded.readOnly()&&loaded.rows(f.student).equals(f.data.rows(f.student))&&!loaded.rewarded(f.student,f.lesson)&&loaded.claim(f.student,f.lesson,loaded.revision(f.student),book()).paid()==15,"Legacy completed evidence lost or invented a payment");h.succeed();
   }
   @GameTest(template="empty") public static void malformedReceiptPreservesWholeMentorshipStoreReadOnly(GameTestHelper h){
      var f=fixture();f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),book());var valid=f.data.save(new CompoundTag());
      for(int mode=0;mode<5;mode++){var root=valid.copy();var receipts=root.getList("Rewards",Tag.TAG_COMPOUND);var receipt=receipts.getCompound(0);if(mode==0)receipt.putUUID("Player",UUID.randomUUID());if(mode==1)receipt.putUUID("Lesson",UUID.randomUUID());if(mode==2)receipt.putString("Kind","UNKNOWN");if(mode==3)receipt.putByte("Mentor",(byte)2);if(mode==4)receipts.add(receipt.copy());var loaded=Mentorship.load(root);h.assertTrue(loaded.readOnly()&&root.equals(loaded.save(new CompoundTag()))&&loaded.rows(f.mentor).isEmpty()&&loaded.claim(f.mentor,f.lesson,0,book()).paid()==0,"Malformed receipt discarded or authorized a fresh reward: "+mode);}h.succeed();
   }
   @GameTest(template="empty") public static void paidSnapshotsRoundTripAndRejectUnprovenReceiptIds(GameTestHelper h){
      var f=fixture();f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),book());var packet=new MentorshipSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),f.data.revision(f.mentor),f.data.rows(f.mentor),false,true,true,"Paid",PracticalTrials.Kind.FINISHER,f.data.rewardedLessons(f.mentor));var b=new FriendlyByteBuf(Unpooled.buffer());try{MentorshipSnapshotPacket.encode(packet,b);h.assertTrue(packet.equals(MentorshipSnapshotPacket.decode(b)),"Paid snapshot changed");}finally{b.release();}
      boolean rejected=false;try{new MentorshipSnapshotPacket(packet.bookId(),packet.requestId(),packet.revision(),packet.rows(),false,true,true,"Invalid",packet.kind(),Set.of(UUID.randomUUID()));}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Unrelated claimed row accepted");h.succeed();
   }
   @GameTest(template="empty") public static void claimRequestRoundTripSuppliesNoClientRewardAmount(GameTestHelper h){
      var packet=new RequestMentorshipPacket(UUID.randomUUID(),UUID.randomUUID(),RequestMentorshipPacket.Action.CLAIM,3,UUID.randomUUID(),"",PracticalTrials.Kind.MARKSMAN);var b=new FriendlyByteBuf(Unpooled.buffer());try{RequestMentorshipPacket.encode(packet,b);h.assertTrue(packet.equals(RequestMentorshipPacket.decode(b))&&b.readableBytes()==0,"Claim request roundtrip changed");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void studentMayLaterEarnMentorAwardWithoutRepeatingStudentReward(GameTestHelper h){
      var f=fixture();var book=book();f.data.claim(f.student,f.lesson,f.data.revision(f.student),book);
      f.trials.recordDefeat(f.student,proof("skeleton",20));f.trials.recordDefeat(f.student,proof("spider",21));UUID newcomer=UUID.randomUUID();var teaching=lesson(f.data,f.trials,f.student,newcomer,30);
      h.assertTrue(f.data.claim(f.student,teaching,f.data.revision(f.student),book).paid()==25&&GrimoireData.insight(book)==40&&f.data.claim(f.student,f.lesson,f.data.revision(f.student),book).paid()==0,"Student-to-mentor progression lost distinct role award or repeated earlier reward");h.succeed();
   }
   @GameTest(template="empty") public static void twoKindsPayIndependentlyAndRetainBothReceiptsOnReload(GameTestHelper h){
      var f=fixture();var book=book();f.data.claim(f.mentor,f.lesson,f.data.revision(f.mentor),book);var marksman=new PracticalTrials();qualify(marksman,f.mentor);
      f.data.invite(f.mentor,"Mentor",f.student,"Student",f.data.revision(f.mentor),PracticalTrials.Kind.MARKSMAN,f.trials,marksman,30);
      var id=f.data.rows(f.student).stream().filter(row->row.kind()==PracticalTrials.Kind.MARKSMAN).findFirst().orElseThrow().id();f.data.accept(f.student,id,f.data.revision(f.student),f.trials,marksman,31);marksman.accept(f.student,0,32);marksman.recordDefeat(f.student,proof("zombie",33));f.data.review(f.mentor,id,f.data.revision(f.mentor),f.trials,marksman,34);
      h.assertTrue(f.data.claim(f.mentor,id,f.data.revision(f.mentor),book).paid()==25&&GrimoireData.insight(book)==50,"Separate lesson type award lost");var loaded=Mentorship.load(f.data.save(new CompoundTag()));h.assertTrue(!loaded.readOnly()&&loaded.rewardedLessons(f.mentor).equals(Set.of(f.lesson,id))&&loaded.claim(f.mentor,id,loaded.revision(f.mentor),book).paid()==0,"Multi-kind receipts lost or replayed");h.succeed();
   }
}
