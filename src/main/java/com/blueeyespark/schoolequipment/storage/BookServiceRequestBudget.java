package com.blueeyespark.schoolequipment.storage;
import java.util.Arrays;
/** Separate bounded lanes so preview/unlock/open can form one legitimate UI flow. Main thread only. */
public final class BookServiceRequestBudget {
   public enum Kind { VIEW, UPDATE, OPEN }
   private final long[] last=new long[Kind.values().length];
   public BookServiceRequestBudget(){Arrays.fill(last,Long.MIN_VALUE);}
   public boolean accept(Kind kind,long tick){int i=kind.ordinal();long before=last[i];if(before!=Long.MIN_VALUE&&tick>=before&&tick-before<4)return false;last[i]=tick;return true;}
}
