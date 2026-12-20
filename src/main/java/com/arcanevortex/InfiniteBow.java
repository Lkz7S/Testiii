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

/** Arcos sem municao e sem durabilidade, cada um com o seu poder (aplicado em ModEvents.onImpact). */
public class InfiniteBow extends BowItem {
    public enum Kind { VANSH, NEBULA, SKY_RIPPER, ANNIHILATION }
    private final Kind kind; private final double damage;

    public InfiniteBow(Kind kind, double damage) {
        super(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1));
        this.kind = kind; this.damage = damage;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (kind == Kind.VANSH && player.isShiftKeyDown()) {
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
        boolean full = power >= 1f;
        if (!level.isClientSide) {
            int n = (kind == Kind.ANNIHILATION && !full) ? 3 : 1;   // Annihilation: 3 raios no disparo normal
            for (int i = 0; i < n; i++) {
                AbstractArrow a = ((ArrowItem) Items.ARROW).createArrow(level, new ItemStack(Items.ARROW), player, stack);
                a.shootFromRotation(player, player.getXRot(), player.getYRot() + (n == 3 ? (i - 1) * 6f : 0f), 0f, power * 3f, 0f);
                a.setBaseDamage(damage);
                a.setCritArrow(full);
                a.pickup = AbstractArrow.Pickup.DISALLOWED;
                switch (kind) {
                    case VANSH -> {
                        a.addTag("av_kill");
                        int m = Util.getInt(stack, "bow_mode");
                        if (m == 1) a.addTag("av_lightning");
                        if (m == 2) a.addTag("av_explosion");
                    }
                    case NEBULA -> a.addTag(full ? "av_nebula_big" : "av_nebula");
                    case SKY_RIPPER -> a.addTag(full ? "av_hyper" : "av_octa");
                    case ANNIHILATION -> a.addTag(full ? "av_annih_big" : "av_annih");
                }
                level.addFreshEntity(a);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1f, 1f / (level.getRandom().nextFloat() * 0.4f + 1.2f) + power * 0.5f);
    }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
