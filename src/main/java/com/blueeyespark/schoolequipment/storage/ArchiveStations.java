package com.blueeyespark.schoolequipment.storage;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.ComposterBlock;

/** Projects the remaining native and saved workspaces into the authenticated storage menu. */
public final class ArchiveStations {
   public static final int START=79,END=113,DATA_COUNT=39;
   private final Player actor;private final UUID book;private final BooleanSupplier valid;
   private final EnchantmentMenu enchanting;private final CartographyTableMenu cartography;private final LoomMenu loom;
   private final Container[] items=new Container[8];private final ContainerData[] progress=new ContainerData[8];
   private final int[] values=new int[DATA_COUNT];private final BookWorkshopProcesses processes;
   public ArchiveStations(int id,Inventory inv,UUID book,BooleanSupplier valid){
      actor=inv.player;this.book=book;this.valid=valid;boolean client=actor.level().isClientSide;
      enchanting=client?new EnchantmentMenu(id,inv):new BookEnchantmentMenu(id,inv,book,true);
      cartography=client?new CartographyTableMenu(id,inv):new BookCartographyTableMenu(id,inv,book,true);
      loom=client?new LoomMenu(id,inv):new BookLoomMenu(id,inv,book,true);
      processes=actor instanceof ServerPlayer server?BookWorkshopProcesses.get(server.serverLevel()):null;
      for(var station:BookStation.values())if(station.ordinal()>=3){var state=processes==null?null:processes.state(actor.getUUID(),station);items[station.ordinal()]=state==null?new SimpleContainer(5):state;progress[station.ordinal()]=state==null?new SimpleContainerData(station==BookStation.BREWING?2:4):state.data();}
   }
   public static int first(BookStation s){return switch(s){case ENCHANTING->79;case CARTOGRAPHY->81;case LOOM->84;default->88+(s.ordinal()-3)*5;};}
   public static int count(BookStation s){return s==BookStation.ENCHANTING?2:s==BookStation.CARTOGRAPHY?3:s==BookStation.LOOM?4:5;}
   public static BookStation station(int index){for(var s:BookStation.values())if(index>=first(s)&&index<first(s)+count(s))return s;return null;}
   public static boolean visible(int index){var s=station(index);if(s==null)return false;int local=index-first(s);return s.ordinal()<3||s==BookStation.BREWING||s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER?local<(s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER?3:count(s)):local==0||local==4;}
   public static boolean result(int index){var s=station(index);if(s==null)return false;int local=index-first(s);return s==BookStation.CARTOGRAPHY&&local==2||s==BookStation.LOOM&&local==3||(s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER)&&local==2||(s==BookStation.CAMPFIRE||s==BookStation.COMPOSTER)&&local==4;}
   private AbstractContainerMenu nativeMenu(BookStation s){return s==BookStation.ENCHANTING?enchanting:s==BookStation.CARTOGRAPHY?cartography:loom;}
   public boolean open(BookStation s){return values[s.ordinal()]==1;}
   private boolean allowed(BookStation s){return s!=null&&open(s)&&valid.getAsBoolean()&&(actor.level().isClientSide||s.allowed(actor,book)&&(s.ordinal()<3||processes!=null&&!processes.readOnly()));}
   public boolean allowed(int index){return visible(index)&&allowed(station(index));}
   public Slot proxy(int index){
      var s=station(index);int local=index-first(s);Slot source=s.ordinal()<3?nativeMenu(s).slots.get(local):null;Container container=source==null?items[s.ordinal()]:source.container;int slot=source==null?local:source.getContainerSlot();
      return new Slot(container,slot,-10000,-10000){
         @Override public boolean isActive(){return false;}
         @Override public boolean mayPlace(ItemStack stack){if(!allowed(index)||result(index)||!BookVaults.storable(stack))return false;if(source!=null)return source.mayPlace(stack);
            if(s==BookStation.BREWING)return local<3?net.minecraftforge.common.brewing.BrewingRecipeRegistry.isValidInput(stack):local==3?net.minecraftforge.common.brewing.BrewingRecipeRegistry.isValidIngredient(stack):stack.is(Items.BLAZE_POWDER);
            if(s==BookStation.COMPOSTER)return ComposterBlock.COMPOSTABLES.getFloat(stack.getItem())>0;
            if(local==1)return net.minecraftforge.common.ForgeHooks.getBurnTime(stack,s==BookStation.BLAST_FURNACE?net.minecraft.world.item.crafting.RecipeType.BLASTING:net.minecraft.world.item.crafting.RecipeType.SMOKING)>0;return local==0;}
         @Override public int getMaxStackSize(){return s==BookStation.BREWING&&local<3?1:source==null?64:source.getMaxStackSize();}
         @Override public int getMaxStackSize(ItemStack stack){return Math.min(getMaxStackSize(),stack.getMaxStackSize());}
         @Override public boolean mayPickup(Player p){return p==actor&&allowed(index)&&(source==null||actor.level().isClientSide||source.mayPickup(p));}
         @Override public void onTake(Player p,ItemStack item){if(s==BookStation.BREWING&&local<3&&p instanceof ServerPlayer server)net.minecraft.advancements.CriteriaTriggers.BREWED_POTION.trigger(server,net.minecraft.world.item.alchemy.PotionUtils.getPotion(item));if(source!=null)source.onTake(p,item);else if(result(index)&&p instanceof ServerPlayer server){if(s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER)((BookWorkshopProcesses.State)items[s.ordinal()]).claimExperience(server);else item.onCraftedBy(p.level(),p,item.getCount());}}
      };
   }
   public ContainerData data(){return new ContainerData(){public int getCount(){return DATA_COUNT;}public void set(int i,int v){values[i]=v;}public int get(int i){if(actor.level().isClientSide||i<8)return values[i];if(i<11)return Math.min(32767,enchanting.costs[i-8]);if(i<14)return enchanting.enchantClue[i-11]>32767?-1:enchanting.enchantClue[i-11];if(i<17)return Math.min(32767,enchanting.levelClue[i-14]);if(i==17)return loom.getSelectablePatterns().size();if(i==18)return loom.getSelectedBannerPatternIndex();int n=i-19;return progress[n/4+3].get(n%4);}};}
   public int cost(int choice){return actor.level().isClientSide?values[8+choice]:enchanting.costs[choice];}
   public int clue(int choice){return actor.level().isClientSide?values[11+choice]:enchanting.enchantClue[choice];}
   public int clueLevel(int choice){return actor.level().isClientSide?values[14+choice]:enchanting.levelClue[choice];}
   public int patterns(){return actor.level().isClientSide?values[17]:loom.getSelectablePatterns().size();}
   public int pattern(){return actor.level().isClientSide?values[18]:loom.getSelectedBannerPatternIndex();}
   private int value(BookStation s,int i){return actor.level().isClientSide?values[19+(s.ordinal()-3)*4+i]:progress[s.ordinal()].get(i);}
   public int percent(BookStation s){int done=s==BookStation.BREWING?400-value(s,0):value(s,2),total=s==BookStation.BREWING?400:Math.max(1,value(s,3));return s==BookStation.BREWING&&value(s,0)==0?0:Math.max(0,Math.min(100,done*100/Math.max(1,total)));}
   public boolean button(int id){
      if(id>=64&&id<=66)return allowed(BookStation.ENCHANTING)&&enchanting.clickMenuButton(actor,id-64);
      if(id==67){if(!allowed(BookStation.LOOM)||patterns()<1)return false;return loom.clickMenuButton(actor,(pattern()+1)%patterns());}
      int n=id-32;if(n<0||n>=24)return false;var s=BookStation.values()[n/3];int action=n%3;
      if(action==1){values[s.ordinal()]=0;if(s.ordinal()<3)nativeMenu(s).removed(actor);return true;}
      if(!valid.getAsBoolean()||!s.allowed(actor,book)||s.ordinal()>=3&&(processes==null||processes.readOnly()))return false;
      if(action==0){values[s.ordinal()]=1;return true;}
      if(!allowed(s)||!actor.containerMenu.getCarried().isEmpty())return false;
      if(s.ordinal()<3){nativeMenu(s).removed(actor);return true;}return store(s);
   }
   public void close(){for(var s:BookStation.values()){values[s.ordinal()]=0;if(s.ordinal()<3)nativeMenu(s).removed(actor);}}
   public ItemStack shiftNative(int index){var s=station(index);if(allowed(index)&&s!=null&&s.ordinal()<3)nativeMenu(s).quickMoveStack(actor,index-first(s));return ItemStack.EMPTY;}
   public boolean store(BookStation s){
      if(!allowed(s)||s.ordinal()<3||s==BookStation.BREWING&&value(s,0)>0||!(actor instanceof ServerPlayer server))return false;
      var state=items[s.ordinal()];int[] slots=s==BookStation.BREWING?new int[]{0,1,2}:new int[]{s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER?2:4};var outputs=new ArrayList<ItemStack>();var originals=new ArrayList<ItemStack>();for(int i:slots){var item=state.getItem(i).copy();originals.add(item);if(!item.isEmpty())outputs.add(item);}if(outputs.isEmpty())return false;
      var data=BookArchiveData.get(server.serverLevel());boolean moved=data.depositBatchExact(actor.getUUID(),data.revision(actor.getUUID()),outputs,()->{for(int at=0;at<slots.length;at++)if(!ItemStack.matches(originals.get(at),state.getItem(slots[at])))return false;for(int i:slots)state.setItem(i,ItemStack.EMPTY);return true;});
      if(moved){if(s==BookStation.BLAST_FURNACE||s==BookStation.SMOKER)((BookWorkshopProcesses.State)state).claimExperience(server);else for(var output:outputs){if(s==BookStation.BREWING)net.minecraft.advancements.CriteriaTriggers.BREWED_POTION.trigger(server,net.minecraft.world.item.alchemy.PotionUtils.getPotion(output));else output.onCraftedBy(actor.level(),actor,output.getCount());}}return moved;
   }
}
