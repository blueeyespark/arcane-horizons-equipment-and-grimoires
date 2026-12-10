package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Frozen player-owned specimen observations, never inferred species-wide weaknesses or rewards. */
public final class ObservedBestiary extends SavedData {
   public static final int VERSION=2,MAX_PLAYERS=2048,MAX_TYPES=64,MAX_SAMPLES=8;
   public static final String STORAGE_NAME="arcane_horizons_observed_bestiary";
   private static final UUID ZERO=new UUID(0,0);
   public enum MobKind { UNDEFINED,UNDEAD,ARTHROPOD,ILLAGER,WATER,OTHER }
   public record Specimen(UUID entityId,long observedAt,boolean fireImmune,MobKind mobKind,float maxHealth,int armor,NativeDefenseReadings.Snapshot defenses){
      public Specimen(UUID entityId,long observedAt,boolean fireImmune,MobKind mobKind,float maxHealth,int armor){this(entityId,observedAt,fireImmune,mobKind,maxHealth,armor,NativeDefenseReadings.UNKNOWN);}
      public Specimen {
         Objects.requireNonNull(entityId);Objects.requireNonNull(mobKind);Objects.requireNonNull(defenses);
         if(entityId.equals(ZERO)||observedAt<0||!Float.isFinite(maxHealth)||maxHealth<=0||armor<0)
            throw new IllegalArgumentException("Invalid observed specimen");
      }
   }
   public record Entry(ResourceLocation entityType,List<Specimen> specimens){
      public Entry {
         if(!typeId(entityType))throw new IllegalArgumentException("Invalid observed entity type");
         specimens=List.copyOf(specimens);
         if(specimens.isEmpty()||specimens.size()>MAX_SAMPLES||specimens.stream().map(Specimen::entityId).distinct().count()!=specimens.size())
            throw new IllegalArgumentException("Invalid observed specimen list");
      }
   }
   public record Result(boolean success,boolean changed,String message){}
   private static final class Owner {
      int revision;
      final Map<ResourceLocation,List<Specimen>> types=new TreeMap<>();
   }
   private final Map<UUID,Owner> players=new HashMap<>();
   private CompoundTag preserved;
   public ObservedBestiary(){}
   public static ObservedBestiary get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(ObservedBestiary::load,ObservedBestiary::new,STORAGE_NAME);}
   public boolean readOnly(){return preserved!=null;}
   private static boolean ownerId(UUID owner){return owner!=null&&!owner.equals(ZERO);}
   private static boolean typeId(ResourceLocation type){return type!=null&&!type.getPath().isEmpty()&&type.toString().length()<=192;}
   public int revision(UUID owner){Owner state=players.get(owner);return readOnly()||state==null?0:state.revision;}
   public List<Entry> rows(UUID owner){
      Owner state=players.get(owner);return readOnly()||state==null?List.of():state.types.entrySet().stream().map(pair->new Entry(pair.getKey(),pair.getValue())).toList();
   }
   private static Result reject(String message){return new Result(false,false,message);}
   /** The caller has verified the actor, line of sight and live native specimen; no client evidence belongs here. */
   public Result study(UUID owner,ResourceLocation type,Specimen specimen){
      if(readOnly())return reject("Bestiary data is unsupported or malformed and preserved read-only. No specimen was saved.");
      if(!ownerId(owner)||!typeId(type)||specimen==null)return reject("A valid player and observed specimen are required.");
      Owner state=players.get(owner);List<Specimen> samples=state==null?null:state.types.get(type);
      if(samples!=null&&samples.stream().anyMatch(old->old.entityId().equals(specimen.entityId())))
         return new Result(true,false,"This specimen is already recorded. Its original observation was retained.");
      if(state==null&&players.size()>=MAX_PLAYERS)return reject("The world's bestiary owner capacity is full. Existing observations were retained.");
      if(state!=null&&state.revision==Integer.MAX_VALUE)return reject("Your bestiary revision cannot accept another study.");
      if(samples==null&&state!=null&&state.types.size()>=MAX_TYPES)return reject("Your bestiary already retains 64 creature types. Remove an entry before studying another type.");
      if(samples!=null&&samples.size()>=MAX_SAMPLES)return reject("Eight specimens of this type are already recorded. Their original observations were retained.");
      // All preflight checks precede owner creation, revisions or sample allocation.
      if(state==null){state=new Owner();players.put(owner,state);}
      if(samples==null){samples=new ArrayList<>();state.types.put(type,samples);}
      samples.add(specimen);state.revision++;setDirty();
      return new Result(true,true,"Specimen studied. Traits describe this observed creature, not every member of its type.");
   }
   /** Explicitly forget one owned type while retaining the owner's revision against stale requests. */
   public Result remove(UUID owner,int expectedRevision,ResourceLocation type){
      if(readOnly())return reject("Bestiary data is preserved read-only. No observations were removed.");
      Owner state=players.get(owner);
      if(!ownerId(owner)||!typeId(type)||state==null||expectedRevision<0||state.revision!=expectedRevision||state.revision==Integer.MAX_VALUE)
         return reject("Your bestiary changed. Refresh before removing an entry.");
      if(!state.types.containsKey(type))return reject("Choose one of your recorded creature types.");
      state.types.remove(type);state.revision++;setDirty();return new Result(true,true,"Your recorded entry was removed. Other bestiary observations were retained.");
   }
   private static CompoundTag specimenTag(Specimen specimen){
      CompoundTag row=new CompoundTag();row.putUUID("Entity",specimen.entityId());row.putLong("ObservedAt",specimen.observedAt());
      row.putBoolean("FireImmune",specimen.fireImmune());row.putString("MobKind",specimen.mobKind().name());row.putFloat("MaxHealth",specimen.maxHealth());row.putInt("Armor",specimen.armor());row.put("Defenses",NativeDefenseReadings.save(specimen.defenses()));return row;
   }
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();root.putInt("Version",VERSION);ListTag owners=new ListTag();
      players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(pair->{
         CompoundTag owner=new CompoundTag();owner.putUUID("Player",pair.getKey());owner.putInt("Revision",pair.getValue().revision);ListTag types=new ListTag();
         pair.getValue().types.forEach((id,samples)->{CompoundTag type=new CompoundTag();type.putString("Id",id.toString());ListTag rows=new ListTag();samples.forEach(sample->rows.add(specimenTag(sample)));type.put("Samples",rows);types.add(type);});
         owner.put("Types",types);owners.add(owner);
      });root.put("Players",owners);return root;
   }
   private static boolean list(CompoundTag root,String key,int type){return root.get(key) instanceof ListTag list&&(list.isEmpty()||list.getElementType()==type);}
   private static boolean bool(CompoundTag row,String key){return row.contains(key,Tag.TAG_BYTE)&&(row.getByte(key)==0||row.getByte(key)==1);}
   public static ObservedBestiary load(CompoundTag root){
      ObservedBestiary data=new ObservedBestiary();
      try{
         if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")<1||root.getInt("Version")>VERSION||!list(root,"Players",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Bestiary root schema");
         ListTag owners=root.getList("Players",Tag.TAG_COMPOUND);if(owners.size()>MAX_PLAYERS)throw new IllegalArgumentException("Bestiary owner capacity");
         for(Tag rawOwner:owners){CompoundTag owner=(CompoundTag)rawOwner;
            if(!owner.getAllKeys().equals(Set.of("Player","Revision","Types"))||!owner.hasUUID("Player")||!owner.contains("Revision",Tag.TAG_INT)||!list(owner,"Types",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Bestiary owner schema");
            UUID player=owner.getUUID("Player");Owner state=new Owner();state.revision=owner.getInt("Revision");ListTag types=owner.getList("Types",Tag.TAG_COMPOUND);
            if(!ownerId(player)||data.players.containsKey(player)||state.revision<0||types.size()>MAX_TYPES)throw new IllegalArgumentException("Bestiary owner bounds");
            int total=0;
            for(Tag rawType:types){CompoundTag type=(CompoundTag)rawType;
               if(!type.getAllKeys().equals(Set.of("Id","Samples"))||!type.contains("Id",Tag.TAG_STRING)||!list(type,"Samples",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Bestiary type schema");
               String encoded=type.getString("Id");ResourceLocation id=ResourceLocation.tryParse(encoded);
               if(!typeId(id)||!id.toString().equals(encoded)||state.types.containsKey(id))throw new IllegalArgumentException("Bestiary type identity");
               ListTag rows=type.getList("Samples",Tag.TAG_COMPOUND);if(rows.isEmpty()||rows.size()>MAX_SAMPLES)throw new IllegalArgumentException("Bestiary specimen capacity");
               List<Specimen> samples=new ArrayList<>();Set<UUID> identities=new HashSet<>();
               for(Tag rawSample:rows){CompoundTag sample=(CompoundTag)rawSample;
                  var keys=new HashSet<>(Set.of("Entity","ObservedAt","FireImmune","MobKind","MaxHealth","Armor"));if(root.getInt("Version")>=2)keys.add("Defenses");
                  if(!sample.getAllKeys().equals(keys)||!sample.hasUUID("Entity")||!sample.contains("ObservedAt",Tag.TAG_LONG)
                        ||!bool(sample,"FireImmune")||!sample.contains("MobKind",Tag.TAG_STRING)||!sample.contains("MaxHealth",Tag.TAG_FLOAT)||!sample.contains("Armor",Tag.TAG_INT))throw new IllegalArgumentException("Bestiary specimen schema");
                  if(root.getInt("Version")>=2&&!sample.contains("Defenses",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Native defense type");
                  Specimen specimen=new Specimen(sample.getUUID("Entity"),sample.getLong("ObservedAt"),sample.getBoolean("FireImmune"),MobKind.valueOf(sample.getString("MobKind")),sample.getFloat("MaxHealth"),sample.getInt("Armor"),root.getInt("Version")==1?NativeDefenseReadings.UNKNOWN:NativeDefenseReadings.load(sample.getCompound("Defenses")));
                  if(!identities.add(specimen.entityId()))throw new IllegalArgumentException("Duplicate observed specimen");samples.add(specimen);
               }state.types.put(id,samples);total+=samples.size();
            }
            if(state.revision<total)throw new IllegalArgumentException("Bestiary revision predates its observations");data.players.put(player,state);
         }
      }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;
   }
}
