package com.arcanevortex;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Van Sh [Theseus] e Radiant Sun. Clique esquerdo mata; clique direito mata em area; agachado + direito mata o alvo na mira. */
public class VanShSword extends SwordItem {
    private final boolean radiant;

    private static ItemAttributeModifiers attrs(boolean radiant) {
        var b = ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 2047.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (radiant) {
            b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "radiant_entity_reach"), 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            b.add(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "radiant_block_reach"), 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        return b.build();
    }

    public VanShSword(boolean radiant) {
        super(ModTier.INFINITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(attrs(radiant)));
        this.radiant = radiant;
    }

    @Override public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof LivingEntity le) {
            if (!player.level().isClientSide) { Util.kill(le, player); Util.bolt(player.level(), le.position()); }
            return true;
        }
        return false;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                Entity t = Util.target(player, 64);
                if (t != null) { Util.kill(t, player); Util.bolt(level, t.position()); }
            } else {
                int n = Util.killAround(player, radiant ? 400 : 128);
                if (n > 0) Util.bolt(level, player.position());
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 1_000_000f; }
    @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return true; }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
