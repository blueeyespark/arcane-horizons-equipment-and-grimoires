package com.blueeyespark.schoolequipment.adversary;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Versioned overworld storage shared across dimensions. */
public final class ArcaneAdversarySavedData extends SavedData {
   public static final String STORAGE_NAME="arcane_horizons_adversaries";
   private static final int MAX_RECORDS=512;
   private final Map<UUID,ArcaneAdversaryRecord> records=new LinkedHashMap<>();
   public static ArcaneAdversarySavedData get(ServerLevel level){ServerLevel root=level.getServer().overworld();return root.getDataStorage().computeIfAbsent(ArcaneAdversarySavedData::load,ArcaneAdversarySavedData::new,STORAGE_NAME);}
   public List<ArcaneAdversaryRecord> records(){return List.copyOf(records.values());}
   public Optional<ArcaneAdversaryRecord> record(UUID id){return Optional.ofNullable(records.get(id));}
   public Optional<ArcaneAdversaryRecord> byEntity(UUID id){return records.values().stream().filter(r->r.entityId().equals(id)).findFirst();}
   void add(ArcaneAdversaryRecord record){if(records.size()>=MAX_RECORDS){UUID removable=records.values().stream().filter(r->r.status()!=ArcaneAdversaryRecord.Status.ACTIVE).map(ArcaneAdversaryRecord::id).findFirst().orElse(records.keySet().iterator().next());records.remove(removable);}records.put(record.id(),record);setDirty();}
   void changed(){setDirty();}
   @Override public CompoundTag save(CompoundTag root){root.putInt("DataVersion",1);ListTag list=new ListTag();records.values().forEach(r->list.add(r.save()));root.put("Records",list);return root;}
   private static ArcaneAdversarySavedData load(CompoundTag root){ArcaneAdversarySavedData d=new ArcaneAdversarySavedData();ListTag list=root.getList("Records",Tag.TAG_COMPOUND);for(int i=0;i<list.size()&&d.records.size()<MAX_RECORDS;i++){try{ArcaneAdversaryRecord r=ArcaneAdversaryRecord.load(list.getCompound(i));d.records.put(r.id(),r);}catch(RuntimeException ignored){}}return d;}
}
