package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.LinkedHashMap;

@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID)
public final class ConvergenceShrineCommands {
    private ConvergenceShrineCommands() {}
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        var ritual=Commands.literal("ritual").requires(source -> source.hasPermission(2));
        ritual.then(Commands.literal("spawn").then(Commands.argument("center",BlockPosArgument.blockPos())
            .then(Commands.literal("compact").executes(c -> spawn(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),false)))
            .then(Commands.literal("expanded").executes(c -> spawn(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),true)))));
        ritual.then(Commands.literal("validate").then(Commands.argument("center",BlockPosArgument.blockPos())
            .executes(c -> validate(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center")))));
        for(String action:new String[]{"prepare","reset"}) {
            boolean reset=action.equals("reset");
            ritual.then(Commands.literal(action).then(Commands.argument("center",BlockPosArgument.blockPos())
                .then(Commands.literal("compact").executes(c -> prepare(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),false,reset)))
                .then(Commands.literal("expanded").executes(c -> prepare(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),true,reset)))));
        }
        ritual.then(Commands.literal("preview").then(Commands.argument("center",BlockPosArgument.blockPos())
            .then(Commands.literal("compact").executes(c -> preview(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),false)))
            .then(Commands.literal("expanded").executes(c -> preview(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),true)))));
        event.getDispatcher().register(Commands.literal("ah").then(ritual));
    }
    // Creative test supplies only. Reset explicitly replaces all offerings, including the result.
    private static int prepare(CommandSourceStack source,BlockPos center,boolean expanded,boolean reset) {
        var level=source.getLevel();
        var positions=new java.util.ArrayList<>(GrimoireConvergenceRitual.positions(center,0,expanded));
        if(expanded)positions.addAll(GrimoireConvergenceRitual.addonPositions(center,0).subList(1,21));
        if(GrimoireConvergenceRitual.hasReservation(level,positions)) {
            source.sendFailure(Component.literal("Wait for the active ritual to finish or interrupt it first."));return 0;
        }
        var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
        if(shelf==null)return 0;
        var tiles=new java.util.ArrayList<PedestalTile>();
        for(int i=0;i<positions.size();i++) {
            var pos=positions.get(i);
            if(!level.hasChunkAt(pos)||!level.getWorldBorder().isWithinBounds(pos)
                ||!(level.getBlockEntity(pos) instanceof PedestalTile tile)
                ||(i>=9&&!level.getBlockState(pos.below()).is(shelf))
                ||(i>=20&&!level.getBlockState(pos.below(2)).is(shelf))) {
                source.sendFailure(Component.literal("Invalid shrine at "+pos.toShortString()));return 0;
            }
            if(!reset&&!tile.getHeldItem().isEmpty()) {
                source.sendFailure(Component.literal("Offerings already present. Remove them or explicitly use reset."));return 0;
            }
            tiles.add(tile);
        }
        String[] ids={"eldritch_manuscript","diamond_spell_book","cursed_doll_spell_book","ruined_book","netherite_spell_book","rotten_spell_book","gold_spell_book","villager_spell_book"};
        var stacks=new java.util.ArrayList<net.minecraft.world.item.ItemStack>();
        for(int i=0;i<positions.size();i++) {
            if(i>=20){stacks.add(net.minecraft.world.item.ItemStack.EMPTY);continue;}
            var id=i<8?new ResourceLocation("irons_spellbooks",ids[i]):i==8?new ResourceLocation("minecraft","nether_star"):GrimoireConvergenceRitual.CORE_RUNES.get(i-9);
            var item=ForgeRegistries.ITEMS.getValue(id);
            if(item==null||item==net.minecraft.world.item.Items.AIR) {
                source.sendFailure(Component.literal("Missing test ingredient: "+id));return 0;
            }
            stacks.add(new net.minecraft.world.item.ItemStack(item));
        }
        var grid=new net.minecraft.world.inventory.TransientCraftingContainer(new net.minecraft.world.inventory.AbstractContainerMenu(null,0) {
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player player){return false;}
            @Override public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player,int slot){return net.minecraft.world.item.ItemStack.EMPTY;}
        },3,3);
        for(int i=0;i<9;i++)grid.setItem(i,stacks.get(i).copy());
        if(level.getRecipeManager().getAllRecipesFor(com.blueeyespark.schoolequipment.registry.ModRecipes.MASTER_GRIMOIRE_RITUAL.get()).stream().noneMatch(recipe->recipe.matches(grid,level))) {
            source.sendFailure(Component.literal("Test ingredients do not match the installed ritual recipe; nothing changed."));return 0;
        }
        for(int i=0;i<tiles.size();i++)tiles.get(i).setHeldItem(stacks.get(i));
        source.sendSuccess(() -> Component.literal(reset?"Test shrine reset; previous offerings replaced.":"Test shrine prepared. Hold a staff and activate the center."),true);
        return 1;
    }
    private static int preview(CommandSourceStack source,BlockPos center,boolean expanded) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if(!GrimoireConvergenceRitual.preview(source.getPlayerOrException(),center,expanded)) {
            source.sendFailure(Component.literal("Preview refused: check shrine layout, distance and active rituals."));return 0;
        }
        source.sendSuccess(() -> Component.literal("Visual-only convergence preview started."),false);return 1;
    }
    private static int validate(CommandSourceStack source,BlockPos center) {
        var issues=GrimoireConvergenceRitual.diagnostics(source.getLevel(),center);
        for(var issue:issues)source.sendFailure(issue);
        if(issues.isEmpty())source.sendSuccess(() -> Component.literal("Convergence layout and ingredients validated."),false);
        return issues.isEmpty()?1:0;
    }
    private static int spawn(CommandSourceStack source,BlockPos center,boolean expanded) {
        var level=source.getLevel();
        var pedestal=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","pedestal"));
        var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
        if(pedestal==null||shelf==null||pedestal==Blocks.AIR||shelf==Blocks.AIR) {
            source.sendFailure(Component.literal("Required Iron's Spells blocks unavailable."));return 0;
        }
        var plan=new LinkedHashMap<BlockPos,BlockState>();
        int radius=expanded?10:7;
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++) {
            var pos=center.offset(x,-1,z);
            boolean edge=Math.abs(x)==radius||Math.abs(z)==radius;
            boolean path=x==0||z==0;
            plan.put(pos,(edge?Blocks.POLISHED_BLACKSTONE_BRICKS:path?Blocks.POLISHED_DEEPSLATE:Blocks.STONE_BRICKS).defaultBlockState());
        }
        // Open-air sanctuary: the entire south aisle remains accessible.
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++) {
            int ring=Math.max(Math.abs(x),Math.abs(z));
            if(ring==radius-1)plan.put(center.offset(x,-1,z),Blocks.GILDED_BLACKSTONE.defaultBlockState());
            else if(ring==radius-2)plan.put(center.offset(x,-1,z),Blocks.PURPLE_TERRACOTTA.defaultBlockState());
            else if(x==0||z==0)plan.put(center.offset(x,-1,z),Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            if(ring==radius && !(z==radius&&Math.abs(x)<=2)) {
                plan.put(center.offset(x,0,z),Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
            }
        }
        // Six monumental pillars, capped with gold and luminous crystals.
        for(int x:new int[]{-radius,radius})for(int z:new int[]{-radius,0,radius}) {
            for(int y=0;y<=5;y++)plan.put(center.offset(x,y,z),
                (y==0||y==5?Blocks.CHISELED_POLISHED_BLACKSTONE:y==4?Blocks.GILDED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
            plan.put(center.offset(x,6,z),Blocks.SEA_LANTERN.defaultBlockState());
            plan.put(center.offset(x,7,z),Blocks.AMETHYST_BLOCK.defaultBlockState());
        }
        for(int x:new int[]{-3,3}) {
            for(int y=0;y<=5;y++)plan.put(center.offset(x,y,radius),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            plan.put(center.offset(x,6,radius),Blocks.GILDED_BLACKSTONE.defaultBlockState());
        }
        for(int x=-3;x<=3;x++)plan.put(center.offset(x,6,radius),Blocks.GILDED_BLACKSTONE.defaultBlockState());
        plan.put(center.offset(0,7,radius),Blocks.AMETHYST_BLOCK.defaultBlockState());
        // Rear library, outside every ritual offering position.
        for(int x=-radius+2;x<=radius-2;x++) {
            if(Math.abs(x)<=1)continue;
            for(int y=0;y<3;y++)plan.put(center.offset(x,y,-radius),shelf.defaultBlockState());
            plan.put(center.offset(x,3,-radius),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        }
        for(int x:new int[]{-radius+1,radius-1})for(int z:new int[]{-radius+1,radius-1})
            plan.put(center.offset(x,-1,z),Blocks.SEA_LANTERN.defaultBlockState());
        var core=GrimoireConvergenceRitual.positions(center,0,expanded);
        for(int i=0;i<core.size();i++) {
            var pos=core.get(i);
            if(i>=9)plan.put(pos.below(),shelf.defaultBlockState());
            plan.put(pos,pedestal.defaultBlockState());
        }
        if(expanded)for(var pos:GrimoireConvergenceRitual.addonPositions(center,0).subList(1,21)) {
            plan.put(pos.below(2),shelf.defaultBlockState());
            plan.put(pos.below(),shelf.defaultBlockState());
            plan.put(pos,pedestal.defaultBlockState());
        }
        // Require the complete sanctuary volume to be clear, not just its occupied blocks.
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++)for(int y=0;y<=7;y++) {
            var pos=center.offset(x,y,z);
            if(!level.hasChunkAt(pos)||level.isOutsideBuildHeight(pos)||!level.getWorldBorder().isWithinBounds(pos)||!level.getBlockState(pos).isAir()) {
                source.sendFailure(Component.literal("Clear sanctuary space required at "+pos.toShortString()));return 0;
            }
        }
        for(var e:plan.entrySet()) {
            var pos=e.getKey();
            if(!level.hasChunkAt(pos)||level.isOutsideBuildHeight(pos)||!level.getWorldBorder().isWithinBounds(pos)
                ||level.getBlockEntity(pos)!=null||!level.getBlockState(pos).isAir()) {
                source.sendFailure(Component.literal("Shrine placement refused at "+pos.toShortString()+". Use a clear, loaded area; center is pedestal height."));return 0;
            }
        }
        for(var e:plan.entrySet())level.setBlockAndUpdate(e.getKey(),e.getValue());
        source.sendSuccess(() -> Component.literal("Placed empty "+(expanded?"expanded":"compact")+" Convergence Shrine at "+center.toShortString()+". Center pedestal is the ritual focus."),true);
        return 1;
    }
}
