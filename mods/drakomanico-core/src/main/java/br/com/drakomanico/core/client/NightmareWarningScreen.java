package br.com.drakomanico.core.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Deliberate opt-in before the Hub sends the Nightmare travel command. */
final class NightmareWarningScreen extends Screen {
    private static final int LEFT = 46, TOP = 47, WIDTH = 528, HEIGHT = 284;
    private static final int TEXT_X = 215, TEXT_WIDTH = 320;
    private static final int ALERT = 0xffffa8a8;
    private static final String QUESTION = "Você tem certeza de que quer entrar no Pesadelo?";
    private static final String REQUIREMENT = "Leve uma Pedra de Retorno no inventário.";
    private static final String EXIT = "O Hub não permite voltar. Para sair, equipe a pedra e use o botão direito. Uma pedra será gasta ao chegar à origem.";
    private final Screen parent;
    private final Runnable confirm;
    private UiLayout layout;

    NightmareWarningScreen(Screen parent, Runnable confirm) {
        super(Component.literal("Aviso da Luna"));
        this.parent = parent;
        this.confirm = confirm;
    }

    @Override protected void init() {
        layout = UiLayout.fit(width, height);
        int x = layout.left(), y = layout.top();
        var cancel = addRenderableWidget(new HubTheme.RuneButton(x + 74, y + 282, 220, 30,
            "VOLTAR AOS DESTINOS", button -> onClose()));
        addRenderableWidget(new HubTheme.RuneButton(x + 325, y + 282, 220, 30,
            "ENTRAR NO PESADELO", button -> confirm.run()));
        setFocused(cancel);
    }

    @Override public Component getNarrationMessage() {
        return Component.literal(getTitle().getString() + ". " + QUESTION + " " + REQUIREMENT + " " + EXIT);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        float scale = layout.scale();
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        try {
            int x = layout.left(), y = layout.top();
            int left = x + LEFT, top = y + TOP;
            HubTheme.metal(g, left, top, WIDTH, HEIGHT, 3);
            g.blit(DimensionPresentation.artwork("nightmare"), left + 3, top + 3,
                WIDTH - 6, HEIGHT - 6, 0, 0, 512, 288, 512, 288);
            g.fillGradient(left + 3, top + 3, left + WIDTH - 3, top + HEIGHT - 3, 0x770e0b12, 0xff100b12);
            g.fill(x + 198, y + 75, x + 550, y + 261, 0xec180d15);
            g.fill(x + 198, y + 75, x + 201, y + 261, ALERT);
            FrontEndTheme.sprite(g, 4, x + 57, y + 90, 140, 1);
            g.drawCenteredString(font, HubTheme.component("LUNA"), x + 127, y + 237, DrakoTheme.GOLD);
            HubTheme.title(g, "AVISO DA LUNA", x + TEXT_X, y + 91, ALERT);
            drawWrapped(g, QUESTION, y + 119, 17, 1.35f, DrakoTheme.TEXT);
            drawWrapped(g, REQUIREMENT, y + 170, 14, 1.0f, DrakoTheme.GOLD);
            drawWrapped(g, EXIT, y + 194, 13, 1.0f, DrakoTheme.TEXT);
            super.render(g, (int)(mouseX / scale), (int)(mouseY / scale), partial);
        } finally {
            g.pose().popPose();
        }
    }

    private void drawWrapped(GuiGraphics g, String text, int y, int lineHeight, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(layout.left() + TEXT_X, y, 0);
        g.pose().scale(scale, scale, 1);
        int lineY = 0;
        for (var line : font.split(HubTheme.component(text), (int)(TEXT_WIDTH / scale))) {
            g.drawString(font, line, 0, lineY, color, false);
            lineY += lineHeight;
        }
        g.pose().popPose();
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        return super.mouseClicked(x / layout.scale(), y / layout.scale(), button);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        return super.mouseReleased(x / layout.scale(), y / layout.scale(), button);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
