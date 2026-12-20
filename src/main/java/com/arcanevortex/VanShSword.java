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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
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
    static int hsv(float h, float sat, float v) {
        float r = 0, g = 0, b = 0; h = (h - (float) Math.floor(h)) * 6f; int i = (int) h; float f = h - i;
        float p = v * (1 - sat), q = v * (1 - sat * f), t = v * (1 - sat * (1 - f));
        switch (i % 6) { case 0 -> { r = v; g = t; b = p; } case 1 -> { r = q; g = v; b = p; } case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; } case 4 -> { r = t; g = p; b = v; } default -> { r = v; g = p; b = q; } }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
    /** Gradiente que "anda" entre duas cores (animado pelo relogio, recalculado a cada frame do tooltip). */
    static MutableComponent grad(String s, int a, int b, boolean bold) {
        double now = System.currentTimeMillis();
        MutableComponent out = Component.empty();
        for (int i = 0; i < s.length(); i++) {
            float t = (float) (0.5 + 0.5 * Math.sin(i * 0.35 - now * 0.004));
            int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
            int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
            int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
            out.append(Component.literal(String.valueOf(s.charAt(i))).withStyle(Style.EMPTY.withColor(TextColor.fromRgb((r << 16) | (g << 8) | bl)).withBold(bold)));
        }
        return out;
    }
    /** Arco-iris animado; cada linha usa um deslocamento diferente pra nao ficar igual as outras. */
    static MutableComponent rainbow(String s, boolean bold, float off) {
        double now = System.currentTimeMillis();
        MutableComponent out = Component.empty();
        for (int i = 0; i < s.length(); i++) {
            float h = (float) (i * 0.03 + now * 0.0004 + off);
            out.append(Component.literal(String.valueOf(s.charAt(i))).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(hsv(h, 0.65f, 1f))).withBold(bold)));
        }
        return out;
    }
    static MutableComponent solid(String s, int rgb) { return Component.literal(s).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))); }

    @Override public Component getName(ItemStack stack) {
        return radiant ? rainbow("RADIANT SUN VAN SH", true, 0f) : grad("VAN SH [THESEUS]", 0xFF4FD8, 0xB040FF, true);
    }

    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(grad("Arcane Vortex - Equipment", 0x6A8CFF, 0xB8E0FF, false));
        if (radiant) {
            tip.add(rainbow("Zeus: Who knows how many stars it devoured... it ended up looking like this", false, 0.17f));
            tip.add(rainbow("Hades: I remember it made Nyx “bleed”", false, 0.34f));
            tip.add(rainbow("Perhaps it can now freely destroy galaxies, not just a single... star?", false, 0.51f));
            tip.add(rainbow("Yes, it is very simple to use, but has almost no defense — you'll just have to take it | [SHIFT] weakens attack intensity", false, 0.68f));
            tip.add(Component.empty());
            tip.add(rainbow("Sharpness kd了高伴，我军个@去虺g察虺", false, 0.85f));
            tip.add(rainbow("Looting 听R午灵这外FT奴一朴", false, 1.02f));
        } else {
            tip.add(grad("- Van Sh [Theseus] -> Remastered -", 0x4FC3FF, 0xA070FF, false));
            tip.add(grad("◆ A New Existence ◆", 0xC080FF, 0xFFFFFF, false));
            String[] l = {
                "[Left-Click] | Powerful health manipulation (health only) | Power: 1",
                "[Left-Click] + [SHIFT] | Stronger left-click to eliminate target | Power: 2",
                "[Right-Click] | Kill all entities within [Attack Range] radius | Power: 1.5",
                "[Right-Click] | Charge 1s then kill all entities within [Attack Range] radius | Power: 2",
                "[Right-Click] + [SHIFT] | Kill all entities within [Attack Range] | Power: 3",
                "[Right-Click] + [SHIFT] | Charge 1s then kill all entities within [Attack Range] | Power: 3.5",
                "[ALT] + [Left-Click] | Fire magic projectiles | Power: 0.5"};
            for (String x : l) tip.add(grad(x, 0x55FFD5, 0xFF66CC, false));
            tip.add(grad("Attack Range: 30", 0xFF66CC, 0xFFC0E8, false));
        }
    }

    // ---------- habilidades ----------
    // Van Sh: raios coloridos (uma cor por clique). Radiant Sun: sem efeitos, o mob some e so sai XP/drops.
    @Override public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof LivingEntity le) {
            if (!player.level().isClientSide && player.level() instanceof ServerLevel sl) {
                if (radiant) Util.killSilent(le, player);
                else { Vec3 at = le.position(); Util.kill(le, player); Util.coloredBolt(sl, at, Util.randomBoltColor(), false); }
            }
            return true;
        }
        return false;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl && !player.getCooldowns().isOnCooldown(this)) {
            boolean sneak = player.isShiftKeyDown();
            List<Vec3> spots = Util.killAroundList(player, radiant ? (sneak ? 30 : 400) : 30, radiant);
            if (!radiant) {
                if (sneak) Util.purpleStorm(sl, player, spots);
                else { int rgb = Util.randomBoltColor(); for (Vec3 p : spots.subList(0, Math.min(6, spots.size()))) Util.coloredBolt(sl, p, rgb, false); }
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        player.startUsingItem(hand);   // segurar o botao direito = defesa estilo 1.8
        return InteractionResultHolder.consume(stack);
    }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BLOCK; }
    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }

    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 1_000_000f; }
    @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return true; }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
