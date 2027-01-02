package com.blueeyespark.schoolequipment.gateway;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Render only the native glyph on each face; dedicated approved cube models are unchanged. */
public final class AdaptiveRuneFaceRenderer implements BlockEntityRenderer<AddonRunestoneBlockEntity> {
    public AdaptiveRuneFaceRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public void render(AddonRunestoneBlockEntity stone,float partialTick,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var level=stone.getLevel();
        if(level==null||stone.getBlockState().getValue(AddonRunestoneBlock.FACE)!=AddonRunestoneBlock.RuneFace.GENERIC)return;
        if(!(level.getBlockEntity(stone.getBlockPos().above()) instanceof PedestalTile pedestal))return;
        var stack=pedestal.getHeldItem();
        if(stack.isEmpty() || !AddonRunestoneBlock.matchesRune(level,stone.getBlockPos(),stack))return;
        var glyph=NativeRuneGlyphs.glyph(stack);
        if(glyph.empty())return;
        for(int direction=0;direction<4;direction++){
            pose.pushPose();
            pose.translate(.5,.5,.5);
            pose.mulPose(Axis.YP.rotationDegrees(direction*90));
            pose.translate(0,0,.502);
            NativeRuneGlyphs.draw(glyph,pose,buffers,LightTexture.FULL_BRIGHT,.67F);
            pose.popPose();
        }
    }
}
