package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Spell-activated gateway focus. This implements mana absorption and a
 * visible charging sequence; dimension travel is intentionally not attached
 * until the Forgotten Realm destination is registered.
 */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID)
public final class GatewayManaRitual {
    public static final BooleanProperty CHARGED=BooleanProperty.create("charged");
    private record Pending(UUID owner, int ticks) {}
    private static final Map<ServerLevel,Map<BlockPos,Pending>> ACTIVE=new HashMap<>();
    private static final int COST=300;
    private static final int[][] OFFSETS={ {-7,5},{-8,-2},{-5,-6},{0,-8},{5,-6},{8,-2},{7,5},{3,8},{-3,8} };
    private static final String[] SCHOOLS={ "fire","ice","lightning","holy","evocation","ender","blood","nature","eldritch" };
    private GatewayManaRitual(){}
    // Visual opening only; no teleport target until the Forgotten Realm exists.
    private static boolean portalSpaceFree(ServerLevel level,BlockPos focus) {
      for(int dy=1;dy<=6;dy++)for(int dx=-2;dx<=2;dx++) {
        BlockState old=level.getBlockState(focus.offset(dx,dy,0));
        if(!old.isAir() && !old.is(GatewayRunestones.GATEWAY_VEIL.get()))return false;
      }
      return true;
    }
    public static final class VeilBlock extends Block {
      public VeilBlock(){super(BlockBehaviour.Properties.copy(Blocks.NETHER_PORTAL)
        .noCollission().noOcclusion().lightLevel(s->11).strength(-1.0F,3600000.0F));}
    }

    public static final class FocusBlock extends Block {
      public FocusBlock(){super(BlockBehaviour.Properties.copy(Blocks.SEA_LANTERN).strength(3.0F)
          .lightLevel(s->s.getValue(CHARGED)?15:12));
          registerDefaultState(stateDefinition.any().setValue(CHARGED,false));}
      @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(CHARGED);}
    }

    @SubscribeEvent
    public static void onSpellCast(SpellOnCastEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) return;
      ServerLevel level=player.serverLevel();
      BlockPos center=player.blockPosition().below();
      BlockState focus=level.getBlockState(center);
      if(!focus.is(GatewayRunestones.MANA_FOCUS.get()))return;
      if(focus.getValue(CHARGED))return;
      if(ACTIVE.computeIfAbsent(level,l->new HashMap<>()).containsKey(center))return;
      // Require all nine school runes to be fully activated, never grant spells.
      for(int i=0;i<OFFSETS.length;i++){
        int[] d=OFFSETS[i];
        BlockState rune=level.getBlockState(center.offset(d[0],2,d[1]));
        var required=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(
          new net.minecraft.resources.ResourceLocation(ArcaneHorizons.MODID,SCHOOLS[i]+"_runestone"));
        if(required==null||rune.getBlock()!=required||
           !rune.hasProperty(GatewayRunestones.CHARGE)||rune.getValue(GatewayRunestones.CHARGE)!=2){
          player.displayClientMessage(Component.literal("The gateway requires all nine attuned schools."),true);
          return;
        }
      }
      if(!portalSpaceFree(level,center)){
        player.displayClientMessage(Component.literal("The central gate is obstructed; clear the opening before casting."),true);
        return;
      }
      if(!player.getAbilities().instabuild){
        MagicData data=MagicData.getPlayerMagicData(player);
        if(!Float.isFinite(data.getMana())||data.getMana()<COST){
          player.displayClientMessage(Component.literal("The convergence focus requires 300 additional mana."),true);
          return;
        }
        float before=data.getMana();
        data.setMana(before-COST);
        if(data.getMana()>before-COST){
          player.displayClientMessage(Component.literal("The mana transfer was rejected."),true);
          return;
        }
      }
      ACTIVE.get(level).put(center.immutable(),new Pending(player.getUUID(),0));
      player.displayClientMessage(Component.literal("The ancient convergence ritual begins..."),true);
      level.playSound(null,center,SoundEvents.BEACON_ACTIVATE,SoundSource.BLOCKS,2.0F,0.8F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent e){
      if(e.phase!=TickEvent.Phase.END || !(e.level instanceof ServerLevel level))return;
      Map<BlockPos,Pending> pending=ACTIVE.get(level);if(pending==null||pending.isEmpty())return;
      var it=pending.entrySet().iterator();
      while(it.hasNext()){
        var en=it.next();BlockPos center=en.getKey();Pending p=en.getValue();
        if(!level.getBlockState(center).is(GatewayRunestones.MANA_FOCUS.get())){it.remove();continue;}
        int t=p.ticks()+1;
        if(t%4==0){
          double angle=t*Math.PI/24d;
          for(int i=0;i<9;i++){
            double theta=angle+i*2*Math.PI/9;
            double radius=Math.max(1.0,12.0*(1.0-t/120d));
            level.sendParticles(ParticleTypes.ENCHANT,center.getX()+.5+radius*Math.cos(theta),
                center.getY()+1.1,center.getZ()+.5+radius*Math.sin(theta),3,.15,.08,.15,.025);
          }
        }
        if(t>=120){
          BlockState state=level.getBlockState(center);
          level.setBlock(center,state.setValue(CHARGED,true),3);
          for(int dy=1;dy<=12;dy++)for(int dx=-4;dx<=4;dx++){
            BlockPos ppos=center.offset(dx,dy,0);
            if(level.getBlockState(ppos).isAir())
              level.setBlock(ppos,GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
          }
          level.sendParticles(ParticleTypes.END_ROD,center.getX()+.5,center.getY()+1.4,center.getZ()+.5,120,2.5,1.0,2.5,.2);
          level.playSound(null,center,SoundEvents.BEACON_POWER_SELECT,SoundSource.BLOCKS,2.5F,1.0F);
          ServerPlayer owner=level.getServer().getPlayerList().getPlayer(p.owner());
          if(owner!=null)owner.displayClientMessage(Component.literal("The gateway opens! The Forgotten Realm destination is not yet installed."),true);
          it.remove();
        } else en.setValue(new Pending(p.owner(),t));
      }
    }
}
