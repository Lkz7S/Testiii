package com.arcanevortex;

import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;

public class VanShShovel extends ShovelItem {
    public VanShShovel() {
        super(ModTier.INFINITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
            .attributes(DiggerItem.createAttributes(ModTier.INFINITE, 127f, -2.0f)));
    }
    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 1_000_000f; }
    @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return true; }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
