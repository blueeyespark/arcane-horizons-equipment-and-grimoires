package com.blueeyespark.schoolequipment.gateway;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Shows the school that survives harvesting a bound addon runestone.
 * Unbound items display honest binding requirements, not fake compatibility.
 */
public final class AddonRunestoneItem extends BlockItem {
    public AddonRunestoneItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ResourceLocation boundSchool(ItemStack stack) {
        CompoundTag tag = stack.getTagElement("BlockEntityTag");
        return tag == null ? null : ResourceLocation.tryParse(tag.getString("SchoolId"));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        ResourceLocation school = boundSchool(stack);
        if (school == null) {
            tooltip.add(Component.literal("Blank: takes the face of the real rune on its pedestal")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Remove or replace the rune to clear or change the face")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.literal("Bound school: " + school)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.literal("School identity preserved even if its addon is absent")
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal("Does not replace the Nine-School Gateway altars")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
