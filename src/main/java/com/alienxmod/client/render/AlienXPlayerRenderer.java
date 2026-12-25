package com.alienxmod.client.render;

import com.alienxmod.AlienXMod;
import com.alienxmod.client.model.AlienXModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class AlienXPlayerRenderer {
    private static final ResourceLocation RADIAL_GLOW =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/radial_glow.png");
    private static final ResourceLocation COSMIC_ORB =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/cosmic_orb.png");

    private static AlienXModel<AbstractClientPlayer> cachedModel;

    public static void render(
            AbstractClientPlayer player,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            float partialTick
    ) {
        if (cachedModel == null) {
            cachedModel = new AlienXModel<>(
                    Minecraft.getInstance().getEntityModels().bakeLayer(AlienXModel.LAYER_LOCATION)
            );
        }

        float ageInTicks = player.tickCount + partialTick;
        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
        float netHeadYaw = Mth.wrapDegrees(headYaw - bodyYaw);
        float headPitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());
        float limbSwing = player.walkAnimation.position(partialTick);
        float limbSwingAmount = player.walkAnimation.speed(partialTick);

        boolean flying = player.getAbilities().flying;
        double dx = player.getX() - player.xo;
        double dz = player.getZ() - player.zo;
        float horizSpeed = (float) Math.sqrt(dx * dx + dz * dz);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));

        // Voo dinamico: flutuacao suave e inclinacao proporcional a velocidade
        if (flying) {
            float bob = Mth.sin(ageInTicks * 0.14F) * 0.08F;
            float forwardTilt = Mth.clamp(horizSpeed * 110.0F, 0.0F, 34.0F);
            poseStack.translate(0.0F, bob + 0.1F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-forwardTilt));
        }

        // Aura cosmica emissiva atras do corpo
        renderCosmicAura(poseStack, buffer, ageInTicks, flying);

        poseStack.scale(-0.9375F, -0.9375F, 0.9375F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        cachedModel.attackTime = player.getAttackAnim(partialTick);
        cachedModel.crouching = player.isCrouching();
        cachedModel.young = false;
        cachedModel.prepareMobModel(player, limbSwing, limbSwingAmount, partialTick);
        cachedModel.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        VertexConsumer baseConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(AlienXEmissiveLayer.BASE_TEXTURE));
        cachedModel.renderToBuffer(poseStack, baseConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        AlienXEmissiveLayer.renderCosmicPasses(
                cachedModel, poseStack, buffer, ageInTicks, AlienXEmissiveLayer.PLAYER_EMISSIVE_TEXTURE
        );

        poseStack.popPose();
    }

    private static void renderCosmicAura(
            PoseStack poseStack, MultiBufferSource buffer, float ageInTicks, boolean flying
    ) {
        float pulse = 1.0F + 0.1F * Mth.sin(ageInTicks * 0.12F);
        int haloAlpha = flying ? 75 : 40;
        float haloSize = (flying ? 2.25F : 1.85F) * pulse;

        poseStack.pushPose();
        poseStack.translate(0.0, 0.95, 0.24);
        drawFlatQuad(buffer, poseStack, RADIAL_GLOW, haloSize, haloSize, 85, 255, 190, haloAlpha);
        poseStack.pushPose();
        poseStack.translate(0.0, 0.0, 0.03);
        poseStack.mulPose(Axis.ZP.rotationDegrees(ageInTicks * 1.4F));
        drawFlatQuad(buffer, poseStack, COSMIC_ORB, haloSize * 0.72F, haloSize * 0.72F, 120, 255, 210, flying ? 85 : 42);
        poseStack.popPose();
        poseStack.popPose();
    }

    private static void drawFlatQuad(
            MultiBufferSource buffer, PoseStack poseStack, ResourceLocation texture,
            float w, float h, int r, int g, int b, int a
    ) {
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

    private AlienXPlayerRenderer() {}
}
