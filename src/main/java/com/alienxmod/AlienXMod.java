package com.alienxmod;

import com.alienxmod.client.AlienXClientInit;
import com.alienxmod.config.AlienXConfig;
import com.alienxmod.event.ModCommonEvents;
import com.alienxmod.event.ModEntityAttributes;
import com.alienxmod.network.ModNetwork;
import com.alienxmod.registry.ModAttachments;
import com.alienxmod.registry.ModCreativeTabs;
import com.alienxmod.registry.ModEntities;
import com.alienxmod.registry.ModItems;
import com.alienxmod.registry.ModParticles;
import com.alienxmod.registry.ModSounds;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AlienXMod.MOD_ID)
public class AlienXMod {
    public static final String MOD_ID = "alienxmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public AlienXMod(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
        ModParticles.PARTICLES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, AlienXConfig.SPEC);

        modEventBus.addListener(ModNetwork::register);
        modEventBus.addListener(ModEntityAttributes::registerAttributes);

        NeoForge.EVENT_BUS.register(ModCommonEvents.class);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            AlienXClientInit.init(modEventBus);
        }

        LOGGER.info("Alien X Mod initialized for NeoForge 1.21.1");
    }
}
