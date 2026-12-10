package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Explicit two-player consent and only individually owned, newly accepted completion citations. */
public final class CooperativeContracts extends SavedData{
   public static final UUID NONE=new UUID(0,0);
   public static final int VERSION=1,MAX_TEAMS=1024,MAX_CREATED=8,MAX_JOINED=8,MAX_ROWS=16;
   public static final long INVITE_TICKS=2400;
   public static final String STORAGE_NAME="arcane_horizons_cooperative_contracts";
   public enum Phase{INVITED,ACTIVE,COMPLETE,DECLINED,CANCELED}
   public enum Action{ACCEPT,DECLINE,REVIEW,CANCEL,DISMISS}
   public record Proof(UUID actor,String contract,String title,long acceptedAt,long completedAt,long citedAt){
      public Proof{
         if(!owner(actor)||!reference(contract)||!plain(title,64)||acceptedAt<0||completedAt<acceptedAt||citedAt<completedAt)throw new IllegalArgumentException("Invalid cooperative proof");
      }
   }
   public record Team(UUID id,UUID leader,String leaderName,UUID partner,String partnerName,int revision,long createdAt,long startedAt,long updatedAt,Phase phase,List<Proof> proofs){
      public Team{
         Objects.requireNonNull(phase);proofs=List.copyOf(proofs);
         if(!owner(id)||!owner(leader)||!owner(partner)||leader.equals(partner)||!plain(leaderName,32)||!plain(partnerName,32)||createdAt<0||updatedAt<createdAt||startedAt< -1||startedAt>=0&&(startedAt<createdAt||updatedAt<startedAt)
            ||revision<1||proofs.size()>2||proofs.stream().map(Proof::actor).distinct().count()!=proofs.size()||proofs.stream().map(Proof::contract).distinct().count()!=proofs.size()
            ||proofs.stream().anyMatch(p->!p.actor.equals(leader)&&!p.actor.equals(partner)||p.acceptedAt<=startedAt||p.citedAt>updatedAt)
            ||(startedAt<0&&(!proofs.isEmpty()||phase==Phase.ACTIVE||phase==Phase.COMPLETE))||(startedAt>=0&&(phase==Phase.INVITED||phase==Phase.DECLINED))
            ||(phase==Phase.COMPLETE)!=(proofs.size()==2)||revision!=1+proofs.size()+(startedAt>=0?1:0)+(phase==Phase.DECLINED||phase==Phase.CANCELED?1:0)
            ||phase==Phase.INVITED&&updatedAt!=createdAt)throw new IllegalArgumentException("Invalid cooperative team");
         long previous=startedAt;for(var proof:proofs){if(proof.citedAt<previous)throw new IllegalArgumentException("Cooperative evidence chronology");previous=proof.citedAt;}
         if((phase==Phase.ACTIVE||phase==Phase.COMPLETE)&&updatedAt!=previous)throw new IllegalArgumentException("Cooperative update chronology");
      }
      public boolean participant(UUID actor){return leader.equals(actor)||partner.equals(actor);}
   }
   public record Result(boolean changed,UUID team,String message){}
   private record Contribution(UUID actor,String contract,long acceptedAt){}
   private final Map<UUID,Team> teams=new LinkedHashMap<>();private CompoundTag preserved;
   public CooperativeContracts(){}
   public static CooperativeContracts get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(CooperativeContracts::load,CooperativeContracts::new,STORAGE_NAME);}
   private static boolean owner(UUID value){return value!=null&&!value.equals(NONE);}
   private static boolean plain(String value,int maximum){return value!=null&&!value.isBlank()&&value.length()<=maximum&&value.equals(ResearchLeads.clean(value,maximum));}
   private static boolean reference(String value){return value!=null&&!value.isBlank()&&value.length()<=128&&net.minecraft.resources.ResourceLocation.tryParse(value)!=null;}
   public boolean readOnly(){return preserved!=null;}
   public static boolean expired(Team team,long now){return team.phase==Phase.INVITED&&now>=team.createdAt&&now-team.createdAt>INVITE_TICKS;}
   public List<Team> rows(UUID actor){
      if(readOnly()||!owner(actor))return List.of();
      return teams.values().stream().filter(t->t.participant(actor)).sorted(Comparator.comparingLong(Team::updatedAt).reversed().thenComparing(t->t.id.toString())).limit(MAX_ROWS).toList();
   }
   private boolean busy(UUID actor,long now){return teams.values().stream().anyMatch(t->t.participant(actor)&&(t.phase==Phase.ACTIVE||t.phase==Phase.INVITED&&!expired(t,now)));}
   private long joined(UUID actor){return teams.values().stream().filter(t->t.participant(actor)&&t.startedAt>=0).count();}
   private static Result reject(String message){return new Result(false,NONE,message);}
   /** Caller verifies both named players online, living and carrying an actual book before inviting. */
   public Result invite(UUID leader,String leaderName,UUID partner,String partnerName,long now){
      if(readOnly())return reject("Cooperative records are unsupported and preserved read-only.");
      if(!owner(leader)||!owner(partner)||leader.equals(partner)||!plain(leaderName,32)||!plain(partnerName,32)||now<0)return reject("Choose another online player with a Master Grimoire.");
      if(teams.values().stream().anyMatch(t->(t.participant(leader)||t.participant(partner))&&t.updatedAt>now))return reject("Cooperative record time moved backward. Existing history was retained.");
      if(teams.size()>=MAX_TEAMS||teams.values().stream().filter(t->t.leader.equals(leader)).count()>=MAX_CREATED||joined(leader)>=MAX_JOINED||joined(partner)>=MAX_JOINED
         ||teams.values().stream().filter(t->t.participant(leader)).count()>=MAX_ROWS||teams.values().stream().filter(t->t.participant(partner)).count()>=MAX_ROWS)return reject("Cooperative history capacity reached. Existing records are retained.");
      if(busy(leader,now)||busy(partner,now))return reject("One player already has an active partnership or unexpired invitation.");
      UUID id=UUID.randomUUID();teams.put(id,new Team(id,leader,leaderName,partner,partnerName,1,now,-1,now,Phase.INVITED,List.of()));setDirty();return new Result(true,id,"Invitation saved. The other player must open Cooperative Research and ACCEPT within two game minutes.");
   }
   public Result change(UUID actor,UUID teamId,int expectedRevision,Action action,ResearchContracts contracts,Map<String,ResearchContracts.Definition> catalog,long now){
      if(readOnly())return reject("Cooperative records are unsupported and preserved read-only.");
      Team team=teams.get(teamId);
      if(!owner(actor)||team==null||!team.participant(actor)||action==null||now<team.updatedAt||team.revision!=expectedRevision||team.revision==Integer.MAX_VALUE)return reject("Partnership changed or unavailable. REFRESH before editing.");
      if(teams.values().stream().anyMatch(other->(other.participant(team.leader)||other.participant(team.partner))&&other.updatedAt>now))return reject("Participant history is newer than the current time. Existing partnerships were retained.");
      if(action==Action.DISMISS){
         if(team.startedAt>=0||!team.proofs.isEmpty()||!(team.phase==Phase.DECLINED||team.phase==Phase.CANCELED||expired(team,now)))return reject("A participant may dismiss only an unaccepted closed or expired invitation. Accepted research is retained.");
         teams.remove(teamId);setDirty();return new Result(true,teamId,"Unaccepted invitation dismissed. No research evidence was removed and invitation capacity is available again.");
      }
      Phase phase=team.phase;long start=team.startedAt;List<Proof> proofs=team.proofs;
      if(action==Action.ACCEPT){
         if(!team.partner.equals(actor)||phase!=Phase.INVITED||expired(team,now))return reject("Only the invited player may accept a current invitation.");
         if(teams.values().stream().anyMatch(other->!other.id.equals(teamId)&&(other.participant(team.leader)||other.participant(team.partner))&&(other.phase==Phase.ACTIVE||other.phase==Phase.INVITED&&!expired(other,now))))return reject("A participant already has another active partnership or invitation. Existing consent was retained.");
         if(joined(team.leader)>=MAX_JOINED||joined(team.partner)>=MAX_JOINED)return reject("Cooperative participation capacity reached. Nothing changed.");
         phase=Phase.ACTIVE;start=now;
      }else if(action==Action.DECLINE){
         if(!team.partner.equals(actor)||phase!=Phase.INVITED)return reject("Only the invited player may decline this invitation.");phase=Phase.DECLINED;
      }else if(action==Action.CANCEL){
         if(phase!=Phase.ACTIVE&&!(phase==Phase.INVITED&&team.leader.equals(actor)))return reject("This partnership cannot be canceled by this player.");phase=Phase.CANCELED;
      }else{
         if(phase!=Phase.ACTIVE)return reject("Join an active partnership before citing evidence.");
         if(proofs.stream().anyMatch(p->p.actor.equals(actor)))return reject("Your contribution is already recorded; your partner must cite a different contract.");
         if(contracts==null||contracts.readOnly())return reject("Your source research is unavailable. No contribution was recorded.");
         final long joinedAt=start;
         var source=contracts.rows(actor,catalog).stream().filter(row->row.active()&&row.available()&&row.progress()==row.definition().target()
            &&row.evidence().acceptedAt()>joinedAt&&row.evidence().tick()>=row.evidence().acceptedAt()&&row.evidence().tick()<=now
            &&team.proofs.stream().noneMatch(old->old.contract.equals(row.id()))).sorted(Comparator.comparingLong((ResearchContracts.Row row)->row.evidence().acceptedAt()).thenComparing(ResearchContracts.Row::id)).findFirst();
         if(source.isEmpty())return reject("Complete a different current contract accepted after joining. Existing or same-tick enrollment does not count.");
         var row=source.get();proofs=new ArrayList<>(proofs);proofs.add(new Proof(actor,row.id(),ResearchLeads.clean(row.definition().title(),64),row.evidence().acceptedAt(),row.evidence().tick(),now));proofs=List.copyOf(proofs);
         if(proofs.size()==2)phase=Phase.COMPLETE;
      }
      Team changed=new Team(team.id,team.leader,team.leaderName,team.partner,team.partnerName,team.revision+1,team.createdAt,start,now,phase,proofs);
      teams.put(teamId,changed);setDirty();return new Result(true,teamId,phase==Phase.COMPLETE?"Joint research completed with both individual contributions. No rewards or native progression were granted.":action==Action.REVIEW?"Your current completed research was cited. Your partner's private research was not scanned.":action==Action.ACCEPT?"Partnership accepted. Each player must now accept and complete a different fresh research contract.":"Partnership closed; existing contributions remain historical records.");
   }
   public static CompoundTag teamTag(Team team){
      var tag=new CompoundTag();tag.putUUID("Id",team.id);tag.putUUID("Leader",team.leader);tag.putString("LeaderName",team.leaderName);tag.putUUID("Partner",team.partner);tag.putString("PartnerName",team.partnerName);tag.putInt("Revision",team.revision);tag.putLong("CreatedAt",team.createdAt);tag.putLong("StartedAt",team.startedAt);tag.putLong("UpdatedAt",team.updatedAt);tag.putString("Phase",team.phase.name());var proofs=new ListTag();
      for(var proof:team.proofs){var row=new CompoundTag();row.putUUID("Actor",proof.actor);row.putString("Contract",proof.contract);row.putString("Title",proof.title);row.putLong("AcceptedAt",proof.acceptedAt);row.putLong("CompletedAt",proof.completedAt);row.putLong("CitedAt",proof.citedAt);proofs.add(row);}tag.put("Proofs",proofs);return tag;
   }
   private static void shape(CompoundTag tag,Set<String> fields){if(!tag.getAllKeys().equals(fields))throw new IllegalArgumentException("Unsupported cooperative fields");}
   private static boolean list(CompoundTag tag,String key,int kind){return tag.get(key) instanceof ListTag list&&(list.isEmpty()||list.getElementType()==kind);}
   public static Team readTeam(CompoundTag tag){
      shape(tag,Set.of("Id","Leader","LeaderName","Partner","PartnerName","Revision","CreatedAt","StartedAt","UpdatedAt","Phase","Proofs"));
      if(!tag.hasUUID("Id")||!tag.hasUUID("Leader")||!tag.hasUUID("Partner")||!tag.contains("LeaderName",8)||!tag.contains("PartnerName",8)||!tag.contains("Revision",3)||!tag.contains("CreatedAt",4)||!tag.contains("StartedAt",4)||!tag.contains("UpdatedAt",4)||!tag.contains("Phase",8)||!list(tag,"Proofs",10))throw new IllegalArgumentException("Cooperative team types");
      var proofs=new ArrayList<Proof>();var rows=tag.getList("Proofs",10);if(rows.size()>2)throw new IllegalArgumentException("Contribution bound");
      for(Tag value:rows){var row=(CompoundTag)value;shape(row,Set.of("Actor","Contract","Title","AcceptedAt","CompletedAt","CitedAt"));if(!row.hasUUID("Actor")||!row.contains("Contract",8)||!row.contains("Title",8)||!row.contains("AcceptedAt",4)||!row.contains("CompletedAt",4)||!row.contains("CitedAt",4))throw new IllegalArgumentException("Cooperative proof types");proofs.add(new Proof(row.getUUID("Actor"),row.getString("Contract"),row.getString("Title"),row.getLong("AcceptedAt"),row.getLong("CompletedAt"),row.getLong("CitedAt")));}
      return new Team(tag.getUUID("Id"),tag.getUUID("Leader"),tag.getString("LeaderName"),tag.getUUID("Partner"),tag.getString("PartnerName"),tag.getInt("Revision"),tag.getLong("CreatedAt"),tag.getLong("StartedAt"),tag.getLong("UpdatedAt"),Phase.valueOf(tag.getString("Phase")),proofs);
   }
   @Override public CompoundTag save(CompoundTag root){if(readOnly())return preserved.copy();root.putInt("Version",VERSION);var list=new ListTag();teams.values().stream().sorted(Comparator.comparing(t->t.id.toString())).forEach(t->list.add(teamTag(t)));root.put("Teams",list);return root;}
   public static CooperativeContracts load(CompoundTag root){
      var data=new CooperativeContracts();try{
         shape(root,Set.of("Version","Teams"));if(!root.contains("Version",3)||root.getInt("Version")!=VERSION||!list(root,"Teams",10))throw new IllegalArgumentException("Cooperative root schema");var rows=root.getList("Teams",10);if(rows.size()>MAX_TEAMS)throw new IllegalArgumentException("Team capacity");
         for(Tag raw:rows){Team team=readTeam((CompoundTag)raw);if(data.teams.putIfAbsent(team.id,team)!=null)throw new IllegalArgumentException("Duplicate team");}
         Set<Contribution> contributions=new HashSet<>();for(var team:data.teams.values())for(var proof:team.proofs)if(!contributions.add(new Contribution(proof.actor,proof.contract,proof.acceptedAt)))throw new IllegalArgumentException("Repeated contribution history");
         Set<UUID> actors=new HashSet<>();for(var team:data.teams.values()){actors.add(team.leader);actors.add(team.partner);}
         long latest=data.teams.values().stream().mapToLong(Team::updatedAt).max().orElse(0);
         for(var actor:actors)if(data.teams.values().stream().filter(t->t.participant(actor)).count()>MAX_ROWS||data.teams.values().stream().filter(t->t.leader.equals(actor)).count()>MAX_CREATED||data.joined(actor)>MAX_JOINED
            ||data.teams.values().stream().filter(t->t.participant(actor)&&(t.phase==Phase.ACTIVE||t.phase==Phase.INVITED&&!expired(t,latest))).count()>1)throw new IllegalArgumentException("Actor history bound");
      }catch(RuntimeException invalid){data.teams.clear();data.preserved=root.copy();}return data;
   }
}
