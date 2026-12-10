package com.blueeyespark.schoolequipment.research;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

/** Bounded author guidance. These rules never execute commands or generate world coordinates. */
public final class ResearchLeadDefinitions extends SimpleJsonResourceReloadListener {
   public static final int MAX_FILES=128,MAX_DEFS=ResearchLeads.MAX_LEADS;
   public record Catalog(Map<ResourceLocation,ResearchLeads.Definition> definitions,List<String> warnings){
      public Catalog {definitions=Collections.unmodifiableMap(new TreeMap<>(definitions));warnings=List.copyOf(warnings);}
   }
   public static final ResearchLeadDefinitions INSTANCE=new ResearchLeadDefinitions();
   private volatile Catalog catalog=new Catalog(Map.of(),List.of());
   private ResearchLeadDefinitions(){super(new Gson(),"arcane_horizons/leads");}
   public Map<ResourceLocation,ResearchLeads.Definition> all(){return catalog.definitions();}
   private static String string(JsonObject json,String key){var value=json.get(key);if(value==null||!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isString())throw new IllegalArgumentException("Lead fields must use strings");return value.getAsString();}
   private static int revision(JsonObject json){if(!json.has("revision"))return 1;var value=json.get("revision");if(!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isNumber())throw new IllegalArgumentException("Lead revision must be an integer");return value.getAsBigDecimal().intValueExact();}
   public static ResearchLeads.Definition parse(ResourceLocation id,JsonObject json){
      for(String key:json.keySet())if(!Set.of("title","clue","requires_contract","revision","destination").contains(key))throw new IllegalArgumentException("Unknown lead field");
      return new ResearchLeads.Definition(id,string(json,"title"),string(json,"clue"),string(json,"requires_contract"),revision(json),ResearchLeads.Destination.valueOf(string(json,"destination").toUpperCase(Locale.ROOT)));
   }
   private static void warn(List<String> warnings,String message){if(warnings.size()<31)warnings.add(ResearchLeads.clean(message,192));else if(warnings.size()==31)warnings.add("Additional research-lead diagnostics omitted by the safety limit.");}
   public static Catalog compile(Map<ResourceLocation,JsonElement> input){
      Map<ResourceLocation,ResearchLeads.Definition> definitions=new TreeMap<>();List<String> warnings=new ArrayList<>();int files=0;
      for(var entry:input.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()){
         if(files++>=MAX_FILES){warn(warnings,"Research-lead file limit reached; remaining files ignored.");break;}
         try{var definition=parse(entry.getKey(),entry.getValue().getAsJsonObject());if(definitions.size()>=MAX_DEFS){warn(warnings,"Research-lead catalog limit reached; ignored "+entry.getKey());continue;}definitions.put(definition.id(),definition);}
         catch(RuntimeException invalid){warn(warnings,"Ignored research lead "+entry.getKey()+": "+invalid.getMessage());}
      }return new Catalog(definitions,warnings);
   }
   @Override protected void apply(Map<ResourceLocation,JsonElement> input,ResourceManager manager,ProfilerFiller profiler){var next=compile(input);catalog=next;for(String warning:next.warnings())LogUtils.getLogger().warn("{}",warning);}
}
