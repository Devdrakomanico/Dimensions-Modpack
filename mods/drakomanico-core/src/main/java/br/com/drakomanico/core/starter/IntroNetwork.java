package br.com.drakomanico.core.starter;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
/** No client-supplied mode, position, owner or completion state. */
public final class IntroNetwork {
    private IntroNetwork(){}
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(DrakomanicoCore.MOD_ID,"introduction"),()->"1","1"::equals,"1"::equals);
    public record Request(int action){void encode(FriendlyByteBuf b){b.writeVarInt(action);}static Request decode(FriendlyByteBuf b){return new Request(b.readVarInt());}}
    public record State(boolean active,boolean named,String message){void encode(FriendlyByteBuf b){b.writeBoolean(active);b.writeBoolean(named);b.writeUtf(message,256);}static State decode(FriendlyByteBuf b){return new State(b.readBoolean(),b.readBoolean(),b.readUtf(256));}}
    public static void sync(ServerPlayer p,String message){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new State(IntroService.active(p),IntroService.named(p),message));}
    public static void init(){
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder(Request::encode).decoder(Request::decode).consumerMainThread((r,c)->{var p=c.get().getSender();if(p!=null){if(r.action()==0)IntroService.begin(p);else if(r.action()==1)IntroService.finish(p);else if(r.action()==2)sync(p,"");}c.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(State.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder(State::encode).decoder(State::decode).consumerMainThread((s,c)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->br.com.drakomanico.core.client.IntroClient.accept(s));c.get().setPacketHandled(true);}).add();
    }
}
