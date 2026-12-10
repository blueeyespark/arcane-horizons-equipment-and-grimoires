package com.blueeyespark.schoolequipment.storage;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A persistent, owner-isolated furnace. No virtual block is placed or ticked in the world. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID)
public final class BookFurnaces extends SavedData {
   public static final String NAME="arcane_horizons_book_furnaces";
   public final class Hearth extends SimpleContainer {
      private int burn,burnTotal,cook,cookTotal=200;private float experience;private String recipe="";private final Set<String> completed=new LinkedHashSet<>();
      Hearth(){super(3);}
      @Override public void setChanged(){super.setChanged();BookFurnaces.this.setDirty();}
      public int burnPercent(){return burnTotal==0?0:(int)((long)burn*100/burnTotal);}
      public int cookPercent(){return (int)((long)cook*100/cookTotal);}
      public float experience(){return experience;}
   }
   private final Map<UUID,Hearth> owners=new LinkedHashMap<>();private CompoundTag preserved;
   public static BookFurnaces get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(BookFurnaces::load,BookFurnaces::new,NAME);}
   public boolean readOnly(){return preserved!=null;}
   public Hearth hearth(UUID owner){if(readOnly()||owner==null||owner.equals(new UUID(0,0)))return null;var h=owners.get(owner);if(h==null&&owners.size()<BookVaults.MAX_OWNERS){h=new Hearth();owners.put(owner,h);setDirty();}return h;}
   public static int fuel(ItemStack stack){try{return stack.isEmpty()?0:Math.max(0,Math.min(120000,ForgeHooks.getBurnTime(stack,RecipeType.SMELTING)));}catch(RuntimeException|LinkageError bad){return 0;}}
   public void tick(ServerLevel level){if(readOnly())return;for(var hearth:owners.values())tick(level,hearth);}
   private void tick(ServerLevel level,Hearth h){
      if(h.burn==0&&h.getItem(0).isEmpty())return;
      try{
         var recipe=level.getRecipeManager().getRecipeFor(RecipeType.SMELTING,h,level).orElse(null);ItemStack result=recipe==null?ItemStack.EMPTY:recipe.assemble(h,level.registryAccess());var output=h.getItem(2);
         boolean fits=recipe!=null&&Float.isFinite(recipe.getExperience())&&recipe.getExperience()>=0&&BookVaults.storable(result)&&result.isItemEnabled(level.enabledFeatures())&&h.experience+recipe.getExperience()<=1_000_000&&(h.completed.size()<256||h.completed.contains(recipe.getId().toString()))
            &&(output.isEmpty()||ItemStack.isSameItemSameTags(output,result))&&output.getCount()+result.getCount()<=result.getMaxStackSize();
         String id=recipe==null?"":recipe.getId().toString();if(!id.equals(h.recipe)){h.recipe=id;h.cook=0;}
         h.cookTotal=recipe==null?200:Math.max(1,Math.min(12000,recipe.getCookingTime()));
         if(h.burn>0)h.burn--;
         if(h.burn==0&&fits){var fuel=h.getItem(1);int ticks=fuel(fuel);if(ticks>0){var rest=fuel.getCraftingRemainingItem();if(rest.isEmpty()||fuel.getCount()==1&&BookVaults.storable(rest)){var next=fuel.copy();next.shrink(1);h.setItem(1,next.isEmpty()?rest:next);h.burn=h.burnTotal=ticks;}}}
         if(h.burn>0&&fits){if(++h.cook>=h.cookTotal){h.getItem(0).shrink(1);h.setItem(2,output.isEmpty()?result.copy():output.copyWithCount(output.getCount()+result.getCount()));h.experience+=recipe.getExperience();h.completed.add(recipe.getId().toString());h.cook=0;}}
         else h.cook=Math.max(0,h.cook-2);setDirty();
      }catch(RuntimeException|LinkageError unsupported){/* Keep all actual input/output stacks on unsupported providers. */}
   }
   public void completeOutput(UUID owner,ServerPlayer player,ItemStack taken){
      if(taken.isEmpty()||!owner.equals(player.getUUID()))return;
      taken.onCraftedBy(player.level(),player,taken.getCount());claimExperience(owner,player);
      net.minecraftforge.event.ForgeEventFactory.firePlayerSmeltedEvent(player,taken);
   }
   public void claimExperience(UUID owner,ServerPlayer player){var h=owners.get(owner);if(h==null||readOnly()||!owner.equals(player.getUUID()))return;int xp=(int)h.experience;if(player.getRandom().nextFloat()<h.experience-xp)xp++;h.experience=0;var recipes=new ArrayList<Recipe<?>>();for(var id:h.completed)player.level().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(id)).ifPresent(recipes::add);h.completed.clear();player.awardRecipes(recipes);setDirty();if(xp>0)BookExperience.award(player,xp);}
   @SubscribeEvent public static void serverTick(TickEvent.ServerTickEvent event){if(event.phase==TickEvent.Phase.END){var level=event.getServer().overworld();var data=level.getDataStorage().get(BookFurnaces::load,NAME);if(data!=null)data.tick(level);}}
   @Override public CompoundTag save(CompoundTag tag){if(readOnly())return preserved.copy();tag.putInt("Version",1);var rows=new ListTag();for(var e:owners.entrySet()){var row=new CompoundTag();var h=e.getValue();row.putUUID("Owner",e.getKey());row.putInt("Burn",h.burn);row.putInt("BurnTotal",h.burnTotal);row.putInt("Cook",h.cook);row.putInt("CookTotal",h.cookTotal);row.putFloat("Experience",h.experience);row.putString("Recipe",h.recipe);var completed=new ListTag();for(var id:h.completed)completed.add(StringTag.valueOf(id));row.put("Completed",completed);var items=new ListTag();for(int i=0;i<3;i++){var stack=h.getItem(i);if(stack.isEmpty())continue;if(!BookVaults.storable(stack))throw new IllegalStateException("Furnace item cannot be retained safely");var item=new CompoundTag();item.putInt("Slot",i);item.put("Stack",stack.save(new CompoundTag()));items.add(item);}row.put("Items",items);rows.add(row);}tag.put("Owners",rows);return tag;}
   public static BookFurnaces load(CompoundTag root){var data=new BookFurnaces();try{
      if(!root.getAllKeys().equals(Set.of("Version","Owners"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=1||!(root.get("Owners") instanceof ListTag rows)||rows.size()>BookVaults.MAX_OWNERS||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();
      for(var raw:rows){var row=(CompoundTag)raw;if(!row.getAllKeys().equals(Set.of("Owner","Burn","BurnTotal","Cook","CookTotal","Experience","Recipe","Completed","Items"))||!row.hasUUID("Owner"))throw new IllegalArgumentException();for(var key:List.of("Burn","BurnTotal","Cook","CookTotal"))if(!row.contains(key,Tag.TAG_INT))throw new IllegalArgumentException();if(!row.contains("Experience",Tag.TAG_FLOAT)||!row.contains("Recipe",Tag.TAG_STRING))throw new IllegalArgumentException();var owner=row.getUUID("Owner");if(owner.equals(new UUID(0,0))||data.owners.containsKey(owner))throw new IllegalArgumentException();var h=data.hearth(owner);h.burn=row.getInt("Burn");h.burnTotal=row.getInt("BurnTotal");h.cook=row.getInt("Cook");h.cookTotal=row.getInt("CookTotal");h.experience=row.getFloat("Experience");h.recipe=row.getString("Recipe");if(h.burn<0||h.burnTotal<0||h.burn>h.burnTotal||h.burnTotal>120000||h.cook<0||h.cookTotal<1||h.cookTotal>12000||h.cook>=h.cookTotal||!Float.isFinite(h.experience)||h.experience<0||h.experience>1_000_000||h.recipe.length()>256)throw new IllegalArgumentException();
         if(!(row.get("Completed") instanceof ListTag completed)||completed.size()>256||!completed.isEmpty()&&completed.getElementType()!=Tag.TAG_STRING)throw new IllegalArgumentException();for(var value:completed){String id=value.getAsString();if(id.length()>256||net.minecraft.resources.ResourceLocation.tryParse(id)==null||!h.completed.add(id))throw new IllegalArgumentException();}
         if(!(row.get("Items") instanceof ListTag items)||items.size()>3||!items.isEmpty()&&items.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();var seen=new HashSet<Integer>();for(var item:items){var entry=(CompoundTag)item;if(!entry.getAllKeys().equals(Set.of("Slot","Stack"))||!entry.contains("Slot",Tag.TAG_INT)||!entry.contains("Stack",Tag.TAG_COMPOUND))throw new IllegalArgumentException();int slot=entry.getInt("Slot");var stack=ItemStack.of(entry.getCompound("Stack"));if(slot<0||slot>2||!seen.add(slot)||!BookVaults.storable(stack))throw new IllegalArgumentException();h.setItem(slot,stack);}
      }
   }catch(RuntimeException|LinkageError bad){data.owners.clear();data.preserved=root.copy();}return data;}
}
