package com.alienxmod.client.render;

import com.alienxmod.AlienXMod;
import com.alienxmod.client.model.AlienXModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class AlienXEmissiveLayer<T extends LivingEntity> extends RenderLayer<T, AlienXModel<T>> {
    public static final ResourceLocation BASE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/alien_x.png");
    public static final ResourceLocation STARFIELD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/alien_x_starfield.png");
    public static final ResourceLocation PLAYER_EMISSIVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/alien_x_emissive.png");
    public static final ResourceLocation CLONE_EMISSIVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/entity/alien_x_clone_emissive.png");

    private static final int STARFIELD_TINT_ARGB = 0xFF7FA3DB;

    private final ResourceLocation emissiveTexture;

    public AlienXEmissiveLayer(RenderLayerParent<T, AlienXModel<T>> parent, ResourceLocation emissiveTexture) {
        super(parent);
        this.emissiveTexture = emissiveTexture;
    }

    @Override
    public void render(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        if (entity.isInvisible()) {
            return;
        }
        renderCosmicPasses(this.getParentModel(), poseStack, buffer, ageInTicks, this.emissiveTexture);
    }

    public static <E extends LivingEntity> void renderCosmicPasses(
            AlienXModel<E> model,
            PoseStack poseStack,
            MultiBufferSource buffer,
            float ageInTicks,
            ResourceLocation emissiveTexture
    ) {
        float uOffset = (ageInTicks * 0.0045F) % 1.0F;
        float vOffset = (ageInTicks * 0.0028F) % 1.0F;
        VertexConsumer starfieldConsumer = buffer.getBuffer(
                RenderType.energySwirl(STARFIELD_TEXTURE, uOffset, vOffset)
        );
        model.renderToBuffer(
                poseStack,
                starfieldConsumer,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                STARFIELD_TINT_ARGB
        );

        float pulse = 0.86F + 0.14F * Mth.sin(ageInTicks * 0.11F);
        int alpha = Mth.clamp(Math.round(pulse * 255.0F), 0, 255);
        int emissiveColor = (alpha << 24) | 0x00FFFFFF;

        VertexConsumer emissiveConsumer = buffer.getBuffer(
                RenderType.entityTranslucentEmissive(emissiveTexture)
        );
        model.renderToBuffer(
                poseStack,
                emissiveConsumer,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                emissiveColor
        );
    }
}
