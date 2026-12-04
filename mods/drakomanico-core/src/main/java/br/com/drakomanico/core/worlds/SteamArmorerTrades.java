package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.AlphaConfig;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID)
public final class SteamArmorerTrades {
    private SteamArmorerTrades() {}

    @SubscribeEvent
    public static void addOffers(VillagerTradesEvent event) {
        if (!AlphaConfig.integrated() || event.getType() != VillagerProfession.ARMORER) return;

        add(event, 2, "flarerod", 5, Items.BLAZE_POWDER, 2, 8);
        add(event, 2, "watertank", 5, Items.COPPER_INGOT, 3, 8);
        add(event, 3, "socks_boots", 18, Items.IRON_INGOT, 8, 2);
        add(event, 3, "plague_helmet", 24, Items.IRON_INGOT, 12, 2);
        add(event, 4, "slingshot_leggings", 32, Items.IRON_INGOT, 16, 2);
        add(event, 5, "pioneer_chestplate", 40, Items.DIAMOND, 2, 2);
        add(event, 5, "powerengine", 28, Items.BLAZE_ROD, 2, 2);
    }

    private static void add(VillagerTradesEvent event, int level, String path,
                            int emeralds, Item material, int amount, int stock) {
        ResourceLocation id = new ResourceLocation("protection_pixel", path);
        if (!ForgeRegistries.ITEMS.containsKey(id)) return;
        Item result = ForgeRegistries.ITEMS.getValue(id);
        if (result == null || result == Items.AIR) return;
        event.getTrades().get(level).add((trader, random) -> new MerchantOffer(
            new ItemStack(Items.EMERALD, emeralds), new ItemStack(material, amount),
            new ItemStack(result), stock, 10, 0.05f));
        DrakomanicoCore.LOGGER.info("DRAKO STEAM ARMORER: registered {} at tier {}", id, level);
    }
}
