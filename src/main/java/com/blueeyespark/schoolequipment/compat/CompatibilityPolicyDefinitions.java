package com.blueeyespark.schoolequipment.compat;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

/** Datapack-authored, descriptive compatibility rules. These policies never mutate another mod. */
public final class CompatibilityPolicyDefinitions extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER=LogUtils.getLogger();
   private static final int MAX_POLICIES=256,MAX_LIST=32,MAX_TEXT=384;
   public static final CompatibilityPolicyDefinitions INSTANCE=new CompatibilityPolicyDefinitions();
   private volatile Map<ResourceLocation,Policy> policies=Map.of();

   public record Policy(ResourceLocation id,CompatibilityConflictEngine.Domain domain,
                        CompatibilityConflictEngine.Severity severity,CompatibilityConflictEngine.Status status,
                        String subject,List<CompatibilityConflictEngine.Owner> owners,List<String> evidence,
                        String decision,String playerImpact,List<String> requiredMods,List<String> excludedMods){
      public Policy { owners=List.copyOf(owners);evidence=List.copyOf(evidence);requiredMods=List.copyOf(requiredMods);excludedMods=List.copyOf(excludedMods); }
      public boolean active(){return requiredMods.stream().allMatch(ModList.get()::isLoaded)&&excludedMods.stream().noneMatch(ModList.get()::isLoaded);}
      CompatibilityConflictEngine.Conflict conflict(){return new CompatibilityConflictEngine.Conflict(id.toString(),domain,severity,status,subject,owners,evidence,decision,playerImpact);}
   }

   private CompatibilityPolicyDefinitions(){super(new Gson(),"arcane_horizons/compatibility_policy");}
   public List<Policy> active(){return policies.values().stream().filter(Policy::active).toList();}
   public Map<ResourceLocation,Policy> all(){return policies;}

   @Override protected void apply(Map<ResourceLocation,JsonElement> input,ResourceManager resources,ProfilerFiller profiler){
      Map<ResourceLocation,Policy> next=new LinkedHashMap<>();
      input.entrySet().stream().sorted(Map.Entry.comparingByKey()).limit(MAX_POLICIES).forEach(entry->{
         try{next.put(entry.getKey(),parse(entry.getKey(),GsonHelper.convertToJsonObject(entry.getValue(),"compatibility policy")));}
         catch(RuntimeException problem){LOGGER.warn("Ignoring invalid Compatibility Observatory policy {}: {}",entry.getKey(),problem.getMessage());}
      });
      policies=Map.copyOf(next);LOGGER.info("Loaded {} datapack Compatibility Observatory policies",policies.size());
   }

   private static Policy parse(ResourceLocation id,JsonObject json){
      var domain=parseEnum(CompatibilityConflictEngine.Domain.class,GsonHelper.getAsString(json,"domain"));
      var severity=parseEnum(CompatibilityConflictEngine.Severity.class,GsonHelper.getAsString(json,"severity","notice"));
      var status=parseEnum(CompatibilityConflictEngine.Status.class,GsonHelper.getAsString(json,"status","guarded"));
      String subject=text(json,"subject",true),decision=text(json,"decision",true),impact=text(json,"player_impact",true);
      List<CompatibilityConflictEngine.Owner> owners=new ArrayList<>();
      if(json.has("owners")){
         var array=GsonHelper.getAsJsonArray(json,"owners");if(array.size()>MAX_LIST)throw new JsonParseException("owners exceeds "+MAX_LIST+" entries");
         for(JsonElement element:array){JsonObject owner=GsonHelper.convertToJsonObject(element,"owner");String mod=text(owner,"mod_id",true);
            owners.add(new CompatibilityConflictEngine.Owner(mod,text(owner,"display_name",false,mod),GsonHelper.getAsBoolean(owner,"authoritative",false)));}
      }
      if(owners.isEmpty())throw new JsonParseException("at least one owner is required");
      return new Policy(id,domain,severity,status,subject,owners,strings(json,"evidence"),decision,impact,strings(json,"required_mods"),strings(json,"excluded_mods"));
   }

   private static <E extends Enum<E>> E parseEnum(Class<E> type,String raw){
      try{return Enum.valueOf(type,raw.trim().toUpperCase(Locale.ROOT).replace('-','_').replace(' ','_'));}
      catch(RuntimeException problem){throw new JsonParseException("invalid "+type.getSimpleName()+": "+raw);}
   }
   private static List<String> strings(JsonObject json,String key){
      if(!json.has(key))return List.of();var array=GsonHelper.getAsJsonArray(json,key);if(array.size()>MAX_LIST)throw new JsonParseException(key+" exceeds "+MAX_LIST+" entries");
      List<String> out=new ArrayList<>();for(JsonElement element:array){if(!element.isJsonPrimitive()||!element.getAsJsonPrimitive().isString())throw new JsonParseException(key+" entries must be strings");out.add(clean(element.getAsString()));}return out.stream().filter(s->!s.isBlank()).distinct().toList();
   }
   private static String text(JsonObject json,String key,boolean required){return text(json,key,required,"");}
   private static String text(JsonObject json,String key,boolean required,String fallback){String value=clean(GsonHelper.getAsString(json,key,fallback));if(required&&value.isBlank())throw new JsonParseException(key+" is required");return value;}
   private static String clean(String value){if(value==null)return "";String clean=value.replace('\n',' ').replace('\r',' ').trim();return clean.length()>MAX_TEXT?clean.substring(0,MAX_TEXT):clean;}
}
