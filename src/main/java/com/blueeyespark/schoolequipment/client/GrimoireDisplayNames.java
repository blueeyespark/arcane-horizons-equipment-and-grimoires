package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/** Presentation only: historical IDs remain intact in records and exact detail reports. */
public final class GrimoireDisplayNames {
   private GrimoireDisplayNames(){}
   public static String spell(ResourceLocation id){
      try{var spell=GrimoireCatalog.exactIronSpell(id);if(spell!=null)return spell.getDisplayName(Minecraft.getInstance().player).getString();}
      catch(RuntimeException|LinkageError missingProvider){ /* Keep missing-addon records readable. */ }
      String[] words=id.getPath().replace('/',' ').replace('_',' ').split(" +");var name=new StringBuilder();
      for(String word:words)if(!word.isEmpty()){if(!name.isEmpty())name.append(' ');name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));}
      return name.isEmpty()?id.toString():name.toString();
   }
}
