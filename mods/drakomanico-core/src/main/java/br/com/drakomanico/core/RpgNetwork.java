package br.com.drakomanico.core;

import br.com.drakomanico.core.profile.*;
import br.com.drakomanico.core.rpg.Specialization;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

public final class RpgNetwork {
    private RpgNetwork(){}
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(DrakomanicoCore.MOD_ID,"rpg"),()->"6","6"::equals,"6"::equals);
    public record NameRequest(int request,String name){void encode(FriendlyByteBuf b){b.writeVarInt(request);b.writeUtf(name,48);}static NameRequest decode(FriendlyByteBuf b){return new NameRequest(b.readVarInt(),b.readUtf(48));}}
    public record NameResult(int request,boolean accepted,String name,String message){void encode(FriendlyByteBuf b){b.writeVarInt(request);b.writeBoolean(accepted);b.writeUtf(name,48);b.writeUtf(message,256);}static NameResult decode(FriendlyByteBuf b){return new NameResult(b.readVarInt(),b.readBoolean(),b.readUtf(48),b.readUtf(256));}}
    public record Snapshot(String name,int level,long xp,long floor,long next,int points,int vitality,int strength,int dexterity,int spirit,int specialization) {
        public static Snapshot of(CharacterProfile p){var curve=CoreConfig.rules();int level=curve.levelFor(p.xp());return new Snapshot(p.name(),level,p.xp(),curve.xpForLevel(level),level==curve.maxLevel()?curve.xpForLevel(level):curve.xpForLevel(level+1),p.availablePoints(level,CoreConfig.POINTS.get()),p.vitality(),p.strength(),p.dexterity(),p.spirit(),p.specialization().ordinal());}
        void encode(FriendlyByteBuf b){b.writeUtf(name,48);b.writeVarInt(level);b.writeVarLong(xp);b.writeVarLong(floor);b.writeVarLong(next);b.writeVarInt(points);b.writeVarInt(vitality);b.writeVarInt(strength);b.writeVarInt(dexterity);b.writeVarInt(spirit);b.writeVarInt(specialization);}
        static Snapshot decode(FriendlyByteBuf b){return new Snapshot(b.readUtf(48),b.readVarInt(),b.readVarLong(),b.readVarLong(),b.readVarLong(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt());}
    }
    /** Action 0=allocate a point, 1=choose a path, 2=open inventory. No values or items supplied by client. */
    public record Action(int kind,int choice){void encode(FriendlyByteBuf b){b.writeVarInt(kind);b.writeVarInt(choice);}static Action decode(FriendlyByteBuf b){return new Action(b.readVarInt(),b.readVarInt());}}
    public record Equip(String skill,int slot){void encode(FriendlyByteBuf b){b.writeUtf(skill,128);b.writeVarInt(slot);}static Equip decode(FriendlyByteBuf b){return new Equip(b.readUtf(128),b.readVarInt());}}
    public record EquipResult(String skill,int slot,boolean accepted,String message,int cooldown){
        void encode(FriendlyByteBuf b){b.writeUtf(skill,128);b.writeVarInt(slot);b.writeBoolean(accepted);b.writeUtf(message,128);b.writeVarInt(cooldown);}
        static EquipResult decode(FriendlyByteBuf b){return new EquipResult(b.readUtf(128),b.readVarInt(),b.readBoolean(),b.readUtf(128),b.readVarInt());}
    }
    public static void init(){
        CHANNEL.messageBuilder(NameRequest.class,4,NetworkDirection.PLAY_TO_SERVER).encoder(NameRequest::encode).decoder(NameRequest::decode).consumerMainThread((p,c)->{
            var player=c.get().getSender();if(player!=null){var r=ProfileNaming.save(player,p.name());CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new NameResult(p.request(),r.accepted(),r.name(),r.message()));}c.get().setPacketHandled(true);
        }).add();
        CHANNEL.messageBuilder(NameResult.class,5,NetworkDirection.PLAY_TO_CLIENT).encoder(NameResult::encode).decoder(NameResult::decode).consumerMainThread((p,c)->{
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->br.com.drakomanico.core.client.ClientState.named(p));c.get().setPacketHandled(true);
        }).add();
        CHANNEL.messageBuilder(Snapshot.class,0,NetworkDirection.PLAY_TO_CLIENT).encoder(Snapshot::encode).decoder(Snapshot::decode).consumerMainThread((p,c)->{
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->br.com.drakomanico.core.client.ClientState.accept(p));c.get().setPacketHandled(true);
        }).add();
        CHANNEL.messageBuilder(Action.class,1,NetworkDirection.PLAY_TO_SERVER).encoder(Action::encode).decoder(Action::decode).consumerMainThread((p,c)->{
            ServerPlayer player=c.get().getSender();if(player!=null) RpgSystem.action(player,p);c.get().setPacketHandled(true);
        }).add();
        CHANNEL.messageBuilder(Equip.class,2,NetworkDirection.PLAY_TO_SERVER).encoder(Equip::encode).decoder(Equip::decode).consumerMainThread((p,c)->{
            ServerPlayer player=c.get().getSender();if(player!=null){var result=br.com.drakomanico.core.inventory.CombatEquipment.equip(player,p.skill(),p.slot());CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new EquipResult(p.skill(),p.slot(),result.accepted(),result.message(),result.cooldown()));}c.get().setPacketHandled(true);
        }).add();
        CHANNEL.messageBuilder(EquipResult.class,3,NetworkDirection.PLAY_TO_CLIENT).encoder(EquipResult::encode).decoder(EquipResult::decode).consumerMainThread((p,c)->{
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->br.com.drakomanico.core.client.ClientState.equip(p));c.get().setPacketHandled(true);
        }).add();
    }
    public static void send(ServerPlayer p,Snapshot snapshot){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),snapshot);}
}

