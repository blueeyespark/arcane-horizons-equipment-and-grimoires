package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class ReleaseReadiness164GameTests {
   @GameTest(template="empty") public static void expiredArchiveReplyCannotReviveTimedOutControls(GameTestHelper h){
      var gate=new ArchiveReplyGate();int first=gate.begin();for(int i=0;i<59;i++)h.assertTrue(!gate.tick(),"Expired before timeout");h.assertTrue(gate.tick()&&!gate.busy()&&gate.needsRefresh(),"Timeout did not require refresh");h.assertTrue(!gate.accept(first)&&!gate.tick(),"Late reply revived timed-out state");int next=gate.begin();h.assertTrue(next>first&&!gate.needsRefresh()&&!gate.accept(first)&&gate.accept(next),"Manual refresh did not reject old reply");h.succeed();
   }
   @GameTest(template="empty") public static void archivePassiveRepliesCannotAcknowledgeAnotherRequest(GameTestHelper h){
      var gate=new ArchiveReplyGate();int first=gate.begin();h.assertTrue(gate.accept(first)&&gate.accept(first),"Passive refresh rejected");int second=gate.begin();h.assertTrue(gate.begin()==0&&!gate.accept(first)&&gate.busy(),"Wrong request cleared pending action");h.assertTrue(gate.accept(second)&&!gate.busy()&&!gate.accept(first),"Out-of-order reply accepted");h.succeed();
   }
   @GameTest(template="empty") public static void archiveWireReportsActualServerQueryAndSort(GameTestHelper h){
      var packet=new ArchiveSnapshotPacket(2,UUID.randomUUID(),7,1,false,0,0,0,0,List.of(),"Please wait briefly.","@minecraft diamond",ArchiveGrid.Sort.QUANTITY);var wire=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{ArchiveSnapshotPacket.encode(packet,wire);var decoded=ArchiveSnapshotPacket.decode(wire);h.assertTrue(packet.equals(decoded),"Canonical server filters lost on wire");}finally{wire.release();}h.succeed();
   }
   @GameTest(template="empty") public static void throttledArchiveViewKeepsActualCanonicalFilters(GameTestHelper h){
      var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"FinalQA"));UUID bookId=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,bookId);player.getInventory().setItem(0,book);h.assertTrue(BookVaults.get(h.getLevel()).create(player.getUUID())&&BookWorkshopMenus.openArchive(player,bookId),"Fixture cannot open archive");var menu=(ArchiveMenu)player.containerMenu;
      for(int i=1;i<=5;i++)menu.request(new ArchiveRequestPacket(menu.containerId,menu.session,i,ArchiveRequestPacket.Action.VIEW,0,0,ArchiveGrid.Sort.MOD,"query"+i,new UUID(0,0)));
      var actual=menu.snapshot("");h.assertTrue(actual.sequence()==5&&actual.query().equals("query4")&&actual.sort()==ArchiveGrid.Sort.MOD,"Rejected filter falsely reported as applied");player.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void workstationDockReturnsToSelectedStorageDestination(GameTestHelper h){
      h.assertTrue(WorkshopDockRoute.action(BookServices.Service.VAULT,true)==RequestBookStoragePacket.Action.OPEN_ARCHIVE&&WorkshopDockRoute.action(BookServices.Service.VAULT,false)==RequestBookStoragePacket.Action.OPEN_VAULT,"Storage return route was lost");for(var service:List.of(BookServices.Service.CRAFTING,BookServices.Service.SMITHING,BookServices.Service.ANVIL))h.assertTrue(WorkshopDockRoute.action(service,true)==WorkshopDockRoute.action(service,false),"Storage preference changed native station route");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedArchiveDataCannotBeCreatedOver(GameTestHelper h){
      var root=new net.minecraft.nbt.CompoundTag();root.putInt("Version",999);root.putString("FutureData","preserve");var data=BookArchiveData.load(root);h.assertTrue(!data.ensure(UUID.randomUUID())&&data.save(new net.minecraft.nbt.CompoundTag()).equals(root),"Opening unavailable archive overwrote preserved source");h.succeed();
   }
}
