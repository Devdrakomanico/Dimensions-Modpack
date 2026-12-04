package br.com.drakomanico.core.companions;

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
public final class CompanionNetwork {
    public static final int PAGE_SIZE=7;
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(DrakomanicoCore.MOD_ID,"companions"),()->"4","4"::equals,"4"::equals);
    private static final Map<UUID,Long> requests=new HashMap<>();
    private static final Map<UUID,Long> mutations=new HashMap<>();
    public record Request(int action,UUID id,int category,int page,String query){
        public Request{if(action<0||action>7||category<0||category>4||page<0||page>146||query==null||query.length()>64)throw new IllegalArgumentException("Pedido de companheiro inválido");}
        public void encode(FriendlyByteBuf b){b.writeVarInt(action);b.writeBoolean(id!=null);if(id!=null)b.writeUUID(id);b.writeVarInt(category);b.writeVarInt(page);b.writeUtf(query,64);}
        public static Request decode(FriendlyByteBuf b){return new Request(b.readVarInt(),b.readBoolean()?b.readUUID():null,b.readVarInt(),b.readVarInt(),b.readUtf(64));}
    }
    public record Snapshot(boolean available,UUID character,int category,int page,int matching,int total,int capacity,boolean reviveUnlocked,boolean foodRecovery,int recoveryCost,String petBonus,String mountBonus,CompanionEntry pet,CompanionEntry mount,List<CompanionEntry> entries,String notice,String query){
        public Snapshot{
            entries=List.copyOf(entries);petBonus=CompanionRules.clean(petBonus,80);mountBonus=CompanionRules.clean(mountBonus,80);
            if(category<0||category>4||page<0||page>146||matching<0||matching>1024||total<0||total>1024||capacity<0||capacity>1024||entries.size()>PAGE_SIZE)throw new IllegalArgumentException("Resposta de companheiro inválida");
            notice=CompanionRules.clean(notice,100);
            if(query==null||query.length()>64)throw new IllegalArgumentException("Busca inválida");
            if(recoveryCost<1||recoveryCost>64)throw new IllegalArgumentException("Custo inválido");
        }
        public void encode(FriendlyByteBuf b){b.writeBoolean(available);b.writeBoolean(character!=null);if(character!=null)b.writeUUID(character);b.writeVarInt(category);b.writeVarInt(page);b.writeVarInt(matching);b.writeVarInt(total);b.writeVarInt(capacity);b.writeBoolean(reviveUnlocked);b.writeBoolean(foodRecovery);b.writeVarInt(recoveryCost);b.writeUtf(petBonus,256);b.writeUtf(mountBonus,256);writeOptional(b,pet);writeOptional(b,mount);b.writeVarInt(entries.size());entries.forEach(e->writeEntry(b,e));b.writeUtf(notice,256);b.writeUtf(query,64);}
        public static Snapshot decode(FriendlyByteBuf b){boolean available=b.readBoolean();UUID character=b.readBoolean()?b.readUUID():null;int category=b.readVarInt(),page=b.readVarInt(),matching=b.readVarInt(),total=b.readVarInt(),capacity=b.readVarInt();boolean revive=b.readBoolean(),food=b.readBoolean();int cost=b.readVarInt();String petBonus=b.readUtf(256),mountBonus=b.readUtf(256);var pet=readOptional(b);var mount=readOptional(b);int count=b.readVarInt();if(count<0||count>PAGE_SIZE)throw new IllegalArgumentException("Página excedeu limite");var entries=new ArrayList<CompanionEntry>();for(int i=0;i<count;i++)entries.add(readEntry(b));return new Snapshot(available,character,category,page,matching,total,capacity,revive,food,cost,petBonus,mountBonus,pet,mount,entries,b.readUtf(256),b.readUtf(64));}
        private static void writeOptional(FriendlyByteBuf b,CompanionEntry e){b.writeBoolean(e!=null);if(e!=null)writeEntry(b,e);}
        private static CompanionEntry readOptional(FriendlyByteBuf b){return b.readBoolean()?readEntry(b):null;}
        private static void writeEntry(FriendlyByteBuf b,CompanionEntry e){b.writeUUID(e.id());b.writeUtf(e.type(),128);b.writeUtf(e.name(),128);b.writeBoolean(e.summoned());b.writeBoolean(e.dead());b.writeBoolean(e.lost());b.writeFloat(e.health());b.writeFloat(e.maximum());b.writeVarInt(e.hunger());b.writeVarInt(e.bondXp());b.writeVarInt(e.rank());b.writeBoolean(e.favorite());b.writeBoolean(e.activeEntity()!=null);if(e.activeEntity()!=null)b.writeUUID(e.activeEntity());}
        private static CompanionEntry readEntry(FriendlyByteBuf b){return new CompanionEntry(b.readUUID(),b.readUtf(128),b.readUtf(128),b.readBoolean(),b.readBoolean(),b.readBoolean(),b.readFloat(),b.readFloat(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readBoolean(),b.readBoolean()?b.readUUID():null);}
    }
    public static void init(){
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder(Request::encode).decoder(Request::decode).consumerMainThread((packet,ctx)->{var p=ctx.get().getSender();if(p!=null)handle(p,packet);ctx.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(Snapshot.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder(Snapshot::encode).decoder(Snapshot::decode).consumerMainThread((packet,ctx)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->br.com.drakomanico.core.client.CompanionClient.accept(packet));ctx.get().setPacketHandled(true);}).add();
    }
    public static Snapshot query(ServerPlayer p,Request request){
        try{
            CompanionService.State state;String notice="";
            try{state=CompanionService.operate(p,request.action(),request.id());if(request.action()!=0)notice=request.action()==5?"Favorito atualizado":request.action()==6?"Pedido enviado à gestão nativa":request.action()==7?"Vínculo avançou; bônus recalculado":request.action()==4?"Companheiro alimentado":request.action()==1?"Vínculo equipado; invocação é independente":"Vínculo removido";}
            catch(IllegalArgumentException rejected){notice=CompanionRules.clean(rejected.getMessage(),100);state=CompanionService.operate(p,0,null);}
            var all=state.roster().entries();String q=request.query().strip().toLowerCase(Locale.ROOT);
            var filtered=all.stream().filter(e->matches(e,request.category())).filter(e->(e.name()+" "+e.type()).toLowerCase(Locale.ROOT).contains(q)).toList();
            int page=Math.min(request.page(),Math.max(0,(filtered.size()-1)/PAGE_SIZE)),start=page*PAGE_SIZE;
            var row=state.loadout();var pet=all.stream().filter(e->e.id().equals(row.pet())).findFirst().orElse(null);var mount=all.stream().filter(e->e.id().equals(row.mount())).findFirst().orElse(null);
            return new Snapshot(true,state.character(),request.category(),page,filtered.size(),all.size(),state.roster().capacity(),state.roster().reviveUnlocked(),PetVaultRecovery.available(),br.com.drakomanico.core.CoreConfig.COMPANION_RECOVERY_COST.get(),state.bonuses().pet(),state.bonuses().mount(),pet,mount,filtered.subList(start,Math.min(start+PAGE_SIZE,filtered.size())),notice,request.query());
        }catch(IllegalStateException error){CompanionBonuses.clear(p);return new Snapshot(false,null,request.category(),0,0,0,0,false,false,1,"Bônus indisponível","Bônus indisponível",null,null,List.of(),error.getMessage(),request.query());}
    }
    private static boolean matches(CompanionEntry e,int category){return category==4?e.favorite():category==0||e.kind()==(category==1?CompanionRules.Kind.PET:category==2?CompanionRules.Kind.MOUNT:CompanionRules.Kind.OTHER);}
    private static void handle(ServerPlayer p,Request request){
        var budget=request.action()==0?requests:mutations;long now=p.server.overworld().getGameTime();Long previous=budget.get(p.getUUID());if(previous!=null&&now-previous<5)return;budget.put(p.getUUID(),now);
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),query(p,request));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){requests.remove(e.getEntity().getUUID());mutations.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){requests.clear();mutations.clear();}
}


