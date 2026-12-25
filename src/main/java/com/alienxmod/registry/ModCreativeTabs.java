package com.alienxmod.registry;

import com.alienxmod.AlienXMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AlienXMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ALIEN_X_TAB = CREATIVE_TABS.register(
            "alien_x_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.alienxmod"))
                    .icon(() -> new ItemStack(ModItems.CELESTIAL_CORE.get()))
                    .displayItems((params, output) -> output.accept(ModItems.CELESTIAL_CORE.get()))
                    .build()
    );

    private ModCreativeTabs() {}
}
