package com.alienxmod.client.screen;

import com.alienxmod.AlienXMod;
import com.alienxmod.ability.AbilityType;
import com.alienxmod.client.AlienXClientData;
import com.alienxmod.data.AlienXData;
import com.alienxmod.network.RevertTransformPayload;
import com.alienxmod.network.TriggerAbilityPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class RadialMenuScreen extends Screen {
    private static final ResourceLocation BACKDROP =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/cosmos_backdrop.png");
    private static final ResourceLocation CENTER_ICON =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_cosmic.png");
    private static final ResourceLocation ICON_REVERT =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_revert.png");

    private static final ResourceLocation[] ABILITY_ICONS = {
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_vortex.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_telekinesis.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_rewind.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_duplication.png"),
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/icon_rift.png")
    };

    private static final int SLOT_COUNT = 6;
    private static final int RING_RADIUS = 82;
    private static final int ICON_SIZE = 34;

    private int hoveredSlot = -1;

    public RadialMenuScreen() {
        super(Component.translatable("screen.alienxmod.radial.title"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Fundo cosmico sutil
        graphics.fill(0, 0, this.width, this.height, 0xA802050D);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.32F);
        int bgSize = 256;
        graphics.blit(BACKDROP, cx - bgSize / 2, cy - bgSize / 2, bgSize, bgSize, 0.0F, 0.0F, 128, 128, 128, 128);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        AlienXData data = AlienXClientData.getLocal();
        hoveredSlot = findHoveredSlot(cx, cy, mouseX, mouseY);

        // Titulo superior
        graphics.drawCenteredString(this.font, this.title, cx, cy - RING_RADIUS - 44, 0xFF72FFB8);

        // Desenha os 6 slots ao redor do centro
        AbilityType[] abilities = AbilityType.values();
        for (int i = 0; i < SLOT_COUNT; i++) {
            double angle = -Math.PI * 0.5 + (i * (Math.PI * 2.0 / SLOT_COUNT));
            int sx = cx + (int) Math.round(Math.cos(angle) * RING_RADIUS);
            int sy = cy + (int) Math.round(Math.sin(angle) * RING_RADIUS);
            boolean selected = (i == hoveredSlot);

            boolean isRevert = (i == 5);
            int cd = (!isRevert && data != null) ? data.getCooldown(abilities[i]) : 0;
            boolean ready = isRevert || cd <= 0;

            int frameSize = selected ? ICON_SIZE + 8 : ICON_SIZE + 4;
            int halfF = frameSize / 2;
            int bgColor = selected ? 0xE60B3522 : (ready ? 0xCC060F18 : 0xCC191920);
            int borderColor = selected ? 0xFF66FFB2 : (isRevert ? 0xFFFFD555 : (ready ? 0xFF2FA877 : 0xFF555E6B));
            graphics.fill(sx - halfF, sy - halfF, sx + halfF, sy + halfF, bgColor);
            graphics.renderOutline(sx - halfF, sy - halfF, frameSize, frameSize, borderColor);

            ResourceLocation icon = isRevert ? ICON_REVERT : ABILITY_ICONS[i];
            int halfI = ICON_SIZE / 2;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (!ready) {
                RenderSystem.setShaderColor(0.55F, 0.55F, 0.62F, 0.85F);
            }
            graphics.blit(icon, sx - halfI, sy - halfI, ICON_SIZE, ICON_SIZE, 0.0F, 0.0F, 64, 64, 64, 64);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();

            if (!ready) {
                String cdText = ((cd + 19) / 20) + "s";
                graphics.drawCenteredString(this.font, cdText, sx, sy - 4, 0xFFFFE5E5);
            } else {
                String hint = isRevert ? "6" : abilities[i].getDefaultKeyLabel();
                graphics.drawCenteredString(this.font, hint, sx, sy + halfF + 2, selected ? 0xFFFFFFFF : 0xFF9CD8BC);
            }
        }

        // Emblema central
        int cSize = 38;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(CENTER_ICON, cx - cSize / 2, cy - cSize / 2, cSize, cSize, 0.0F, 0.0F, 64, 64, 64, 64);
        RenderSystem.disableBlend();

        // Nome da opcao selecionada
        Component caption = getSlotLabel(hoveredSlot);
        graphics.drawCenteredString(this.font, caption, cx, cy + cSize / 2 + 6, 0xFFE6FFF4);

        if (data != null && data.isImmortal()) {
            graphics.drawCenteredString(this.font, Component.translatable("hud.alienxmod.immortal"), cx, cy + RING_RADIUS + 36, 0xFF55FFAA);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private Component getSlotLabel(int slot) {
        if (slot < 0) {
            return Component.translatable("screen.alienxmod.radial.hint");
        }
        if (slot == 5) {
            return Component.translatable("screen.alienxmod.radial.revert");
        }
        return Component.translatable(AbilityType.values()[slot].getTranslationKey());
    }

    private int findHoveredSlot(int cx, int cy, int mx, int my) {
        int best = -1;
        double bestDist = 36.0;
        for (int i = 0; i < SLOT_COUNT; i++) {
            double angle = -Math.PI * 0.5 + (i * (Math.PI * 2.0 / SLOT_COUNT));
            int sx = cx + (int) Math.round(Math.cos(angle) * RING_RADIUS);
            int sy = cy + (int) Math.round(Math.sin(angle) * RING_RADIUS);
            double dist = Math.hypot(mx - sx, my - sy);
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        return best;
    }

    private void triggerSlot(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        if (slot == 5) {
            PacketDistributor.sendToServer(RevertTransformPayload.INSTANCE);
        } else {
            PacketDistributor.sendToServer(new TriggerAbilityPayload(slot));
        }
        this.onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hoveredSlot >= 0) {
            triggerSlot(hoveredSlot);
            return true;
        }
        if (button == 1) {
            this.onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_K) {
            this.onClose();
            return true;
        }
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_6) {
            triggerSlot(keyCode - GLFW.GLFW_KEY_1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
