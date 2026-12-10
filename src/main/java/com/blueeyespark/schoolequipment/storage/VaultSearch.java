package com.blueeyespark.schoolequipment.storage;

import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** Local name/ID matching only. Never hides, moves or changes native slot contents. */
public final class VaultSearch {
   private VaultSearch(){}
   public static String normalize(String text){return text==null?"":text.trim().toLowerCase(Locale.ROOT).replace('_',' ');}
   public static boolean matches(ItemStack stack,String query){
      if(stack==null||stack.isEmpty())return false;String key=normalize(query);if(key.isEmpty())return true;
      String name="";try{name=stack.getHoverName().getString();}catch(RuntimeException|LinkageError unavailable){}
      StringBuilder searchable=new StringBuilder(BuiltInRegistries.ITEM.getKey(stack.getItem())+" "+name);
      try{
         var enchantments=stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK)?net.minecraft.world.item.EnchantedBookItem.getEnchantments(stack):stack.getEnchantmentTags();
         for(int i=0;i<Math.min(128,enchantments.size());i++){
            var tag=enchantments.getCompound(i);var id=net.minecraft.resources.ResourceLocation.tryParse(tag.getString("id"));
            if(id==null)continue;searchable.append(' ').append(id).append(" level ").append(tag.getInt("lvl"));
            if(BuiltInRegistries.ENCHANTMENT.containsKey(id)){var enchantment=BuiltInRegistries.ENCHANTMENT.get(id);searchable.append(' ').append(enchantment.getFullname(tag.getInt("lvl")).getString());if(enchantment.isCurse())searchable.append(" curse");}
         }
      }catch(RuntimeException|LinkageError unavailable){}
      String haystack=normalize(searchable.toString());
      for(String word:key.split("\\s+"))if(!haystack.contains(word))return false;return true;
   }
}
