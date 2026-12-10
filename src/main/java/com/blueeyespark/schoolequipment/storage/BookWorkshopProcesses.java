package com.blueeyespark.schoolequipment.storage;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import java.util.*;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Owner-isolated processing. No synthetic block entities can write to the player's world. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID)
public final class BookWorkshopProcesses extends SavedData {
   public static final String NAME="arcane_horizons_workshop_processes";
   public final class State extends SimpleContainer {
      public final BookStation station;
      private int burn,burnTotal,progress,duration=200,credits;private float experience;
      private String recipe="";private ItemStack ingredient=ItemStack.EMPTY;
      private final Set<String> completed=new LinkedHashSet<>();
      State(BookStation station){super(5);this.station=station;}
      @Override public void setChanged(){super.setChanged();BookWorkshopProcesses.this.setDirty();}
      public int progress(){return progress;}public int duration(){return duration;}public int credits(){return credits;}
      public ContainerData data(){return new ContainerData(){
         public int get(int i){return station==BookStation.BREWING?(i==0?progress:credits):switch(i){case 0->burnTotal>32767?(int)((long)burn*32767/burnTotal):burn;case 1->Math.min(32767,burnTotal);case 2->progress;case 3->duration;default->0;};}
         public void set(int i,int v){}public int getCount(){return station==BookStation.BREWING?2:4;}
      };}
      public void claimExperience(ServerPlayer player){int xp=(int)experience;if(player.getRandom().nextFloat()<experience-xp)xp++;experience=0;var recipes=new ArrayList<Recipe<?>>();for(var id:completed)player.level().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(id)).ifPresent(recipes::add);completed.clear();player.awardRecipes(recipes);if(xp>0)BookExperience.award(player,xp);setChanged();}
   }
   private final Map<UUID,EnumMap<BookStation,State>> owners=new LinkedHashMap<>();private CompoundTag preserved;
   public static BookWorkshopProcesses get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(BookWorkshopProcesses::load,BookWorkshopProcesses::new,NAME);}
   public boolean readOnly(){return preserved!=null;}
   public State state(UUID owner,BookStation station){if(readOnly()||owner==null||owner.equals(new UUID(0,0))||station.ordinal()<3)return null;var rows=owners.get(owner);if(rows==null){if(owners.size()>=BookVaults.MAX_OWNERS)return null;rows=new EnumMap<>(BookStation.class);owners.put(owner,rows);}var result=rows.get(station);if(result==null){result=new State(station);rows.put(station,result);setDirty();}return result;}
   public void tick(ServerLevel level){if(readOnly())return;for(var rows:owners.values())for(var state:rows.values())try{switch(state.station){case BREWING->brew(state);case COMPOSTER->compost(level,state);default->cook(level,state);}}catch(RuntimeException|LinkageError unavailable){/* Provider failure keeps the real stacks for inspection. */}}
   private static boolean fits(ItemStack old,ItemStack result){return !result.isEmpty()&&BookVaults.storable(result)&&(old.isEmpty()||ItemStack.isSameItemSameTags(old,result))&&old.getCount()+result.getCount()<=result.getMaxStackSize();}
   private void cook(ServerLevel level,State s){
      if(s.getItem(0).isEmpty()&&s.burn==0&&s.progress==0)return;
      RecipeType<? extends AbstractCookingRecipe> type=s.station==BookStation.BLAST_FURNACE?RecipeType.BLASTING:s.station==BookStation.SMOKER?RecipeType.SMOKING:RecipeType.CAMPFIRE_COOKING;
      var recipe=level.getRecipeManager().getRecipeFor(type,s,level).orElse(null);var result=recipe==null?ItemStack.EMPTY:recipe.assemble(s,level.registryAccess());int out=s.station==BookStation.CAMPFIRE?4:2;
      boolean ready=recipe!=null&&result.isItemEnabled(level.enabledFeatures())&&fits(s.getItem(out),result)&&Float.isFinite(recipe.getExperience())&&recipe.getExperience()>=0&&s.experience+recipe.getExperience()<=1_000_000&&(s.completed.size()<256||s.completed.contains(recipe.getId().toString()));
      String id=recipe==null?"":recipe.getId().toString();if(!id.equals(s.recipe)){s.recipe=id;s.progress=0;}
      s.duration=recipe==null?200:Math.max(1,Math.min(12000,recipe.getCookingTime()));if(s.burn>0)s.burn--;
      if(s.burn==0&&ready&&s.station!=BookStation.CAMPFIRE){var fuel=s.getItem(1);int ticks=Math.max(0,Math.min(120000,net.minecraftforge.common.ForgeHooks.getBurnTime(fuel,type)))/2;var rest=fuel.getCraftingRemainingItem();if(ticks>0&&(rest.isEmpty()||fuel.getCount()==1&&BookVaults.storable(rest))){var next=fuel.copy();next.shrink(1);s.setItem(1,next.isEmpty()?rest:next);s.burn=s.burnTotal=ticks;}}
      if(ready&&(s.burn>0||s.station==BookStation.CAMPFIRE)){if(++s.progress>=s.duration){var output=s.getItem(out);s.getItem(0).shrink(1);s.setItem(out,output.isEmpty()?result.copy():output.copyWithCount(output.getCount()+result.getCount()));if(s.station!=BookStation.CAMPFIRE){s.experience+=recipe.getExperience();s.completed.add(id);}s.progress=0;}}else s.progress=Math.max(0,s.progress-2);s.setChanged();
   }
   private void brew(State s){
      var items=NonNullList.withSize(5,ItemStack.EMPTY);for(int i=0;i<5;i++)items.set(i,s.getItem(i).copy());var input=items.get(3);
      boolean ready=!input.isEmpty()&&net.minecraftforge.common.brewing.BrewingRecipeRegistry.canBrew(items,input,new int[]{0,1,2});
      if(s.progress==0&&!ready)return;
      if(s.progress>0){if(!ready||!ItemStack.isSameItemSameTags(input,s.ingredient)){s.progress=0;s.ingredient=ItemStack.EMPTY;s.setChanged();return;}if(--s.progress==0){
         // Hooks operate on isolated copies, so cancellation or unsafe output cannot partly debit real inputs.
         if(net.minecraftforge.event.ForgeEventFactory.onPotionAttemptBrew(items)){s.setChanged();return;}
         input=items.get(3);var rest=input.getCraftingRemainingItem();if(!rest.isEmpty()&&input.getCount()!=1){s.setChanged();return;}
         net.minecraftforge.common.brewing.BrewingRecipeRegistry.brewPotions(items,input,new int[]{0,1,2});net.minecraftforge.event.ForgeEventFactory.onPotionBrewed(items);input.shrink(1);items.set(3,input.isEmpty()?rest:input);
         for(var stack:items)if(!stack.isEmpty()&&!BookVaults.storable(stack)){s.setChanged();return;}
         for(int i=0;i<5;i++)s.setItem(i,items.get(i).copy());s.ingredient=ItemStack.EMPTY;
      }}else if(ready){if(s.credits==0&&s.getItem(4).is(Items.BLAZE_POWDER)){s.getItem(4).shrink(1);s.credits=20;}if(s.credits>0){s.credits--;s.progress=400;s.ingredient=input.copyWithCount(1);}}
      s.setChanged();
   }
   private void compost(ServerLevel level,State s){
      if(s.credits>=7){s.duration=20;if(++s.progress>=20&&fits(s.getItem(4),new ItemStack(Items.BONE_MEAL))){s.setItem(4,new ItemStack(Items.BONE_MEAL,s.getItem(4).getCount()+1));s.credits=0;s.progress=0;}else s.progress=Math.min(s.progress,20);s.setChanged();return;}
      var input=s.getItem(0);float chance=ComposterBlock.COMPOSTABLES.getFloat(input.getItem());if(input.isEmpty()||chance<=0||!Float.isFinite(chance))return;
      input.shrink(1);if(s.credits==0||level.random.nextDouble()<chance)s.credits++;s.duration=s.credits>=7?20:7;s.progress=s.credits>=7?0:s.credits;s.setChanged();
   }
   @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event){if(event.phase==TickEvent.Phase.END){var level=event.getServer().overworld();var data=level.getDataStorage().get(BookWorkshopProcesses::load,NAME);if(data!=null)data.tick(level);}}
   @Override public CompoundTag save(CompoundTag root){if(readOnly())return preserved.copy();root.putInt("Version",1);var rows=new ListTag();for(var owner:owners.entrySet())for(var s:owner.getValue().values()){
      var row=new CompoundTag();row.putUUID("Owner",owner.getKey());row.putString("Station",s.station.name());row.putInt("Burn",s.burn);row.putInt("BurnTotal",s.burnTotal);row.putInt("Progress",s.progress);row.putInt("Duration",s.duration);row.putInt("Credits",s.credits);row.putFloat("Experience",s.experience);row.putString("Recipe",s.recipe);row.put("Ingredient",s.ingredient.save(new CompoundTag()));var completed=new ListTag();for(var id:s.completed)completed.add(StringTag.valueOf(id));row.put("Completed",completed);var items=new ListTag();for(int i=0;i<5;i++){var stack=s.getItem(i);if(stack.isEmpty())continue;if(!BookVaults.storable(stack))throw new IllegalStateException("Unsafe station item");var item=new CompoundTag();item.putInt("Slot",i);item.put("Stack",stack.save(new CompoundTag()));items.add(item);}row.put("Items",items);rows.add(row);
   }root.put("Stations",rows);return root;}
   public static BookWorkshopProcesses load(CompoundTag root){var data=new BookWorkshopProcesses();try{
      if(!root.getAllKeys().equals(Set.of("Version","Stations"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=1||!(root.get("Stations") instanceof ListTag rows)||rows.size()>BookVaults.MAX_OWNERS*5||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();
      for(var raw:rows){var row=(CompoundTag)raw;if(!row.getAllKeys().equals(Set.of("Owner","Station","Burn","BurnTotal","Progress","Duration","Credits","Experience","Recipe","Ingredient","Completed","Items"))||!row.hasUUID("Owner")||!row.contains("Station",Tag.TAG_STRING)||!row.contains("Recipe",Tag.TAG_STRING)||!row.contains("Experience",Tag.TAG_FLOAT)||!row.contains("Ingredient",Tag.TAG_COMPOUND))throw new IllegalArgumentException();var owner=row.getUUID("Owner");var kind=BookStation.valueOf(row.getString("Station"));if(kind.ordinal()<3||data.owners.containsKey(owner)&&data.owners.get(owner).containsKey(kind))throw new IllegalArgumentException();var s=data.state(owner,kind);if(s==null)throw new IllegalArgumentException();for(var key:List.of("Burn","BurnTotal","Progress","Duration","Credits"))if(!row.contains(key,Tag.TAG_INT))throw new IllegalArgumentException();s.burn=row.getInt("Burn");s.burnTotal=row.getInt("BurnTotal");s.progress=row.getInt("Progress");s.duration=row.getInt("Duration");s.credits=row.getInt("Credits");s.experience=row.getFloat("Experience");s.recipe=row.getString("Recipe");s.ingredient=ItemStack.of(row.getCompound("Ingredient"));if(s.burn<0||s.burn>s.burnTotal||s.burnTotal>60000||s.duration<1||s.duration>12000||s.progress<0||s.progress>Math.max(400,s.duration)||s.credits<0||s.credits>20||!Float.isFinite(s.experience)||s.experience<0||s.experience>1_000_000||s.recipe.length()>256||!s.ingredient.isEmpty()&&!BookVaults.storable(s.ingredient))throw new IllegalArgumentException();
         if(!(row.get("Completed") instanceof ListTag completed)||completed.size()>256||!completed.isEmpty()&&completed.getElementType()!=Tag.TAG_STRING)throw new IllegalArgumentException();for(var value:completed){String id=value.getAsString();if(id.length()>256||net.minecraft.resources.ResourceLocation.tryParse(id)==null||!s.completed.add(id))throw new IllegalArgumentException();}
         if(!(row.get("Items") instanceof ListTag items)||items.size()>5||!items.isEmpty()&&items.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();var seen=new HashSet<Integer>();for(var item:items){var e=(CompoundTag)item;if(!e.getAllKeys().equals(Set.of("Slot","Stack"))||!e.contains("Slot",Tag.TAG_INT)||!e.contains("Stack",Tag.TAG_COMPOUND))throw new IllegalArgumentException();int slot=e.getInt("Slot");var stack=ItemStack.of(e.getCompound("Stack"));if(slot<0||slot>=5||!seen.add(slot)||!BookVaults.storable(stack))throw new IllegalArgumentException();s.setItem(slot,stack);}
      }
   }catch(RuntimeException|LinkageError invalid){data.owners.clear();data.preserved=root.copy();}return data;}
}
