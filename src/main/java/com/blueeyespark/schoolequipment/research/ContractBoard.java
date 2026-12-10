package com.blueeyespark.schoolequipment.research;

import java.util.*;

/** Pure presentation rules, shared with headless regressions. Never infers evidence or payouts. */
public final class ContractBoard {
   public enum Filter { ALL, ACTIVE, READY, DONE, PAUSED }
   private ContractBoard() {}
   public static boolean ready(ResearchContracts.Row row){
      return row.active() && row.available() && !row.claimed() && row.progress()>=row.definition().target() && row.definition().insightReward()>0;
   }
   public static boolean done(ResearchContracts.Row row){return row.claimed() || row.active() && row.progress()>=row.definition().target();}
   public static boolean matches(ResearchContracts.Row row,Filter filter){
      return switch(filter){
         case ALL->true;
         case ACTIVE->row.active() && row.available() && !done(row);
         case READY->ready(row);
         case DONE->done(row);
         case PAUSED->row.active() && !row.available() && !row.claimed();
      };
   }
   private static int priority(ResearchContracts.Row row){
      if(ready(row))return 0;
      if(row.active() && !done(row) && row.available())return 1;
      if(row.active() && !row.available() && !row.claimed())return 2;
      return done(row)?4:3;
   }
   public static List<ResearchContracts.Row> select(List<ResearchContracts.Row> rows,Filter filter){
      return rows.stream().filter(row->matches(row,filter)).sorted(Comparator.comparingInt(ContractBoard::priority)
         .thenComparing(row->row.definition().title(),String.CASE_INSENSITIVE_ORDER).thenComparing(ResearchContracts.Row::id)).toList();
   }
   public static String status(ResearchContracts.Row row){
      if(row.claimed())return "REWARD CLAIMED | payment receipt retained";
      if(!row.available())return "PAUSED | restore matching server rules";
      if(ready(row))return "READY | "+row.definition().insightReward()+" Insight | Shift-click CLAIM";
      if(done(row))return "COMPLETE | completion record";
      String reward=row.definition().insightReward()>0?" | reward "+row.definition().insightReward()+" Insight":" | record only";
      String stage=row.definition().objective()==ResearchContracts.Objective.FIELD_EXPEDITION
         ?" | next: "+FieldExpeditionProgress.nextLabel(row.progress()):"";
      return (row.active()?row.progress()+" / "+row.definition().target():"OPTIONAL | target "+row.definition().target())+stage+reward;
   }
}
