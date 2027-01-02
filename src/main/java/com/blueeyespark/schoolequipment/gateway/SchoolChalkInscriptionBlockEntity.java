package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Namespaced addon-school inscriptions are saved independently from the V1
 * nine-valued chalk blockstate. Removing optional addons never corrupts the
 * stored school ID or requires a renamed/vanishing block registration.
 */
public final class SchoolChalkInscriptionBlockEntity extends BlockEntity {
    private ResourceLocation schoolId = SchoolFeatureRegistry.legacySchool(0);

    public SchoolChalkInscriptionBlockEntity(BlockPos pos, BlockState state) {
        super(GatewayRunestones.SCHOOL_CHALK_ENTITY.get(), pos, state);
    }

    public ResourceLocation schoolId() { return schoolId; }

    public void setSchoolId(ResourceLocation id) {
        if (id == null) return;
        schoolId = id;
        setChanged();
        refreshGlyph();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public void refreshGlyph() {
        if (level == null || level.isClientSide) return;
        var state = level.getBlockState(worldPosition);
        if (!(state.getBlock() instanceof SchoolChalkInscriptionBlock)) return;
        boolean nativeGlyph = com.blueeyespark.schoolequipment.school.AddonRuneCatalog.supports(schoolId);
        if (state.getValue(SchoolChalkInscriptionBlock.NATIVE_GLYPH) != nativeGlyph)
            level.setBlock(worldPosition,state.setValue(SchoolChalkInscriptionBlock.NATIVE_GLYPH,nativeGlyph),3);
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide)
            level.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("SchoolId", schoolId.toString());
        tag.putInt("Schema", 1);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        ResourceLocation parsed = ResourceLocation.tryParse(tag.getString("SchoolId"));
        schoolId = parsed == null ? SchoolFeatureRegistry.legacySchool(0) : parsed;
    }

    @Override public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) load(tag);
    }
}
