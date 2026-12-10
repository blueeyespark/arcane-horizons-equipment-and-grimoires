package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;
import io.redspace.ironsspellbooks.item.ILecternPlaceable;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class StoragePolish161GameTests {
   @GameTest(template="empty") public static void masterUsesOpenLecternModelWithoutRewritingBookData(GameTestHelper h){
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());book.setHoverName(Component.literal("My workshop"));var before=book.save(new CompoundTag());
      var placeable=(ILecternPlaceable)book.getItem();h.assertTrue(placeable.simpleTextureOverride(book).filter(new ResourceLocation("minecraft","textures/entity/enchanting_table_book.png")::equals).isPresent(),"Lectern still uses the held sprite/custom-pose branch");h.assertTrue(before.equals(book.save(new CompoundTag())),"Presentation API modified book identity or data");h.succeed();
   }
   @GameTest(template="empty") public static void vaultSearchFindsNamesIdsAndAllWordsWithoutMutation(GameTestHelper h){
      var bookcase=new ItemStack(Items.BOOKSHELF,32);var sword=new ItemStack(Items.IRON_SWORD);sword.setHoverName(Component.literal("Winter Research Blade"));sword.getOrCreateTag().putInt("Variant",9);var before=sword.save(new CompoundTag());
      h.assertTrue(VaultSearch.matches(bookcase,"minecraft:bookshelf")&&VaultSearch.matches(bookcase,"  BOOKSHELF  ")&&VaultSearch.matches(sword,"winter blade")&&VaultSearch.matches(sword,"iron_sword")&&VaultSearch.matches(sword,"Winter\tResearch"),"Name/ID/whitespace search failed");
      h.assertTrue(!VaultSearch.matches(bookcase,"winter")&&!VaultSearch.matches(sword,"winter absent")&&!VaultSearch.matches(ItemStack.EMPTY,"")&&VaultSearch.matches(bookcase,""),"Search returned unrelated/empty slots");h.assertTrue(before.equals(sword.save(new CompoundTag()))&&bookcase.getCount()==32,"Search changed stored data or quantities");h.succeed();
   }
   @GameTest(template="empty") public static void vaultToolsFitBesideUnchangedNativeGrid(GameTestHelper h){
      for(int width:new int[]{304,320,480,854,1920})for(int height:new int[]{230,240,258,390,1080}){var layout=new VaultScreenLayout(width,height);h.assertTrue(layout.toolsVisible()&&layout.left()>=4&&layout.top()>=4&&layout.toolsX()>=layout.left()+176+8&&layout.toolsX()+112<=width-4&&layout.top()+222<=height-4&&layout.width()==296,"Tools/grid/window bounds overlap");}
      h.assertTrue(!new VaultScreenLayout(303,258).toolsVisible()&&!new VaultScreenLayout(320,229).toolsVisible()&&new VaultScreenLayout(303,258).width()==176,"Small-window native grid fallback failed");h.succeed();
   }
   @GameTest(template="empty") public static void closingVaultRecoversCursorStackExactlyOnce(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"VaultReturnTest"));UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);var data=BookVaults.get(h.getLevel());h.assertTrue(data.create(actor.getUUID()),"Fixture owner could not unlock vault");var vault=data.inventory(actor.getUUID()).orElseThrow();var diamonds=new ItemStack(Items.DIAMOND,5);diamonds.setHoverName(Component.literal("Retain cursor data"));var expected=diamonds.copy();vault.setItem(0,diamonds);
      var menu=new BookVaultMenu(7,actor.getInventory(),vault,id);menu.clicked(0,0,ClickType.PICKUP,actor);h.assertTrue(menu.getCarried().getCount()==5&&vault.getItem(0).isEmpty(),"Native pickup failed");menu.removed(actor);menu.removed(actor);int count=0;boolean exact=false;for(int i=0;i<actor.getInventory().getContainerSize();i++){var stack=actor.getInventory().getItem(i);if(stack.is(Items.DIAMOND)){count+=stack.getCount();exact=ItemStack.matches(stack,expected);}}
      h.assertTrue(count==5&&exact&&menu.getCarried().isEmpty()&&vault.getItem(0).isEmpty(),"Vault close lost/duplicated cursor or metadata");h.succeed();
   }
}
