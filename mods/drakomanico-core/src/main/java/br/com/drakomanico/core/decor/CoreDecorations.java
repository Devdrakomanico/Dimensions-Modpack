package br.com.drakomanico.core.decor;

import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CoreDecorations {
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,DrakomanicoCore.MOD_ID);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,DrakomanicoCore.MOD_ID);
    public static final RegistryObject<Block> SEAL=BLOCKS.register("selo_carmesim",()->new CrimsonSealBlock(BlockBehaviour.Properties.copy(Blocks.CHISELED_DEEPSLATE).lightLevel(state->7)));
    public static final RegistryObject<Item> SEAL_ITEM=ITEMS.register("selo_carmesim",()->new BlockItem(SEAL.get(),new Item.Properties()));
    private CoreDecorations(){}
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);ITEMS.register(bus);
        bus.addListener(CoreDecorations::creative);
    }
    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey()==CreativeModeTabs.FUNCTIONAL_BLOCKS)event.accept(SEAL_ITEM);
    }
}
