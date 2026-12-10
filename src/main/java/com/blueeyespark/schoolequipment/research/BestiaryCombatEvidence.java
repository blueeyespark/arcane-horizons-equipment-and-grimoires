package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Private first confirmed hit per specimen/school. Separate from frozen study-time traits. */
public final class BestiaryCombatEvidence extends SavedData {
   public static final int VERSION=1,MAX_PLAYERS=2048,MAX_RECORDS=64;
   public record Evidence(UUID specimen,ResourceLocation creature,ResourceLocation school,ResourceLocation spell,long tick,float multiplier,float eventDamage,float healthLost){
      public Evidence{if(!owner(specimen)||!reference(creature)||!reference(school)||!reference(spell)||tick<0||!Float.isFinite(multiplier)||multiplier<0||!Float.isFinite(eventDamage)||eventDamage<=0||!Float.isFinite(healthLost)||healthLost<=0||healthLost>eventDamage+Math.max(.0001F,eventDamage*.0001F))throw new IllegalArgumentException("Invalid combat evidence");}
   }
   private record Key(UUID specimen,ResourceLocation school){}
   private final Map<UUID,LinkedHashMap<Key,Evidence>> players=new HashMap<>();
   private CompoundTag preserved;
   public static BestiaryCombatEvidence get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(BestiaryCombatEvidence::load,BestiaryCombatEvidence::new,"arcane_horizons_bestiary_combat");}
   public boolean readOnly(){return preserved!=null;}
   private static boolean owner(UUID id){return id!=null&&!id.equals(new UUID(0,0));}
   private static boolean reference(ResourceLocation id){return id!=null&&!id.getPath().isEmpty()&&id.toString().length()<=192;}
   public List<Evidence> rows(UUID owner){return readOnly()?List.of():List.copyOf(players.getOrDefault(owner,new LinkedHashMap<>()).values());}
   public boolean contains(UUID owner,UUID specimen,ResourceLocation school){return !readOnly()&&players.getOrDefault(owner,new LinkedHashMap<>()).containsKey(new Key(specimen,school));}
   public static boolean matchesStudy(List<ObservedBestiary.Entry> entries,Evidence evidence){return entries.stream().anyMatch(entry->entry.entityType().equals(evidence.creature)&&entry.specimens().stream().anyMatch(sample->sample.entityId().equals(evidence.specimen)&&sample.observedAt()<=evidence.tick));}
   public List<Evidence> visible(UUID owner,List<ObservedBestiary.Entry> entries){return rows(owner).stream().filter(e->matchesStudy(entries,e)).toList();}
   /** Trusted server confirmation only; client requests cannot supply any of these values. */
   public boolean record(UUID actor,Evidence evidence,List<ObservedBestiary.Entry> studied){
      if(readOnly()||!owner(actor)||evidence==null||!matchesStudy(studied,evidence)||!players.containsKey(actor)&&players.size()>=MAX_PLAYERS)return false;
      var owned=players.get(actor);var key=new Key(evidence.specimen,evidence.school);if(owned!=null&&(owned.size()>=MAX_RECORDS||owned.containsKey(key)))return false;
      players.computeIfAbsent(actor,k->new LinkedHashMap<>()).put(key,evidence);setDirty();return true;
   }
   public void forget(UUID owner,ResourceLocation type){if(readOnly())return;var rows=players.get(owner);if(rows!=null&&rows.values().removeIf(e->e.creature.equals(type)))setDirty();}
   public static CompoundTag encode(Evidence e){var tag=new CompoundTag();tag.putUUID("Specimen",e.specimen);tag.putString("Creature",e.creature.toString());tag.putString("School",e.school.toString());tag.putString("Spell",e.spell.toString());tag.putLong("Tick",e.tick);tag.putFloat("Multiplier",e.multiplier);tag.putFloat("EventDamage",e.eventDamage);tag.putFloat("HealthLost",e.healthLost);return tag;}
   private static ResourceLocation id(CompoundTag tag,String name){if(!tag.contains(name,Tag.TAG_STRING))throw new IllegalArgumentException("Combat reference type");String raw=tag.getString(name);var id=ResourceLocation.tryParse(raw);if(!reference(id)||!id.toString().equals(raw))throw new IllegalArgumentException("Combat reference");return id;}
   public static Evidence decode(CompoundTag tag){
      if(!tag.getAllKeys().equals(Set.of("Specimen","Creature","School","Spell","Tick","Multiplier","EventDamage","HealthLost"))||!tag.hasUUID("Specimen")||!tag.contains("Tick",Tag.TAG_LONG)||!tag.contains("Multiplier",Tag.TAG_FLOAT)||!tag.contains("EventDamage",Tag.TAG_FLOAT)||!tag.contains("HealthLost",Tag.TAG_FLOAT))throw new IllegalArgumentException("Combat evidence schema");
      return new Evidence(tag.getUUID("Specimen"),id(tag,"Creature"),id(tag,"School"),id(tag,"Spell"),tag.getLong("Tick"),tag.getFloat("Multiplier"),tag.getFloat("EventDamage"),tag.getFloat("HealthLost"));
   }
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();root.putInt("Version",VERSION);var owners=new ListTag();players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry->{var owner=new CompoundTag();owner.putUUID("Player",entry.getKey());var rows=new ListTag();entry.getValue().values().forEach(e->rows.add(encode(e)));owner.put("Evidence",rows);owners.add(owner);});root.put("Players",owners);return root;
   }
   private static ListTag list(CompoundTag tag,String name,int max){if(!(tag.get(name) instanceof ListTag rows)||rows.size()>max||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Combat list bound/type");return rows;}
   public static BestiaryCombatEvidence load(CompoundTag root){
      var data=new BestiaryCombatEvidence();try{if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=VERSION)throw new IllegalArgumentException("Combat storage version");
         for(Tag raw:list(root,"Players",MAX_PLAYERS)){var owner=(CompoundTag)raw;if(!owner.getAllKeys().equals(Set.of("Player","Evidence"))||!owner.hasUUID("Player")||!owner(owner.getUUID("Player")))throw new IllegalArgumentException("Combat owner");var rows=new LinkedHashMap<Key,Evidence>();for(Tag value:list(owner,"Evidence",MAX_RECORDS)){var e=decode((CompoundTag)value);if(rows.putIfAbsent(new Key(e.specimen,e.school),e)!=null)throw new IllegalArgumentException("Duplicate combat proof");}if(data.players.putIfAbsent(owner.getUUID("Player"),rows)!=null)throw new IllegalArgumentException("Duplicate combat owner");}
      }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;
   }
   public static String text(Evidence e){String nativeKind=e.multiplier==0?"zero native response":e.multiplier<1?"native resistance":e.multiplier>1?"native vulnerability":"native baseline";
      return "CONFIRMED SPELL HIT\nSchool: "+e.school+" | "+nativeKind+"\nSpell: "+e.spell+"\nNative coefficient at the hit: "+String.format(Locale.ROOT,"%.4fx",e.multiplier)+"\nFinal damage event: "+e.eventDamage+" | confirmed health lost: "+e.healthLost+"\nObserved at game tick "+e.tick+"\nHealth loss confirms a real hit. The coefficient is an accompanying native engine reading, not a multiplier inferred from damage or a complete explanation of final damage.";
   }
}
