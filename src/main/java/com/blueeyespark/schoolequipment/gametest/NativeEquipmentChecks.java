package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.armor.ExtendedArmorMaterials;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import top.theillusivec4.curios.api.SlotContext;

/** Real native inheritance, initialization and equipment behavior on both API families. */
public final class NativeEquipmentChecks {
    private NativeEquipmentChecks() {}
    public static void bookKeepsSlotsAndProperties(GameTestHelper h) {
        var book = (NativeSpellBook) net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(NativeEquipmentFixtures.BOOK);
        var stack = new ItemStack(book);
        h.assertTrue(book instanceof io.redspace.ironsspellbooks.item.SpellBook
            && book.getMaxSpellSlots() == 12 && book.getMaxStackSize(stack) == 1
            && book.isFireResistant() && stack.getRarity() == Rarity.EPIC, "Native book identity, slots or properties changed");
        book.initializeSpellContainer(stack);
        h.assertTrue(ISpellContainer.isSpellContainer(stack) && ISpellContainer.get(stack).getMaxSpellCount() == 12,
            "Native spellbook initialization lost configured capacity");
        h.succeed();
    }
    public static void bonusesStayInNativeSpellbookSlot(GameTestHelper h) {
        var book = (NativeSpellBook) net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(NativeEquipmentFixtures.BOOK);
        var stack = new ItemStack(book); var player = h.makeMockPlayer(); var uuid = UUID.randomUUID();
        var slot = new SlotContext(io.redspace.ironsspellbooks.compat.Curios.SPELLBOOK_SLOT, player, 0, false, true);
        var attributes = book.getAttributeModifiers(slot, uuid, stack);
        h.assertTrue(attributes.get(Attributes.LUCK).stream().anyMatch(m -> m.getAmount() == 2 && m.getOperation() == AttributeModifier.Operation.ADDITION)
            && attributes.get(Attributes.ARMOR).stream().anyMatch(m -> m.getAmount() == .125 && m.getOperation() == AttributeModifier.Operation.MULTIPLY_BASE),
            "Native book bonus amounts or operations changed");
        var wrong = book.getAttributeModifiers(new SlotContext("ring", player, 0, false, true), uuid, stack);
        h.assertTrue(wrong.get(Attributes.LUCK).isEmpty() && wrong.get(Attributes.ARMOR).isEmpty(), "Book bonuses leaked into another Curios slot");
        var again = book.getAttributeModifiers(slot, uuid, stack);
        h.assertTrue(attributes.equals(again), "Repeated native bonus inspection changed modifier identities");
        h.succeed();
    }
    public static void armorKeepsNativeMaterialAndContainer(GameTestHelper h) {
        var armor = (NativeImbuableArmorItem) net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(NativeEquipmentFixtures.ARMOR);
        var stack = new ItemStack(armor);
        h.assertTrue(armor instanceof io.redspace.ironsspellbooks.item.armor.ImbuableChestplateArmorItem
            && armor.getMaterial() == ExtendedArmorMaterials.SHADOWWALKER && armor.isFireResistant()
            && !armor.getDefaultAttributeModifiers(EquipmentSlot.CHEST).get(Attributes.ARMOR).isEmpty(), "Native armor identity, material or armor attributes changed");
        armor.initializeSpellContainer(stack);
        h.assertTrue(ISpellContainer.isSpellContainer(stack) && ISpellContainer.get(stack).getMaxSpellCount() == 1,
            "Native imbuable chestplate initialization changed");
        h.succeed();
    }
}
