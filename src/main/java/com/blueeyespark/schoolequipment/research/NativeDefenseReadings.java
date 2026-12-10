package com.blueeyespark.schoolequipment.research;

import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Frozen native engine coefficients, not damage-ratio guesses or species-wide combat evidence. */
public final class NativeDefenseReadings {
   public static final int MAX_ROWS=32,MAX_SCHOOLS=256,MAX_OMITTED=65536;
   public record Reading(ResourceLocation school,float multiplier){
      public Reading{if(school==null||school.getPath().isEmpty()||school.toString().length()>192||!Float.isFinite(multiplier)||multiplier<0)throw new IllegalArgumentException("Native defense reading");}
   }
   public record Snapshot(boolean captured,List<Reading> readings,int omitted){
      public Snapshot{readings=List.copyOf(readings);if(readings.size()>MAX_ROWS||omitted<0||omitted>MAX_OMITTED||!captured&&(!readings.isEmpty()||omitted!=0)||readings.stream().map(Reading::school).distinct().count()!=readings.size())throw new IllegalArgumentException("Native defense snapshot");}
      public Snapshot trim(int available){int keep=Math.max(0,Math.min(readings.size(),available));return new Snapshot(captured,readings.subList(0,keep),Math.min(MAX_OMITTED,omitted+readings.size()-keep));}
   }
   public static final Snapshot UNKNOWN=new Snapshot(false,List.of(),0);
   private NativeDefenseReadings(){}
   public static Snapshot capture(LivingEntity target){
      if(target==null||target.level().isClientSide)return UNKNOWN;
      try{
         var registry=SchoolRegistry.REGISTRY.get();if(registry==null)return UNKNOWN;var schools=registry.getValues();
         if(schools.size()>MAX_SCHOOLS)return new Snapshot(true,List.of(),Math.min(MAX_OMITTED,schools.size()));
         var ordered=schools.stream().sorted(Comparator.comparing(s->s.getId().toString())).toList();var readings=new ArrayList<Reading>();int omitted=0;
         for(var school:ordered){if(readings.size()==MAX_ROWS){omitted++;continue;}
            try{var id=school.getId();if(registry.getValue(id)!=school)throw new IllegalArgumentException("School identity");float first=DamageSources.getResist(target,school),second=DamageSources.getResist(target,school);
               if(Float.floatToIntBits(first)!=Float.floatToIntBits(second))throw new IllegalArgumentException("Unstable native coefficient");readings.add(new Reading(id,first));
            }catch(RuntimeException|LinkageError unavailable){omitted++;}
         }
         return new Snapshot(true,readings,omitted);
      }catch(RuntimeException|LinkageError unavailable){return UNKNOWN;}
   }
   public static CompoundTag save(Snapshot snapshot){
      var root=new CompoundTag();root.putBoolean("Captured",snapshot.captured);root.putInt("Omitted",snapshot.omitted);var rows=new ListTag();for(var reading:snapshot.readings){var row=new CompoundTag();row.putString("School",reading.school.toString());row.putFloat("Multiplier",reading.multiplier);rows.add(row);}root.put("Readings",rows);return root;
   }
   public static Snapshot load(CompoundTag root){
      if(!root.getAllKeys().equals(Set.of("Captured","Omitted","Readings"))||!root.contains("Captured",Tag.TAG_BYTE)||(root.getByte("Captured")!=0&&root.getByte("Captured")!=1)||!root.contains("Omitted",Tag.TAG_INT)||!(root.get("Readings") instanceof ListTag rows)||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND||rows.size()>MAX_ROWS)throw new IllegalArgumentException("Native defense schema");
      var readings=new ArrayList<Reading>();for(Tag raw:rows){var row=(CompoundTag)raw;if(!row.getAllKeys().equals(Set.of("School","Multiplier"))||!row.contains("School",Tag.TAG_STRING)||!row.contains("Multiplier",Tag.TAG_FLOAT))throw new IllegalArgumentException("Native defense fields");var id=ResourceLocation.tryParse(row.getString("School"));if(id==null||!id.toString().equals(row.getString("School")))throw new IllegalArgumentException("Native defense ID");readings.add(new Reading(id,row.getFloat("Multiplier")));}return new Snapshot(root.getBoolean("Captured"),readings,root.getInt("Omitted"));
   }
   public static String text(Snapshot snapshot){
      if(!snapshot.captured)return "Native school readings: not captured. Older observations remain unknown; study a new specimen for current readings.";
      var out=new StringBuilder("NATIVE ENGINE READINGS\n");
      for(var reading:snapshot.readings){String label=reading.multiplier==0?"zero native multiplier":reading.multiplier<1?"native resistance":reading.multiplier>1?"native vulnerability":"native baseline";out.append(reading.school).append(" | ").append(String.format(Locale.ROOT,"%.4fx",reading.multiplier)).append(" | ").append(label).append('\n');}
      if(snapshot.readings.isEmpty())out.append("No native school coefficients were available. Integration needed.\n");
      if(snapshot.omitted>0)out.append(snapshot.omitted).append(" school readings unavailable or omitted by inspection/transport bounds.\n");
      return out.append("Frozen Iron engine coefficients for this specimen when studied. These are configured native responses, not measured health-loss ratios, final combat outcomes or universal species weaknesses. Other effects and providers can change actual damage.").toString();
   }
}
