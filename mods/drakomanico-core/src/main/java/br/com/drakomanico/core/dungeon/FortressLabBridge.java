package br.com.drakomanico.core.dungeon;

import java.util.*;
import java.util.function.IntSupplier;
import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.RpgSystem;
import br.com.drakomanico.core.profile.ProfileStore;
import net.minecraft.commands.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Optional server-only adapter for the isolated flat-world prototype. Disabled by default. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class FortressLabBridge {
    public static final int REWARD=80;
    public static boolean dimensional(){return enabled()&&(Boolean.getBoolean("drako.fortress.dimension")||br.com.drakomanico.core.AlphaConfig.integrated());}
    public static ServerLevel arena(MinecraftServer server){var level=dimensional()?server.getLevel(FortressProtection.DIMENSION):server.overworld();if(level==null)throw new IllegalStateException("Dimensão da Fortaleza ausente.");return level;}
    public static boolean selection(){return enabled()&&(Boolean.getBoolean("drako.fortress.selection")||br.com.drakomanico.core.AlphaConfig.integrated());}
    private record Ready(UUID character,FortressRules.Mode mode){}
    private static final Map<UUID,Ready> ready=new HashMap<>();
    private static final List<net.minecraftforge.event.entity.living.LivingDeathEvent> deaths=new ArrayList<>();
    private static final UUID HEALTH_ID=UUID.nameUUIDFromBytes("drakomanico:fortress_guard_health".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private static final String BOUND="drako_fortress_run";
    public static void choose(ServerPlayer p,FortressRules.Mode mode){lab(p.server);if(!selection()||!region(p)||!p.isAlive()||p.isCreative()||p.isSpectator()||p.isPassenger())throw new IllegalStateException("Escolha no pátio da Fortaleza, em sobrevivência e desmontado.");if(FortressLabStore.get(p.server).started())throw new IllegalStateException("Expedição já congelada; use outra cópia para repetir.");var character=ProfileStore.get(p.server).getOrCreate(p.getUUID(),p.getGameProfile().getName());ready.put(p.getUUID(),new Ready(character.id(),mode));p.sendSystemMessage(Component.literal("[Fortaleza] Escolha confirmada: "+mode+". Todos devem confirmar o mesmo modo antes de iniciar."));}
    private static void scoreSet(MinecraftServer server,String name,int value){var board=server.getScoreboard();var obj=board.getObjective("drkfort");if(obj==null)throw new IllegalStateException("Cenário ausente");board.getOrCreatePlayerScore(name,obj).setScore(value);}
    public static void bind(net.minecraft.world.entity.Mob mob,String role){
        if(!selection()||mob.level()!=arena(mob.getServer())||!mob.getTags().contains("drako_fort_enemy")||mob.getX()<0||mob.getX()>=96||mob.getZ()<0||mob.getZ()>=117)throw new IllegalStateException("Inimigo fora do cenário");
        if(mob.getPersistentData().hasUUID(BOUND))return;var s=FortressLabStore.get(mob.getServer());s.arm(mob.getUUID(),role);mob.getPersistentData().putUUID(BOUND,s.run());mob.addTag("drako_fort_bound");
        if(!role.equals("boss")&&s.plan().health()!=1){var attr=mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);if(attr!=null&&attr.getModifier(HEALTH_ID)==null){attr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(HEALTH_ID,"Fortress difficulty",s.plan().health()-1,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));mob.setHealth(mob.getMaxHealth());}}
        mob.getServer().overworld().getDataStorage().save();
    }
    public static boolean enabled(){return (Boolean.getBoolean("drako.fortress.lab")||br.com.drakomanico.core.AlphaConfig.integrated());}
    public static int score(MinecraftServer server,String holder){
        var scores=server.getScoreboard();var obj=scores.getObjective("drkfort");
        return obj!=null&&scores.hasPlayerScore(holder,obj)?scores.getOrCreatePlayerScore(holder,obj).getScore():0;
    }
    public static boolean region(ServerPlayer p){return p.serverLevel()==arena(p.server)&&p.getX()>=0&&p.getX()<96&&p.getY()>=64&&p.getY()<98&&p.getZ()>=0&&p.getZ()<117;}
    private static void lab(MinecraftServer server){if(!enabled()||score(server,"#built")!=1)throw new IllegalStateException("Disponível somente no cenário da Fortaleza habilitado.");}
    public static UUID start(MinecraftServer server,Collection<ServerPlayer> players){
        lab(server);var s=FortressLabStore.get(server);
        if(s.started()){if(s.completed())throw new IllegalStateException("Expedição já concluída.");return s.run();}
        var eligible=players.stream().filter(p->region(p)&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()).toList();
        if(eligible.isEmpty()||eligible.size()>4)throw new IllegalStateException("Início exige de um a quatro jogadores em sobrevivência/aventura no pátio.");
        var roster=new LinkedHashMap<UUID,UUID>();var profiles=ProfileStore.get(server);
        for(var p:eligible)if(roster.put(p.getUUID(),profiles.getOrCreate(p.getUUID(),p.getGameProfile().getName()).id())!=null)throw new IllegalStateException("Participante duplicado.");
        FortressRules.Mode mode=FortressRules.Mode.NORMAL;if(selection()){Ready first=ready.get(eligible.get(0).getUUID());if(first==null)throw new IllegalStateException("Cada participante precisa confirmar Normal ou Difícil.");mode=first.mode();for(var p:eligible){var choice=ready.get(p.getUUID());if(choice==null||choice.mode()!=mode||!choice.character().equals(roster.get(p.getUUID()))||p.isPassenger())throw new IllegalStateException("Grupo mudou ou possui escolhas diferentes. Confirme novamente.");}}
        var id=selection()?s.start(roster,FortressRules.plan(mode,45)):s.start(roster);scoreSet(server,"#hard",s.plan().mode()==FortressRules.Mode.DIFICIL?1:0);scoreSet(server,"#cgoal",s.plan().chains());scoreSet(server,"#rgoal",s.plan().runes());server.overworld().getDataStorage().save();
        for(var p:eligible){ready.remove(p.getUUID());p.sendSystemMessage(Component.literal("[Fortaleza] Expedição "+s.plan().mode()+" iniciada. Prêmio único: "+s.plan().reward()+" XP do Legado."));}
        return id;
    }
    public static boolean finish(MinecraftServer server){
        lab(server);
        for(var key:List.of("#started","#cseal","#rseal","#gate","#boss","#complete"))if(score(server,key)!=1)throw new IllegalStateException("Conclusão ainda não confirmada pelo laboratório.");
        var s=FortressLabStore.get(server);for(var p:server.getPlayerList().getPlayers())if(!p.isAlive())s.withdraw(p.getUUID());boolean changed=s.finish();server.overworld().getDataStorage().save();
        return changed;
    }
    public static boolean claim(ServerPlayer p){
        lab(p.server);var s=FortressLabStore.get(p.server);
        if(!p.isAlive()||p.isCreative()||p.isSpectator())throw new IllegalStateException("Resgate disponível em sobrevivência/aventura.");
        var profiles=ProfileStore.get(p.server);var character=profiles.getOrCreate(p.getUUID(),p.getGameProfile().getName());
        if(!s.eligible(p.getUUID(),character.id()))throw new IllegalStateException("Este personagem não possui recompensa de conclusão pendente.");
        boolean added=profiles.claimAdventureReward(p.getUUID(),s.run(),s.plan().reward());
        p.server.overworld().getDataStorage().save();
        if(added){RpgSystem.refresh(p,true);p.sendSystemMessage(Component.literal("[Fortaleza] Conclusão registrada: +"+s.plan().reward()+" XP do Legado. Este prêmio não se repete."));}
        return added;
    }
    private static BlockPos exit(ServerPlayer p){
        var level=arena(p.server);level.getChunk(3,6); // One known, already-generated exit chunk; no persistent ticket.
        for(int dy=0;dy<=2;dy++)for(int dx=0;dx<=2;dx++)for(int dz:new int[]{0,-1,1,-2,2}){
            var q=new BlockPos(48+dx,65+dy,108+dz);
            if(level.getBlockState(q.below()).is(Blocks.POLISHED_BLACKSTONE_BRICKS)&&level.getBlockState(q).isAir()&&level.getBlockState(q.above()).isAir())return q;
        }
        throw new IllegalStateException("Saída obstruída. Ponto mantido; libere o caminho do pátio.");
    }
    public static void leave(ServerPlayer p){
        lab(p.server);if(!region(p)&&!(dimensional()&&p.serverLevel()==arena(p.server)))throw new IllegalStateException("Use a saída dentro da Fortaleza.");
        if(p.isPassenger())throw new IllegalStateException("Desmonte antes de usar a saída da Fortaleza.");
        var q=exit(p); // Verify safety before changing participation, items or position.
        p.teleportTo(arena(p.server),q.getX()+.5,q.getY(),q.getZ()+.5,180,0);
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetExperiencePacket(p.experienceProgress,p.totalExperience,p.experienceLevel));ready.remove(p.getUUID());
        try{var s=FortressLabStore.get(p.server);s.withdraw(p.getUUID());p.server.overworld().getDataStorage().save();}
        catch(IllegalStateException e){p.sendSystemMessage(Component.literal("[Fortaleza] Registro protegido; saída mantida disponível."));}
        try{var s=FortressLabStore.get(p.server);if(s.completed()&&s.character(p.getUUID())!=null)claim(p);}
        catch(IllegalArgumentException|IllegalStateException e){p.sendSystemMessage(Component.literal("[Fortaleza] Recompensa pendente/protegida: "+e.getMessage()));}
    }
    private static ServerPlayer sourcePlayer(CommandSourceStack source){if(source.getEntity() instanceof ServerPlayer p)return p;throw new IllegalStateException("Ação exige jogador");}
    private static int command(CommandSourceStack source,IntSupplier action){
        try{return action.getAsInt();}catch(IllegalArgumentException|IllegalStateException e){source.sendFailure(Component.literal("[Fortaleza] "+e.getMessage()));return 0;}
    }
    private static void finishAndReward(MinecraftServer server){
        boolean changed=finish(server);
        if(changed&&selection())server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(arena(server)),"function drakofort:finish_art");
        var state=FortressLabStore.get(server);
        for(var p:server.getPlayerList().getPlayers()){
            if(state.character(p.getUUID())==null)continue;
            try{claim(p);}catch(IllegalArgumentException|IllegalStateException e){
                p.sendSystemMessage(Component.literal("[Fortaleza] Recompensa pendente: "+e.getMessage()));
            }
        }
    }
    @SubscribeEvent public static void register(RegisterCommandsEvent e){
        if(!enabled())return;
        if(selection())e.getDispatcher().register(Commands.literal("drako_fortaleza")
            .then(Commands.literal("normal").executes(c->command(c.getSource(),()->{choose(sourcePlayer(c.getSource()),FortressRules.Mode.NORMAL);return 1;})))
            .then(Commands.literal("dificil").executes(c->command(c.getSource(),()->{choose(sourcePlayer(c.getSource()),FortressRules.Mode.DIFICIL);return 1;})))
            .then(Commands.literal("iniciar").executes(c->command(c.getSource(),()->{var p=sourcePlayer(c.getSource());if(!region(p)||!ready.containsKey(p.getUUID()))throw new IllegalStateException("Confirme sua escolha no pátio.");start(p.server,p.server.getPlayerList().getPlayers());scoreSet(p.server,"#started",1);return 1;})))
            .then(Commands.literal("sair").executes(c->command(c.getSource(),()->{var p=sourcePlayer(c.getSource());if(dimensional())br.com.drakomanico.core.worlds.ThemedWorlds.leave(p);else leave(p);return 1;})))
            .then(Commands.literal("recompensa").executes(c->command(c.getSource(),()->{claim(sourcePlayer(c.getSource()));return 1;})))
            .then(Commands.literal("status").executes(c->command(c.getSource(),()->{var s=FortressLabStore.get(c.getSource().getServer());c.getSource().sendSuccess(()->Component.literal(s.started()?"Fortaleza "+s.plan().mode()+" | Correntes "+s.kills("c")+"/"+s.plan().chains()+" | Runas "+s.kills("r")+"/"+s.plan().runes()+" | Boss "+s.kills("boss")+"/1 | concluída="+s.completed()+" | "+s.plan().reward()+" XP":"Fortaleza: base de teste45; confirme seu modo no pátio. Normal80XP / Difícil100XP."),false);return 1;}))));
        e.getDispatcher().register(Commands.literal("drako_fortress_lab").requires(s->s.hasPermission(2))
            .then(Commands.literal("start").executes(c->command(c.getSource(),()->{start(c.getSource().getServer(),c.getSource().getServer().getPlayerList().getPlayers());return 1;})))
            .then(Commands.literal("finish").executes(c->command(c.getSource(),()->{finishAndReward(c.getSource().getServer());return 1;})))
            .then(Commands.literal("claim").executes(c->{var p=sourcePlayer(c.getSource());return command(c.getSource(),()->{claim(p);return 1;});}))
            .then(Commands.literal("leave").executes(c->{var p=sourcePlayer(c.getSource());return command(c.getSource(),()->{leave(p);return 1;});})));
        if(selection())e.getDispatcher().register(Commands.literal("drako_fortress_bind").requires(s->s.hasPermission(2)).then(Commands.argument("role",com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c->command(c.getSource(),()->{if(!(c.getSource().getEntity() instanceof net.minecraft.world.entity.Mob mob))throw new IllegalStateException("Fonte precisa ser inimigo do cenário");bind(mob,com.mojang.brigadier.arguments.StringArgumentType.getString(c,"role"));return 1;}))));
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(!enabled()||!(e.getEntity() instanceof ServerPlayer p)||score(p.server,"#built")!=1)return;
        try{var s=FortressLabStore.get(p.server);if(s.completed()&&s.character(p.getUUID())!=null)claim(p);}
        catch(IllegalArgumentException|IllegalStateException error){p.sendSystemMessage(Component.literal("[Fortaleza] O registro foi preservado; confira sua recompensa ao sair."));}
    }
    private FortressLabBridge(){}
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void death(net.minecraftforge.event.entity.living.LivingDeathEvent e){if(selection()&&!e.getEntity().level().isClientSide&&e.getEntity().level()==arena(e.getEntity().getServer())&&(e.getEntity() instanceof ServerPlayer||e.getEntity().getPersistentData().hasUUID(BOUND))&&deaths.size()<32)deaths.add(e);}
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void hurt(net.minecraftforge.event.entity.living.LivingHurtEvent e){if(!selection()||e.isCanceled()||!(e.getEntity() instanceof ServerPlayer)||!(e.getSource().getEntity() instanceof net.minecraft.world.entity.Mob mob)||!mob.getPersistentData().hasUUID(BOUND))return;try{var s=FortressLabStore.get(mob.getServer());String role=s.roleOf(mob.getUUID());if(role!=null&&!role.equals("boss")&&s.run().equals(mob.getPersistentData().getUUID(BOUND)))e.setAmount((float)(e.getAmount()*s.plan().damage()));}catch(IllegalStateException ignored){/* Preserve native damage if the expedition record is protected. */}}
    @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ServerTickEvent e){if(!selection()||e.phase!=net.minecraftforge.event.TickEvent.Phase.END||deaths.isEmpty())return;var batch=List.copyOf(deaths);deaths.clear();try{var s=FortressLabStore.get(e.getServer());if(!s.started())return;for(var death:batch){var entity=death.getEntity();if(death.isCanceled()||!entity.isDeadOrDying()||entity.getHealth()>0)continue;if(entity instanceof ServerPlayer p){s.withdraw(p.getUUID());continue;}if(!entity.getPersistentData().hasUUID(BOUND)||!s.run().equals(entity.getPersistentData().getUUID(BOUND)))continue;s.defeated(entity.getUUID());}for(String role:List.of("c","r"))scoreSet(e.getServer(),role.equals("c")?"#ckill":"#rkill",s.kills(role));if(s.encountersDone()&&!s.completed()){scoreSet(e.getServer(),"#complete",1);finishAndReward(e.getServer());}e.getServer().overworld().getDataStorage().save();}catch(IllegalArgumentException|IllegalStateException ex){DrakomanicoCore.LOGGER.warn("FORTRESS encounter advancement suspended: {}",ex.getMessage());}}
    @SubscribeEvent public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent e){ready.clear();deaths.clear();}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){ready.remove(e.getEntity().getUUID());}
}
