package com.arcanevortex;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** Dano verdadeiro a cada golpe; a cada 15 golpes abre um buraco negro que puxa e fere. */
public class BlackMeteorSword extends SwordItem {
    public BlackMeteorSword() {
        super(ModTier.ARCANE_III, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
            .attributes(SwordItem.createAttributes(ModTier.ARCANE_III, 495, -2.4f)));
    }
    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) {
            target.invulnerableTime = 0;
            target.hurt(attacker.damageSources().genericKill(), 500f);
            int n = Util.getInt(stack, "AttackCount") + 1;
            if (n >= 15) { n = 0; BlackHole.spawn(attacker, target.position()); }
            Util.setInt(stack, "AttackCount", n);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);   // defesa estilo 1.8
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BLOCK; }
    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
