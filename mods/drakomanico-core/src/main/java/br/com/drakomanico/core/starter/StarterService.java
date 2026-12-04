package br.com.drakomanico.core.starter;
import java.util.*;
import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.profile.ProfileStore;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Receipt and inventory are saved in the same player.dat, not independent reward files. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class StarterService {
    public static final String KEY="drakomanico_starter_v1";
    private static final Map<UUID,Integer> requests=new HashMap<>();
    public record Result(boolean available,boolean claimed,int choice,String message){}
    private record Delivery(int slot,ItemStack stack){}
    private StarterService(){}
    public static int edition(ServerPlayer p){return p.getPersistentData().getCompound(KEY).getInt("edition")==2?2:1;}
    public static Result status(ServerPlayer p){
        var receipt=p.getPersistentData().getCompound(KEY);
        if(p.getPersistentData().contains(KEY)){
            if(!p.getPersistentData().contains(KEY,Tag.TAG_COMPOUND)||receipt.getInt("schema")!=1||!receipt.getBoolean("claimed")||!receipt.hasUUID("owner")||!receipt.getUUID("owner").equals(p.getUUID())||receipt.getInt("choice")<0||receipt.getInt("choice")>=StarterKit.values().length)return new Result(false,false,-1,"Registro inicial protegido; preserve os dados antes de corrigir.");
            return new Result(false,true,receipt.getInt("choice"),edition(p)==2?"Equipamento inicial já recebido neste mundo.":"Kit de versão anterior já recebido. Esta é a prévia dos kits atuais; não há nova entrega.");
        }
        if(ProfileStore.get(p.server).isBlocked())return new Result(false,false,-1,"Dados de personagem protegidos; equipamento não liberado.");
        if(!StarterKit.available())return new Result(false,false,-1,"Weapons of Miracles indisponível. Nenhum kit foi consumido.");
        return new Result(true,false,-1,"Escolha uma preparação para sua aventura.");
    }
    public static Result claim(ServerPlayer p,int choice){
        if(!p.server.isSameThread())throw new IllegalStateException("Kit exige servidor");
        if(choice<0||choice>=StarterKit.values().length)return new Result(false,false,-1,"Escolha inválida.");
        var current=status(p);if(!current.available())return current;
        if(!p.isAlive()||p.isSpectator()&&!(IntroService.active(p)&&IntroService.named(p)))return new Result(false,false,-1,"Salve seu nome na introdução antes de receber o equipamento.");
        int tick=p.server.getTickCount();var previous=requests.get(p.getUUID());
        if(previous!=null&&tick-previous<20)return new Result(true,false,-1,"Aguarde um instante antes de tentar novamente.");
        requests.put(p.getUUID(),tick);
        var kit=StarterKit.values()[choice];var inventory=p.getInventory();var deliveries=new ArrayList<Delivery>();var gifts=new ArrayList<>(kit.main());gifts.addAll(StarterKit.common());
        Item[] armor={Items.IRON_BOOTS,Items.IRON_LEGGINGS,Items.IRON_CHESTPLATE,Items.IRON_HELMET};
        for(int i=0;i<4;i++){var stack=new ItemStack(armor[i]);if(inventory.getItem(36+i).isEmpty())deliveries.add(new Delivery(36+i,stack));else gifts.add(stack);}
        var free=new ArrayList<Integer>();for(int i=0;i<36;i++)if(inventory.getItem(i).isEmpty())free.add(i);
        if(free.size()<gifts.size())return new Result(true,false,-1,"Libere "+gifts.size()+" espaços vazios na bolsa. Nenhum item foi alterado.");
        for(int i=0;i<gifts.size();i++)deliveries.add(new Delivery(free.get(i),gifts.get(i)));
        var originals=new HashMap<Integer,ItemStack>();deliveries.forEach(d->originals.put(d.slot(),inventory.getItem(d.slot()).copy()));
        Tag old=p.getPersistentData().get(KEY);if(old!=null)old=old.copy();
        try{
            var receipt=new CompoundTag();receipt.putInt("schema",1);receipt.putInt("edition",2);receipt.putBoolean("claimed",true);receipt.putInt("choice",choice);receipt.putUUID("owner",p.getUUID());
            deliveries.forEach(d->inventory.setItem(d.slot(),d.stack()));p.getPersistentData().put(KEY,receipt);inventory.setChanged();
            // Vanilla writes inventory and Forge persistent receipt in one player save.
            p.server.getPlayerList().saveAll();p.containerMenu.broadcastChanges();
            return new Result(false,true,choice,"Preparação entregue. Use o ovo do porquinho, equipe a sela e conduza com a vara com cenoura.");
        }catch(RuntimeException ex){
            originals.forEach(inventory::setItem);if(old==null)p.getPersistentData().remove(KEY);else p.getPersistentData().put(KEY,old);inventory.setChanged();
            DrakomanicoCore.LOGGER.error("DRAKO STARTER: delivery rolled back: {}",ex.toString());return new Result(true,false,-1,"Não foi possível entregar o equipamento. Tente novamente.");
        }
    }
    public static void copyReceipt(Player old,Player replacement){if(old.getPersistentData().contains(KEY,Tag.TAG_COMPOUND))replacement.getPersistentData().put(KEY,old.getPersistentData().getCompound(KEY).copy());}
    @SubscribeEvent public static void clone(PlayerEvent.Clone e){copyReceipt(e.getOriginal(),e.getEntity());}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){requests.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stop(ServerStoppedEvent e){requests.clear();}
}
