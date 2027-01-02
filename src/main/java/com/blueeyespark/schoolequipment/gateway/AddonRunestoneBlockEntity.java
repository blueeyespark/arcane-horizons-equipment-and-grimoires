package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Save-stable identity of a *real registered* optional Iron school.
 * Never serialize a Java class name, addon ordinal or a fabricated fallback
 * school. Missing addons leave their former ID readable, not rewritten.
 */
public final class AddonRunestoneBlockEntity extends BlockEntity {
    private ResourceLocation schoolId;

    public AddonRunestoneBlockEntity(BlockPos pos, BlockState state) {
        super(GatewayRunestones.ADDON_RUNESTONE_ENTITY.get(), pos, state);
    }

    @Override public void onLoad() {
        super.onLoad();
        if(level instanceof net.minecraft.server.level.ServerLevel server)
            server.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }

    public ResourceLocation schoolId() { return schoolId; }

    public void bind(ResourceLocation id) {
        if (id == null) return;
        schoolId = id;
        setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (schoolId != null) tag.putString("SchoolId", schoolId.toString());
        tag.putInt("Schema", 1);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        schoolId = tag.contains("SchoolId", 8)
            ? ResourceLocation.tryParse(tag.getString("SchoolId")) : null;
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) load(packet.getTag());
    }
}
