package com.blueeyespark.schoolequipment.grimoire;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import java.util.*;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

/** Display-only server datapack guidance. Never executes commands or changes native availability. */
public final class AcquisitionHintDefinitions extends SimpleJsonResourceReloadListener {
   public static final int MAX_ENTRIES=256, MAX_PER_ITEM=6, MAX_FILES=1024, MAX_REQUIRES=8;
   public enum Kind { GUIDE, RESEARCH, EXPLORATION, LOOT, TRADE }
   public record Hint(ResourceLocation source,ResourceLocation item,Kind kind,String title,String text,List<String> requires){
      public Hint {
         if(source==null || item==null || source.getPath().isEmpty() || item.getPath().isEmpty() || source.toString().length()>192 || item.toString().length()>192 || kind==null)throw new IllegalArgumentException("Invalid hint reference");
         validateText(title,64);validateText(text,384);requires=List.copyOf(requires);
         if(requires.size()>MAX_REQUIRES || new HashSet<>(requires).size()!=requires.size())throw new IllegalArgumentException("Invalid required mod count");
         for(String mod:requires)if(!mod.matches("[a-z][a-z0-9_]{1,63}"))throw new IllegalArgumentException("Invalid required mod ID");
      }
   }
   public record Catalog(Map<ResourceLocation,List<Hint>> byItem,List<String> warnings){
      public Catalog {Map<ResourceLocation,List<Hint>> copy=new HashMap<>();byItem.forEach((id,hints)->copy.put(id,List.copyOf(hints)));byItem=Map.copyOf(copy);warnings=List.copyOf(warnings);}
      public List<String> lines(ResourceLocation item,Predicate<String> loaded){
         List<String> lines=new ArrayList<>();
         for(var hint:byItem.getOrDefault(item,List.of())){
            if(!hint.requires().stream().allMatch(loaded))continue;
            if(lines.isEmpty())lines.add("PACK-AUTHOR GUIDANCE: descriptive hints, not verified availability. Native progression and acquisition rules still apply.");
            lines.add("AUTHOR "+hint.kind()+": "+hint.title()+" | source "+hint.source());lines.add(hint.text());
         }return List.copyOf(lines);
      }
   }
   public static final AcquisitionHintDefinitions INSTANCE=new AcquisitionHintDefinitions();
   private volatile Catalog catalog=new Catalog(Map.of(),List.of());
   private AcquisitionHintDefinitions(){super(new Gson(),"arcane_horizons/acquisition_hints");}
   public List<String> lines(ResourceLocation item,Predicate<String> loaded){return catalog.lines(item,loaded);}
   private static void validateText(String text,int max){
      if(text==null || text.isBlank() || text.length()>max || text.codePoints().anyMatch(c->Character.isISOControl(c) || Character.getType(c)==Character.FORMAT || c==167))
         throw new IllegalArgumentException("Invalid hint text bounds/control characters");
   }
   private static String string(JsonObject json,String key){
      var value=json.get(key);
      if(value==null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString())throw new IllegalArgumentException("Hint fields must use strings");
      return value.getAsString();
   }
   public static Hint parse(ResourceLocation source,JsonObject json){
      for(String key:json.keySet())if(!Set.of("item","kind","title","text","requires").contains(key))throw new IllegalArgumentException("Unsupported acquisition hint field");
      var item=ResourceLocation.tryParse(string(json,"item"));
      Kind kind=json.has("kind")?Kind.valueOf(string(json,"kind").toUpperCase(Locale.ROOT)):Kind.GUIDE;
      List<String> requires=new ArrayList<>();
      if(json.has("requires")){
         if(!json.get("requires").isJsonArray())throw new IllegalArgumentException("Required mods must be an array");
         var values=json.getAsJsonArray("requires");if(values.size()>MAX_REQUIRES)throw new IllegalArgumentException("Required mod limit");
         for(var value:values){if(!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString())throw new IllegalArgumentException("Required mod IDs must be strings");requires.add(value.getAsString());}
      }
      return new Hint(source,item,kind,string(json,"title"),string(json,"text"),requires);
   }
   private static void warn(List<String> warnings,String message){
      if(warnings.size()<31)warnings.add(message.length()>512?message.substring(0,509)+"...":message);
      else if(warnings.size()==31)warnings.add("Additional acquisition-hint diagnostics omitted by the safety limit.");
   }
   /** Pure compile supports isolated validation without changing the live singleton during tests. */
   public static Catalog compile(Map<ResourceLocation,JsonElement> input){
      Map<ResourceLocation,List<Hint>> byItem=new HashMap<>();List<String> warnings=new ArrayList<>();int files=0,total=0;
      for(var entry:input.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()){
         if(files++>=MAX_FILES){warn(warnings,"Acquisition-hint input-file limit reached; remaining entries ignored.");break;}
         try{
            var hint=parse(entry.getKey(),entry.getValue().getAsJsonObject());
            if(total>=MAX_ENTRIES){warn(warnings,"Acquisition-hint catalog limit reached; ignored "+entry.getKey());continue;}
            var hints=byItem.computeIfAbsent(hint.item(),key->new ArrayList<>());
            if(hints.size()>=MAX_PER_ITEM){warn(warnings,"Acquisition-hint per-item limit reached; ignored "+entry.getKey());continue;}
            hints.add(hint);total++;
         }catch(RuntimeException invalid){warn(warnings,"Ignored acquisition hint "+entry.getKey()+": "+invalid.getMessage());}
      }return new Catalog(byItem,warnings);
   }
   @Override protected void apply(Map<ResourceLocation,JsonElement> input,ResourceManager manager,ProfilerFiller profiler){
      var next=compile(input);catalog=next;
      for(String warning:next.warnings())LogUtils.getLogger().warn("{}",warning);
   }
}
