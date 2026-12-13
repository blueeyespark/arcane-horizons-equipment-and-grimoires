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
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.InteractionResult;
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
    private static final int WIDTH_RADIUS=2;
    private static final int PORTAL_HEIGHT=6;
    private static final int DURATION=120;
    private static final int[][] OFFSETS={ {-7,5},{-8,-2},{-5,-6},{0,-8},{5,-6},{8,-2},{7,5},{3,8},{-3,8} };
    private static final String[] SCHOOLS={ "fire","ice","lightning","holy","evocation","ender","blood","nature","eldritch" };
    private GatewayManaRitual(){}
    // Visual opening only; no teleport target until the Forgotten Realm exists.
    private static boolean portalSpaceFree(ServerLevel level,BlockPos focus) {
      for(int dy=1;dy<=PORTAL_HEIGHT;dy++)for(int dx=-WIDTH_RADIUS;dx<=WIDTH_RADIUS;dx++) {
        BlockState old=level.getBlockState(focus.offset(dx,dy,0));
        if(!old.isAir() && !old.is(GatewayRunestones.GATEWAY_VEIL.get()))return false;
      }
      return true;
    }
    public static final class VeilBlock extends Block {
      public VeilBlock(){super(BlockBehaviour.Properties.copy(Blocks.NETHER_PORTAL)
        .noCollission().noOcclusion().lightLevel(s->11).strength(-1.0F,3600000.0F));}
      @Override public void entityInside(BlockState state,net.minecraft.world.level.Level level,
          BlockPos pos,net.minecraft.world.entity.Entity entity){
        if(!level.isClientSide && entity instanceof ServerPlayer player)
          GatewayDimensionTravel.onPortalCollision(player);
      }
    }

    public static final class FocusBlock extends Block {
      public FocusBlock(){super(BlockBehaviour.Properties.copy(Blocks.SEA_LANTERN).strength(3.0F)
          .lightLevel(s->s.getValue(CHARGED)?15:12));
          registerDefaultState(stateDefinition.any().setValue(CHARGED,false));}
      @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(CHARGED);}
    }

    /** Creative testers can inspect or reset the focus without consuming runes. */
    @SubscribeEvent
    public static void focusInteraction(PlayerInteractEvent.RightClickBlock event) {
      if(!(event.getEntity() instanceof ServerPlayer player))return;
      ServerLevel level=player.serverLevel();
      BlockPos center=event.getPos();
      BlockState state=level.getBlockState(center);
      if(!state.is(GatewayRunestones.MANA_FOCUS.get()))return;
      if(player.isShiftKeyDown() && state.getValue(CHARGED)){
        // Reset only the gateway's own portal blocks; do not destroy nearby builds.
        for(int dy=1;dy<=PORTAL_HEIGHT;dy++)for(int dx=-WIDTH_RADIUS;dx<=WIDTH_RADIUS;dx++){
          BlockPos pos=center.offset(dx,dy,0);
          if(level.getBlockState(pos).is(GatewayRunestones.GATEWAY_VEIL.get()))
            level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
        }
        level.setBlock(center,state.setValue(CHARGED,false),3);
        player.displayClientMessage(Component.literal("Gateway reset. Attuned school runes are preserved."),true);
      } else if(!state.getValue(CHARGED)) {
        int ready=0;
        String missing="";
        for(int i=0;i<OFFSETS.length;i++){
          int[] d=OFFSETS[i];
          BlockState stone=level.getBlockState(center.offset(d[0],2,d[1]));
          var required=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(
            new net.minecraft.resources.ResourceLocation(ArcaneHorizons.MODID,SCHOOLS[i]+"_runestone"));
          if(stone.getBlock()==required && stone.hasProperty(GatewayRunestones.CHARGE)
             && stone.getValue(GatewayRunestones.CHARGE)==2) ready++;
          else missing=missing.isEmpty()?SCHOOLS[i]:missing+", "+SCHOOLS[i];
        }
        player.displayClientMessage(Component.literal("Gateway attunement: "+ready+"/9. Missing: "+(missing.isEmpty()?"none":missing)),false);
      } else player.displayClientMessage(Component.literal("The gateway is open. Sneak and right-click its focus to reset."),true);
      event.setCancellationResult(InteractionResult.SUCCESS);
      event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onSpellCast(SpellOnCastEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) return;
      ServerLevel level=player.serverLevel();
      BlockPos center=player.blockPosition().below();
      BlockState focus=level.getBlockState(center);
      if(!focus.is(GatewayRunestones.MANA_FOCUS.get()))return;
      if(focus.getValue(CHARGED)){
        player.displayClientMessage(Component.literal("The gateway is already open. Sneak and right-click the focus to reset."),true);
        return;
      }
      if(ACTIVE.computeIfAbsent(level,l->new HashMap<>()).containsKey(center))return;
      // Require all nine school runes to be fully activated, never grant spells.
      for(int i=0;i<OFFSETS.length;i++){
        int[] d=OFFSETS[i];
        BlockState rune=level.getBlockState(center.offset(d[0],2,d[1]));
        var required=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(
          new net.minecraft.resources.ResourceLocation(ArcaneHorizons.MODID,SCHOOLS[i]+"_runestone"));
        if(required==null||rune.getBlock()!=required||
           !rune.hasProperty(GatewayRunestones.CHARGE)||rune.getValue(GatewayRunestones.CHARGE)!=2){
          player.displayClientMessage(Component.literal("Unattuned school: "+SCHOOLS[i]+". Right-click the Mana Focus to inspect all nine."),true);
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
        if(t==30||t==60||t==90){
          level.playSound(null,center,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,1.6F,0.7F+(t/120F));
          ServerPlayer owner=level.getServer().getPlayerList().getPlayer(p.owner());
          if(owner!=null)owner.displayClientMessage(Component.literal("Convergence: "+(t*100/DURATION)+"%"),true);
        }
        if(t%4==0){
          double angle=t*Math.PI/24d;
          for(int i=0;i<9;i++){
            double theta=angle+i*2*Math.PI/9;
            double radius=Math.max(0.5,10.0*(1.0-t/(double)DURATION));
            level.sendParticles(ParticleTypes.ENCHANT,center.getX()+.5+radius*Math.cos(theta),
                center.getY()+1.1,center.getZ()+.5+radius*Math.sin(theta),3,.15,.08,.15,.025);
          }
        }
        if(t>=DURATION){
          BlockState state=level.getBlockState(center);
          level.setBlock(center,state.setValue(CHARGED,true),3);
          // Respect the same 5x6 volume validated before mana was charged.
          for(int dy=1;dy<=PORTAL_HEIGHT;dy++)for(int dx=-WIDTH_RADIUS;dx<=WIDTH_RADIUS;dx++){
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
