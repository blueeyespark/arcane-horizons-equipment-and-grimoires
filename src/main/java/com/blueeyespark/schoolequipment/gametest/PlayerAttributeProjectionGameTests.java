package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlayerAttributeProjectionGameTests{
   private static PlayerAttributeProjection.Modifier modifier(double amount,AttributeModifier.Operation operation){return new PlayerAttributeProjection.Modifier(UUID.randomUUID(),amount,operation);}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Unsafe attribute projection accepted");}
   @GameTest(template="empty") public static void projectedArithmeticMatchesNativeAdditionBaseAndTotalOperations(GameTestHelper h){
      var modifiers=List.of(modifier(5,AttributeModifier.Operation.ADDITION),modifier(.2,AttributeModifier.Operation.MULTIPLY_BASE),modifier(-.1,AttributeModifier.Operation.MULTIPLY_BASE),modifier(.5,AttributeModifier.Operation.MULTIPLY_TOTAL),modifier(.25,AttributeModifier.Operation.MULTIPLY_TOTAL));
      var nativeInstance=new AttributeInstance(Attributes.MAX_HEALTH,instance->{});nativeInstance.setBaseValue(10);
      for(var m:modifiers)nativeInstance.addTransientModifier(new AttributeModifier(m.id(),"Projection fixture",m.amount(),m.operation()));
      h.assertTrue(Math.abs(PlayerAttributeProjection.evaluate(10,modifiers)-nativeInstance.getValue())<1E-9,"Projection diverged from native attribute arithmetic");h.succeed();
   }
   @GameTest(template="empty") public static void replacementRemovesOldUuidBeforeAddingNewAndPreservesOtherModifiers(GameTestHelper h){
      var old=modifier(2,AttributeModifier.Operation.ADDITION);var retained=modifier(.5,AttributeModifier.Operation.MULTIPLY_TOTAL);
      var replacement=new PlayerAttributeProjection.Modifier(old.id(),4,old.operation());var current=List.of(old,retained);var before=List.copyOf(current);
      var result=PlayerAttributeProjection.replace(10,current,List.of(old),List.of(replacement));
      h.assertTrue(result.current()==18&&result.projected()==21&&current.equals(before),"Replacement double-counted shared item UUID, dropped retained effects or changed input");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateRetainedAndMismatchedOutgoingUuidsRejectProjectedTotals(GameTestHelper h){
      var m=modifier(2,AttributeModifier.Operation.ADDITION);var changed=new PlayerAttributeProjection.Modifier(m.id(),3,m.operation());
      rejects(h,()->PlayerAttributeProjection.evaluate(10,List.of(m,changed)));
      rejects(h,()->PlayerAttributeProjection.replace(10,List.of(m),List.of(),List.of(changed)));
      rejects(h,()->PlayerAttributeProjection.replace(10,List.of(m),List.of(changed),List.of()));
      rejects(h,()->PlayerAttributeProjection.replace(10,List.of(),List.of(m),List.of()));h.succeed();
   }
   @GameTest(template="empty") public static void invalidNumbersOverflowAndModifierBoundsCannotReachProjection(GameTestHelper h){
      rejects(h,()->modifier(Double.NaN,AttributeModifier.Operation.ADDITION));
      rejects(h,()->PlayerAttributeProjection.evaluate(Double.POSITIVE_INFINITY,List.of()));
      rejects(h,()->PlayerAttributeProjection.evaluate(Double.MAX_VALUE,List.of(modifier(2,AttributeModifier.Operation.MULTIPLY_TOTAL))));
      var many=new ArrayList<PlayerAttributeProjection.Modifier>();for(int i=0;i<=PlayerAttributeProjection.MAX_MODIFIERS;i++)many.add(modifier(1,AttributeModifier.Operation.ADDITION));
      rejects(h,()->PlayerAttributeProjection.evaluate(0,many));h.succeed();
   }
   @GameTest(template="empty") public static void ownedHelmetProjectionUsesCurrentPlayerStateWithoutEquippingOrChangingGear(GameTestHelper h){
      var player=h.makeMockPlayer();var iron=new ItemStack(Items.IRON_HELMET);var diamond=new ItemStack(Items.DIAMOND_HELMET);player.setItemSlot(EquipmentSlot.HEAD,iron);
      iron.getAttributeModifiers(EquipmentSlot.HEAD).forEach((attribute,modifier)->{var instance=player.getAttribute(attribute);if(instance.getModifier(modifier.getId())==null)instance.addTransientModifier(modifier);});
      var before=iron.save(new CompoundTag());var candidate=diamond.save(new CompoundTag());double armor=player.getAttributeValue(Attributes.ARMOR);
      var lines=PlayerAttributeProjection.inspect(player,diamond,iron,EquipmentSlot.HEAD);
      h.assertTrue(lines.stream().anyMatch(line->line.startsWith("minecraft:generic.armor | current 2.0000 | projected 3.0000 | delta 1.0000")),"Native helmet replacement projection missing: "+lines);
      h.assertTrue(player.getAttributeValue(Attributes.ARMOR)==armor&&before.equals(iron.save(new CompoundTag()))&&candidate.equals(diamond.save(new CompoundTag()))&&player.getItemBySlot(EquipmentSlot.HEAD)==iron,"Projection changed live equipment, candidate tags or player attributes");h.succeed();
   }
   @GameTest(template="empty") public static void projectedPlayerAttributesRespectNativeClampWithoutApplyingModifier(GameTestHelper h){
      var player=h.makeMockPlayer();var candidate=new ItemStack(Items.STICK);double ceiling=Attributes.ARMOR.sanitizeValue(Double.MAX_VALUE);double amount=ceiling+100;candidate.addAttributeModifier(Attributes.ARMOR,new AttributeModifier(UUID.randomUUID(),"Clamp fixture",amount,AttributeModifier.Operation.ADDITION),EquipmentSlot.HEAD);
      var before=candidate.save(new CompoundTag());var lines=PlayerAttributeProjection.inspect(player,candidate,ItemStack.EMPTY,EquipmentSlot.HEAD);
      h.assertTrue(lines.stream().anyMatch(line->line.startsWith(String.format(Locale.ROOT,"minecraft:generic.armor | current 0.0000 | projected %.4f | delta %.4f",ceiling,ceiling)))&&player.getAttributeValue(Attributes.ARMOR)==0&&before.equals(candidate.save(new CompoundTag())),"Native armor clamp was skipped or preview mutated player");h.succeed();
   }
   @GameTest(template="empty") public static void crossSlotUuidConflictsWithholdPlayerTotals(GameTestHelper h){
      var player=h.makeMockPlayer();UUID shared=UUID.randomUUID();var head=new ItemStack(Items.STICK);var chest=new ItemStack(Items.STICK);var candidate=new ItemStack(Items.DIAMOND_HELMET);
      var old=new AttributeModifier(shared,"Head fixture",2,AttributeModifier.Operation.ADDITION);head.addAttributeModifier(Attributes.ARMOR,old,EquipmentSlot.HEAD);
      chest.addAttributeModifier(Attributes.ARMOR,new AttributeModifier(shared,"Conflicting fixture",7,AttributeModifier.Operation.ADDITION),EquipmentSlot.CHEST);
      player.setItemSlot(EquipmentSlot.HEAD,head);player.setItemSlot(EquipmentSlot.CHEST,chest);if(player.getAttribute(Attributes.ARMOR).getModifier(shared)==null)player.getAttribute(Attributes.ARMOR).addTransientModifier(old);
      var lines=PlayerAttributeProjection.inspect(player,candidate,head,EquipmentSlot.HEAD);
      h.assertTrue(lines.stream().anyMatch(line->line.startsWith("minecraft:generic.armor | UNAVAILABLE"))&&lines.stream().noneMatch(line->line.startsWith("minecraft:generic.armor | current")),"Cross-slot UUID ambiguity produced a numeric total");h.succeed();
   }
   @GameTest(template="empty") public static void staleEquippedSelectionCannotProjectPlayerTotals(GameTestHelper h){
      var player=h.makeMockPlayer();player.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));
      var lines=PlayerAttributeProjection.inspect(player,new ItemStack(Items.NETHERITE_HELMET),new ItemStack(Items.DIAMOND_HELMET),EquipmentSlot.HEAD);
      h.assertTrue(lines.stream().anyMatch(line->line.startsWith("UNAVAILABLE:"))&&lines.stream().noneMatch(line->line.contains(" | projected ")),"Stale selected equipment was projected as current player state");h.succeed();
   }
}
