package com.blueeyespark.schoolequipment.adversary;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

/** A bounded, explainable observation record. It never owns the underlying mob or its loot. */
public final class ArcaneAdversaryRecord {
   public enum Status { ACTIVE, DEFEATED, LOST;
      static Status read(String value) { try { return valueOf(value); } catch (RuntimeException ignored) { return LOST; } }
   }
   static final int MAX_PARTICIPANTS = 64;
   private final UUID id, entityId;
   private final String name, provider;
   private final ResourceLocation school, entityType, dimension;
   private final List<String> traits, clues, weaknesses;
   private final long created;
   private final Set<UUID> participants;
   private BlockPos lastPosition;
   private long updated;
   private Status status;

   ArcaneAdversaryRecord(UUID id, UUID entityId, String name, String provider, ResourceLocation school,
                         ResourceLocation entityType, ResourceLocation dimension, List<String> traits,
                         List<String> clues, List<String> weaknesses, long created, long updated,
                         BlockPos lastPosition, Status status, Set<UUID> participants) {
      this.id=id; this.entityId=entityId; this.name=clean(name); this.provider=clean(provider);
      this.school=school; this.entityType=entityType; this.dimension=dimension;
      this.traits=bounded(traits); this.clues=bounded(clues); this.weaknesses=bounded(weaknesses);
      this.created=Math.max(0,created); this.updated=Math.max(created,updated);
      this.lastPosition=lastPosition.immutable(); this.status=status;
      this.participants=new LinkedHashSet<>(); participants.stream().limit(MAX_PARTICIPANTS).forEach(this.participants::add);
   }
   public UUID id(){return id;} public UUID entityId(){return entityId;} public String name(){return name;}
   public String provider(){return provider;} public ResourceLocation school(){return school;}
   public ResourceLocation entityType(){return entityType;} public ResourceLocation dimension(){return dimension;}
   public List<String> traits(){return traits;} public List<String> clues(){return clues;}
   public List<String> weaknesses(){return weaknesses;} public long created(){return created;}
   public long updated(){return updated;} public BlockPos lastPosition(){return lastPosition;}
   public Status status(){return status;} public Set<UUID> participants(){return Set.copyOf(participants);}
   public String explanation(){ return "Observed " + entityType + "; provider=" + provider + "; school=" + school
      + "; traits=" + String.join(", ", traits) + "; weakness evidence=" + String.join(", ", weaknesses); }
   boolean participate(UUID player){ return player != null && (participants.contains(player) || participants.size()<MAX_PARTICIPANTS) && participants.add(player); }
   void update(BlockPos pos,long time){lastPosition=pos.immutable();updated=Math.max(updated,time);}
   void finish(Status next,BlockPos pos,long time){status=next;update(pos,time);}

   CompoundTag save(){ CompoundTag t=new CompoundTag(); t.putUUID("Id",id);t.putUUID("Entity",entityId);
      t.putString("Name",name);t.putString("Provider",provider);t.putString("School",school.toString());
      t.putString("EntityType",entityType.toString());t.putString("Dimension",dimension.toString());
      t.putLong("Created",created);t.putLong("Updated",updated);t.putLong("Position",lastPosition.asLong());t.putString("Status",status.name());
      putStrings(t,"Traits",traits);putStrings(t,"Clues",clues);putStrings(t,"Weaknesses",weaknesses);
      ListTag p=new ListTag();participants.forEach(x->{CompoundTag e=new CompoundTag();e.putUUID("Id",x);p.add(e);});t.put("Participants",p);return t; }
   static ArcaneAdversaryRecord load(CompoundTag t){ Set<UUID> p=new LinkedHashSet<>();ListTag ps=t.getList("Participants",Tag.TAG_COMPOUND);
      for(int i=0;i<ps.size()&&p.size()<MAX_PARTICIPANTS;i++)if(ps.getCompound(i).hasUUID("Id"))p.add(ps.getCompound(i).getUUID("Id"));
      return new ArcaneAdversaryRecord(t.getUUID("Id"),t.getUUID("Entity"),t.getString("Name"),t.getString("Provider"),
         id(t.getString("School")),id(t.getString("EntityType")),id(t.getString("Dimension")),strings(t,"Traits"),strings(t,"Clues"),
         strings(t,"Weaknesses"),t.getLong("Created"),t.getLong("Updated"),BlockPos.of(t.getLong("Position")),Status.read(t.getString("Status")),p); }
   private static ResourceLocation id(String s){ResourceLocation r=ResourceLocation.tryParse(s);return r==null?new ResourceLocation("minecraft","unknown"):r;}
   private static List<String> bounded(List<String> in){return in.stream().map(ArcaneAdversaryRecord::clean).filter(s->!s.isBlank()).distinct().limit(8).toList();}
   private static String clean(String s){if(s==null)return "";s=s.replace('\n',' ').replace('\r',' ').trim();return s.length()>96?s.substring(0,93)+"...":s;}
   private static void putStrings(CompoundTag t,String k,List<String> v){ListTag l=new ListTag();v.forEach(s->l.add(StringTag.valueOf(s)));t.put(k,l);}
   private static List<String> strings(CompoundTag t,String k){ListTag l=t.getList(k,Tag.TAG_STRING);java.util.ArrayList<String> out=new java.util.ArrayList<>();for(int i=0;i<l.size()&&i<8;i++)out.add(l.getString(i));return out;}
}
