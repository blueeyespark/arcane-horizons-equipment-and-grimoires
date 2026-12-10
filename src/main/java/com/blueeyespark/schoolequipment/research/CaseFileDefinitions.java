package com.blueeyespark.schoolequipment.research;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

/** Bounded declarative investigations. Author files cannot execute commands, grant items or invent evidence. */
public final class CaseFileDefinitions extends SimpleJsonResourceReloadListener{
   public static final int MAX_FILES=128,MAX_WARNINGS=32;
   public record Catalog(Map<ResourceLocation,ArcaneCaseFiles.Definition> definitions,List<String> warnings){
      public Catalog{definitions=Collections.unmodifiableMap(new TreeMap<>(definitions));warnings=List.copyOf(warnings);}
   }
   public static final CaseFileDefinitions INSTANCE=new CaseFileDefinitions();
   private volatile Catalog catalog=new Catalog(ArcaneCaseFiles.builtins(),List.of());
   private CaseFileDefinitions(){super(new Gson(),"arcane_horizons/case_files");}
   public Map<ResourceLocation,ArcaneCaseFiles.Definition> all(){return catalog.definitions();}
   public List<String> warnings(){return catalog.warnings();}
   private static String string(JsonObject json,String key){
      var value=json.get(key);if(value==null||!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isString())throw new IllegalArgumentException("Case text fields must be strings");return value.getAsString();
   }
   private static int integer(JsonObject json,String key,int fallback){
      if(!json.has(key))return fallback;var value=json.get(key);
      if(!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isNumber())throw new IllegalArgumentException("Case counts and revision must be integers");return value.getAsBigDecimal().intValueExact();
   }
   private static void fields(JsonObject json,Set<String> allowed){for(var key:json.keySet())if(!allowed.contains(key))throw new IllegalArgumentException("Unknown case field");}
   public static ArcaneCaseFiles.Definition parse(ResourceLocation id,JsonObject json){
      fields(json,Set.of("title","question","revision","steps"));var value=json.get("steps");
      if(value==null||!value.isJsonArray()||value.getAsJsonArray().size()<1||value.getAsJsonArray().size()>4)throw new IllegalArgumentException("Cases require one to four ordered evidence steps");
      var steps=new ArrayList<ArcaneCaseFiles.Step>();
      for(var element:value.getAsJsonArray()){
         if(!element.isJsonObject())throw new IllegalArgumentException("Case evidence step must be an object");var row=element.getAsJsonObject();
         fields(row,Set.of("kind","subject","target","instruction"));var kind=ArcaneCaseFiles.Kind.valueOf(string(row,"kind").toUpperCase(Locale.ROOT));
         String subject=row.has("subject")?string(row,"subject"):"";
         steps.add(new ArcaneCaseFiles.Step(kind,subject,integer(row,"target",1),string(row,"instruction")));
      }
      return new ArcaneCaseFiles.Definition(id,string(json,"title"),string(json,"question"),integer(json,"revision",1),steps);
   }
   private static void warn(List<String> warnings,String message){
      if(warnings.size()<MAX_WARNINGS-1)warnings.add(ResearchLeads.clean(message,192));
      else if(warnings.size()==MAX_WARNINGS-1)warnings.add("Additional case-file diagnostics omitted by the safety limit.");
   }
   public static Catalog compile(Map<ResourceLocation,JsonElement> input){
      var builtins=ArcaneCaseFiles.builtins();Map<ResourceLocation,ArcaneCaseFiles.Definition> next=new TreeMap<>(builtins);var warnings=new ArrayList<String>();int scanned=0;
      for(var entry:input.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()){
         if(scanned++>=MAX_FILES){warn(warnings,"Case-file input bound reached; remaining files ignored.");break;}
         try{
            if(builtins.containsKey(entry.getKey()))throw new IllegalArgumentException("Reserved built-in case cannot be overridden");
            var definition=parse(entry.getKey(),entry.getValue().getAsJsonObject());
            if(next.size()>=ArcaneCaseFiles.MAX_CASES){warn(warnings,"Case-file catalog bound reached; ignored "+entry.getKey());continue;}
            next.put(definition.id(),definition);
         }catch(RuntimeException invalid){warn(warnings,"Ignored case file "+entry.getKey()+": "+invalid.getMessage());}
      }
      return new Catalog(next,warnings);
   }
   @Override protected void apply(Map<ResourceLocation,JsonElement> input,ResourceManager manager,ProfilerFiller profiler){
      var next=compile(input);catalog=next;for(var warning:next.warnings())LogUtils.getLogger().warn("{}",warning);
   }
}
