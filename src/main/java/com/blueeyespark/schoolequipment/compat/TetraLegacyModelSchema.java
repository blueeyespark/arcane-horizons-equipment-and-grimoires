package com.blueeyespark.schoolequipment.compat;

import com.google.gson.JsonElement;
import java.util.Set;

/** Translate legacy model discriminators; native Tetra still parses every model field. */
public final class TetraLegacyModelSchema {
 private static final Set<String> STATES=Set.of("draw_0","draw_1","draw_2","item","loaded");
 private TetraLegacyModelSchema(){}
 public static JsonElement upgrade(JsonElement input){
  if(input==null||!input.isJsonObject())return input;
  var source=input.getAsJsonObject();var type=source.get("type");
  if(type==null||!type.isJsonPrimitive()||!type.getAsJsonPrimitive().isString())return input;
  String legacy=type.getAsString();boolean fixed=legacy.equals("static");
  if(!fixed&&!STATES.contains(legacy))return input;
  // Mixed schemas are left to the native error path; never overwrite an explicit filter.
  if(!fixed&&source.has("filter"))return input;
  var copy=source.deepCopy();copy.addProperty("type",fixed?"tetra:grid_texture":"tetra:filtered_grid_texture");
  if(!fixed)copy.addProperty("filter",legacy);
  return copy;
 }
}
