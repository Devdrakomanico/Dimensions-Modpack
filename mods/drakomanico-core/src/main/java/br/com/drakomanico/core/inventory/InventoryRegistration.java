package br.com.drakomanico.core.inventory;

import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.*;

public final class InventoryRegistration {
    private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(ForgeRegistries.MENU_TYPES,DrakomanicoCore.MOD_ID);
    public static final RegistryObject<MenuType<DrakoInventoryMenu>> MENU=MENUS.register("inventory",()->IForgeMenuType.create((id,inv,data)->new DrakoInventoryMenu(id,inv)));
    private InventoryRegistration(){}
    public static void register(IEventBus bus){MENUS.register(bus);}
    public static void open(ServerPlayer player){
        if(player.isSpectator())return;
        NetworkHooks.openScreen(player,new SimpleMenuProvider((id,inv,p)->new DrakoInventoryMenu(id,inv),Component.literal("Legado de Vermilion")));
    }
}
