package com.blueeyespark.schoolequipment.storage;
import java.util.UUID;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Native menus retain registered fuels, brewing inputs and ordinary achievement hooks. */
public final class BookProcessMenus {
   private record Guard(UUID owner,UUID book,BookStation station,net.minecraft.world.level.Level level){
      Guard(Inventory inv,UUID book,BookStation station){this(inv.player.getUUID(),book,station,inv.player.level());}
      boolean valid(Player p){return owner.equals(p.getUUID())&&p.level()==level&&station.allowed(p,book);}
      boolean click(Player p,ItemStack cursor){return valid(p)&&(cursor.isEmpty()||BookVaults.storable(cursor));}
      boolean place(AbstractContainerMenu menu,net.minecraft.server.level.ServerPlayer p,net.minecraft.world.item.crafting.Recipe<?> recipe){
         if(!valid(p)||!menu.getCarried().isEmpty()||!menu.slots.get(2).getItem().isEmpty()||recipe==null||recipe.getType()!=(station==BookStation.BLAST_FURNACE?net.minecraft.world.item.crafting.RecipeType.BLASTING:net.minecraft.world.item.crafting.RecipeType.SMOKING))return false;
         try{for(int i=0;i<p.getInventory().getContainerSize();i++){var stack=p.getInventory().getItem(i);if(!stack.isEmpty()&&!BookVaults.storable(stack)&&recipe.getIngredients().stream().anyMatch(ingredient->ingredient.test(stack)))return false;}return true;}catch(RuntimeException|LinkageError unavailable){return false;}
      }

   }
   public static AbstractContainerMenu create(int id,Inventory inv,UUID book,BookStation station){
      var state=BookWorkshopProcesses.get((net.minecraft.server.level.ServerLevel)inv.player.level()).state(inv.player.getUUID(),station);if(state==null)throw new IllegalStateException("Station data unavailable");var guard=new Guard(inv,book,station);
      AbstractContainerMenu menu=switch(station){
         case BLAST_FURNACE->new BlastFurnaceMenu(id,inv,state,state.data()){
            @Override public void handlePlacement(boolean all,net.minecraft.world.item.crafting.Recipe<?> recipe,net.minecraft.server.level.ServerPlayer p){if(guard.place(this,p,recipe))super.handlePlacement(all,recipe,p);}
            @Override public boolean stillValid(Player p){return guard.valid(p);}
            @Override public void clicked(int slot,int button,ClickType type,Player p){if(guard.click(p,getCarried())&&(type!=ClickType.SWAP||button>=0&&button<p.getInventory().getContainerSize()&&(p.getInventory().getItem(button).isEmpty()||BookVaults.storable(p.getInventory().getItem(button)))))super.clicked(slot,button,type,p);}
            @Override public ItemStack quickMoveStack(Player p,int slot){return guard.valid(p)&&slot>=0&&slot<slots.size()&&(slots.get(slot).getItem().isEmpty()||BookVaults.storable(slots.get(slot).getItem()))?super.quickMoveStack(p,slot):ItemStack.EMPTY;}
         };
         case SMOKER->new SmokerMenu(id,inv,state,state.data()){
            @Override public void handlePlacement(boolean all,net.minecraft.world.item.crafting.Recipe<?> recipe,net.minecraft.server.level.ServerPlayer p){if(guard.place(this,p,recipe))super.handlePlacement(all,recipe,p);}
            @Override public boolean stillValid(Player p){return guard.valid(p);}
            @Override public void clicked(int slot,int button,ClickType type,Player p){if(guard.click(p,getCarried())&&(type!=ClickType.SWAP||button>=0&&button<p.getInventory().getContainerSize()&&(p.getInventory().getItem(button).isEmpty()||BookVaults.storable(p.getInventory().getItem(button)))))super.clicked(slot,button,type,p);}
            @Override public ItemStack quickMoveStack(Player p,int slot){return guard.valid(p)&&slot>=0&&slot<slots.size()&&(slots.get(slot).getItem().isEmpty()||BookVaults.storable(slots.get(slot).getItem()))?super.quickMoveStack(p,slot):ItemStack.EMPTY;}
         };
         case BREWING->new BrewingStandMenu(id,inv,state,state.data()){
            @Override public boolean stillValid(Player p){return guard.valid(p);}
            @Override public void clicked(int slot,int button,ClickType type,Player p){if(guard.click(p,getCarried())&&(type!=ClickType.SWAP||button>=0&&button<p.getInventory().getContainerSize()&&(p.getInventory().getItem(button).isEmpty()||BookVaults.storable(p.getInventory().getItem(button)))))super.clicked(slot,button,type,p);}
            @Override public ItemStack quickMoveStack(Player p,int slot){return guard.valid(p)&&slot>=0&&slot<slots.size()&&(slots.get(slot).getItem().isEmpty()||BookVaults.storable(slots.get(slot).getItem()))?super.quickMoveStack(p,slot):ItemStack.EMPTY;}
         };
         case CAMPFIRE,COMPOSTER->new BookProcessMenu(id,inv,book,station,state,state.data());
         default->throw new IllegalArgumentException("Not a processing station");
      };
      if(station==BookStation.BLAST_FURNACE||station==BookStation.SMOKER){
         var output=new FurnaceResultSlot(inv.player,state,2,116,35){@Override public void onTake(Player p,ItemStack stack){super.onTake(p,stack);if(p instanceof net.minecraft.server.level.ServerPlayer server)state.claimExperience(server);}};output.index=2;menu.slots.set(2,output);
      }
      return menu;
   }
   private BookProcessMenus(){}
}
