package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.profile.ProfileStore;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Exact disposable client/world only; native entry and confirmation widgets, no OS input. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class RiftReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.rifts.review");
    private static int ticks,at;private static String last="",pending="",inventory="",profile="",vanillaXP="";private static double x,y,z;private static float yaw,pitch,health;private static GameType mode;
    private static boolean allowed(Minecraft mc){var s=mc.getSingleplayerServer();return ENABLED&&s!=null&&mc.player!=null&&mc.gameDirectory.toPath().getFileName().toString().equals("rifts-review-client")&&s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-RIFTS-031");}
    private static void write(Minecraft mc,String n,Object data)throws Exception{Files.writeString(mc.gameDirectory.toPath().resolve("rifts-"+n+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(data));}
    private static void press(Minecraft mc,String label){for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();return;}throw new IllegalStateException("Unavailable native widget: "+label);}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){var mc=Minecraft.getInstance();if(event.phase!=TickEvent.Phase.END||!allowed(mc)||++ticks%20!=0)return;
        try{var f=mc.gameDirectory.toPath().resolve("rifts-scene.txt");if(!Files.exists(f))return;var cmd=Files.readString(f).trim();if(cmd.equals(last)||!Set.of("prepare","arena","guide","open-confirm","cancel","open-again","confirm","quit").contains(cmd))return;last=cmd;var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
            if(cmd.equals("prepare")){server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);inventory=p.getInventory().save(new ListTag()).toString();profile=ProfileStore.get(server).save(new CompoundTag()).toString();x=p.getX();y=p.getY();z=p.getZ();yaw=p.getYRot();pitch=p.getXRot();health=p.getHealth();vanillaXP=p.experienceLevel+":"+p.totalExperience+":"+p.experienceProgress;mode=p.gameMode.getGameModeForPlayer();
                for(var q:net.minecraft.core.BlockPos.betweenClosed(235,64,235,245,64,245))server.overworld().setBlockAndUpdate(q,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());p.teleportTo(server.overworld(),240.5,65,240.5,180,0);p.setOnGround(true);p.setGameMode(GameType.SURVIVAL);
                if(server.getCommands().performPrefixedCommand(p.createCommandSourceStack(),"drako natal marcar")!=1||server.getCommands().performPrefixedCommand(p.createCommandSourceStack(),"drako ruptura entrar")!=1)throw new IllegalStateException("Native entry refused");
                for(var e:p.serverLevel().getAllEntities())if(e instanceof Mob m&&e.getTags().contains("drako_rift_enemy"))m.setNoAi(true);
                mc.execute(()->{mc.setScreen(new RiftGuideScreen(new LegacyHubScreen(5)));pending=cmd;at=ticks+100;});
            }catch(Exception ex){DrakomanicoCore.LOGGER.error("RIFT REVIEW prepare failed",ex);}});return;}
            if(cmd.equals("quit")){if(inventory.isEmpty())throw new IllegalStateException("Missing baseline");server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);p.closeContainer();p.getInventory().load(TagParser.parseTag("{Items:"+inventory+"}").getList("Items",Tag.TAG_COMPOUND));p.inventoryMenu.broadcastChanges();p.setGameMode(mode);p.setHealth(health);p.fallDistance=0;p.teleportTo(server.overworld(),x,y,z,yaw,pitch);write(mc,"restored",Map.of("beforeInventory",inventory,"afterInventory",p.getInventory().save(new ListTag()).toString(),"beforeProfile",profile,"afterProfile",ProfileStore.get(server).save(new CompoundTag()).toString(),"beforeXP",vanillaXP,"afterXP",p.experienceLevel+":"+p.totalExperience+":"+p.experienceProgress));mc.execute(mc::stop);}catch(Exception ex){DrakomanicoCore.LOGGER.error("RIFT REVIEW restore failed",ex);}});return;}
            switch(cmd){case "arena"->mc.setScreen(null);case "guide"->mc.setScreen(new RiftGuideScreen(new LegacyHubScreen(5)));case "open-confirm","open-again"->press(mc,"SOLICITAR RETORNO");case "cancel"->press(mc,"CANCELAR");case "confirm"->press(mc,"CONFIRMAR RETORNO");default->throw new IllegalArgumentException();}pending=cmd;at=ticks+80;
        }catch(Exception ex){DrakomanicoCore.LOGGER.error("RIFT REVIEW failed",ex);}
    }
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent event){var mc=Minecraft.getInstance();if(event.phase!=TickEvent.Phase.END||!allowed(mc)||pending.isEmpty()||ticks<at)return;String label=pending;pending="";Screenshot.grab(mc.gameDirectory,"rifts-"+label+".png",mc.getMainRenderTarget(),c->{});var s=mc.getSingleplayerServer();var id=mc.player.getUUID();int clientXP=mc.player.experienceLevel;String screen=mc.screen==null?"GAME":mc.screen.getClass().getSimpleName();
        s.execute(()->{try{var p=s.getPlayerList().getPlayer(id);var data=new CompoundTag();br.com.drakomanico.core.adventure.AdventureStore.get(s).save(data);write(mc,label,Map.of("scene",label,"screen",screen,"dimension",p.level().dimension().location().toString(),"position",List.of(p.getX(),p.getY(),p.getZ()),"arenaForcedChunks",s.getLevel(br.com.drakomanico.core.adventure.RiftAdventure.ARENA).getForcedChunks().size(),"profile",ProfileStore.get(s).save(new CompoundTag()).toString(),"adventure",data.toString(),"inventory",p.getInventory().save(new ListTag()).toString(),"vanillaXP",p.experienceLevel+":"+p.totalExperience+":"+p.experienceProgress,"clientLevel",clientXP));}catch(Exception ex){DrakomanicoCore.LOGGER.error("RIFT REVIEW evidence failed",ex);}});
    }
    private RiftReview(){}
}
