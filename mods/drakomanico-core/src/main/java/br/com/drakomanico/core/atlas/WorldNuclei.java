package br.com.drakomanico.core.atlas;

import java.util.*;
import java.nio.file.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import br.com.drakomanico.core.DrakomanicoCore;

@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class WorldNuclei {
    private static NucleusRules rules=NucleusRules.defaults();private static final Set<UUID> blocked=new HashSet<>();
    public static NucleusRules rules(){return rules;}
    public static void load(){Path file=FMLPaths.CONFIGDIR.get().resolve("drakomanico-world-nuclei.json");try{if(!Files.exists(file))Files.writeString(file,rules.json(),StandardOpenOption.CREATE_NEW);rules=NucleusRules.parse(Files.readString(file));DrakomanicoCore.LOGGER.info("DRAKO NUCLEI: {} nuclei / {} routes configured; native placements preserved",rules.nuclei().size(),rules.routes().size());}catch(Exception ex){DrakomanicoCore.LOGGER.error("DRAKO NUCLEI: invalid config left intact; bundled recommendations used: {}",ex.toString());rules=NucleusRules.defaults();}}
    @SubscribeEvent public static void starting(ServerAboutToStartEvent e){blocked.clear();rules=NucleusRules.defaults();load();}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){blocked.clear();rules=NucleusRules.defaults();}
    @SubscribeEvent public static void logout(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){blocked.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||!rules.enabled()||p.tickCount%rules.interval()!=0||p.isSpectator()||blocked.contains(p.getUUID()))return;
        try{scan(p);}catch(RuntimeException ex){blocked.add(p.getUUID());DrakomanicoCore.LOGGER.error("DRAKO NUCLEI: discovery suspended for this session: {}",ex.toString());}}
    private static void scan(ServerPlayer p){
        var level=p.serverLevel();var chunk=level.getChunkSource().getChunkNow(p.chunkPosition().x,p.chunkPosition().z);if(chunk==null)return;var registry=level.registryAccess().registryOrThrow(Registries.STRUCTURE);var seen=new HashSet<String>();int inspected=0;boolean discovered=false;
        var candidates=new ArrayList<Map.Entry<net.minecraft.world.level.levelgen.structure.Structure,net.minecraft.world.level.levelgen.structure.StructureStart>>(chunk.getAllStarts().entrySet());
        for(var entry:chunk.getAllReferences().entrySet()){for(long pos:entry.getValue()){if(++inspected>32)break;var start=level.getChunkSource().getChunkNow(ChunkPos.getX(pos),ChunkPos.getZ(pos));if(start!=null){var value=start.getStartForStructure(entry.getKey());if(value!=null)candidates.add(Map.entry(entry.getKey(),value));}}if(inspected>32)break;}
        for(var entry:candidates){var start=entry.getValue();if(!start.isValid())continue;var id=registry.getKey(entry.getKey());if(id==null||!rules.routes().containsKey(id.toString()))continue;var pos=start.getChunkPos();if(!seen.add(id+"|"+pos.toLong()))continue;var box=start.getBoundingBox();double nearX=Math.max(box.minX(),Math.min(box.maxX(),p.getX())),nearY=Math.max(box.minY(),Math.min(box.maxY(),p.getY())),nearZ=Math.max(box.minZ(),Math.min(box.maxZ(),p.getZ()));if(p.distanceToSqr(nearX,nearY,nearZ)>rules.radius()*rules.radius())continue;var center=box.getCenter();discovered=DiscoveryStore.get(p.server).discover(p.getUUID(),new DiscoveryStore.Site(id.toString(),level.dimension().location().toString(),pos.x,pos.z,center.getX(),center.getY(),center.getZ()),rules.limit())||discovered;}
        if(discovered)AtlasNetwork.synchronize(p);
    }
    public static void register(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher){dispatcher.register(Commands.literal("drako").then(Commands.literal("nucleos").executes(c->{c.getSource().sendSuccess(()->Component.literal("[Drakomanico] "+rules.nuclei().size()+" núcleos / "+rules.routes().size()+" rotas. Recomendações de nível; geração nativa preservada."),false);return 1;}).then(Commands.literal("recarregar").requires(s->s.hasPermission(2)).executes(c->{load();c.getSource().sendSuccess(()->Component.literal("[Drakomanico] Núcleos recarregados; reabra o Atlas para atualizar."),false);return 1;}))));}
}
