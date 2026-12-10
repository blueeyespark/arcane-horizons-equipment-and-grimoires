package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;

/** Keep author provenance and native scope/limit notices visible when reports reach the wire cap. */
public final class AcquisitionReportLines {
   private AcquisitionReportLines() {}
   public static List<String> merge(List<String> nativeLines,List<String> authorLines,List<String> shopLines){
      int head=Math.min(3,nativeLines.size());
      List<String> out=new ArrayList<>(nativeLines.subList(0,head));
      out.addAll(authorLines.subList(0,Math.min(13,authorLines.size())));
      out.addAll(shopLines.subList(0,Math.min(1,shopLines.size())));
      int remaining=EquipmentPlanning.MAX_LINES-out.size();var body=nativeLines.subList(head,nativeLines.size());
      if(body.size()<=remaining)out.addAll(body);
      else{
         int tail=Math.min(4,body.size()),front=Math.max(0,remaining-tail-1);
         out.addAll(body.subList(0,front));out.add("Additional recipe details omitted by the report safety limit; scope/limit notices retained.");
         out.addAll(body.subList(body.size()-tail,body.size()));
      }
      return out.stream().map(line->line.length()>EquipmentPlanning.MAX_LINE_LENGTH?line.substring(0,EquipmentPlanning.MAX_LINE_LENGTH-3)+"...":line).toList();
   }
}
