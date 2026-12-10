package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;

/** Frozen complete trial evidence in a contract, never a replay into native progression. */
public record PracticalTrialCitation(PracticalTrials.View source){
   public PracticalTrialCitation{
      Objects.requireNonNull(source);
      if(source.phase()!=PracticalTrials.Phase.COMPLETE)throw new IllegalArgumentException("Incomplete practical citation");
   }
   public static String subject(PracticalTrials.Kind kind){Objects.requireNonNull(kind);return "school_equipment_complements:spell_"+(kind==PracticalTrials.Kind.FINISHER?"finisher":"marksman");}
   public static PracticalTrials.Kind kind(String subject){
      for(var kind:PracticalTrials.Kind.values())if(subject(kind).equals(subject))return kind;
      throw new IllegalArgumentException("Unsupported practical trial subject");
   }
   public long lastTick(){return source.proofs().get(source.proofs().size()-1).tick();}
   public CompoundTag save(){
      var tag=new CompoundTag();tag.putInt("Revision",source.revision());tag.putLong("AcceptedAt",source.acceptedAt());var proofs=new ListTag();
      for(var proof:source.proofs()){var row=new CompoundTag();row.putUUID("Victim",proof.victim());row.putString("Creature",proof.creature().toString());row.putString("Spell",proof.spell().toString());row.putLong("Tick",proof.tick());proofs.add(row);}
      tag.put("Proofs",proofs);return tag;
   }
   private static ResourceLocation id(String value){var id=ResourceLocation.tryParse(value);if(id==null||!id.toString().equals(value))throw new IllegalArgumentException("Noncanonical citation ID");return id;}
   public static PracticalTrialCitation load(CompoundTag tag){
      if(!tag.getAllKeys().equals(Set.of("Revision","AcceptedAt","Proofs"))||!tag.contains("Revision",Tag.TAG_INT)||!tag.contains("AcceptedAt",Tag.TAG_LONG)
         ||!(tag.get("Proofs") instanceof ListTag rows)||rows.size()!=PracticalTrials.TARGET||rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Practical citation schema");
      var proofs=new ArrayList<PracticalTrials.Proof>();
      for(var value:rows){var row=(CompoundTag)value;
         if(!row.getAllKeys().equals(Set.of("Victim","Creature","Spell","Tick"))||!row.hasUUID("Victim")||!row.contains("Creature",Tag.TAG_STRING)||!row.contains("Spell",Tag.TAG_STRING)||!row.contains("Tick",Tag.TAG_LONG))throw new IllegalArgumentException("Practical citation proof schema");
         proofs.add(new PracticalTrials.Proof(row.getUUID("Victim"),id(row.getString("Creature")),id(row.getString("Spell")),row.getLong("Tick")));
      }
      return new PracticalTrialCitation(new PracticalTrials.View(tag.getInt("Revision"),PracticalTrials.Phase.COMPLETE,tag.getLong("AcceptedAt"),proofs));
   }
}
