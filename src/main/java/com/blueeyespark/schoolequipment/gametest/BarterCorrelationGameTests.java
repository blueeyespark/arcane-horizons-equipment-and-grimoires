package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BarterCorrelationGameTests {
   private static final ResourceLocation JOB=ResourceLocation.tryParse("minecraft:librarian");
   private static VillagerMarketSnapshotPacket packet(UUID book,UUID request){return new VillagerMarketSnapshotPacket(book,List.of(JOB),JOB,List.of(),request);}
   @GameTest(template="empty") public static void barterRequestAndResponseRetainExactCorrelationOnWire(GameTestHelper h){
      var book=UUID.randomUUID();var request=UUID.randomUUID();var query=new RequestVillagerMarketSnapshotPacket(book,JOB,request);var response=packet(book,request);
      var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{
         RequestVillagerMarketSnapshotPacket.encode(query,buf);h.assertTrue(query.equals(RequestVillagerMarketSnapshotPacket.decode(buf)),"Market request lost identity");buf.clear();
         VillagerMarketSnapshotPacket.encode(response,buf);h.assertTrue(response.equals(VillagerMarketSnapshotPacket.decode(buf)),"Market reply lost identity");
      }finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void consumedExpiredAndSupersededResponsesDoNotMatch(GameTestHelper h){
      var book=UUID.randomUUID();var request=UUID.randomUUID();var response=packet(book,request);
      h.assertTrue(response.matches(book,JOB,request) && !response.matches(book,JOB,null)
         && !response.matches(book,JOB,UUID.randomUUID()),"Expired/consumed/superseded market reply matched");h.succeed();
   }
   @GameTest(template="empty") public static void otherBooksAndProfessionsCannotConfirmPreview(GameTestHelper h){
      var book=UUID.randomUUID();var request=UUID.randomUUID();var response=packet(book,request);
      h.assertTrue(!response.matches(UUID.randomUUID(),JOB,request) && !response.matches(book,ResourceLocation.tryParse("minecraft:farmer"),request),"Wrong-book or profession reply matched");h.succeed();
   }
   @GameTest(template="empty") public static void unsolicitedCheckoutSnapshotDoesNotConfirmPendingPreview(GameTestHelper h){
      var book=UUID.randomUUID();var response=new VillagerMarketSnapshotPacket(book,List.of(JOB),JOB,List.of());
      h.assertTrue(!response.matches(book,JOB,UUID.randomUUID()) && !response.matches(book,JOB,null),"Unsolicited market refresh confirmed preview");h.succeed();
   }
}
