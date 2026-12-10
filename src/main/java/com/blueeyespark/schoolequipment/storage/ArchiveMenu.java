package com.blueeyespark.schoolequipment.storage;

import com.blueeyespark.schoolequipment.registry.ArchiveMenus;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import com.blueeyespark.schoolequipment.research.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

/** Native player/crafting slots share one menu. Aggregate archive entries use authenticated intents. */
public final class ArchiveMenu extends AbstractContainerMenu {
   public static final int CRAFT_RESULT=36,CRAFT_START=37,CRAFT_END=46;
   public static final int FURNACE_START=46,FURNACE_END=49,UNCRAFT_INPUT=49,UNCRAFT_PREVIEW=50,UNCRAFT_END=59,GRIND_START=59,GRIND_PREVIEW=61,GRIND_END=70,CUT_INPUT=70,CUT_PREVIEW=71,WORK_END=72;
   private final DataSlot furnaceState=DataSlot.standalone(),uncraftState=DataSlot.standalone(),burnPercent=DataSlot.standalone(),cookPercent=DataSlot.standalone(),uncraftCount=DataSlot.standalone(),uncraftPosition=DataSlot.standalone(),uncraftCost=DataSlot.standalone();
   private net.minecraft.world.Container furnace;
   private final SimpleContainer uncraftInput=new SimpleContainer(1){@Override public void setChanged(){super.setChanged();updateUncrafting();}};
   private final SimpleContainer uncraftPreview=new SimpleContainer(9);
   private final DataSlot grindState=DataSlot.standalone(),cutState=DataSlot.standalone(),grindPage=DataSlot.standalone(),grindBooks=DataSlot.standalone(),grindXp=DataSlot.standalone(),cutCount=DataSlot.standalone(),cutPosition=DataSlot.standalone();
   private final DataSlot[] grindProof=java.util.stream.IntStream.range(0,8).mapToObj(i->DataSlot.standalone()).toArray(DataSlot[]::new),cutProof=java.util.stream.IntStream.range(0,8).mapToObj(i->DataSlot.standalone()).toArray(DataSlot[]::new);
   private final SimpleContainer grindInputs=new SimpleContainer(2){@Override public void setChanged(){super.setChanged();updateProcessing();}},grindPreview=new SimpleContainer(9),cutInput=new SimpleContainer(1){@Override public void setChanged(){super.setChanged();updateProcessing();}},cutPreview=new SimpleContainer(1);
   private net.minecraft.resources.ResourceLocation cutRecipe;
   private boolean workCommit;private net.minecraft.resources.ResourceLocation uncraftRecipe;private long lastWork=Long.MIN_VALUE;
   private final CraftingContainer crafting=new TransientCraftingContainer(this,3,3);
   private final ResultContainer craftingResult=new ResultContainer();
   private final DataSlot anvilState=DataSlot.standalone(),smithingState=DataSlot.standalone(),anvilCost=DataSlot.standalone();
   private final ArchiveCombiners combiners;
   private final ArchiveStations stations;
   public ArchiveStations stations(){return stations;}
   private final DataSlot craftingState=DataSlot.standalone();private boolean removed;
   private final DataSlot recipeCount=DataSlot.standalone(),recipePosition=DataSlot.standalone();
   private List<net.minecraft.world.item.crafting.CraftingRecipe> matchingRecipes=List.of();
   private net.minecraft.resources.ResourceLocation selectedRecipe;
   private long lastRecipeCycle=Long.MIN_VALUE;
   public final ArchivePanelGeometry.Kind initialWorkspace;public final UUID book,session;private final Player actor;private final Level openedLevel;
   private long lastRequestTick=Long.MIN_VALUE;private int requestsThisTick;
   private long lastInventoryDepositTick=Long.MIN_VALUE;
   private int sequence,lastRevision=-1,row;private String query="";private ArchiveGrid.Sort sort=ArchiveGrid.Sort.NAME;
   public ArchiveMenu(int id,Inventory inventory,UUID book,UUID session){this(id,inventory,book,session,ArchivePanelGeometry.Kind.VAULT);}
   public ArchiveMenu(int id,Inventory inventory,UUID book,UUID session,ArchivePanelGeometry.Kind initialWorkspace){
      super(ArchiveMenus.ARCHIVE.get(),id);this.book=book;this.session=session;this.initialWorkspace=initialWorkspace;actor=inventory.player;openedLevel=actor.level();
      for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inventory,c+r*9+9,8+c*18,158+r*18));
      for(int c=0;c<9;c++)addSlot(new Slot(inventory,c,8+c*18,216));
      combiners=new ArchiveCombiners(id,inventory,book,()->combinerAllowed(false),()->combinerAllowed(true));
      stations=new ArchiveStations(id,inventory,book,()->stillValid(actor));
      // The screen projects these native slots into its movable panel; offscreen coordinates keep vanilla hit-testing separate.
      addSlot(new ResultSlot(actor,crafting,craftingResult,0,-10000,-10000){
         @Override public boolean isActive(){return false;}
         @Override public boolean mayPickup(Player p){return craftingResultAllowed(p);}
      });
      for(int i=0;i<9;i++)addSlot(new Slot(crafting,i,-10000,-10000){
         @Override public boolean isActive(){return false;}
         @Override public boolean mayPlace(ItemStack stack){return craftingAllowed(actor);}
         @Override public boolean mayPickup(Player p){return craftingAllowed(p);}
      });addDataSlot(craftingState);addDataSlot(recipeCount);addDataSlot(recipePosition);
      furnace=actor instanceof ServerPlayer server?BookFurnaces.get(server.serverLevel()).hearth(actor.getUUID()):new SimpleContainer(3);
      if(furnace==null)furnace=new SimpleContainer(3);
      for(int i=0;i<3;i++){final int slot=i;addSlot(new Slot(furnace,i,-10000,-10000){
         @Override public boolean isActive(){return false;}
         @Override public boolean mayPlace(ItemStack item){return slot!=2&&workspaceAllowed(IndexFeature.FURNACE)&&BookVaults.storable(item)&&(slot!=1||BookFurnaces.fuel(item)>0);}
         @Override public boolean mayPickup(Player p){return workspaceAllowed(IndexFeature.FURNACE);}
         @Override public void onTake(Player p,ItemStack stack){super.onTake(p,stack);if(slot==2&&p instanceof ServerPlayer server){BookFurnaces.get(server.serverLevel()).completeOutput(p.getUUID(),server,stack);}}
      });}
      addSlot(new Slot(uncraftInput,0,-10000,-10000){@Override public boolean isActive(){return false;}@Override public boolean mayPlace(ItemStack item){return workspaceAllowed(IndexFeature.UNCRAFTING)&&ArchiveUncrafting.plain(item);}@Override public boolean mayPickup(Player p){return workspaceAllowed(IndexFeature.UNCRAFTING);}});
      for(int i=0;i<9;i++)addSlot(new Slot(uncraftPreview,i,-10000,-10000){@Override public boolean isActive(){return false;}@Override public boolean mayPlace(ItemStack item){return false;}@Override public boolean mayPickup(Player p){return false;}});
      for(int i=0;i<2;i++)addSlot(new Slot(grindInputs,i,-10000,-10000){@Override public boolean isActive(){return false;}@Override public boolean mayPlace(ItemStack item){return workspaceAllowed(IndexFeature.GRINDSTONE)&&BookVaults.storable(item);}@Override public int getMaxStackSize(){return 1;}@Override public boolean mayPickup(Player p){return workspaceAllowed(IndexFeature.GRINDSTONE);}});
      for(int i=0;i<9;i++)addSlot(new Slot(grindPreview,i,-10000,-10000){@Override public boolean isActive(){return false;}@Override public boolean mayPlace(ItemStack item){return false;}@Override public boolean mayPickup(Player p){return false;}});
      addSlot(new Slot(cutInput,0,-10000,-10000){@Override public boolean isActive(){return false;}@Override public boolean mayPlace(ItemStack item){return workspaceAllowed(IndexFeature.STONECUTTER)&&BookVaults.storable(item);}@Override public boolean mayPickup(Player p){return workspaceAllowed(IndexFeature.STONECUTTER);}});
      addSlot(new Slot(cutPreview,0,-10000,-10000){@Override public boolean isActive(){return false;}@Override public boolean mayPlace(ItemStack item){return false;}@Override public boolean mayPickup(Player p){return false;}});
      for(var value:List.of(grindState,cutState,grindPage,grindBooks,grindXp,cutCount,cutPosition))addDataSlot(value);for(var value:grindProof)addDataSlot(value);for(var value:cutProof)addDataSlot(value);
      for(var value:List.of(furnaceState,uncraftState,burnPercent,cookPercent,uncraftCount,uncraftPosition,uncraftCost))addDataSlot(value);
      for(int i=ArchiveCombiners.ANVIL;i<ArchiveCombiners.END;i++)addSlot(combiners.proxy(i));
      addDataSlot(anvilState);addDataSlot(smithingState);addDataSlot(anvilCost);
      for(int i=ArchiveStations.START;i<ArchiveStations.END;i++)addSlot(stations.proxy(i));addDataSlots(stations.data());

   }
   public boolean combinerOpen(boolean smith){return (smith?smithingState:anvilState).get()==1;}
   public int anvilCost(){return anvilCost.get();}
   private boolean combinerAllowed(boolean smith){return combinerOpen(smith)&&stillValid(actor)&&(actor.level().isClientSide||BookServices.allowed(actor,book,smith?BookServices.Service.SMITHING:BookServices.Service.ANVIL));}
   private boolean combinerButton(int button){boolean smith=button==26||button==27||button==29;boolean close=button==25||button==27;
      if(close){combiners.clear(smith);(smith?smithingState:anvilState).set(0);return true;}
      if(!BookServices.allowed(actor,book,smith?BookServices.Service.SMITHING:BookServices.Service.ANVIL)||(button==28||button==29)&&!getCarried().isEmpty())return false;
      if(button==28||button==29){combiners.clear(smith);return true;}
      (smith?smithingState:anvilState).set(1);broadcastChanges();return true;
   }
   @Override public boolean stillValid(Player player){return !removed&&player==actor&&player.level()==openedLevel&&(player.level().isClientSide||BookServices.allowed(player,book,BookServices.Service.VAULT));}
   @Override public void clicked(int index,int button,ClickType type,Player player){
      if(!stillValid(player))return;if(index>=CRAFT_RESULT&&index<CRAFT_END&&!craftingAllowed(player))return;
      if(index>=FURNACE_START&&index<FURNACE_END&&!workspaceAllowed(IndexFeature.FURNACE))return;
      if(index>=UNCRAFT_INPUT&&index<UNCRAFT_END&&(!workspaceAllowed(IndexFeature.UNCRAFTING)||index!=UNCRAFT_INPUT))return;
      if(index>=GRIND_START&&index<GRIND_END&&(!workspaceAllowed(IndexFeature.GRINDSTONE)||index>=GRIND_PREVIEW))return;
      if(index>=CUT_INPUT&&index<WORK_END&&(!workspaceAllowed(IndexFeature.STONECUTTER)||index!=CUT_INPUT))return;
      if(index>=ArchiveCombiners.ANVIL&&index<ArchiveCombiners.END&&!combiners.allowed(index))return;
      if(index>=ArchiveStations.START&&index<ArchiveStations.END&&!stations.allowed(index))return;
      super.clicked(index,button,type,player);
   }
   public boolean processingOpen(boolean grinding){return (grinding?grindState:cutState).get()==1;}
   public boolean furnaceOpen(){return furnaceState.get()==1;}public boolean uncraftOpen(){return uncraftState.get()==1;}
   public int burnPercent(){return burnPercent.get();}public int cookPercent(){return cookPercent.get();}
   public int uncraftCount(){return uncraftCount.get();}public int uncraftPosition(){return uncraftPosition.get();}public int uncraftCost(){return uncraftCost.get();}
   private boolean workspaceAllowed(IndexFeature feature){return stillValid(actor)&&(feature==IndexFeature.FURNACE?furnaceOpen():feature==IndexFeature.GRINDSTONE?grindState.get()==1:feature==IndexFeature.STONECUTTER?cutState.get()==1:uncraftOpen())&&(actor.level().isClientSide||BookServices.allowed(actor,book,BookServices.Service.CRAFTING)&&IndexFeatureAccess.get(((ServerPlayer)actor).serverLevel()).owned(actor.getUUID(),feature)&&(feature!=IndexFeature.FURNACE||!BookFurnaces.get(((ServerPlayer)actor).serverLevel()).readOnly()));}
   private void updateUncrafting(){
      if(workCommit||!(actor instanceof ServerPlayer)||!workspaceAllowed(IndexFeature.UNCRAFTING))return;
      var plans=ArchiveUncrafting.plans(actor,uncraftInput.getItem(0));int selected=0;for(int i=0;i<plans.size();i++)if(plans.get(i).recipe().equals(uncraftRecipe))selected=i;
      uncraftPreview.clearContent();uncraftCount.set(plans.size());uncraftPosition.set(plans.isEmpty()?0:selected+1);uncraftCost.set(0);
      if(plans.isEmpty()){uncraftRecipe=null;return;}var plan=plans.get(selected);uncraftRecipe=plan.recipe();uncraftCost.set(plan.cost());var items=plan.ingredients();for(int i=0;i<items.size();i++)uncraftPreview.setItem(i,items.get(i));
   }
   public UUID uncraftToken(){var preview=new ArrayList<ItemStack>();for(int i=0;i<9;i++)preview.add(uncraftPreview.getItem(i));return ArchiveUncrafting.token(uncraftInput.getItem(0),preview,uncraftCost.get(),uncraftPosition.get());}
   private boolean recoverUncraft(UUID token,boolean maximum){
      if(!workspaceAllowed(IndexFeature.UNCRAFTING)||!getCarried().isEmpty())return false;updateUncrafting();if(!uncraftToken().equals(token))return false;
      var plan=ArchiveUncrafting.plans(actor,uncraftInput.getItem(0)).stream().filter(v->v.recipe().equals(uncraftRecipe)).findFirst().orElse(null);if(plan==null)return false;var source=uncraftInput.getItem(0).copy();int sets=maximum?source.getCount()/plan.cost():1;var outputs=plan.ingredients().stream().map(s->s.copyWithCount(s.getCount()*sets)).toList();boolean paid;
      workCommit=true;try{paid=data().depositBatchExact(actor.getUUID(),data().revision(actor.getUUID()),outputs,()->{if(!ItemStack.matches(source,uncraftInput.getItem(0))||source.getCount()<plan.cost()*sets)return false;uncraftInput.removeItem(0,plan.cost()*sets);return true;});}finally{workCommit=false;}
      updateUncrafting();return paid;
   }
   private static void proof(DataSlot[] slots,UUID value){long a=value.getMostSignificantBits(),b=value.getLeastSignificantBits();for(int i=0;i<4;i++){slots[i].set((int)(a>>>(i*16))&65535);slots[i+4].set((int)(b>>>(i*16))&65535);}}
   private static UUID proof(DataSlot[] slots){long a=0,b=0;for(int i=0;i<4;i++){a|=(long)(slots[i].get()&65535)<<(i*16);b|=(long)(slots[i+4].get()&65535)<<(i*16);}return new UUID(a,b);}
   public UUID processingToken(boolean grinding){return proof(grinding?grindProof:cutProof);}
   public int grindingBooks(){return grindBooks.get();}public int grindingPage(){return grindPage.get();}public int grindingXp(){return grindXp.get();}public int cuttingCount(){return cutCount.get();}public int cuttingPosition(){return cutPosition.get();}
   private void updateProcessing(){
      if(workCommit||!(actor instanceof ServerPlayer))return;
      if(workspaceAllowed(IndexFeature.GRINDSTONE)){grindPreview.clearContent();var plan=ArchiveGrinding.plan(actor,grindInputs.getItem(0),grindInputs.getItem(1));grindBooks.set(0);grindXp.set(0);proof(grindProof,new UUID(0,0));if(plan.isPresent()){var p=plan.get();var books=p.books();int page=Math.min(grindPage.get(),Math.max(0,(books.size()-1)/8));grindPage.set(page);grindBooks.set(books.size());grindXp.set(p.minimumXp());grindPreview.setItem(0,p.cleaned());for(int i=0;i<8&&page*8+i<books.size();i++)grindPreview.setItem(i+1,books.get(page*8+i));proof(grindProof,p.token());}}
      if(workspaceAllowed(IndexFeature.STONECUTTER)){cutPreview.clearContent();var plans=ArchiveStonecutting.plans(actor,cutInput.getItem(0));int index=0;for(int i=0;i<plans.size();i++)if(plans.get(i).recipe().equals(cutRecipe))index=i;cutCount.set(plans.size());cutPosition.set(plans.isEmpty()?0:index+1);proof(cutProof,new UUID(0,0));if(!plans.isEmpty()){var plan=plans.get(index);cutRecipe=plan.recipe();cutPreview.setItem(0,plan.output());proof(cutProof,plan.token());}}
   }
   private boolean process(boolean grinding,UUID token){
      var feature=grinding?IndexFeature.GRINDSTONE:IndexFeature.STONECUTTER;if(!workspaceAllowed(feature)||!getCarried().isEmpty())return false;updateProcessing();if(!processingToken(grinding).equals(token)||token.equals(new UUID(0,0)))return false;
      var inputs=grinding?grindInputs:cutInput;var first=inputs.getItem(0).copy();var second=grinding?inputs.getItem(1).copy():ItemStack.EMPTY;
      if(grinding){var plan=ArchiveGrinding.plan(actor,first,second).orElse(null);if(plan==null||!plan.token().equals(token))return false;boolean paid;workCommit=true;try{paid=data().depositBatchExact(actor.getUUID(),data().revision(actor.getUUID()),plan.books(),()->{if(!ItemStack.matches(first,inputs.getItem(0))||!ItemStack.matches(second,inputs.getItem(1)))return false;inputs.clearContent();setCarried(plan.cleaned());return true;});}finally{workCommit=false;}if(paid){int xp=plan.minimumXp()+(plan.maximumXp()>plan.minimumXp()?actor.getRandom().nextInt(plan.maximumXp()-plan.minimumXp()+1):0);if(xp>0)BookExperience.award((ServerPlayer)actor,xp);}updateProcessing();return paid;}
      var plan=ArchiveStonecutting.plans(actor,first).stream().filter(p->p.recipe().equals(cutRecipe)&&p.token().equals(token)).findFirst().orElse(null);if(plan==null)return false;boolean paid;workCommit=true;try{paid=data().depositBatchExact(actor.getUUID(),data().revision(actor.getUUID()),List.of(plan.output()),()->{if(!ItemStack.matches(first,inputs.getItem(0)))return false;inputs.removeItem(0,1);return true;});}finally{workCommit=false;}if(paid&&actor instanceof ServerPlayer server){plan.output().onCraftedBy(actor.level(),actor,plan.output().getCount());actor.level().getRecipeManager().byKey(plan.recipe()).ifPresent(recipe->server.awardRecipes(List.of(recipe)));}updateProcessing();return paid;
   }
   private boolean workButton(int button){
      if(button>=10){
         var feature=button==10||button==11||button==14?IndexFeature.GRINDSTONE:IndexFeature.STONECUTTER;var state=feature==IndexFeature.GRINDSTONE?grindState:cutState;
         if(button==10||button==12){if(!BookServices.allowed(actor,book,BookServices.Service.CRAFTING)||!IndexFeatureAccess.get(((ServerPlayer)actor).serverLevel()).owned(actor.getUUID(),feature))return false;state.set(1);updateProcessing();broadcastChanges();return true;}
         if(button==11||button==13){state.set(0);if(feature==IndexFeature.GRINDSTONE){grindPreview.clearContent();clearContainer(actor,grindInputs);}else{cutPreview.clearContent();clearContainer(actor,cutInput);}return true;}
         if(!workspaceAllowed(feature))return false;long now=actor.level().getGameTime();if(lastWork!=Long.MIN_VALUE&&now-lastWork<4)return false;lastWork=now;
         if(button==14)grindPage.set((grindPage.get()+1)%Math.max(1,(grindBooks.get()+7)/8));else{var plans=ArchiveStonecutting.plans(actor,cutInput.getItem(0));if(plans.size()>1)cutRecipe=plans.get(cutPosition.get()%plans.size()).recipe();}updateProcessing();broadcastChanges();return true;
      }
      if(button==9)return false; // Consuming actions require the session/sequence/revision + preview token packet.

      if(button==4||button==6){var feature=button==4?IndexFeature.FURNACE:IndexFeature.UNCRAFTING;if(!BookServices.allowed(actor,book,BookServices.Service.CRAFTING)||!IndexFeatureAccess.get(((ServerPlayer)actor).serverLevel()).owned(actor.getUUID(),feature))return false;(button==4?furnaceState:uncraftState).set(1);updateUncrafting();broadcastChanges();return true;}
      if(button==5){furnaceState.set(0);return true;}if(button==7){uncraftState.set(0);uncraftPreview.clearContent();clearContainer(actor,uncraftInput);return true;}
      if(!workspaceAllowed(IndexFeature.UNCRAFTING)||!getCarried().isEmpty())return false;long now=actor.level().getGameTime();if(lastWork!=Long.MIN_VALUE&&now-lastWork<5)return false;lastWork=now;updateUncrafting();
      var plans=ArchiveUncrafting.plans(actor,uncraftInput.getItem(0));if(plans.isEmpty())return false;
      if(button==8){int index=Math.max(0,uncraftPosition.get()-1);uncraftRecipe=plans.get((index+1)%plans.size()).recipe();updateUncrafting();broadcastChanges();return true;}
      return false;
   }

   public boolean craftingOpen(){return craftingState.get()==1;}
   public int recipeCount(){return recipeCount.get();}
   public int recipePosition(){return recipePosition.get();}
   private boolean craftingAllowed(Player p){return p==actor&&craftingOpen()&&stillValid(p)&&(p.level().isClientSide||BookServices.allowed(p,book,BookServices.Service.CRAFTING));}
   private boolean craftingResultAllowed(Player p){
      if(!craftingAllowed(p))return false;if(p.level().isClientSide)return true;
      try{var selected=p.level().getRecipeManager().byKey(selectedRecipe);if(selected.isEmpty()||!(selected.get() instanceof net.minecraft.world.item.crafting.CraftingRecipe recipe)||!recipe.matches(crafting,p.level()))return false;
         var assembled=recipe.assemble(crafting,p.level().registryAccess());if(!assembled.isItemEnabled(p.level().enabledFeatures())||!assembled.save(new net.minecraft.nbt.CompoundTag()).equals(craftingResult.getItem(0).save(new net.minecraft.nbt.CompoundTag())))return false;
         net.minecraftforge.common.ForgeHooks.setCraftingPlayer(p);
         return ArchiveRecipeChoices.sameRemainders(recipe.getRemainingItems(crafting),p.level().getRecipeManager().getRemainingItemsFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,crafting,p.level()));
      }catch(RuntimeException|LinkageError unavailable){return false;}finally{net.minecraftforge.common.ForgeHooks.setCraftingPlayer(null);}
   }
   @Override public boolean clickMenuButton(Player p,int button){
      if(!(p instanceof ServerPlayer server)||!stillValid(p)||button<0||button>=68)return false;
      if(button>=30){boolean changed=stations.button(button);broadcastChanges();if(changed)send("");return changed;}
      if(button>=24)return combinerButton(button);
      if(button>=16){var station=BookStation.button(button);if(!getCarried().isEmpty()||station==null)return false;boolean changed=stations.button(32+station.ordinal()*3);broadcastChanges();if(changed)send("");return changed;}
      if(button>=4)return workButton(button);
      if(button==3){
         if(!craftingAllowed(p))return false;long now=p.level().getGameTime();if(lastRecipeCycle!=Long.MIN_VALUE&&now-lastRecipeCycle<4)return false;lastRecipeCycle=now;
         slotsChanged(crafting);if(matchingRecipes.size()<2)return false;
         int index=ArchiveRecipeChoices.selected(matchingRecipes,selectedRecipe);selectedRecipe=matchingRecipes.get((index+1)%matchingRecipes.size()).getId();slotsChanged(crafting);broadcastChanges();return true;
      }
      if(button==0){if(!BookServices.allowed(p,book,BookServices.Service.CRAFTING))return false;craftingState.set(1);slotsChanged(crafting);}
      else if(button==1)closeCrafting(p);else{if(!craftingAllowed(p))return false;closeCrafting(p);craftingState.set(1);slotsChanged(crafting);}broadcastChanges();return true;
   }
   private void closeCrafting(Player p){craftingState.set(0);selectedRecipe=null;matchingRecipes=List.of();recipeCount.set(0);recipePosition.set(0);craftingResult.clearContent();if(!p.level().isClientSide)clearContainer(p,crafting);}
   @Override public void removed(Player p){if(removed)return;removed=true;stations.close();combiners.close();anvilState.set(0);smithingState.set(0);super.removed(p);closeCrafting(p);uncraftState.set(0);uncraftPreview.clearContent();if(!p.level().isClientSide){clearContainer(p,uncraftInput);grindState.set(0);cutState.set(0);grindPreview.clearContent();cutPreview.clearContent();clearContainer(p,grindInputs);clearContainer(p,cutInput);}}
   @Override public void slotsChanged(net.minecraft.world.Container changed){
      if(!(actor instanceof ServerPlayer server))return;ItemStack result=ItemStack.EMPTY;
      matchingRecipes=List.of();recipeCount.set(0);recipePosition.set(0);
      if(craftingAllowed(actor))try{
         net.minecraftforge.common.ForgeHooks.setCraftingPlayer(actor);
         try{matchingRecipes=ArchiveRecipeChoices.matching(actor.level().getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING),crafting,actor.level(),actor.level().getRecipeManager().getRemainingItemsFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,crafting,actor.level()));}
         finally{net.minecraftforge.common.ForgeHooks.setCraftingPlayer(null);}
         int index=ArchiveRecipeChoices.selected(matchingRecipes,selectedRecipe);
         if(index>=0){var recipe=matchingRecipes.get(index);selectedRecipe=recipe.getId();recipeCount.set(matchingRecipes.size());recipePosition.set(index+1);
            if(craftingResult.setRecipeUsed(actor.level(),server,recipe)){
               var assembled=recipe.assemble(crafting,actor.level().registryAccess());if(assembled.isItemEnabled(actor.level().enabledFeatures()))result=assembled;
            }
         }else selectedRecipe=null;
      }catch(RuntimeException|LinkageError unsupported){result=ItemStack.EMPTY;}
      craftingResult.setItem(0,result);setRemoteSlot(CRAFT_RESULT,result);
      server.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(containerId,incrementStateId(),CRAFT_RESULT,result));
   }
   @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot){return !ArchiveStations.result(slot.index)&&slot.container!=craftingResult&&slot.index!=ArchiveCombiners.ANVIL_RESULT&&slot.index!=ArchiveCombiners.SMITHING_RESULT&&super.canTakeItemForPickAll(stack,slot);}
   private BookArchiveData data(){return BookArchiveData.get(((ServerPlayer)actor).serverLevel());}
   @Override public ItemStack quickMoveStack(Player player,int index){
      if(!(player instanceof ServerPlayer)||!stillValid(player)||index<0||index>=slots.size())return ItemStack.EMPTY;
      if(index>=ArchiveStations.START){
         if(!stations.allowed(index))return ItemStack.EMPTY;var station=ArchiveStations.station(index);
         if(station.ordinal()<3){stations.shiftNative(index);broadcastChanges();return ItemStack.EMPTY;}
         if(ArchiveStations.result(index)){if(getCarried().isEmpty()&&stations.store(station)){broadcastChanges();send("Completed output stored.");}return ItemStack.EMPTY;}
         var slot=slots.get(index);var item=slot.getItem();var before=item.copy();if(item.isEmpty()||!moveItemStackTo(item,0,36,true))return ItemStack.EMPTY;if(item.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();return before;
      }
      if(index>=ArchiveCombiners.ANVIL){
         if(!combiners.allowed(index))return ItemStack.EMPTY;
         if(combiners.result(index)){var before=slots.get(index).getItem().copy();if(!getCarried().isEmpty()||!combiners.storeResult(index>=ArchiveCombiners.SMITHING,data()))return ItemStack.EMPTY;broadcastChanges();send("Result stored. Native ingredients and XP charged once.");return ItemStack.EMPTY;}
         var slot=slots.get(index);var item=slot.getItem();var before=item.copy();if(item.isEmpty()||!moveItemStackTo(item,0,36,true))return ItemStack.EMPTY;if(item.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();return before;
      }
      if(index>=FURNACE_START){
         boolean allowed=index<FURNACE_END&&workspaceAllowed(IndexFeature.FURNACE)||index==UNCRAFT_INPUT&&workspaceAllowed(IndexFeature.UNCRAFTING)||index>=GRIND_START&&index<GRIND_PREVIEW&&workspaceAllowed(IndexFeature.GRINDSTONE)||index==CUT_INPUT&&workspaceAllowed(IndexFeature.STONECUTTER);if(!allowed)return ItemStack.EMPTY;
         var slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;var item=slot.getItem();var before=item.copy();if(!moveItemStackTo(item,0,36,true))return ItemStack.EMPTY;if(item.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();slot.onTake(player,before.copyWithCount(before.getCount()-item.getCount()));return before;
      }
      if(index>=CRAFT_RESULT)return quickMoveCraft(player,index);
      var slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;var before=slot.getItem().copy();var rest=data().deposit(actor.getUUID(),data().revision(actor.getUUID()),before);
      if(rest.getCount()==before.getCount()){send(depositNotice(data(),data().revision(actor.getUUID()),before));return ItemStack.EMPTY;}slot.set(rest);slot.setChanged();if(!rest.isEmpty())send("Deposited "+(before.getCount()-rest.getCount())+" items. Remaining items stayed in your inventory.");return before;
   }
   private ItemStack quickMoveCraft(Player player,int index){
      if(!craftingAllowed(player))return ItemStack.EMPTY;var slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
      if(index==CRAFT_RESULT&&!craftingResultAllowed(player))return ItemStack.EMPTY;
      var stack=slot.getItem();var original=stack.copy();
      if(index==CRAFT_RESULT)stack.getItem().onCraftedBy(stack,player.level(),player);
      if(!moveItemStackTo(stack,0,36,true))return ItemStack.EMPTY;
      if(index==CRAFT_RESULT)slot.onQuickCraft(stack,original);
      if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
      if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
      slot.onTake(player,stack);if(index==CRAFT_RESULT)player.drop(stack,false);return original;
   }
   public void request(ArchiveRequestPacket p){try{handleRequest(p);}catch(RuntimeException|LinkageError unavailable){send("Item/provider inspection unavailable. Refresh before retrying.");}}
   private void handleRequest(ArchiveRequestPacket p){
      if(!(actor instanceof ServerPlayer server)||!stillValid(actor)||p.menu()!=containerId||!p.session().equals(session)||p.sequence()<=sequence)return;
      sequence=p.sequence();long now=actor.level().getGameTime();if(now!=lastRequestTick){lastRequestTick=now;requestsThisTick=0;}if(++requestsThisTick>4){send("Please wait briefly, then try again.");return;}String notice="";var store=data();var view=store.view(actor.getUUID());
      if(p.action()!=ArchiveRequestPacket.Action.VIEW&&p.revision()!=view.revision())notice="Archive changed. Review the refreshed items.";
      else if(view.readOnly())notice="Archive data is preserved read-only.";
      else if(p.action()==ArchiveRequestPacket.Action.RENAME_ANVIL){if(!combinerAllowed(false)||p.query().length()>50)notice="Open your unlocked Anvil first.";else combiners.rename(p.query());}
      else if(p.action()==ArchiveRequestPacket.Action.FILL_UNCRAFT_RECIPE||p.action()==ArchiveRequestPacket.Action.FILL_UNCRAFT_RECIPE_MAX){
         if(!getCarried().isEmpty())notice="Put down the cursor stack before selecting recovery.";
         else if(lastInventoryDepositTick!=Long.MIN_VALUE&&now-lastInventoryDepositTick<10)notice="Please wait briefly before moving more ingredients.";
         else{lastInventoryDepositTick=now;net.minecraftforge.common.ForgeHooks.setCraftingPlayer(actor);try{notice=fillRecovery(store,view,p.query(),p.action()==ArchiveRequestPacket.Action.FILL_UNCRAFT_RECIPE_MAX);}finally{net.minecraftforge.common.ForgeHooks.setCraftingPlayer(null);}}
      }
      else if(p.action()==ArchiveRequestPacket.Action.FILL_RECIPE||p.action()==ArchiveRequestPacket.Action.FILL_RECIPE_MAX){
         if(!getCarried().isEmpty())notice="Put down the cursor stack before transferring ingredients.";
         else if(lastInventoryDepositTick!=Long.MIN_VALUE&&now-lastInventoryDepositTick<10)notice="Please wait briefly before moving more ingredients.";
         else{lastInventoryDepositTick=now;notice=fillRecipe(store,view,p.query(),p.action()==ArchiveRequestPacket.Action.FILL_RECIPE_MAX);}
      }
      else if(p.action()==ArchiveRequestPacket.Action.RESTOCK_CRAFTING||p.action()==ArchiveRequestPacket.Action.RESTOCK_CRAFTING_MAX){
         if(!craftingAllowed(actor))notice="Open your unlocked Crafting tab first.";
         else if(!getCarried().isEmpty())notice="Put down the cursor stack before restocking crafting.";
         else if(lastInventoryDepositTick!=Long.MIN_VALUE&&now-lastInventoryDepositTick<10)notice="Please wait briefly before moving more storage items.";
         else{lastInventoryDepositTick=now;notice=restockCrafting(store,view,p.action()==ArchiveRequestPacket.Action.RESTOCK_CRAFTING_MAX);}
      }
      else if(p.action()==ArchiveRequestPacket.Action.RECOVER_ENCHANTMENTS||p.action()==ArchiveRequestPacket.Action.CUT_STONE){boolean done=process(p.action()==ArchiveRequestPacket.Action.RECOVER_ENCHANTMENTS,p.entry());notice=done?"Workspace completed. Outputs retained.":"No input consumed. Check the current preview, cursor and storage space.";}
      else if(p.action()==ArchiveRequestPacket.Action.RECOVER_UNCRAFT||p.action()==ArchiveRequestPacket.Action.RECOVER_UNCRAFT_MAX){
         boolean recovered=recoverUncraft(p.entry(),p.action()==ArchiveRequestPacket.Action.RECOVER_UNCRAFT_MAX);notice=recovered?"Recovered ingredients into Arcane Storage.":"Recovery not applied. Review the input and preview, put down the cursor, and make room for every ingredient.";
      }
      else if(p.action()==ArchiveRequestPacket.Action.RESTOCK_FURNACE||p.action()==ArchiveRequestPacket.Action.STORE_FURNACE_OUTPUT){
         if(!workspaceAllowed(IndexFeature.FURNACE)||!getCarried().isEmpty())notice="Open your unlocked Furnace and put down the cursor stack.";
         else if(p.action()==ArchiveRequestPacket.Action.STORE_FURNACE_OUTPUT){var source=furnace.getItem(2).copy();if(!source.isEmpty()&&store.depositBatchExact(actor.getUUID(),view.revision(),List.of(source),()->{if(!ItemStack.matches(source,furnace.getItem(2)))return false;furnace.setItem(2,ItemStack.EMPTY);return true;}))BookFurnaces.get(server.serverLevel()).completeOutput(actor.getUUID(),server,source);else notice="No output moved. Make room for the complete output stack.";}
         else{var requests=new ArrayList<BookArchiveData.Withdrawal>();var destinations=new ArrayList<Integer>();
            for(int i=0;i<2;i++){var template=furnace.getItem(i);if(template.isEmpty()&&i==0)continue;var sample=template.isEmpty()?new ItemStack(net.minecraft.world.item.Items.COAL):template;
               final ItemStack match=sample;var entry=view.items().stream().filter(v->ItemStack.isSameItemSameTags(v.sample(),match)).findFirst().orElse(null);if(entry==null)continue;int amount=(int)Math.min(entry.amount(),sample.getMaxStackSize()-template.getCount());if(amount>0){requests.add(new BookArchiveData.Withdrawal(entry.id(),amount));destinations.add(i);}}
            var stock=requests.isEmpty()?List.<ItemStack>of():store.withdrawBatchExact(actor.getUUID(),view.revision(),requests);for(int i=0;i<stock.size();i++){int slot=destinations.get(i);var existing=furnace.getItem(slot);furnace.setItem(slot,stock.get(i).copyWithCount(existing.getCount()+stock.get(i).getCount()));}notice=stock.isEmpty()?"Seed an input first. Restock uses its exact variant and the current fuel (coal when empty).":"Restocked Furnace from Arcane Storage.";
         }
      }
      else if(p.action()==ArchiveRequestPacket.Action.QUICK_STACK||p.action()==ArchiveRequestPacket.Action.DEPOSIT_INVENTORY){
         if(!getCarried().isEmpty())notice="Put down the cursor stack before depositing inventory.";
         else if(lastInventoryDepositTick!=Long.MIN_VALUE&&now-lastInventoryDepositTick<10)notice="Please wait briefly before depositing inventory again.";
         else{lastInventoryDepositTick=now;notice=depositInventory(store,p.action()==ArchiveRequestPacket.Action.QUICK_STACK);}
      }
      else if(p.action()==ArchiveRequestPacket.Action.DEPOSIT||p.action()==ArchiveRequestPacket.Action.DEPOSIT_ONE){
         var carried=getCarried();if(!carried.isEmpty()){
            var next=carried.copy();int amount=p.action()==ArchiveRequestPacket.Action.DEPOSIT_ONE?1:carried.getCount();var source=carried.copyWithCount(amount);var rest=store.deposit(actor.getUUID(),view.revision(),source);int taken=amount-rest.getCount();
            if(taken>0){next.shrink(taken);setCarried(next);if(!rest.isEmpty())notice="Deposited "+taken+" items. Remaining items stayed on the cursor.";}else notice=depositNotice(store,view.revision(),source);
         }
      }else if(p.action()!=ArchiveRequestPacket.Action.VIEW){
         if(!getCarried().isEmpty())notice="Put down the cursor stack before withdrawing.";
         else{
            var entry=view.items().stream().filter(i->i.id().equals(p.entry())).findFirst().orElse(null);
            if(entry!=null){int amount=p.action()==ArchiveRequestPacket.Action.WITHDRAW_ONE?1:(int)Math.min(entry.amount(),Math.min(64,entry.sample().getMaxStackSize()));
               if(p.action()==ArchiveRequestPacket.Action.TO_INVENTORY){
                  var plan=inventoryPlan(entry.sample(),amount);if(plan==null)notice="Make room in your inventory before withdrawing.";
                  else{var result=store.withdrawExact(actor.getUUID(),view.revision(),p.entry(),plan.amount());if(!result.isEmpty()){plan.slots().forEach((slot,stack)->actor.getInventory().setItem(slot,stack));actor.getInventory().setChanged();if(plan.amount()<amount)notice="Moved "+plan.amount()+" items. The rest stayed in storage; make room for more.";}}
               }else{var result=store.withdraw(actor.getUUID(),view.revision(),p.entry(),amount);if(!result.isEmpty())setCarried(result);}
            }else notice="That entry is no longer available.";
         }
      }
      if(p.action()!=ArchiveRequestPacket.Action.RENAME_ANVIL&&p.action()!=ArchiveRequestPacket.Action.FILL_RECIPE&&p.action()!=ArchiveRequestPacket.Action.FILL_RECIPE_MAX&&p.action()!=ArchiveRequestPacket.Action.FILL_UNCRAFT_RECIPE&&p.action()!=ArchiveRequestPacket.Action.FILL_UNCRAFT_RECIPE_MAX){query=p.query();sort=p.sort();row=p.row();}broadcastChanges();send(notice);
   }
   private String fillRecovery(BookArchiveData store,BookArchiveData.View view,String id,boolean maximum){
      if(!clickMenuButton(actor,6))return "Unlock Uncrafting before selecting a recovery recipe.";
      if(!uncraftInput.getItem(0).isEmpty())return "Return the current Uncrafting input before selecting another recipe.";
      var key=net.minecraft.resources.ResourceLocation.tryParse(id);var found=key==null?null:actor.level().getRecipeManager().byKey(key).orElse(null);
      if(!(found instanceof net.minecraft.world.item.crafting.CraftingRecipe recipe))return "Only reversible crafting recipes can be loaded into Uncrafting.";
      var plan=ArchiveRecoveryTransfer.plan(actor,recipe,actor.getInventory().items,view,maximum);
      if(plan==null)return "No recoverable set found. This recipe needs supported materials, no container leftovers, and enough plain output items.";
      if(!plan.withdrawals().isEmpty()&&store.withdrawBatchExact(actor.getUUID(),view.revision(),plan.withdrawals()).size()!=plan.withdrawals().size())return "Storage changed. No recovery input moved.";
      plan.inventoryAfter().forEach(actor.getInventory()::setItem);actor.getInventory().setChanged();uncraftRecipe=recipe.getId();uncraftInput.setItem(0,plan.input());updateUncrafting();
      return "Loaded Uncrafting preview. Review the materials, then choose RECOVER. No materials created yet.";
   }
   private String fillRecipe(BookArchiveData store,BookArchiveData.View view,String id,boolean maximum){
      net.minecraftforge.common.ForgeHooks.setCraftingPlayer(actor);try{return fillRecipeChecked(store,view,id,maximum);}finally{net.minecraftforge.common.ForgeHooks.setCraftingPlayer(null);}
   }
   private String fillRecipeChecked(BookArchiveData store,BookArchiveData.View view,String id,boolean maximum){

      var key=net.minecraft.resources.ResourceLocation.tryParse(id);var found=key==null?java.util.Optional.<net.minecraft.world.item.crafting.Recipe<?>>empty():actor.level().getRecipeManager().byKey(key);
      if(found.isEmpty())return "That recipe is unavailable.";
      var route=ArchiveRecipeRoute.of(found.get());if(route==null)return "This recipe needs its own workstation.";
      if(!clickMenuButton(actor,route.button()))return "Unlock the matching workstation before transferring ingredients.";
      if(route!=ArchiveRecipeRoute.CRAFTING)return fillWorkstation(store,view,found.get(),route,maximum);
      for(int i=0;i<9;i++)if(!crafting.getItem(i).isEmpty())return "Return the current crafting inputs before choosing a recipe.";
      var recipe=(net.minecraft.world.item.crafting.CraftingRecipe)found.get();
      var player=(ServerPlayer)actor;if(!recipe.isSpecial()&&actor.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_LIMITED_CRAFTING)&&!player.getRecipeBook().contains(recipe))return "Discover this recipe before transferring its ingredients.";
      var plan=ArchiveRecipeTransfer.plan(recipe,actor.getInventory().items,view,maximum);if(plan==null)return "Missing a complete ingredient set. No items moved.";
      var preview=new net.minecraft.world.inventory.TransientCraftingContainer(this,3,3);for(int i=0;i<9;i++)preview.setItem(i,plan.grid().get(i).copy());
      if(!recipe.matches(preview,actor.level())||recipe.assemble(preview,actor.level().registryAccess()).isEmpty()||!recipe.assemble(preview,actor.level().registryAccess()).isItemEnabled(actor.level().enabledFeatures()))return "This recipe cannot use the planned ingredients. No items moved.";
      var nativeRemainders=actor.level().getRecipeManager().getRemainingItemsFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,preview,actor.level());
      if(!ArchiveRecipeChoices.sameRemainders(recipe.getRemainingItems(preview),nativeRemainders))return "This recipe needs its own workstation remainder rules. No items moved.";
      if(!plan.withdrawals().isEmpty()&&store.withdrawBatchExact(actor.getUUID(),view.revision(),plan.withdrawals()).size()!=plan.withdrawals().size())return "Storage changed. No ingredients moved.";
      plan.inventoryAfter().forEach(actor.getInventory()::setItem);actor.getInventory().setChanged();for(int i=0;i<9;i++)crafting.setItem(i,plan.grid().get(i));selectedRecipe=recipe.getId();slotsChanged(crafting);
      return "Placed "+plan.sets()+" complete ingredient set(s). Take the native result to craft.";
   }
   @SuppressWarnings({"rawtypes","unchecked"})
   private String fillWorkstation(BookArchiveData store,BookArchiveData.View view,net.minecraft.world.item.crafting.Recipe recipe,ArchiveRecipeRoute route,boolean maximum){
      int[] inputs=route.inputs();for(int index:inputs)if(!slots.get(index).getItem().isEmpty())return "Return the current workstation inputs before selecting a new recipe.";
      var plan=ArchiveRecipeTransfer.plan(recipe,actor.getInventory().items,view,maximum);if(plan==null)return "Missing a complete ingredient set. No items moved.";
      var preview=new net.minecraft.world.SimpleContainer(inputs.length);for(int i=0;i<inputs.length;i++){
         var item=plan.grid().get(i);if(item.isEmpty()||!slots.get(inputs[i]).mayPlace(item)||item.getCount()>slots.get(inputs[i]).getMaxStackSize(item))return "These ingredients cannot fit in the matching workstation. No items moved.";preview.setItem(i,item.copy());
      }
      if(!recipe.matches(preview,actor.level()))return "The native recipe does not match these ingredients. No items moved.";
      var result=(ItemStack)recipe.assemble(preview,actor.level().registryAccess());if(result.isEmpty()||!result.isItemEnabled(actor.level().enabledFeatures()))return "This recipe output is unavailable. No items moved.";
      if(!plan.withdrawals().isEmpty()&&store.withdrawBatchExact(actor.getUUID(),view.revision(),plan.withdrawals()).size()!=plan.withdrawals().size())return "Storage changed. No ingredients moved.";
      plan.inventoryAfter().forEach(actor.getInventory()::setItem);actor.getInventory().setChanged();for(int i=0;i<inputs.length;i++)slots.get(inputs[i]).set(plan.grid().get(i));
      if(route==ArchiveRecipeRoute.STONECUTTER)cutRecipe=recipe.getId();
      updateProcessing();return "Placed ingredients in "+route.name().toLowerCase(java.util.Locale.ROOT).replace('_',' ')+". Normal fuel and workstation costs apply.";
   }
   private String depositNotice(BookArchiveData store,int revision,ItemStack source){String reason=store.previewDeposit(actor.getUUID(),revision,source).reason().notice();return reason.isEmpty()?"Storage or item data changed. Refresh before retrying.":reason;}
   /** Seed real ingredients; move one or the largest complete set without changing the pattern. */
   private String restockCrafting(BookArchiveData store,BookArchiveData.View view,boolean maximum){
      var requests=new ArrayList<BookArchiveData.Withdrawal>();var filled=new LinkedHashMap<Integer,ItemStack>();
      var entries=new LinkedHashMap<Integer,BookArchiveData.Item>();var occurrences=new LinkedHashMap<UUID,Integer>();int sets=maximum?64:1;
      try{
         for(int i=0;i<crafting.getContainerSize();i++){
            var seed=crafting.getItem(i);if(seed.isEmpty())continue;
            if(seed.getCount()>=Math.min(crafting.getMaxStackSize(),seed.getMaxStackSize()))return "A crafting slot is full. No storage items moved.";
            var key=seed.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag());
            var entry=view.items().stream().filter(e->e.sample().copyWithCount(1).save(new net.minecraft.nbt.CompoundTag()).equals(key)).findFirst().orElse(null);
            if(entry==null)return "Storage is missing an exact ingredient. No items moved.";
            sets=Math.min(sets,Math.min(crafting.getMaxStackSize(),seed.getMaxStackSize())-seed.getCount());
            entries.put(i,entry);occurrences.merge(entry.id(),1,Integer::sum);
         }
         for(var entry:entries.values())sets=(int)Math.min(sets,entry.amount()/occurrences.get(entry.id()));
         if(entries.isEmpty())return "Place ingredients in the crafting grid first, then restock from storage.";
         if(sets<1)return "Storage cannot supply the complete ingredient set. No items moved.";
         for(var row:entries.entrySet()){
            int i=row.getKey();var seed=crafting.getItem(i);var key=seed.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag());
            var next=seed.copyWithCount(seed.getCount()+sets);
            if(!next.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag()).equals(key))return "Ingredient data could not be preserved. No items moved.";
            filled.put(i,next);requests.add(new BookArchiveData.Withdrawal(row.getValue().id(),sets));
         }
      }catch(RuntimeException|LinkageError unavailable){return "Ingredient inspection unavailable. No storage items moved.";}
      if(requests.isEmpty())return "Place ingredients in the crafting grid first, then restock from storage.";
      if(store.withdrawBatchExact(actor.getUUID(),view.revision(),requests).size()!=requests.size())return "Storage cannot supply the complete ingredient set. No items moved.";
      filled.forEach(crafting::setItem);slotsChanged(crafting);
      return maximum?"Added "+sets+" complete ingredient sets from storage. Take the native result to craft.":"Added one exact ingredient to "+filled.size()+" crafting slots from storage.";
   }
   /** Main inventory only. Freeze Quick Stack's exact variants before moving any items. */
   private String depositInventory(BookArchiveData store,boolean matchingOnly){
      var identities=new HashSet<net.minecraft.nbt.CompoundTag>();
      if(matchingOnly)for(var entry:store.view(actor.getUUID()).items())identities.add(entry.sample().copyWithCount(1).save(new net.minecraft.nbt.CompoundTag()));
      int moved=0,stacks=0;String blocked="";
      for(int index=9;index<36&&stillValid(actor);index++){
         var current=actor.getInventory().getItem(index);if(current.isEmpty())continue;
         try{
            if(matchingOnly&&!identities.contains(current.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag())))continue;
            var source=current.copy();int revision=store.revision(actor.getUUID());
            var rest=store.deposit(actor.getUUID(),revision,source);int accepted=source.getCount()-rest.getCount();
            if(accepted>0){actor.getInventory().setItem(index,rest);moved+=accepted;stacks++;}
            if(!rest.isEmpty()&&blocked.isEmpty())blocked=depositNotice(store,store.revision(actor.getUUID()),rest);
         }catch(RuntimeException|LinkageError unsupported){if(blocked.isEmpty())blocked="Unsupported item data stayed in your inventory.";}
      }
      if(moved>0)actor.getInventory().setChanged();
      if(moved==0)return blocked.isEmpty()?(matchingOnly?"No exact matching items in your main inventory. Hotbar kept.":"No items moved from your main inventory. Hotbar kept."):blocked;
      return "Moved "+moved+" items from "+stacks+(stacks==1?" stack. Hotbar kept.":" stacks. Hotbar kept.")+(blocked.isEmpty()?"":" Some items stayed in your inventory.");
   }
   private record InventoryTransfer(Map<Integer,ItemStack> slots,int amount){}
   private InventoryTransfer inventoryPlan(ItemStack sample,int amount){
      try{int remaining=amount;var plan=new LinkedHashMap<Integer,ItemStack>();
      // Serialize all compared samples so provider capability differences are not silently merged.
      var identity=sample.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag());
      for(int pass=0;pass<2&&remaining>0;pass++)for(int i=0;i<36&&remaining>0;i++){
         var current=actor.getInventory().getItem(i);boolean empty=current.isEmpty();if((pass==0&&empty)||(pass==1&&!empty))continue;
         if(!empty&&current.getItem()!=sample.getItem())continue;
         if(!empty&&!current.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag()).equals(identity))continue;
         int room=Math.min(64,sample.getMaxStackSize())-(empty?0:current.getCount());if(room<=0)continue;int take=Math.min(room,remaining);var next=empty?sample.copyWithCount(take):current.copyWithCount(current.getCount()+take);plan.put(i,next);remaining-=take;
      }return remaining==amount?null:new InventoryTransfer(Map.copyOf(plan),amount-remaining);}catch(RuntimeException|LinkageError unsafe){return null;}
   }
   public ArchiveSnapshotPacket snapshot(String notice){var view=data().view(actor.getUUID());var page=ArchiveGrid.page(view,query,sort,row);row=page.row();return new ArchiveSnapshotPacket(containerId,session,sequence,view.revision(),view.readOnly(),view.stored(),view.items().size(),row,page.total(),page.items(),notice,query,sort,view.tier(),view.capacity());}
   public void send(String notice){if(!(actor instanceof ServerPlayer server))return;var packet=snapshot(notice);lastRevision=packet.revision();ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->server),packet);}
   @Override public void broadcastChanges(){
      if(actor instanceof ServerPlayer server&&furnace instanceof BookFurnaces.Hearth h){burnPercent.set(h.burnPercent());cookPercent.set(h.cookPercent());}
      combiners.update();if(!actor.level().isClientSide)anvilCost.set(Math.min(32767,combiners.cost()));
      super.broadcastChanges();if(actor instanceof ServerPlayer&&stillValid(actor)&&data().revision(actor.getUUID())!=lastRevision)send("");}
}
