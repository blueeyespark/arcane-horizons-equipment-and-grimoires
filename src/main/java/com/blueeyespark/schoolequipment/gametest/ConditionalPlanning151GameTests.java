package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class ConditionalPlanning151GameTests {
   private static ItemStack enchanted(Item item,net.minecraft.world.item.enchantment.Enchantment enchantment,int level){var stack=new ItemStack(item);net.minecraft.world.item.enchantment.EnchantmentHelper.setEnchantments(Map.of(enchantment,level),stack);return stack;}
   private static float nativeRemaining(int points){return net.minecraft.world.damagesource.CombatRules.getDamageAfterMagicAbsorb(100,points);}
   private static ConditionalEquipmentPreview.Defense row(ConditionalEquipmentPreview.Report r,String label){return r.defense().stream().filter(d->d.condition().equals(label)).findFirst().orElseThrow();}
   private static ConditionalEquipmentPreview.Offense hit(ConditionalEquipmentPreview.Report r,String label){return r.offense().stream().filter(d->d.condition().equals(label)).findFirst().orElseThrow();}
   @GameTest(template="empty") public static void protectionRetainsUnchangedArmorAndDoesNotEquip(GameTestHelper h){
      var actor=h.makeMockPlayer();var chest=enchanted(Items.DIAMOND_CHESTPLATE,Enchantments.ALL_DAMAGE_PROTECTION,4);actor.setItemSlot(EquipmentSlot.CHEST,chest);
      var helmet=enchanted(Items.DIAMOND_HELMET,Enchantments.ALL_DAMAGE_PROTECTION,4);var before=chest.save(new CompoundTag());var target=helmet.save(new CompoundTag());
      var r=ConditionalEquipmentPreview.inspect(actor,Map.of(EquipmentSlot.HEAD,helmet));var ordinary=row(r,"Ordinary damage");
      h.assertTrue(r.available()&&ordinary.currentPoints()==4&&ordinary.plannedPoints()==8&&ordinary.currentRemaining()==nativeRemaining(4)&&ordinary.plannedRemaining()==nativeRemaining(8)&&ordinary.plannedRemaining()<ordinary.currentRemaining(),"Native protection/retained armor missing: "+r);
      h.assertTrue(actor.getItemBySlot(EquipmentSlot.HEAD).isEmpty()&&before.equals(chest.save(new CompoundTag()))&&target.equals(helmet.save(new CompoundTag())),"Preview changed equipment");h.succeed();
   }
   @GameTest(template="empty") public static void specializedProtectionDependsOnDamageTags(GameTestHelper h){
      var r=ConditionalEquipmentPreview.inspect(h.makeMockPlayer(),Map.of(EquipmentSlot.HEAD,enchanted(Items.DIAMOND_HELMET,Enchantments.FIRE_PROTECTION,4)));
      h.assertTrue(r.available()&&row(r,"Fire").plannedPoints()==8&&row(r,"Fire").plannedRemaining()==nativeRemaining(8)&&row(r,"Ordinary damage").plannedPoints()==0&&row(r,"Projectile").plannedRemaining()==100,"Fire protection leaked into other damage conditions: "+r);h.succeed();
   }
   @GameTest(template="empty") public static void fallAndProjectileAndExplosionUseNativeRules(GameTestHelper h){
      var actor=h.makeMockPlayer();var r=ConditionalEquipmentPreview.inspect(actor,Map.of(EquipmentSlot.FEET,enchanted(Items.DIAMOND_BOOTS,Enchantments.FALL_PROTECTION,4),EquipmentSlot.HEAD,enchanted(Items.DIAMOND_HELMET,Enchantments.PROJECTILE_PROTECTION,4),EquipmentSlot.CHEST,enchanted(Items.DIAMOND_CHESTPLATE,Enchantments.BLAST_PROTECTION,4)));
      h.assertTrue(r.available()&&row(r,"Fall").plannedPoints()==12&&row(r,"Fall").plannedRemaining()==nativeRemaining(12)&&row(r,"Projectile").plannedPoints()==8&&row(r,"Explosion").plannedPoints()==8&&row(r,"Fire").plannedPoints()==0,"Native damage conditions were conflated: "+r);h.succeed();
   }
   @GameTest(template="empty") public static void activeNativeReductionAndBypassArePreserved(GameTestHelper h){
      var r=ConditionalEquipmentPreview.inspect(h.makeMockPlayer(),Map.of(EquipmentSlot.HEAD,enchanted(Items.DIAMOND_HELMET,Enchantments.ALL_DAMAGE_PROTECTION,255)));
      h.assertTrue(r.available()&&row(r,"Ordinary damage").plannedPoints()==255&&row(r,"Ordinary damage").plannedRemaining()==nativeRemaining(255)&&row(r,"Bypasses enchantments").plannedPoints()==0&&row(r,"Bypasses enchantments").plannedRemaining()==100,"Cap or bypass changed: "+r);h.succeed();
   }
   @GameTest(template="empty") public static void smiteAndBaneDependOnCreatureType(GameTestHelper h){
      var actor=h.makeMockPlayer();actor.setItemSlot(EquipmentSlot.MAINHAND,enchanted(Items.DIAMOND_SWORD,Enchantments.SMITE,4));var sword=enchanted(Items.DIAMOND_SWORD,Enchantments.BANE_OF_ARTHROPODS,3);
      var r=ConditionalEquipmentPreview.inspect(actor,Map.of(EquipmentSlot.MAINHAND,sword));
      h.assertTrue(r.available()&&hit(r,"Undead").currentBonus()==10&&hit(r,"Undead").plannedBonus()==0&&hit(r,"Arthropods").currentBonus()==0&&hit(r,"Arthropods").plannedBonus()==7.5f&&hit(r,"Other creature types").plannedBonus()==0,"Creature-specific bonuses incorrect: "+r);h.succeed();
   }
   @GameTest(template="empty") public static void offhandIsNotInventedAsAnExtraMeleeWeapon(GameTestHelper h){
      var actor=h.makeMockPlayer();actor.setItemSlot(EquipmentSlot.MAINHAND,enchanted(Items.IRON_SWORD,Enchantments.SHARPNESS,3));
      var r=ConditionalEquipmentPreview.inspect(actor,Map.of(EquipmentSlot.OFFHAND,enchanted(Items.DIAMOND_SWORD,Enchantments.SMITE,5)));
      h.assertTrue(r.available()&&hit(r,"Undead").currentBonus()==2&&hit(r,"Undead").plannedBonus()==2,"Offhand multiplied main-hand damage: "+r);h.succeed();
   }
   @GameTest(template="empty") public static void malformedOrUnknownEnchantmentsWithholdEntireConditionalComponent(GameTestHelper h){
      var actor=h.makeMockPlayer();for(String kind:List.of("wrong_root","wrong_entries","unknown","negative","excessive","duplicate","fractional","overflow","alias")){
         var stack=new ItemStack(Items.DIAMOND_HELMET);var tag=stack.getOrCreateTag();var list=new ListTag();var entry=new CompoundTag();entry.putString("id",kind.equals("unknown")?"missing:enchant":"minecraft:protection");entry.putShort("lvl",(short)(kind.equals("negative")?-1:kind.equals("excessive")?256:4));list.add(entry);
         if(kind.equals("fractional"))entry.putDouble("lvl",1.5);if(kind.equals("overflow"))entry.putLong("lvl",4294967300L);if(kind.equals("duplicate"))list.add(entry.copy());if(kind.equals("alias")){var alias=entry.copy();alias.putString("id","protection");list.add(alias);}if(kind.equals("wrong_entries")){list=new ListTag();list.add(StringTag.valueOf("bad"));}tag.put("Enchantments",list);if(kind.equals("wrong_root"))tag.putString("Enchantments","bad");var before=stack.save(new CompoundTag());
         var r=ConditionalEquipmentPreview.inspect(actor,Map.of(EquipmentSlot.HEAD,stack));h.assertTrue(!r.available()&&r.defense().isEmpty()&&r.offense().isEmpty()&&before.equals(stack.save(new CompoundTag())),"Malformed enchantment accepted or rewritten: "+kind);
      }h.succeed();
   }
   @GameTest(template="empty") public static void emptyAndRemovalScenariosDoNotInheritOldEnchantments(GameTestHelper h){
      var actor=h.makeMockPlayer();actor.setItemSlot(EquipmentSlot.HEAD,enchanted(Items.DIAMOND_HELMET,Enchantments.ALL_DAMAGE_PROTECTION,4));var r=ConditionalEquipmentPreview.inspect(actor,Map.of(EquipmentSlot.HEAD,ItemStack.EMPTY));
      h.assertTrue(r.available()&&row(r,"Ordinary damage").currentPoints()==4&&row(r,"Ordinary damage").plannedPoints()==0&&row(r,"Ordinary damage").plannedRemaining()==100,"Removed armor retained enchantment bonus");h.succeed();
   }
   @GameTest(template="empty") public static void equipmentAppraisalAndPlanningShareConditionalReport(GameTestHelper h){
      var actor=h.makeMockPlayer();var sword=enchanted(Items.DIAMOND_SWORD,Enchantments.SMITE,4);var report=EquipmentPlanning.inspect(actor,sword,ItemStack.EMPTY,EquipmentSlot.MAINHAND,1,2,"owned snapshot");String text=String.join("\n",report.comparison());
      h.assertTrue(text.contains("CONDITIONAL ENCHANTMENT SCENARIOS")&&text.contains("Undead | extra melee damage 0.00 -> 10.00")&&report.comparison().size()<=EquipmentPlanning.MAX_LINES,"Appraisal omitted shared conditional report: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void namedBuildIncludesNativeScenarioWithoutChangingPlanOrInventory(GameTestHelper h){
      var actor=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());actor.getInventory().setItem(0,book);var sword=enchanted(Items.DIAMOND_SWORD,Enchantments.SMITE,4);actor.getInventory().setItem(1,sword);
      h.assertTrue(GrimoireBuildPlans.change(actor,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Undead build",1).success(),"Plan create failed");var id=GrimoireBuildPlans.list(book).get(0).id();
      h.assertTrue(GrimoireBuildPlans.change(actor,book,1,GrimoireBuildPlans.Action.ADD_ITEM,id,"minecraft:diamond_sword",1).success(),"Add failed");var cat=PlanGearCatalog.capture(actor,book,GrimoireData.bookId(book),id,2,net.minecraft.resources.ResourceLocation.tryParse("minecraft:diamond_sword"));
      h.assertTrue(PlanGearCatalog.select(actor,book,GrimoireData.bookId(book),id,2,cat.choiceRevision(),cat.selected(),cat.token(),cat.candidates().get(0).index(),EquipmentSlot.MAINHAND.ordinal()).success(),"Select failed");
      var before=book.save(new CompoundTag());var swordBefore=sword.save(new CompoundTag());var report=BuildPlanOverview.inspect(actor,book,id,2,BuildPlanOverview.Mode.OWNED_UNIQUE);String text=String.join("\n",report.lines());
      h.assertTrue(report.available()&&text.contains("Undead | extra melee damage 0.00 -> 10.00")&&text.contains("equip-triggered sets")&&before.equals(book.save(new CompoundTag()))&&swordBefore.equals(sword.save(new CompoundTag()))&&actor.getMainHandItem()==book,"Joint native report missing or preview mutated state: "+text);h.succeed();
   }
   @GameTest(template="empty") public static void unresolvedBuildDoesNotPublishPartialConditionalNumbers(GameTestHelper h){
      var actor=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());actor.getInventory().setItem(0,book);
      GrimoireBuildPlans.change(actor,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Missing gear",1);var id=GrimoireBuildPlans.list(book).get(0).id();GrimoireBuildPlans.change(actor,book,1,GrimoireBuildPlans.Action.ADD_ITEM,id,"minecraft:diamond_helmet",1);
      var report=BuildPlanOverview.inspect(actor,book,id,2,BuildPlanOverview.Mode.OWNED_UNIQUE);String text=String.join("\n",report.lines());h.assertTrue(text.contains("UNRESOLVED")&&!text.contains("CONDITIONAL ENCHANTMENT SCENARIOS")&&!text.contains(" | remaining "),"Incomplete plan published conditional numbers: "+text);h.succeed();
   }
}
