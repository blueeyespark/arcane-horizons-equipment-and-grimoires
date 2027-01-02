package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * One save-stable addon runestone for *all discovered school identities*.
 *
 * An optional addon isn't a compile-time dependency and removing it will
 * never cause a missing block-ID error. Bind a stone by right-clicking with
 * chalk selected to a LIVE addon school and a real blank rune in the offhand.
 * The bound identity is immutable; no school impersonation or free cycling.
 *
 * Reactive pedestal support; it deliberately
 * DOES NOT change the fixed Nine-School Gateway validation or grant spells.
 */
public final class AddonRunestoneBlock extends BaseEntityBlock {
    public enum RuneFace implements net.minecraft.util.StringRepresentable {
        NONE(null), FIRE("irons_spellbooks:fire_rune"), ICE("irons_spellbooks:ice_rune"),
        LIGHTNING("irons_spellbooks:lightning_rune"), HOLY("irons_spellbooks:holy_rune"),
        BLOOD("irons_spellbooks:blood_rune"), EVOCATION("irons_spellbooks:evocation_rune"),
        ENDER("irons_spellbooks:ender_rune"), NATURE("irons_spellbooks:nature_rune"),
        ELDRITCH("school_equipment_complements:eldritch_rune"), WIND("wind_spellbooks:wind_rune"),
        ARCANE("irons_spellbooks:arcane_rune"), COOLDOWN("irons_spellbooks:cooldown_rune"),
        PROTECTION("irons_spellbooks:protection_rune"), GENERIC(null);
        private final ResourceLocation rune;
        RuneFace(String id){rune=id==null?null:new ResourceLocation(id);}
        @Override public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
        public static RuneFace fromRune(ItemStack stack){
            var id=ForgeRegistries.ITEMS.getKey(stack.getItem());
            for(var face:values())if(face.rune!=null&&face.rune.equals(id))return face;
            return GENERIC;
        }
    }
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<RuneFace> FACE=
            net.minecraft.world.level.block.state.properties.EnumProperty.create("face",RuneFace.class);

    public AddonRunestoneBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.POLISHED_DEEPSLATE)
                .strength(4.5F).lightLevel(s -> s.getValue(GatewayRunestones.CHARGE) == 2 ? 15 : 0));
        registerDefaultState(stateDefinition.any().setValue(GatewayRunestones.CHARGE, 0).setValue(FACE,RuneFace.NONE));
    }

    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(GatewayRunestones.CHARGE,FACE);
    }

    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && !oldState.is(this)) level.scheduleTick(pos, this, 1);
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block neighbor, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, neighbor, from, moving);
        if (!level.isClientSide && from.equals(pos.above())) level.scheduleTick(pos, this, 1);
    }

    @Override public void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        int charge=0;
        RuneFace face=RuneFace.NONE;
        if (level.getBlockEntity(pos.above()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile pedestal) {
            if(matchesRune(level,pos,pedestal.getHeldItem())){
                charge=2;
                face=RuneFace.fromRune(pedestal.getHeldItem());
            }
            level.scheduleTick(pos,this,10);
        }
        // Only the presentation state changes. The block ID, binding, and
        // real pedestal item survive; replacing/removing a rune clears its old face.
        if(state.getValue(GatewayRunestones.CHARGE)!=charge||state.getValue(FACE)!=face)
            level.setBlock(pos,state.setValue(GatewayRunestones.CHARGE,charge).setValue(FACE,face),3);
    }

    /** Unbound stones adapt to an actual registered school focus or a utility rune.
     * Bound stones preserve their exact provider identity. No name guessing.
     */
    public static boolean matchesRune(Level level, BlockPos pos, ItemStack held) {
        if (held.isEmpty() || !(level.getBlockEntity(pos) instanceof AddonRunestoneBlockEntity stone)) return false;
        ResourceLocation item = ForgeRegistries.ITEMS.getKey(held.getItem());
        if (stone.schoolId() == null && item != null) {
            if (new ResourceLocation(GatewayRunestones.MODID, "eldritch_rune").equals(item)) return true;
            if (com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.CORE_RUNES.contains(item)) return true;
        }
        return com.blueeyespark.schoolequipment.grimoire.SchoolAttunement.schoolForRune(held)
                .filter(AddonRunestoneBlock::mayBind)
                .filter(school -> stone.schoolId() == null || school.equals(stone.schoolId()))
                .isPresent();
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AddonRunestoneBlockEntity(pos, state);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    /** A quiet local-only shimmer shows that this archive stone actually
     * contains a bound school. It never spends player mana or spawns
     * entities, and does not load classes from an optional provider.
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos,
                            net.minecraft.util.RandomSource random) {
        if (state.getValue(GatewayRunestones.CHARGE) != 2 || random.nextInt(32) != 0
                || !(level.getBlockEntity(pos) instanceof AddonRunestoneBlockEntity stone)
                ) return;
        level.addParticle(net.minecraft.core.particles.ParticleTypes.ENCHANT,
                pos.getX() + 0.25 + random.nextDouble() * 0.5,
                pos.getY() + 1.08,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5,
                0, 0.015, 0);
    }

    static boolean mayBind(ResourceLocation school) {
        return school != null && SchoolFeatureRegistry.legacyIndex(school).isEmpty()
                && SchoolFeatureRegistry.find(school).isPresent();
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                             Player player, InteractionHand hand,
                                             BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AddonRunestoneBlockEntity stone))
            return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (held.getItem() instanceof ArcaneChalkItem) {
            ResourceLocation school = ArcaneChalkItem.selectedSchoolId(held);
            if (!mayBind(school)) {
                if (!level.isClientSide)
                    player.displayClientMessage(Component.literal(
                        "Choose an installed addon school on your chalk before binding."), true);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (stone.schoolId() != null) {
                if (!level.isClientSide)
                    player.displayClientMessage(Component.literal(
                        "This runestone is already bound to " + stone.schoolId()
                        + ". Bind a new unmarked stone for another school."), true);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!player.mayInteract(level, pos)
                    || !player.mayUseItemAt(pos, hit.getDirection(), held))
                return InteractionResult.FAIL;

            ResourceLocation blankId = new ResourceLocation("irons_spellbooks", "blank_rune");
            var blank = ForgeRegistries.ITEMS.getValue(blankId);
            ItemStack offering = player.getOffhandItem();
            if (blank == null || !offering.is(blank)) {
                if (!level.isClientSide)
                    player.displayClientMessage(Component.literal(
                        "Binding " + school + " requires one Iron's Spells Blank Rune in your offhand."), true);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                stone.bind(school);
                if (!player.getAbilities().instabuild) offering.shrink(1);
                player.displayClientMessage(Component.literal(
                    "Bound this Convergence Runestone to " + school
                    + ". This does not replace the nine original Gateway altars."), false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.isEmpty()) {
            if (!level.isClientSide) {
                ResourceLocation id = stone.schoolId();
                boolean loaded = id != null && SchoolFeatureRegistry.find(id).isPresent();
                player.displayClientMessage(Component.literal(id == null
                    ? "Unbound Addon Runestone. Use school-selected chalk and a Blank Rune."
                    : "Bound school: " + id + (loaded
                        ? " (provider loaded)." : " (provider currently absent; identity retained).")), false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
