package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record ArchiveRequestPacket(int menu,UUID session,int sequence,Action action,int revision,int row,ArchiveGrid.Sort sort,String query,UUID entry){
   public enum Action { VIEW, DEPOSIT, DEPOSIT_ONE, WITHDRAW, WITHDRAW_ONE, TO_INVENTORY, QUICK_STACK, DEPOSIT_INVENTORY, RESTOCK_CRAFTING, RESTOCK_CRAFTING_MAX, RESTOCK_FURNACE, STORE_FURNACE_OUTPUT, RECOVER_UNCRAFT, RECOVER_ENCHANTMENTS, CUT_STONE, RENAME_ANVIL, FILL_RECIPE, FILL_RECIPE_MAX, FILL_UNCRAFT_RECIPE, FILL_UNCRAFT_RECIPE_MAX, RECOVER_UNCRAFT_MAX }
   public ArchiveRequestPacket{Objects.requireNonNull(session);Objects.requireNonNull(action);Objects.requireNonNull(sort);Objects.requireNonNull(query);Objects.requireNonNull(entry);if(menu<0||menu>100||sequence<1||sequence>Integer.MAX_VALUE-1024||revision<0||row<0||row>ArchiveGrid.maxRow(ArchiveCapacityTier.MAX_VARIANTS)||query.length()>64)throw new IllegalArgumentException("Archive intent bounds");}
   public static void encode(ArchiveRequestPacket p,FriendlyByteBuf b){b.writeVarInt(p.menu);b.writeUUID(p.session);b.writeVarInt(p.sequence);b.writeEnum(p.action);b.writeVarInt(p.revision);b.writeVarInt(p.row);b.writeEnum(p.sort);b.writeUtf(p.query,64);b.writeUUID(p.entry);}
   public static ArchiveRequestPacket decode(FriendlyByteBuf b){return new ArchiveRequestPacket(b.readVarInt(),b.readUUID(),b.readVarInt(),b.readEnum(Action.class),b.readVarInt(),b.readVarInt(),b.readEnum(ArchiveGrid.Sort.class),b.readUtf(64),b.readUUID());}
   public static void handle(ArchiveRequestPacket p,Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{var actor=c.getSender();if(actor!=null&&actor.containerMenu instanceof ArchiveMenu menu)menu.request(p);});c.setPacketHandled(true);}
}
