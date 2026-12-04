package br.com.drakomanico.core.integration;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.lang.reflect.Proxy;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import mezz.jei.common.config.*;
import mezz.jei.common.network.*;
import mezz.jei.common.util.ServerCommandUtil;

/** Explicit lab only: invoke real pinned JEI permission/give code with permissive config. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class InterfaceIntegrationGameTests {
    private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"JeiProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};return p;}
    private static IServerConfig config(){return (IServerConfig)Proxy.newProxyInstance(IServerConfig.class.getClassLoader(),new Class<?>[]{IServerConfig.class},(proxy,method,args)->method.getReturnType()==boolean.class?true:null);}
    private static ServerPacketContext context(ServerPlayer p,IServerConfig c){var connection=(IConnectionToClient)Proxy.newProxyInstance(IConnectionToClient.class.getClassLoader(),new Class<?>[]{IConnectionToClient.class},(proxy,method,args)->null);return new ServerPacketContext(p,c,connection);}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_jei_survival_refuses_permissive_give(GameTestHelper h)throws Exception{
        var p=player(h);p.setGameMode(GameType.SURVIVAL);p.getInventory().setItem(0,new ItemStack(Items.STONE,2));var c=config();
        h.assertTrue(!ServerCommandUtil.hasPermissionForCheatMode(p,c),"Survival accepted JEI cheats");
        var marker=ServerCommandUtil.class.getDeclaredField("drako$checked");marker.setAccessible(true);h.assertTrue(marker.getBoolean(null),"Pinned server mixin did not run");
        ServerCommandUtil.executeGive(context(p,c),new ItemStack(Items.DIAMOND,3),GiveMode.INVENTORY);
        h.assertTrue(p.getInventory().countItem(Items.DIAMOND)==0&&p.getInventory().countItem(Items.STONE)==2,"Rejected give mutated inventory");
        h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_jei_creative_keeps_native_give(GameTestHelper h){
        var p=player(h);p.setGameMode(GameType.CREATIVE);var c=config();
        h.assertTrue(ServerCommandUtil.hasPermissionForCheatMode(p,c),"Creative test tools blocked");
        ServerCommandUtil.executeGive(context(p,c),new ItemStack(Items.DIAMOND,3),GiveMode.INVENTORY);
        h.assertTrue(p.getInventory().countItem(Items.DIAMOND)==3,"Creative native give broken");h.succeed();
    }
}
