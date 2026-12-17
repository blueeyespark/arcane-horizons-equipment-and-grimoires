package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Optional, genuinely explorable underground school archive adjoining each
 * newly generated 9x9 sanctuary. The surface shrine and its real charged rune
 * are constructed regardless of whether the natural terrain safely permits
 * this additional buried chamber.
 *
 * All underground edits stay within the SAME 9x9 feature footprint; no
 * adjacent chunks are loaded, no third-party blocks/loot/NBT are changed.
 */
public final class SanctuaryTrialVault {
    private static final int R = 4;
    private SanctuaryTrialVault() {}

    /** This optional archive must never expand beyond its 9x9 outdoor shrine. */
    static int canGenerateSourceFootprint() { return R; }

    /**
     * Never excavate structures, ores or unknown addon terrain.
     * A skipped optional vault must leave the surface sanctuary intact.
     */
    private static boolean safeNaturalTerrain(BlockState state) {
        return state.isAir()
            || state.is(BlockTags.BASE_STONE_OVERWORLD)
            || state.is(BlockTags.DIRT)
            || state.is(Blocks.GRAVEL)
            || state.is(Blocks.CLAY)
            || state.is(Blocks.TUFF)
            || state.is(Blocks.CALCITE)
            || state.is(Blocks.DRIPSTONE_BLOCK);
    }

    public static boolean canGenerate(WorldGenLevel world, BlockPos origin) {
        if (origin.getY() - 10 < world.getMinBuildHeight()) return false;
        // A fluid reservoir, existing tile entity, or non-natural protected
        // content causes a clean skip, rather than a half-carved dungeon.
        for (int x=-R; x<=R; x++) for(int z=-R; z<=R; z++)
            for (int y=-10; y<=-2; y++) {
                BlockPos p=origin.offset(x,y,z);
                BlockState state=world.getBlockState(p);
                if (!state.getFluidState().isEmpty()
                        || world.getBlockEntity(p) != null
                        || !safeNaturalTerrain(state)) return false;
            }
        return true;
    }

