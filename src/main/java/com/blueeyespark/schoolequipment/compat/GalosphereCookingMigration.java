package com.blueeyespark.schoolequipment.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Predicate;

/** Narrow migration matching Galosphere's own silver-to-palladium item remap. */
public final class GalosphereCookingMigration {
   private GalosphereCookingMigration() {}

   public static JsonElement migrate(String recipeId, JsonElement input, Predicate<String> registered) {
      String type;
      if ("create:blasting/silver_ingot_compat_galosphere".equals(recipeId)) type = "minecraft:blasting";
      else if ("create:smelting/silver_ingot_compat_galosphere".equals(recipeId)) type = "minecraft:smelting";
      else return input;
      if (input == null || !input.isJsonObject()) return input;
      JsonObject recipe = input.getAsJsonObject();
      if (!type.equals(text(recipe.get("type"))) || !"galosphere:silver_ingot".equals(text(recipe.get("result")))) return input;
      JsonElement ingredient = recipe.get("ingredient");
      if (ingredient == null || !ingredient.isJsonObject()
            || ingredient.getAsJsonObject().size() != 1
            || !"create:crushed_raw_silver".equals(text(ingredient.getAsJsonObject().get("item")))) return input;
      if (registered.test("galosphere:silver_ingot") || !registered.test("galosphere:palladium_ingot")
            || !registered.test("create:crushed_raw_silver")) return input;
      JsonObject migrated = recipe.deepCopy();
      migrated.addProperty("result", "galosphere:palladium_ingot");
      return migrated;
   }

   private static String text(JsonElement element) {
      return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()
            ? element.getAsString() : "";
   }
}
