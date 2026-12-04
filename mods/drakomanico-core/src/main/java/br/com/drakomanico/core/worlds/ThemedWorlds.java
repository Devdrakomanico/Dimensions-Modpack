package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.adventure.ReturnPoint;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.server.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Opt-in new-world policy. Event driven; no tick scans, entity kills or permanent chunk tickets. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class ThemedWorlds {
    public static final ResourceKey<Level> REFUGE=key("refuge"), SOULS=key("souls");
    private static final TagKey<EntityType<?>> RESIDENTS=TagKey.create(Registries.ENTITY_TYPE,new ResourceLocation("drako_worlds","refuge_residents"));
    private static final TagKey<EntityType<?>> FORBIDDEN=TagKey.create(Registries.ENTITY_TYPE,new ResourceLocation("drako_worlds","forbidden_mobs"));
    private static final TagKey<EntityType<?>> SOULS_ENCOUNTERS=TagKey.create(Registries.ENTITY_TYPE,new ResourceLocation("drako_worlds","souls_encounter_mobs"));
    private static final String COMBAT="drako_worlds_last_combat";
    private static boolean active;
    private static final Map<UUID,Long> lastTravel=new HashMap<>();
    private ThemedWorlds(){}
    private static ResourceKey<Level> key(String path){return ResourceKey.create(Registries.DIMENSION,new ResourceLocation("drako_worlds",path));}
    public static boolean active(){return active;}
    @SubscribeEvent public static void beforeLoading(ServerAboutToStartEvent e){
        // Entity NBT can load while spawn chunks prepare, before ServerStartingEvent.
        active=(Boolean.getBoolean("drako.worlds.themed")||br.com.drakomanico.core.AlphaConfig.integrated());
    }
    @SubscribeEvent public static void starting(ServerStartingEvent e){
        active=(Boolean.getBoolean("drako.worlds.themed")||br.com.drakomanico.core.AlphaConfig.integrated())&&e.getServer().getLevel(REFUGE)!=null&&e.getServer().getLevel(SOULS)!=null;
        if((Boolean.getBoolean("drako.worlds.themed")||br.com.drakomanico.core.AlphaConfig.integrated())&&!active)throw new IllegalStateException("Themed worlds flag requires the opt-in dimension pack. Do not start personal saves with this flag.");
        if(active)DrakomanicoCore.LOGGER.info("DRAKO WORLDS038: new-world opt-in enabled; Souls SLU + refuge resident allowlist");
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){active=false;lastTravel.clear();}
    /** Does not inspect chunks or registries from an entity-loading callback. */
    public static boolean allowed(Entity entity,ResourceKey<Level> destination){
        if(!(entity instanceof Mob mob))return true;
        var id=EntityType.getKey(entity.getType());
        if(destination.equals(REFUGE)){
            if(mob instanceof Enemy||mob.getType().getCategory()==MobCategory.MONSTER||mob.getType().is(FORBIDDEN))return false;
            if(!mob.getType().is(RESIDENTS))return false;
            if(mob instanceof TamableAnimal pet)return pet.isTame()&&pet.getOwnerUUID()!=null;
            if(mob instanceof AbstractHorse horse)return horse.isTamed();
            return mob instanceof Animal;
        }
        if(id.getNamespace().equals("slu"))return destination.equals(SOULS);
        // Other mods' global spawn handlers cannot populate the Souls dimension by accident.
        if(destination.equals(SOULS))return id.getNamespace().equals("minecraft")||entity.getType().is(SOULS_ENCOUNTERS);
        return true;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void join(EntityJoinLevelEvent e){
        if(active&&!e.getLevel().isClientSide&&!allowed(e.getEntity(),e.getLevel().dimension()))e.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void travel(EntityTravelToDimensionEvent e){
        if(!active||e.getEntity().level().isClientSide)return;
        if(!allowed(e.getEntity(),e.getDimension())){e.setCanceled(true);return;}
        if(e.getEntity() instanceof ServerPlayer p&&(e.getDimension().equals(REFUGE)||e.getDimension().equals(SOULS)||e.getDimension().equals(br.com.drakomanico.core.dungeon.FortressProtection.DIMENSION))){
            // Entry is consented and journaled through our command, not an untracked external portal.
            if(WorldTravelStore.get(p.server).point(p.getUUID())==null)e.setCanceled(true);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingAttackEvent e){
        if(!active||e.getEntity().level().isClientSide)return;
        if(e.getEntity().level().dimension().equals(REFUGE)&&e.getSource().getEntity()!=null)e.setCanceled(true);
    }
    private static boolean seal(net.minecraft.resources.ResourceLocation id){return id.getNamespace().equals("slu")&&Set.of("sealstone_monster","sealstone_boss","sealstone_npc").contains(id.getPath());}
    private static boolean encounterItem(net.minecraft.resources.ResourceLocation id){return seal(id)||(id.getNamespace().equals("slu")&&id.getPath().startsWith("spawn_magic_"));}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void sealUse(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e){
        if(!active||e.getLevel().isClientSide||e.getLevel().dimension().equals(SOULS))return;
        var block=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.getLevel().getBlockState(e.getPos()).getBlock());
        var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem());
        if(seal(block)||encounterItem(item)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);e.getEntity().sendSystemMessage(Component.literal("[Mundos] Use itens de encontro do SLU somente em Souls. O item foi preservado."));}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void encounterUse(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem e){
        if(active&&!e.getLevel().isClientSide&&!e.getLevel().dimension().equals(SOULS)&&encounterItem(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()))){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);e.getEntity().sendSystemMessage(Component.literal("[Mundos] Use invocações do SLU somente em Souls. O item foi preservado."));}
    }
    @SubscribeEvent public static void combat(LivingDamageEvent e){
        if(!active||e.getEntity().level().isClientSide||e.getAmount()<=0)return;
        long now=e.getEntity().level().getServer().overworld().getGameTime();
        if(e.getEntity() instanceof ServerPlayer p)p.getPersistentData().putLong(COMBAT,now);
        if(e.getSource().getEntity() instanceof ServerPlayer p)p.getPersistentData().putLong(COMBAT,now);
    }
    public static void register(CommandDispatcher<CommandSourceStack> d){
        d.register(Commands.literal("drako").then(Commands.literal("mundos")
            .executes(c->{c.getSource().sendSuccess(()->Component.literal("Mundos temáticos: "+(active?"laboratório ativo — refugio | souls | nether | sair":"desativados; requer candidato e novo mundo de laboratório")),false);return 1;})
            .then(Commands.literal("refugio").executes(c->command(c.getSource(),p->enter(p,REFUGE))))
            .then(Commands.literal("souls").executes(c->command(c.getSource(),p->enter(p,SOULS))))
            .then(Commands.literal("pesadelo").requires(s -> NightmareExpedition.enabled())
                .executes(c -> command(c.getSource(), NightmareExpedition::enter)))
            .then(Commands.literal("nether").executes(c->command(c.getSource(),p->enter(p,Level.NETHER))))
            .then(Commands.literal("fortaleza").executes(c->command(c.getSource(),p->enter(p,br.com.drakomanico.core.dungeon.FortressProtection.DIMENSION))))
            .then(Commands.literal("sair").executes(c->command(c.getSource(),ThemedWorlds::leave)))));
    }
    private interface Action{void run(ServerPlayer p);}
    private static int command(CommandSourceStack s,Action action)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
        try{action.run(s.getPlayerOrException());return 1;}catch(IllegalStateException|IllegalArgumentException ex){s.sendFailure(Component.literal("[Mundos] "+ex.getMessage()));return 0;}
    }
    static void ready(ServerPlayer p){
        if(!active)throw new IllegalStateException("Disponível somente no candidato de mundos temáticos.");
        if(br.com.drakomanico.core.adventure.AllyRecovery.isDowned(p))throw new IllegalStateException("Aguarde o resgate antes de viajar.");
        if(p.isSpectator()||br.com.drakomanico.core.starter.IntroService.pending(p))throw new IllegalStateException("Conclua a criação do personagem antes de viajar.");
        if(p.isPassenger()||p.isVehicle()||!p.isAlive()||p.isSleeping())throw new IllegalStateException("Desmonte e conclua a ação antes de viajar; companheiros não são transportados automaticamente.");
        long now=p.server.overworld().getGameTime();
        if(p.getPersistentData().contains(COMBAT)&&now-p.getPersistentData().getLong(COMBAT)<400)throw new IllegalStateException("Aguarde 20 segundos após o combate.");
        if(now-lastTravel.getOrDefault(p.getUUID(),Long.MIN_VALUE/2)<200)throw new IllegalStateException("Aguarde 10 segundos entre viagens.");
    }
    public static boolean safe(ServerLevel level,BlockPos pos){
        if(!level.getWorldBorder().isWithinBounds(pos)||pos.getY()<=level.getMinBuildHeight()||pos.getY()+1>=level.getMaxBuildHeight())return false;
        var floor=level.getBlockState(pos.below());
        return level.getBlockState(pos).isAir()&&level.getBlockState(pos.above()).isAir()&&floor.isFaceSturdy(level,pos.below(),Direction.UP)
            &&!floor.is(Blocks.MAGMA_BLOCK)&&!floor.is(Blocks.CAMPFIRE)&&!floor.is(Blocks.SOUL_CAMPFIRE)&&!floor.is(Blocks.CACTUS);
    }
    static BlockPos landing(ServerLevel level){
        if(level.getChunkSource().getGenerator() instanceof net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator generator){
            // Reject ocean candidates using base-noise columns, without generating their chunks.
            // Only generate a bounded number of plausible dry landing sites.
            var center=level.getServer().overworld().getSharedSpawnPos();int originX=Math.floorDiv(center.getX(),16)*16,originZ=Math.floorDiv(center.getZ(),16)*16;
            int generated=0,maxHeight=level.getMinBuildHeight();int[][] directions={{0,0},{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
            for(int radius=0;radius<=4096;radius+=128)for(var d:directions){
                if((radius==0&&(d[0]!=0||d[1]!=0))||(radius>0&&d[0]==0&&d[1]==0))continue;
                int x=originX+radius*d[0],z=originZ+radius*d[1];
                int height=generator.getBaseHeight(x,z,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,level,level.getChunkSource().randomState());
                maxHeight=Math.max(maxHeight,height);
                if(height<=generator.getSeaLevel())continue;
                if(++generated>16)break;
                level.getChunk(Math.floorDiv(x,16),Math.floorDiv(z,16));
                // Sample inside this single chunk so a tree at its corner cannot reject all dry land.
                for(int dx=2;dx<=14;dx+=4)for(int dz=2;dz<=14;dz+=4){
                    var pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,new BlockPos(x+dx,0,z+dz));
                    if(safe(level,pos))return pos;
                }
            }
            throw new IllegalStateException("Sem chegada segura; centro "+originX+","+originZ+", altura máxima "+maxHeight+", candidatos secos "+generated+". Nenhum bloco substituído.");
        }
        for(int radius=0;radius<=32;radius+=8)for(int x=-radius;x<=radius;x+=8)for(int z=-radius;z<=radius;z+=8){
            if(radius>0&&Math.abs(x)!=radius&&Math.abs(z)!=radius)continue;
            level.getChunk(Math.floorDiv(x,16),Math.floorDiv(z,16));
            var pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,new BlockPos(x,0,z));if(safe(level,pos))return pos;
        }
        throw new IllegalStateException("Sem chegada segura próxima à origem. Nenhum bloco foi substituído.");
    }
    static BlockPos netherLanding(ServerLevel level,BlockPos origin){
        int cx=Math.floorDiv(origin.getX(),128),cz=Math.floorDiv(origin.getZ(),128);
        var border=level.getWorldBorder();
        for(int radius=0;radius<=1;radius++)for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;
            int x=(cx+dx)*16,z=(cz+dz)*16;
            if(!border.isWithinBounds(new BlockPos(x+8,64,z+8)))continue;
            level.getChunk(cx+dx,cz+dz);
            for(int sample=0;sample<=108;sample++){
                int y=64+(sample%2==0?-1:1)*((sample+1)/2);
                for(int sx=2;sx<=14;sx+=4)for(int sz=2;sz<=14;sz+=4){
                    var pos=new BlockPos(x+sx,y,z+sz);
                    if(!safe(level,pos))continue;
                    var floor=level.getBlockState(pos.below());
                    if(floor.is(net.minecraft.tags.BlockTags.LEAVES)||floor.is(Blocks.BEDROCK))continue;
                    boolean lava=false;
                    for(var side:Direction.Plane.HORIZONTAL){
                        var adjacent=pos.relative(side);
                        if(!level.getFluidState(adjacent).isEmpty()
                           ||!level.getFluidState(adjacent.below()).isEmpty()){lava=true;break;}
                    }
                    if(!lava)return pos;
                }
            }
        }
        throw new IllegalStateException("Sem chegada segura no Nether nesta região. Tente de outro ponto ou use um portal.");
    }

    @SubscribeEvent public static void clearNetherReturn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){
        if(!active||!event.getFrom().equals(Level.NETHER)||!event.getTo().equals(Level.OVERWORLD)
           ||!(event.getEntity() instanceof ServerPlayer p))return;
        var store=WorldTravelStore.get(p.server);
        if(store.point(p.getUUID())!=null){
            store.finish(p.getUUID());
            p.server.overworld().getDataStorage().save();
        }
    }

    public static void enter(ServerPlayer p,ResourceKey<Level> destination){
        ready(p);boolean fortress=destination.equals(br.com.drakomanico.core.dungeon.FortressProtection.DIMENSION);
        boolean nether=destination.equals(Level.NETHER);
        if(nether&&!p.level().dimension().equals(Level.OVERWORLD))throw new IllegalStateException("Para viajar ao Nether pelo Hub, comece no Overworld.");
        if(!nether&&!destination.equals(REFUGE)&&!destination.equals(SOULS)&&!fortress)throw new IllegalArgumentException("Destino desconhecido.");
        if(fortress&&!br.com.drakomanico.core.dungeon.FortressLabBridge.dimensional())throw new IllegalStateException("Fortaleza em preparação; use o mundo Alpha integrado.");
        if(p.level().dimension().equals(destination))throw new IllegalStateException("Você já está neste mundo.");
        if(!p.level().dimension().equals(Level.OVERWORLD)&&!p.level().dimension().equals(REFUGE)&&!p.level().dimension().equals(SOULS))throw new IllegalStateException("Retorne ao Overworld antes de entrar.");
        var fortressState=br.com.drakomanico.core.dungeon.FortressLabStore.get(p.server);
        if(fortressState.participating(p.getUUID()))throw new IllegalStateException("Conclua ou abandone a Fortaleza pelo fluxo da expedição.");
        var level=p.server.getLevel(destination);if(level==null)throw new IllegalStateException("Dimensão ausente.");
        if(fortress&&br.com.drakomanico.core.dungeon.FortressLabBridge.score(p.server,"#built")!=1){
            if(fortressState.started())throw new IllegalStateException("Cenário ausente com expedição registrada; preserve os dados para recuperação.");
            p.sendSystemMessage(Component.literal("[Fortaleza] Preparando o protótipo em sua dimensão. Aguarde a primeira construção."));
            // The void arena has no player tickets yet: load its finite build footprint synchronously.
            for(int cx=-1;cx<=6;cx++)for(int cz=-1;cz<=7;cz++)level.getChunk(cx,cz);
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withLevel(level),"function drakofort:build");
            if(br.com.drakomanico.core.dungeon.FortressLabBridge.score(p.server,"#built")!=1)throw new IllegalStateException("Não foi possível preparar a Fortaleza. Nenhuma viagem realizada.");
        }
        BlockPos pos;
        if(fortress){level.getChunk(3,6);pos=new BlockPos(48,65,108);if(!safe(level,pos))throw new IllegalStateException("Pátio da Fortaleza obstruído; chegada recusada.");}
        else if(nether)pos=netherLanding(level,p.blockPosition());
        else pos=landing(level);
        var store=WorldTravelStore.get(p.server);
        if(store.point(p.getUUID())==null){if(!p.level().dimension().equals(Level.OVERWORLD))throw new IllegalStateException("Retorno não registrado: solicite recuperação administrativa.");store.begin(p.getUUID(),ReturnPoint.of(p));p.server.overworld().getDataStorage().save();}
        p.teleportTo(level,pos.getX()+.5,pos.getY(),pos.getZ()+.5,p.getYRot(),p.getXRot());
        if(!p.level().dimension().equals(destination))throw new IllegalStateException("Viagem recusada; retorno preservado.");
        p.fallDistance=0;lastTravel.put(p.getUUID(),p.server.overworld().getGameTime());
        p.sendSystemMessage(Component.literal("[Mundos] "+(fortress?"Fortaleza — protótipo Alpha; confirme a dificuldade no Hub.":destination.equals(REFUGE)?"Refúgio — construa sua casa.":nether?"Nether — destino hostil. Portais comuns continuam ativos.":"Domínio Souls — território hostil.")+" /drako mundos sair para retornar."));
    }
    public static void leave(ServerPlayer p){
        if (p.level().dimension().equals(NightmareExpedition.DIMENSION))
            throw new IllegalStateException("Use uma Pedra de Retorno para sair do Pesadelo.");
        returnToOrigin(p, () -> {});
    }
    static void returnToOrigin(ServerPlayer p, Runnable onArrival){
        // Recovery must work even during combat. It is restricted to the registered original point.
        if(!active)throw new IllegalStateException("Mundos temáticos desativados.");
        if(br.com.drakomanico.core.adventure.AllyRecovery.isDowned(p))throw new IllegalStateException("Aguarde o resgate antes de viajar.");
        if(p.isPassenger()||p.isVehicle()||!p.isAlive())throw new IllegalStateException("Desmonte antes de retornar.");
        var store=WorldTravelStore.get(p.server);var point=store.point(p.getUUID());if(point==null)throw new IllegalStateException(p.level().dimension().equals(Level.NETHER)?"Sem origem registrada pelo Hub. Use um portal do Nether.":"Sem retorno pendente.");
        var key=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(point.dimension()));var level=p.server.getLevel(key);if(level==null)throw new IllegalStateException("Origem indisponível; retorno preservado.");
        var base=BlockPos.containing(point.x(),point.y(),point.z());BlockPos target=null;
        for(int radius=0;radius<=4&&target==null;radius++)for(int x=-radius;x<=radius&&target==null;x++)for(int z=-radius;z<=radius&&target==null;z++)for(int y=0;y<=3;y++)if(safe(level,base.offset(x,y,z))){target=base.offset(x,y,z);break;}
        if(target==null)throw new IllegalStateException("Origem obstruída. Nenhum bloco alterado; retorno preservado para recuperação.");
        if(p.level().dimension().equals(br.com.drakomanico.core.dungeon.FortressProtection.DIMENSION)&&br.com.drakomanico.core.dungeon.FortressLabBridge.dimensional())br.com.drakomanico.core.dungeon.FortressLabBridge.leave(p);
        p.teleportTo(level,target.equals(base)?point.x():target.getX()+.5,target.getY(),target.equals(base)?point.z():target.getZ()+.5,point.yaw(),point.pitch());
        if(!p.level().dimension().equals(key))throw new IllegalStateException("Retorno recusado; registro preservado.");
        p.fallDistance=0;onArrival.run();store.finish(p.getUUID());p.server.overworld().getDataStorage().save();
        lastTravel.put(p.getUUID(),p.server.overworld().getGameTime());
    }
}
