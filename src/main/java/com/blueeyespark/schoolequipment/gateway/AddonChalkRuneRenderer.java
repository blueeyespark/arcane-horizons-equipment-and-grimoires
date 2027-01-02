package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.AddonRuneCatalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** A flat native rune stencil, using only the installed item's model.
 * No addon textures are bundled; generic chalk survives provider removal.
 */
public final class AddonChalkRuneRenderer implements BlockEntityRenderer<SchoolChalkInscriptionBlockEntity> {
    public AddonChalkRuneRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public void render(SchoolChalkInscriptionBlockEntity mark,float partialTick,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        if (mark.getLevel()==null || !mark.getBlockState().getValue(SchoolChalkInscriptionBlock.NATIVE_GLYPH)) return;
        var stack=AddonRuneCatalog.runeForSchool(mark.schoolId());
        if (stack.isEmpty()) return;
        pose.pushPose();
        pose.translate(.5,.014,.5);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.scale(1.25F,1.25F,.025F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack,ItemDisplayContext.FIXED,
                light,OverlayTexture.NO_OVERLAY,pose,buffers,mark.getLevel(),0);
        pose.popPose();
    }
}