    private static BlockState walls(String school) {
        return switch (school) {
            case "fire" -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            case "ice" -> Blocks.BLUE_ICE.defaultBlockState();
            case "lightning" -> Blocks.CUT_COPPER.defaultBlockState();
            case "holy" -> Blocks.QUARTZ_BRICKS.defaultBlockState();
            case "blood" -> Blocks.RED_NETHER_BRICKS.defaultBlockState();
            case "evocation" -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            case "ender" -> Blocks.END_STONE_BRICKS.defaultBlockState();
            case "nature" -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case "eldritch" -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    private static BlockState ornament(String school) {
        return switch (school) {
            case "fire" -> Blocks.MAGMA_BLOCK.defaultBlockState();
            case "ice" -> Blocks.SEA_LANTERN.defaultBlockState();
            case "lightning" -> Blocks.OXIDIZED_COPPER.defaultBlockState();
            case "holy" -> Blocks.SEA_LANTERN.defaultBlockState();
            case "blood" -> Blocks.REDSTONE_BLOCK.defaultBlockState();
            case "evocation" -> Blocks.AMETHYST_BLOCK.defaultBlockState();
            case "ender" -> Blocks.PURPUR_BLOCK.defaultBlockState();
            case "nature" -> Blocks.GLOWSTONE.defaultBlockState();
            case "eldritch" -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
            default -> Blocks.GLOWSTONE.defaultBlockState();
        };
    }

    /** School-specific interior exhibit: nine genuinely different material
     * signatures in the underground archive, not nine copies of one room.
     * These are static ruins and never a substitute for registered spell casts.
     */
    static BlockState exhibitBase(String school) {
        return switch (school) {
            case "fire" -> Blocks.BASALT.defaultBlockState();
            case "ice" -> Blocks.PACKED_ICE.defaultBlockState();
            case "lightning" -> Blocks.CUT_COPPER.defaultBlockState();
            case "holy" -> Blocks.CALCITE.defaultBlockState();
            case "blood" -> Blocks.NETHER_WART_BLOCK.defaultBlockState();
            case "evocation" -> Blocks.BOOKSHELF.defaultBlockState();
            case "ender" -> Blocks.PURPUR_PILLAR.defaultBlockState();
            case "nature" -> Blocks.MOSS_BLOCK.defaultBlockState();
            case "eldritch" -> Blocks.SCULK.defaultBlockState();
            default -> Blocks.AIR.defaultBlockState();
        };
    }

    private static BlockState exhibitCrown(String school) {
        return switch (school) {
            case "fire" -> Blocks.SHROOMLIGHT.defaultBlockState();
            case "ice" -> Blocks.BLUE_ICE.defaultBlockState();
            case "lightning" -> Blocks.LIGHTNING_ROD.defaultBlockState();
            case "holy" -> Blocks.SEA_LANTERN.defaultBlockState();
            case "blood" -> Blocks.REDSTONE_BLOCK.defaultBlockState();
            case "evocation" -> Blocks.AMETHYST_BLOCK.defaultBlockState();
            case "ender" -> Blocks.END_ROD.defaultBlockState();
            case "nature" -> Blocks.FLOWERING_AZALEA.defaultBlockState();
            case "eldritch" -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
            default -> Blocks.AIR.defaultBlockState();
        };
    }

    private static ItemStack clue(String school) {
        return ForgottenAcademyJournals.sanctuaryVaultGuide(school);
    }

    private static ItemStack smallReward(String school) {
        return switch (school) {
            case "fire" -> new ItemStack(Items.BLAZE_POWDER, 2);
            case "ice" -> new ItemStack(Items.PACKED_ICE, 2);
            case "lightning" -> new ItemStack(Items.COPPER_INGOT, 3);
            case "holy" -> new ItemStack(Items.GLOWSTONE_DUST, 3);
            case "blood" -> new ItemStack(Items.REDSTONE, 4);
            case "evocation" -> new ItemStack(Items.LAPIS_LAZULI, 3);
            case "ender" -> new ItemStack(Items.ENDER_PEARL);
            case "nature" -> new ItemStack(Items.MOSS_BLOCK, 2);
            case "eldritch" -> new ItemStack(Items.ECHO_SHARD);
            default -> ItemStack.EMPTY;
        };
    }

    /** Small, vanilla-only supplies so the focus mechanic can actually be
     * attempted inside a remote Realm even when Overworld materials are rare.
     * Native Iron spell study and actual casting remain mandatory.
     */
    static ItemStack practiceTools(String school) {
        return switch (school) {
            case "fire", "holy" -> new ItemStack(Items.FLINT_AND_STEEL);
            case "ice" -> new ItemStack(Items.POWDER_SNOW_BUCKET);
            case "blood" -> new ItemStack(Items.REDSTONE_TORCH, 2);
            case "ender" -> new ItemStack(Items.SNOWBALL, 12);
            case "nature" -> new ItemStack(Items.WHEAT_SEEDS, 32);
            default -> ItemStack.EMPTY;
        };
    }

    public static boolean generate(WorldGenLevel world, BlockPos origin, String school) {
        if (!canGenerate(world, origin)
            || !java.util.Set.of("fire","ice","lightning","holy","blood",
                "evocation","ender","nature","eldritch").contains(school)) return false;

        BlockState brick=walls(school);
        BlockState accent=ornament(school);
        BlockState floor=Blocks.POLISHED_DEEPSLATE.defaultBlockState();

        // A real 9x9 enclosed room at y=-8..-4 under the open-air shrine.
        // Never surface-place spawners or copy addon treasure tables.
        for(int x=-R;x<=R;x++) for(int z=-R;z<=R;z++)
            for(int y=-9;y<=-3;y++) {
                boolean boundary=x==-R||x==R||z==-R||z==R||y==-9||y==-3;
                BlockState block=y==-9 ? floor
                    : boundary ? brick : Blocks.AIR.defaultBlockState();
                world.setBlock(origin.offset(x,y,z),block,2);
            }

        // A navigable eight-step descent on the eastern edge; the protected
        // altar at (0,0,0), focus at (2,0,0), and all surface obelisks survive.
        // One step every block north, from (3,0,4) to (3,-7,-3).
        for(int step=0;step<8;step++) {
            int z=4-step, y=-1-step;
            for(int rise=1;rise<=3;rise++)
                world.setBlock(origin.offset(3,y+rise,z),
                    Blocks.AIR.defaultBlockState(),2);
            world.setBlock(origin.offset(3,y,z),
                Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH),2);
        }

        // Different schools receive different interior layouts instead of
        // nine identical empty rooms. All keep the 2-wide central approach.
        int variant=switch(school) {
            case "fire","blood","eldritch" -> 0;
            case "ice","holy","nature" -> 1;
            default -> 2;
        };
        for (int z : new int[]{-2,2}) {
            if(variant==0) {
                world.setBlock(origin.offset(-3,-8,z),brick,2);
                world.setBlock(origin.offset(-3,-7,z),accent,2);
            } else if (variant==1) {
                world.setBlock(origin.offset(-3,-8,z),Blocks.BOOKSHELF.defaultBlockState(),2);
                world.setBlock(origin.offset(-3,-7,z),Blocks.BOOKSHELF.defaultBlockState(),2);
            } else {
                world.setBlock(origin.offset(-3,-8,z),Blocks.CHISELED_DEEPSLATE.defaultBlockState(),2);
                world.setBlock(origin.offset(-3,-7,z),accent,2);
            }
        }

        // The rear scholar's exhibit is kept against the western wall,
        // clear of the descent, chest and two-block central exit route.
        world.setBlock(origin.offset(-3,-8,0),exhibitBase(school),2);
        world.setBlock(origin.offset(-3,-7,0),exhibitCrown(school),2);

        // Lit niches mark the approach and ensure the underground archive
        // can be visited as an exploration lesson without mob-farm spawners.
        for(int z : new int[]{-2,2})
            world.setBlock(origin.offset(0,-6,z),Blocks.SEA_LANTERN.defaultBlockState(),2);

        // Chest contains real lore and modest vanilla supplies only. It is
        // independent of the one-time personal school attunement and cannot
        // alter a third-party spell, rarity or native research gate.
        BlockPos cache=origin.offset(-2,-8,-2);
        world.setBlock(cache,Blocks.CHEST.defaultBlockState(),2);
        if(world.getBlockEntity(cache) instanceof ChestBlockEntity chest) {
            chest.setItem(0,clue(school));
            chest.setItem(1,smallReward(school));
            chest.setItem(2,new ItemStack(Items.BOOK));
            ItemStack tools=practiceTools(school);
            if(!tools.isEmpty()) chest.setItem(3,tools);
            chest.setChanged();
        }
        return true;
    }
}
