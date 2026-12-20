package com.arcanevortex;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterNamedRenderTypesEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import java.io.IOException;

@EventBusSubscriber(modid = ArcaneVortex.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientRender {
    @EventBusSubscriber(modid = ArcaneVortex.MODID, value = Dist.CLIENT)
    public static class Frame {
        @SubscribeEvent public static void onFrame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre e) { ModRenderTypes.updateUniforms(); }
    }

    @SubscribeEvent public static void shaders(RegisterShadersEvent e) throws IOException {
        e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "cosmic"), DefaultVertexFormat.NEW_ENTITY),
            s -> ModRenderTypes.cosmicShader = s);
    }
    @SubscribeEvent public static void renderTypes(RegisterNamedRenderTypesEvent e) {
        e.register(ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "cosmic"), RenderType.cutout(), ModRenderTypes.COSMIC, ModRenderTypes.COSMIC);
    }
}
