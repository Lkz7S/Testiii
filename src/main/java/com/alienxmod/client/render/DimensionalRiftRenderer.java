package com.alienxmod.client.render;

import com.alienxmod.AlienXMod;
import com.alienxmod.entity.DimensionalRiftEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class DimensionalRiftRenderer extends EntityRenderer<DimensionalRiftEntity> {
    private static final ResourceLocation RIFT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/dimensional_rift.png");
    private static final ResourceLocation RADIAL_GLOW =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/radial_glow.png");

    public DimensionalRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            DimensionalRiftEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        float t = entity.tickCount + partialTick;
        float life = DimensionalRiftEntity.MAX_LIFE_TICKS;
        float open = Math.min(1.0F, t / 6.0F);
        float close = t > life - 12.0F ? Math.max(0.0F, (life - t) / 12.0F) : 1.0F;
        float factor = open * close;

        poseStack.pushPose();
        poseStack.translate(0.0, 1.25, 0.0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

        // Brilho violeta suave atras da fenda
        drawQuad(buffer, poseStack, RADIAL_GLOW, 2.2F * factor, 3.0F * factor, 180, 95, 255, (int) (130 * factor));
        // Fenda vertical
        float wobble = 1.0F + 0.08F * (float) Math.sin(t * 0.7F);
        poseStack.pushPose();
        poseStack.translate(0.0, 0.0, 0.02);
        drawQuad(buffer, poseStack, RIFT_TEXTURE, 1.35F * factor * wobble, 2.9F * factor, 255, 255, 255, (int) (255 * factor));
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
        vc.addVertex(mat, -hw, -hh, 0.0F).setColor(r, g, b, a).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, hw, -hh, 0.0F).setColor(r, g, b, a).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, hw, hh, 0.0F).setColor(r, g, b, a).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, -hw, hh, 0.0F).setColor(r, g, b, a).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(DimensionalRiftEntity entity) {
        return RIFT_TEXTURE;
    }
}
