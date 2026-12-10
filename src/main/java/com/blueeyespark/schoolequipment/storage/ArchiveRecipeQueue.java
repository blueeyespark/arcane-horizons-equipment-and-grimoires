package com.blueeyespark.schoolequipment.storage;
import net.minecraft.resources.ResourceLocation;
/** One intent survives browser screen reinitialization and waits for view/access acknowledgements. */
public final class ArchiveRecipeQueue {
 public record Intent(ResourceLocation recipe,boolean maximum,boolean recovery){}
 private Intent pending;private int age;private boolean expired;
 public boolean offer(ResourceLocation recipe,boolean maximum){return offer(recipe,maximum,false);}
 public boolean offer(ResourceLocation recipe,boolean maximum,boolean recovery){if(pending!=null||recipe==null||recipe.toString().length()>64)return false;pending=new Intent(recipe,maximum,recovery);age=0;expired=false;return true;}
 public boolean pending(){return pending!=null;}public boolean consumeExpired(){boolean value=expired;expired=false;return value;}
 public Intent tick(boolean ready){if(pending==null)return null;if(++age>200){pending=null;expired=true;return null;}if(!ready)return null;var intent=pending;pending=null;return intent;}
}
