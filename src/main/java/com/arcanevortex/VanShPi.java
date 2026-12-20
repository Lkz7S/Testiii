package com.arcanevortex;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class VanShPi extends Item {
    public VanShPi() {
        super(new Item.Properties().rarity(Rarity.EPIC).food(new FoodProperties.Builder().nutrition(20).saturationModifier(2f).alwaysEdible().build()));
    }
    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack r = super.finishUsingItem(stack, level, entity);
        if (entity instanceof Player p && !level.isClientSide) {
            p.getFoodData().setFoodLevel(20);
            p.getFoodData().setSaturation(20f);
            p.heal(p.getMaxHealth());
            p.getCooldowns().addCooldown(this, 20);
        }
        return r;
    }
}
