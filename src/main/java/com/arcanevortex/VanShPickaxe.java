package com.arcanevortex;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Agachado + clique direito alterna o modo de mineracao: 1, 3, 5, 7 ou 9 blocos de lado. */
public class VanShPickaxe extends PickaxeItem {
    static final int[] RANGES = {1, 3, 5, 7, 9};

    public VanShPickaxe() {
        super(ModTier.INFINITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
            .attributes(DiggerItem.createAttributes(ModTier.INFINITE, 127f, -2.4f)));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            int m = (Util.getInt(stack, "MiningMode") + 1) % RANGES.length;
            Util.setInt(stack, "MiningMode", m);
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.arcanevortex.mining_mode", RANGES[m] + "x" + RANGES[m] + "x" + RANGES[m]), true);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }
    @Override public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        if (player.level() instanceof ServerLevel level) {
            int r = (RANGES[Util.getInt(stack, "MiningMode") % RANGES.length] - 1) / 2;
            if (r > 0) for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -r, -r), pos.offset(r, r, r))) {
                if (p.equals(pos)) continue;
                BlockState s = level.getBlockState(p);
                if (!s.isAir() && s.getDestroySpeed(level, p) >= 0) level.destroyBlock(p.immutable(), true, player);
            }
        }
        return false;
    }
    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 1_000_000f; }
    @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return true; }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
