package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.worlds.ThemedWorlds;
import br.com.drakomanico.core.worlds.TravelCatalog;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID, value = Dist.CLIENT)
public final class DimensionPresentation {
    private static final java.util.Map<String, ResourceLocation> ARTWORK =
        java.util.Arrays.stream(TravelCatalog.Category.values())
            .flatMap(category -> TravelCatalog.entries(category, true).stream())
            .map(TravelCatalog.Entry::preview).distinct()
            .collect(java.util.stream.Collectors.toUnmodifiableMap(
                name -> name, name -> new ResourceLocation(DrakomanicoCore.MOD_ID,
                    "textures/gui/travel/" + name + ".png")));

    static ResourceLocation artwork(String name) {
        return ARTWORK.get(name);
    }

    private DimensionPresentation() {}

    private static boolean inSouls() {
        var level = Minecraft.getInstance().level;
        return level != null && level.dimension().equals(ThemedWorlds.SOULS);
    }

    private static boolean inNightmare() {
        var level = Minecraft.getInstance().level;
        return level != null && TravelCatalog.NIGHTMARE_DIMENSION.equals(level.dimension().location().toString());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void drawTravel(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof ReceivingLevelScreen screen)) return;
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null) return;

        var destination = level.dimension().location().toString();
        boolean souls = inSouls();
        var entry = TravelCatalog.forDimension(destination);
        ResourceLocation backdrop = artwork(entry == null ? "refuge" : entry.preview());
        String title = entry == null ? "TRAVESSIA DIMENSIONAL" : entry.title();
        String tip = switch (destination) {
            case TravelCatalog.NIGHTMARE_DIMENSION -> "Luna: guarde a Pedra de Retorno. Ela é sua saída.";
            default -> souls ? "As ruínas de Souls guardam encontros e recompensas."
                : "Aguarde enquanto o terreno ao redor da chegada é preparado.";
        };

        GuiGraphics graphics = event.getGuiGraphics();
        int w = screen.width;
        int h = screen.height;
        int artW = Math.min(w, Math.round(h * (512f / 288)));
        int artH = Math.round(artW * (288f / 512));
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 500);
        try {
            graphics.fill(0, 0, w, h, 0xff100c15);
            graphics.blit(backdrop, (w - artW) / 2, (h - artH) / 2,
                          artW, artH, 0, 0, 512, 288, 512, 288);
            graphics.fillGradient(0, h / 3, w, h, 0x20100c15, 0xff100c15);
            graphics.drawCenteredString(minecraft.font, title, w / 2, h - 66, 0xffe8c78d);
            int dots = 1 + (int) (Util.getMillis() / 380 % 3);
            graphics.drawCenteredString(minecraft.font, "Carregando terreno" + ".".repeat(dots),
                                        w / 2, h - 48, 0xfff0e8fa);
            String fitted = minecraft.font.plainSubstrByWidth(tip, Math.max(1, w - 20));
            graphics.drawCenteredString(minecraft.font, fitted, w / 2, h - 29, 0xffbfacc7);
        } finally {
            graphics.pose().popPose();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fogDistance(ViewportEvent.RenderFog event) {
        boolean nightmare = inNightmare();
        if ((!nightmare && !inSouls()) || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN
            || event.getType() != FogType.NONE) return;
        var player = Minecraft.getInstance().player;
        // Preserve native short fog from blindness/darkness and low render distance.
        if (player == null || player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
            || player.hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS)) return;
        float far = Math.min(event.getFarPlaneDistance(), nightmare ? 32f : 75f);
        if (!nightmare && far <= 28f) return;
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), far * 0.38f));
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;
        if (inNightmare()) {
            event.setRed(event.getRed() * 0.13f);
            event.setGreen(event.getGreen() * 0.10f);
            event.setBlue(event.getBlue() * 0.17f);
            return;
        }
        if (!inSouls()) return;
        event.setRed(event.getRed() * 0.67f);
        event.setGreen(event.getGreen() * 0.73f);
        event.setBlue(event.getBlue() * 0.82f);
    }
}
