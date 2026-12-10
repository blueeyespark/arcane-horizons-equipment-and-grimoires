package com.blueeyespark.schoolequipment.research;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

/** Server datapack rules. Built-ins are reserved; custom rules require namespaced IDs. */
public final class ResearchContractDefinitions extends SimpleJsonResourceReloadListener {
   public static final ResearchContractDefinitions INSTANCE=new ResearchContractDefinitions();
   private volatile Map<String,ResearchContracts.Definition> definitions=defaults();
   private ResearchContractDefinitions(){super(new Gson(),"arcane_horizons/contracts");}
   private static Map<String,ResearchContracts.Definition> defaults(){
      Map<String,ResearchContracts.Definition> out=new LinkedHashMap<>();ResearchContracts.DEFINITIONS.forEach(d->out.put(d.id(),d));return Map.copyOf(out);
   }
   public Map<String,ResearchContracts.Definition> all(){return definitions;}
   private static int integer(JsonObject json,String key,int fallback){
      if(!json.has(key))return fallback;
      var value=json.get(key);if(!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber())throw new IllegalArgumentException(key+" must be an integer");
      return value.getAsBigDecimal().intValueExact();
   }
   public static ResearchContracts.Definition parse(ResourceLocation id,JsonObject json){
      for(String key:json.keySet())if(!Set.of("title","description","objective","target","subject","revision","insight_reward").contains(key))
         throw new IllegalArgumentException("Unknown contract field: "+key);
      return new ResearchContracts.Definition(id.toString(),GsonHelper.getAsString(json,"title"),GsonHelper.getAsString(json,"description"),
         integer(json,"target",0),ResearchContracts.Objective.valueOf(GsonHelper.getAsString(json,"objective").toUpperCase(Locale.ROOT)),
         GsonHelper.getAsString(json,"subject",""),integer(json,"revision",1),integer(json,"insight_reward",0));
   }
   @Override protected void apply(Map<ResourceLocation,JsonElement> input,ResourceManager manager,ProfilerFiller profiler){
      Map<String,ResearchContracts.Definition> next=new LinkedHashMap<>(defaults());
      input.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry->{
         if(next.size()>=ResearchContracts.MAX_CONTRACTS){LogUtils.getLogger().warn("Contract limit reached; ignored {}",entry.getKey());return;}
         try{var d=parse(entry.getKey(),entry.getValue().getAsJsonObject());next.put(d.id(),d);}
         catch(RuntimeException invalid){LogUtils.getLogger().warn("Ignored invalid Research Contract {}: {}",entry.getKey(),invalid.getMessage());}
      });definitions=Map.copyOf(next);
   }
}
