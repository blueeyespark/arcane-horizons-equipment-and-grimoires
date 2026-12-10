package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Private practical evidence, separate from native rank/mastery and ordinary cast counters. */
public final class SupportLessons extends SavedData{
   public static final int VERSION=1,MAX_PLAYERS=2048,TARGET=3;
   public static final String STORAGE_NAME="arcane_horizons_support_lessons";
   public static final UUID NONE=new UUID(0,0);
   public enum Kind{
      HEALER("Practical Healer","Restore meaningful missing health to three distinct non-hostile creature types.","Healing school","Health restored"),
      WARDEN("Oakskin Warden","Survive real attacks from three distinct hostile creature types reduced by your native Oakskin cast.","Native spell","Native hurt-stage reduction");
      public final String title,goal,sourceLabel,amountLabel;
      Kind(String title,String goal,String sourceLabel,String amountLabel){this.title=title;this.goal=goal;this.sourceLabel=sourceLabel;this.amountLabel=amountLabel;}
   }
   public enum Phase{NOT_STARTED,ACTIVE,COMPLETE,UNAVAILABLE}
   public record Proof(UUID victim,ResourceLocation creature,ResourceLocation source,long tick,double amount){
      public Proof{if(victim==null||victim.equals(NONE)||!id(creature)||!id(source)||tick<0||!Double.isFinite(amount)||amount<=0||amount>TrainingChamber.MAX_DAMAGE)throw new IllegalArgumentException("Invalid trial proof");}
   }
   public record View(int revision,Phase phase,long acceptedAt,List<Proof> proofs){
      public View{
         Objects.requireNonNull(phase);proofs=List.copyOf(proofs);
         if(revision<0||acceptedAt<0||proofs.size()>TARGET||proofs.stream().map(Proof::victim).distinct().count()!=proofs.size()
            ||proofs.stream().map(Proof::creature).distinct().count()!=proofs.size()||proofs.stream().anyMatch(p->p.tick<acceptedAt))throw new IllegalArgumentException("Invalid trial view");
         for(int i=1;i<proofs.size();i++)if(proofs.get(i).tick<proofs.get(i-1).tick)throw new IllegalArgumentException("Trial proof chronology");
         if(phase==Phase.NOT_STARTED||phase==Phase.UNAVAILABLE){if(revision!=0||acceptedAt!=0||!proofs.isEmpty())throw new IllegalArgumentException("Unconfirmed trial view");}
         else if(revision!=1+proofs.size()||(phase==Phase.COMPLETE)!=(proofs.size()==TARGET))throw new IllegalArgumentException("Inconsistent trial phase");
      }
   }
   private final Map<UUID,View> players=new HashMap<>();
   private CompoundTag preserved;
   public SupportLessons(){}
   public static SupportLessons get(ServerLevel level,Kind kind){Objects.requireNonNull(kind);return level.getServer().overworld().getDataStorage().computeIfAbsent(SupportLessons::load,SupportLessons::new,STORAGE_NAME+"_"+kind.name().toLowerCase(Locale.ROOT));}
   private static boolean owner(UUID value){return value!=null&&!value.equals(NONE);}
   private static boolean id(ResourceLocation value){return value!=null&&!value.getPath().isEmpty()&&value.toString().length()<=192;}
   public boolean readOnly(){return preserved!=null;}
   public View view(UUID player){return readOnly()?new View(0,Phase.UNAVAILABLE,0,List.of()):players.getOrDefault(player,new View(0,Phase.NOT_STARTED,0,List.of()));}
   public String accept(UUID player,int revision,long now){
      if(readOnly())return "Trial data is unsupported and preserved read-only. No enrollment was saved.";
      if(!owner(player)||now<0||revision!=view(player).revision)return "Trial state changed. REFRESH before enrolling.";
      if(players.containsKey(player))return "This practical trial is already enrolled or completed. Original evidence was retained.";
      if(players.size()>=MAX_PLAYERS)return "The world's practical-trial owner capacity is full. Existing evidence was retained.";
      players.put(player,new View(1,Phase.ACTIVE,now,List.of()));setDirty();return "Enrolled. Follow the selected trial's objective; only new server-confirmed outcomes count.";
   }
   /** Caller supplies a confirmed native support outcome; no client evidence is accepted by this API's packet. */
   public boolean recordOutcome(UUID player,Proof proof){
      if(readOnly()||!owner(player)||proof==null)return false;
      View current=players.get(player);
      if(current==null||current.phase!=Phase.ACTIVE||proof.tick<current.acceptedAt||!current.proofs.isEmpty()&&proof.tick<current.proofs.get(current.proofs.size()-1).tick
         ||current.proofs.stream().anyMatch(old->old.victim.equals(proof.victim)||old.creature.equals(proof.creature)))return false;
      List<Proof> proofs=new ArrayList<>(current.proofs);proofs.add(proof);players.put(player,new View(current.revision+1,proofs.size()==TARGET?Phase.COMPLETE:Phase.ACTIVE,current.acceptedAt,proofs));setDirty();return true;
   }
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();root.putInt("Version",VERSION);ListTag owners=new ListTag();
      players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(pair->{
         var row=new CompoundTag();row.putUUID("Player",pair.getKey());row.putInt("Revision",pair.getValue().revision);row.putLong("AcceptedAt",pair.getValue().acceptedAt);ListTag proofs=new ListTag();
         pair.getValue().proofs.forEach(proof->{var tag=new CompoundTag();tag.putUUID("Victim",proof.victim);tag.putString("Creature",proof.creature.toString());tag.putString("Source",proof.source.toString());tag.putLong("Tick",proof.tick);tag.putDouble("Amount",proof.amount);proofs.add(tag);});
         row.put("Proofs",proofs);owners.add(row);
      });root.put("Players",owners);return root;
   }
   private static boolean list(CompoundTag root,String key,int type){return root.get(key) instanceof ListTag list&&(list.isEmpty()||list.getElementType()==type);}
   private static ResourceLocation decodeId(String value){ResourceLocation id=ResourceLocation.tryParse(value);if(!id(id)||!id.toString().equals(value))throw new IllegalArgumentException("Trial ID");return id;}
   public static SupportLessons load(CompoundTag root){
      var data=new SupportLessons();
      try{
         if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=VERSION||!list(root,"Players",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Trial root schema");
         var owners=root.getList("Players",Tag.TAG_COMPOUND);if(owners.size()>MAX_PLAYERS)throw new IllegalArgumentException("Trial owner bound");
         for(Tag raw:owners){var row=(CompoundTag)raw;
            if(!row.getAllKeys().equals(Set.of("Player","Revision","AcceptedAt","Proofs"))||!row.hasUUID("Player")||!row.contains("Revision",Tag.TAG_INT)||!row.contains("AcceptedAt",Tag.TAG_LONG)||!list(row,"Proofs",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Trial owner schema");
            UUID player=row.getUUID("Player");if(!owner(player)||data.players.containsKey(player))throw new IllegalArgumentException("Trial owner identity");
            var proofs=new ArrayList<Proof>();var encoded=row.getList("Proofs",Tag.TAG_COMPOUND);if(encoded.size()>TARGET)throw new IllegalArgumentException("Trial proof bound");
            for(Tag rawProof:encoded){var proof=(CompoundTag)rawProof;
               if(!proof.getAllKeys().equals(Set.of("Victim","Creature","Source","Tick","Amount"))||!proof.hasUUID("Victim")||!proof.contains("Creature",Tag.TAG_STRING)||!proof.contains("Source",Tag.TAG_STRING)||!proof.contains("Tick",Tag.TAG_LONG)||!proof.contains("Amount",Tag.TAG_DOUBLE))throw new IllegalArgumentException("Trial proof schema");
               proofs.add(new Proof(proof.getUUID("Victim"),decodeId(proof.getString("Creature")),decodeId(proof.getString("Source")),proof.getLong("Tick"),proof.getDouble("Amount")));
            }
            data.players.put(player,new View(row.getInt("Revision"),proofs.size()==TARGET?Phase.COMPLETE:Phase.ACTIVE,row.getLong("AcceptedAt"),proofs));
         }
      }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;
   }
}
