package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.ChatFormatting;
import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

/**
 * One tool interface with three progression tiers and nine school identities.
 * All gameplay changes are authoritative on the server; the client only predicts success.
 */
public final class ArcaneChalkItem extends Item {
    private static final String SCHOOL_KEY = "ArcaneChalkSchool";
    private static final String MODE_KEY = "ArcaneChalkMode";
    private final int tier;

    public ArcaneChalkItem(int tier) {
        super(new Item.Properties().durability(switch (tier) {
            case 1 -> 512;
            case 2 -> 2048;
            default -> 128;
        }).stacksTo(1));
        this.tier = tier;
    }

    public static int selectedSchool(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.floorMod(tag.getInt(SCHOOL_KEY), SchoolFeatureRegistry.legacyCount());
    }

    public static int selectedMode(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.floorMod(tag.getInt(MODE_KEY), 3);
    }

    /** Right-click air cycles schools; sneak + right-click air cycles glyph/line/eraser. */
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            if (player.isShiftKeyDown()) {
                int mode = (selectedMode(stack) + 1) % 3;
                tag.putInt(MODE_KEY, mode);
                player.displayClientMessage(Component.literal("Arcane Chalk: "
                        + (mode == 0 ? "school glyph" : mode == 1 ? "connecting line" : "erase")), true);
            } else {
                int school = (selectedSchool(stack) + 1) % SchoolFeatureRegistry.legacyCount();
                tag.putInt(SCHOOL_KEY, school);
                player.displayClientMessage(Component.literal("Arcane Chalk: " + SchoolFeatureRegistry.legacyPath(school)), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null || context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        ItemStack stack = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        // Inspection shortcut: sneak + click existing chalk to examine a ritual
        // without replacing or erasing a marking, and without consuming durability.
        if (player.isShiftKeyDown() && level.getBlockState(clicked).is(GatewayRunestones.CHALK_MARK.get())) {
            if (!level.isClientSide && level instanceof net.minecraft.server.level.ServerLevel server) {
                ChalkRitualPattern.Pattern pattern =
                    ChalkRitualPattern.Pattern.forCenter(level.getBlockState(clicked));
                if (pattern == null) {
                    player.displayClientMessage(Component.literal(
                        "Inspect a center Evocation or Nature glyph to see ritual requirements."), true);
                } else {
                    ChalkRitualPattern.Inspection inspection =
                        ChalkRitualPattern.inspect(server, clicked, pattern);
                    player.displayClientMessage(Component.literal(
                        pattern.displayName() + " integrity " + inspection.correct() + "/"
                            + inspection.required() + (inspection.complete() ? " — complete"
                            : ". Missing: " + String.join("; ", inspection.missing()))), false);
                    for (BlockPos p : inspection.missingPositions()) {
                        server.sendParticles(ParticleTypes.END_ROD,
                            p.getX() + 0.5, p.getY() + 0.16, p.getZ() + 0.5,
                            6, 0.14, 0.05, 0.14, 0.012);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        BlockPos target = level.getBlockState(clicked).is(GatewayRunestones.CHALK_MARK.get())
                ? clicked : clicked.above();
        BlockState prior = level.getBlockState(target);
        boolean drawn = prior.is(GatewayRunestones.CHALK_MARK.get());
        int mode = selectedMode(stack);
        if (mode == 2 && !drawn) return InteractionResult.FAIL;
        if (mode != 2 && !drawn && !prior.canBeReplaced()) return InteractionResult.FAIL;
        if (!player.mayInteract(level, target) || !player.mayUseItemAt(target, Direction.UP, stack))
            return InteractionResult.FAIL;
        if (mode != 2 && !GatewayRunestones.CHALK_MARK.get().defaultBlockState().canSurvive(level, target))
            return InteractionResult.FAIL;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (mode == 2) {
            level.removeBlock(target, false);
        } else {
            BlockState mark = GatewayRunestones.CHALK_MARK.get().defaultBlockState()
                    .setValue(ChalkMarkBlock.SCHOOL, selectedSchool(stack))
                    .setValue(ChalkMarkBlock.STROKE, mode == 0 ? ChalkStroke.GLYPH : ChalkStroke.LINE)
                    .setValue(HorizontalDirectionalBlock.FACING, player.getDirection());
            level.setBlock(target, mark, 3);
        }
        level.playSound(null, target, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.45f,
                1.0f + (float) tier * 0.12f);
        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
        }
        return InteractionResult.CONSUME;
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("School: " + SchoolFeatureRegistry.legacyPath(selectedSchool(stack)))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Mode: " + switch (selectedMode(stack)) {
            case 1 -> "Connection"; case 2 -> "Eraser"; default -> "Glyph";
        }).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("Right-click air: school | Sneak + right-click air: mode")
                .withStyle(ChatFormatting.GRAY));
        long unimplemented = SchoolFeatureRegistry.discovered().stream()
                .filter(school -> !school.hasChalkGlyph()).count();
        if (unimplemented > 0) {
            tooltip.add(Component.literal(unimplemented + " discovered addon school(s) await chalk artwork and gameplay support")
                    .withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.literal("Sneak + click central chalk: preview missing symbols")
                .withStyle(ChatFormatting.GRAY));
    }
}
