package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Read-only native enchantment scenarios. Does not run equip, combat or inventory events. */
public final class ConditionalEquipmentPreview {
   public record Defense(String condition,int currentPoints,int plannedPoints,float currentRemaining,float plannedRemaining) {}
   public record Offense(String condition,float currentBonus,float plannedBonus) {}
   public record Report(boolean available,List<Defense> defense,List<Offense> offense,List<String> notes) {
      public Report { defense=List.copyOf(defense);offense=List.copyOf(offense);notes=List.copyOf(notes); }
      public List<String> lines() {
         var out=new ArrayList<String>();out.add("CONDITIONAL ENCHANTMENT SCENARIOS | read-only native rules");
         if(available){
            out.add("Protection column: native enchantment points; remaining damage is per 100 damage entering ONLY the enchantment stage (lower is better).");
            for(var row:defense)out.add(row.condition()+" | protection "+row.currentPoints()+" -> "+row.plannedPoints()+" | remaining "+number(row.currentRemaining())+" -> "+number(row.plannedRemaining()));
            out.add("Melee column: extra main-hand enchantment damage against the listed native creature type, before other combat rules.");
            for(var row:offense)out.add(row.condition()+" | extra melee damage "+number(row.currentBonus())+" -> "+number(row.plannedBonus()));
         }
         out.addAll(notes);return List.copyOf(out);
      }
   }
   private record Hazard(String name,ResourceKey<DamageType> type) {}
   private static final List<Hazard> HAZARDS=List.of(new Hazard("Ordinary damage",DamageTypes.GENERIC),new Hazard("Fire",DamageTypes.IN_FIRE),
      new Hazard("Projectile",DamageTypes.ARROW),new Hazard("Explosion",DamageTypes.EXPLOSION),new Hazard("Fall",DamageTypes.FALL),new Hazard("Bypasses enchantments",DamageTypes.GENERIC_KILL));
   private static final EquipmentSlot[] ARMOR={EquipmentSlot.FEET,EquipmentSlot.LEGS,EquipmentSlot.CHEST,EquipmentSlot.HEAD};
   private ConditionalEquipmentPreview() {}
   private static String number(float value){return String.format(Locale.ROOT,"%.2f",value);}
   private static Report unavailable(){return new Report(false,List.of(),List.of(),List.of("UNAVAILABLE: native enchantment data, provider integration or inspection stability could not be verified. No partial conditional numbers retained."));}
   private static ItemStack checked(ItemStack original){
      var copy=Objects.requireNonNull(original).copy();
      if(copy.isEmpty())return copy;
      if(copy.hasTag())for(String key:List.of("Enchantments","StoredEnchantments"))if(copy.getTag().contains(key)){
         if(!copy.getTag().contains(key,net.minecraft.nbt.Tag.TAG_LIST))throw new IllegalArgumentException("Invalid enchantments");
         var raw=(net.minecraft.nbt.ListTag)copy.getTag().get(key);
         if(raw.size()>64||!raw.isEmpty()&&raw.getElementType()!=net.minecraft.nbt.Tag.TAG_COMPOUND)throw new IllegalArgumentException("Enchantments bound/type");
         var ids=new HashSet<String>();for(var entry:raw){var row=(net.minecraft.nbt.CompoundTag)entry;String id=row.getString("id");
            if(!row.contains("id",net.minecraft.nbt.Tag.TAG_STRING)||!row.contains("lvl",net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)||row.getInt("lvl")<1||row.getInt("lvl")>255||row.getDouble("lvl")!=row.getInt("lvl"))throw new IllegalArgumentException("Invalid enchantment entry");
            var parsed=net.minecraft.resources.ResourceLocation.tryParse(id);if(parsed==null||!ids.add(parsed.toString())||!BuiltInRegistries.ENCHANTMENT.containsKey(parsed))throw new IllegalArgumentException("Unknown enchantment");
         }
      }
      var before=copy.copy();var first=EnchantmentHelper.getEnchantments(copy);var second=EnchantmentHelper.getEnchantments(copy);
      if(first.size()>64||!first.equals(second)||!ItemStack.matches(copy,before))throw new IllegalArgumentException("Unstable enchantments");
      for(var entry:first.entrySet()){
         var id=BuiltInRegistries.ENCHANTMENT.getKey(entry.getKey());
         if(id==null||!id.getNamespace().equals("minecraft")||!entry.getKey().getClass().getName().startsWith("net.minecraft.world.item.enchantment.")||entry.getValue()<1||entry.getValue()>255)
            throw new IllegalArgumentException("Enchantment needs provider integration");
      }
      return copy;
   }
   private static List<ItemStack> armor(Map<EquipmentSlot,ItemStack> slots){var out=new ArrayList<ItemStack>();for(var slot:ARMOR)out.add(slots.get(slot).copy());return out;}
   private static int protection(List<ItemStack> armor,DamageSource source){
      var before=armor.stream().map(ItemStack::copy).toList();int first=EnchantmentHelper.getDamageProtection(armor,source),second=EnchantmentHelper.getDamageProtection(armor,source);
      if(first<0||first>16384||first!=second)throw new IllegalArgumentException("Unstable protection");
      for(int i=0;i<armor.size();i++)if(!ItemStack.matches(before.get(i),armor.get(i)))throw new IllegalArgumentException("Mutating protection callback");return first;
   }
   private static float bonus(ItemStack hand,MobType type){var copy=hand.copy();float first=EnchantmentHelper.getDamageBonus(copy,type),second=EnchantmentHelper.getDamageBonus(copy,type);
      if(!Float.isFinite(first)||first<0||first>16384||first!=second||!ItemStack.matches(copy,hand))throw new IllegalArgumentException("Unstable melee enchantments");return first;}
   private static float remaining(int points){float first=CombatRules.getDamageAfterMagicAbsorb(100,points),second=CombatRules.getDamageAfterMagicAbsorb(100,points);if(!Float.isFinite(first)||first<0||first>100||first!=second)throw new IllegalArgumentException("Unsupported combat reduction");return first;}
   public static Report inspect(Player player,Map<EquipmentSlot,ItemStack> selected){
      if(player==null||player.level().isClientSide||selected==null||selected.size()>6)return unavailable();
      try{
         var current=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);var planned=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);
         for(var slot:EquipmentSlot.values()){current.put(slot,checked(player.getItemBySlot(slot)));planned.put(slot,checked(selected.containsKey(slot)?selected.get(slot):current.get(slot)));}
         var defense=new ArrayList<Defense>();var registry=player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
         for(var hazard:HAZARDS){var source=new DamageSource(registry.getHolderOrThrow(hazard.type()));int from=protection(armor(current),source),to=protection(armor(planned),source);
            // Native damage processing skips this stage entirely for bypass-enchantments sources.
            boolean bypass=source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ENCHANTMENTS);
            float before=bypass?100:remaining(from),after=bypass?100:remaining(to);
            defense.add(new Defense(hazard.name(),bypass?0:from,bypass?0:to,before,after));
         }
         var offense=new ArrayList<Offense>();for(var type:List.of(MobType.UNDEFINED,MobType.UNDEAD,MobType.ARTHROPOD))offense.add(new Offense(type==MobType.UNDEAD?"Undead":type==MobType.ARTHROPOD?"Arthropods":"Other creature types",bonus(current.get(EquipmentSlot.MAINHAND),type),bonus(planned.get(EquipmentSlot.MAINHAND),type)));
         for(var slot:EquipmentSlot.values())if(!ItemStack.matches(current.get(slot),player.getItemBySlot(slot)))throw new IllegalArgumentException("Equipment changed during inspection");
         return new Report(true,defense,offense,List.of("These scenarios retain unchanged armor and main hand. Protection reduction follows the active native combat rules, including installed patches; no fixed vanilla cap is assumed. Armor/toughness, shields, effects, critical hits, spell damage, Curios and equip-triggered sets are excluded; numbers are not final combat damage.","Foreign enchantments and set effects require explicit integration. No gear, attributes, health, mana or native progression was changed."));
      }catch(RuntimeException|LinkageError unsafe){return unavailable();}
   }
}
