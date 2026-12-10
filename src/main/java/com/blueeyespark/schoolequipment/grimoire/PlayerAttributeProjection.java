package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Frozen standard-slot replacement arithmetic. Never modifies player attribute instances or gear. */
public final class PlayerAttributeProjection{
   public static final int MAX_MODIFIERS=256,MAX_ITEM_MODIFIERS=64,MAX_ATTRIBUTES=32;
   public record Modifier(UUID id,double amount,AttributeModifier.Operation operation){
      public Modifier{Objects.requireNonNull(id);Objects.requireNonNull(operation);if(!Double.isFinite(amount))throw new IllegalArgumentException("Non-finite modifier");}
      public static Modifier of(AttributeModifier value){return new Modifier(value.getId(),value.getAmount(),value.getOperation());}
   }
   public record Projection(double current,double projected){}
   private PlayerAttributeProjection(){}
   private static Map<UUID,Modifier> unique(Collection<Modifier> modifiers){
      if(modifiers.size()>MAX_MODIFIERS)throw new IllegalArgumentException("Modifier limit");var values=new LinkedHashMap<UUID,Modifier>();
      for(var modifier:modifiers)if(modifier==null||values.putIfAbsent(modifier.id(),modifier)!=null)throw new IllegalArgumentException("Duplicate modifier UUID");return values;
   }
   private static double finite(double value){if(!Double.isFinite(value))throw new IllegalArgumentException("Attribute arithmetic overflow");return value;}
   /** Minecraft applies additions, then base multipliers against that subtotal, then total multipliers. */
   public static double evaluate(double base,Collection<Modifier> modifiers){
      var values=unique(modifiers).values();double subtotal=finite(base);
      for(var modifier:values)if(modifier.operation()==AttributeModifier.Operation.ADDITION)subtotal=finite(subtotal+modifier.amount());
      double total=subtotal;
      for(var modifier:values)if(modifier.operation()==AttributeModifier.Operation.MULTIPLY_BASE)total=finite(total+finite(subtotal*modifier.amount()));
      for(var modifier:values)if(modifier.operation()==AttributeModifier.Operation.MULTIPLY_TOTAL)total=finite(total*finite(1+modifier.amount()));
      return total;
   }
   public static Projection replace(double base,Collection<Modifier> current,Collection<Modifier> outgoing,Collection<Modifier> incoming){
      var values=unique(current);var remove=unique(outgoing);var add=unique(incoming);double before=evaluate(base,values.values());
      for(var modifier:remove.values())if(!modifier.equals(values.get(modifier.id())))throw new IllegalArgumentException("Equipped modifier missing or changed in snapshot");
      remove.keySet().forEach(values::remove);
      for(var modifier:add.values())if(values.putIfAbsent(modifier.id(),modifier)!=null)throw new IllegalArgumentException("Replacement UUID conflicts with retained modifier");
      return new Projection(before,evaluate(base,values.values()));
   }
   private static Map<Attribute,List<Modifier>> slot(ItemStack original,EquipmentSlot slot){
      if(original.isEmpty())return Map.of();var modifiers=original.copy().getAttributeModifiers(slot);
      if(modifiers.size()>MAX_ITEM_MODIFIERS)throw new IllegalArgumentException("Item modifier limit");var result=new LinkedHashMap<Attribute,List<Modifier>>();
      for(var entry:modifiers.entries()){
         if(BuiltInRegistries.ATTRIBUTE.getKey(entry.getKey())==null)throw new IllegalArgumentException("Unregistered attribute");
         result.computeIfAbsent(entry.getKey(),key->new ArrayList<>()).add(Modifier.of(entry.getValue()));
      }return result;
   }
   private static void append(Map<Attribute,List<Modifier>> to,Map<Attribute,List<Modifier>> from){from.forEach((key,value)->to.computeIfAbsent(key,k->new ArrayList<>()).addAll(value));}
   private static String number(double value){return String.format(Locale.ROOT,"%.4f",value);}
   public static List<String> inspect(Player player,ItemStack candidate,ItemStack equipped,EquipmentSlot selected){
      var lines=new ArrayList<String>();lines.add("PLAYER ATTRIBUTE SNAPSHOT | replace "+selected.getName());
      try{
         if(!ItemStack.matches(player.getItemBySlot(selected),equipped))throw new IllegalArgumentException("Slot changed");
         var outgoing=new LinkedHashMap<Attribute,List<Modifier>>();var incoming=new LinkedHashMap<Attribute,List<Modifier>>();append(outgoing,slot(equipped,selected));append(incoming,slot(candidate,selected));
         var sets=AtlasSetProjection.inspect(player,Map.of(selected,candidate));append(outgoing,sets.outgoing());append(incoming,sets.incoming());var numeric=new ArrayList<String>();
         var affected=new TreeSet<Attribute>(Comparator.comparing(a->BuiltInRegistries.ATTRIBUTE.getKey(a).toString()));affected.addAll(outgoing.keySet());affected.addAll(incoming.keySet());
         if(affected.size()>MAX_ATTRIBUTES)throw new IllegalArgumentException("Affected attribute bound");
         var others=new ArrayList<Map<Attribute,List<Modifier>>>();for(var other:EquipmentSlot.values())if(other!=selected)others.add(slot(player.getItemBySlot(other),other));
         var curios=CurioPlanInspection.slots(player);for(var curio:curios)others.add(CurioPlanInspection.read(player,curio,curio.stack()).attributes());
         if(affected.isEmpty())numeric.add("No affected standard attributes were reported. Other item effects remain unknown.");
         for(var attribute:affected){String id=BuiltInRegistries.ATTRIBUTE.getKey(attribute).toString();
            try{
               var instance=player.getAttribute(attribute);if(instance==null)throw new IllegalArgumentException("No player attribute instance");
               var removed=outgoing.getOrDefault(attribute,List.of());var added=incoming.getOrDefault(attribute,List.of());
               var touched=new HashSet<UUID>();removed.forEach(m->touched.add(m.id()));added.forEach(m->touched.add(m.id()));
               for(var other:others)if(other.getOrDefault(attribute,List.of()).stream().anyMatch(m->touched.contains(m.id())))throw new IllegalArgumentException("Cross-slot UUID conflict");
               var current=instance.getModifiers().stream().map(Modifier::of).toList();
               var projection=replace(instance.getBaseValue(),current,removed,added);
               double before=finite(attribute.sanitizeValue(projection.current())),after=finite(attribute.sanitizeValue(projection.projected())),live=finite(instance.getValue());
               if(Math.abs(before-live)>1E-7*Math.max(1,Math.abs(live)))throw new IllegalArgumentException("Native snapshot mismatch");
               numeric.add(id+" | current "+number(before)+" | projected "+number(after)+" | delta "+number(finite(after-before)));
            }catch(RuntimeException|LinkageError unresolved){numeric.add(id+" | UNAVAILABLE: slot/UUID/provider data could not be reconciled safely. No projected total.");}
         }
         sets.verify(player);var after=CurioPlanInspection.slots(player);if(after.size()!=curios.size())throw new IllegalArgumentException("Curios changed");for(int i=0;i<after.size();i++)if(!after.get(i).address().equals(curios.get(i).address())||!ItemStack.matches(after.get(i).stack(),curios.get(i).stack()))throw new IllegalArgumentException("Curios changed");
         if(sets.basis().state()==AtlasSetPreview.State.SUPPORTED)lines.add("VERIFIED ATLAS SET REPLACEMENT | outgoing native tier UUIDs removed; planned tier UUIDs included once in projected attributes.");lines.addAll(numeric);
      }catch(RuntimeException|LinkageError unsafeProvider){lines.add("UNAVAILABLE: "+(unsafeProvider instanceof AtlasSetProjection.Unresolved?unsafeProvider.getMessage():"current equipment/provider snapshot is unresolved or outside inspection bounds.")+" No player totals are projected.");}
      lines.add("Uses current base values and retained modifiers, standard-slot replacement arithmetic and native attribute clamps. Nothing is equipped or changed.");
      lines.add("Supported native Atlas tier changes are included once. Other retained modifiers stay unchanged. Foreign conditional effects, Curios recalculation, enchantment combat effects and spells require separate integrations; these are snapshot attributes, not final combat damage.");
      return List.copyOf(lines);
   }
}
