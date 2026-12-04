package br.com.drakomanico.core.client;

import br.com.drakomanico.core.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class ClientEvents {
    private ClientEvents(){}
    static final KeyMapping CHARACTER=new KeyMapping("key.drakomanico.character",KeyConflictContext.IN_GAME,com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_F6,"key.categories.drakomanico");
    static final KeyMapping HUD=new KeyMapping("key.drakomanico.hud",KeyConflictContext.IN_GAME,com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_F7,"key.categories.drakomanico");
    static final KeyMapping ATLAS=new KeyMapping("key.drakomanico.atlas",KeyConflictContext.IN_GAME,com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_J,"key.categories.drakomanico");
    @Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent public static void screens(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){e.enqueueWork(()->{net.minecraft.client.gui.screens.MenuScreens.register(br.com.drakomanico.core.inventory.InventoryRegistration.MENU.get(),DrakoInventoryScreen::new);net.minecraft.client.gui.screens.MenuScreens.register(br.com.drakomanico.core.gear.GearRegistration.MENU.get(),GearForgeScreen::new);});}
        @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(CHARACTER);e.register(HUD);e.register(ATLAS);FrontEndTheme.registerLoading();}
        @SubscribeEvent public static void overlays(RegisterGuiOverlaysEvent e){e.registerAboveAll("rpg_hud",(gui,g,partial,w,h)->DrakoHud.render(g,w,h));}
    }
    @Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
    public static final class ForgeBus {
        private static boolean controlsExported;
        @SubscribeEvent public static void inventoryScreen(ScreenEvent.Opening e){
            if(e.getNewScreen()!=null&&e.getNewScreen().getClass()==net.minecraft.client.gui.screens.inventory.CraftingScreen.class){
                var mc=Minecraft.getInstance();if(mc.player!=null)e.setNewScreen(new DrakoCraftingScreen(((net.minecraft.client.gui.screens.inventory.CraftingScreen)e.getNewScreen()).getMenu(),mc.player.getInventory(),e.getNewScreen().getTitle()));return;
            }
            if(Minecraft.getInstance().level!=null&&e.getNewScreen()!=null&&e.getNewScreen().getClass().getName().equals("journeymap.client.ui.fullscreen.Fullscreen")){
                e.setNewScreen(new AtlasScreen());return;
            }
            if(!ClientConfig.UNIFIED_INVENTORY.get()||ClientState.profile==null)return;
            if(e.getNewScreen()!=null&&e.getNewScreen().getClass()==net.minecraft.client.gui.screens.inventory.InventoryScreen.class){e.setCanceled(true);HubNavigation.open(0);}
            else if(e.getNewScreen()!=null&&(e.getNewScreen().getClass().getName().equals("com.yesman.epicskills.client.gui.screen.SkillTreeScreen")||e.getNewScreen().getClass().getName().equals("yesman.epicfight.client.gui.screen.SkillEditScreen"))){e.setNewScreen(new LegacyHubScreen(2));}
        }
        @SubscribeEvent public static void titleFooter(ScreenEvent.Init.Post e){
            if(!(e.getScreen() instanceof net.minecraft.client.gui.screens.TitleScreen))return;
            // Presentation only: keep legal files, translations and other screens intact.
            for(var listener:java.util.List.copyOf(e.getListenersList())){
                if(listener instanceof net.minecraft.client.gui.components.PlainTextButton button
                    && button.getMessage().getString().equals("Copyright Mojang AB. Do not distribute!")){
                    e.removeListener(listener);
                }
            }
        }
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
            if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
            if(mc.player==null){ClientState.clear();controlsExported=false;return;}
            MagicBridge.tick();CombatHudBridge.tick();AresHudBridge.tick();DrakoHud.tick();IntroClient.tick();StarterClient.tick();if(IntroClient.active())return;
            if(mc.player.tickCount%20==0)OptionalLibraries.minimap();
            if(!controlsExported&&mc.player.tickCount>40){controlsExported=true;ControlDirectory.export();}
            while(CHARACTER.consumeClick())if(ClientState.profile!=null)mc.setScreen(new LegacyHubScreen(1));
            while(ATLAS.consumeClick())if(mc.screen==null)mc.setScreen(new AtlasScreen());
            while(HUD.consumeClick()){ClientConfig.HUD.set(!ClientConfig.HUD.get());ClientConfig.HUD.save();}
        }
        @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){ClientState.clear();StarterClient.clear();IntroClient.clear();AtlasClient.clear();ConstructionCatalog.invalidate();AresHudBridge.clear();CompanionBridge.clear();CompanionClient.clear();}
        @SubscribeEvent public static void recipes(RecipesUpdatedEvent e){Minecraft.getInstance().execute(ConstructionCatalog::invalidate);}
        @SubscribeEvent public static void tags(net.minecraftforge.event.TagsUpdatedEvent e){Minecraft.getInstance().execute(ConstructionCatalog::invalidate);}
        @SubscribeEvent public static void tooltip(net.minecraftforge.client.event.RenderTooltipEvent.Color e){var screen=Minecraft.getInstance().screen;if(screen instanceof DrakoInventoryScreen||screen instanceof DrakoCraftingScreen||screen instanceof LegacyHubScreen||screen instanceof ControlsHubScreen||screen instanceof AtlasPageScreen){e.setBackgroundStart(0xfc19121c);e.setBackgroundEnd(0xfc08070c);e.setBorderStart(0xffb28b58);e.setBorderEnd(0xff742d43);}}
        @SubscribeEvent public static void overlay(RenderGuiOverlayEvent.Pre e){
            var mc=Minecraft.getInstance();
            if(ClientConfig.SMALL_CROSSHAIR.get()&&mc.player!=null&&!mc.player.isSpectator()&&!mc.options.hideGui&&e.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.id())){
                e.setCanceled(true);int x=mc.getWindow().getGuiScaledWidth()/2,y=mc.getWindow().getGuiScaledHeight()/2;
                e.getGuiGraphics().fill(x-2,y-2,x+2,y+2,0xa0000000);e.getGuiGraphics().fill(x-1,y-1,x+1,y+1,0xfff2e6cf);
                float charge=mc.player.getAttackStrengthScale(0);if(mc.options.attackIndicator().get()==net.minecraft.client.AttackIndicatorStatus.CROSSHAIR&&charge<1){e.getGuiGraphics().fill(x-4,y+4,x+4,y+5,0x99000000);e.getGuiGraphics().fill(x-4,y+4,x-4+(int)(8*charge),y+5,0xffb8996f);}return;
            }
            // Ares manages its own native-bar replacement and individual visibility settings.
            if(AresHudBridge.active())return;
            if(!DrakoHud.visible())return;
            if(ClientConfig.REPLACE_HEALTH.get() && e.getOverlay().id().equals(VanillaGuiOverlay.PLAYER_HEALTH.id()))e.setCanceled(true);
            if(MagicBridge.mana()>=0 && MagicBridge.maxMana()>0 && e.getOverlay().id().toString().equals("irons_spellbooks:mana_bar"))e.setCanceled(true);
            if(ClientConfig.REPLACE_STAMINA.get()&&CombatHudBridge.available()&&e.getOverlay().id().toString().equals("epicfight:stamina_bar"))e.setCanceled(true);
        }
    }
}

