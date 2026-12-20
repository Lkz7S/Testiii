package com.arcanevortex;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public enum ModTier implements Tier {
    INFINITE(0, 1000000f, 0f),      // sem durabilidade
    ARCANE_III(4579, 19.2f, 4f),    // referencia 500
    APOCALYPSE(4813, 20.1f, 4f),    // referencia 715
    ANNIVIRE(4813, 20.1f, 4f);

    private final int uses; private final float speed, damage;
    ModTier(int uses, float speed, float damage) { this.uses = uses; this.speed = speed; this.damage = damage; }
    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return damage; }
    @Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
    @Override public int getEnchantmentValue() { return 30; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
}
