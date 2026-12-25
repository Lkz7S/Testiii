package com.alienxmod.client.screen;

import com.alienxmod.AlienXMod;
import com.alienxmod.ability.AbilityType;
import com.alienxmod.client.AlienXClientData;
import com.alienxmod.data.AlienXData;
import com.alienxmod.data.AlienXState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class AlienXHudOverlay implements LayeredDraw.Layer {
    public static final AlienXHudOverlay INSTANCE = new AlienXHudOverlay();

    private static final ResourceLocation ICON_COSMIC =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_cosmic.png");
    private static final ResourceLocation[] ABILITY_ICONS = {
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_vortex.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_telekinesis.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_rewind.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_duplication.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_rift.png")
    };

    private AlienXHudOverlay() {}

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        AlienXData data = AlienXClientData.getLocal();
        if (data == null || !data.isTransformed()) {
            return;
        }

        int screenW = graphics.guiWidth();
        int screenH = graphics.guiHeight();

        Component banner = data.getState() == AlienXState.DEBATING
                ? Component.translatable("hud.alienxmod.state.debating")
                : Component.translatable("hud.alienxmod.state.active")
                        .append(" (" + (data.getTransformTicksRemaining() / 20) + "s)");
        int textW = mc.font.width(banner);
        int pillW = textW + 26;
        int pillX = screenW / 2 - pillW / 2;

        graphics.fill(pillX, 6, pillX + pillW, 22, 0xCC04150E);
        graphics.renderOutline(pillX, 6, pillW, 16, 0xFF4BFF96);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(ICON_COSMIC, pillX + 3, 8, 12, 12, 0.0F, 0.0F, 64, 64, 64, 64);
        RenderSystem.disableBlend();
        graphics.drawString(mc.font, banner, pillX + 19, 10, 0xFF66FF9E, false);

        if (data.isImmortal()) {
            Component imm = Component.translatable("hud.alienxmod.immortal");
            graphics.drawCenteredString(mc.font, imm, screenW / 2, 25, 0xFF7BFFCD);
        }

        if (data.hasControl()) {
            AbilityType[] types = AbilityType.values();
            int slotSize = 26;
            int gap = 5;
            int totalW = types.length * slotSize + (types.length - 1) * gap;
            int startX = screenW / 2 - totalW / 2;
            int y = screenH - 70;

            for (int i = 0; i < types.length; i++) {
                AbilityType t = types[i];
                int x = startX + i * (slotSize + gap);
                int cd = data.getCooldown(t);
                boolean ready = cd <= 0;

                graphics.fill(x, y, x + slotSize, y + slotSize, ready ? 0xCC061E14 : 0xCC161822);
                graphics.renderOutline(x, y, slotSize, slotSize, ready ? 0xFF4BFF9E : 0xFF607085);

                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                if (!ready) {
                    RenderSystem.setShaderColor(0.5F, 0.5F, 0.58F, 0.8F);
                }
                graphics.blit(ABILITY_ICONS[i], x + 3, y + 3, 20, 20, 0.0F, 0.0F, 64, 64, 64, 64);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                RenderSystem.disableBlend();

                if (!ready) {
                    String sec = ((cd + 19) / 20) + "s";
                    graphics.drawCenteredString(mc.font, sec, x + slotSize / 2, y + 9, 0xFFFFEAEA);
                }
                graphics.drawCenteredString(mc.font, t.getDefaultKeyLabel(), x + slotSize / 2, y + slotSize + 1, ready ? 0xFFB8FFD8 : 0xFFA0A8B8);
            }

            // Dica discreta do menu radial
            graphics.drawString(mc.font, "[K]", startX + totalW + 6, y + 9, 0xFF7BFFCD, false);
        }
    }
}
