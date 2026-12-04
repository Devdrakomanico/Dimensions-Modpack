package br.com.drakomanico.core.starter;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
public final class StarterNetwork {
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(DrakomanicoCore.MOD_ID,"starter"),()->"2","2"::equals,"2"::equals);
    public record Request(int sequence,int choice){void encode(FriendlyByteBuf b){b.writeVarInt(sequence);b.writeVarInt(choice);}static Request decode(FriendlyByteBuf b){return new Request(b.readVarInt(),b.readVarInt());}}
    public record Status(int sequence,boolean available,boolean claimed,int choice,String message,int edition){void encode(FriendlyByteBuf b){b.writeVarInt(sequence);b.writeBoolean(available);b.writeBoolean(claimed);b.writeVarInt(choice);b.writeUtf(message,256);b.writeVarInt(edition);}static Status decode(FriendlyByteBuf b){return new Status(b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readVarInt(),b.readUtf(256),b.readVarInt());}}
    public static void init(){
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder(Request::encode).decoder(Request::decode).consumerMainThread((request,ctx)->{var p=ctx.get().getSender();if(p!=null){var result=request.choice()==-1?StarterService.status(p):StarterService.claim(p,request.choice());CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Status(request.sequence(),result.available(),result.claimed(),result.choice(),result.message(),result.claimed()?StarterService.edition(p):2));}ctx.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(Status.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder(Status::encode).decoder(Status::decode).consumerMainThread((status,ctx)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->br.com.drakomanico.core.client.StarterClient.accept(status));ctx.get().setPacketHandled(true);}).add();
    }
    private StarterNetwork(){}
}
