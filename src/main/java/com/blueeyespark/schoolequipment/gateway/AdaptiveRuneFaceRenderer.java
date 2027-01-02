package com.blueeyespark.schoolequipment.gateway;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** No baked addon asset copies: for a real supported provider without a
 * dedicated face, display its already-installed live rune item on the stone.
 * Dedicated schools use their normal charged cube models instead. */
public final class AdaptiveRuneFaceRenderer implements BlockEntityRenderer<AddonRunestoneBlockEntity> {
    public AdaptiveRuneFaceRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public void render(AddonRunestoneBlockEntity stone,float partialTick,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var level=stone.getLevel();
        if(level==null||stone.getBlockState().getValue(AddonRunestoneBlock.FACE)!=AddonRunestoneBlock.RuneFace.GENERIC)return;
        if(!(level.getBlockEntity(stone.getBlockPos().above()) instanceof PedestalTile pedestal))return;
        var stack=pedestal.getHeldItem();
        if(stack.isEmpty() || !AddonRunestoneBlock.matchesRune(level,stone.getBlockPos(),stack))return;
        for(int direction=0;direction<4;direction++){
            pose.pushPose();
            pose.translate(.5,.5,.5);
            pose.mulPose(Axis.YP.rotationDegrees(direction*90));
            pose.translate(0,0,.52);
            pose.scale(1.1F,1.1F,1.1F);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack,ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,pose,buffers,level,0);
            pose.popPose();
        }
    }
}
