package com.blueeyespark.schoolequipment.registry;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.storage.ArchiveMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class ArchiveMenus {
   public static final DeferredRegister<MenuType<?>> TYPES=DeferredRegister.create(ForgeRegistries.MENU_TYPES,ArcaneHorizons.MODID);
   public static final RegistryObject<MenuType<ArchiveMenu>> ARCHIVE=TYPES.register("book_archive",()->IForgeMenuType.create((id,inventory,buffer)->new ArchiveMenu(id,inventory,buffer.readUUID(),buffer.readUUID(),buffer.readEnum(com.blueeyespark.schoolequipment.storage.ArchivePanelGeometry.Kind.class))));
   public static final RegistryObject<MenuType<com.blueeyespark.schoolequipment.storage.BookProcessMenu>> PROCESS=TYPES.register("book_process",()->IForgeMenuType.create((id,inventory,buffer)->new com.blueeyespark.schoolequipment.storage.BookProcessMenu(id,inventory,buffer.readUUID(),buffer.readEnum(com.blueeyespark.schoolequipment.storage.BookStation.class))));
   private ArchiveMenus(){}
}
