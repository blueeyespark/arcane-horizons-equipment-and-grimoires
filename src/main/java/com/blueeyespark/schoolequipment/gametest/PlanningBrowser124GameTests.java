package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlanningBrowser124GameTests {
   private static ResourceLocation id(String s){return ResourceLocation.tryParse(s);}
   @GameTest(template="empty") public static void savedPlanSearchRetainsStableIdentityAndInputOrder(GameTestHelper h){
      var a=new BuildPlanProgress.View(UUID.randomUUID(),"Fire Spellblade",List.of());var b=new BuildPlanProgress.View(UUID.randomUUID(),"Support Mage",List.of());var c=new BuildPlanProgress.View(UUID.randomUUID(),"Fire Archer",List.of());var source=List.of(a,b,c);
      h.assertTrue(SavedPlanBrowser.filter(source,"  FIRE ").equals(List.of(a,c))&&SavedPlanBrowser.filter(source,"").equals(source)&&SavedPlanBrowser.filter(source,"absent").isEmpty()&&source.size()==3,"Filtering changed source identity/order or ignored query");h.succeed();
   }
   @GameTest(template="empty") public static void savedPlanCardsRemainInsideReadingBandAtEverySupportedHeight(GameTestHelper h){
      for(int height:new int[]{220,224,236,280,390}){h.assertTrue(SavedPlanBrowser.usable(320,height)&&SavedPlanBrowser.rows(height)>0,"Supported reading viewport has no rows");for(int row=0;row<SavedPlanBrowser.rows(height);row++)h.assertTrue(SavedPlanBrowser.rowY(row)>=80&&SavedPlanBrowser.rowY(row)+32<=height-52,"Plan card overlaps search/footer");}
      h.assertTrue(!SavedPlanBrowser.usable(319,220)&&!SavedPlanBrowser.usable(320,219),"Unsafe viewport accepted");h.succeed();
   }
   @GameTest(template="empty") public static void profileMatchRequiresSpellsOrderAndNativeSelectionNotOnlySchool(GameTestHelper h){
      var school=id("test:school");var a=id("test:a");var b=id("test:b");var profile=new GrimoireLoadoutProfiles.Profile(UUID.randomUUID(),"Planned",school,List.of(a,b),a);
      h.assertTrue(LoadoutProfileLayout.matchesCurrent(profile,school,Arrays.asList(a,b,null),a)&&!LoadoutProfileLayout.matchesCurrent(profile,school,List.of(a),a)&&!LoadoutProfileLayout.matchesCurrent(profile,school,List.of(b,a),a)&&!LoadoutProfileLayout.matchesCurrent(profile,school,List.of(a,b),b)&&!LoadoutProfileLayout.matchesCurrent(profile,id("test:other"),List.of(a,b),a),"Profile highlight treated a shared school as an equipped match");h.succeed();
   }
}
