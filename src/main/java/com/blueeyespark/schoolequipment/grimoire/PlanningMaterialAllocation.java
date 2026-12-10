package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.resources.ResourceLocation;

/** Small base-ID max-flow preview. Never reserves, consumes, or asserts native ingredient matching. */
public final class PlanningMaterialAllocation {
   public static final int MAX_REQUIREMENTS=18, MAX_ALTERNATIVES=6, MAX_UNITS=64;
   public record Requirement(List<ResourceLocation> alternatives,int units) {
      public Requirement {
         alternatives=List.copyOf(new TreeSet<>(alternatives));
         if(alternatives.size()>MAX_ALTERNATIVES || units<0 || units>MAX_UNITS)throw new IllegalArgumentException("Material requirement bounds");
      }
   }
   public record Use(ResourceLocation item,int allocated,int available) {}
   public record Result(int required,int allocated,List<Use> uses) {
      public Result {uses=List.copyOf(uses);}
      public int unallocated(){return required-allocated;}
   }
   private PlanningMaterialAllocation() {}
   public static Result preview(List<Requirement> requirements,Map<ResourceLocation,Integer> owned){
      if(requirements.size()>MAX_REQUIREMENTS)throw new IllegalArgumentException("Material requirement limit");
      int required=requirements.stream().mapToInt(Requirement::units).sum();
      if(required==0)return new Result(0,0,List.of());
      List<ResourceLocation> items=requirements.stream().flatMap(r->r.alternatives().stream()).distinct().sorted().toList();
      int source=0,itemStart=1,slotStart=itemStart+items.size(),sink=slotStart+requirements.size(),size=sink+1;
      int[][] residual=new int[size][size];
      Map<ResourceLocation,Integer> indices=new HashMap<>();
      for(int i=0;i<items.size();i++){
         indices.put(items.get(i),itemStart+i);
         residual[source][itemStart+i]=Math.min(required,Math.max(0,owned.getOrDefault(items.get(i),0)));
      }
      for(int i=0;i<requirements.size();i++){
         var requirement=requirements.get(i);int slot=slotStart+i;
         residual[slot][sink]=requirement.units();
         for(var item:requirement.alternatives())residual[indices.get(item)][slot]=requirement.units();
      }
      int allocated=0;int[] previous=new int[size];
      while(allocated<required){
         Arrays.fill(previous,-1);previous[source]=source;
         ArrayDeque<Integer> queue=new ArrayDeque<>();queue.add(source);
         while(!queue.isEmpty() && previous[sink]<0){
            int node=queue.remove();
            for(int next=0;next<size;next++)if(previous[next]<0 && residual[node][next]>0){previous[next]=node;queue.add(next);}
         }
         if(previous[sink]<0)break;
         int flow=required-allocated;
         for(int node=sink;node!=source;node=previous[node])flow=Math.min(flow,residual[previous[node]][node]);
         for(int node=sink;node!=source;node=previous[node]){int parent=previous[node];residual[parent][node]-=flow;residual[node][parent]+=flow;}
         allocated+=flow;
      }
      List<Use> uses=new ArrayList<>();
      for(int i=0;i<items.size();i++){
         int used=residual[itemStart+i][source];
         if(used>0)uses.add(new Use(items.get(i),used,Math.max(0,owned.getOrDefault(items.get(i),0))));
      }
      return new Result(required,allocated,uses);
   }
}
