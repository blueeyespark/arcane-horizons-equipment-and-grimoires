package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import top.theillusivec4.curios.api.CuriosApi;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class PlanCurios147GameTests {
   private static final ResourceLocation ITEM=ResourceLocation.tryParse("irons_spellbooks:iron_spell_book");
   private record Fixture(Player actor,ItemStack book,UUID bookId,UUID plan,ItemStack candidate,CurioPlanInspection.Address address){}
   private static Fixture fixture(GameTestHelper h){
      var actor=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID bookId=UUID.randomUUID();GrimoireData.persistBookId(book,bookId);actor.getInventory().setItem(0,book);
      h.assertTrue(GrimoireBuildPlans.change(actor,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Native Curio plan",1).success(),"Create failed");UUID plan=GrimoireBuildPlans.list(book).get(0).id();
      h.assertTrue(GrimoireBuildPlans.change(actor,book,1,GrimoireBuildPlans.Action.ADD_ITEM,plan,ITEM.toString(),1).success(),"Native item goal failed");
      var candidate=new ItemStack(BuiltInRegistries.ITEM.get(ITEM));h.assertTrue(!candidate.isEmpty(),"Native book fixture missing");
      var address=CurioPlanInspection.slots(actor).stream().map(CurioPlanInspection.Slot::address).filter(a->a.identifier().equals("spellbook")).findFirst().orElseThrow();
      CuriosApi.addModifier(candidate,Attributes.LUCK,"Planned native fixture",UUID.randomUUID(),2,AttributeModifier.Operation.ADDITION,address.identifier());actor.getInventory().setItem(1,candidate);
      return new Fixture(actor,book,bookId,plan,candidate,address);
   }
   private static PlanGearCatalog.Snapshot catalog(Fixture f){return PlanGearCatalog.capture(f.actor,f.book,f.bookId,f.plan,GrimoireBuildPlans.revision(f.book),ITEM);}
   private static GrimoireBuildPlans.Result select(Fixture f,PlanGearCatalog.Snapshot c){return PlanGearCatalog.select(f.actor,f.book,f.bookId,f.plan,c.planRevision(),c.choiceRevision(),ITEM,c.token(),c.candidates().get(0).index(),-1,f.address);}
   private static String preview(Fixture f){return String.join("\n",BuildPlanOverview.inspect(f.actor,f.book,f.plan,GrimoireBuildPlans.revision(f.book),BuildPlanOverview.Mode.OWNED_UNIQUE).lines());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Unsafe Curio role accepted");}
   @GameTest(template="empty") public static void nativeCurioRoleCanBeSavedAndPreviewedWithoutEquipping(GameTestHelper h){
      var f=fixture(h);var before=f.candidate.save(new CompoundTag());var c=catalog(f);h.assertTrue(c.available()&&c.candidates().get(0).curios().contains(f.address),"Native valid spellbook role missing: "+c);
      h.assertTrue(select(f,c).success(),"Curio save failed");var choice=PlanEquipmentChoices.list(f.book,f.plan).get(0);String report=preview(f);
      h.assertTrue(f.address.equals(choice.curio())&&choice.slot()==-1&&report.contains("minecraft:generic.luck | current 0.0000 | projected 2.0000")&&!report.contains("UNAVAILABLE"),"Saved Curio preview missing: "+report);
      h.assertTrue(before.equals(f.candidate.save(new CompoundTag()))&&CurioPlanInspection.slots(f.actor).stream().allMatch(s->s.stack().isEmpty()),"Preview equipped or changed gear");h.succeed();
   }
   @GameTest(template="empty") public static void standardAndCurioProposalsShareOneProjection(GameTestHelper h){
      var f=fixture(h);var lines=BuildPlanOverview.combined(f.actor,Map.of(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET)),Map.of(f.address,f.candidate));
      h.assertTrue(lines.stream().anyMatch(s->s.contains("generic.luck | current 0.0000 | projected 2.0000"))&&lines.stream().anyMatch(s->s.contains("generic.armor | current 0.0000 | projected 3.0000")),"Standard/Curio joint scenario failed: "+lines);h.succeed();
   }
   @GameTest(template="empty") public static void curioReplacementRemovesOutgoingNativeModifierFirst(GameTestHelper h){
      var f=fixture(h);var worn=new ItemStack(BuiltInRegistries.ITEM.get(ITEM));UUID old=UUID.randomUUID();CuriosApi.addModifier(worn,Attributes.LUCK,"Old fixture",old,1,AttributeModifier.Operation.ADDITION,"spellbook");
      CuriosApi.getCuriosInventory(f.actor).resolve().orElseThrow().getStacksHandler("spellbook").orElseThrow().getStacks().setStackInSlot(f.address.index(),worn);
      f.actor.getAttribute(Attributes.LUCK).addTransientModifier(new AttributeModifier(old,"Old fixture",1,AttributeModifier.Operation.ADDITION));
      var lines=BuildPlanOverview.combined(f.actor,Map.of(),Map.of(f.address,f.candidate));h.assertTrue(lines.stream().anyMatch(s->s.contains("generic.luck | current 1.0000 | projected 2.0000 | delta 1.0000"))&&f.actor.getAttributeValue(Attributes.LUCK)==1,"Outgoing Curio modifier retained, preview failed or live value changed: "+lines);h.succeed();
   }
   @GameTest(template="empty") public static void slotCapacityChangesWithholdAllNumericComponents(GameTestHelper h){
      var f=fixture(h);CuriosApi.addSlotModifier(f.candidate,"ring","Capacity fixture",UUID.randomUUID(),1,AttributeModifier.Operation.ADDITION,"spellbook");
      var lines=BuildPlanOverview.combined(f.actor,Map.of(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET)),Map.of(f.address,f.candidate));h.assertTrue(lines.stream().anyMatch(s->s.contains("UNAVAILABLE"))&&lines.stream().noneMatch(s->s.contains(" | projected ")),"Capacity-changing Curio produced partial numeric scenario: "+lines);h.succeed();
   }
   @GameTest(template="empty") public static void nonexistentOrInvalidNativeCurioRoleDoesNotRewriteChoices(GameTestHelper h){
      var f=fixture(h);var before=f.book.save(new CompoundTag());var missing=new CurioPlanInspection.Address("missing_slot",0);
      h.assertTrue(!PlanEquipmentChoices.save(f.actor,f.book,f.plan,2,0,ITEM,f.candidate,-1,missing).success()&&before.equals(f.book.save(new CompoundTag())),"Missing Curio slot saved");
      h.assertTrue(!CurioPlanInspection.allowed(f.actor,new ItemStack(Items.STONE),f.address),"Native slot validator accepted stone");h.succeed();
   }
   @GameTest(template="empty") public static void movedCatalogSourceCannotSaveACurioChoice(GameTestHelper h){
      var f=fixture(h);var c=catalog(f);f.actor.getInventory().setItem(1,ItemStack.EMPTY);f.actor.getInventory().setItem(2,f.candidate);var before=f.book.save(new CompoundTag());
      h.assertTrue(!select(f,c).success()&&before.equals(f.book.save(new CompoundTag())),"Moved server catalog source saved a Curio choice");h.succeed();
   }
   @GameTest(template="empty") public static void versionOneReferencesReadWithoutRewriteAndUpgradeOnEdit(GameTestHelper h){
      var f=fixture(h);h.assertTrue(PlanEquipmentChoices.save(f.actor,f.book,f.plan,2,0,ITEM,f.candidate,-1).success(),"Standard fixture failed");GrimoireData.root(f.book).getCompound(PlanEquipmentChoices.KEY).putInt("Version",1);var before=f.book.save(new CompoundTag());
      h.assertTrue(PlanEquipmentChoices.supported(f.book)&&PlanEquipmentChoices.list(f.book,f.plan).get(0).curio()==null&&before.equals(f.book.save(new CompoundTag())),"Reading version 1 rewrote it");
      h.assertTrue(select(f,catalog(f)).success()&&GrimoireData.root(f.book).getCompound(PlanEquipmentChoices.KEY).getInt("Version")==2,"Curio edit did not upgrade known version 1");h.succeed();
   }
   @GameTest(template="empty") public static void malformedCurioReferencesRemainPreservedReadOnly(GameTestHelper h){
      var f=fixture(h);h.assertTrue(select(f,catalog(f)).success(),"Curio fixture failed");var data=GrimoireData.root(f.book).getCompound(PlanEquipmentChoices.KEY);data.getList("Choices",Tag.TAG_COMPOUND).getCompound(0).remove("CurioIndex");var before=f.book.save(new CompoundTag());
      h.assertTrue(!PlanEquipmentChoices.supported(f.book)&&!PlanGearCatalog.capture(f.actor,f.book,f.bookId,f.plan,2,ITEM).available()&&before.equals(f.book.save(new CompoundTag())),"Malformed Curio reference ignored or replaced");h.succeed();
   }
   @GameTest(template="empty") public static void curioChoiceSurvivesSerializationAndClearRemovesOnlyReference(GameTestHelper h){
      var f=fixture(h);h.assertTrue(select(f,catalog(f)).success(),"Curio fixture failed");var restored=ItemStack.of(f.book.save(new CompoundTag()));h.assertTrue(PlanEquipmentChoices.list(restored,f.plan).equals(PlanEquipmentChoices.list(f.book,f.plan)),"Reload lost native slot address");
      var gear=f.candidate.save(new CompoundTag());h.assertTrue(PlanEquipmentChoices.save(f.actor,f.book,f.plan,2,PlanEquipmentChoices.revision(f.book),ITEM,null,-1).success()&&PlanEquipmentChoices.list(f.book,f.plan).isEmpty()&&GrimoireBuildPlans.list(f.book).get(0).targets().size()==1&&gear.equals(f.candidate.save(new CompoundTag())),"Clear deleted gear or goals");h.succeed();
   }
   @GameTest(template="empty") public static void curioRolePacketsRoundTripAndRemainCorrelated(GameTestHelper h){
      var f=fixture(h);h.assertTrue(select(f,catalog(f)).success(),"Curio fixture failed");var c=catalog(f);UUID request=UUID.randomUUID();var packet=new PlanGearSnapshotPacket(f.bookId,request,f.plan,2,c);var b=new FriendlyByteBuf(Unpooled.buffer());
      try{PlanGearSnapshotPacket.encode(packet,b);var decoded=PlanGearSnapshotPacket.decode(b);h.assertTrue(decoded.equals(packet)&&decoded.matches(f.bookId,request,f.plan,2)&&!decoded.matches(f.bookId,UUID.randomUUID(),f.plan,2),"Curio response lost role or correlation");}finally{b.release();}
      var action=new RequestPlanGearPacket(f.bookId,request,f.plan,2,c.choiceRevision(),RequestPlanGearPacket.Action.SELECT,ITEM,c.token(),c.candidates().get(0).index(),-1,f.address);b=new FriendlyByteBuf(Unpooled.buffer());try{RequestPlanGearPacket.encode(action,b);h.assertTrue(action.equals(RequestPlanGearPacket.decode(b)),"Curio action lost address");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void curioRoleBoundsAndMutuallyExclusiveRolesAreStrict(GameTestHelper h){
      var f=fixture(h);rejects(h,()->new CurioPlanInspection.Address("spellbook",256));rejects(h,()->new CurioPlanInspection.Address("Invalid Role",0));
      rejects(h,()->new PlanEquipmentChoices.Choice(f.plan,ITEM,PlanEquipmentChoices.fingerprint(f.candidate),EquipmentSlot.HEAD.ordinal(),f.address));
      rejects(h,()->new RequestPlanGearPacket(f.bookId,UUID.randomUUID(),f.plan,2,0,RequestPlanGearPacket.Action.REQUEST,ITEM,GrimoireBuildPlans.NONE,-1,-1,f.address));
      rejects(h,()->new PlanGearCatalog.Candidate(0,"Book","Inventory",1,PlanEquipmentChoices.fingerprint(f.candidate),0,-1,"",Collections.nCopies(65,f.address)));h.succeed();
   }
   @GameTest(template="empty") public static void sourceRetainedInHandCannotAlsoFillPlannedCurio(GameTestHelper h){
      var f=fixture(h);f.actor.getInventory().setItem(1,ItemStack.EMPTY);f.actor.setItemSlot(EquipmentSlot.OFFHAND,f.candidate);
      h.assertTrue(!PlanGearAllocation.available(f.actor,Map.of(),Map.of(f.address,f.candidate)),"Retained hand supplied duplicate planned Curio");
      f.actor.setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);CuriosApi.getCuriosInventory(f.actor).resolve().orElseThrow().getStacksHandler("spellbook").orElseThrow().getStacks().setStackInSlot(f.address.index(),f.candidate);
      h.assertTrue(PlanGearAllocation.available(f.actor,Map.of(),Map.of(f.address,f.candidate)),"Unchanged selected Curio needed another copy");h.succeed();
   }
   @GameTest(template="empty") public static void twoGoalsCannotOccupyOneFunctionalCurioRole(GameTestHelper h){
      var f=fixture(h);h.assertTrue(select(f,catalog(f)).success(),"First choice failed");var other=ResourceLocation.tryParse("irons_spellbooks:copper_spell_book");var stack=new ItemStack(BuiltInRegistries.ITEM.get(other));f.actor.getInventory().setItem(2,stack);
      h.assertTrue(GrimoireBuildPlans.change(f.actor,f.book,2,GrimoireBuildPlans.Action.ADD_ITEM,f.plan,other.toString(),1).success(),"Second goal failed");
      h.assertTrue(PlanEquipmentChoices.save(f.actor,f.book,f.plan,3,PlanEquipmentChoices.revision(f.book),other,stack,-1,f.address).success(),"Second valid reference failed");String report=preview(f);
      h.assertTrue(report.contains("SLOT CONFLICT")&&report.contains("JOINT ATTRIBUTES UNAVAILABLE")&&!report.contains(" | projected "),"One Curio slot supplied two simultaneous items: "+report);h.succeed();
   }
   @GameTest(template="empty") public static void savedCurioRoleWhichNoLongerExistsDoesNotFallBack(GameTestHelper h){
      var f=fixture(h);h.assertTrue(select(f,catalog(f)).success(),"Curio choice failed");GrimoireData.root(f.book).getCompound(PlanEquipmentChoices.KEY).getList("Choices",Tag.TAG_COMPOUND).getCompound(0).putInt("CurioIndex",255);var before=f.book.save(new CompoundTag());String report=preview(f);
      h.assertTrue(report.contains("SAVED CHOICE UNRESOLVED")&&!report.contains(" | projected ")&&before.equals(f.book.save(new CompoundTag())),"Missing functional Curio role was substituted or erased: "+report);h.succeed();
   }
   @GameTest(template="empty") public static void oversizedWireCurioRoleListIsRejectedBeforeReadingEntries(GameTestHelper h){
      var f=fixture(h);var b=new FriendlyByteBuf(Unpooled.buffer());try{
         b.writeUUID(f.bookId);b.writeUUID(UUID.randomUUID());b.writeUUID(f.plan);b.writeVarInt(2);b.writeBoolean(true);b.writeVarInt(0);b.writeUUID(UUID.randomUUID());b.writeBoolean(false);b.writeVarInt(0);b.writeVarInt(1);
         b.writeVarInt(0);b.writeUtf("Book");b.writeUtf("Inventory");b.writeVarInt(1);b.writeUtf(PlanEquipmentChoices.fingerprint(f.candidate));b.writeVarInt(0);b.writeVarInt(-1);b.writeUtf("");b.writeVarInt(65);
         rejects(h,()->PlanGearSnapshotPacket.decode(b));
      }finally{b.release();}h.succeed();
   }
}
