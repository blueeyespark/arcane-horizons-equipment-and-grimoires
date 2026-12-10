package com.blueeyespark.schoolequipment.research;

/** Bounded reading geometry only: no packet, item or gameplay state. */
public record BookReadingScroll(int x,int y,int height,int count,int rows,int offset) {
   public BookReadingScroll {
      height=Math.max(1,height);count=Math.max(0,count);rows=Math.max(1,rows);
      offset=Math.max(0,Math.min(offset,Math.max(0,count-rows)));
   }
   public int maximum(){return Math.max(0,count-rows);}
   public int thumb(){return maximum()==0?height:(int)Math.min(height,Math.max(10,(long)height*rows/Math.max(1,count)));}
   public int top(){return y+(maximum()==0?0:(int)((long)(height-thumb())*offset/maximum()));}
   public boolean contains(double px,double py){return px>=x&&px<x+6&&py>=y&&py<y+height;}
   public double grab(double py){return py>=top()&&py<top()+thumb()?py-top():thumb()/2d;}
   public int dragged(double py,double grab){
      int travel=height-thumb();if(travel<=0||!Double.isFinite(py)||!Double.isFinite(grab))return offset;
      return (int)Math.round(Math.max(0,Math.min(1,(py-y-grab)/travel))*maximum());
   }
   public int key(int key){return switch(key){case 266->Math.max(0,offset-rows);case 267->(int)Math.min(maximum(),(long)offset+rows);case 268->0;case 269->maximum();default->offset;};}
}
