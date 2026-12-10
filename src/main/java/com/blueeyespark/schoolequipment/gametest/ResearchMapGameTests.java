package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.ManageCartographyPacket;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchMapGameTests{
   private static final ResourceLocation OVER=ResourceLocation.tryParse("minecraft:overworld"),NETHER=ResourceLocation.tryParse("minecraft:the_nether");
   @GameTest(template="empty") public static void researchMapCentersOnSnapshotAndIgnoresAltitude(GameTestHelper h){
      var point=ResearchMapProjection.project(new BlockPos(100,64,-200),new BlockPos(100,200,-200),190,100,128);
      h.assertTrue(point.inside() && point.x()==95 && point.y()==50,"Map centered on wrong coordinates or used altitude");h.succeed();
   }
   @GameTest(template="empty") public static void researchMapNorthIsNegativeZAndEastPositiveX(GameTestHelper h){
      var point=ResearchMapProjection.project(BlockPos.ZERO,new BlockPos(10,0,-10),190,100,128);
      h.assertTrue(point.inside() && point.x()>95 && point.y()<50 && Math.abs((point.x()-95)-(50-point.y()))<1E-9,"Map orientation or axis scale is inconsistent");h.succeed();
   }
   @GameTest(template="empty") public static void researchMapWorldExtremesStayFiniteAndOutsideCanvas(GameTestHelper h){
      var point=ResearchMapProjection.project(new BlockPos(Integer.MIN_VALUE,0,Integer.MAX_VALUE),new BlockPos(Integer.MAX_VALUE,0,Integer.MIN_VALUE),190,100,128);
      h.assertTrue(!point.inside() && Double.isFinite(point.x()) && Double.isFinite(point.y()) && point.x()>190 && point.y()<0,"Extreme coordinate subtraction overflowed or wrapped inside canvas");h.succeed();
   }
   @GameTest(template="empty") public static void researchMapNonsquareCanvasUsesEqualScaleAndMarkerMargins(GameTestHelper h){
      var point=ResearchMapProjection.project(BlockPos.ZERO,new BlockPos(60,0,60),190,70,128);
      h.assertTrue(point.inside() && point.x()>=4 && point.x()<=185 && point.y()>=4 && point.y()<=65
         && Math.abs((point.x()-95)-(point.y()-35))<1E-9,"Compact map stretched axes or clipped marker margins");h.succeed();
   }
   @GameTest(template="empty") public static void researchMapRejectsInvalidScaleAndGeometry(GameTestHelper h){
      int rejected=0;
      for(double radius:new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY})try{ResearchMapProjection.project(BlockPos.ZERO,BlockPos.ZERO,190,100,radius);}catch(IllegalArgumentException expected){rejected++;}
      try{ResearchMapProjection.project(BlockPos.ZERO,BlockPos.ZERO,9,100,128);}catch(IllegalArgumentException expected){rejected++;}
      h.assertTrue(rejected==5,"Invalid map parameters produced unsafe projection");h.succeed();
   }
   @GameTest(template="empty") public static void researchMapNeverScalesDistancesAcrossDimensions(GameTestHelper h){
      double same=ResearchMapProjection.distance(OVER,BlockPos.ZERO,OVER,new BlockPos(3,100,4));
      h.assertTrue(same==5 && ResearchMapProjection.distance(OVER,BlockPos.ZERO,NETHER,new BlockPos(3,0,4))==-1,"Other dimension distance was treated as a local/portal-scaled route");h.succeed();
   }
   @GameTest(template="empty") public static void fieldLedgerLocalSitesPrecedeApparentlyNearOtherDimensions(GameTestHelper h){
      var local=FieldSiteOrdering.key(OVER,new BlockPos(10000,0,10000),false,new UUID(0,2),OVER,BlockPos.ZERO);
      var remote=FieldSiteOrdering.key(NETHER,BlockPos.ZERO,true,new UUID(0,1),OVER,BlockPos.ZERO);
      h.assertTrue(local.compareTo(remote)<0 && remote.distance()==Double.POSITIVE_INFINITY,"Cross-dimension coordinates outranked a real local site as nearby");h.succeed();
   }
   @GameTest(template="empty") public static void fieldLedgerOtherDimensionsUseStableIdentityNotCoordinateDistance(GameTestHelper h){
      var first=FieldSiteOrdering.key(NETHER,new BlockPos(30000000,0,0),true,new UUID(0,1),OVER,BlockPos.ZERO);
      var second=FieldSiteOrdering.key(NETHER,BlockPos.ZERO,true,new UUID(0,2),OVER,BlockPos.ZERO);
      h.assertTrue(first.compareTo(second)<0,"Other-dimension coordinates were compared to current-dimension origin");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyNegativeWireRevisionIsRejectedBeforeMutation(GameTestHelper h){
      var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());boolean rejected=false;
      try{buf.writeUUID(UUID.randomUUID());buf.writeUUID(UUID.randomUUID());buf.writeVarInt(-1);buf.writeEnum(ResearchCartography.Action.REQUEST);buf.writeUUID(UUID.randomUUID());
         try{ManageCartographyPacket.decode(buf);}catch(IllegalArgumentException expected){rejected=true;}
      }finally{buf.release();}
      h.assertTrue(rejected,"Negative cartography revision reached request handling");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyFooterControlsDoNotOverlapAtCompactAndWideWidths(GameTestHelper h){
      for(int width:new int[]{304,410,650}){
         int control=ResearchMapProjection.footerControlWidth(width),previousEnd=0;
         for(int i=0;i<4;i++){int start=14+i*(control+6);h.assertTrue(start>previousEnd && start+control<=width-14,"Map footer controls overlap or leave the panel");previousEnd=start+control;}
      }h.succeed();
   }
}
