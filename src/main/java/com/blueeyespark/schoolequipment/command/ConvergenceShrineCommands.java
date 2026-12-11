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
        event.getDispatcher().register(Commands.literal("ah").then(Commands.literal("ritual")
            .requires(s -> s.hasPermission(2))
            .then(Commands.literal("spawn").then(Commands.argument("center",BlockPosArgument.blockPos())
                .then(Commands.literal("compact").executes(c -> spawn(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),false)))
                .then(Commands.literal("expanded").executes(c -> spawn(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center"),true)))))
            .then(Commands.literal("validate").then(Commands.argument("center",BlockPosArgument.blockPos())
                .executes(c -> validate(c.getSource(),BlockPosArgument.getLoadedBlockPos(c,"center")))))));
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
        int radius=expanded?8:5;
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++) {
            var pos=center.offset(x,-1,z);
            boolean edge=Math.abs(x)==radius||Math.abs(z)==radius;
            boolean path=x==0||z==0;
            plan.put(pos,(edge?Blocks.POLISHED_BLACKSTONE_BRICKS:path?Blocks.POLISHED_DEEPSLATE:Blocks.STONE_BRICKS).defaultBlockState());
        }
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
