package com.blueeyespark.schoolequipment.storage;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkHooks;
/** All public storage/workstation links enter one terminal. Native menus remain internal recipe delegates. */
public final class BookWorkshopMenus {
 private BookWorkshopMenus(){}
 public static boolean openArchive(ServerPlayer actor,UUID book){return terminal(actor,book,ArchivePanelGeometry.Kind.VAULT);}
 private static boolean terminal(ServerPlayer actor,UUID book,ArchivePanelGeometry.Kind initial){
  if(!BookServices.allowed(actor,book,BookServices.Service.VAULT)||!actor.containerMenu.getCarried().isEmpty())return false;
  var data=BookArchiveData.get(actor.serverLevel());if(!data.ensure(actor.getUUID()))return false;
  if(!data.consolidate(actor.getUUID(),BookVaults.get(actor.serverLevel())))actor.displayClientMessage(Component.literal("Older storage items could not be imported yet. They remain protected; free space and reopen storage, or ask the world host to review the saved data."),false);
  UUID session=UUID.randomUUID();var provider=new SimpleMenuProvider((id,inventory,player)->new ArchiveMenu(id,inventory,book,session,initial),Component.literal("Arcane Storage"));
  NetworkHooks.openScreen(actor,provider,buffer->{buffer.writeUUID(book);buffer.writeUUID(session);buffer.writeEnum(initial);});return true;
 }
 public static boolean openStation(ServerPlayer actor,UUID book,BookStation station){return station!=null&&station.allowed(actor,book)&&terminal(actor,book,ArchivePanelGeometry.Kind.valueOf(station.name()));}
 public static boolean open(ServerPlayer actor,UUID book,BookServices.Service service){return BookServices.allowed(actor,book,service)&&terminal(actor,book,switch(service){case VAULT->ArchivePanelGeometry.Kind.VAULT;case CRAFTING->ArchivePanelGeometry.Kind.CRAFTING;case SMITHING->ArchivePanelGeometry.Kind.SMITHING;case ANVIL->ArchivePanelGeometry.Kind.ANVIL;});}
}
