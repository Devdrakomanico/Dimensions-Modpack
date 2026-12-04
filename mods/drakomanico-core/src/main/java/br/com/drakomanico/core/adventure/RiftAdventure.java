package br.com.drakomanico.core.adventure;

import br.com.drakomanico.core.*;
import br.com.drakomanico.core.profile.ProfileStore;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.*;
import net.minecraftforge.event.server.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.commands.*;

@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class RiftAdventure{
    private RiftAdventure(){}
    public static final ResourceKey<Level> ARENA=ResourceKey.create(Registries.DIMENSION,new ResourceLocation("drakomanico_core","ruptura_carmesim"));
    private static final String RUN_TAG="drakomanico_rift_run";
    private record Death(LivingDeathEvent event,UUID id,UUID run){}
    private static final List<Death> deaths=new ArrayList<>();
    private static final Map<UUID,Integer> portalClicks=new HashMap<>();
    /** Exposes only this player's home and a nearby portal, never an undiscovered structure scan. */
    public static java.util.List<br.com.drakomanico.core.atlas.AtlasPoint> knownAtlasPoints(ServerPlayer player){
        var store=AdventureStore.get(player.server);var points=new java.util.ArrayList<br.com.drakomanico.core.atlas.AtlasPoint>();var home=store.homes.get(player.getUUID());
        if(home!=null)points.add(new br.com.drakomanico.core.atlas.AtlasPoint(UUID.nameUUIDFromBytes("drako-home".getBytes(java.nio.charset.StandardCharsets.UTF_8)),home.dimension(),(int)Math.floor(home.x()),(int)Math.floor(home.y()),(int)Math.floor(home.z()),"Mundo Natal",1));
        var portal=store.portal;if(portal!=null&&portal.dimension().equals(player.level().dimension().location().toString())&&player.distanceToSqr(portal.x(),portal.y(),portal.z())<=128*128)points.add(new br.com.drakomanico.core.atlas.AtlasPoint(UUID.nameUUIDFromBytes("drako-portal".getBytes(java.nio.charset.StandardCharsets.UTF_8)),portal.dimension(),(int)portal.x(),(int)portal.y(),(int)portal.z(),"Portal da Ruptura",2));
        return java.util.List.copyOf(points);
    }
    private static int seconds,grace;
    private static String reportedError;
    private static void tell(ServerPlayer p,String s){p.sendSystemMessage(Component.literal("[Ruptura] "+s));}
    private static ServerLevel arena(MinecraftServer server){var level=server.getLevel(ARENA);if(level==null)throw new IllegalStateException("Dimensão Carmesim ausente; reinicie o servidor com o Core instalado.");return level;}
    private static boolean inside(ServerPlayer p){return p.level().dimension().equals(ARENA);}

    public static void register(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> d){
        d.register(Commands.literal("drako").then(Commands.literal("natal").then(Commands.literal("marcar").executes(c->command(c.getSource(),p->markHome(p))))));
        d.register(Commands.literal("drako").then(Commands.literal("ruptura")
            .executes(c->command(c.getSource(),p->status(p)))
            .then(Commands.literal("status").executes(c->command(c.getSource(),p->status(p))))
            .then(Commands.literal("entrar").executes(c->command(c.getSource(),p->enter(p))))
            .then(Commands.literal("sair").executes(c->command(c.getSource(),p->leave(p))))
            .then(Commands.literal("recompensa").executes(c->command(c.getSource(),p->claim(p))))
            .then(Commands.literal("portal").requires(s->s.hasPermission(2)).executes(c->command(c.getSource(),p->createPortal(p))))
            .then(Commands.literal("cancelar").requires(s->s.hasPermission(2)).executes(c->command(c.getSource(),p->{var s=AdventureStore.get(p.server);abort(p.server,s,"Expedição cancelada pelo administrador.");})))));
    }
    private interface PlayerAction{void run(ServerPlayer p);}
    private static int command(CommandSourceStack source,PlayerAction action)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
        try{action.run(source.getPlayerOrException());return 1;}catch(RuntimeException ex){source.sendFailure(Component.literal("[Ruptura] "+ex.getMessage()));return 0;}
    }
    private static boolean safe(ServerLevel level,BlockPos pos){
        if(!level.getWorldBorder().isWithinBounds(pos)||pos.getY()<=level.getMinBuildHeight()||pos.getY()+1>=level.getMaxBuildHeight())return false;
        var foot=level.getBlockState(pos);var head=level.getBlockState(pos.above());var below=level.getBlockState(pos.below());
        return foot.getCollisionShape(level,pos).isEmpty()&&head.getCollisionShape(level,pos.above()).isEmpty()&&foot.getFluidState().isEmpty()&&head.getFluidState().isEmpty()
            &&foot.isAir()&&head.isAir()&&below.isFaceSturdy(level,pos.below(),Direction.UP)
            &&!below.is(Blocks.MAGMA_BLOCK)&&!below.is(Blocks.CAMPFIRE)&&!below.is(Blocks.SOUL_CAMPFIRE)&&!below.is(Blocks.CACTUS);
    }
    private static void markHome(ServerPlayer p){
        if(inside(p)||p.isPassenger()||!p.onGround()||!safe(p.serverLevel(),p.blockPosition()))throw new IllegalStateException("Marque o Mundo Natal em solo firme, fora da Ruptura.");
        var s=AdventureStore.get(p.server);s.homes.put(p.getUUID(),ReturnPoint.of(p));s.setDirty();p.server.overworld().getDataStorage().save();tell(p,"Mundo Natal marcado. Seu inventário continua com você.");
    }
    private static void status(ServerPlayer p){var s=AdventureStore.get(p.server);var r=s.run;
        tell(p,r==null?"Nenhuma expedição. Marque /drako natal marcar e use o Portal Carmesim.":"Expedição "+r.phase+" • "+r.enemies.size()+" inimigos • "+r.members.size()+"/8 participantes. /drako ruptura sair para retornar.");
    }
    private static void createPortal(ServerPlayer p){
        if(inside(p))throw new IllegalStateException("Crie o portal no Mundo Natal.");var s=AdventureStore.get(p.server);if(s.portal!=null)throw new IllegalStateException("Já há um portal registrado em "+s.portal.dimension()+" "+(int)s.portal.x()+", "+(int)s.portal.y()+", "+(int)s.portal.z()+".");
        var base=p.blockPosition().relative(p.getDirection(),4);var level=p.serverLevel();
        if(!safe(level,base))throw new IllegalStateException("O centro do portal precisa de chão firme e espaço livre quatro blocos à frente.");
        for(int x=-2;x<=2;x++)for(int y=0;y<=5;y++)if(!level.getBlockState(base.offset(x,y,0)).isAir())throw new IllegalStateException("Reserve uma área vazia de 5 por 6 para o portal.");
        portalBlocks(level,base);s.portal=new ReturnPoint(level.dimension().location().toString(),base.getX(),base.getY(),base.getZ(),0,0);s.setDirty();level.getDataStorage().save();p.server.overworld().getDataStorage().save();
        tell(p,"Portal Carmesim criado. Clique no vidro rubro para entrar (mão principal).");
    }
    private static void portalBlocks(ServerLevel level,BlockPos base){for(int x=-2;x<=2;x++)for(int y=0;y<=5;y++){
        boolean edge=Math.abs(x)==2||y==0||y==5;
        level.setBlock(base.offset(x,y,0),(edge?((x==0||y==0||y==5)?Blocks.CRYING_OBSIDIAN:Blocks.POLISHED_BLACKSTONE_BRICKS):Blocks.RED_STAINED_GLASS).defaultBlockState(),3);
    }}
    private static boolean portalHit(ReturnPoint portal,Level level,BlockPos pos){return portal!=null&&portal.dimension().equals(level.dimension().location().toString())&&Math.abs(pos.getX()-portal.x())<=2&&pos.getZ()==(int)portal.z()&&pos.getY()>=portal.y()&&pos.getY()<=portal.y()+5;}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void click(PlayerInteractEvent.RightClickBlock e){
        if(e.getLevel().isClientSide||!(e.getEntity() instanceof ServerPlayer p))return;
        var recent=portalClicks.get(p.getUUID());
        if(recent!=null&&p.server.getTickCount()-recent<20){e.setUseBlock(Event.Result.DENY);e.setUseItem(Event.Result.DENY);e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);p.inventoryMenu.broadcastFullState();return;}
        if(e.getHand()!=InteractionHand.MAIN_HAND)return;
        try{var s=AdventureStore.get(p.server);boolean exit=inside(p)&&Math.abs(e.getPos().getX())<=2&&e.getPos().getZ()==12&&e.getPos().getY()>=81&&e.getPos().getY()<=86;
            if(!exit&&!portalHit(s.portal,e.getLevel(),e.getPos()))return;
            portalClicks.put(p.getUUID(),p.server.getTickCount());
            e.setUseBlock(Event.Result.DENY);e.setUseItem(Event.Result.DENY);e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);if(exit)leave(p);else enter(p);
            p.inventoryMenu.broadcastFullState();
        }catch(RuntimeException ex){tell(p,ex.getMessage());}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void heldItem(PlayerInteractEvent.RightClickItem e){
        if(e.getEntity() instanceof ServerPlayer p){var tick=portalClicks.get(p.getUUID());if(tick!=null&&p.server.getTickCount()-tick<20){e.setCanceled(true);e.setCancellationResult(InteractionResult.FAIL);p.inventoryMenu.broadcastFullState();}}
    }
    private static void prepare(ServerLevel level,AdventureStore s){if(s.prepared)return;
        for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.BEDROCK.defaultBlockState(),3);
            level.setBlock(new BlockPos(x,80,z),((x%5==0&&z%5==0)?Blocks.SEA_LANTERN:((x+z)%3==0?Blocks.CHISELED_POLISHED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS)).defaultBlockState(),3);
            if(Math.abs(x)==15||Math.abs(z)==15)for(int y=81;y<=84;y++)level.setBlock(new BlockPos(x,y,z),(y==84?Blocks.RED_STAINED_GLASS:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState(),3);
        }
        portalBlocks(level,new BlockPos(0,81,12));s.prepared=true;s.setDirty();
    }
    private static void force(ServerLevel level,boolean value){for(int x=-1;x<=0;x++)for(int z=-1;z<=0;z++)level.setChunkForced(x,z,value);}
    private static void enter(ServerPlayer p){
        if(br.com.drakomanico.core.worlds.ThemedWorlds.active()&&br.com.drakomanico.core.worlds.WorldTravelStore.get(p.server).point(p.getUUID())!=null)throw new IllegalStateException("Retorne primeiro com /drako mundos sair; depois entre na Carmesim.");
        var s=AdventureStore.get(p.server);if(inside(p))throw new IllegalStateException("Você já está na Ruptura. /drako ruptura status ou sair.");
        if(p.isCreative()||p.isSpectator()||p.isPassenger()||!p.isAlive())throw new IllegalStateException("Entre em sobrevivência/aventura, vivo e sem montaria.");
        if(s.returns.containsKey(p.getUUID()))throw new IllegalStateException("Finalize seu retorno pendente com /drako ruptura sair.");
        if(p.serverLevel().getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL)throw new IllegalStateException("A Ruptura exige dificuldade Fácil, Normal ou Difícil.");
        if(!s.homes.containsKey(p.getUUID()))markHome(p);
        var level=arena(p.server);prepare(level,s);
        boolean fresh=s.run==null||!s.run.active();
        if(fresh)s.run=new RiftRun(UUID.randomUUID());
        s.run.join(p.getUUID());s.returns.put(p.getUUID(),s.homes.get(p.getUUID()));s.setDirty();force(level,true);
        p.server.overworld().getDataStorage().save();p.teleportTo(level,0.5,81,8.5,180,0);syncExperience(p);
        if(fresh){try{spawn(level,s);}catch(RuntimeException ex){abort(p.server,s,"Falha ao preparar os inimigos; nenhuma recompensa concedida.");throw ex;}}
        tell(p,"Ruptura Carmesim: derrote a onda e o Guardião. Recompensa: 40 XP por participante. Status: /drako ruptura. Saída: vidro ao fundo ou /drako ruptura sair.");
    }
    private static void spawn(ServerLevel level,AdventureStore s){var r=s.run;var ids=new ArrayList<UUID>();
        EntityType<?>[] types=r.phase==RiftRun.Phase.WAVE?new EntityType<?>[]{EntityType.HUSK,EntityType.HUSK,EntityType.HUSK,EntityType.SKELETON}:new EntityType<?>[]{EntityType.RAVAGER};
        int[] xs={-7,7,-5,5};
        for(int i=0;i<types.length;i++){
            var entity=types[i].create(level);if(!(entity instanceof Mob mob))throw new IllegalStateException("Inimigo indisponível.");
            mob.moveTo(xs[i]+0.5,81,-5.5,0,0);mob.finalizeSpawn(level,level.getCurrentDifficultyAt(mob.blockPosition()),MobSpawnType.EVENT,null,null);
            mob.setPersistenceRequired();mob.getPersistentData().putUUID(RUN_TAG,r.id);mob.addTag("drako_rift_enemy");
            if(r.phase==RiftRun.Phase.BOSS){mob.setCustomName(Component.literal("Guardião Carmesim"));mob.setCustomNameVisible(true);}
            if(!level.addFreshEntity(mob))throw new IllegalStateException("Não foi possível criar o encontro.");ids.add(mob.getUUID());
        }
        r.arm(ids);s.setDirty();broadcast(level.getServer(),r,r.phase==RiftRun.Phase.WAVE?"Onda iniciada: 3 husks e 1 esqueleto.":"O Guardião Carmesim despertou!");
    }
    private static void broadcast(MinecraftServer server,RiftRun r,String text){for(var id:r.members){var p=server.getPlayerList().getPlayer(id);if(p!=null)tell(p,text);}}
    private static void cleanup(ServerLevel level,UUID run){var owned=new ArrayList<Entity>();for(var e:level.getAllEntities())if(e instanceof Mob&&e.getPersistentData().hasUUID(RUN_TAG)&&e.getPersistentData().getUUID(RUN_TAG).equals(run))owned.add(e);owned.forEach(Entity::discard);}
    private static void abort(MinecraftServer server,AdventureStore s,String reason){if(s.run==null||!s.run.active())return;var r=s.run;r.fail();r.enemies.clear();s.setDirty();var level=server.getLevel(ARENA);if(level!=null){cleanup(level,r.id);force(level,false);}broadcast(server,r,reason+" Use /drako ruptura sair.");server.overworld().getDataStorage().save();}
    private static void leave(ServerPlayer p){
        var s=AdventureStore.get(p.server);var destination=s.returns.get(p.getUUID());if(destination==null)throw new IllegalStateException("Sem retorno de expedição pendente.");
        var key=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(destination.dimension()));var level=p.server.getLevel(key);
        if(level==null)throw new IllegalStateException("Dimensão de retorno indisponível; ponto preservado.");
        BlockPos base=BlockPos.containing(destination.x(),destination.y(),destination.z()),target=safe(level,base)?base:null;
        for(int dy=0;dy<=3&&target==null;dy++)for(int dx=-2;dx<=2&&target==null;dx++)for(int dz=-2;dz<=2&&target==null;dz++){var q=base.offset(dx,dy,dz);if(safe(level,q))target=q;}
        if(target==null)throw new IllegalStateException("Retorno obstruído. Libere o chão e dois blocos de altura no Mundo Natal; ponto preservado.");
        p.teleportTo(level,target.getX()+0.5,target.getY(),target.getZ()+0.5,destination.yaw(),destination.pitch());syncExperience(p);
        s.returns.remove(p.getUUID());var r=s.run;if(r!=null&&r.active()&&r.members.contains(p.getUUID())){r.withdrawn.add(p.getUUID());if(r.members.stream().noneMatch(r::eligible))abort(p.server,s,"Todos os participantes saíram.");}
        s.setDirty();p.server.overworld().getDataStorage().save();claim(p);tell(p,"Retorno ao Mundo Natal concluído. Inventário mantido pelo Minecraft.");
    }
    // Dimension respawn replaces the client player; resend the unchanged vanilla XP snapshot.
    private static void syncExperience(ServerPlayer p){p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetExperiencePacket(p.experienceProgress,p.totalExperience,p.experienceLevel));}
    private static void claim(ServerPlayer p){var s=AdventureStore.get(p.server);var pending=s.pendingRewards.get(p.getUUID());if(pending==null||pending.isEmpty()){tell(p,"Nenhuma recompensa de conclusão pendente.");return;}
        var profiles=ProfileStore.get(p.server);profiles.getOrCreate(p.getUUID(),p.getGameProfile().getName());
        for(var id:List.copyOf(pending)){
            boolean added=profiles.claimAdventureReward(p.getUUID(),id,40);
            // Save the XP+claim ledger before removing its recoverable pending entry.
            p.server.overworld().getDataStorage().save();pending.remove(id);s.setDirty();p.server.overworld().getDataStorage().save();if(added)tell(p,"Ruptura concluída: recompensa de 40 XP registrada uma única vez (limite total respeitado).");
        }RpgSystem.refresh(p,true);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){if(e.getEntity().level().isClientSide||!e.getEntity().level().dimension().equals(ARENA)||!e.getEntity().getPersistentData().hasUUID(RUN_TAG))return;
        deaths.add(new Death(e,e.getEntity().getUUID(),e.getEntity().getPersistentData().getUUID(RUN_TAG)));
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var server=e.getServer();
        try{var s=AdventureStore.get(server);var r=s.run;
            for(var death:deaths)if(r!=null&&r.id.equals(death.run())&&!death.event().isCanceled()&&death.event().getEntity().isDeadOrDying()&&death.event().getEntity().getHealth()<=0&&r.death(death.id()))s.setDirty();deaths.clear();
            if(++seconds<20)return;seconds=0;if(grace>0)grace--;
            if(s.portal!=null){var l=server.getLevel(ResourceKey.create(Registries.DIMENSION,new ResourceLocation(s.portal.dimension())));if(l!=null&&l.hasChunkAt(BlockPos.containing(s.portal.x(),s.portal.y(),s.portal.z())))l.sendParticles(ParticleTypes.CRIMSON_SPORE,s.portal.x()+0.5,s.portal.y()+2.5,s.portal.z()+0.5,8,1,1.5,0.2,0);}
            if(r==null||!r.active())return;var level=arena(server);force(level,true);
            if(r.armed&&r.enemies.isEmpty()&&r.advance()){
                s.setDirty();if(r.phase==RiftRun.Phase.BOSS){try{spawn(level,s);}catch(RuntimeException ex){abort(server,s,"Não foi possível preparar o Guardião; nenhuma recompensa concedida.");throw ex;}}else{
                    for(var id:r.members)if(r.eligible(id))s.pendingRewards.computeIfAbsent(id,k->new LinkedHashSet<>()).add(r.id);
                    s.setDirty();server.overworld().getDataStorage().save();force(level,false);broadcast(server,r,"Vitória! Retorne pelo portal. Recompensa de conclusão disponível.");
                    for(var id:r.members){var p=server.getPlayerList().getPlayer(id);if(p!=null&&r.eligible(id))claim(p);}return;
                }
            }
            long online=r.members.stream().filter(r::eligible).map(id->server.getPlayerList().getPlayer(id)).filter(p->p!=null&&inside(p)).count();
            if(online==0){if(++r.idleSeconds>=300)abort(server,s,"Expedição encerrada após 5 minutos sem participantes presentes.");}
            else{r.idleSeconds=0;if(++r.elapsedSeconds>=900)abort(server,s,"Tempo de expedição esgotado (15 minutos).");}
            s.setDirty();
            if(grace==0&&r.active()&&r.armed)for(var id:r.enemies)if(level.getEntity(id)==null){abort(server,s,"Um inimigo não pôde ser recuperado; expedição interrompida sem prêmio.");break;}
        }catch(RuntimeException ex){deaths.clear();if(!Objects.equals(reportedError,ex.getMessage())){reportedError=ex.getMessage();DrakomanicoCore.LOGGER.error("DRAKO RIFT: {}",reportedError);}}
    }
    @SubscribeEvent public static void started(ServerStartedEvent e){seconds=0;grace=15;reportedError=null;try{var s=AdventureStore.get(e.getServer());if(s.run!=null&&s.run.active())force(arena(e.getServer()),true);}catch(RuntimeException ex){DrakomanicoCore.LOGGER.error("DRAKO RIFT recovery: {}",ex.getMessage());}}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){deaths.clear();portalClicks.clear();seconds=0;grace=0;reportedError=null;}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){
        // A protected reward/profile must never block the independent safe-return path.
        try{var s=AdventureStore.get(p.server);if(s.returns.containsKey(p.getUUID())){if(s.run!=null&&s.run.active()&&s.run.eligible(p.getUUID())&&inside(p))tell(p,"Expedição retomada. "+s.run.enemies.size()+" inimigos restantes.");else leave(p);}}
        catch(RuntimeException ex){tell(p,ex.getMessage());}
        try{claimQuiet(p,AdventureStore.get(p.server));}catch(RuntimeException ex){tell(p,"Recompensa pendente; "+ex.getMessage());}
    }}
    private static void claimQuiet(ServerPlayer p,AdventureStore s){if(s.pendingRewards.containsKey(p.getUUID())&&!s.pendingRewards.get(p.getUUID()).isEmpty())claim(p);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p){try{var s=AdventureStore.get(p.server);if(s.returns.containsKey(p.getUUID()))leave(p);}catch(RuntimeException ex){tell(p,ex.getMessage());}}}
    @SubscribeEvent public static void explosion(ExplosionEvent.Detonate e){if(e.getLevel().dimension().equals(ARENA))e.getAffectedBlocks().clear();}
    @SubscribeEvent public static void breakBlock(BlockEvent.BreakEvent e){if(!e.getPlayer().isCreative()&&e.getLevel() instanceof ServerLevel l){try{var s=AdventureStore.get(l.getServer());if(l.dimension().equals(ARENA)||portalHit(s.portal,l,e.getPos()))e.setCanceled(true);}catch(RuntimeException ignored){}}}
}
