package com.blueeyespark.schoolequipment.grimoire;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Reconciles native Atlas tier UUIDs against live attributes before any hypothetical replacement. */
public final class AtlasSetProjection {
   public static final int MAX_IDENTITIES=4096,MAX_PLAYER_ATTRIBUTES=1024;
   public static final class Unresolved extends IllegalArgumentException {public Unresolved(String reason){super(reason);}}
   public record TierModifier(Attribute attribute,ResourceLocation nativeId,AttributeModifier modifier){}
   public record Delta(AtlasSetPreview.Snapshot basis,Map<Attribute,List<PlayerAttributeProjection.Modifier>> outgoing,
                       Map<Attribute,List<PlayerAttributeProjection.Modifier>> incoming,Map<EquipmentSlot,ItemStack> worn){
      public Delta {outgoing=freeze(outgoing);incoming=freeze(incoming);var copy=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);worn.forEach((slot,item)->copy.put(slot,item.copy()));worn=Collections.unmodifiableMap(copy);}
      public void verify(Player player){
         if(!basis.equals(AtlasSetPreview.capture()))throw new Unresolved("Native Atlas set definitions/configuration changed. Refresh the preview.");
         for(var slot:EquipmentSlot.values())if(!ItemStack.matches(worn.get(slot),player.getItemBySlot(slot)))throw new Unresolved("Standard equipment changed during the preview. Refresh.");
         var confirmed=reconcile(player,Map.of(),basis);if(!outgoing.equals(confirmed.outgoing()))throw new Unresolved("Live native Atlas modifiers changed during the preview. Refresh.");
      }
   }
   private AtlasSetProjection(){}
   private static Map<Attribute,List<PlayerAttributeProjection.Modifier>> freeze(Map<Attribute,List<PlayerAttributeProjection.Modifier>> source){var out=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();source.forEach((key,value)->out.put(key,List.copyOf(value)));return Collections.unmodifiableMap(out);}
   private static void add(Map<Attribute,List<PlayerAttributeProjection.Modifier>> map,TierModifier value){if(value.modifier().getAmount()!=0)map.computeIfAbsent(value.attribute(),key->new ArrayList<>()).add(PlayerAttributeProjection.Modifier.of(value.modifier()));}
   /** Uses the native modifier factory, not a guessed/reimplemented UUID formula. Zero entries identify inactive native paths. */
   public static List<TierModifier> expected(AtlasSetPreview.Snapshot snapshot,Map<EquipmentSlot,ItemStack> slots){
      if(snapshot.state()==AtlasSetPreview.State.UNAVAILABLE)throw new Unresolved("Native Atlas set integration is unavailable. No combined totals are confirmed.");
      if(snapshot.state()==AtlasSetPreview.State.ABSENT)return List.of();
      try{
         var api=Class.forName("dev.kubas.spellatlas.port.Mods");var factory=api.getMethod("of",ResourceLocation.class,double.class,AttributeModifier.Operation.class);var uuid=api.getMethod("uuid",ResourceLocation.class);
         var result=new ArrayList<TierModifier>();var identities=new HashSet<UUID>();
         for(var set:snapshot.sets()){
            int count=AtlasSetPreview.count(set,slots);
            for(int i=0;i<set.tiers().size();i++){
               var tier=set.tiers().get(i);boolean active=snapshot.enabled()&&count>=tier.pieces();String base="set/"+set.id().toString().replace(':','/')+"/"+i+"/";
               var attributes=List.of(BuiltInRegistries.ATTRIBUTE.getOptional(tier.powerAttribute()).orElseThrow(),AttributeRegistry.MAX_MANA.get(),AttributeRegistry.COOLDOWN_REDUCTION.get());
               String[] parts={"power","mana","cooldown"};double[] amounts={active?tier.power():0,active?tier.mana():0,active?tier.cooldown():0};
               for(int n=0;n<3;n++){
                  var id=ResourceLocation.tryParse("spell_atlas:"+base+parts[n]);var operation=n==1?AttributeModifier.Operation.ADDITION:AttributeModifier.Operation.MULTIPLY_BASE;
                  Object raw=factory.invoke(null,id,amounts[n],operation);if(!(raw instanceof AttributeModifier modifier)||!modifier.getId().equals(uuid.invoke(null,id))||!modifier.getName().equals(id.toString())||modifier.getAmount()!=amounts[n]||modifier.getOperation()!=operation||!identities.add(modifier.getId()))throw new IllegalArgumentException("Native modifier contract");
                  if(result.size()>=MAX_IDENTITIES)throw new IllegalArgumentException("Native modifier bound");result.add(new TierModifier(attributes.get(n),id,modifier));
               }
            }
         }return List.copyOf(result);
      }catch(ReflectiveOperationException|RuntimeException|LinkageError unavailable){if(unavailable instanceof Unresolved known)throw known;throw new Unresolved("Native Atlas modifier identity/operation could not be verified. No combined totals are confirmed.");}
   }
   public static Delta inspect(Player player,Map<EquipmentSlot,ItemStack> selected){return reconcile(player,selected,AtlasSetPreview.capture());}
   /** Trusted server/test helper; production callers always use the captured native snapshot. */
   public static Delta reconcile(Player player,Map<EquipmentSlot,ItemStack> selected,AtlasSetPreview.Snapshot snapshot){
      if(player==null||player.level().isClientSide||selected==null||selected.size()>6)throw new Unresolved("A server-owned standard-slot scenario is required.");
      for(var entry:selected.entrySet())if(entry.getKey()==null||entry.getValue()==null)throw new Unresolved("Invalid planned equipment role.");
      var worn=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);var planned=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);
      for(var slot:EquipmentSlot.values()){worn.put(slot,player.getItemBySlot(slot).copy());planned.put(slot,(selected.containsKey(slot)?selected.get(slot):worn.get(slot)).copy());}
      var before=expected(snapshot,worn);var after=expected(snapshot,planned);if(before.size()!=after.size())throw new Unresolved("Native set identity changed during inspection.");
      var known=new HashMap<UUID,TierModifier>();var outgoing=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();var incoming=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();
      for(int i=0;i<before.size();i++){
         var old=before.get(i);var next=after.get(i);if(old.attribute()!=next.attribute()||!old.nativeId().equals(next.nativeId()))throw new Unresolved("Native set target changed during inspection.");known.put(old.modifier().getId(),old);
         var attributes=player.getAttributes();boolean exists=attributes.hasModifier(old.attribute(),old.modifier().getId());
         if(old.modifier().getAmount()==0){if(exists)throw new Unresolved("Native Atlas set modifiers have not caught up with current gear/configuration. Wait one second, then refresh.");}
         else{
            var instance=player.getAttribute(old.attribute());var live=instance==null?null:instance.getModifier(old.modifier().getId());
            if(live==null||!live.getName().equals(old.nativeId().toString())||live.getAmount()!=old.modifier().getAmount()||live.getOperation()!=old.modifier().getOperation())throw new Unresolved("Native Atlas set modifiers have not caught up with current gear/configuration. Wait one second, then refresh.");
         }
         if((old.modifier().getAmount()!=0||next.modifier().getAmount()!=0)&&!attributes.hasAttribute(old.attribute()))throw new Unresolved("The native set target attribute is unavailable on this player. Integration is needed.");
         add(outgoing,old);add(incoming,next);
      }
      // Inspect existing instances only. save() supplies their registered names without creating new attributes.
      var instantiated=player.getAttributes().save();if(instantiated.size()>MAX_PLAYER_ATTRIBUTES)throw new Unresolved("Player attribute inspection exceeds the safe bound.");
      for(var raw:instantiated){var row=(net.minecraft.nbt.CompoundTag)raw;var id=ResourceLocation.tryParse(row.getString("Name"));if(id==null)throw new Unresolved("Player attribute identity is unresolved.");var attribute=BuiltInRegistries.ATTRIBUTE.getOptional(id).orElseThrow();var instance=player.getAttribute(attribute);if(instance==null)throw new Unresolved("Player attribute instance changed.");
         if(instance.getModifiers().size()>PlayerAttributeProjection.MAX_MODIFIERS)throw new Unresolved("Player modifier inspection exceeds the safe bound.");
         for(var modifier:instance.getModifiers())if(modifier.getName().startsWith("spell_atlas:set/")||known.containsKey(modifier.getId())){
            var owned=known.get(modifier.getId());if(owned==null||owned.attribute()!=attribute||!owned.nativeId().toString().equals(modifier.getName())||owned.modifier().getAmount()!=modifier.getAmount()||owned.modifier().getOperation()!=modifier.getOperation())throw new Unresolved("A stale or conflicting native Atlas set modifier is present. Refresh after the native set update; no combined totals are confirmed.");
         }
      }
      return new Delta(snapshot,outgoing,incoming,worn);
   }
}
