package com.blueeyespark.schoolequipment.gateway;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;
public final class GatewayRunestones {
 public static final String MODID="school_equipment_complements";
 public static final IntegerProperty CHARGE=IntegerProperty.create("charge",0,2);
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,MODID);
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,MODID);
 public static final RegistryObject<Block> ARCANE_GLYPH=BLOCKS.register("arcane_glyph",ArcaneGlyphBlock::new);
 public static final RegistryObject<Item> ARCANE_GLYPH_ITEM=ITEMS.register("arcane_glyph",()->new BlockItem(ARCANE_GLYPH.get(),new Item.Properties()));
 public static final RegistryObject<Block> GATEWAY_VEIL=BLOCKS.register("gateway_veil",GatewayManaRitual.VeilBlock::new);
 public static final RegistryObject<Block> MANA_FOCUS=BLOCKS.register("gateway_mana_focus",GatewayManaRitual.FocusBlock::new);
 public static final RegistryObject<Item> MANA_FOCUS_ITEM=ITEMS.register("gateway_mana_focus",()->new BlockItem(MANA_FOCUS.get(),new Item.Properties()));
 public static final RegistryObject<Item> ELDRITCH_RUNE=ITEMS.register("eldritch_rune",()->new Item(new Item.Properties().rarity(Rarity.EPIC)));
 static { for (String school:new String[]{"fire","ice","lightning","holy","evocation","ender","blood","nature","eldritch"}) {
   RegistryObject<Block> block=BLOCKS.register(school+"_runestone",()->new Stone(school));
   ITEMS.register(school+"_runestone",()->new BlockItem(block.get(),new Item.Properties()));
 } }
 public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);}
 public static final class Stone extends Block {
  private final String school;
  public Stone(String school){super(BlockBehaviour.Properties.copy(Blocks.POLISHED_DEEPSLATE).lightLevel(state->switch(state.getValue(CHARGE)){case 1->7;case 2->15;default->0;}));this.school=school;registerDefaultState(stateDefinition.any().setValue(CHARGE,0));}
  @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(CHARGE);}
  @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
    ItemStack held=player.getItemInHand(hand);
    ResourceLocation expected=new ResourceLocation(school.equals("eldritch")?MODID:"irons_spellbooks",school+"_rune");
    if(!expected.equals(ForgeRegistries.ITEMS.getKey(held.getItem())))return InteractionResult.PASS;
    if(state.getValue(CHARGE)>=2)return InteractionResult.sidedSuccess(level.isClientSide);
    if(!level.isClientSide){
      // One school rune attunes the pillar and all matching floor inlays.
      level.setBlock(pos,state.setValue(CHARGE,2),3);
      for(int dx=-24;dx<=24;dx++)for(int dz=-24;dz<=24;dz++)for(int dy=-12;dy<=12;dy++){
        BlockPos other=pos.offset(dx,dy,dz);
        if(!level.hasChunkAt(other))continue;
        BlockState existing=level.getBlockState(other);
        if(existing.getBlock()==this && existing.hasProperty(CHARGE) && existing.getValue(CHARGE)!=2)
          level.setBlock(other,existing.setValue(CHARGE,2),3);
      }
      if(!player.getAbilities().instabuild)held.shrink(1);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }
 }
 private GatewayRunestones(){}
}