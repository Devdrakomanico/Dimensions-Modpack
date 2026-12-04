package br.com.drakomanico.core.client;

import br.com.drakomanico.core.worlds.TravelCatalog;
import br.com.drakomanico.core.worlds.TravelCatalog.Category;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;

/** Destination preview and travel actions. The server owns eligibility and the return location. */
public final class WorldsGuideScreen extends AtlasPageScreen {
    private static final int ART_X = 194;
    private static final int ART_Y = 139;
    private static final int ART_W = 248;
    private static final int ART_H = 139;
    private static final int COPY_X = 456;
    private static final int COPY_W = 135;
    private static final int ACTION_Y = 291;
    private static final int ACTION_W = 195;
    private static final int SECOND_ACTION_X = ART_X + ACTION_W + 8;

    private final Screen parent;
    private Category category = Category.DIMENSIONS;
    private TravelCatalog.Entry selected = TravelCatalog.entries(category).get(0);
    private boolean initialSelectionPending = true;

    public WorldsGuideScreen(Screen parent) {
        super("Dimensões, dungeons e rupturas", 5);
        this.parent = parent;
    }

    private String current() {
        return minecraft.player == null ? "minecraft:overworld"
            : minecraft.player.level().dimension().location().toString();
    }

    private void send(String command) {
        if (minecraft.player == null) return;
        minecraft.setScreen(new ChatScreen(""));
        minecraft.player.connection.sendCommand(command);
    }

    private void choose(TravelCatalog.Entry entry) {
        category = entry.category();
        selected = entry;
        clearWidgets();
        init();
    }

    @Override
    protected void init() {
        if (initialSelectionPending) {
            initialSelectionPending = false;
            var local = TravelCatalog.forDimension(current());
            if (local != null) {
                category = local.category();
                selected = local;
            }
        }
        super.init();

        int row = 0;
        for (Category group : Category.values()) {
            addRenderableWidget(new HubTheme.RuneButton(x + 25, y + 110 + row++ * 35, 135, 25,
                group.title, button -> choose(TravelCatalog.entries(group).get(0))).selected(category == group));
        }
        addRenderableWidget(new HubTheme.RuneButton(x + 25, y + 330, 135, 22,
            "FECHAR PAINEL", button -> onClose()));

        var entries = TravelCatalog.entries(category);
        int step = 398 / entries.size();
        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            var choice = addRenderableWidget(new HubTheme.RuneButton(x + ART_X + i * step,
                y + 106, step - 4, 22, entry.title(), button -> choose(entry)).selected(entry.equals(selected)));
            choice.setTooltip(Tooltip.create(HubTheme.component(entry.summary())));
        }

        var travel = addRenderableWidget(new HubTheme.RuneButton(x + ART_X, y + ACTION_Y, ACTION_W, 26,
            actionLabel(), button -> confirmTravel(selected)));
        travel.active = current().equals("minecraft:overworld");
        if (!travel.active) {
            travel.setTooltip(Tooltip.create(HubTheme.component(isNightmare()
                ? "Use a Pedra de Retorno no inventário." : "Comece a viagem pelo Overworld.")));
        }

        var back = addRenderableWidget(new HubTheme.RuneButton(x + SECOND_ACTION_X, y + ACTION_Y, ACTION_W, 26,
            "VOLTAR À ORIGEM", button -> confirmReturn()));
        back.active = TravelCatalog.returnCommand(current()) != null;
        if (isNightmare()) back.setTooltip(Tooltip.create(HubTheme.component("A saída exige uma Pedra de Retorno.")));
        if (current().equals("minecraft:the_nether")) {
            back.setTooltip(Tooltip.create(HubTheme.component("Se entrou por um portal, volte por um portal.")));
        }

