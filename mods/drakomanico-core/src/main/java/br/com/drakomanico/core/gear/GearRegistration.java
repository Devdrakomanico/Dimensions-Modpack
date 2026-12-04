package br.com.drakomanico.core.gear;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraftforge.registries.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.network.NetworkHooks;
public final class GearRegistration {
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,DrakomanicoCore.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(ForgeRegistries.MENU_TYPES,DrakomanicoCore.MOD_ID);
    public static final RegistryObject<Item> STONE=ITEMS.register("pedra_do_legado",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> EMBER=ITEMS.register("runa_da_brasa",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> FROST=ITEMS.register("runa_do_gelo",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> GUARD=ITEMS.register("runa_da_guarda",()->new Item(new Item.Properties()));
    public static final RegistryObject<MenuType<GearMenu>> MENU=MENUS.register("legacy_forge",()->IForgeMenuType.create((id,inv,data)->new GearMenu(id,inv)));
    public static void register(IEventBus bus){ITEMS.register(bus);MENUS.register(bus);bus.addListener((net.minecraftforge.event.BuildCreativeModeTabContentsEvent e)->{if(e.getTabKey()==CreativeModeTabs.INGREDIENTS){e.accept(STONE);e.accept(EMBER);e.accept(FROST);e.accept(GUARD);}});}
    public static String rune(ItemStack s){return s.is(EMBER.get())?"ember":s.is(FROST.get())?"frost":s.is(GUARD.get())?"guard":"none";}
    public static boolean material(ItemStack s){return s.is(STONE.get())||!rune(s).equals("none");}
    public static void open(ServerPlayer p){if(p.isAlive()&&!p.isSpectator())NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,player)->new GearMenu(id,inv),Component.literal("Forja do Legado")));}
}
