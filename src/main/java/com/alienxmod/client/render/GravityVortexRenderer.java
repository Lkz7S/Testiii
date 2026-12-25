package com.alienxmod.client.render;

import com.alienxmod.AlienXMod;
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
    private static final ResourceLocation EVENT_HORIZON =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/event_horizon.png");
    private static final ResourceLocation ACCRETION_DISK =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/accretion_disk.png");
    private static final ResourceLocation BLACK_HOLE_ARC =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/black_hole_arc.png");
    private static final ResourceLocation RADIAL_GLOW =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/radial_glow.png");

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
        float appear = Math.min(1.0F, t / 10.0F);
        float vanish = entity.tickCount > 88 ? Math.max(0.0F, (100.0F - t) / 12.0F) : 1.0F;
        float pulse = 1.0F + 0.08F * (float) Math.sin(t * 0.28F);
        float scale = appear * vanish * pulse;

        poseStack.pushPose();
        poseStack.translate(0.0, 0.65, 0.0);

        // 1. Halo luminoso externo (billboard)
        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        float glowS = 3.2F * scale;
        drawQuad(buffer, poseStack, RADIAL_GLOW, glowS, glowS, 255, 165, 70, (int) (135 * appear * vanish));

        // 2. Arco gravitacional relativistico dourado (billboard)
        float arcS = 2.15F * scale;
        poseStack.pushPose();
        poseStack.translate(0.0, 0.14 * scale, -0.04);
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(t * 0.05F) * 8.0F));
        drawQuad(buffer, poseStack, BLACK_HOLE_ARC, arcS, arcS, 255, 235, 185, (int) (230 * appear * vanish));
        poseStack.popPose();

        // 3. Horizonte de eventos (nucleo negro com anel de fotons)
        float coreS = 1.35F * scale;
        drawQuad(buffer, poseStack, EVENT_HORIZON, coreS, coreS, 255, 255, 255, (int) (255 * appear * vanish));
        poseStack.popPose();

        // 4. Disco de acrecao inclinado em 3D girando rapidamente
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(14.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(78.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(t * 9.5F));
        float diskS = 3.4F * scale;
        drawQuad(buffer, poseStack, ACCRETION_DISK, diskS, diskS, 255, 225, 175, (int) (235 * appear * vanish));
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void drawQuad(
            MultiBufferSource buffer, PoseStack poseStack, ResourceLocation texture,
            float w, float h, int r, int g, int b, int a
    ) {
        if (a <= 0) {
            return;
        }
        float hw = w * 0.5F;
        float hh = h * 0.5F;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(texture));
        vertex(vc, pose, mat, -hw, -hh, 0.0F, 0.0F, 1.0F, r, g, b, a);
        vertex(vc, pose, mat, hw, -hh, 0.0F, 1.0F, 1.0F, r, g, b, a);
        vertex(vc, pose, mat, hw, hh, 0.0F, 1.0F, 0.0F, r, g, b, a);
        vertex(vc, pose, mat, -hw, hh, 0.0F, 0.0F, 0.0F, r, g, b, a);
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
        return EVENT_HORIZON;
    }
}
