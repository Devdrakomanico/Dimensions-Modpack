package br.com.drakomanico.core.client;
import br.com.drakomanico.core.starter.StarterNetwork;
import net.minecraft.client.Minecraft;
public final class StarterClient {
    private static boolean requested,prompted;private static int sequence,lastResponse=-1;
    public static StarterNetwork.Status status;
    public static int request(int choice){int id=++sequence;StarterNetwork.CHANNEL.sendToServer(new StarterNetwork.Request(id,choice));return id;}
    public static void accept(StarterNetwork.Status value){if(value.sequence()<lastResponse)return;lastResponse=value.sequence();status=value;var screen=Minecraft.getInstance().screen;if(screen instanceof StarterSelectionScreen starter)starter.acknowledge(value);}
    public static void tick(){var mc=Minecraft.getInstance();if(mc.player==null){clear();return;}if(!requested&&mc.player.tickCount>60){requested=true;request(-1);}if(!prompted&&status!=null&&status.available()&&!status.claimed()&&mc.screen==null&&ClientState.profile!=null){prompted=true;if(mc.getSingleplayerServer()!=null&&!mc.getSingleplayerServer().isPublished()&&ClientState.profile.xp()==0)mc.setScreen(new CharacterCreationScreen(null,true));else mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("[Drakomanico] Equipamento inicial disponível pelo Hub: "+ClientEvents.CHARACTER.getTranslatedKeyMessage().getString()),false);}}
    public static void clear(){requested=false;prompted=false;status=null;lastResponse=-1;}
    private StarterClient(){}
}
