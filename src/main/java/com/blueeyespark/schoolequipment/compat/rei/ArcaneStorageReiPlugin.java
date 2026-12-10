package com.blueeyespark.schoolequipment.compat.rei;
import com.blueeyespark.schoolequipment.client.BookArchiveScreen;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.transfer.*;
import me.shedaniel.rei.forge.REIPluginClient;
import me.shedaniel.rei.plugin.common.BuiltinPlugin;
import net.minecraft.network.chat.Component;
/** Direct optional REI adapter: native displays resolve by ID, never by casting them to JEI recipes. */
@REIPluginClient
public final class ArcaneStorageReiPlugin implements REIClientPlugin {
 @Override public void registerTransferHandlers(TransferHandlerRegistry registry){registry.register(new TransferHandler(){
  private boolean applies(Context c){var category=c.getDisplay().getCategoryIdentifier();return c.getContainerScreen() instanceof BookArchiveScreen&&java.util.List.of(BuiltinPlugin.CRAFTING,BuiltinPlugin.SMITHING,BuiltinPlugin.SMELTING,BuiltinPlugin.BLASTING,BuiltinPlugin.SMOKING,BuiltinPlugin.CAMPFIRE,BuiltinPlugin.STONE_CUTTING).contains(category);}
  @Override public ApplicabilityResult checkApplicable(Context c){return applies(c)?ApplicabilityResult.createApplicable():ApplicabilityResult.createNotApplicable();}
  @Override public Result handle(Context c){
   if(!applies(c))return Result.createNotApplicable();var screen=(BookArchiveScreen)c.getContainerScreen();var id=c.getDisplay().getDisplayLocation().orElse(null);
   if(id==null)return Result.createFailed(Component.literal("This display has no transferable native recipe ID.")).blocksFurtherHandling();
   String problem=screen.recipeTransferProblem(id);if(!problem.isEmpty())return Result.createFailed(Component.literal(problem)).blocksFurtherHandling();
   if(c.isActuallyCrafting()){screen.transferRecipe(id,c.isStackedCrafting());c.getMinecraft().setScreen(screen);}
   return Result.createSuccessful().blocksFurtherHandling();
  }
 });}
}
