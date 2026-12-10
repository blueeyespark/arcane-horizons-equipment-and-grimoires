package com.blueeyespark.schoolequipment.research;

import java.util.Objects;

/** Canonicalize personal editor text before strict wire validation; never rewrites expected server prose. */
public final class NotebookAnnotationDraft {
   private NotebookAnnotationDraft(){}
   public record Prepared(String note,boolean dirty,boolean normalized){}
   public static Prepared prepare(String raw,String expected){
      Objects.requireNonNull(raw);Objects.requireNonNull(expected);
      String canonical=SpellNotebookBookmarks.cleanNote(raw);
      return new Prepared(canonical,!canonical.equals(expected),!canonical.equals(raw));
   }
}
