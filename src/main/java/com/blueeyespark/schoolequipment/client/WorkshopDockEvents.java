package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.storage.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,value=Dist.CLIENT)
public final class WorkshopDockEvents {
   private WorkshopDockEvents(){}
   @SubscribeEvent public static void logout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){WorkshopReturnContext.clear();}
   @SubscribeEvent public static void init(ScreenEvent.Init.Post event){
      if(!(event.getScreen() instanceof AbstractContainerScreen<?> screen)||WorkshopReturnContext.book()==null)return;
      if(screen instanceof BookArchiveScreen archive){WorkshopReturnContext.archive(true);WorkshopDockState.opened(archive.getMenu().initialWorkspace==ArchivePanelGeometry.Kind.ANVIL?BookServices.Service.ANVIL:archive.getMenu().initialWorkspace==ArchivePanelGeometry.Kind.SMITHING?BookServices.Service.SMITHING:archive.getMenu().initialWorkspace==ArchivePanelGeometry.Kind.CRAFTING?BookServices.Service.CRAFTING:BookServices.Service.VAULT);return;}
      var service=switch(screen.getTitle().getString()){case "Master Grimoire - Personal Vault","Master Grimoire - Archive"->BookServices.Service.VAULT;case "Master Grimoire - Crafting"->BookServices.Service.CRAFTING;case "Master Grimoire - Smithing"->BookServices.Service.SMITHING;case "Master Grimoire - Anvil"->BookServices.Service.ANVIL;default->null;};
      boolean nativeStation=service==null&&java.util.Arrays.stream(BookStation.values()).anyMatch(s->screen.getTitle().getString().equals("Master Grimoire - "+s.title()));
      if(nativeStation)service=BookServices.Service.CRAFTING;
      if(service==null)return;
      if(screen instanceof BookArchiveScreen){WorkshopReturnContext.archive(true);WorkshopDockState.opened(BookServices.Service.VAULT);return;}if(service==BookServices.Service.VAULT)WorkshopReturnContext.archive(screen instanceof BookArchiveScreen);WorkshopDockState.opened(service);
      var menu=bounds(screen);
      var embedded=screen instanceof GrimoireVaultScreen vault?vault.embeddedDockArea():null;
      var placement=WorkshopDockLayout.choose(screen.width,screen.height,menu,embedded,WorkshopDockState.savedX(screen.width),WorkshopDockState.savedY(screen.height),WorkshopDockState.horizontal());
      if(placement!=null){if(screen instanceof GrimoireVaultScreen vault)vault.setEmbeddedDock(placement.embedded());event.addListener(new WorkshopDockWidget(screen,nativeStation?null:service,placement,menu));}
   }
   public static WorkshopDockLayout.Box bounds(AbstractContainerScreen<?> screen){
      int extra=screen instanceof net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener recipes&&recipes.getRecipeBookComponent().isVisible()?177:0;
      return new WorkshopDockLayout.Box(screen.getGuiLeft()-extra,screen.getGuiTop(),screen.getXSize()+extra,screen.getYSize());
   }
}

