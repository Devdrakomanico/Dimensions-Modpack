package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.gear.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

/** Explicitly opted-in, named-world-only review fixtures and native screenshots; no OS input. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class WorkshopReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.workshop.review");
    private static int ticks,captureAt,burst,burstAt,detailAt;private static String last="",captureName="",detail="";private static boolean prepared;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(server==null||mc.player==null||mc.level==null)return;
        String world=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString();
        if(!world.equals("DRAKO-WORKSHOP-018")&&!world.equals("DRAKO-ATLAS-BESTIARY-019")&&!world.equals("DRAKO-ADVENTURE-START-020")&&!world.equals("DRAKO-ARRIVAL-021"))return;
        ticks++;
        if(detailAt>0&&ticks>=detailAt&&detail.startsWith("intro-")){
            detailAt=0;
            if(detail.equals("intro-name")&&mc.screen instanceof CharacterCreationScreen){for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.EditBox box)box.setValue("Explorador das Brumas");}
            if(detail.equals("intro-invalid")&&mc.screen instanceof CharacterCreationScreen){for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.EditBox box)box.setValue("Nome demasiado longo para salvar");}
            if((detail.equals("intro-back")||detail.equals("intro-return"))&&(mc.screen instanceof CharacterCreationScreen||mc.screen instanceof TutorialsScreen||mc.screen instanceof ControlsHubScreen))mc.screen.onClose();
            String label=switch(detail){case "intro-finish"->"COMEÇAR A EXPLORAR";case "intro-save"->"SALVAR E CONTINUAR";case "intro-claim"->"RECEBER ESTE KIT";case "intro-edit"->"REVISAR NOME";case "intro-tutorial"->"GUIA DE MONTARIAS";case "intro-controls"->"VER CONTROLES";default->"";};
            if(!label.isEmpty())for(var child:mc.screen.children())if(child instanceof HubTheme.RuneButton b&&b.active&&b.getMessage().getString().equals(label)){b.onPress();break;}
            if((detail.equals("intro-axe")||detail.equals("intro-bow"))&&mc.screen instanceof StarterSelectionScreen){int index=0,target=detail.equals("intro-axe")?1:2;for(var child:mc.screen.children())if(child instanceof HubTheme.RuneButton b&&(b.getMessage().getString().equals("ESCOLHER")||b.getMessage().getString().equals("SELECIONADO"))){if(index++==target){if(b.active)b.onPress();break;}}}
        }
        if(detailAt>0&&ticks>=detailAt&&mc.screen instanceof BestiaryScreen){
            detailAt=0;String label=detail.equals("bestiary-model")?"Modelo":detail.equals("bestiary-compare")?"Comparar":detail.equals("bestiary-empty")?"Favoritos":"";
            for(var child:mc.screen.children())if(child instanceof HubTheme.RuneButton b&&b.getMessage().getString().equals(label)){b.onPress();break;}
        }
        if(detailAt>0&&ticks>=detailAt&&mc.screen instanceof AtlasScreen){
            detailAt=0;String label=detail.equals("atlas-near")?"APROXIMAR":detail.equals("atlas-personal")?"TODOS OS PONTOS":"";
            for(var child:mc.screen.children())if(child instanceof HubTheme.RuneButton b&&b.getMessage().getString().equals(label)){b.onPress();break;}
        }
        if(captureAt>0&&ticks>=captureAt&&(mc.screen!=null||captureName.startsWith("intro-finish"))){shot(mc,captureName);captureAt=0;}
        if(burst>0&&ticks>=burstAt&&mc.screen instanceof GearForgeScreen){shot(mc,"burst-success-"+(12-burst));burst--;burstAt=ticks+2;}
        if(ticks<60||ticks%20!=0)return;
        try{
            var file=FMLPaths.GAMEDIR.get().resolve("workshop-scene.txt");if(!Files.isRegularFile(file))return;
            String request=Files.readString(file).trim();if(request.equals(last))return;
            if(!request.matches("(forge|rune|empty|success|inventory|legacy|atlas|atlas-near|atlas-personal|bestiary|bestiary-empty|bestiary-model|bestiary-compare|intro-name|intro-save|intro-axe|intro-bow|intro-claim|intro-guide|intro-receipt|intro-invalid|intro-edit|intro-back|intro-tutorial|intro-controls|intro-return|intro-finish|quit):[23]"))return;
            last=request;String scene=request.split(":")[0];int gui=Integer.parseInt(request.split(":")[1]);
            if(scene.equals("quit")){
                if(world.equals("DRAKO-ADVENTURE-START-020")||world.equals("DRAKO-ARRIVAL-021")){var id=mc.player.getUUID();server.execute(()->{var p=server.getPlayerList().getPlayer(id);if(p!=null){var status=br.com.drakomanico.core.starter.StarterService.status(p);var profile=br.com.drakomanico.core.profile.ProfileStore.get(server).getOrCreate(id,p.getGameProfile().getName());DrakomanicoCore.LOGGER.info("WORKSHOP REVIEW onboarding name={} claimed={} choice={} arrows={} pigEggs={}",profile.name(),status.claimed(),status.choice(),p.getInventory().countItem(Items.ARROW),p.getInventory().countItem(Items.PIG_SPAWN_EGG));}mc.execute(mc::stop);});}else mc.stop();return;
            }
            if(mc.options.guiScale().get()!=gui){mc.options.guiScale().set(gui);mc.resizeDisplay();}
            captureName=request.replace(':','-');captureAt=ticks+100;
            if(scene.startsWith("intro-")){
                detail=scene;detailAt=ticks+40;
                if(scene.equals("intro-name"))mc.setScreen(new CharacterCreationScreen(null,true));
                else if(scene.equals("intro-invalid"))mc.setScreen(new CharacterCreationScreen(null));
                else if(scene.equals("intro-axe")||scene.equals("intro-bow")||scene.equals("intro-receipt"))mc.setScreen(new StarterSelectionScreen(null));
                else if(scene.equals("intro-guide"))mc.setScreen(new AdventureStartScreen(null));
                return;
            }
            if(scene.startsWith("atlas")){mc.setScreen(new AtlasScreen());detail=scene;detailAt=ticks+40;return;}
            if(scene.startsWith("bestiary")){
                var ownerId=mc.player.getUUID();server.execute(()->{
                    var p=server.getPlayerList().getPlayer(ownerId);if(p==null)return;
                    if(!prepared&&world.equals("DRAKO-ATLAS-BESTIARY-019")){
                        prepared=true;
                        if(br.com.drakomanico.core.companions.PetVaultRoster.read(p).entries().isEmpty()){
                        var necklace=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("pet_vault","pet_necklace"));
                        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(necklace));
                        var wolf=net.minecraft.world.entity.EntityType.WOLF.create(p.serverLevel());wolf.setTame(true);wolf.setOwnerUUID(p.getUUID());wolf.setCustomName(net.minecraft.network.chat.Component.literal("Brasa"));wolf.setNoAi(true);wolf.moveTo(p.getX()+2,p.getY(),p.getZ(),0,0);p.serverLevel().addFreshEntity(wolf);
                        br.com.drakomanico.core.companions.CompanionGameTests.interact(p,wolf);
                        var horse=net.minecraft.world.entity.EntityType.HORSE.create(p.serverLevel());horse.setTamed(true);horse.setOwnerUUID(p.getUUID());horse.setCustomName(net.minecraft.network.chat.Component.literal("Vento"));horse.setNoAi(true);horse.moveTo(p.getX()+3,p.getY(),p.getZ(),0,0);p.serverLevel().addFreshEntity(horse);
                        br.com.drakomanico.core.companions.CompanionGameTests.interact(p,horse);
                        }
                        var roster=br.com.drakomanico.core.companions.PetVaultRoster.read(p);
                        for(var entry:roster.entries())br.com.drakomanico.core.companions.CompanionService.operate(p,1,entry.id());
                        DrakomanicoCore.LOGGER.info("WORKSHOP REVIEW native bestiary entries={}",roster.entries().size());
                    }
                    mc.execute(()->{mc.setScreen(new BestiaryScreen());detail=scene;detailAt=ticks+45;captureAt=ticks+120;});
                });return;
            }
            if(scene.equals("legacy")||scene.equals("inventory")){HubNavigation.open(scene.equals("legacy")?1:0);return;}
            var owner=mc.player.getUUID();server.execute(()->{
                var p=server.getPlayerList().getPlayer(owner);if(p==null)return;
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),"drako admin xp add "+p.getGameProfile().getName()+" 1");
                p.setGameMode(GameType.SURVIVAL);p.setExperienceLevels(30);GearRegistration.open(p);
                if(p.containerMenu instanceof GearMenu m&&!scene.equals("empty")){
                    var sword=new ItemStack(Items.IRON_SWORD);GearData.write(sword,new GearData(1600,2,1,"ember"));m.input.setItem(0,sword);
                    m.input.setItem(1,new ItemStack(scene.equals("rune")?GearRegistration.FROST.get():GearRegistration.STONE.get(),scene.equals("rune")?3:5));m.broadcastChanges();
                    if(scene.equals("success")){
                        boolean ok=m.clickMenuButton(p,1);
                        DrakomanicoCore.LOGGER.info("WORKSHOP REVIEW native ascend={} result={} xp={} tier={}",ok,m.result(),p.experienceLevel,GearData.read(m.input.getItem(0)).orElseThrow().tier());
                        mc.execute(()->{burst=12;burstAt=ticks+4;});
                    }
                }
            });
        }catch(Exception error){DrakomanicoCore.LOGGER.warn("WORKSHOP REVIEW: {}",error.toString());}
    }
    private static void shot(Minecraft mc,String label){String screen=mc.screen==null?"none":mc.screen.getClass().getSimpleName();Screenshot.grab(mc.gameDirectory,"workshop-"+label+".png",mc.getMainRenderTarget(),message->DrakomanicoCore.LOGGER.info("WORKSHOP REVIEW screenshot {} screen={} spectator={} hold={}",label,screen,mc.player!=null&&mc.player.isSpectator(),IntroClient.active()));}
    private WorkshopReview(){}
}
