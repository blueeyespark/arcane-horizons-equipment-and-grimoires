package com.blueeyespark.schoolequipment.policy;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
public final class PackControlRulesCheck {
 static void require(boolean v,String m){if(!v)throw new IllegalStateException(m);}
 public static void main(String[] args){
  var original=new ResourceLocation("dungeons_and_combat","bloodymancer");
  var other=new ResourceLocation("dungeons_and_combat","hermit");
  require(!PackControlPolicy.keepOriginal(true,List.of(),original),"Defaults changed provider replacement");
  require(PackControlPolicy.keepOriginal(false,List.of(),original),"Global opt-out failed");
  require(PackControlPolicy.keepOriginal(true,List.of(original.toString()),original),"Exact original selection failed");
  require(!PackControlPolicy.keepOriginal(true,List.of(original.toString()),other),"One opt-out changed another mob");
  require(!PackControlPolicy.keepOriginal(true,List.of(),null),"Unknown ID default changed");
  require(!PackControlPolicy.keepOriginal(true,List.of("other:bloodymancer"),original),"Namespace collision");
  require(!PackControlPolicy.keepOriginal(true,List.of(),original),"Re-enable did not restore provider");
  System.out.println("PASS: native defaults, global opt-out, exact per-mob selection, namespace isolation, unknown IDs and reversible re-enable.");
 }
}
