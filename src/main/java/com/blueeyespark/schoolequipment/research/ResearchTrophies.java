package com.blueeyespark.schoolequipment.research;

import java.util.*;

/** Cosmetic views of retained world/player contract evidence; never an unlock authority. */
public final class ResearchTrophies {
   public static final int MAX_TROPHIES=6, MAX_EVIDENCE=192;
   public enum Badge {
      RESEARCHER("Researcher","Complete any accepted research contract.",null),
      SPELL_SCHOLAR("Spell Scholar","Complete a Casting Repertoire contract.",ResearchContracts.Objective.CAST_VARIETY),
      FIELD_RESEARCHER("Field Researcher","Complete a Fieldwork contract.",ResearchContracts.Objective.FIELDWORK),
      EXPEDITIONER("Expeditioner","Complete a Field Expedition contract.",ResearchContracts.Objective.FIELD_EXPEDITION),
      EQUIPMENT_SCHOLAR("Equipment Scholar","Complete a Worn Equipment contract.",ResearchContracts.Objective.WORN_EQUIPMENT),
      FABRICATOR("Fabricator","Complete a Crafted Items contract.",ResearchContracts.Objective.CRAFTED_ITEMS);
      private final String title,requirement;
      private final ResearchContracts.Objective objective;
      Badge(String title,String requirement,ResearchContracts.Objective objective){this.title=title;this.requirement=requirement;this.objective=objective;}
      public String title(){return title;}
      public String requirement(){return requirement;}
   }
   public record Trophy(Badge badge,boolean earned,String evidence) {
      public Trophy {
         Objects.requireNonNull(badge);Objects.requireNonNull(evidence);
         if(evidence.length()>MAX_EVIDENCE || !evidence.equals(clean(evidence)) || earned==evidence.isEmpty())
            throw new IllegalArgumentException("Invalid trophy evidence");
      }
   }
   private ResearchTrophies(){}
   /** Remove formatting and controls from author-supplied contract titles before displaying them. */
   public static String clean(String text){
      if(text==null)return "";
      StringBuilder out=new StringBuilder();
      for(int i=0;i<text.length() && out.length()<MAX_EVIDENCE;i++){
         char c=text.charAt(i);
         if(c=='\u00a7'){if(i+1<text.length())i++;continue;}
         if(Character.isISOControl(c) || Character.isSurrogate(c) || Character.getType(c)==Character.FORMAT)continue;
         out.append(c);
      }
      return out.toString().strip();
   }
   public static List<Trophy> observe(List<ResearchContracts.Row> rows){
      Objects.requireNonNull(rows);
      if(rows.size()>ResearchContracts.MAX_ROWS)throw new IllegalArgumentException("Contract evidence bound");
      List<ResearchContracts.Row> completed=rows.stream().filter(Objects::nonNull)
         .filter(r->r.definition()!=null && r.active() && r.progress()==r.definition().target())
         .sorted(Comparator.comparing(ResearchContracts.Row::id)).toList();
      List<Trophy> result=new ArrayList<>();
      for(Badge badge:Badge.values()){
         var proof=completed.stream().filter(r->badge.objective==null || r.definition().objective()==badge.objective).findFirst();
         String evidence=proof.map(r->clean("Completed: "+r.definition().title()+" ["+r.id()+"]")).orElse("");
         result.add(new Trophy(badge,proof.isPresent(),evidence));
      }
      return List.copyOf(result);
   }
}
