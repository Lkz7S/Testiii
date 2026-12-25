package com.alienxmod.client.render;

import com.alienxmod.AlienXMod;
import com.alienxmod.entity.TemporalPulseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class TemporalPulseRenderer extends EntityRenderer<TemporalPulseEntity> {
    private static final ResourceLocation TEMPORAL_SPHERE =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/temporal_sphere.png");

    public TemporalPulseRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            TemporalPulseEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        float t = entity.tickCount + partialTick;
        float progress = Math.min(1.0F, t / TemporalPulseEntity.MAX_LIFE_TICKS);
        float size = 1.2F + progress * 9.5F;
        int alpha = Math.max(0, (int) ((1.0F - progress * progress) * 215.0F));
        if (alpha <= 0) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.0, 0.2, 0.0);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-t * 6.0F));

        float half = size * 0.5F;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEMPORAL_SPHERE));
        vc.addVertex(mat, -half, -half, 0.0F).setColor(255, 255, 255, alpha).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, half, -half, 0.0F).setColor(255, 255, 255, alpha).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, half, half, 0.0F).setColor(255, 255, 255, alpha).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, -half, half, 0.0F).setColor(255, 255, 255, alpha).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(TemporalPulseEntity entity) {
        return TEMPORAL_SPHERE;
    }
}
