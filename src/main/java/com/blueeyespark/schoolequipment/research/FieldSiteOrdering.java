package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Coordinates in different dimensions never compete as if they were local distances. */
public final class FieldSiteOrdering{
   private FieldSiteOrdering(){}
   public record Key(boolean otherDimension,boolean inactive,double distance,String id) implements Comparable<Key>{
      @Override public int compareTo(Key other){
         int result=Boolean.compare(otherDimension,other.otherDimension);if(result!=0)return result;
         result=Boolean.compare(inactive,other.inactive);if(result!=0)return result;
         result=Double.compare(distance,other.distance);return result!=0?result:id.compareTo(other.id);
      }
   }
   public static Key key(ResourceLocation dimension,BlockPos position,boolean active,UUID id,ResourceLocation current,BlockPos origin){
      double distance=ResearchMapProjection.distance(current,origin,dimension,position);
      return new Key(distance<0,!active,distance<0?Double.POSITIVE_INFINITY:distance,id.toString());
   }
   public static Comparator<ResearchSite> comparator(ResourceLocation current,BlockPos origin){
      return Comparator.comparing(site->key(site.dimension(),site.position(),site.active(),site.id(),current,origin));
   }
}
