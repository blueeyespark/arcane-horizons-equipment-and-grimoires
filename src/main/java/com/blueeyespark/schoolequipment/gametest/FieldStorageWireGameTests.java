package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.FieldResearchSnapshotPacket;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class FieldStorageWireGameTests {
   @GameTest(template="empty") public static void unsupportedFieldStorageNoticeSurvivesWire(GameTestHelper h){
      var packet=new FieldResearchSnapshotPacket(UUID.randomUUID(),42,List.of(),true);var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{FieldResearchSnapshotPacket.encode(packet,buf);h.assertTrue(packet.equals(FieldResearchSnapshotPacket.decode(buf)),"Read-only storage notice lost on wire");}finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void normalEmptyFieldSnapshotRemainsWritableFormat(GameTestHelper h){
      var packet=new FieldResearchSnapshotPacket(UUID.randomUUID(),42,List.of());
      h.assertTrue(!packet.readOnly(),"Existing snapshot constructor invented storage error");h.succeed();
   }
}
