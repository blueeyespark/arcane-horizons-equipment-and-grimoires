package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.SharedLibraryLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SharedLibraryLayoutGameTests {
   @GameTest(template="empty") public static void sharedLibraryRowsClearFooter(GameTestHelper h){for(int[] size:new int[][]{{240,220},{320,240},{480,220},{650,390}}){var l=SharedLibraryLayout.of(size[0],size[1]);h.assertTrue(l.usable()&&l.rows()>0&&SharedLibraryLayout.BODY_Y+(l.rows()-1)*l.stride()+l.rowHeight()<=size[1]-52,"Shared rows overlap footer");}h.succeed();}
   @GameTest(template="empty") public static void sharedLibraryTabsFit(GameTestHelper h){for(int w:new int[]{240,320,480,650}){var l=SharedLibraryLayout.of(w,240);h.assertTrue(l.tabWidth()>0&&26+3*l.tabWidth()<=w-14,"Shared library tabs overflow");}h.succeed();}
   @GameTest(template="empty") public static void sharedLibraryRecipientClearsSendButton(GameTestHelper h){for(int w:new int[]{240,320,480,650}){var l=SharedLibraryLayout.of(w,240);h.assertTrue(l.targetWidth()>12&&14+l.targetWidth()+6<=w-106,"Recipient overlaps share action");}h.succeed();}
   @GameTest(template="empty") public static void sharedLibrarySmallViewportUsesFallback(GameTestHelper h){h.assertTrue(!SharedLibraryLayout.of(239,390).usable()&&!SharedLibraryLayout.of(650,219).usable()&&!SharedLibraryLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).usable(),"Unsupported viewport exposes controls");h.succeed();}
   @GameTest(template="empty") public static void sharedLibraryGeometryDoesNotOverflow(GameTestHelper h){h.assertTrue(SharedLibraryLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(SharedLibraryLayout.of(10000,10000)),"Shared layout overflow");h.succeed();}
}
