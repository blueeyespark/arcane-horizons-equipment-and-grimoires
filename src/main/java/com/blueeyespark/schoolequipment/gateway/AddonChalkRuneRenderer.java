package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.AddonRuneCatalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Flat symbol-only native stencil, without the rune tablet. */
public final class AddonChalkRuneRenderer implements BlockEntityRenderer<SchoolChalkInscriptionBlockEntity> {
    public AddonChalkRuneRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public void render(SchoolChalkInscriptionBlockEntity mark,float partialTick,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        if (mark.getLevel()==null || !mark.getBlockState().getValue(SchoolChalkInscriptionBlock.NATIVE_GLYPH)) return;
        var stack=AddonRuneCatalog.runeForSchool(mark.schoolId());
        if (stack.isEmpty()) return;
        var glyph=NativeRuneGlyphs.glyph(stack);
        if(glyph.empty())return;
        pose.pushPose();
        pose.translate(.5,.014,.5);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        NativeRuneGlyphs.draw(glyph,pose,buffers,light,.75F);
        pose.popPose();
    }
}
