package com.arcanevortex;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(ArcaneVortex.MODID)
public class ArcaneVortex {
    public static final String MODID = "arcanevortex";

    public ArcaneVortex(IEventBus bus) {
        ModItems.ARMOR.register(bus);
        ModItems.ITEMS.register(bus);
        ModTabs.TABS.register(bus);
        NeoForge.EVENT_BUS.register(ModEvents.class);
    }
}
