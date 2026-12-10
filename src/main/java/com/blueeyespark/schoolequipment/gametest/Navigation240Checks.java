package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.network.CycleGrimoirePagePacket;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import java.util.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.authlib.GameProfile;
import net.minecraftforge.common.util.FakePlayer;
public final class Navigation240Checks {
 public static void directionSurvivesNetworkAndRejectsInvalid(GameTestHelper h){
  var id=UUID.randomUUID();for(int direction:new int[]{-1,1}){var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{CycleGrimoirePagePacket.encode(new CycleGrimoirePagePacket(id,direction),b);var copy=CycleGrimoirePagePacket.decode(b);h.assertTrue(copy.bookId().equals(id)&&copy.direction()==direction&&b.readableBytes()==0,"Page direction lost over network");}finally{b.release();}}
  for(int direction:new int[]{0,2,-2,Integer.MIN_VALUE,Integer.MAX_VALUE}){boolean denied=false;try{new CycleGrimoirePagePacket(id,direction);}catch(IllegalArgumentException expected){denied=true;}h.assertTrue(denied,"Invalid page direction accepted");}h.assertTrue(new CycleGrimoirePagePacket(id).direction()==1,"Existing forward caller changed");h.succeed();
 }
 public static void previousReturnsToHolyWithoutFullCycle(GameTestHelper h){
  var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Navigation240"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var holy=new ResourceLocation("irons_spellbooks","holy");var ice=new ResourceLocation("irons_spellbooks","ice");var lightning=new ResourceLocation("irons_spellbooks","lightning");for(var school:List.of(holy,ice,lightning))GrimoireData.page(book,school);var pages=new ArrayList<>(GrimoireData.schools(book));
  h.assertTrue(GrimoireCastingAdapter.activateSchool(book,holy)&&MasterGrimoireItem.cyclePage(book,actor,1)&&MasterGrimoireItem.cyclePage(book,actor,-1)&&GrimoireData.activeSchool(book).equals(holy),"Previous school did not return directly to Holy");
  GrimoireCastingAdapter.activateSchool(book,pages.get(0));h.assertTrue(MasterGrimoireItem.cyclePage(book,actor,-1)&&GrimoireData.activeSchool(book).equals(pages.get(pages.size()-1)),"Previous failed at first-school boundary");h.assertTrue(MasterGrimoireItem.cyclePage(book,actor,1)&&GrimoireData.activeSchool(book).equals(pages.get(0)),"Next failed at last-school boundary");h.assertTrue(!MasterGrimoireItem.cyclePage(book,actor,0)&&GrimoireData.activeSchool(book).equals(pages.get(0)),"Invalid direction changed active school");h.succeed();
 }
}
