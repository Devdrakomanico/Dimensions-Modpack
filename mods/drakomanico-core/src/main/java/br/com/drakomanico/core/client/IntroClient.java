package br.com.drakomanico.core.client;
import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.starter.IntroNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Opaque waiting room and server-confirmed completion; never changes the local game mode. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class IntroClient {
    private static boolean active,named,finishing;private static int wait;public static String message="";
    private IntroClient(){}
    public static boolean active(){return active;}
    public static void accept(IntroNetwork.State state){boolean close=active&&!state.active()&&finishing;active=state.active();named=state.named();message=state.message();finishing=false;wait=0;if(close)Minecraft.getInstance().setScreen(null);}
    public static void begin(){IntroNetwork.CHANNEL.sendToServer(new IntroNetwork.Request(0));}
    public static void finish(){if(!active){Minecraft.getInstance().setScreen(null);return;}if(!finishing){finishing=true;wait=200;message="Preparando sua chegada…";IntroNetwork.CHANNEL.sendToServer(new IntroNetwork.Request(1));}}
    public static void pause(){Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.PauseScreen(true));}
    public static void tick(){var mc=Minecraft.getInstance();if(!active||mc.player==null)return;if(wait>0&&--wait==0){finishing=false;message="Sem confirmação. Tente começar novamente ou reconecte.";}if(mc.screen==null){if(!named)mc.setScreen(new CharacterCreationScreen(null,true));else if(StarterClient.status!=null&&StarterClient.status.claimed())mc.setScreen(new AdventureStartScreen(null));else mc.setScreen(new StarterSelectionScreen(null));}}
    public static void clear(){active=named=finishing=false;wait=0;message="";}
    @SubscribeEvent public static void coverHud(RenderGuiEvent.Post e){if(active){var mc=Minecraft.getInstance();OnboardingTheme.backdrop(e.getGuiGraphics(),mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());}}
    @SubscribeEvent public static void coverScreens(ScreenEvent.Render.Pre e){if(active)OnboardingTheme.backdrop(e.getGuiGraphics(),e.getScreen().width,e.getScreen().height);}
    @SubscribeEvent public static void previewName(RenderNameTagEvent e){if(Minecraft.getInstance().screen instanceof CharacterCreationScreen creation&&creation.isPreview(e.getEntity()))e.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);}
}
