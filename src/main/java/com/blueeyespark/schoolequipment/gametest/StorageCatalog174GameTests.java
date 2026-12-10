package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class StorageCatalog174GameTests {
   private static boolean inside(WorkshopDockLayout.Box child,WorkshopDockLayout.Box parent){return child.x()>=parent.x()&&child.y()>=parent.y()&&child.x()+child.width()<=parent.x()+parent.width()&&child.y()+child.height()<=parent.y()+parent.height();}
   @GameTest(template="empty") public static void catalogShowsAllSizesWithoutCoveringQuoteOrConfirmation(GameTestHelper h){
      for(int[] viewport:new int[][]{{240,200},{320,240},{480,258},{854,480},{1920,1080}}){
         var layout=ArchiveUpgradeLayout.at(viewport[0],viewport[1]);
         h.assertTrue(layout.frame().fits(viewport[0],viewport[1])&&layout.sizes().size()==19,"Catalog must fit and expose all 19 sizes");
         var parts=List.of(layout.catalog(),layout.details(),layout.status(),layout.refresh(),layout.buy());
         for(int i=0;i<parts.size();i++){h.assertTrue(inside(parts.get(i),layout.frame()),"Catalog control outside book frame");for(int j=i+1;j<parts.size();j++)h.assertTrue(!parts.get(i).overlaps(parts.get(j)),"Catalog, quote or confirmation overlap");}
         for(var tile:layout.sizes())h.assertTrue(tile.height()>=10&&inside(tile,layout.catalog()),"Expansion selector clipped or below font height");
         h.assertTrue(inside(layout.help(),layout.catalog()),"Storage limits help clipped");
      }h.succeed();
   }
   @GameTest(template="empty") public static void everyExpansionHasAnUnambiguousClickTarget(GameTestHelper h){
      for(int[] viewport:new int[][]{{240,200},{320,240},{480,258}}){var layout=ArchiveUpgradeLayout.at(viewport[0],viewport[1]);var targets=new ArrayList<>(layout.sizes());targets.add(layout.help());
         for(int i=0;i<targets.size();i++){var target=targets.get(i);double x=target.x()+target.width()/2d,y=target.y()+target.height()/2d;int matches=0;for(var other:targets)if(other.contains(x,y))matches++;h.assertTrue(matches==1,"Expansion click also hit another control");for(int j=i+1;j<targets.size();j++)h.assertTrue(!target.overlaps(targets.get(j)),"Size selectors overlap");}
      }h.succeed();
   }
}
