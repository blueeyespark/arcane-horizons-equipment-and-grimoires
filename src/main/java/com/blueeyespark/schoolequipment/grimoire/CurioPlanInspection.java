package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.*;

/** Native read APIs only. Never equips gear or invokes gameplay equip/unequip events. */
public final class CurioPlanInspection {
   public static final int MAX_SLOTS=256,MAX_ROLES=64;
   public record Address(String identifier,int index){
      public Address{Objects.requireNonNull(identifier);if(!identifier.matches("[a-z0-9_.:/-]{1,64}")||index<0||index>=MAX_SLOTS)throw new IllegalArgumentException("Curio plan address");}
      public String label(){return "Curio "+identifier+" ["+(index+1)+"]";}
   }
   public record Slot(Address address,boolean visible,ItemStack stack){}
   public record Reading(Map<Attribute,List<PlayerAttributeProjection.Modifier>> attributes,Map<String,List<PlayerAttributeProjection.Modifier>> capacity){}
   private CurioPlanInspection(){}
   public static List<Slot> slots(Player player){
      var inventory=CuriosApi.getCuriosInventory(player).resolve();if(inventory.isEmpty())return List.of();var groups=inventory.get().getCurios();
      if(groups.size()>MAX_SLOTS)throw new IllegalArgumentException("Curios group bound");var keys=new ArrayList<>(groups.keySet());Collections.sort(keys);var result=new ArrayList<Slot>();
      for(String key:keys){var group=Objects.requireNonNull(groups.get(key));var stacks=group.getStacks();int count=stacks.getSlots();if(count<0||count!=group.getSlots()||count>MAX_SLOTS-result.size())throw new IllegalArgumentException("Curio slot bound or drift");var renders=group.getRenders();
         for(int i=0;i<count;i++)result.add(new Slot(new Address(key,i),renders.size()>i&&Boolean.TRUE.equals(renders.get(i)),stacks.getStackInSlot(i).copy()));
      }return List.copyOf(result);
   }
   private static Slot find(Player player,Address address){
      var groups=CuriosApi.getCuriosInventory(player).resolve().orElseThrow(()->new IllegalArgumentException("Curios unavailable")).getCurios();
      if(groups.size()>MAX_SLOTS)throw new IllegalArgumentException("Curios group bound");int total=0;
      // Validate the graph bound without copying every other equipped item for each candidate/role.
      for(var group:groups.values()){int count=group.getSlots();if(count<0||count>MAX_SLOTS-total)throw new IllegalArgumentException("Curio slot bound");total+=count;}
      var group=Objects.requireNonNull(groups.get(address.identifier));var stacks=group.getStacks();int count=stacks.getSlots();
      if(count!=group.getSlots()||address.index>=count)throw new IllegalArgumentException("Curio role no longer exists");var renders=group.getRenders();
      return new Slot(address,renders.size()>address.index&&Boolean.TRUE.equals(renders.get(address.index)),stacks.getStackInSlot(address.index).copy());
   }
   private static SlotContext context(Player player,Slot slot){return new SlotContext(slot.address.identifier,player,slot.address.index,false,slot.visible);}
   /** Existing functional slots only; current native validator/capability rules are checked twice. */
   public static boolean allowed(Player player,ItemStack candidate,Address address){
      try{if(candidate==null||candidate.isEmpty()||GrimoireLocator.isMaster(candidate))return false;var slot=find(player,address);String before=PlanEquipmentChoices.fingerprint(candidate);
         for(int pass=0;pass<2;pass++){var copy=candidate.copy();var ctx=context(player,slot);if(!CuriosApi.isStackValid(ctx,copy))return false;
            boolean unchanged=!slot.stack.isEmpty()&&PlanEquipmentChoices.fingerprint(slot.stack).equals(before);
            if(!unchanged){if(!CuriosApi.getCurio(copy).resolve().map(c->c.canEquip(ctx)).orElse(false))return false;
               if(!slot.stack.isEmpty()&&!CuriosApi.getCurio(slot.stack.copy()).resolve().map(c->c.canUnequip(ctx)).orElse(false))return false;}
            if(!before.equals(PlanEquipmentChoices.fingerprint(copy)))return false;
         }
         var after=find(player,address);return after.visible==slot.visible&&ItemStack.matches(after.stack,slot.stack);
      }catch(RuntimeException|LinkageError unsupported){return false;}
   }
   public static Reading read(Player player,Slot slot,ItemStack original){
      if(original.isEmpty())return new Reading(Map.of(),Map.of());var ctx=context(player,slot);UUID uuid=CuriosApi.getSlotUuid(ctx);
      if(uuid==null||!uuid.equals(CuriosApi.getSlotUuid(ctx)))throw new IllegalArgumentException("Curios UUID implementation unavailable");String before=PlanEquipmentChoices.fingerprint(original);
      var first=once(ctx,uuid,original.copy());var second=once(ctx,uuid,original.copy());
      if(!first.equals(second)||!before.equals(PlanEquipmentChoices.fingerprint(original)))throw new IllegalArgumentException("Unstable Curio attributes");return first;
   }
   private static Reading once(SlotContext context,UUID uuid,ItemStack copy){
      String before=PlanEquipmentChoices.fingerprint(copy);var modifiers=CuriosApi.getAttributeModifiers(context,uuid,copy);if(modifiers==null||modifiers.size()>PlayerAttributeProjection.MAX_ITEM_MODIFIERS)throw new IllegalArgumentException("Curio modifier bound");
      var attributes=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();var capacity=new TreeMap<String,List<PlayerAttributeProjection.Modifier>>();
      for(var row:modifiers.entries()){var modifier=PlayerAttributeProjection.Modifier.of(row.getValue());
         if(row.getKey() instanceof SlotAttribute slot){new Address(slot.getIdentifier(),0);capacity.computeIfAbsent(slot.getIdentifier(),k->new ArrayList<>()).add(modifier);}
         else{if(BuiltInRegistries.ATTRIBUTE.getKey(row.getKey())==null)throw new IllegalArgumentException("Unknown Curio attribute");attributes.computeIfAbsent(row.getKey(),k->new ArrayList<>()).add(modifier);}
      }
      if(!before.equals(PlanEquipmentChoices.fingerprint(copy)))throw new IllegalArgumentException("Provider modified inspection copy");
      var order=Comparator.comparing(PlayerAttributeProjection.Modifier::id);attributes.replaceAll((k,v)->v.stream().sorted(order).toList());capacity.replaceAll((k,v)->v.stream().sorted(order).toList());
      return new Reading(Map.copyOf(attributes),Map.copyOf(capacity));
   }
}