        addRenderableWidget(new HubTheme.RuneButton(x + ART_X, y + 330, ACTION_W, 22,
            guideLabel(), button -> openGuide()));
        addRenderableWidget(new HubTheme.RuneButton(x + SECOND_ACTION_X, y + 330, ACTION_W, 22,
            "CONSULTAR ESTADO", button -> send(statusCommand())));
    }

    private String actionLabel() {
        return switch (category) {
            case DUNGEONS -> "ENTRAR NO PÁTIO";
            case RIFTS -> "INICIAR ENCONTRO";
            case DIMENSIONS -> "VIAJAR SEM PORTAL";
        };
    }

    private String guideLabel() {
        return switch (category) {
            case DUNGEONS -> "DIFICULDADE E GRUPO";
            case RIFTS -> "GUIA DO ENCONTRO";
            case DIMENSIONS -> "ABRIR ATLAS";
        };
    }

    private String statusCommand() {
        return switch (category) {
            case DUNGEONS -> "drako_fortaleza status";
            case RIFTS -> "drako ruptura status";
            case DIMENSIONS -> "drako mundos";
        };
    }

    private void openGuide() {
        minecraft.setScreen(switch (category) {
            case DUNGEONS -> new FortressExpeditionScreen(this);
            case RIFTS -> new RiftGuideScreen(this);
            case DIMENSIONS -> new AtlasScreen();
        });
    }

    private void confirmTravel(TravelCatalog.Entry entry) {
        var travel = (Runnable) () -> send(entry.command());
        if (TravelCatalog.NIGHTMARE_DIMENSION.equals(entry.dimension())) {
            minecraft.setScreen(new NightmareWarningScreen(this, travel));
            return;
        }
        minecraft.setScreen(new RuneConfirmScreen(this, entry.title(),
            "O servidor confere a chegada e guarda seu retorno. Desmonte e recolha os companheiros. Confirma a viagem?",
            travel));
    }

    private boolean isNightmare() { return TravelCatalog.NIGHTMARE_DIMENSION.equals(current()); }

    private void confirmReturn() {
        String origin = current();
        String command = TravelCatalog.returnCommand(origin);
        if (command == null) return;
        String detail = switch (origin) {
            case "minecraft:the_nether" -> "Use a origem registrada pelo Hub. Se entrou por um portal, volte por um portal.";
            case "drako_fort_test:fortress", "drakomanico_core:ruptura_carmesim" ->
                "O servidor usa sua origem salva. Sair de uma expedição ativa conta como desistência. Confirma o retorno?";
            default -> "O servidor usa sua origem salva. Confirma o retorno?";
        };
        minecraft.setScreen(new RuneConfirmScreen(this, "VOLTAR À ORIGEM", detail, () -> send(command)));
    }

    @Override
    protected void drawPage(GuiGraphics graphics, int mx, int my, float partial) {
        HubTheme.panel(graphics, x + 14, y + 78, 155, 279, "EXPLORAR");
        HubTheme.panel(graphics, x + 179, y + 78, 427, 279, category.title);
        HubTheme.text(graphics, "VOCÊ ESTÁ EM", x + 26, y + 225, DrakoTheme.MUTED);
        body(graphics, TravelCatalog.localName(current()), 26, 242, 128, 3, DrakoTheme.GOLD, 12);

        int accent = switch (selected.id()) {
            case "refuge" -> 0xffb5ce91;
            case "souls" -> 0xffa9c1d8;
            case "nether" -> 0xffffb16b;
            case "carmine" -> 0xffd7aeff;
            case "nightmare" -> 0xffd49294;
            default -> DrakoTheme.GOLD;
        };
        int left = x + ART_X, top = y + ART_Y;
        HubTheme.metal(graphics, left - 2, top - 2, ART_W + 4, ART_H + 4, 2);
        graphics.blit(DimensionPresentation.artwork(selected.preview()), left, top,
                      ART_W, ART_H, 0, 0, 512, 288, 512, 288);
        graphics.fillGradient(left, top + ART_H - 34, left + ART_W, top + ART_H, 0x00100c15, 0xf7100c15);
        graphics.drawString(font, HubTheme.component(selected.previewNote()),
                            left + 7, top + ART_H - 14, DrakoTheme.TEXT, false);

        graphics.fill(x + COPY_X, y + 140, x + COPY_X + COPY_W, y + 142, accent);
        body(graphics, selected.summary(), COPY_X, 148, COPY_W, 3, accent, 10);
        body(graphics, selected.detail(), COPY_X, 183, COPY_W, 10, DrakoTheme.TEXT, 10);
        if (mx >= x + COPY_X && mx < x + COPY_X + COPY_W && my >= y + 148 && my <= y + 281
            && font.split(HubTheme.component(selected.detail()), COPY_W).size() > 10) {
            graphics.renderTooltip(font, font.split(HubTheme.component(selected.detail()), 220), mx, my);
        }

        String hint = switch (current()) {
            case TravelCatalog.NIGHTMARE_DIMENSION -> "Equipe e use a Pedra de Retorno para sair.";
            case "minecraft:overworld" -> "Sua origem será guardada ao viajar pelo Hub.";
            case "minecraft:the_nether" -> "Entrou por um portal? Use um portal para voltar.";
            default -> TravelCatalog.returnCommand(current()) != null
                ? "Voltar à origem usa o local de saída guardado pelo servidor."
                : "Use o portal desta dimensão para voltar.";
        };
        HubTheme.hint(graphics, hint, x + 20, y + 358, 578);
    }

    private void body(GuiGraphics graphics, String text, int px, int py, int width,
                      int maxLines, int color, int lineHeight) {
        int row = 0;
        for (var line : font.split(HubTheme.component(text), width)) {
            if (row >= maxLines) break;
            graphics.drawString(font, line, x + px, y + py + row++ * lineHeight, color, false);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
