package com.alienxmod.client;

import com.alienxmod.AlienXMod;
import com.alienxmod.ability.AbilityType;
import com.alienxmod.client.model.AlienXModel;
import com.alienxmod.client.particle.StarMoteParticle;
import com.alienxmod.client.particle.VoidRingParticle;
import com.alienxmod.client.render.AlienXCloneRenderer;
import com.alienxmod.client.render.AlienXPlayerRenderer;
import com.alienxmod.client.render.GravityVortexRenderer;
import com.alienxmod.client.screen.AlienXHudOverlay;
import com.alienxmod.client.screen.DebateScreen;
import com.alienxmod.network.ModNetwork;
import com.alienxmod.network.TriggerAbilityPayload;
import com.alienxmod.registry.ModEntities;
import com.alienxmod.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public final class AlienXClientInit {
    public static void init(IEventBus modEventBus) {
        ModNetwork.setClientHandlers(
                payload -> AlienXClientData.update(payload.playerUuid(), payload.data()),
                payload -> Minecraft.getInstance().setScreen(
                        new DebateScreen(payload.round(), payload.serenaTrust(), payload.bellicusTrust())
                )
        );

        modEventBus.addListener(AlienXClientInit::registerKeyMappings);
        modEventBus.addListener(AlienXClientInit::registerLayers);
        modEventBus.addListener(AlienXClientInit::registerRenderers);
        modEventBus.addListener(AlienXClientInit::registerParticles);
        modEventBus.addListener(AlienXClientInit::registerGuiLayers);

        NeoForge.EVENT_BUS.addListener(AlienXClientInit::onClientTick);
        NeoForge.EVENT_BUS.addListener(AlienXClientInit::onRenderPlayerPre);
        NeoForge.EVENT_BUS.addListener(AlienXClientInit::onClientLogout);
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        for (var mapping : AlienXKeybinds.ALL) {
            event.register(mapping);
        }
    }

    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AlienXModel.LAYER_LOCATION, AlienXModel::createBodyLayer);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ALIEN_X_CLONE.get(), AlienXCloneRenderer::new);
        event.registerEntityRenderer(ModEntities.GRAVITY_VORTEX.get(), GravityVortexRenderer::new);
    }

    private static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.STAR_MOTE.get(), StarMoteParticle.Provider::new);
        event.registerSpriteSet(ModParticles.VOID_RING.get(), VoidRingParticle.Provider::new);
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "hud_overlay"),
                AlienXHudOverlay.INSTANCE
        );
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        var data = AlienXClientData.getLocal();
        if (data == null || !data.hasControl()) {
            // Consome pressionamentos pendentes para não disparar ao transformar
            for (var mapping : AlienXKeybinds.ALL) {
                while (mapping.consumeClick()) {
                    // descartar
                }
            }
            return;
        }
        for (AbilityType type : AbilityType.values()) {
            while (AlienXKeybinds.forAbility(type).consumeClick()) {
                PacketDistributor.sendToServer(new TriggerAbilityPayload(type.ordinal()));
            }
        }
    }

    private static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (event.getEntity() instanceof AbstractClientPlayer player
                && AlienXClientData.isTransformed(player.getUUID())) {
            event.setCanceled(true);
            AlienXPlayerRenderer.render(
                    player,
                    event.getPoseStack(),
                    event.getMultiBufferSource(),
                    event.getPackedLight(),
                    event.getPartialTick()
            );
        }
    }

    private static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        AlienXClientData.clear();
    }

    private AlienXClientInit() {}
}
