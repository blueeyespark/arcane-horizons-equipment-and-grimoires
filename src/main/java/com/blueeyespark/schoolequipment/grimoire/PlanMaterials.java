package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.research.ResearchLeads;
import java.util.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

/** One-step recipe evidence across one saved plan. No crafting, spending, recursive outputs or native unlocks. */
public final class PlanMaterials {
   public static final int MAX_LINES=768,MAX_LINE=256,MAX_SCAN=8192,MAX_CANDIDATES=16,MAX_SLOTS=18;
   public record Report(boolean available,String title,List<String> lines){
      public Report{
         title=ResearchLeads.clean(Objects.requireNonNull(title),96);if(lines.size()>MAX_LINES)throw new IllegalArgumentException("Material report line bound");
         lines=lines.stream().map(s->ResearchLeads.clean(Objects.requireNonNull(s),MAX_LINE)).toList();
      }
   }
   private record Ref(ResourceLocation id,Recipe<?> recipe,int output,boolean tagged){}
   private record Chosen(Ref recipe,int batches,int missing,List<PlanMaterialAllocation.Requirement> groups,List<Integer> slots){}
   private record TargetReport(GrimoireBuildPlans.Target target,int have,int missing,int keep,Chosen chosen,String notice){}
   private PlanMaterials(){}
   public static Report unavailable(String reason){return new Report(false,"Plan Materials",List.of(reason,"No current target or material counts are confirmed. Return to Build Planning and refresh if the plan changed."));}
   private static int count(Map<ResourceLocation,Integer> source,ResourceLocation id){return Math.max(0,source.getOrDefault(id,0));}
   public static Map<ResourceLocation,Integer> availableAfterGoals(List<GrimoireBuildPlans.Target> targets,Map<ResourceLocation,Integer> owned,Map<ResourceLocation,Integer> main){
      Map<ResourceLocation,Integer> available=new TreeMap<>();main.forEach((id,n)->available.put(id,Math.max(0,n)));
      for(var target:targets)if(target.kind()==GrimoireBuildPlans.Kind.ITEM){int inMain=count(main,target.id()),outside=Math.max(0,count(owned,target.id())-inMain),keep=Math.min(inMain,Math.max(0,target.amount()-outside));available.put(target.id(),Math.max(0,count(available,target.id())-keep));}
      return Map.copyOf(available);
   }
   public static Report inspect(Player player,ItemStack book,UUID planId,int revision){
      if(player.level().isClientSide||!player.isAlive()||player.isSpectator()||!GrimoireLocator.isMaster(book))return unavailable("A living server-side book owner is required.");
      if(!GrimoireBuildPlans.supported(book))return unavailable("Planning data is unsupported or malformed and has been preserved. No material estimate is confirmed.");
      if(revision!=GrimoireBuildPlans.revision(book))return unavailable("Plan changed. Return to Build Planning and reopen MATERIALS.");
      var plan=GrimoireBuildPlans.list(book).stream().filter(p->p.id().equals(planId)).findFirst();if(plan.isEmpty())return unavailable("The selected plan no longer exists.");
      try{
         Map<ResourceLocation,Integer> owned=GrimoireBuildPlans.owned(player),main=new TreeMap<>();
         for(int slot=0;slot<36;slot++){var stack=player.getInventory().getItem(slot);if(!stack.isEmpty()&&!GrimoireLocator.isMaster(stack)){var id=BuiltInRegistries.ITEM.getKey(stack.getItem());main.merge(id,stack.getCount(),(a,b)->(int)Math.min(Integer.MAX_VALUE,(long)a+b));}}
         return describe(player.level().registryAccess(),player.level().getRecipeManager().getRecipes(),plan.get(),owned,main);
      }catch(RuntimeException|LinkageError unsafeProvider){return unavailable("Current recipe or inventory provider data could not be inspected safely. Nothing changed.");}
   }
   private static boolean supported(Recipe<?> recipe){return recipe instanceof ShapedRecipe||recipe instanceof ShapelessRecipe||recipe instanceof AbstractCookingRecipe||recipe instanceof StonecutterRecipe;}
   private static Chosen choose(Ref ref,int missing){
      var ingredients=ref.recipe.getIngredients();if(ingredients.isEmpty()||ingredients.size()>MAX_SLOTS)throw new IllegalArgumentException("Unsupported ingredient count");
      int batches=AcquisitionRoutes.batches(missing,ref.output);List<PlanMaterialAllocation.Requirement> groups=new ArrayList<>();List<Integer> slots=new ArrayList<>();
      for(int slot=0;slot<ingredients.size();slot++){
         var ingredient=ingredients.get(slot);if(ingredient.isEmpty())continue;
         if(ingredient.getClass()!=Ingredient.class)throw new IllegalArgumentException("Custom ingredient needs a native adapter");
         ItemStack[] examples=ingredient.getItems();if(examples.length<1||examples.length>PlanMaterialAllocation.MAX_ALTERNATIVES)throw new IllegalArgumentException("Ingredient alternatives exceed inspection scope");
         Set<ResourceLocation> options=new TreeSet<>();for(var sample:examples){if(sample.isEmpty()||sample.getCount()!=1||sample.hasTag())throw new IllegalArgumentException("Tagged or counted ingredient needs native matching");var id=BuiltInRegistries.ITEM.getKey(sample.getItem());if(id==null||id.toString().length()>192||BuiltInRegistries.ITEM.get(id)!=sample.getItem())throw new IllegalArgumentException("Unregistered ingredient");options.add(id);}
         groups.add(new PlanMaterialAllocation.Requirement(List.copyOf(options),batches));slots.add(slot+1);
      }
      if(groups.isEmpty())throw new IllegalArgumentException("Empty inputs do not establish free crafting");return new Chosen(ref,batches,missing,List.copyOf(groups),List.copyOf(slots));
   }
   /** Trusted server/test helper. Client packets never supply maps, recipes or alleged materials. */
   public static Report describe(RegistryAccess access,Collection<? extends Recipe<?>> recipes,GrimoireBuildPlans.Plan plan,Map<ResourceLocation,Integer> owned,Map<ResourceLocation,Integer> main){
      if(plan.targets().size()>GrimoireBuildPlans.MAX_TARGETS)return unavailable("Plan target bound exceeded.");
      Map<ResourceLocation,Integer> free=availableAfterGoals(plan.targets(),owned,main);Set<ResourceLocation> desired=new HashSet<>();for(var t:plan.targets())if(t.kind()==GrimoireBuildPlans.Kind.ITEM&&t.amount()>count(owned,t.id()))desired.add(t.id());
      Map<ResourceLocation,List<Ref>> matches=new TreeMap<>();int scanned=0,failures=0;boolean limited=false;
      if(!desired.isEmpty())for(var recipe:recipes){
         if(scanned++>=MAX_SCAN){limited=true;break;}
         try{
            if(!supported(recipe)||recipe.isSpecial())continue;var id=recipe.getId();if(id==null||id.toString().length()>192)continue;
            ItemStack output=recipe.getResultItem(access).copy();var result=BuiltInRegistries.ITEM.getKey(output.getItem());
            if(output.isEmpty()||!desired.contains(result)||output.getCount()<1||output.getCount()>4096)continue;
            matches.computeIfAbsent(result,k->new ArrayList<>()).add(new Ref(id,recipe,output.getCount(),output.hasTag()));
         }catch(RuntimeException|LinkageError unsafeRecipe){failures++;}
      }
      matches.values().forEach(refs->refs.sort(Comparator.comparing(r->r.id.toString())));
      List<TargetReport> targets=new ArrayList<>();List<PlanMaterialAllocation.Requirement> requirements=new ArrayList<>();int unresolved=0;
      for(var target:plan.targets()){
         if(target.kind()!=GrimoireBuildPlans.Kind.ITEM){unresolved++;targets.add(new TargetReport(target,0,0,0,null,"Spell and upgrade goals need their own GUIDE/ORBS rules; they are outside this material pass."));continue;}
         int have=count(owned,target.id()),missing=Math.max(0,target.amount()-have),keep=Math.max(0,count(main,target.id())-count(free,target.id()));Chosen chosen=null;String notice="Existing base-ID stock meets this item goal.";
         if(missing>0){
            int candidates=0;for(var ref:matches.getOrDefault(target.id(),List.of())){
               if(candidates++>=MAX_CANDIDATES)break;
               try{var candidate=choose(ref,missing);if(requirements.size()+candidate.groups.size()>PlanMaterialAllocation.MAX_GROUPS)continue;chosen=candidate;break;}
               catch(RuntimeException|LinkageError unsupportedRecipe){failures++;}
            }
            if(chosen==null){unresolved++;notice="UNRESOLVED: no complete supported recipe selected within scan, route, slot, alternative and shared-group bounds. This does not mean unobtainable.";}
            else{requirements.addAll(chosen.groups);notice="Chosen one-step recipe evidence; native crafting remains authoritative.";}
         }
         targets.add(new TargetReport(target,have,missing,keep,chosen,notice));
      }
      var allocation=PlanMaterialAllocation.preview(requirements,free);List<String> lines=new ArrayList<>();
      lines.add("ONE SHARED BASE-ID MATERIAL POOL");lines.add("Allocated "+allocation.assigned()+" / "+allocation.required()+" chosen ingredient units | unallocated "+allocation.missing());
      lines.add("Unresolved/out-of-scope targets: "+unresolved+". Those requirements are NOT included in the allocation totals.");
      lines.add("Existing ITEM goal stock is kept first. Ingredients use only main inventory; worn armor, offhand and Curios are never material supplies.");
      lines.add("Selection: lexicographically first fully inspectable static recipe within safety bounds, in saved target order. It is not the cheapest or best route.");
      lines.add("One level only: planned recipe outputs are not fed into other recipes. No live items are reserved, crafted, consumed or equipped.");
      lines.add("BASE-ID preview only: NBT, native recipe/learning/station permissions, fuel, XP, container returns and exact matching remain unverified. No craftable/READY guarantee.");
      int group=0;
      for(var target:targets){
         lines.add("");lines.add(target.target.kind()+" target: "+target.target.id());
         if(target.target.kind()==GrimoireBuildPlans.Kind.ITEM)lines.add("Goal "+target.target.amount()+" | own "+target.have+" | missing "+target.missing+" | keep from main pool "+target.keep);
         lines.add(target.notice);
         if(target.chosen==null)continue;var chosen=target.chosen;
         lines.add("Recipe: "+chosen.recipe.id);lines.add("Output per batch "+chosen.recipe.output+" | batches "+chosen.batches+" | produced "+(chosen.batches*chosen.recipe.output)+" | excess "+(chosen.batches*chosen.recipe.output-chosen.missing));
         if(chosen.recipe.tagged)lines.add("Registered output carries tags; this base-ID goal does not verify an exact output variant.");
         for(int i=0;i<chosen.groups.size();i++){
            var assigned=allocation.groups().get(group++);lines.add("Ingredient slot "+chosen.slots.get(i)+": need "+assigned.required()+" | assign "+assigned.assigned()+" | unallocated "+(assigned.required()-assigned.assigned()));
            for(var option:assigned.choices())lines.add("  "+option.item()+" | assign "+option.assigned()+" | initial shared free "+option.pool());
         }
      }
      if(limited)lines.add("Recipe scan limit reached; unscanned routes remain unknown.");if(failures>0)lines.add("Some recipes were unsafe or outside static ingredient scope. Alternative routes may remain unknown.");
      lines.add("Scope: shaped/shapeless crafting, cooking and stonecutting only. Rituals, smithing transforms, loot, trades and recursive crafting are not solved.");
      if(lines.size()>MAX_LINES){lines=new ArrayList<>(lines.subList(0,MAX_LINES-1));lines.add("Additional report details omitted by the safety bound; allocation summary covers only chosen groups, not unresolved targets.");}
      return new Report(true,plan.name()+" / Materials",lines);
   }
}
