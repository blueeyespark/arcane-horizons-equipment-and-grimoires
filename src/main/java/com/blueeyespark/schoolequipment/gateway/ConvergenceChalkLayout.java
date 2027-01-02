package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual;
import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/**
 * Optional Grand Convergence floor circuit. The 40 original pedestal positions plus front seal
 * and original recipe remain unchanged; this design occupies free floor tiles.
 * No world edits occur when viewing the guide, and no foreign assets are used.
 */
@Mod.EventBusSubscriber(modid=GatewayRunestones.MODID)
public final class ConvergenceChalkLayout {
    public record Mark(BlockPos pos,int school,ChalkStroke stroke,Direction facing) {
        public BlockState state() {
            return GatewayRunestones.CHALK_MARK.get().defaultBlockState()
                    .setValue(ChalkMarkBlock.SCHOOL,school)
                    .setValue(ChalkMarkBlock.STROKE,stroke)
                    .setValue(HorizontalDirectionalBlock.FACING,facing);
        }
        public boolean matches(ServerLevel level) {
            if(!level.hasChunkAt(pos))return false;
            var state=level.getBlockState(pos);
            return state.is(GatewayRunestones.CHALK_MARK.get())
                    && state.getValue(ChalkMarkBlock.SCHOOL)==school
                    && state.getValue(ChalkMarkBlock.STROKE)==stroke
                    && (stroke!=ChalkStroke.LINE||state.getValue(HorizontalDirectionalBlock.FACING).getAxis()==facing.getAxis());
        }
    }
    private record Preview(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,BlockPos focus,int rotation,long expires) {}
    private static final Map<UUID,Preview> PREVIEWS=new HashMap<>();
    private ConvergenceChalkLayout() {}

