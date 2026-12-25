package com.alienxmod.client.render;

import com.alienxmod.entity.GravityVortexEntity;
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

public class GravityVortexRenderer extends EntityRenderer<GravityVortexEntity> {
    public GravityVortexRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            GravityVortexEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        float t = entity.tickCount + partialTick;
        poseStack.pushPose();
        poseStack.translate(0.0, 0.4, 0.0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(t * 7.0F));
        float scale = 1.6F + 0.18F * (float) Math.sin(t * 0.25F);
        poseStack.scale(scale, scale, scale);

        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        VertexConsumer vc = buffer.getBuffer(
                RenderType.energySwirl(AlienXEmissiveLayer.STARFIELD_TEXTURE, (t * 0.02F) % 1.0F, (t * 0.015F) % 1.0F)
        );
        vertex(vc, pose, mat, -0.8F, -0.8F, 0.0F, 0.0F, 0.0F, 130, 220, 255, 220);
        vertex(vc, pose, mat, 0.8F, -0.8F, 0.0F, 1.0F, 0.0F, 60, 255, 130, 220);
        vertex(vc, pose, mat, 0.8F, 0.8F, 0.0F, 1.0F, 1.0F, 130, 220, 255, 220);
        vertex(vc, pose, mat, -0.8F, 0.8F, 0.0F, 0.0F, 1.0F, 60, 255, 130, 220);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void vertex(
            VertexConsumer vc, PoseStack.Pose pose, Matrix4f mat,
            float x, float y, float z, float u, float v, int r, int g, int b, int a
    ) {
        vc.addVertex(mat, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(GravityVortexEntity entity) {
        return AlienXEmissiveLayer.STARFIELD_TEXTURE;
    }
}
