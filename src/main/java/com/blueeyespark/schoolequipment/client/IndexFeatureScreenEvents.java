package com.blueeyespark.schoolequipment.client;
import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.IndexFeature;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** All deep links pass the same feature policy, including pages opened from other pages. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,value=Dist.CLIENT)
public final class IndexFeatureScreenEvents {
   @SubscribeEvent public static void opening(ScreenEvent.Opening event){if(!(event.getNewScreen() instanceof GrimoireBookScreen page))return;var feature=IndexFeature.screen(page.getClass().getSimpleName());if(feature==null||ClientFeatureAccess.owned(feature))return;var book=page.unlockBook();if(book==null)return;
      if(!ClientIndexAccess.unlocked())event.setNewScreen(new IndexMilestoneScreen(page.unlockParent(),book,false));else event.setNewScreen(new IndexFeatureUnlockScreen(page.unlockParent(),book,feature,()->net.minecraft.client.Minecraft.getInstance().setScreen(page)));
   }
   private IndexFeatureScreenEvents(){}
}
