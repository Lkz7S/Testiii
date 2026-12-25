package com.alienxmod.client.render;

import com.alienxmod.client.model.AlienXModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public final class AlienXPlayerRenderer {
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

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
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

    private AlienXPlayerRenderer() {}
}
