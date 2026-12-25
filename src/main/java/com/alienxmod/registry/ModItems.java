package com.alienxmod.registry;

import com.alienxmod.AlienXMod;
import com.alienxmod.item.CelestialCoreItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AlienXMod.MOD_ID);

    public static final DeferredItem<CelestialCoreItem> CELESTIAL_CORE = ITEMS.register(
            "celestial_core",
            () -> new CelestialCoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant())
    );

    private ModItems() {}
}
