import com.blueeyespark.schoolequipment.compat.GalosphereCookingMigration;
import com.google.gson.*;
import java.util.*;

public class GalosphereCookingMigrationCheck {
   static int checks;
   static final String ID="create:smelting/silver_ingot_compat_galosphere";
   static final Set<String> CURRENT=Set.of("galosphere:palladium_ingot","create:crushed_raw_silver");
   static JsonObject recipe(){return JsonParser.parseString("{\"type\":\"minecraft:smelting\",\"ingredient\":{\"item\":\"create:crushed_raw_silver\"},\"result\":\"galosphere:silver_ingot\",\"cookingtime\":200,\"experience\":0.1,\"conditions\":[{\"type\":\"forge:mod_loaded\",\"modid\":\"galosphere\"}]}").getAsJsonObject();}
   static void check(boolean ok,String reason){checks++;if(!ok)throw new AssertionError(reason);}
   static void unchanged(String id,JsonElement value,Set<String> items){check(GalosphereCookingMigration.migrate(id,value,items::contains)==value,"Unexpected recipe rewrite: "+id);}
   public static void main(String[] args){
      JsonObject original=recipe(),before=original.deepCopy();
      JsonElement result=GalosphereCookingMigration.migrate(ID,original,CURRENT::contains);
      check(result!=original&&result.getAsJsonObject().get("result").getAsString().equals("galosphere:palladium_ingot"),"Missing current migration");
      check(original.equals(before),"Mutated resource input");
      JsonObject expected=before.deepCopy();expected.addProperty("result","galosphere:palladium_ingot");check(expected.equals(result),"Changed conditions, inputs or output amounts");
      unchanged(ID,result,CURRENT);
      unchanged(ID,original,Set.of());
      unchanged(ID,original,Set.of("galosphere:palladium_ingot"));
      unchanged(ID,original,Set.of("galosphere:silver_ingot","galosphere:palladium_ingot","create:crushed_raw_silver"));
      unchanged("other:smelting/silver_ingot_compat_galosphere",original,CURRENT);
      unchanged(ID,JsonNull.INSTANCE,CURRENT);unchanged(ID,new JsonArray(),CURRENT);
      for(String field:List.of("result","type","ingredient")){
         JsonObject changed=recipe();changed.add(field,new JsonArray());unchanged(ID,changed,CURRENT);
      }
      JsonObject custom=recipe();custom.getAsJsonObject("ingredient").addProperty("custom","data");unchanged(ID,custom,CURRENT);
      JsonObject other=recipe();other.addProperty("result","another:ingot");unchanged(ID,other,CURRENT);
      JsonObject blast=recipe();blast.addProperty("type","minecraft:blasting");blast.addProperty("cookingtime",100);
      check(GalosphereCookingMigration.migrate("create:blasting/silver_ingot_compat_galosphere",blast,CURRENT::contains)!=blast,"Blasting not migrated");
      unchanged(ID,blast,CURRENT);
      System.out.println("PASS "+checks+" Galosphere migration checks");
   }
}
