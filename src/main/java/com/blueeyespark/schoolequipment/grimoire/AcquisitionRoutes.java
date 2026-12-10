package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

/** Read-only native recipe evidence, not a craftability solver or an alternate crafting API. */
public final class AcquisitionRoutes {
   public static final int MAX_SCAN=8192, MAX_ROUTES=4, MAX_SLOTS=18, MAX_ALTERNATIVES=6;
   private record Ref(ResourceLocation id,Recipe<?> recipe) {}
   private AcquisitionRoutes() {}
   public static int batches(int missing,int output){
      if(missing<1 || output<1)throw new IllegalArgumentException("Positive quantities required");
      return (int)(((long)missing+output-1)/output);
   }
   public static List<String> inspect(Player player,ResourceLocation item,int desired){
      if(player.level().isClientSide)throw new IllegalStateException("Acquisition reports belong to the server");
      try{
         var owned=GrimoireBuildPlans.owned(player);
         var nativeLines=describe(player.level().registryAccess(),player.level().getRecipeManager().getRecipes(),owned,item,desired);
         Map<ResourceLocation,Integer> main=new TreeMap<>();
         for(int slot=0;slot<36;slot++){var stack=player.getInventory().getItem(slot);if(!stack.isEmpty()&&!GrimoireLocator.isMaster(stack))main.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()),stack.getCount(),(a,b)->(int)Math.min(Integer.MAX_VALUE,(long)a+b));}
         int missing=Math.max(0,desired-(item==null?0:Math.max(0,owned.getOrDefault(item,0))));
         List<String> recursive;
         if(item!=null&&BuiltInRegistries.ITEM.containsKey(item)&&desired>=1&&desired<=64&&missing==0)
            recursive=List.of("RECURSIVE STATIC ACQUISITION SCENARIO", "Owned target stock already meets this goal; no additional recipe expansion. Worn items are not consumed as materials.");
         else{
            // Existing target copies already satisfy part of the goal. Keep them instead of
            // deducting them a second time from the additional-copy request or using them as inputs.
            if(item!=null)main.remove(item);
            var expanded=RecursiveAcquisitionRoutes.describe(player.level().registryAccess(),player.level().getRecipeManager().getRecipes(),main,item,missing);
            recursive=new ArrayList<>();recursive.add("Additional target copies required: "+missing+". Existing target stock is kept, not reused as ingredients.");recursive.addAll(expanded.lines());
         }
         List<String> lines=new ArrayList<>();int head=Math.min(3,nativeLines.size());lines.addAll(nativeLines.subList(0,head));lines.addAll(recursive);lines.addAll(nativeLines.subList(head,nativeLines.size()));
         List<String> shop=new ArrayList<>();
         try{GrimoireRelicShop.find(item).ifPresent(offer->shop.add("Insight Shop listing: "+offer.insightCost()+" Insight. Use FIND IN SHOP; checkout revalidates price, stock and restrictions."));}
         catch(RuntimeException | LinkageError unsafeShop){shop.add("Shop listing unavailable; registered recipe evidence above is retained.");}
         var hints=AcquisitionHintDefinitions.INSTANCE.lines(item,net.minecraftforge.fml.ModList.get()::isLoaded);
         return AcquisitionReportLines.merge(lines,hints,shop);
      }catch(RuntimeException | LinkageError unsafeProvider){return List.of("Acquisition provider data could not be inspected safely. Nothing was changed.");}
   }
   private static boolean supported(Recipe<?> recipe){
      return recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe || recipe instanceof AbstractCookingRecipe || recipe instanceof StonecutterRecipe;
   }
   public static List<String> describe(RegistryAccess access,Collection<? extends Recipe<?>> recipes,Map<ResourceLocation,Integer> owned,ResourceLocation item,int desired){
      if(item==null || !BuiltInRegistries.ITEM.containsKey(item) || desired<1 || desired>64)return List.of("Installed item and quantity 1-64 required; no route inferred.");
      int have=Math.max(0,owned.getOrDefault(item,0)), missing=Math.max(0,desired-have);
      List<String> lines=new ArrayList<>();
      lines.add("Target "+item+" | goal "+desired+" | base-ID have "+have+" | missing "+missing);
      lines.add("Registered recipe evidence only. Individual counts are NOT allocated; the separate shared-material preview assigns each unit once within the shown slots/options. No READY/craftable guarantee.");
      lines.add("NBT, custom ingredient matching, native research, stations, fuel, XP and other provider restrictions remain authoritative. No recursive crafting or recipe unlock is performed.");
      List<Ref> refs=new ArrayList<>();int scanned=0, failures=0;boolean limited=false;
      for(var recipe:recipes){
         if(scanned++>=MAX_SCAN){limited=true;break;}
         try{if(supported(recipe) && !recipe.isSpecial())refs.add(new Ref(Objects.requireNonNull(recipe.getId()),recipe));}
         catch(RuntimeException | LinkageError unsafeRecipe){failures++;}
      }
      refs.sort(Comparator.comparing(ref->ref.id().toString()));
      Set<ResourceLocation> seen=new HashSet<>();int shown=0;boolean more=false;
      for(var ref:refs){
         try{
            ItemStack output=ref.recipe().getResultItem(access).copy();
            if(output.isEmpty() || !BuiltInRegistries.ITEM.getKey(output.getItem()).equals(item) || !seen.add(ref.id()))continue;
            if(output.getCount()<1 || output.getCount()>4096){failures++;continue;}
            if(shown>=MAX_ROUTES){more=true;break;}
            var ingredients=ref.recipe().getIngredients();
            List<String> route=new ArrayList<>();int runs=missing==0?0:batches(missing,output.getCount());
            route.add("Recipe "+ref.id()+" | type "+BuiltInRegistries.RECIPE_TYPE.getKey(ref.recipe().getType())+" | output "+output.getCount()+" | batches for missing items "+runs);
            if(ref.recipe() instanceof ShapedRecipe shaped)route.add("Layout "+shaped.getWidth()+" x "+shaped.getHeight()+"; slots numbered left-to-right, top-to-bottom. Empty cells are shown.");
            else route.add("Ingredient entries follow the native recipe; shapeless entries have no fixed grid positions.");
            if(output.hasTag())route.add("Registered output carries NBT. A base-ID goal does not verify planned enchantments, upgrades or other NBT.");
            List<PlanningMaterialAllocation.Requirement> requirements=new ArrayList<>();boolean incomplete=ingredients.size()>MAX_SLOTS;
            for(int i=0;i<Math.min(MAX_SLOTS,ingredients.size());i++){
               var ingredient=ingredients.get(i);
               if(ingredient.isEmpty()){route.add("Slot "+(i+1)+": empty (no ingredient)");continue;}
               ItemStack[] alternatives=ingredient.getItems();Set<String> choices=new LinkedHashSet<>();Set<ResourceLocation> ids=new LinkedHashSet<>();
               for(int j=0;j<Math.min(MAX_ALTERNATIVES,alternatives.length);j++){
                  ItemStack sample=alternatives[j].copy();if(sample.isEmpty())continue;
                  var id=BuiltInRegistries.ITEM.getKey(sample.getItem());
                  ids.add(id);
                  choices.add(id+" [base-ID have "+Math.max(0,owned.getOrDefault(id,0))+"]");
               }
               route.add("Slot "+(i+1)+" | need "+runs+" for these batches | "+(choices.isEmpty()?"Native ingredient unresolved; verify in recipe browser":String.join(" OR ",choices))
                  +(alternatives.length>MAX_ALTERNATIVES?" | additional alternatives omitted":""));
               requirements.add(new PlanningMaterialAllocation.Requirement(List.copyOf(ids),runs));
               incomplete|=ids.isEmpty() || alternatives.length>MAX_ALTERNATIVES;
            }
            if(ingredients.size()>MAX_SLOTS)route.add("Additional ingredient entries omitted by the safety limit; this is not a complete materials list.");
            if(ingredients.isEmpty())route.add("No ingredient list exposed; do not infer free crafting.");
            if(!requirements.isEmpty()){
               var allocation=PlanningMaterialAllocation.preview(requirements,owned);
               route.add("Shared-material BASE-ID preview: allocated "+allocation.allocated()+" / "+allocation.required()+" ingredient units | unallocated "+allocation.unallocated()
                  +(incomplete?" | INCOMPLETE slots/options; unallocated units are not a definitive shortage":" | shown slots/options only")
                  +". Not native craftability; does not reserve target stock or other plans, or model container returns.");
               allocation.uses().stream().limit(MAX_ALTERNATIVES).forEach(use->route.add("Preview allocation: "+use.item()+" | assign "+use.allocated()+" of base-ID have "+use.available()));
               if(allocation.uses().size()>MAX_ALTERNATIVES)route.add("Additional allocation item details omitted; summary includes all shown-slot allocations.");
            }
            lines.addAll(route);shown++;
         }catch(RuntimeException | LinkageError unsafeRecipe){failures++;}
      }
      if(shown==0)lines.add("No supported static recipe found in the scanned entries. This does NOT mean the item is unobtainable.");
      lines.add("Scope: static shaped/shapeless crafting, cooking and stonecutting. Smithing transforms, rituals, dynamic/special recipes, loot and villager offers are not expanded here; use the provider guide/recipe browser.");
      if(more)lines.add("Additional matching recipes omitted after "+MAX_ROUTES+" routes.");
      if(limited)lines.add("Recipe scan safety limit reached; results may be incomplete.");
      if(failures>0)lines.add("Some provider recipes could not be inspected safely; results may be incomplete.");
      return lines.stream().map(line->line.length()>EquipmentPlanning.MAX_LINE_LENGTH?line.substring(0,EquipmentPlanning.MAX_LINE_LENGTH-3)+"...":line).limit(EquipmentPlanning.MAX_LINES).toList();
   }
}
