package com.arcanevortex;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.Util;

/** Render type do shader cosmico (so cliente). Estende RenderType apenas para acessar os 'shards' protegidos. */
public class ModRenderTypes extends RenderType {
    public static ShaderInstance cosmicShader;

    /** Chamado a cada frame: manda tempo e direcao da camera pro shader. */
    public static void updateUniforms() {
        if (cosmicShader == null) return;
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        var t = cosmicShader.getUniform("time"); if (t != null) t.set((float) ((Util.getMillis() / 50.0) % 100000.0));
        var y = cosmicShader.getUniform("yaw"); if (y != null) y.set((float) Math.toRadians(cam.getYRot()));
        var p = cosmicShader.getUniform("pitch"); if (p != null) p.set((float) Math.toRadians(cam.getXRot()));
    }

    private ModRenderTypes() { super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {}); }

    public static final RenderType COSMIC = RenderType.create("arcanevortex_cosmic", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, false,
        RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(() -> cosmicShader))
            .setTextureState(RenderStateShard.MultiTextureStateShard.builder()
                .add(TextureAtlas.LOCATION_BLOCKS, false, false)
                .add(ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "textures/misc/cosmic_atlas.png"), true, false)
                .build())
            .setTransparencyState(NO_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(NO_LIGHTMAP)
            .setOverlayState(NO_OVERLAY)
            .createCompositeState(true));
}
