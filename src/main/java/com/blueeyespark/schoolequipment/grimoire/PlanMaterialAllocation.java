package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.resources.ResourceLocation;

/** One bounded shared base-ID pool for every chosen recipe; never consumes or reserves live items. */
public final class PlanMaterialAllocation {
   public static final int MAX_GROUPS=64,MAX_ALTERNATIVES=128,MAX_UNITS=64;
   public record Requirement(List<ResourceLocation> alternatives,int units){
      public Requirement{
         alternatives=List.copyOf(new TreeSet<>(alternatives));
         if(alternatives.isEmpty()||alternatives.size()>MAX_ALTERNATIVES||alternatives.stream().anyMatch(id->id==null||id.toString().length()>192)||units<1||units>MAX_UNITS)throw new IllegalArgumentException("Plan material bounds");
      }
   }
   public record Choice(ResourceLocation item,int assigned,int pool){}
   public record Group(int required,int assigned,List<Choice> choices){public Group{choices=List.copyOf(choices);}}
   public record Result(int required,int assigned,List<Group> groups){public Result{groups=List.copyOf(groups);}public int missing(){return required-assigned;}}
   private static final class Edge{final int to,reverse,initial;int remaining;Edge(int to,int reverse,int amount){this.to=to;this.reverse=reverse;initial=amount;remaining=amount;}}
   private PlanMaterialAllocation(){}
   private static Edge add(List<List<Edge>> graph,int from,int to,int amount){
      Edge forward=new Edge(to,graph.get(to).size(),amount),back=new Edge(from,graph.get(from).size(),0);graph.get(from).add(forward);graph.get(to).add(back);return forward;
   }
   public static Result preview(List<Requirement> requirements,Map<ResourceLocation,Integer> supplies){
      if(requirements.size()>MAX_GROUPS)throw new IllegalArgumentException("Whole-plan requirement limit");
      int total=requirements.stream().mapToInt(Requirement::units).sum();if(total==0)return new Result(0,0,List.of());
      List<ResourceLocation> items=requirements.stream().flatMap(r->r.alternatives.stream()).distinct().filter(id->supplies.getOrDefault(id,0)>0).sorted().toList();
      int itemStart=1,groupStart=itemStart+items.size(),sink=groupStart+requirements.size(),size=sink+1;
      List<List<Edge>> graph=new ArrayList<>();for(int i=0;i<size;i++)graph.add(new ArrayList<>());
      Map<ResourceLocation,Integer> nodes=new HashMap<>();for(int i=0;i<items.size();i++){nodes.put(items.get(i),itemStart+i);add(graph,0,itemStart+i,Math.min(total,Math.max(0,supplies.getOrDefault(items.get(i),0))));}
      List<List<Edge>> assignments=new ArrayList<>();
      for(int i=0;i<requirements.size();i++){
         var r=requirements.get(i);add(graph,groupStart+i,sink,r.units);List<Edge> edges=new ArrayList<>();for(var item:r.alternatives)edges.add(nodes.containsKey(item)?add(graph,nodes.get(item),groupStart+i,r.units):null);assignments.add(edges);
      }
      int allocated=0;int[] previousNode=new int[size],previousEdge=new int[size];
      while(allocated<total){
         Arrays.fill(previousNode,-1);previousNode[0]=0;ArrayDeque<Integer> queue=new ArrayDeque<>();queue.add(0);
         while(!queue.isEmpty()&&previousNode[sink]<0){int node=queue.remove();for(int i=0;i<graph.get(node).size();i++){var edge=graph.get(node).get(i);if(edge.remaining>0&&previousNode[edge.to]<0){previousNode[edge.to]=node;previousEdge[edge.to]=i;queue.add(edge.to);}}}
         if(previousNode[sink]<0)break;int flow=total-allocated;
         for(int node=sink;node!=0;node=previousNode[node])flow=Math.min(flow,graph.get(previousNode[node]).get(previousEdge[node]).remaining);
         for(int node=sink;node!=0;node=previousNode[node]){var edge=graph.get(previousNode[node]).get(previousEdge[node]);edge.remaining-=flow;graph.get(node).get(edge.reverse).remaining+=flow;}
         allocated+=flow;
      }
      List<Group> groups=new ArrayList<>();
      for(int i=0;i<requirements.size();i++){
         var r=requirements.get(i);List<Choice> choices=new ArrayList<>();int assigned=0;
         for(int j=0;j<r.alternatives.size();j++){var item=r.alternatives.get(j);var edge=assignments.get(i).get(j);int used=edge==null?0:edge.initial-edge.remaining;assigned+=used;choices.add(new Choice(item,used,Math.max(0,supplies.getOrDefault(item,0))));}
         groups.add(new Group(r.units,assigned,choices));
      }
      return new Result(total,allocated,groups);
   }
}
