package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Consented asymmetric lessons cite new student-owned practical evidence, never client counters. */
public final class Mentorship extends SavedData{
   public static final int VERSION=3,MAX_PLAYERS=2048,MAX_LESSONS=1024,MAX_MENTEES=4,MAX_ROWS=6;
   public static final int MENTOR_REWARD=25,STUDENT_REWARD=15;
   public static final long INVITE_TICKS=6000;
   public static final UUID NONE=new UUID(0,0);
   public static final String STORAGE_NAME="arcane_horizons_mentorship";
   public enum Phase{INVITED,ACTIVE,COMPLETE}
   public record Lesson(UUID id,UUID mentor,UUID student,String mentorName,String studentName,long invitedAt,long acceptedAt,long completedAt,long sourceAcceptedAt,List<UUID> baseline,PracticalTrials.Proof proof,PracticalTrials.Kind kind){
      public Lesson(UUID id,UUID mentor,UUID student,String mentorName,String studentName,long invitedAt,long acceptedAt,long completedAt,long sourceAcceptedAt,List<UUID> baseline,PracticalTrials.Proof proof){this(id,mentor,student,mentorName,studentName,invitedAt,acceptedAt,completedAt,sourceAcceptedAt,baseline,proof,PracticalTrials.Kind.FINISHER);}
      public Lesson{
         Objects.requireNonNull(kind);
         if(!identity(id)||!identity(mentor)||!identity(student)||mentor.equals(student)||!plain(mentorName)||!plain(studentName)||invitedAt<0||acceptedAt< -1||completedAt< -1)throw new IllegalArgumentException("Invalid lesson identity");
         baseline=List.copyOf(baseline);
         if(baseline.size()>2||baseline.stream().anyMatch(v->!identity(v))||new HashSet<>(baseline).size()!=baseline.size())throw new IllegalArgumentException("Invalid lesson baseline");
         if(sourceAcceptedAt< -1||sourceAcceptedAt<0&&!baseline.isEmpty())throw new IllegalArgumentException("Invalid lesson source time");
         if(acceptedAt<0){if(completedAt!=-1||sourceAcceptedAt!=-1||proof!=null||!baseline.isEmpty())throw new IllegalArgumentException("Unaccepted lesson evidence");}
         else if(acceptedAt<invitedAt||sourceAcceptedAt>acceptedAt||proof==null&&completedAt!=-1||proof!=null&&(completedAt<acceptedAt||proof.tick()<=acceptedAt||proof.tick()>completedAt||baseline.contains(proof.victim())))throw new IllegalArgumentException("Invalid lesson chronology");
      }
      public Phase phase(){return acceptedAt<0?Phase.INVITED:proof==null?Phase.ACTIVE:Phase.COMPLETE;}
      public boolean participant(UUID actor){return mentor.equals(actor)||student.equals(actor);}
   }
   /** Old student proof identities are never sent to the mentor; only the selected completed citation is shared. */
   public record Row(UUID id,UUID mentor,UUID student,String mentorName,String studentName,Phase phase,long invitedAt,long acceptedAt,long completedAt,PracticalTrials.Proof proof,PracticalTrials.Kind kind){
      public Row(UUID id,UUID mentor,UUID student,String mentorName,String studentName,Phase phase,long invitedAt,long acceptedAt,long completedAt,PracticalTrials.Proof proof){this(id,mentor,student,mentorName,studentName,phase,invitedAt,acceptedAt,completedAt,proof,PracticalTrials.Kind.FINISHER);}
      public Row{
         new Lesson(id,mentor,student,mentorName,studentName,invitedAt,acceptedAt,completedAt,-1,List.of(),proof,kind);
         if(phase!=(acceptedAt<0?Phase.INVITED:proof==null?Phase.ACTIVE:Phase.COMPLETE))throw new IllegalArgumentException("Lesson phase mismatch");
      }
      public boolean participant(UUID actor){return mentor.equals(actor)||student.equals(actor);}
   }
   private record RewardKey(UUID player,PracticalTrials.Kind kind,boolean mentor){}
   private final Map<RewardKey,UUID> rewards=new HashMap<>();
   private final Map<UUID,Integer> revisions=new HashMap<>();private final Map<UUID,Lesson> lessons=new HashMap<>();private CompoundTag preserved;
   private static RewardKey rewardKey(UUID actor,Lesson lesson){return new RewardKey(actor,lesson.kind,lesson.mentor.equals(actor));}
   public boolean rewarded(UUID actor,UUID lessonId){var lesson=find(actor,lessonId);return lesson!=null&&rewards.containsKey(rewardKey(actor,lesson));}
   public Set<UUID> rewardedLessons(UUID actor){var result=new HashSet<UUID>();for(var row:rows(actor))if(row.phase()==Phase.COMPLETE&&rewarded(actor,row.id()))result.add(row.id());return Set.copyOf(result);}
   public record Claim(int paid,String message){}
   /** Server-thread staged payment. As with contracts, world and inventory files are not an atomic crash transaction. */
   public Claim claim(UUID actor,UUID lessonId,int expected,net.minecraft.world.item.ItemStack book){
      var lesson=find(actor,lessonId);if(lesson==null||!canChange(actor,expected,lesson.mentor.equals(actor)?lesson.student:lesson.mentor)||lesson.phase()!=Phase.COMPLETE)
         return new Claim(0,"A current completed lesson owned by you is required. REFRESH.");
      var key=rewardKey(actor,lesson);if(rewards.containsKey(key))return new Claim(0,"This role and lesson type already paid you in this world. Repeating it or switching books cannot pay again.");
      if(!com.blueeyespark.schoolequipment.grimoire.GrimoireLocator.isMaster(book)||book.getCount()!=1)return new Claim(0,"Carry one identified Master Grimoire to receive this reward.");
      var staged=book.copy();if(!com.blueeyespark.schoolequipment.compat.legacy.LegacyGrimoireMigration.migrate(staged.getOrCreateTag()).usable())return new Claim(0,"Unsupported book data; the reward remains available.");
      var root=com.blueeyespark.schoolequipment.grimoire.GrimoireData.root(staged);if(root.getInt("InsightEconomyVersion")>2)return new Claim(0,"Unsupported Insight economy; the reward remains available.");
      int reward=key.mentor?MENTOR_REWARD:STUDENT_REWARD;int before=com.blueeyespark.schoolequipment.grimoire.GrimoireData.insight(staged);
      if((long)before+reward>Integer.MAX_VALUE)return new Claim(0,"Not enough Insight balance capacity. The reward remains available.");
      com.blueeyespark.schoolequipment.grimoire.GrimoireData.persistBookId(staged,com.blueeyespark.schoolequipment.grimoire.GrimoireData.bookId(book));
      int after=com.blueeyespark.schoolequipment.grimoire.GrimoireData.addInsight(staged,reward,"Mentorship: "+lesson.kind.title+" / "+(key.mentor?"mentor":"student"));
      if(after-before!=reward)return new Claim(0,"Reward could not be delivered. No claim recorded.");
      com.blueeyespark.schoolequipment.grimoire.GrimoireData.touch(staged);
      rewards.put(key,lessonId);changed(lesson.mentor,lesson.student);book.setTag(staged.getTag());
      return new Claim(reward,"Claimed "+reward+" Insight. One award per role and lesson type in this world; native progression is unchanged.");
   }
   public Mentorship(){}
   public static Mentorship get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(Mentorship::load,Mentorship::new,STORAGE_NAME);}
   public boolean readOnly(){return preserved!=null;}
   public static boolean identity(UUID id){return id!=null&&!id.equals(NONE);}
   private static boolean plain(String name){return name!=null&&!name.isBlank()&&name.length()<=32&&name.equals(ResearchLeads.clean(name,32));}
   public int revision(UUID actor){return readOnly()?0:revisions.getOrDefault(actor,0);}
   public Lesson find(UUID actor,UUID id){var row=lessons.get(id);return !readOnly()&&row!=null&&row.participant(actor)?row:null;}
   public List<Row> rows(UUID actor){
      if(readOnly()||!identity(actor))return List.of();
      return lessons.values().stream().filter(l->l.participant(actor)).sorted(Comparator.comparingLong(Lesson::invitedAt).thenComparing(l->l.id.toString()))
         .map(l->new Row(l.id,l.mentor,l.student,l.mentorName,l.studentName,l.phase(),l.invitedAt,l.acceptedAt,l.completedAt,l.proof,l.kind)).toList();
   }
   public static boolean eligible(PracticalTrials data,UUID actor){return data!=null&&!data.readOnly()&&data.view(actor).phase()==PracticalTrials.Phase.COMPLETE;}
   private static PracticalTrials source(PracticalTrials.Kind kind,PracticalTrials finisher,PracticalTrials marksman){return kind==PracticalTrials.Kind.FINISHER?finisher:kind==PracticalTrials.Kind.MARKSMAN?marksman:null;}
   public static boolean eligible(PracticalTrials.Kind kind,PracticalTrials finisher,PracticalTrials marksman,UUID actor){return eligible(source(kind,finisher,marksman),actor);}
   private boolean canChange(UUID actor,int expected,UUID other){
      return !readOnly()&&identity(actor)&&identity(other)&&expected==revision(actor)&&revision(actor)<Integer.MAX_VALUE&&revision(other)<Integer.MAX_VALUE;
   }
   private void changed(UUID a,UUID b){revisions.put(a,revision(a)+1);revisions.put(b,revision(b)+1);setDirty();}
   public String invite(UUID mentor,String mentorName,UUID student,String studentName,int expected,PracticalTrials trials,long now){return invite(mentor,mentorName,student,studentName,expected,PracticalTrials.Kind.FINISHER,trials,null,now);}
   public String invite(UUID mentor,String mentorName,UUID student,String studentName,int expected,PracticalTrials.Kind kind,PracticalTrials finisher,PracticalTrials marksman,long now){
      var trials=source(kind,finisher,marksman);
      if(!canChange(mentor,expected,student)||mentor.equals(student)||now<0||!plain(mentorName)||!plain(studentName))return "Mentorship state changed. REFRESH before inviting.";
      if(!eligible(trials,mentor))return "Mentors must complete the selected practical trial. Unsupported source data cannot establish eligibility.";
      var source=trials.view(student);if(source.phase()==PracticalTrials.Phase.UNAVAILABLE||source.phase()==PracticalTrials.Phase.COMPLETE)return "This trial lesson needs a student with matching practical proof still to earn.";
      if(lessons.values().stream().anyMatch(l->l.student.equals(student)&&l.kind==kind))return "That student already has a pending, active or completed lesson for this trial.";
      if(lessons.values().stream().filter(l->l.mentor.equals(mentor)).count()>=MAX_MENTEES)return "Four mentor lesson records are already retained. Existing lessons are unchanged.";
      int newOwners=(revisions.containsKey(mentor)?0:1)+(revisions.containsKey(student)?0:1);
      if(lessons.size()>=MAX_LESSONS||revisions.size()+newOwners>MAX_PLAYERS)return "Mentorship capacity is full. Existing records were retained.";
      UUID id=UUID.randomUUID();lessons.put(id,new Lesson(id,mentor,student,mentorName,studentName,now,-1,-1,-1,List.of(),null,kind));changed(mentor,student);
      return "Invitation saved. The student must open Mentorship and ACCEPT nearby within five game minutes.";
   }
   public String accept(UUID actor,UUID id,int expected,PracticalTrials trials,long now){return accept(actor,id,expected,trials,null,now);}
   public String accept(UUID actor,UUID id,int expected,PracticalTrials finisher,PracticalTrials marksman,long now){
      var lesson=find(actor,id);var trials=lesson==null?null:source(lesson.kind,finisher,marksman);if(lesson==null||!canChange(actor,expected,lesson.mentor)||!lesson.student.equals(actor)||lesson.phase()!=Phase.INVITED)return "Only the invited student can accept the current invitation. REFRESH.";
      if(now<lesson.invitedAt||now-lesson.invitedAt>INVITE_TICKS)return "Invitation expired or time moved backward. LEAVE this invitation before requesting another.";
      if(!eligible(trials,lesson.mentor)||trials.readOnly())return "The mentor's current practical eligibility cannot be verified.";
      var source=trials.view(actor);if(source.phase()==PracticalTrials.Phase.COMPLETE||source.phase()==PracticalTrials.Phase.UNAVAILABLE)return "This lesson requires student practical evidence still to earn.";
      var baseline=source.proofs().stream().map(PracticalTrials.Proof::victim).toList();
      lessons.put(id,new Lesson(id,lesson.mentor,lesson.student,lesson.mentorName,lesson.studentName,lesson.invitedAt,now,-1,source.phase()==PracticalTrials.Phase.NOT_STARTED?-1:source.acceptedAt(),baseline,null,lesson.kind));changed(actor,lesson.mentor);
      return "Lesson accepted for "+lesson.kind.title+". Enroll in that trial if needed, earn new proof after this tick, then ask the nearby mentor to REVIEW.";
   }
   public String review(UUID actor,UUID id,int expected,PracticalTrials trials,long now){return review(actor,id,expected,trials,null,now);}
   public String review(UUID actor,UUID id,int expected,PracticalTrials finisher,PracticalTrials marksman,long now){
      var lesson=find(actor,id);var trials=lesson==null?null:source(lesson.kind,finisher,marksman);if(lesson==null||!canChange(actor,expected,lesson.student)||!lesson.mentor.equals(actor)||lesson.phase()!=Phase.ACTIVE)return "Only this lesson's mentor can review current active evidence. REFRESH.";
      if(now<lesson.acceptedAt||!eligible(trials,actor)||trials.readOnly())return "Current mentor eligibility or lesson time cannot be verified.";
      var source=trials.view(lesson.student);if(source.phase()==PracticalTrials.Phase.UNAVAILABLE)return "Student practical evidence is unavailable. Nothing changed.";
      if(lesson.sourceAcceptedAt>=0&&(source.phase()==PracticalTrials.Phase.NOT_STARTED||source.acceptedAt()!=lesson.sourceAcceptedAt)
         ||lesson.sourceAcceptedAt<0&&source.phase()!=PracticalTrials.Phase.NOT_STARTED&&source.acceptedAt()<lesson.acceptedAt
         ||!source.proofs().stream().map(PracticalTrials.Proof::victim).toList().containsAll(lesson.baseline))return "Student source enrollment or retained evidence changed. No lesson completion is confirmed.";
      var proof=source.proofs().stream().filter(p->p.tick()>lesson.acceptedAt&&p.tick()<=now&&!lesson.baseline.contains(p.victim())).findFirst().orElse(null);
      if(proof==null)return "No new student practical proof after lesson acceptance is available. Existing or same-tick outcomes do not count.";
      lessons.put(id,new Lesson(id,lesson.mentor,lesson.student,lesson.mentorName,lesson.studentName,lesson.invitedAt,lesson.acceptedAt,now,lesson.sourceAcceptedAt,lesson.baseline,proof,lesson.kind));changed(actor,lesson.student);
      return "Lesson citation completed. Each participant may now Shift-CLAIM their one-time role/type reward. Native progression is unchanged.";
   }
   public String leave(UUID actor,UUID id,int expected){
      var lesson=find(actor,id);if(lesson==null||!canChange(actor,expected,lesson.mentor.equals(actor)?lesson.student:lesson.mentor))return "Mentorship selection changed. REFRESH.";
      if(lesson.phase()==Phase.COMPLETE)return "Completed lesson evidence is retained; it cannot be reset or completed again.";
      lessons.remove(id);changed(lesson.mentor,lesson.student);return "Unfinished invitation or lesson removed by a participant. No reward was granted.";
   }
   private static CompoundTag proofTag(PracticalTrials.Proof proof){var tag=new CompoundTag();tag.putUUID("Victim",proof.victim());tag.putString("Creature",proof.creature().toString());tag.putString("Spell",proof.spell().toString());tag.putLong("Tick",proof.tick());return tag;}
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();root.putInt("Version",VERSION);ListTag owners=new ListTag();
      revisions.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e->{var row=new CompoundTag();row.putUUID("Player",e.getKey());row.putInt("Revision",e.getValue());owners.add(row);});root.put("Players",owners);
      ListTag records=new ListTag();lessons.values().stream().sorted(Comparator.comparing(l->l.id.toString())).forEach(l->{
         var row=new CompoundTag();row.putUUID("Id",l.id);row.putUUID("Mentor",l.mentor);row.putUUID("Student",l.student);row.putString("MentorName",l.mentorName);row.putString("StudentName",l.studentName);row.putString("Kind",l.kind.name());
         row.putLong("InvitedAt",l.invitedAt);row.putLong("AcceptedAt",l.acceptedAt);row.putLong("CompletedAt",l.completedAt);row.putLong("SourceAcceptedAt",l.sourceAcceptedAt);ListTag baseline=new ListTag();l.baseline.forEach(v->baseline.add(NbtUtils.createUUID(v)));row.put("Baseline",baseline);
         if(l.proof!=null)row.put("Proof",proofTag(l.proof));records.add(row);
      });root.put("Lessons",records);
      ListTag receipts=new ListTag();rewards.entrySet().stream().sorted(Comparator.comparing(e->e.getKey().player.toString()+e.getKey().kind.name()+e.getKey().mentor)).forEach(e->{var row=new CompoundTag();row.putUUID("Player",e.getKey().player);row.putString("Kind",e.getKey().kind.name());row.putBoolean("Mentor",e.getKey().mentor);row.putUUID("Lesson",e.getValue());receipts.add(row);});root.put("Rewards",receipts);return root;
   }
   private static boolean list(CompoundTag root,String key,int type){return root.get(key) instanceof ListTag list&&(list.isEmpty()||list.getElementType()==type);}
   private static void shape(CompoundTag root,Set<String> keys){if(!root.getAllKeys().equals(keys))throw new IllegalArgumentException("Mentorship schema");}
   private static ResourceLocation id(String raw){var id=ResourceLocation.tryParse(raw);if(id==null||!raw.equals(id.toString()))throw new IllegalArgumentException("Mentorship proof ID");return id;}
   public static Mentorship load(CompoundTag root){
      var data=new Mentorship();try{
         shape(root,root.getInt("Version")>=3?Set.of("Version","Players","Lessons","Rewards"):Set.of("Version","Players","Lessons"));if(!root.contains("Version",Tag.TAG_INT)||(root.getInt("Version")<1||root.getInt("Version")>VERSION)||!list(root,"Players",Tag.TAG_COMPOUND)||!list(root,"Lessons",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Mentorship root");
         var owners=root.getList("Players",Tag.TAG_COMPOUND);var records=root.getList("Lessons",Tag.TAG_COMPOUND);if(owners.size()>MAX_PLAYERS||records.size()>MAX_LESSONS)throw new IllegalArgumentException("Mentorship bounds");
         for(Tag raw:owners){var row=(CompoundTag)raw;shape(row,Set.of("Player","Revision"));if(!row.hasUUID("Player")||!row.contains("Revision",Tag.TAG_INT)||!identity(row.getUUID("Player"))||row.getInt("Revision")<1||data.revisions.putIfAbsent(row.getUUID("Player"),row.getInt("Revision"))!=null)throw new IllegalArgumentException("Mentorship owner");}
         Map<UUID,Integer> minimum=new HashMap<>(),mentors=new HashMap<>();Set<String> students=new HashSet<>();
         for(Tag raw:records){var row=(CompoundTag)raw;Set<String> keys=new HashSet<>(Set.of("Id","Mentor","Student","MentorName","StudentName","InvitedAt","AcceptedAt","CompletedAt","SourceAcceptedAt","Baseline"));if(root.getInt("Version")>=2)keys.add("Kind");if(row.contains("Proof"))keys.add("Proof");shape(row,keys);
            if(root.getInt("Version")>=2&&!row.contains("Kind",Tag.TAG_STRING))throw new IllegalArgumentException("Mentorship trial kind type");
            var kind=root.getInt("Version")==1?PracticalTrials.Kind.FINISHER:PracticalTrials.Kind.valueOf(row.getString("Kind"));
            if(!row.hasUUID("Id")||!row.hasUUID("Mentor")||!row.hasUUID("Student")||!row.contains("MentorName",Tag.TAG_STRING)||!row.contains("StudentName",Tag.TAG_STRING)||!row.contains("InvitedAt",Tag.TAG_LONG)||!row.contains("AcceptedAt",Tag.TAG_LONG)||!row.contains("CompletedAt",Tag.TAG_LONG)||!row.contains("SourceAcceptedAt",Tag.TAG_LONG)||!list(row,"Baseline",Tag.TAG_INT_ARRAY))throw new IllegalArgumentException("Mentorship lesson fields");
            var baselineTags=row.getList("Baseline",Tag.TAG_INT_ARRAY);if(baselineTags.size()>2)throw new IllegalArgumentException("Mentorship baseline bound");List<UUID> baseline=new ArrayList<>();for(Tag value:baselineTags)baseline.add(NbtUtils.loadUUID(value));
            PracticalTrials.Proof proof=null;if(row.contains("Proof")){if(!row.contains("Proof",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Mentorship proof type");var p=row.getCompound("Proof");shape(p,Set.of("Victim","Creature","Spell","Tick"));if(!p.hasUUID("Victim")||!p.contains("Creature",Tag.TAG_STRING)||!p.contains("Spell",Tag.TAG_STRING)||!p.contains("Tick",Tag.TAG_LONG))throw new IllegalArgumentException("Mentorship proof fields");proof=new PracticalTrials.Proof(p.getUUID("Victim"),id(p.getString("Creature")),id(p.getString("Spell")),p.getLong("Tick"));}
            var lesson=new Lesson(row.getUUID("Id"),row.getUUID("Mentor"),row.getUUID("Student"),row.getString("MentorName"),row.getString("StudentName"),row.getLong("InvitedAt"),row.getLong("AcceptedAt"),row.getLong("CompletedAt"),row.getLong("SourceAcceptedAt"),baseline,proof,kind);
            if(data.lessons.putIfAbsent(lesson.id,lesson)!=null||!students.add(lesson.student.toString()+":"+lesson.kind.name())||mentors.merge(lesson.mentor,1,Integer::sum)>MAX_MENTEES)throw new IllegalArgumentException("Duplicate mentorship membership");
            int changes=lesson.phase().ordinal()+1;minimum.merge(lesson.mentor,changes,Integer::sum);minimum.merge(lesson.student,changes,Integer::sum);
         }
         if(root.getInt("Version")>=3){
            if(!list(root,"Rewards",Tag.TAG_COMPOUND)||root.getList("Rewards",Tag.TAG_COMPOUND).size()>MAX_PLAYERS*PracticalTrials.Kind.values().length*2)throw new IllegalArgumentException("Mentorship reward bound");
            for(Tag raw:root.getList("Rewards",Tag.TAG_COMPOUND)){var row=(CompoundTag)raw;shape(row,Set.of("Player","Kind","Mentor","Lesson"));
               if(!row.hasUUID("Player")||!row.hasUUID("Lesson")||!row.contains("Kind",Tag.TAG_STRING)||!row.contains("Mentor",Tag.TAG_BYTE)||row.getByte("Mentor")<0||row.getByte("Mentor")>1)throw new IllegalArgumentException("Mentorship receipt fields");
               UUID actor=row.getUUID("Player");var lesson=data.find(actor,row.getUUID("Lesson"));var key=new RewardKey(actor,PracticalTrials.Kind.valueOf(row.getString("Kind")),row.getBoolean("Mentor"));
               if(lesson==null||lesson.phase()!=Phase.COMPLETE||!key.equals(rewardKey(actor,lesson))||data.rewards.putIfAbsent(key,lesson.id)!=null)throw new IllegalArgumentException("Unproven or duplicate mentorship reward");
               minimum.merge(lesson.mentor,1,Integer::sum);minimum.merge(lesson.student,1,Integer::sum);
            }
         }
         for(var e:minimum.entrySet())if(data.revisions.getOrDefault(e.getKey(),0)<e.getValue())throw new IllegalArgumentException("Mentorship revision predates evidence");
      }catch(RuntimeException invalid){data.revisions.clear();data.lessons.clear();data.rewards.clear();data.preserved=root.copy();}return data;
   }
}
