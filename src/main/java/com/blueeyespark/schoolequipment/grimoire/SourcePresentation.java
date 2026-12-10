package com.blueeyespark.schoolequipment.grimoire;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** A source ledger stores a base item ID, not the original stack's spell/container NBT. */
public final class SourcePresentation {
   private SourcePresentation() {}
   public static String name(ResourceLocation source){
      if(source==null)return "Unknown source";
      try{if(BuiltInRegistries.ITEM.containsKey(source))return BuiltInRegistries.ITEM.get(source).getDescription().getString();}
      catch(RuntimeException | LinkageError unsafeProvider){ /* Retain the reference, not fabricated stack data. */ }
      return source.getPath().replace('_',' ');
   }
}
