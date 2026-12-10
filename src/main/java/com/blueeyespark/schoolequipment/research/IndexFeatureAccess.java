package com.blueeyespark.schoolequipment.research;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
/** Independent, bounded per-player/world entitlements; book tags never grant feature ownership. */
public final class IndexFeatureAccess extends SavedData {
   public static final String NAME="arcane_horizons_index_features";public static final int LIMIT=4096;
   private record Row(long paid,int revision){}
   private final Map<UUID,Row> rows=new HashMap<>();private CompoundTag preserved;
   public static IndexFeatureAccess get(ServerLevel l){return l.getServer().overworld().getDataStorage().computeIfAbsent(IndexFeatureAccess::load,IndexFeatureAccess::new,NAME);}
   public boolean readOnly(){return preserved!=null;}
   public int revision(UUID owner){return rows.getOrDefault(owner,new Row(0,0)).revision();}
   public long mask(UUID owner){return readOnly()?0:IndexFeature.effective(rows.getOrDefault(owner,new Row(0,0)).paid());}
   public boolean owned(UUID owner,IndexFeature feature){return (mask(owner)&feature.bit())!=0;}
   public boolean writable(UUID owner){return owner!=null&&!owner.equals(new UUID(0,0))&&!readOnly()&&(rows.containsKey(owner)||rows.size()<LIMIT)&&revision(owner)<Integer.MAX_VALUE-1024;}
   public boolean grant(UUID owner,IndexFeature f,int expected){if(!writable(owner)||revision(owner)!=expected||owned(owner,f)||f.automatic()||f.parent()!=null&&!owned(owner,f.parent()))return false;var row=rows.getOrDefault(owner,new Row(0,0));rows.put(owner,new Row(row.paid()|f.bit(),row.revision()+1));setDirty();return true;}
   @Override public CompoundTag save(CompoundTag root){if(preserved!=null)return preserved.copy();root.putInt("Version",1);var list=new ListTag();rows.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e->{var row=new CompoundTag();row.putUUID("Owner",e.getKey());var paidNames=new ListTag();for(var feature:IndexFeature.values())if((e.getValue().paid()&feature.bit())!=0)paidNames.add(StringTag.valueOf(feature.name()));row.put("Paid",paidNames);row.putInt("Revision",e.getValue().revision());list.add(row);});root.put("Owners",list);return root;}
   public static IndexFeatureAccess load(CompoundTag root){var data=new IndexFeatureAccess();try{
      if(!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=1||root.getAllKeys().size()!=2||!(root.get("Owners") instanceof ListTag list)||list.size()>LIMIT||!list.isEmpty()&&list.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();
      for(var raw:list){var row=(CompoundTag)raw;if(row.getAllKeys().size()!=3||!row.hasUUID("Owner")||!(row.get("Paid") instanceof ListTag names)||names.isEmpty()||names.size()>IndexFeature.values().length||names.getElementType()!=Tag.TAG_STRING||!row.contains("Revision",Tag.TAG_INT))throw new IllegalArgumentException();var id=row.getUUID("Owner");long paid=0;for(var name:names){var feature=IndexFeature.valueOf(name.getAsString());if((paid&feature.bit())!=0)throw new IllegalArgumentException();paid|=feature.bit();}int rev=row.getInt("Revision");if(id.equals(new UUID(0,0))||rev<1||rev>=Integer.MAX_VALUE-1024||paid==0||(paid&~IndexFeature.validBits())!=0||data.rows.containsKey(id))throw new IllegalArgumentException();long effective=IndexFeature.effective(paid);for(var f:IndexFeature.values())if((paid&f.bit())!=0&&(f.automatic()||f.parent()!=null&&(effective&f.parent().bit())==0))throw new IllegalArgumentException();data.rows.put(id,new Row(paid,rev));}
   }catch(RuntimeException bad){data.rows.clear();data.preserved=root.copy();}return data;}
}
