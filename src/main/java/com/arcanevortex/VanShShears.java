package com.arcanevortex;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;

public class VanShShears extends ShearsItem {
    public VanShShears() {
        super(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1).component(DataComponents.TOOL, ShearsItem.createToolProperties()));
    }
    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 1_000_000f; }
    @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return true; }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