    private static Mark mark(BlockPos focus,int rotation,int x,int z,int school,ChalkStroke stroke,Direction facing) {
        for(int i=0;i<Math.floorMod(rotation,4);i++) {
            int old=x;x=-z;z=old;facing=facing.getClockWise();
        }
        return new Mark(focus.offset(x,0,z),school,stroke,facing);
    }
    /** Eight original public schools on the two sides and the forbidden
     * Eldritch seal at the front. Connecting lines use Evocation chalk. */
    public static List<Mark> marks(BlockPos focus,int rotation) {
        List<Mark> result=new ArrayList<>(34);
        int[] right={0,1,2,3};
        int[] left={7,6,5,4};
        int[] glyphZ={-4,-1,2,5};
        for(int z=-4;z<=5;z++) {
            int index=-1;
            for(int i=0;i<glyphZ.length;i++)if(glyphZ[i]==z)index=i;
            for(int side:new int[]{-1,1}) {
                int school=index<0?5:(side==1?right[index]:left[index]);
                result.add(mark(focus,rotation,side*4,z,school,index<0?ChalkStroke.LINE:ChalkStroke.GLYPH,Direction.NORTH));
            }
        }
        for(int x=-3;x<=3;x++){
            result.add(mark(focus,rotation,x,-4,5,ChalkStroke.LINE,Direction.EAST));
            result.add(mark(focus,rotation,x,5,x==0?8:5,x==0?ChalkStroke.GLYPH:ChalkStroke.LINE,Direction.EAST));
        }
        return List.copyOf(result);
    }
    /** Best orientation from the actual aligned utility and school supports,
     * as well as existing chalk. Supports may remain empty while editing. */
    public static int rotation(ServerLevel level,BlockPos focus) {
        int chosen=0,best=-1;
        var expected=GrimoireConvergenceRitual.designedCoreRunes();
        for(int rotation=0;rotation<4;rotation++){
            int score=0;
            var pedestals=GrimoireConvergenceRitual.layoutPositions(focus.above(),rotation,true,true);
            for(int i=9;i<pedestals.size();i++) {
                var pos=pedestals.get(i).below();
                if(level.hasChunkAt(pos)&&level.getBlockState(pos).getBlock() instanceof GatewayRunestones.Stone stone
                        &&stone.runePath().equals(expected.get(i-9).getPath()))score+=4;
            }
            for(var m:marks(focus,rotation))if(m.matches(level))score++;
            if(score>best){best=score;chosen=rotation;}
        }
        return chosen;
    }
    public static void inspectFocus(ServerPlayer player,BlockPos focus,boolean toggle) {
        var level=player.serverLevel();int rotation=rotation(level,focus);
        var marks=marks(focus,rotation);var missing=marks.stream().filter(m->!m.matches(level)).toList();
        player.sendSystemMessage(Component.literal("Grand Convergence optional chalk: "+(marks.size()-missing.size())+"/"+marks.size()
                +" marks. Nine school symbols and Evocation connectors; no additional recipe ingredients."));
        for(var m:missing.stream().limit(8).toList())
            player.sendSystemMessage(Component.literal(m.pos().toShortString()+": "+SchoolFeatureRegistry.legacyPath(m.school())
                    +" "+m.stroke().getSerializedName()+(m.stroke()==ChalkStroke.LINE?" along "+m.facing().getAxis().getName():"")));
        if(missing.size()>8)player.sendSystemMessage(Component.literal("... "+(missing.size()-8)+" additional marks; sneak-inspect with chalk for the temporary guide."));
        if(!toggle)return;
        var previous=PREVIEWS.get(player.getUUID());
        if(previous!=null&&previous.dimension.equals(level.dimension())&&previous.focus.equals(focus)) {
            PREVIEWS.remove(player.getUUID());player.displayClientMessage(Component.literal("Convergence chalk guide hidden."),true);return;
        }
        PREVIEWS.put(player.getUUID(),new Preview(level.dimension(),focus.immutable(),rotation,level.getGameTime()+600));
        player.displayClientMessage(Component.literal("Showing missing chalk marks for 30 seconds."),true);
        show(player,focus,rotation);
    }
    private static void show(ServerPlayer player,BlockPos focus,int rotation) {
        var level=player.serverLevel();
        for(var m:marks(focus,rotation)){
            if(!level.hasChunkAt(m.pos())||m.matches(level))continue;
            var pos=m.pos();
            var particle=GatewayManaRitual.particleForSchool(SchoolFeatureRegistry.legacySchool(m.school()));
            if(m.stroke()==ChalkStroke.LINE){
                for(int j=-1;j<=1;j++){
                    double dx=m.facing().getAxis()==Direction.Axis.X?j*.3:0;
                    double dz=m.facing().getAxis()==Direction.Axis.Z?j*.3:0;
                    level.sendParticles(player,ParticleTypes.END_ROD,false,pos.getX()+.5+dx,pos.getY()+.13,pos.getZ()+.5+dz,1,0,0,0,0);
                }
            }else level.sendParticles(player,particle,false,pos.getX()+.5,pos.getY()+.15,pos.getZ()+.5,3,.12,.03,.12,0);
        }
    }
    /** Optional circuit gives the completed ritual its nine school voices.
     * It is never a hidden requirement and can never spend items or mana. */
    public static void animate(ServerLevel level,BlockPos focus) {
        var marks=marks(focus,rotation(level,focus));
        if(marks.stream().anyMatch(m->!m.matches(level)))return;
        for(var m:marks)if(m.stroke()==ChalkStroke.GLYPH) {
            var p=m.pos();
            level.sendParticles(GatewayManaRitual.particleForSchool(SchoolFeatureRegistry.legacySchool(m.school())),
                p.getX()+.5,p.getY()+.12,p.getZ()+.5,2,.12,.05,.12,.005);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END||!(event.player instanceof ServerPlayer player))return;
        var preview=PREVIEWS.get(player.getUUID());if(preview==null)return;
        var level=player.serverLevel();
        if(level.getGameTime()>=preview.expires||!level.dimension().equals(preview.dimension)
                ||player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(preview.focus))>196
                ||!level.hasChunkAt(preview.focus)) {PREVIEWS.remove(player.getUUID());return;}
        if(level.getGameTime()%20==0)show(player,preview.focus,preview.rotation);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){PREVIEWS.remove(event.getEntity().getUUID());}
    @SubscribeEvent public static void clone(PlayerEvent.Clone event){PREVIEWS.remove(event.getOriginal().getUUID());}
    @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent event){PREVIEWS.clear();}
}
