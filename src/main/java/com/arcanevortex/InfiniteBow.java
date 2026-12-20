package com.arcanevortex;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** Arco sem municao e sem durabilidade. mode: 0 = normal; no Van Sh Bow, agachado + direito troca (normal / raio / explosao). */
public class InfiniteBow extends BowItem {
    private final double damage; private final boolean vanSh;

    public InfiniteBow(double damage, boolean vanSh) {
        super(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1));
        this.damage = damage; this.vanSh = vanSh;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (vanSh && player.isShiftKeyDown()) {
            int m = (Util.getInt(stack, "bow_mode") + 1) % 3;
            Util.setInt(stack, "bow_mode", m);
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.arcanevortex.bow_mode", new String[]{"Van Sh", "Lightning", "Explosion"}[m]), true);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
    @Override public void releaseUsing(ItemStack stack, Level level, LivingEntity shooter, int timeLeft) {
        if (!(shooter instanceof Player player)) return;
        float power = BowItem.getPowerForTime(72000 - timeLeft);
        if (power < 0.1f) return;
        if (!level.isClientSide) {
            AbstractArrow a = ((ArrowItem) Items.ARROW).createArrow(level, new ItemStack(Items.ARROW), player, stack);
            a.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, power * 3f, 0f);
            a.setBaseDamage(damage);
            a.setCritArrow(power >= 1f);
            a.pickup = AbstractArrow.Pickup.DISALLOWED;
            if (vanSh) {
                a.addTag("av_kill");
                int m = Util.getInt(stack, "bow_mode");
                if (m == 1) a.addTag("av_lightning");
                if (m == 2) a.addTag("av_explosion");
            }
            level.addFreshEntity(a);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1f, 1f / (level.getRandom().nextFloat() * 0.4f + 1.2f) + power * 0.5f);
    }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
