package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.OrbAttributeInspection;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

/** Native/provider baseline versus the effect of AH orb hooks, never guessed modifier ownership. */
public final class EquipmentBonusBreakdown {
   public static final int MAX_MODIFIERS=64,MAX_ROWS=32;
   private record Identity(ResourceLocation attribute,UUID uuid,AttributeModifier.Operation operation){}
   private record NativeIdentity(ResourceLocation attribute,UUID uuid){}
   private record Snapshot(Map<Identity,Double> identities,Map<EquipmentPlanning.AttributeKey,Double> totals){}
   public record Row(EquipmentPlanning.AttributeKey attribute,double baseline,double withAh,double difference){
      public Row{Objects.requireNonNull(attribute);if(!Double.isFinite(baseline)||!Double.isFinite(withAh)||!Double.isFinite(difference)||difference!=withAh-baseline)throw new IllegalArgumentException("Invalid attribution arithmetic");}
   }
   public record Result(boolean available,List<Row> rows,String notice){public Result{rows=List.copyOf(rows);}}
   private EquipmentBonusBreakdown(){}
   private static Snapshot read(ItemStack original,EquipmentSlot slot){
      var ids=new HashMap<Identity,Double>();var nativeIds=new HashSet<NativeIdentity>();var totals=new HashMap<EquipmentPlanning.AttributeKey,Double>();
      if(original.isEmpty())return new Snapshot(Map.of(),Map.of());
      var modifiers=original.copy().getAttributeModifiers(slot);if(modifiers.size()>MAX_MODIFIERS)throw new IllegalArgumentException("Modifier bound");
      for(var entry:modifiers.entries()){
         var id=BuiltInRegistries.ATTRIBUTE.getKey(entry.getKey());var m=entry.getValue();if(id==null||!Double.isFinite(m.getAmount())||!nativeIds.add(new NativeIdentity(id,m.getId()))||ids.putIfAbsent(new Identity(id,m.getId(),m.getOperation()),m.getAmount())!=null)throw new IllegalArgumentException("Unresolved modifier identity");
         var key=new EquipmentPlanning.AttributeKey(id,m.getOperation());double previous=totals.getOrDefault(key,0D);double next=m.getOperation()==AttributeModifier.Operation.MULTIPLY_TOTAL?(1+previous)*(1+m.getAmount())-1:previous+m.getAmount();
         if(!Double.isFinite(next))throw new IllegalArgumentException("Nonfinite provider total");totals.put(key,next);
      }
      if(totals.size()>MAX_ROWS)throw new IllegalArgumentException("Attribute bound");return new Snapshot(Map.copyOf(ids),Map.copyOf(totals));
   }
   public static Result inspect(ItemStack original,EquipmentSlot slot,net.minecraft.core.RegistryAccess access){
      if(original==null||slot==null||OrbAttributeInspection.baseline())return new Result(false,List.of(),"Inspection state unavailable.");
      try{
         EquipmentPlanning.upgradesForPlanning(original,access); // Unknown investment must never become a clean baseline.
         var live=read(original,slot);var nativeValues=OrbAttributeInspection.providerBaseline(()->read(original,slot));
         // Provider callbacks can be conditional or nondeterministic. Never attribute that drift to AH.
         if(!live.equals(read(original,slot))||!nativeValues.equals(OrbAttributeInspection.providerBaseline(()->read(original,slot))))throw new IllegalArgumentException("Provider values changed during inspection");
         var keys=new TreeSet<EquipmentPlanning.AttributeKey>(Comparator.comparing((EquipmentPlanning.AttributeKey k)->k.id().toString()).thenComparing(k->k.operation().name()));keys.addAll(live.totals.keySet());keys.addAll(nativeValues.totals.keySet());if(keys.size()>MAX_ROWS)throw new IllegalArgumentException("Union bound");
         var rows=new ArrayList<Row>();for(var key:keys){double from=nativeValues.totals.getOrDefault(key,0D),to=live.totals.getOrDefault(key,0D);rows.add(new Row(key,from,to,to-from));}
         return new Result(true,rows,"Baseline includes the item's own attributes, native orb data and other provider hooks; only AH effective-orb and above-cap hooks are disabled for that copied inspection.");
      }catch(RuntimeException|LinkageError unresolved){return new Result(false,List.of(),"Provider values/UUIDs were inconsistent, unresolved or outside safe bounds; no partial attribution retained.");}
   }
   private static String number(double value,AttributeModifier.Operation operation){
      if(operation==AttributeModifier.Operation.ADDITION)return String.format(Locale.ROOT,"%.4f",value);
      if(!Double.isFinite(value*100))throw new IllegalArgumentException("Percent overflow");return String.format(Locale.ROOT,"%.4f%%",value*100);
   }
   public static List<String> report(net.minecraft.world.entity.player.Player player,ItemStack candidate,ItemStack equipped,EquipmentSlot slot){
      var out=new ArrayList<String>();out.add("NATIVE / AH ORB BREAKDOWN");
      out.add("Provider baseline = native item/orb values and other mods, with AH orb enhancements disabled on disposable copies. With AH = the current installed behavior.");
      for(boolean target:new boolean[]{true,false}){
         var result=inspect(target?candidate:equipped,slot,player.level().registryAccess());String label=target?"TARGET":"EQUIPPED";
         if(!result.available){out.add(label+" | UNAVAILABLE: "+result.notice);continue;}
         var lines=new ArrayList<String>();try{for(var row:result.rows){var operation=row.attribute.operation();lines.add(label+" | "+row.attribute.id()+" | "+operation+" | native/provider "+number(row.baseline,operation)+" | with AH "+number(row.withAh,operation)+" | AH-dependent change "+number(row.difference,operation));}
            if(lines.isEmpty())lines.add(label+" | No standard-slot contributions reported.");out.addAll(lines);
         }catch(RuntimeException unsafe){out.add(label+" | UNAVAILABLE: coefficient display exceeded safe bounds.");}
      }
      out.add("Multiplier changes are coefficient differences, not added final damage or percentage gains. Other mods may react to AH values; this is not exclusive authorship attribution for arbitrary providers.");
      out.add("AH-owned item base attributes remain item/provider attributes. Conditional effects, Curios and equip-triggered sets are not simulated here.");return List.copyOf(out);
   }
}
