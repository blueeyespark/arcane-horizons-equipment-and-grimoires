import com.myday.sigilcast.core.*;
import com.blueeyespark.schoolequipment.compat.SigilRuneCapacity;
import java.util.*;
public class SigilRuneCapacityCheck {
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 static Map<String,String> snapshot(ShapeLibrary lib){var out=new TreeMap<String,String>();for(var tier:RuneTier.values())for(var g:lib.tier(tier))out.put(g.id(),g.shapeKey());return out;}
 static List<RuneCodex.SpellKey> keys(int count,boolean all){var out=new ArrayList<RuneCodex.SpellKey>();for(var tier:RuneTier.values())for(int i=0;i<(all||tier==RuneTier.COMMON?count:0);i++)out.add(new RuneCodex.SpellKey("test_"+tier.id()+":spell_"+i,tier));return out;}
 public static void main(String[] args)throws Exception {
  var lib=ShapeLibrary.get();var original=snapshot(lib);for(var tier:RuneTier.values())System.out.println("NATIVE_TIER "+tier+" shapes="+lib.tier(tier).size()+" strokes="+tier.minStrokes()+".."+tier.maxStrokes());
  SigilRuneCapacity.ensure(lib,keys(683,false));var keys=keys(1000,true);SigilRuneCapacity.ensure(lib,keys);var grown=snapshot(lib);
  require(original.entrySet().stream().allMatch(e->Objects.equals(grown.get(e.getKey()),e.getValue())),"Original glyph IDs or shapes changed");var ids=new HashSet<String>();var shapes=new HashSet<String>();
  for(var tier:RuneTier.values()){require(lib.tier(tier).size()>=1000,"Insufficient capacity for "+tier);for(var g:lib.tier(tier)){require(ids.add(g.id()),"Duplicate ID");require(shapes.add(g.shapeKey()),"Duplicate visual shape");require(tier.accepts(g.strokeCount()),"Invalid tier strokes");require(RuneGlyph.unpack(lib,g.packedId()).equals(g),"Packed ID did not round trip");require(lib.byId(g.id())==g,"ID lookup lost glyph");}}
  var codex=RuneCodex.of(keys);require(codex.size()==5000&&codex.isOneToOne(),"Complete 5000-spell catalog is not one-to-one");
  var ctor=ShapeLibrary.class.getDeclaredConstructor();ctor.setAccessible(true);var second=ctor.newInstance();SigilRuneCapacity.ensure(second,keys);require(snapshot(second).equals(grown),"Different request history changed deterministic rune IDs");
  int recognized=0;
  for(var tier:RuneTier.values()){
   var pool=codex.runesInTier(tier);for(int index=0;index<1000;index++){
    var target=pool.get(index);var match=GestureRecognizer.match(target.strokes(),pool,GestureRecognizer.DEFAULT_THRESHOLD);
    if(index%200==0)System.out.println("RECOGNIZE "+target.id()+" accepted="+match.accepted()+" accuracy="+match.accuracy()+" margin="+match.margin()+" selected="+(match.glyph()==null?"null":match.glyph().id()));
    require(match.accepted()&&match.glyph().equals(target),"Native recognition rejected exact glyph "+target.id());recognized++;
    if(index%200==0){var noisy=new ArrayList<Stroke>();for(var stroke:target.strokes()){var points=new ArrayList<Vec2>();for(int q=0;q<stroke.size();q++){var p=stroke.point(q);points.add(new Vec2(p.x()+.002*Math.sin(q+index+1),p.y()+.002*Math.cos(q+index+3)));}noisy.add(Stroke.of(points.toArray(Vec2[]::new)));}var rough=GestureRecognizer.match(noisy,pool,GestureRecognizer.DEFAULT_THRESHOLD);require(rough.accepted()&&rough.glyph().equals(target),"Native recognition rejected perturbed glyph "+target.id());}

   }
  }
  System.out.println("PASS: 5000 spells across every native tier; original glyphs preserved, global ID/shape uniqueness, native stroke constraints, packed-ID round trips, deterministic rebuilds and "+recognized+" full-tier recognition checks.");
 }
}
