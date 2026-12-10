package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;

/** First expedition: three ordered, distinct completed sites. No historical event replay. */
public final class FieldExpeditionProgress {
   public static final List<String> STEPS=List.of("school_equipment_complements:survey",
      "school_equipment_complements:cast","school_equipment_complements:defend");
   public static final List<String> LABELS=List.of("Survey","Casting","Defense");
   public static boolean supports(ResearchSite site){
      int stage=STEPS.indexOf(site.definitionId().toString());
      return stage>=0 && site.objective()==List.of(ResearchObjectiveType.SURVEY,ResearchObjectiveType.CAST,ResearchObjectiveType.DEFEND).get(stage);
   }
   public record Checkpoint(UUID site,String definition,long tick) {}
   private final long acceptedAt;
   private final List<Checkpoint> checkpoints=new ArrayList<>();
   public FieldExpeditionProgress(long acceptedAt){this.acceptedAt=acceptedAt;}
   public int count(){return checkpoints.size();}
   public List<Checkpoint> checkpoints(){return List.copyOf(checkpoints);}
   public boolean append(UUID site,String definition,long tick){
      if(site==null || count()>=STEPS.size() || !STEPS.get(count()).equals(definition) || tick<acceptedAt
         || !checkpoints.isEmpty() && tick<checkpoints.get(count()-1).tick()
         || checkpoints.stream().anyMatch(c->c.site().equals(site)))return false;
      checkpoints.add(new Checkpoint(site,definition,tick));return true;
   }
   public ListTag save(){
      var list=new ListTag();for(var checkpoint:checkpoints){var tag=new CompoundTag();tag.putUUID("Site",checkpoint.site());
         tag.putString("Definition",checkpoint.definition());tag.putLong("Tick",checkpoint.tick());list.add(tag);}return list;
   }
   /** Recover only an ordered valid prefix; never trust the saved scalar progress counter. */
   public static FieldExpeditionProgress load(Tag raw,long acceptedAt){
      var result=new FieldExpeditionProgress(acceptedAt);
      if(!(raw instanceof ListTag list) || !list.isEmpty() && list.getElementType()!=Tag.TAG_COMPOUND || list.size()>STEPS.size())return result;
      for(int i=0;i<list.size();i++){var tag=list.getCompound(i);
         if(!tag.hasUUID("Site") || !tag.contains("Tick",Tag.TAG_LONG)
            || !result.append(tag.getUUID("Site"),tag.getString("Definition"),tag.getLong("Tick")))break;
      }return result;
   }
   public static String nextLabel(int completed){return completed>=0 && completed<LABELS.size()?LABELS.get(completed):"Complete";}
}
