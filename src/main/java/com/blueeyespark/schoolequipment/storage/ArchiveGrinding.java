package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.nbt.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** Storage-only enchantment capture. Curses become books too, but never contribute XP. */
public final class ArchiveGrinding {
   public record Plan(ItemStack cleaned,List<ItemStack> books,int minimumXp,int maximumXp,UUID token){
      public Plan{cleaned=cleaned.copy();books=books.stream().map(ItemStack::copy).toList();}
      @Override public ItemStack cleaned(){return cleaned.copy();}@Override public List<ItemStack> books(){return books.stream().map(ItemStack::copy).toList();}
   }
   public static Optional<Plan> plan(Player actor,ItemStack first,ItemStack second){
      if(first.isEmpty()&&second.isEmpty())return Optional.empty();
      try{
         var books=new ArrayList<ItemStack>();long points=0;int nonCurses=0;
         for(var source:List.of(first,second)){
            if(source.isEmpty())continue;if(source.is(Items.ENCHANTED_BOOK)||source.getCount()!=1||!BookVaults.storable(source))return Optional.empty();
            var raw=source.is(Items.ENCHANTED_BOOK)?EnchantedBookItem.getEnchantments(source):source.getEnchantmentTags();var seen=new HashSet<ResourceLocation>();
            for(var tag:raw){if(!(tag instanceof CompoundTag enchant)||!enchant.getAllKeys().equals(Set.of("id","lvl"))||!enchant.contains("id",Tag.TAG_STRING)||!enchant.contains("lvl",Tag.TAG_ANY_NUMERIC))return Optional.empty();var id=ResourceLocation.tryParse(enchant.getString("id"));double encodedLevel=((NumericTag)enchant.get("lvl")).getAsDouble();if(!Double.isFinite(encodedLevel)||encodedLevel!=Math.rint(encodedLevel)||encodedLevel<1||encodedLevel>32767)return Optional.empty();int level=enchant.getInt("lvl");if(id==null||!BuiltInRegistries.ENCHANTMENT.containsKey(id)||!seen.add(id)||level<1||level>32767)return Optional.empty();}
            var enchants=EnchantmentHelper.getEnchantments(source);if(enchants.size()!=raw.size())return Optional.empty();
            for(var rawTag:raw){var stored=(CompoundTag)rawTag;var id=ResourceLocation.tryParse(stored.getString("id"));var enchant=BuiltInRegistries.ENCHANTMENT.get(id);int level=stored.getInt("lvl");if(!enchants.containsKey(enchant))return Optional.empty();var book=new ItemStack(Items.ENCHANTED_BOOK);EnchantedBookItem.addEnchantment(book,new EnchantmentInstance(enchant,level));
               // Native helpers may clamp display/effect levels to 255. Never use that normalized value to rewrite the stored enchantment.
               var retained=EnchantedBookItem.getEnchantments(book);if(retained.size()!=1||retained.getCompound(0).getInt("lvl")!=level||!retained.getCompound(0).getString("id").equals(id.toString())||!BookVaults.storable(book))return Optional.empty();books.add(book);
               if(!enchant.isCurse()){int value=enchant.getMinCost(enchants.get(enchant));if(value<0)return Optional.empty();points+=value;nonCurses++;}}
         }
         if(books.size()>128||points>20000)return Optional.empty();
         var nativeMenu=new GrindstoneMenu(-1,actor.getInventory());nativeMenu.getSlot(0).set(first.copy());nativeMenu.getSlot(1).set(second.copy());var cleaned=nativeMenu.getSlot(2).getItem().copy();
         if(cleaned.isEmpty()||cleaned.getCount()!=1||!BookVaults.storable(cleaned))return Optional.empty();
         // Vanilla's preview retains curses. Only this explicitly upgraded storage workspace extracts them.
         cleaned.removeTagKey("Enchantments");cleaned.removeTagKey("StoredEnchantments");cleaned.removeTagKey("RepairCost");
         if(cleaned.is(Items.ENCHANTED_BOOK)){var plain=new ItemStack(Items.BOOK);if(cleaned.getTag()!=null)plain.setTag(cleaned.getTag().copy());cleaned=plain;}
         if(!BookVaults.storable(cleaned))return Optional.empty();
         int min=(int)((points+1)/2),max=min==0?0:min*2-1;
         // Forge adds this stable, unmapped field to its Grindstone menu; honor on-change XP overrides.
         int override=-1;try{var xpField=GrindstoneMenu.class.getDeclaredField("xp");if(!xpField.trySetAccessible())return Optional.empty();override=xpField.getInt(nativeMenu);}catch(NoSuchFieldException olderForge){/* Native default XP rules predate the optional Forge override field. */}
         if(nonCurses>0&&override>=0){if(override>20000)return Optional.empty();min=max=override;}if(nonCurses==0)min=max=0;
         var proof=new ArrayList<ItemStack>();proof.add(first);proof.add(second);proof.add(cleaned);proof.addAll(books);UUID token=ArchiveUncrafting.token(first,proof,min,max);
         return Optional.of(new Plan(cleaned,books,min,max,token));
      }catch(ReflectiveOperationException|RuntimeException|LinkageError unsupported){return Optional.empty();}
   }
   private ArchiveGrinding(){}
}
