package com.blueeyespark.schoolequipment.compat;
import com.google.gson.*;import java.util.*;import java.util.jar.*;import java.nio.charset.StandardCharsets;
public final class TetraLegacyModelSchemaCheck {
 static void require(boolean v,String m){if(!v)throw new IllegalStateException(m);}
 static int migrated;static final Set<String> TYPES=Set.of("static","draw_0","draw_1","draw_2","item","loaded");
 static void walk(JsonElement e,JarFile addon,JarFile tetra)throws Exception{
  if(e.isJsonObject()){
   var source=e.getAsJsonObject();JsonElement before=source.deepCopy(),result=TetraLegacyModelSchema.upgrade(source);var type=source.get("type");
   if(type!=null&&type.isJsonPrimitive()&&type.getAsJsonPrimitive().isString()&&TYPES.contains(type.getAsString())){
    String legacy=type.getAsString();require(result!=source,"Legacy model not detached");var out=result.getAsJsonObject();require(out.get("type").getAsString().equals(legacy.equals("static")?"tetra:grid_texture":"tetra:filtered_grid_texture"),"Wrong native model type");
    if(!legacy.equals("static"))require(out.get("filter").getAsString().equals(legacy),"Legacy state label lost");
    var restored=out.deepCopy();restored.addProperty("type",legacy);if(!legacy.equals("static"))restored.remove("filter");require(restored.equals(before)&&source.equals(before),"Model texture/transform/tint/context/data lost or source mutated");
    String location=source.get("location").getAsString();String[] path=location.split(":",2);String asset="assets/"+path[0]+"/textures/"+path[1]+".png";require(addon.getJarEntry(asset)!=null||tetra.getJarEntry(asset)!=null,"Original texture missing: "+asset);migrated++;
    require(TetraLegacyModelSchema.upgrade(result)==result,"Canonical model changed again");
   }else require(result==source,"Unknown/native/default model changed");
   for(var entry:source.entrySet())walk(entry.getValue(),addon,tetra);
  }else if(e.isJsonArray())for(var child:e.getAsJsonArray())walk(child,addon,tetra);
 }
 public static void main(String[] args)throws Exception{
  try(var addon=new JarFile(args[1]);var tetra=new JarFile(args[2])){var entries=addon.entries();while(entries.hasMoreElements()){var e=entries.nextElement();if(e.getName().startsWith("data/tetra/modules/")&&e.getName().endsWith(".json"))walk(JsonParser.parseString(new String(addon.getInputStream(e).readAllBytes(),StandardCharsets.UTF_8)),addon,tetra);}}
  require(migrated==22,"Incomplete original legacy model coverage: "+migrated);
  for(String text:List.of("null","12","[]","{}","{\"type\":42}","{\"type\":\"unknown:custom\"}","{\"type\":\"draw_0\",\"filter\":\"custom\"}")){JsonElement e=JsonParser.parseString(text);require(TetraLegacyModelSchema.upgrade(e)==e,"Native error/unknown/mixed-schema behavior changed");}
  require(TetraLegacyModelSchema.upgrade(null)==null,"Null changed");System.out.println("PASS: all22 original addon legacy model entries migrated losslessly; original PNG assets resolve; texture paths, transforms, colors, state labels and other fields retained; private-copy isolation/idempotence/native/unknown/malformed/mixed-schema fallbacks pass. Optional Ars item classes are absent from this pack and not gameplay-certified.");
 }
}
