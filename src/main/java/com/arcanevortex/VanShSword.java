package com.arcanevortex;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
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
import java.util.List;

/** Van Sh [Theseus] e Radiant Sun Van Sh. */
public class VanShSword extends SwordItem {
    private final boolean radiant;

    private static ItemAttributeModifiers attrs(boolean radiant) {
        // Dano exibido igual ao original: infinito (Van Sh) e 2.7222256773106231E40 (Radiant Sun). O dano real e matar o alvo.
        double dmg = radiant ? 2.7222256773106231E40 : Double.POSITIVE_INFINITY;
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, dmg, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "sword_entity_reach"), 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "sword_block_reach"), 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build();
    }

    public VanShSword(boolean radiant) {
        super(ModTier.INFINITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(attrs(radiant)));
        this.radiant = radiant;
    }

    // ---------- texto colorido ----------
    static MutableComponent grad(String s, int a, int b, boolean bold) {
        MutableComponent out = Component.empty();
        int n = Math.max(1, s.length() - 1);
        for (int i = 0; i < s.length(); i++) {
            float t = (float) i / n;
            int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
            int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
            int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
            out.append(Component.literal(String.valueOf(s.charAt(i))).withStyle(Style.EMPTY.withColor(TextColor.fromRgb((r << 16) | (g << 8) | bl)).withBold(bold)));
        }
        return out;
    }
    static MutableComponent solid(String s, int rgb) { return Component.literal(s).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))); }

    @Override public Component getName(ItemStack stack) {
        return radiant ? grad("RADIANT SUN VAN SH", 0xFF9A3C, 0xFF4FA3, true) : grad("VAN SH [THESEUS]", 0xFF4FD8, 0xB040FF, true);
    }

    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(solid("Arcane Vortex - Equipment", 0x6A8CFF));
        if (radiant) {
            tip.add(grad("Zeus: Who knows how many stars it devoured... it ended up looking like this", 0x7A8CFF, 0xFFD060, false));
            tip.add(grad("Hades: I remember it made Nyx “bleed”", 0xFF7AA0, 0x9A7CFF, false));
            tip.add(grad("Perhaps it can now freely destroy galaxies, not just a single... star?", 0x7AFFB0, 0xFFE066, false));
            tip.add(grad("Yes, it is very simple to use, but has almost no defense — you'll just have to take it | [SHIFT] weakens attack intensity", 0xB07CFF, 0xFFC04D, false));
            tip.add(Component.empty());
            tip.add(grad("Sharpness kd了高伴，我军个@去虺g察虺", 0xFF8A4D, 0xFF4F9F, false));
            tip.add(grad("Looting 听R午灵这外FT奴一朴", 0x4DFFB0, 0x4D9FFF, false));
        } else {
            tip.add(solid("- Van Sh [Theseus] -> Remastered -", 0x4FC3FF));
            tip.add(solid("◆ A New Existence ◆", 0xC080FF));
            String[] l = {
                "[Left-Click] | Powerful health manipulation (health only) | Power: 1",
                "[Left-Click] + [SHIFT] | Stronger left-click to eliminate target | Power: 2",
                "[Right-Click] | Kill all entities within [Attack Range] radius | Power: 1.5",
                "[Right-Click] | Charge 1s then kill all entities within [Attack Range] radius | Power: 2",
                "[Right-Click] + [SHIFT] | Kill all entities within [Attack Range] | Power: 3",
                "[Right-Click] + [SHIFT] | Charge 1s then kill all entities within [Attack Range] | Power: 3.5",
                "[ALT] + [Left-Click] | Fire magic projectiles | Power: 0.5"};
            for (String x : l) tip.add(grad(x, 0x55FFD5, 0xFF66CC, false));
            tip.add(solid("Attack Range: 30", 0xFF66CC));
        }
    }

    // ---------- habilidades ----------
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
            int n = Util.killAround(player, radiant ? 400 : 30);
            if (n > 0 || player.isShiftKeyDown()) Util.bolt(level, player.position());
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 1_000_000f; }
    @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return true; }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
