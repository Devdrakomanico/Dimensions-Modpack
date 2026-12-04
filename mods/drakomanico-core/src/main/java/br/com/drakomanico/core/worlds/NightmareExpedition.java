package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.adventure.ReturnPoint;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID)
public final class NightmareExpedition {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION,
        new ResourceLocation(TravelCatalog.NIGHTMARE_DIMENSION));
    private static final TagKey<EntityType<?>> CONFINED = TagKey.create(Registries.ENTITY_TYPE,
        new ResourceLocation("drako_worlds", "nightmare_only"));
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DrakomanicoCore.MOD_ID);
    public static final net.minecraftforge.registries.RegistryObject<Item> STONE = ITEMS.register("pedra_de_retorno",
        () -> new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)) {
            @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                ItemStack stack = player.getItemInHand(hand);
                if (!inside(level)) return InteractionResultHolder.pass(stack);
                if (player instanceof ServerPlayer serverPlayer) {
                    try {
                        returnWithStone(serverPlayer, stack);
                    } catch (IllegalStateException ex) {
                        player.displayClientMessage(Component.literal(ex.getMessage()), true);
                        return InteractionResultHolder.fail(stack);
                    }
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
        });
    private static final Set<UUID> TRANSFERS = new HashSet<>();
    private static final String LAST_SCARE = "drako_nightmare_last_scare";

    private NightmareExpedition() {}
    public static void registerItem(IEventBus bus) { ITEMS.register(bus); }
    public static boolean enabled() { return Boolean.getBoolean("drako.nightmare.enabled"); }
    private static boolean inside(Level level) { return level.dimension().equals(DIMENSION); }

    private static boolean hasStone(ServerPlayer player) {
        return player.getOffhandItem().is(STONE.get())
            || player.getInventory().items.stream().anyMatch(stack -> stack.is(STONE.get()));
    }

    public static void enter(ServerPlayer player) {
        if (!enabled()) throw new IllegalStateException("O Pesadelo está fechado.");
        ThemedWorlds.ready(player);
        if (!player.level().dimension().equals(Level.OVERWORLD))
            throw new IllegalStateException("Comece a expedição no Overworld.");
        if (!hasStone(player)) throw new IllegalStateException("Leve uma Pedra de Retorno no inventário.");
        var destination = player.server.getLevel(DIMENSION);
        if (destination == null) throw new IllegalStateException("O mundo de laboratório precisa do datapack do Pesadelo.");
        var store = WorldTravelStore.get(player.server);
        if (store.point(player.getUUID()) != null || br.com.drakomanico.core.dungeon.FortressLabStore
                .get(player.server).participating(player.getUUID()))
            throw new IllegalStateException("Conclua a viagem ou expedição anterior.");
        var landing = ThemedWorlds.landing(destination);
        var sanctuary = prepareSanctuary(destination, landing, store);
        store.beginNightmare(player.getUUID(), ReturnPoint.of(player));
        player.server.overworld().getDataStorage().save();
        try {
            move(player, destination, landing);
            if (!inside(player.level())) throw new IllegalStateException("Travessia recusada.");
        } catch (RuntimeException ex) {
            if (!inside(player.level())) {
                store.finish(player.getUUID());
                player.server.overworld().getDataStorage().save();
            }
            throw ex;
        }
        player.sendSystemMessage(Component.literal("Pesadelo. Volte com a Pedra de Retorno. Santuário: "
            + sanctuary.getX() + ", " + sanctuary.getY() + ", " + sanctuary.getZ() + "."));
    }

    static void returnWithStone(ServerPlayer player, ItemStack stone) {
        var store = WorldTravelStore.get(player.server);
        if (!inside(player.level()) || !store.inNightmare(player.getUUID()))
            throw new IllegalStateException("Expedição sem origem registrada.");
        if (!stone.is(STONE.get()) || stone.isEmpty() || !hasStone(player)
                || player.getMainHandItem() != stone && player.getOffhandItem() != stone)
            throw new IllegalStateException("Equipe uma Pedra de Retorno.");
        authorized(player, () -> ThemedWorlds.returnToOrigin(player, () -> {
            stone.shrink(1);
            player.getInventory().setChanged();
        }));
    }

    private static void authorized(ServerPlayer player, Runnable operation) {
        UUID id = player.getUUID();
        if (!TRANSFERS.add(id)) throw new IllegalStateException("Travessia em andamento.");
        try { operation.run(); }
        finally { TRANSFERS.remove(id); }
    }

    private static void move(ServerPlayer player, ServerLevel level, BlockPos pos) {
        authorized(player, () -> player.teleportTo(level, pos.getX() + .5, pos.getY(), pos.getZ() + .5,
            player.getYRot(), player.getXRot()));
        player.fallDistance = 0;
    }

    private static BlockPos prepareSanctuary(ServerLevel level, BlockPos landing, WorldTravelStore store) {
        var known = store.sanctuary();
        if (known != null) return known;
        var hint = landing.offset(96, 0, 0);
        var center = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, hint);
        if (!level.getWorldBorder().isWithinBounds(center) || center.getY() >= level.getMaxBuildHeight() - 4)
            throw new IllegalStateException("Santuário sem posição disponível.");
        for (var pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, -1, 2))) {
            level.setBlockAndUpdate(pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.above(2), Blocks.AIR.defaultBlockState());
        }
        level.setBlockAndUpdate(center, Blocks.LODESTONE.defaultBlockState());
        for (int x : new int[]{-2, 2}) for (int z : new int[]{-2, 2})
            level.setBlockAndUpdate(center.offset(x, 0, z), Blocks.SOUL_TORCH.defaultBlockState());
        store.setSanctuary(center);
        return center;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void limitMobs(EntityJoinLevelEvent event) {
        if (!enabled() || event.getLevel().isClientSide || !(event.getEntity() instanceof Mob mob)) return;
        boolean confined = mob.getType().is(CONFINED);
        if (confined && !inside(event.getLevel()) || inside(event.getLevel()) && !confined
                && !EntityType.getKey(mob.getType()).getNamespace().equals("minecraft")) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void blockTravel(EntityTravelToDimensionEvent event) {
        if (!enabled() || !inside(event.getEntity().level()) && !event.getDimension().equals(DIMENSION)) return;
        if (!(event.getEntity() instanceof ServerPlayer player) || !TRANSFERS.contains(player.getUUID()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void checkChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!enabled() || !(event.getEntity() instanceof ServerPlayer player)
                || TRANSFERS.contains(player.getUUID())
                || !event.getFrom().equals(DIMENSION) && !event.getTo().equals(DIMENSION)) return;
        // Some teleports use ServerPlayer.teleportTo directly instead of the travel event.
        var source = player.server.getLevel(event.getFrom());
        if (source != null) {
            move(player, source, ThemedWorlds.landing(source));
            player.sendSystemMessage(Component.literal("Travessia do Pesadelo recusada."));
        }
    }

    @SubscribeEvent
    public static void resume(PlayerEvent.PlayerRespawnEvent event) {
        if (!enabled() || !(event.getEntity() instanceof ServerPlayer player) || inside(player.level())) return;
        var store = WorldTravelStore.get(player.server);
        if (!store.inNightmare(player.getUUID())) return;
        var level = player.server.getLevel(DIMENSION);
        if (level != null) move(player, level, ThemedWorlds.landing(level));
    }

    @SubscribeEvent
    public static void rescue(PlayerInteractEvent.RightClickBlock event) {
        if (!enabled() || !(event.getEntity() instanceof ServerPlayer player) || !inside(player.level())) return;
        var store = WorldTravelStore.get(player.server);
        if (!event.getPos().equals(store.sanctuary())) return;
        event.setCanceled(true);
        if (hasStone(player) || player.getInventory().getFreeSlot() < 0 || !store.claimRecovery(player.getUUID())) {
            player.displayClientMessage(Component.literal("O santuário só atende uma vez por expedição e exige espaço livre e ausência de pedra."), true);
            return;
        }
        player.getInventory().add(new ItemStack(STONE.get()));
        player.server.overworld().getDataStorage().save();
        player.sendSystemMessage(Component.literal("O santuário lhe concedeu uma Pedra de Retorno."));
    }

    @SubscribeEvent
    public static void mine(BlockEvent.BreakEvent event) {
        if (!enabled() || !(event.getPlayer() instanceof ServerPlayer player) || !inside(player.level())) return;
        var level = player.serverLevel();
        if (event.getState().is(Blocks.LODESTONE)
                && event.getPos().equals(WorldTravelStore.get(player.server).sanctuary())) {
            event.setCanceled(true);
            return;
        }
        if (player.isCreative() || !event.getState().is(BlockTags.LOGS) && !event.getState().is(BlockTags.BASE_STONE_OVERWORLD)) return;
        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (data.contains(LAST_SCARE) && now - data.getLong(LAST_SCARE) < 1400 || level.random.nextInt(96) != 0) return;
        data.putLong(LAST_SCARE, now);
        level.sendParticles(player, ParticleTypes.ELDER_GUARDIAN, true, player.getX(), player.getEyeY(), player.getZ(), 1, 0, 0, 0, 0);
    }

    @SubscribeEvent
    public static void rareStone(LootTableLoadEvent event) {
        if (enabled() && event.getName().getPath().startsWith("chests/")) {
            event.getTable().addPool(LootPool.lootPool().name("drakomanico_return_stone")
                .add(LootItem.lootTableItem(STONE.get())).when(LootItemRandomChanceCondition.randomChance(0.025f)).build());
        }
    }
}
