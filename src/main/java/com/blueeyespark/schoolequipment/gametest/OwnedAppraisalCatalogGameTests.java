package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class OwnedAppraisalCatalogGameTests {
    private record Fixture(Player player,ItemStack book,UUID id) {}
    private static Fixture fixture(GameTestHelper h){var player=h.makeMockPlayer();player.getInventory().clearContent();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var id=UUID.randomUUID();GrimoireData.persistBookId(book,id);player.getInventory().setItem(0,book);player.getInventory().setItem(1,new ItemStack(Items.BOOKSHELF,12));return new Fixture(player,book,id);}
    private static int bookshelf(OwnedAppraisalCatalog.Snapshot snapshot){return snapshot.rows().stream().filter(r->r.itemId().toString().equals("minecraft:bookshelf")).findFirst().orElseThrow().index();}
    private static EquipmentPlanning.Report inspect(Fixture f,OwnedAppraisalCatalog.Snapshot snapshot,int index,long tick){return OwnedAppraisalCatalog.inspect(f.player,f.book,f.id,snapshot.token(),index,-1,tick);}
    private static boolean has(EquipmentPlanning.Report report,String text){return report.basis().contains(text)||report.details().stream().anyMatch(s->s.contains(text));}
    @GameTest(template="empty") public static void capturesOwnedStacksWithExactCountsAndLocations(GameTestHelper h){var f=fixture(h);var snapshot=OwnedAppraisalCatalog.capture(f.player,f.id,100);h.assertTrue(snapshot.rows().size()==2&&snapshot.rows().get(bookshelf(snapshot)).count()==12&&snapshot.rows().get(bookshelf(snapshot)).location().equals("Inventory slot 2"),"Catalog lost count or stable address");h.succeed();}
    @GameTest(template="empty") public static void validOwnedSelectionProducesOneItemReadonlyAppraisal(GameTestHelper h){var f=fixture(h);var before=f.player.getInventory().getItem(1).save(new CompoundTag());var snapshot=OwnedAppraisalCatalog.capture(f.player,f.id,100);var report=inspect(f,snapshot,bookshelf(snapshot),101);h.assertTrue(has(report,"Owned stack count 12")&&has(report,"ONE item")&&report.choices().isEmpty()&&before.equals(f.player.getInventory().getItem(1).save(new CompoundTag())),"Owned appraisal mutated stack, lost quantity, or allowed planning mutation");h.succeed();}
    @GameTest(template="empty") public static void changedCountRejectsOldSnapshot(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);f.player.getInventory().getItem(1).shrink(1);h.assertTrue(has(inspect(f,s,bookshelf(s),101),"changed or moved"),"Changed count appraised old copy");h.succeed();}
    @GameTest(template="empty") public static void changedTagsRejectOldSnapshot(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);f.player.getInventory().getItem(1).getOrCreateTag().putString("Changed","yes");h.assertTrue(has(inspect(f,s,bookshelf(s),101),"changed or moved"),"Changed tags appraised old copy");h.succeed();}
    @GameTest(template="empty") public static void movedStackRejectsOldAddress(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);f.player.getInventory().setItem(2,f.player.getInventory().getItem(1));f.player.getInventory().setItem(1,ItemStack.EMPTY);h.assertTrue(has(inspect(f,s,bookshelf(s),101),"changed or moved"),"Moved item followed into another slot");h.succeed();}
    @GameTest(template="empty") public static void replacedItemRejectsOldAddress(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);f.player.getInventory().setItem(1,new ItemStack(Items.STONE,12));h.assertTrue(has(inspect(f,s,bookshelf(s),101),"changed or moved"),"Replacement appraised captured item");h.succeed();}
    @GameTest(template="empty") public static void expiryBoundaryAndRollbackRejectTickets(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);int index=bookshelf(s);h.assertTrue(has(inspect(f,s,index,99),"expired or changed")&&has(inspect(f,s,index,300),"expired or changed")&&has(inspect(f,s,index,299),"Owned stack count 12"),"TTL boundary or rollback invalid");h.succeed();}
    @GameTest(template="empty") public static void newCaptureInvalidatesPreviousToken(GameTestHelper h){var f=fixture(h);var old=OwnedAppraisalCatalog.capture(f.player,f.id,100);var fresh=OwnedAppraisalCatalog.capture(f.player,f.id,101);h.assertTrue(!fresh.token().equals(old.token())&&has(inspect(f,old,bookshelf(old),102),"expired or changed"),"Old catalog token retained authority");h.succeed();}
    @GameTest(template="empty") public static void wrongTokenBookAndIndexNeverResolve(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);h.assertTrue(has(OwnedAppraisalCatalog.inspect(f.player,f.book,f.id,UUID.randomUUID(),0,-1,101),"expired or changed")&&has(OwnedAppraisalCatalog.inspect(f.player,f.book,UUID.randomUUID(),s.token(),0,-1,101),"expired or changed")&&has(inspect(f,s,-1,101),"expired or changed")&&has(inspect(f,s,128,101),"expired or changed"),"Invalid ticket selection accepted");h.succeed();}
    @GameTest(template="empty") public static void otherPlayerCannotUseCapturedToken(GameTestHelper h){var owner=fixture(h);var s=OwnedAppraisalCatalog.capture(owner.player,owner.id,100);var stranger=fixture(h);h.assertTrue(has(OwnedAppraisalCatalog.inspect(stranger.player,owner.book,owner.id,s.token(),bookshelf(s),-1,101),"expired or changed"),"Cross-player ticket accepted");h.succeed();}
    @GameTest(template="empty") public static void missingBookCannotCaptureAndInvalidatesOldTicket(GameTestHelper h){var f=fixture(h);var old=OwnedAppraisalCatalog.capture(f.player,f.id,100);f.player.getInventory().setItem(0,ItemStack.EMPTY);var unavailable=OwnedAppraisalCatalog.capture(f.player,f.id,101);h.assertTrue(unavailable.rows().isEmpty()&&unavailable.notice().contains("not owned")&&has(inspect(f,old,bookshelf(old),102),"expired or changed"),"Unowned book created or retained ticket");h.succeed();}
    @GameTest(template="empty") public static void removedOrMovedBookRejectsInspection(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);f.player.getInventory().setItem(3,f.book);f.player.getInventory().setItem(0,ItemStack.EMPTY);h.assertTrue(has(inspect(f,s,bookshelf(s),101),"captured owned address"),"Source book moved but ticket retained authority");h.succeed();}
    @GameTest(template="empty") public static void inventoryArmorAndOffhandAreNotDuplicated(GameTestHelper h){var f=fixture(h);f.player.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));f.player.getInventory().setItem(40,new ItemStack(Items.DIAMOND));var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);h.assertTrue(s.rows().size()==4&&s.rows().stream().filter(r->r.location().equals("Armor head")).count()==1&&s.rows().stream().filter(r->r.location().equals("Offhand")).count()==1,"Native armor/offhand duplicate scan");h.succeed();}
    @GameTest(template="empty") public static void namesAreSanitizedWithoutChangingItemTags(GameTestHelper h){var f=fixture(h);var stack=f.player.getInventory().getItem(1);stack.setHoverName(net.minecraft.network.chat.Component.literal("\u00a7cShelf\n\u202E"+"x".repeat(120)));var before=stack.save(new CompoundTag());var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);var name=s.rows().get(bookshelf(s)).name();h.assertTrue(name.length()<=96&&!name.contains("\u00a7")&&!name.contains("\n")&&!name.contains("\u202E")&&stack.save(new CompoundTag()).equals(before),"Name sanitation changed item or leaked control text");h.succeed();}
    @GameTest(template="empty") public static void negativeTimeCaptureInvalidatesTicket(GameTestHelper h){var f=fixture(h);var old=OwnedAppraisalCatalog.capture(f.player,f.id,100);h.assertTrue(OwnedAppraisalCatalog.capture(f.player,f.id,-1).rows().isEmpty()&&has(inspect(f,old,bookshelf(old),101),"expired or changed"),"Negative time captured or retained authority");h.succeed();}
    @GameTest(template="empty") public static void everyPartialNoticeFlagSurvivesWireBound(GameTestHelper h){String text=OwnedAppraisalCatalog.notice(true,true,true);h.assertTrue(text.length()<=192&&text.contains("provider entries unavailable")&&text.contains("Rows capped at 128")&&text.contains("41 inventory / 256 Curio slots")&&text.contains("no cosmetics or nested storage"),"Combined notice hid safety limits");h.succeed();}
    @GameTest(template="empty") public static void catalogRowsAreImmutable(GameTestHelper h){var f=fixture(h);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);boolean rejected=false;try{s.rows().clear();}catch(UnsupportedOperationException expected){rejected=true;}h.assertTrue(rejected&&s.rows().size()==2,"Rows mutable");h.succeed();}
    @GameTest(template="empty") public static void oversizedCountIsOmittedRatherThanMisreported(GameTestHelper h){var f=fixture(h);f.player.getInventory().getItem(1).setCount(OwnedAppraisalCatalog.MAX_COUNT+1);var s=OwnedAppraisalCatalog.capture(f.player,f.id,100);h.assertTrue(s.rows().size()==1&&s.notice().contains("provider entries unavailable"),"Oversized count clamped or exposed");h.succeed();}
    @GameTest(template="empty") public static void functionalCuriosListedButCosmeticDecoysExcluded(GameTestHelper h){
        var player=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"AppraisalCurio"));
        var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();GrimoireData.persistBookId(book,id);player.getInventory().setItem(0,book);
        var slots=top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("spellbook").orElseThrow();
        var functional=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(functional,UUID.randomUUID());
        slots.getStacks().setStackInSlot(0,functional);slots.getCosmeticStacks().setStackInSlot(0,new ItemStack(Items.EMERALD));
        try{var s=OwnedAppraisalCatalog.capture(player,id,100);
            h.assertTrue(s.rows().size()==2&&s.rows().stream().filter(r->r.location().equals("Curio spellbook [1]")).count()==1
                    &&s.rows().stream().noneMatch(r->r.itemId().toString().equals("minecraft:emerald")),"Functional Curio missing or cosmetic decoy included");
        }finally{slots.getStacks().setStackInSlot(0,ItemStack.EMPTY);slots.getCosmeticStacks().setStackInSlot(0,ItemStack.EMPTY);player.discard();}h.succeed();
    }
    @GameTest(template="empty") public static void changedAndRemovedFunctionalCurioRejectCapturedAddress(GameTestHelper h){
        var player=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"AppraisalMove"));
        var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();GrimoireData.persistBookId(book,id);player.getInventory().setItem(0,book);
        var slots=top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("spellbook").orElseThrow();
        try{for(boolean removed:new boolean[]{false,true}){
            var functional=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(functional,UUID.randomUUID());slots.getStacks().setStackInSlot(0,functional);
            var s=OwnedAppraisalCatalog.capture(player,id,100);int index=s.rows().stream().filter(r->r.location().equals("Curio spellbook [1]")).findFirst().orElseThrow().index();
            slots.getStacks().setStackInSlot(0,removed?ItemStack.EMPTY:new ItemStack(Items.STONE));
            h.assertTrue(has(OwnedAppraisalCatalog.inspect(player,book,id,s.token(),index,-1,101),"changed or moved"),"Changed or removed functional Curio appraised stale snapshot");
        }}finally{slots.getStacks().setStackInSlot(0,ItemStack.EMPTY);player.discard();}h.succeed();
    }
}
