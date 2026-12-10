package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;

/** Local filtering of an immutable server snapshot; selecting never edits a saved plan. */
public final class SavedPlanBrowser {
   private SavedPlanBrowser(){}
   public static List<BuildPlanProgress.View> filter(List<BuildPlanProgress.View> plans,String query){String q=query.strip().toLowerCase(Locale.ROOT);return plans.stream().filter(p->p.name().toLowerCase(Locale.ROOT).contains(q)).toList();}
   public static boolean usable(int width,int height){return width>=320&&height>=220;}
   public static int rows(int height){return Math.max(0,(height-132)/36);}
   public static int rowY(int row){return 80+row*36;}
}
