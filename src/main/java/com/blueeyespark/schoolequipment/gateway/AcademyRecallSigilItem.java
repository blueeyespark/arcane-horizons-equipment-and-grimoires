package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A survival-usable emergency way home from remote Academy districts.
 * No hidden creative/administrator command is needed once crafted.
 * It recalls to the PUBLIC court, never changes a saved source portal link.
 */
public final class AcademyRecallSigilItem extends Item {
    public AcademyRecallSigilItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player,
                                                   InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer server))
            return InteractionResultHolder.sidedSuccess(stack,world.isClientSide);
        if (!world.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
            server.displayClientMessage(Component.literal(
                "The sigil responds only within the Forgotten Academy."),true);
            return InteractionResultHolder.fail(stack);
        }
        if (!GatewayDimensionTravel.recallToAcademy(server)) {
            server.displayClientMessage(Component.literal(
                "The Academy's central return court is unavailable. Use /arcane_horizons academy leave."),false);
            return InteractionResultHolder.fail(stack);
        }
        server.getCooldowns().addCooldown(this, 100);
        server.displayClientMessage(Component.literal(
            "The Academy recognizes your sigil and recalls you to its central court."),false);
        return InteractionResultHolder.success(stack);
    }
}
