package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

/** Append native, tier-valid glyphs; never replace originals or duplicate spell bindings. */
public final class SigilRuneCapacity {
 private static final Map<Object,State> STATES=new WeakHashMap<>();
 private SigilRuneCapacity() {}
 public static synchronized Object ensure(Object library,List<?> spellKeys) {
  try {
   State state=STATES.get(library);
   if(state==null){state=new State(library);STATES.put(library,state);}
   Map<Object,Integer> demand=new LinkedHashMap<>();
   for(Object key:spellKeys){Object tier=key.getClass().getMethod("tier").invoke(key);demand.merge(tier,1,Integer::sum);}
   int rounds=state.rounds;
   for(int i=0;i<state.tiers.length;i++)rounds=Math.max(rounds,demand.getOrDefault(state.tiers[i],0)-state.baseSizes[i]);
   for(int size:state.baseSizes)if((long)size+rounds>65536)throw new IllegalStateException("SigilCast's 16-bit rune index is exhausted");
   // Always grow every tier in the same round-robin order. A later rebuild or a
   // different distribution of spell tiers therefore retains the exact ID prefix.
   int before=state.rounds;
   while(state.rounds<rounds){
    for(int i=0;i<state.tiers.length;i++)state.append(i);
    state.rounds++;
   }
   if(state.rounds>before)System.out.println("AH_SIGIL_RUNE_CAPACITY_READY rounds="+state.rounds+" demand="+demand);
   return library;
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Unsupported native SigilCast rune API",e);}
 }
 private static final class State {
  final Object[] tiers;
  final int[] baseSizes,minStrokes;
  final Random[] random;
  final List<List<Object>> glyphs=new ArrayList<>();
  final List<Object> footprints=new ArrayList<>();
  final Set<String> shapes=new HashSet<>();
  final Map<Object,List<Object>> byTier;
  final Map<String,Object> byId;
  final Method makeStroke,makeGlyph,footprint,tooSimilar,shapeKey,glyphId;
  int rounds;
  @SuppressWarnings("unchecked") State(Object library)throws ReflectiveOperationException {
   Class<?> lib=library.getClass();ClassLoader loader=lib.getClassLoader();
   Class<?> tier=Class.forName("com.myday.sigilcast.core.RuneTier",false,loader),stroke=Class.forName("com.myday.sigilcast.core.Stroke",false,loader),glyph=Class.forName("com.myday.sigilcast.core.RuneGlyph",false,loader),similarity=Class.forName("com.myday.sigilcast.core.ShapeSimilarity",false,loader),fp=Class.forName("com.myday.sigilcast.core.ShapeSimilarity$Footprint",false,loader);
   tiers=tier.getEnumConstants();baseSizes=new int[tiers.length];minStrokes=new int[tiers.length];random=new Random[tiers.length];
   Field bt=lib.getDeclaredField("byTier"),bi=lib.getDeclaredField("byId");bt.setAccessible(true);bi.setAccessible(true);byTier=(Map<Object,List<Object>>)bt.get(library);byId=(Map<String,Object>)bi.get(library);
   makeStroke=stroke.getMethod("of",double[].class);makeGlyph=glyph.getMethod("of",tier,int.class,List.class);glyphId=glyph.getMethod("id");
   footprint=similarity.getMethod("footprint",List.class);tooSimilar=lib.getDeclaredMethod("tooSimilar",fp,List.class);tooSimilar.setAccessible(true);shapeKey=lib.getDeclaredMethod("shapeKey",List.class);shapeKey.setAccessible(true);
   for(int i=0;i<tiers.length;i++){
    List<Object> original=byTier.get(tiers[i]);if(original==null)throw new IllegalStateException("Missing native rune tier");
    glyphs.add(new ArrayList<>(original));baseSizes[i]=original.size();minStrokes[i]=(int)tier.getMethod("minStrokes").invoke(tiers[i]);
    if(minStrokes[i]<1||minStrokes[i]>12)throw new IllegalStateException("Unsupported native stroke range");
    random[i]=new Random(0x415243414e455349L ^ ((Enum<?>)tiers[i]).name().hashCode());
    for(Object g:original){List<?> strokes=(List<?>)glyph.getMethod("strokes").invoke(g);footprints.add(footprint.invoke(null,strokes));shapes.add((String)shapeKey.invoke(null,strokes));}
   }
  }
  void append(int tierIndex)throws ReflectiveOperationException {
   for(int attempt=0;attempt<100000;attempt++){
    List<Object> strokes=candidate(random[tierIndex],minStrokes[tierIndex]);String key=(String)shapeKey.invoke(null,strokes);
    if(shapes.contains(key))continue;
    Object fp=footprint.invoke(null,strokes);if((boolean)tooSimilar.invoke(null,fp,footprints))continue;
    int index=glyphs.get(tierIndex).size();Object glyph=makeGlyph.invoke(null,tiers[tierIndex],index,strokes);String id=(String)glyphId.invoke(glyph);
    if(byId.containsKey(id))throw new IllegalStateException("Native rune ID collision: "+id);
    glyphs.get(tierIndex).add(glyph);byTier.put(tiers[tierIndex],List.copyOf(glyphs.get(tierIndex)));byId.put(id,glyph);shapes.add(key);footprints.add(fp);return;
   }
   throw new IllegalStateException("Could not generate a distinct native SigilCast rune for "+tiers[tierIndex]);
  }
  List<Object> candidate(Random rng,int count)throws ReflectiveOperationException {
   List<Object> strokes=new ArrayList<>();
   for(int stroke=0;stroke<count;stroke++){
    // Angular, continuous glyph strokes on an inset five-by-five lattice.
    // Native factories and similarity rejection enforce the same drawing model.
    int points=stroke==0?3+rng.nextInt(2):2+rng.nextInt(2);double[] xy=new double[points*2];int previous=-1;
    for(int p=0;p<points;p++){
     int cell;do{cell=rng.nextInt(25);}while(cell==previous || (previous>=0&&Math.abs(cell%5-previous%5)+Math.abs(cell/5-previous/5)<2));
     xy[p*2]=.16+(cell%5)*.17;xy[p*2+1]=.16+(cell/5)*.17;previous=cell;
    }
    strokes.add(makeStroke.invoke(null,(Object)xy));
   }return strokes;
  }
 }
}
