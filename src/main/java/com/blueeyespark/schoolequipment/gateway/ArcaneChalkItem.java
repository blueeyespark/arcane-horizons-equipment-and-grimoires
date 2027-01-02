package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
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
 * One tool interface with three progression tiers and discovered school identities.
 * All gameplay changes are authoritative on the server; the client only predicts success.
 */
public final class ArcaneChalkItem extends Item {
    private static final String SCHOOL_KEY = "ArcaneChalkSchool";
    private static final String SCHOOL_ID_KEY = "ArcaneChalkSchoolId";
    private static final String MODE_KEY = "ArcaneChalkMode";
    private static final String MODE_SCHEMA_KEY = "ArcaneChalkModeSchema";
    private final int tier;

    public ArcaneChalkItem(int tier) {
        super(new Item.Properties().durability(switch (tier) {
            case 1 -> 512;
            case 2 -> 2048;
            default -> 128;
        }));
        this.tier = tier;
    }

    public static int selectedSchool(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.floorMod(tag.getInt(SCHOOL_KEY), SchoolFeatureRegistry.legacyCount());
    }

    /** V1 items without namespaced NBT retain their original nine-school choice. */
    public static ResourceLocation selectedSchoolId(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(SCHOOL_ID_KEY, 8)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(SCHOOL_ID_KEY));
            if (id != null) return id;
        }
        return SchoolFeatureRegistry.legacySchool(selectedSchool(stack));
    }

    public static int selectedMode(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return 0;
        int stored = tag.getInt(MODE_KEY);
        // V1 item NBT used mode 2 for ERASE. Preserve existing tool behavior
        // until that player explicitly cycles to the new five-mode schema.
        if (tag.getInt(MODE_SCHEMA_KEY) < 2 && stored == 2) return 4;
        return Math.floorMod(stored, 5);
    }

    /** Right-click air cycles schools; sneak + right-click air cycles glyph/line/eraser. */
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            if (player.isShiftKeyDown()) {
                int mode = (selectedMode(stack) + 1) % 5;
                tag.putInt(MODE_KEY, mode);
                tag.putInt(MODE_SCHEMA_KEY, 2);
                player.displayClientMessage(Component.literal("Arcane Chalk: "
                        + (switch (mode) { case 0 -> "school glyph"; case 1 -> "connecting line"; case 2 -> "quarter arc"; case 3 -> "small circle"; default -> "erase"; })), true);
            } else {
                var schools = SchoolFeatureRegistry.discovered();
                if (!schools.isEmpty()) {
                    ResourceLocation current = selectedSchoolId(stack);
                    int index = -1;
                    for (int i = 0; i < schools.size(); i++)
                        if (schools.get(i).id().equals(current)) { index = i; break; }
                    ResourceLocation chosen = schools.get((index + 1) % schools.size()).id();
                    tag.putString(SCHOOL_ID_KEY, chosen.toString());
                    SchoolFeatureRegistry.legacyIndex(chosen).ifPresent(v -> tag.putInt(SCHOOL_KEY, v));
                    boolean legacy = SchoolFeatureRegistry.legacyIndex(chosen).isPresent();
                    player.displayClientMessage(Component.literal("Arcane Chalk: " + chosen
                        + (legacy ? "" : " [experimental addon inscription]")), true);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /**
     * A line touching an authored ritual center should follow that ring's
     * cardinal axis, even when the player is facing sideways. This reduces
     * accidental east/west-vs-north/south mistakes without placing free marks.
     */
    static Direction snapConnectorFacing(Level level, BlockPos target, Direction playerFacing) {
        for (Direction adjacent : new Direction[]{
                Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            BlockPos neighbor = target.relative(adjacent);
            if (!level.hasChunkAt(neighbor)) continue;
            if (ChalkRitualPattern.Pattern.forCenter(level.getBlockState(neighbor)) != null)
                return adjacent.getAxis() == Direction.Axis.X
                        ? Direction.EAST : Direction.NORTH;
        }
        return playerFacing;
    }

    /** Only registered native glyph slots have matching line/arc/circle art. */
    static boolean supportsGeometricStroke(ResourceLocation schoolId) {
        return SchoolFeatureRegistry.legacyIndex(schoolId).isPresent();
    }

    /** Learn a style from existing chalk rather than cycling dozens of
     * magic schools. No marks, materials or item durability are changed.
     * Do not invent a provider when a modded addon glyph is unloaded.
     */
    static boolean copyExistingStyle(ItemStack held, BlockState existing,
                                     ResourceLocation addonSchool) {
        if (existing.is(GatewayRunestones.CHALK_MARK.get())) {
            var school = SchoolFeatureRegistry.legacySchool(
                    existing.getValue(ChalkMarkBlock.SCHOOL));
            CompoundTag tag = held.getOrCreateTag();
            tag.putString(SCHOOL_ID_KEY, school.toString());
            tag.putInt(SCHOOL_KEY, existing.getValue(ChalkMarkBlock.SCHOOL));
            tag.putInt(MODE_SCHEMA_KEY, 2);
            tag.putInt(MODE_KEY, switch (existing.getValue(ChalkMarkBlock.STROKE)) {
                case GLYPH -> 0; case LINE -> 1; case ARC -> 2; case CIRCLE -> 3;
            });
            return true;
        }
        if (addonSchool != null && SchoolFeatureRegistry.find(addonSchool).isPresent()) {
            CompoundTag tag = held.getOrCreateTag();
            tag.putString(SCHOOL_ID_KEY, addonSchool.toString());
            tag.putInt(MODE_SCHEMA_KEY, 2);
            tag.putInt(MODE_KEY, 0);
            return true;
        }
        return false;
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        ItemStack stack = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        // A paper-thin mark is often hit on an edge when viewed from an
        // ordinary standing angle. Accept that hit, not an arbitrary wall.
        boolean existingMark = level.getBlockState(clicked).is(GatewayRunestones.CHALK_MARK.get())
                || level.getBlockState(clicked).is(GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get());
        if (!existingMark && context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        // Inspection shortcut: sneak + click existing chalk to examine a ritual
        // without replacing or erasing a marking, and without consuming durability.
        if (player.isShiftKeyDown() &&
                level.getBlockState(clicked).is(GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get())) {
            if (!level.isClientSide && level.getBlockEntity(clicked) instanceof SchoolChalkInscriptionBlockEntity mark) {
                boolean copied = copyExistingStyle(stack, level.getBlockState(clicked), mark.schoolId());
                player.displayClientMessage(Component.literal(copied
                    ? "Arcane Chalk sampled addon school " + mark.schoolId()
                      + " (glyph mode; experimental addon visuals)."
                    : "Addon school unavailable; the existing inscription is preserved."), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isShiftKeyDown() && level.getBlockState(clicked).is(GatewayRunestones.CHALK_MARK.get())) {
            if (!level.isClientSide && level instanceof net.minecraft.server.level.ServerLevel server) {
                ChalkRitualPattern.Pattern pattern =
                    ChalkRitualPattern.Pattern.forCenter(level.getBlockState(clicked));
                if (pattern == null) {
                    if (copyExistingStyle(stack, level.getBlockState(clicked), null))
                        player.displayClientMessage(Component.literal(
                            "Arcane Chalk copied this mark's school and stroke. No durability spent."), true);
                } else {
                    ChalkRitualPattern.Inspection inspection =
                        ChalkRitualPattern.inspect(server, clicked, pattern);
                    player.displayClientMessage(Component.literal(
                        pattern.displayName() + " integrity " + inspection.correct() + "/"
                            + inspection.required() + (inspection.complete() ? " — complete"
                            : ". Missing: " + String.join("; ", inspection.missing()))), false);
                    player.displayClientMessage(Component.literal(
                        ChalkRitualPattern.guide(pattern)), false);
                    if (player instanceof net.minecraft.server.level.ServerPlayer caster)
                        ChalkRitualProjection.toggle(caster, clicked, pattern);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        boolean clickedMark = level.getBlockState(clicked).is(GatewayRunestones.CHALK_MARK.get())
                || level.getBlockState(clicked).is(GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get());
        BlockPos target = clickedMark ? clicked : clicked.above();
        BlockState prior = level.getBlockState(target);
        boolean drawn = prior.is(GatewayRunestones.CHALK_MARK.get())
                || prior.is(GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get());
        int mode = selectedMode(stack);
        if (mode == 4 && !drawn) return InteractionResult.FAIL;
        if (mode != 4 && !drawn && !prior.canBeReplaced()) return InteractionResult.FAIL;
        if (!player.mayInteract(level, target) || !player.mayUseItemAt(target, Direction.UP, stack))
            return InteractionResult.FAIL;
        if (mode != 4 && !GatewayRunestones.CHALK_MARK.get().defaultBlockState().canSurvive(level, target))
            return InteractionResult.FAIL;
        // Existing addon marks survive missing providers, but new inscriptions
        // may only be placed when the provider actually registered this ID.
        // Addon schools can currently draw persistent ID-aware glyphs, but
        // LINE/ARC/CIRCLE require a legacy 0..8 floor-block color slot.
        // Never silently paint FIRE (index zero) when an addon school is
        // selected: that looks valid while actually corrupting ritual art.
        if (mode >= 1 && mode <= 3
                && !supportsGeometricStroke(selectedSchoolId(stack))) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal(
                    "This addon school's line/arc/circle artwork is not implemented yet. "
                    + "Use GLYPH mode, or choose one of the nine native schools."), true);
            return InteractionResult.FAIL;
        }
        if (mode == 0 && SchoolFeatureRegistry.find(selectedSchoolId(stack)).isEmpty()) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal(
                    "That school is not currently registered; choose another chalk school."), true);
            return InteractionResult.FAIL;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (mode == 4) {
            if (!level.removeBlock(target, false)) return InteractionResult.FAIL;
        } else {
            ResourceLocation selected = selectedSchoolId(stack);
            var legacyIndex = SchoolFeatureRegistry.legacyIndex(selected);
            if (mode == 0 && legacyIndex.isEmpty()) {
                // An identical addon glyph is a no-op, just like a native
                // mark. Recoloring the same block updates its retained identity.
                if (level.getBlockEntity(target) instanceof SchoolChalkInscriptionBlockEntity existing
                        && selected.equals(existing.schoolId())) return InteractionResult.CONSUME;
                if (!prior.is(GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get())
                        && !level.setBlock(target, GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get().defaultBlockState(), 3))
                    return InteractionResult.FAIL;
                if (level.getBlockEntity(target) instanceof SchoolChalkInscriptionBlockEntity mark)
                    mark.setSchoolId(selected);
                else return InteractionResult.FAIL;
            } else {
                BlockState mark = GatewayRunestones.CHALK_MARK.get().defaultBlockState()
                        .setValue(ChalkMarkBlock.SCHOOL, legacyIndex.orElse(0))
                        .setValue(ChalkMarkBlock.STROKE,
                                switch (mode) {
                                    case 0 -> ChalkStroke.GLYPH;
                                    case 2 -> ChalkStroke.ARC;
                                    case 3 -> ChalkStroke.CIRCLE;
                                    default -> ChalkStroke.LINE;
                                })
                        .setValue(HorizontalDirectionalBlock.FACING,
                                mode == 1
                                    ? snapConnectorFacing(level, target, player.getDirection())
                                    : player.getDirection());
                // Clicking an identical existing drawing must not damage
                // the held chalk, play a writing sound, or send effects.
                if (prior.equals(mark)) return InteractionResult.CONSUME;
                if (!level.setBlock(target, mark, 3)) return InteractionResult.FAIL;
            }
        }
        // Lightweight, server-synchronized writing feedback. Erasure gets a
        // small neutral puff, while each school writes its own magical ink.
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            var ink = mode == 4 ? ParticleTypes.POOF
                    : GatewayManaRitual.particleForSchool(selectedSchoolId(stack));
            server.sendParticles(ink, target.getX() + .5, target.getY() + .14,
                target.getZ() + .5, 5, .22, .015, .22, .005);
        }
        level.playSound(null, target, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.45f,
                1.0f + (float) tier * 0.12f);
        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
        }
        return InteractionResult.CONSUME;
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        var equippedSchool = selectedSchoolId(stack);
        String schoolLabel = equippedSchool.getPath().replace('_', ' ');
        if (!equippedSchool.getNamespace().equals("irons_spellbooks"))
            schoolLabel += " [" + equippedSchool.getNamespace() + "]";
        tooltip.add(Component.literal("Inscribed school: " + schoolLabel)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Mode: " + switch (selectedMode(stack)) {
            case 1 -> "Connection"; case 2 -> "Arc"; case 3 -> "Circle"; case 4 -> "Eraser"; default -> "Glyph";
        }).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("Right-click air: school | Sneak + right-click air: mode")
                .withStyle(ChatFormatting.GRAY));
        long unimplemented = SchoolFeatureRegistry.discovered().stream()
                .filter(school -> !school.hasChalkGlyph()).count();
        if (unimplemented > 0) {
            tooltip.add(Component.literal(unimplemented + " discovered addon school(s) await chalk artwork and gameplay support")
                    .withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.literal("Addon glyphs preserve school IDs; unique art/rituals are pending")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Sneak-click ritual center: show 30s formation guide")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Sneak-click other chalk: copy its school and stroke")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Use the Ritual Brush to erase one mark safely")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
