package com.alienxmod.client.screen;

import com.alienxmod.ability.AbilityType;
import com.alienxmod.client.AlienXClientData;
import com.alienxmod.data.AlienXData;
import com.alienxmod.data.AlienXState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;

public final class AlienXHudOverlay implements LayeredDraw.Layer {
    public static final AlienXHudOverlay INSTANCE = new AlienXHudOverlay();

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
        graphics.drawCenteredString(mc.font, banner, screenW / 2, 10, 0xFF5AFF84);

        if (data.hasControl()) {
            AbilityType[] types = AbilityType.values();
            int boxW = 36;
            int gap = 4;
            int totalW = types.length * boxW + (types.length - 1) * gap;
            int startX = screenW / 2 - totalW / 2;
            int y = screenH - 58;

            for (int i = 0; i < types.length; i++) {
                AbilityType t = types[i];
                int x = startX + i * (boxW + gap);
                int cd = data.getCooldown(t);
                boolean ready = cd <= 0;

                graphics.fill(x, y, x + boxW, y + 18, ready ? 0xCC061E0E : 0xCC161822);
                graphics.renderOutline(x, y, boxW, 18, ready ? 0xFF4BFF7E : 0xFF607085);

                String text = ready ? "[" + t.getDefaultKeyLabel() + "]" : ((cd + 19) / 20) + "s";
                graphics.drawCenteredString(mc.font, text, x + boxW / 2, y + 5, ready ? 0xFFB8FFD0 : 0xFFC0C8D8);
            }
        }
    }
}
