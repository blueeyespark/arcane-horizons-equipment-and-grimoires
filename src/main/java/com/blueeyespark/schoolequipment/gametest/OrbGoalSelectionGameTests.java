package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.PlanningTargetSearch;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class OrbGoalSelectionGameTests {
   private static PlanningTargetSearch.Entry orb(String path,int max){return new PlanningTargetSearch.Entry(ResourceLocation.tryParse("fixture:"+path),path,max);}
   @GameTest(template="empty") public static void orbSaveUsesPaintedIdAndMaximumNotLiveFilteredRow(GameTestHelper h){
      var a=orb("mana",3);var b=orb("power",5);var source=new ArrayList<>(List.of(a,b));
      var binding=new PlanningTargetSearch.PageBinding();binding.paint(source,0,1);source.set(0,b);
      h.assertTrue(binding.choose(0).equals(a)&&binding.choose(0).maximum()==3,"Orb goal followed unseen filter replacement or maximum");h.succeed();
   }
   @GameTest(template="empty") public static void orbFilterPageAndCloseInvalidationPreventsHiddenSave(GameTestHelper h){
      var binding=new PlanningTargetSearch.PageBinding();var source=List.of(orb("mana",3),orb("power",5));
      for(int i=0;i<3;i++){binding.paint(source,0,1);binding.clear();h.assertTrue(binding.choose(0)==null,"Filter/page/close kept a clickable old orb");}
      binding.paint(source,1,1);h.assertTrue(binding.choose(0).id().equals(source.get(1).id())&&binding.choose(1)==null,"Page bound hidden goal");h.succeed();
   }
   @GameTest(template="empty") public static void orbEmptySearchAndResizeDiscardOldPaintedGoal(GameTestHelper h){
      var binding=new PlanningTargetSearch.PageBinding();binding.paint(List.of(orb("mana",3)),0,1);binding.paint(List.of(),0,1);
      h.assertTrue(binding.choose(0)==null,"Empty filter saved previously visible orb");
      binding.paint(List.of(orb("power",5)),0,1);binding.clear();h.assertTrue(binding.choose(0)==null,"Resize before repaint saved stale goal");h.succeed();
   }
}
