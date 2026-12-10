package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

/** A bounded, conditional material scenario. It never crafts, unlocks or certifies native recipes. */
public final class RecursiveAcquisitionRoutes {
   public static final int MAX_DEPTH=4,MAX_NODES=48,MAX_UNITS=65536,MAX_SCAN=8192,MAX_SLOTS=18,MAX_OPTIONS=64,MAX_LINES=56;
   private static final int WALK_LINES=32,LEAF_LINES=10;
   private record Route(ResourceLocation id,int output,List<List<ResourceLocation>> inputs){}
   public record Report(Map<ResourceLocation,Integer> leafNeeds,int recipeSteps,int visitedNodes,boolean limited,List<String> lines){
      public Report{leafNeeds=Collections.unmodifiableMap(new TreeMap<>(leafNeeds));lines=List.copyOf(lines);}
   }
   private RecursiveAcquisitionRoutes(){}
   private static boolean supported(Recipe<?> recipe){return recipe instanceof ShapedRecipe||recipe instanceof ShapelessRecipe||recipe instanceof AbstractCookingRecipe||recipe instanceof StonecutterRecipe;}
   private static ResourceLocation item(ItemStack stack){
      var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
      if(stack.isEmpty()||id==null||id.toString().length()>192||BuiltInRegistries.ITEM.get(id)!=stack.getItem())throw new IllegalArgumentException("Unresolved recipe item");return id;
   }
   private static final class Scenario{
      final Map<ResourceLocation,List<Route>> routes=new TreeMap<>();
      final Map<ResourceLocation,Integer> held=new HashMap<>(),surplus=new HashMap<>(),leaves=new TreeMap<>();
      final List<String> walk=new ArrayList<>();int nodes,steps,unsafe;boolean limited,omitted,halted;
      void line(int depth,String value){if(walk.size()<WALK_LINES)walk.add("  ".repeat(Math.min(MAX_DEPTH,depth))+value);else omitted=true;}
      int take(Map<ResourceLocation,Integer> pool,ResourceLocation id,int requested){int take=Math.min(requested,Math.max(0,pool.getOrDefault(id,0)));if(take>0)pool.put(id,pool.get(id)-take);return take;}
      void leaf(ResourceLocation id,int amount){leaves.merge(id,amount,Math::addExact);}
      boolean expand(ResourceLocation id,int requested,int depth,Set<ResourceLocation> path){
         if(halted)return false;
         if(nodes>=MAX_NODES){limited=true;halted=true;line(depth,"NODE LIMIT: remaining branches were not expanded.");return false;}nodes++;
         if(requested<1||requested>MAX_UNITS){limited=true;line(depth,"QUANTITY LIMIT: "+id+" needs native acquisition review.");return false;}
         int fromHeld=take(held,id,requested),fromSurplus=take(surplus,id,requested-fromHeld),missing=requested-fromHeld-fromSurplus;
         line(depth,id+" | need "+requested+" | assign main inventory "+fromHeld+" | assign hypothetical surplus "+fromSurplus+" | expand "+missing);
         if(missing==0)return true;
         if(path.contains(id)){limited=true;leaf(id,missing);line(depth,"CYCLE: acquire "+missing+" "+id+" independently; this branch is not resolved.");return false;}
         var choices=routes.getOrDefault(id,List.of());
         if(choices.isEmpty()){leaf(id,missing);line(depth,"ACQUIRE "+missing+" "+id+": no complete supported static route in this scan; other sources remain possible.");return true;}
         if(depth>=MAX_DEPTH){limited=true;leaf(id,missing);line(depth,"DEPTH LIMIT: acquire "+missing+" "+id+" or inspect its own acquisition report.");return false;}
         Route chosen=choices.get(0);int batches=AcquisitionRoutes.batches(missing,chosen.output);
         Map<ResourceLocation,Integer> reserved=new HashMap<>(held);surplus.forEach((key,value)->reserved.merge(key,value,Math::addExact));
         Map<ResourceLocation,Integer> demands=new TreeMap<>();boolean alternatives=false;
         for(var options:chosen.inputs){
            alternatives|=options.size()>1;
            var selected=options.stream().min(Comparator.<ResourceLocation>comparingInt(option->reserved.getOrDefault(option,0)>=batches?0:reserved.getOrDefault(option,0)>0?1:2)
               .thenComparingInt(option->routes.containsKey(option)?0:1).thenComparing(ResourceLocation::toString)).orElseThrow();
            reserved.put(selected,Math.max(0,reserved.getOrDefault(selected,0)-batches));
            int total=Math.addExact(demands.getOrDefault(selected,0),batches);
            if(total>MAX_UNITS){limited=true;leaf(id,missing);line(depth,"QUANTITY LIMIT: selected recipe inputs exceed the bounded expansion; target remains unresolved.");return false;}
            demands.put(selected,total);
         }
         line(depth,"Selected "+chosen.id+" | output "+chosen.output+" | batches "+batches+(choices.size()>1?" | other recipes not explored":""));
         if(alternatives)line(depth,"Alternative scenario: prefer sufficient/partial held stock, then a supported route, then item ID; one choice per ingredient entry.");
         steps++;var next=new HashSet<>(path);next.add(id);boolean expanded=true;
         for(var input:demands.entrySet()){if(!expand(input.getKey(),input.getValue(),depth+1,next))expanded=false;if(halted)break;}
         // Hypothetical surplus is reusable only after all dependencies were expanded without a cycle/limit.
         if(expanded){int extra=Math.toIntExact((long)batches*chosen.output-missing);if(extra>0)surplus.merge(id,extra,Math::addExact);}
         return expanded;
      }
   }
   public static Report describe(RegistryAccess access,Collection<? extends Recipe<?>> recipes,Map<ResourceLocation,Integer> mainInventory,ResourceLocation target,int desired){
      var scenario=new Scenario();
      if(target==null||!BuiltInRegistries.ITEM.containsKey(target)||BuiltInRegistries.ITEM.get(target)==net.minecraft.world.item.Items.AIR||target.toString().length()>192||desired<1||desired>64)return new Report(Map.of(),0,0,true,List.of("Recursive scenario unavailable: choose an installed item and quantity 1-64."));
      for(var entry:mainInventory.entrySet())if(entry.getKey()!=null&&entry.getValue()!=null&&entry.getValue()>0)scenario.held.put(entry.getKey(),Math.min(MAX_UNITS,entry.getValue()));
      int scanned=0;
      for(var recipe:recipes){
         if(scanned++>=MAX_SCAN){scenario.limited=true;break;}
         try{
            if(!supported(recipe)||recipe.isSpecial())continue;
            var recipeId=Objects.requireNonNull(recipe.getId());if(recipeId.toString().length()>192)throw new IllegalArgumentException("Recipe ID bound");
            var output=recipe.getResultItem(access).copy();if(output.hasTag()||output.getCount()<1||output.getCount()>4096)throw new IllegalArgumentException("Dynamic/tagged output");
            var outputId=item(output);var ingredients=recipe.getIngredients();if(ingredients.isEmpty()||ingredients.size()>MAX_SLOTS)throw new IllegalArgumentException("Ingredient bound");
            List<List<ResourceLocation>> inputs=new ArrayList<>();
            for(var ingredient:ingredients){
               if(ingredient.isEmpty())continue;if(ingredient.getClass()!=Ingredient.class)throw new IllegalArgumentException("Custom ingredient");
               var examples=ingredient.getItems();if(examples.length<1||examples.length>MAX_OPTIONS)throw new IllegalArgumentException("Alternative bound");
               var ids=new TreeSet<ResourceLocation>();for(var original:examples){var sample=original.copy();if(sample.getCount()!=1||sample.hasTag())throw new IllegalArgumentException("Exact ingredient needs adapter");ids.add(item(sample));}
               inputs.add(List.copyOf(ids));
            }
            if(inputs.isEmpty())throw new IllegalArgumentException("No free crafting inference");
            scenario.routes.computeIfAbsent(outputId,key->new ArrayList<>()).add(new Route(recipeId,output.getCount(),List.copyOf(inputs)));
         }catch(RuntimeException|LinkageError unsupported){scenario.unsafe++;}
      }
      scenario.routes.values().forEach(routes->routes.sort(Comparator.comparing(route->route.id().toString())));
      scenario.expand(target,desired,0,Set.of());
      var lines=new ArrayList<String>();lines.add("RECURSIVE STATIC ACQUISITION SCENARIO | up to "+MAX_DEPTH+" recipe levels");
      lines.add("Main inventory only; each held unit is assigned once. Worn gear, offhand, Curios, other plans and external storage are not material supplies.");
      lines.add("Selected recipe by ID, not cheapest/best. Intermediate outputs and surplus are hypothetical, conditional on obtaining every leaf input and satisfying native rules.");
      lines.add("NOT READY/craftable: NBT/capabilities, custom matching, unlocks, stations, fuel, XP and container returns are not solved. No items are reserved, consumed or crafted.");
      lines.addAll(scenario.walk);lines.add("LEAF ACQUISITION NEEDS | selected scenario only");
      scenario.leaves.entrySet().stream().limit(LEAF_LINES).forEach(entry->lines.add("Acquire "+entry.getValue()+" "+entry.getKey()+"; use its own guide/recipe browser for non-static sources."));
      if(scenario.leaves.isEmpty())lines.add("No leaf deficit in the expanded scenario. This is still not native craftability or permission.");
      if(scenario.leaves.size()>LEAF_LINES)lines.add("Additional leaf item IDs omitted; their requirements remain unresolved in this display.");
      if(scenario.omitted)lines.add("Some branch details omitted by the report bound; leaf totals cover visited expansions only.");
      if(scenario.limited)lines.add("INCOMPLETE: cycle/depth/node/quantity/scan limit encountered; omitted branches are not included in leaf totals.");
      if(scenario.unsafe>0)lines.add("Some tagged/custom/dynamic/provider recipes were excluded; unknown routes and native restrictions remain possible.");
      lines.add("Expanded recipe steps "+scenario.steps+" | visited item requests "+scenario.nodes+". Static crafting/cooking/stonecutting only; no rituals, smithing, trades or loot expansion.");
      var bounded=lines.stream().limit(MAX_LINES).map(line->line.length()>EquipmentPlanning.MAX_LINE_LENGTH?line.substring(0,EquipmentPlanning.MAX_LINE_LENGTH-3)+"...":line).toList();
      return new Report(scenario.leaves,scenario.steps,scenario.nodes,scenario.limited||scenario.omitted||scenario.leaves.size()>LEAF_LINES,bounded);
   }
}
