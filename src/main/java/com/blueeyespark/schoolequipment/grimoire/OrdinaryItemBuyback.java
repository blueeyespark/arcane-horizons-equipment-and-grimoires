package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

/** Mod-independent floor for ordinary loot; no rarity guesses or fabricated material tiers. */
public final class OrdinaryItemBuyback {
   public static final TagKey<Item> EXCLUDED=TagKey.create(Registries.ITEM,new ResourceLocation(ArcaneHorizons.MODID,"buyback_excluded"));
   private OrdinaryItemBuyback(){}
   public static boolean excluded(ItemStack stack){return stack.getItem() instanceof ArcaneInsightCrystalItem||stack.is(EXCLUDED);}
   public static int quote(ItemStack stack){
      if(stack==null||stack.isEmpty())return 0;
      try{
         stack=stack.copy(); // Provider capability discovery must not mutate an owned stack.
         if(excluded(stack))return 0;
         var id=BuiltInRegistries.ITEM.getKey(stack.getItem());if(id==null||id.toString().equals("minecraft:air")||BuiltInRegistries.ITEM.get(id)!=stack.getItem())return 0;
         // Inventory-bearing items need their own appraisal: a one-point sale must not eat stored belongings.
         if(stack.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent())return 0;
         var tag=stack.getTag();if(tag!=null){
            if(contents(tag))return 0;
            for(String key:new String[]{"BlockEntityTag","BlockEntityData"})if(tag.contains(key)&&(!tag.contains(key,10)||contents(tag.getCompound(key))))return 0;
         }
         return 1;
      }catch(RuntimeException|LinkageError unsupported){return 0;}
   }
   private static boolean contents(CompoundTag tag){
      for(String key:new String[]{"Items","items","Inventory","inventory"})if(tag.contains(key)){
         if(tag.contains(key,9)){if(!tag.getList(key,10).isEmpty()||tag.get(key) instanceof net.minecraft.nbt.ListTag list&&!list.isEmpty())return true;}
         else if(tag.contains(key,10)){if(!tag.getCompound(key).isEmpty())return true;}
         else return true;
      }
      return false;
   }
}
