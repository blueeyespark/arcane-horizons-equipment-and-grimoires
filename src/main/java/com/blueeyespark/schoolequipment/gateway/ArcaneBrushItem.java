package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import java.util.List;

/**
 * Arcane Horizons ritual brush. Dedicated, simple cleanup instead of
 * switching through five chalk drawing modes. Inspired by the usability
 * of dedicated erasers; does not depend on or modify Occultism.
 */
public final class ArcaneBrushItem extends Item {
    public ArcaneBrushItem() {
        super(new Item.Properties().durability(256));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || context.getClickedFace() != Direction.UP)
            return InteractionResult.PASS;
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        boolean chalk = state.is(GatewayRunestones.CHALK_MARK.get())
                || state.is(GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get());
        if (!chalk) return InteractionResult.PASS;
        ItemStack brush = context.getItemInHand();
        if (!player.mayInteract(level, pos) || !player.mayUseItemAt(pos,
                Direction.UP, brush)) return InteractionResult.FAIL;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        // Never erases an underlying vanilla/player floor, bookshelves,
        // blocks from other mods, or drops a reusable free chalk mark.
        // Failed erasure must never charge brush durability or play success FX.
        if (!level.removeBlock(pos, false)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.POOF,
                    pos.getX() + .5, pos.getY() + .14, pos.getZ() + .5,
                    6, .17, .03, .17, .015);
        level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS,
                .6f, 1.1f);
        if (!player.getAbilities().instabuild)
            brush.hurtAndBreak(1, player,
                    caster -> caster.broadcastBreakEvent(context.getHand()));
        return InteractionResult.CONSUME;
    }

    @Override public void appendHoverText(ItemStack stack,
            net.minecraft.world.level.Level level, List<Component> text,
            TooltipFlag flag) {
        text.add(Component.literal("Right-click chalk to carefully erase one mark.")
                .withStyle(ChatFormatting.GRAY));
        text.add(Component.literal("Leaves the supporting floor unchanged.")
                .withStyle(ChatFormatting.AQUA));
    }
}
