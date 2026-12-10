package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;

/** Presentation-only views over bounded, already confirmed reports. Never computes gameplay values. */
public final class BookReportSections {
   public static final String CONDITIONS="CONDITIONAL ENCHANTMENT SCENARIOS | read-only native rules";
   public enum Equipment { ATTRIBUTES, CONDITIONS, ORBS, APPRAISAL, ACQUISITION }
   public enum Build { SUMMARY, ATTRIBUTES, CONDITIONS, TARGETS, ALL }
   private BookReportSections() {}
   private static int find(List<String> lines,String prefix){for(int i=0;i<lines.size();i++)if(lines.get(i).startsWith(prefix))return i;return lines.size();}
   private static List<String> range(List<String> lines,int start,int end,String empty){return start<end?List.copyOf(lines.subList(start,end)):List.of(empty);}
   public static List<String> equipment(EquipmentPlanning.Report report,Equipment section){
      return switch(section){
         case ORBS->report.orbs();case APPRAISAL->report.details();case ACQUISITION->report.acquisition();
         case ATTRIBUTES->range(report.comparison(),0,find(report.comparison(),CONDITIONS),"No attribute comparison is available. Refresh the report.");
         case CONDITIONS->{var lines=report.comparison();int start=find(lines,CONDITIONS);yield start<lines.size()?List.copyOf(lines.subList(start,lines.size())):
            List.of("Conditional preview unavailable",report.basis(),"Refresh current gear to request supported native enchantment scenarios. No conditional values are inferred from item descriptions.");}
      };
   }
   public static List<String> build(BuildPlanOverview.Report report,Build section){
      var lines=report.lines();if(section==Build.ALL||!report.available())return lines;
      int targets=find(lines,"ALL SAVED GOALS"),scope=find(lines,"SCOPE |"),conditional=find(lines,CONDITIONS),attributes=find(lines,"JOINT STANDARD");
      attributes=Math.min(attributes,find(lines,"JOINT ATTRIBUTES UNAVAILABLE"));
      return switch(section){
         case ALL->lines;
         case SUMMARY->{var result=new ArrayList<>(lines.subList(0,Math.min(targets,Math.min(scope,Math.min(attributes,conditional)))));if(scope<targets)result.addAll(lines.subList(scope,targets));yield List.copyOf(result);}
         case ATTRIBUTES->range(lines,attributes,Math.min(targets,Math.min(scope,conditional)),"No joint attribute scenario is available. Review Summary and resolve missing gear or slot conflicts.");
         case CONDITIONS->range(lines,conditional,Math.min(scope,targets),"No conditional scenario is confirmed. Review Summary and resolve missing gear or slot conflicts before refreshing.");
         case TARGETS->range(lines,Math.min(lines.size(),targets+1),lines.size(),"This report has no saved goal details. Return to the plan to review its targets.");
      };
   }
}
