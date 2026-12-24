package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;

/**
 * Nine distinct, genuinely interactive vanilla focus puzzles integrated into
 * the existing nine-school sanctuary forecourts. The school spell is recognized
 * via Iron's actual successful cast event, not client text or an addon patch.
 *
 * Every focus is located TWO blocks east of its original rune pedestal, inside
 * the existing nine-by-nine preflighted structure. No extra chunks/world files.
 * Only our own dimension worldgen is changed; third-party items, blocks and
 * configs are not rewritten.
 */
public final class SanctuarySchoolFocus {
    private SanctuarySchoolFocus() {}

    public static BlockPos position(BlockPos rune) {
        return rune.offset(2, -1, 0);
    }

    /** Built only while a NEW custom sanctuary feature is first generated. */
    public static BlockState initial(String school) {
        return switch (school) {
            case "fire" -> Blocks.CAMPFIRE.defaultBlockState()
                .setValue(BlockStateProperties.LIT, false);
            case "ice" -> Blocks.CAULDRON.defaultBlockState();
            case "lightning" -> Blocks.LEVER.defaultBlockState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.POWERED, false);
            case "holy" -> Blocks.CANDLE.defaultBlockState()
                .setValue(BlockStateProperties.LIT, false);
            case "blood" -> Blocks.REDSTONE_WIRE.defaultBlockState();
            case "evocation" -> Blocks.CHISELED_BOOKSHELF.defaultBlockState();
            case "ender" -> Blocks.TARGET.defaultBlockState();
            case "nature" -> Blocks.COMPOSTER.defaultBlockState();
            case "eldritch" -> Blocks.SCULK_SENSOR.defaultBlockState();
            default -> Blocks.AIR.defaultBlockState();
        };
    }

    /**
     * The focus must be ACTIVATED by real gameplay (never by handing the
     * player a free spell). Creative players have the same world puzzle.
     * Changes are vanilla world state; no potion effect/spell is fabricated.
     */
    public static boolean activated(ServerLevel realm, BlockPos rune, String school) {
        BlockPos focus = position(rune);
        if (!realm.hasChunkAt(focus)) return false;
        BlockState state = realm.getBlockState(focus);
        return switch (school) {
            case "fire" -> state.is(Blocks.CAMPFIRE)
                && state.hasProperty(BlockStateProperties.LIT)
                && state.getValue(BlockStateProperties.LIT);
            case "ice" -> state.is(Blocks.POWDER_SNOW_CAULDRON);
            case "lightning" -> state.is(Blocks.LEVER)
                && state.getValue(BlockStateProperties.POWERED);
            case "holy" -> state.is(Blocks.CANDLE)
                && state.getValue(BlockStateProperties.LIT);
            case "blood" -> state.is(Blocks.REDSTONE_WIRE)
                && state.getValue(BlockStateProperties.POWER) > 0;
            case "evocation" -> hasBook(realm, focus, state);
            case "ender" -> state.is(Blocks.TARGET)
                && state.getValue(BlockStateProperties.POWER) > 0;
            case "nature" -> state.is(Blocks.COMPOSTER)
                && state.getValue(ComposterBlock.LEVEL) >= 8;
            case "eldritch" -> state.is(Blocks.SCULK_SENSOR)
                && state.getValue(BlockStateProperties.SCULK_SENSOR_PHASE) == SculkSensorPhase.ACTIVE;
            default -> false;
        };
    }

    private static boolean hasBook(ServerLevel realm, BlockPos focus, BlockState state) {
        if (!state.is(Blocks.CHISELED_BOOKSHELF)
            || !(realm.getBlockEntity(focus) instanceof
                net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity shelf))
            return false;
        for (int slot = 0; slot < shelf.getContainerSize(); slot++)
            if (!shelf.getItem(slot).isEmpty()) return true;
        return false;
    }

    /** Clear school-specific player instruction; author pages also explain it. */
    public static String instruction(String school) {
        return switch (school) {
            case "fire" -> "Kindle the unlit campfire beside the Fire rune.";
            case "ice" -> "Fill the Ice rune's cauldron with powdered snow.";
            case "lightning" -> "Switch on the Lightning rune's conductor lever.";
            case "holy" -> "Light the Holy rune's candle.";
            case "blood" -> "Supply redstone power to the Blood rune's redstone wire.";
            case "evocation" -> "Place a book into the Evocation rune's chiseled bookshelf.";
            case "ender" -> "Hit the Ender rune's target with a projectile, then cast while it is powered.";
            case "nature" -> "Compost material until the Nature rune's composter is full.";
            case "eldritch" -> "Awaken the forbidden rune's sculk sensor with a vibration, then cast while it listens.";
            default -> "This school has no authored trial focus.";
        };
    }
}
