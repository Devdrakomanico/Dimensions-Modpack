package br.com.drakomanico.core.atlas;

import java.util.*;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class AtlasNetwork {
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(DrakomanicoCore.MOD_ID,"atlas"),()->"2","2"::equals,"2"::equals);
    private static final Map<UUID,Long> cooldown=new HashMap<>();
    public record Request(int action,String value){void encode(FriendlyByteBuf b){b.writeVarInt(action);b.writeUtf(value,48);}static Request decode(FriendlyByteBuf b){return new Request(b.readVarInt(),b.readUtf(48));}}
    public record Snapshot(List<AtlasPoint> points,List<DiscoveryStore.Site> sites,String rules,String notice){
        void encode(FriendlyByteBuf b){b.writeVarInt(points.size());for(var p:points){b.writeUUID(p.id());b.writeUtf(p.dimension(),128);b.writeInt(p.x());b.writeInt(p.y());b.writeInt(p.z());b.writeUtf(p.name(),48);b.writeVarInt(p.kind());}b.writeVarInt(sites.size());for(var s:sites){b.writeUtf(s.structure(),128);b.writeUtf(s.dimension(),128);b.writeInt(s.chunkX());b.writeInt(s.chunkZ());b.writeInt(s.x());b.writeInt(s.y());b.writeInt(s.z());}b.writeUtf(rules,65535);b.writeUtf(notice,128);}
        static Snapshot decode(FriendlyByteBuf b){int n=b.readVarInt();if(n<0||n>66)throw new IllegalArgumentException("Atlas excedeu limite");var points=new ArrayList<AtlasPoint>();for(int i=0;i<n;i++)points.add(new AtlasPoint(b.readUUID(),b.readUtf(128),b.readInt(),b.readInt(),b.readInt(),b.readUtf(48),b.readVarInt()));int count=b.readVarInt();if(count<0||count>256)throw new IllegalArgumentException("Descobertas excederam limite");var sites=new ArrayList<DiscoveryStore.Site>();for(int i=0;i<count;i++)sites.add(new DiscoveryStore.Site(b.readUtf(128),b.readUtf(128),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt()));return new Snapshot(List.copyOf(points),List.copyOf(sites),b.readUtf(65535),b.readUtf(128));}
    }
    public static void init(){CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder(Request::encode).decoder(Request::decode).consumerMainThread((packet,ctx)->{var p=ctx.get().getSender();if(p!=null)handle(p,packet);ctx.get().setPacketHandled(true);}).add();CHANNEL.messageBuilder(Snapshot.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder(Snapshot::encode).decoder(Snapshot::decode).consumerMainThread((packet,ctx)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->br.com.drakomanico.core.client.AtlasClient.accept(packet));ctx.get().setPacketHandled(true);}).add();}
    private static void handle(ServerPlayer p,Request request){
        handle(p,request,true);
    }
    public static void synchronize(ServerPlayer p){handle(p,new Request(0,""),false);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)synchronize(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)synchronize(p);}
    private static void handle(ServerPlayer p,Request request,boolean rateLimit){
        long now=p.server.overworld().getGameTime();Long previous=cooldown.get(p.getUUID());if(rateLimit&&previous!=null&&now-previous<5)return;if(rateLimit)cooldown.put(p.getUUID(),now);
        String notice="";List<AtlasPoint> points=List.of();List<DiscoveryStore.Site> sites=List.of();try{var store=AtlasStore.get(p.server);switch(request.action()){
            case 0->{}
            case 1->{var pos=p.blockPosition();store.add(p.getUUID(),new AtlasPoint(UUID.randomUUID(),p.level().dimension().location().toString(),pos.getX(),pos.getY(),pos.getZ(),request.value(),0));notice="Posição atual marcada";}
            case 2->{store.remove(p.getUUID(),UUID.fromString(request.value()));notice="Marcador pessoal removido";}
            default->throw new IllegalArgumentException("Pedido inválido");
        }var result=new ArrayList<>(store.points(p.getUUID()));result.addAll(br.com.drakomanico.core.adventure.RiftAdventure.knownAtlasPoints(p));points=List.copyOf(result);sites=DiscoveryStore.get(p.server).sites(p.getUUID());
        }catch(IllegalArgumentException|IllegalStateException ex){notice=ex.getMessage()==null?"Atlas indisponível":ex.getMessage();}
        if(notice.length()>128)notice=notice.substring(0,128);CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Snapshot(points,sites,request.action()==0?WorldNuclei.rules().json():"",notice));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){cooldown.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){cooldown.clear();}
}
