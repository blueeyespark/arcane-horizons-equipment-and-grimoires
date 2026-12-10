package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Read-only Atlas adapter. A cast sequence never grants or proves a native reaction. */
public final class NotebookInteractions {
   public static final int MAX_LINES=2048,MAX_LINE=512,MAX_RECORDS=64,MAX_DEFINITIONS=1024;
   public record Report(boolean available,String title,List<String> lines){
      public Report{
         Objects.requireNonNull(title);Objects.requireNonNull(lines);
         if(title.length()>96||title.codePoints().anyMatch(c->Character.isISOControl(c)||c==167)||lines.size()>MAX_LINES)throw new IllegalArgumentException("Interaction report bound");
         lines=List.copyOf(lines);
         for(String line:lines)if(line==null||line.length()>MAX_LINE||line.codePoints().anyMatch(c->Character.isISOControl(c)||c==167))throw new IllegalArgumentException("Interaction report text");
         if(lines.stream().mapToInt(s->s.getBytes(java.nio.charset.StandardCharsets.UTF_8).length).sum()>262144)throw new IllegalArgumentException("Interaction report byte budget");
      }
   }
   private NotebookInteractions(){}
   public static Report unavailable(String reason){return new Report(false,"Native Reactions",List.of(reason,"Integration needed: no native reaction history is confirmed. Recorded casting sequences remain available in the Notebook."));}
   public static Report inspect(ServerPlayer actor){
      if(actor==null||!actor.isAlive()||actor.isSpectator())return unavailable("A living book owner is required.");
      try{
         Class<?> api=Class.forName("dev.kubas.spellatlas.api.SpellAtlasApi");
         Class<?> reactions=Class.forName("dev.kubas.spellatlas.Reactions");
         return describe(api.getMethod("reactions",ServerPlayer.class).invoke(null,actor),reactions.getMethod("active").invoke(null));
      }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){return unavailable("Atlas is absent or its reaction API could not be read safely.");}
   }
   /** Public for compatibility fixtures; both arguments must come from authoritative server reads. */
   public static Report describe(Object discovered,Object active){
      try{
         if(!(discovered instanceof Set<?> known)||known.size()>MAX_DEFINITIONS||!(active instanceof List<?> definitions)||definitions.size()>MAX_DEFINITIONS)throw new IllegalArgumentException();
         SortedSet<String> ids=new TreeSet<>();for(Object key:known)ids.add(id(key));
         Map<String,Object> byId=new HashMap<>();
         for(Object definition:definitions){String key=id(read(definition,"id"));if(byId.put(key,definition)!=null)throw new IllegalArgumentException();}
         List<String> lines=new ArrayList<>(List.of("ATLAS | DISCOVERED REACTIONS",ids.size()+" provider-owned records | showing up to "+MAX_RECORDS,"These are Atlas discovery records, separate from your observed cast sequences.","Current definitions describe provider rules, not a new activation or a measured damage result.","Native targeting, timing, configuration and casting restrictions still apply.",""));
         if(ids.isEmpty())lines.add("No reactions discovered in Atlas yet. Trigger a supported native reaction during play, then REFRESH.");
         int shown=0;
         for(String key:ids){
            if(shown++>=MAX_RECORDS)break;
            lines.add("REACTION | "+key);Object definition=byId.get(key);
            if(definition==null){lines.add("Historical discovery | current definition unavailable or inactive.");lines.add("");continue;}
            lines.add("Current active definition | provider: Atlas");
            lines.add("First school group: "+schools(read(definition,"first")));
            lines.add("Second school group: "+schools(read(definition,"second")));
            Object rawEffects=read(definition,"effects");if(!(rawEffects instanceof List<?> effects)||effects.size()>8)throw new IllegalArgumentException();
            if(effects.isEmpty())lines.add("No effect parameters supplied by the current definition.");
            for(Object effect:effects){
               lines.add("Authored effect | "+text(read(effect,"type"),64)+" | target: "+text(read(effect,"target"),64));
               lines.add("value: "+number(read(effect,"value"))+" | radius: "+number(read(effect,"radius"))+" | seconds: "+integer(read(effect,"seconds"))+" | amplifier: "+integer(read(effect,"amplifier"))+" | count: "+integer(read(effect,"count")));
               String effectId=text(read(effect,"id"),192);if(!effectId.isEmpty())lines.add("Effect reference: "+effectId);
            }
            lines.add("");
         }
         if(ids.size()>MAX_RECORDS)lines.add("Additional native records exceed this briefing's display limit; inspect Atlas for the complete collection.");
         return new Report(true,"Native Reactions",lines);
      }catch(ReflectiveOperationException|RuntimeException|LinkageError invalid){return unavailable("Native reaction data is unsupported or malformed. No partial definition was accepted.");}
   }
   private static Object read(Object value,String name)throws ReflectiveOperationException{return value.getClass().getMethod(name).invoke(value);}
   private static String id(Object value){String s=value instanceof ResourceLocation r?r.toString():text(value,192);ResourceLocation parsed=ResourceLocation.tryParse(s);if(parsed==null||!parsed.toString().equals(s))throw new IllegalArgumentException();return s;}
   private static String text(Object value,int max){if(!(value instanceof String s)||s.length()>max||s.codePoints().anyMatch(c->Character.isISOControl(c)||c==167))throw new IllegalArgumentException();return s;}
   private static String schools(Object value){if(!(value instanceof List<?> list)||list.isEmpty()||list.size()>8)throw new IllegalArgumentException();String result=String.join(", ",list.stream().map(v->"*".equals(v)?"any supported school (*)":id(v)).toList());if(result.length()>460)throw new IllegalArgumentException();return result;}
   private static String number(Object value){if(!(value instanceof Double d)||!Double.isFinite(d))throw new IllegalArgumentException();return Double.toString(d);}
   private static int integer(Object value){if(!(value instanceof Integer i)||i<0)throw new IllegalArgumentException();return i;}
}
