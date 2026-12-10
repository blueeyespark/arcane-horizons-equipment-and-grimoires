package com.blueeyespark.schoolequipment.research;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Horizontal overview only. No terrain, portals, pathfinding or chunk access. */
public final class ResearchMapProjection{
   private ResearchMapProjection(){}
   public record Point(double x,double y,boolean inside){}
   public static int footerControlWidth(int panelWidth){return Math.max(1,(panelWidth-46)/4);}
   public static Point project(BlockPos origin,BlockPos target,int width,int height,double radius){
      if(width<10 || height<10 || !Double.isFinite(radius) || radius<=0)throw new IllegalArgumentException("Invalid map bounds");
      double scale=(Math.min(width,height)-8D)/(2D*radius);
      double x=width/2D+((double)target.getX()-origin.getX())*scale;
      double y=height/2D+((double)target.getZ()-origin.getZ())*scale;
      return new Point(x,y,x>=4 && x<=width-5 && y>=4 && y<=height-5);
   }
   public static double distance(ResourceLocation current,BlockPos origin,ResourceLocation dimension,BlockPos target){
      return current.equals(dimension)?Math.hypot((double)target.getX()-origin.getX(),(double)target.getZ()-origin.getZ()):-1;
   }
}
