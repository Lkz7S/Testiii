package com.alienxmod.client.screen;

import com.alienxmod.AlienXMod;
import com.alienxmod.network.DebateVotePayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

public class DebateScreen extends Screen {
    private static final ResourceLocation BACKDROP =
            ResourceLocation.fromNamespaceAndPath(AlienXMod.MOD_ID, "textures/gui/cosmos_backdrop.png");

    private final int round;
    private final int serenaTrust;
    private final int bellicusTrust;

    private static final String[][] PROMPTS = {
            {
                    "Mocao 1: Liberar o movimento neste plano?",
                    "Proteger os inocentes com cautela (Serena)",
                    "Agir com equilibrio e logica (Ambos)",
                    "Eliminar ameacas imediatamente (Bellicus)"
            },
            {
                    "Mocao 2: Autorizar a manipulacao do espaco-tempo?",
                    "Somente para restaurar e curar (Serena)",
                    "Com limites seguros e responsabilidade (Ambos)",
                    "Dobre a realidade sem hesitar (Bellicus)"
            },
            {
                    "Mocao 3: Conceder as chaves do controle pleno?",
                    "Prometer misericordia acima de tudo (Serena)",
                    "Assumir o voto enquanto voces debatem (Ambos)",
                    "Garantir vitoria contra qualquer rival (Bellicus)"
            }
    };

    public DebateScreen(int round, int serenaTrust, int bellicusTrust) {
        super(Component.translatable("screen.alienxmod.debate.title"));
        this.round = Math.max(0, Math.min(2, round));
        this.serenaTrust = serenaTrust;
        this.bellicusTrust = bellicusTrust;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int startY = this.height / 2 + 2;
        String[] texts = PROMPTS[round];

        for (int i = 0; i < 3; i++) {
            final int option = i;
            this.addRenderableWidget(Button.builder(
                    Component.literal(texts[i + 1]),
                    btn -> sendVote(option)
            ).bounds(cx - 140, startY + i * 24, 280, 20).build());
        }

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.alienxmod.debate.abort"),
                btn -> sendVote(-1)
        ).bounds(cx - 125, startY + 80, 250, 20).build());
    }

    private void sendVote(int optionIndex) {
        PacketDistributor.sendToServer(new DebateVotePayload(optionIndex));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xD803040B);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.45F);
        graphics.blit(BACKDROP, 0, 0, this.width, this.height, 0.0F, 0.0F, 128, 128, 128, 128);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        int cx = this.width / 2;
        int cy = this.height / 2;

        drawFace(graphics, cx - 105, cy - 66, 0xFF39FF6E, false);
        drawFace(graphics, cx + 65, cy - 66, 0xFF2ED95B, true);

        graphics.drawCenteredString(this.font, this.title, cx, cy - 104, 0xFFB8FFC8);
        graphics.drawCenteredString(this.font, Component.literal(PROMPTS[round][0]), cx, cy - 86, 0xFFFFFFFF);

        drawTrustBar(graphics, cx - 150, cy - 22, 120, serenaTrust, "Serena", 0xFF52FFA8);
        drawTrustBar(graphics, cx + 30, cy - 22, 120, bellicusTrust, "Bellicus", 0xFF3DFF6A);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawFace(GuiGraphics g, int x, int y, int color, boolean angry) {
        g.fill(x, y, x + 40, y + 36, 0xFF061E0D);
        g.renderOutline(x, y, 40, 36, color);
        g.fill(x + 8, y + (angry ? 12 : 10), x + 16, y + 17, color);
        g.fill(x + 24, y + (angry ? 12 : 10), x + 32, y + 17, color);
        g.fill(x + 12, y + 26, x + 28, y + 28, color);
    }

    private void drawTrustBar(GuiGraphics g, int x, int y, int w, int value, String label, int color) {
        g.drawString(this.font, label + ": " + value + "%", x, y - 10, color, false);
        g.fill(x, y, x + w, y + 8, 0xFF141822);
        int fill = Math.round(w * (Math.max(0, Math.min(100, value)) / 100.0F));
        g.fill(x, y, x + fill, y + 8, color);
        g.renderOutline(x, y, w, 8, 0xFFB0C8E0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
