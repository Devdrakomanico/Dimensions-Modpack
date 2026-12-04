package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.adventure.AdventureStore;
import br.com.drakomanico.core.inventory.CombatEquipment;
import br.com.drakomanico.core.inventory.CuriosSlots;
import br.com.drakomanico.core.profile.ProfileStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;
import java.util.*;

/** Fixed readonly integration tour in one named disposable client/world. No OS inputs or grants. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class InterfaceReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.interfaces.review");
    private static String last="",pending="",expected="";private static int tick,at;private static boolean baselineRequested;private static Map<String,String> before;
    private static boolean allowed(){return ENABLED&&Minecraft.getInstance().gameDirectory.toPath().getFileName().toString().equals("interface-review-client");}
    private static boolean world(Minecraft mc){var s=mc.getSingleplayerServer();return s!=null&&mc.player!=null&&s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-INTERFACES-028");}
    private static Map<String,String> snapshot(Player p)throws Exception{var out=new TreeMap<String,String>();out.put("inventory",p.getInventory().save(new ListTag()).toString());out.put("xp",p.totalExperience+":"+p.experienceLevel+":"+p.experienceProgress);var server=Minecraft.getInstance().getSingleplayerServer();out.put("profile",ProfileStore.get(server).save(new CompoundTag()).toString());out.put("adventure",AdventureStore.get(server).save(new CompoundTag()).toString());var curios=new TreeMap<String,String>();for(var c:CuriosSlots.create(p))curios.put(c.id()+":"+c.index(),c.slot().getItem().save(new CompoundTag()).toString());out.put("visibleCurios",new com.google.gson.Gson().toJson(curios));Object patch=CombatEquipment.invoke(Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities"),"getEntityPatch",p,Class.forName("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch"));out.put("learnedSkills",CombatEquipment.invoke(CombatEquipment.invoke(patch,"getSkillCapability"),"serialize").toString());return out;}
    private static void write(Minecraft mc,String name,Object data)throws Exception{Files.writeString(mc.gameDirectory.toPath().resolve("interface-"+name+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(data));}
    private static void press(Minecraft mc,String label){for(var c:mc.screen.children())if(c instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();return;}throw new IllegalStateException("Unavailable native button: "+label);}
    private static HubNavigationBar navigation(Minecraft mc){return mc.screen.children().stream().filter(HubNavigationBar.class::isInstance).map(HubNavigationBar.class::cast).findFirst().orElseThrow();}
    private static void navigate(Minecraft mc,int target){var bar=navigation(mc);int group=HubSections.groupOf(target),entry=0;while(HubSections.destination(group,entry)!=target)entry++;bar.mouseClicked(bar.getX()+group*97+12,bar.getY()+10,0);if(HubSections.size(group)>1)bar.mouseClicked(bar.getX()+group*97+12,bar.getY()+28+entry*25+10,0);}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(!allowed()||event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();tick++;
        if(world(mc)&&!baselineRequested){baselineRequested=true;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{before=snapshot(mc.getSingleplayerServer().getPlayerList().getPlayer(id));write(mc,"baseline",before);}catch(Exception ex){DrakomanicoCore.LOGGER.error("INTERFACE REVIEW baseline failed",ex);}});}
        if(tick%20!=0||mc.getOverlay()!=null)return;
        try{var path=mc.gameDirectory.toPath().resolve("interface-scene.txt");if(!Files.isRegularFile(path))return;String cmd=Files.readString(path).trim();
            if(cmd.equals(last)||!cmd.matches("(title|world|inventory|dropdown|dismiss|legacy|attribute|identity|starter|combat|techniques|technique-pick|technique-details|magic|relics|rifts|rift-guide|atlas|catalog|recipe|recipe-back|bestiary|bestiary-help|tutorial-controls|attribute-back|starter-back|technique-back|rift-back|tutorial-back|help-back|back|forge|forge-controls|forge-back|controls|controls-back|tutorials|pause|wide):[234]|quit"))return;
            String scene=cmd.split(":")[0];if(!Set.of("title","world").contains(scene)&&!world(mc))return;last=cmd;
            if(cmd.equals("quit")){if(before==null)throw new IllegalStateException("Missing baseline");if(mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen)screen.onClose();var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{write(mc,"unchanged",Map.of("before",before,"after",snapshot(mc.getSingleplayerServer().getPlayerList().getPlayer(id))));mc.execute(mc::stop);}catch(Exception ex){DrakomanicoCore.LOGGER.error("INTERFACE REVIEW quit failed",ex);}});return;}
            int scale=Integer.parseInt(cmd.substring(cmd.length()-1));if(mc.options.guiScale().get()!=scale){mc.options.guiScale().set(scale);mc.resizeDisplay();}expected="";
            switch(scene){
                case "title"->{if(mc.level!=null)throw new IllegalStateException("World still open");mc.setScreen(new TitleScreen(false));expected="TitleScreen";}
                case "world"->{if(mc.level!=null)throw new IllegalStateException("World already open");mc.createWorldOpenFlows().loadLevel(new TitleScreen(false),"DRAKO-INTERFACES-028");expected="GAME";}
                case "inventory"->{if(mc.screen==null||mc.screen instanceof PauseScreen)HubNavigation.open(0);else navigate(mc,0);expected="DrakoInventoryScreen";}
                case "dropdown"->{var b=navigation(mc);b.mouseClicked(b.getX()+97+12,b.getY()+10,0);expected="DrakoInventoryScreen";}
                case "dismiss"->{if(!navigation(mc).dismiss(256))throw new IllegalStateException("Popup was not open");expected="DrakoInventoryScreen";}
                case "legacy","combat","magic","relics","rifts","atlas","catalog","bestiary","forge","tutorials"->{int target=switch(scene){case "legacy"->1;case "combat"->2;case "magic"->3;case "relics"->4;case "rifts"->5;case "atlas"->6;case "catalog"->7;case "bestiary"->8;case "forge"->9;default->10;};navigate(mc,target);expected=target<=5?"LegacyHubScreen":switch(target){case 6->"AtlasScreen";case 7->"ConstructionScreen";case 8->"BestiaryScreen";case 9->"GearForgeScreen";default->"TutorialsScreen";};}
                case "attribute"->{int n=0;boolean found=false;for(var c:mc.screen.children())if(c instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals("i")){if(n++==1){b.onPress();found=true;break;}}if(!found)throw new IllegalStateException("Native strength info missing");expected="AttributeInfoScreen";}
                case "identity"->{press(mc,"IDENTIDADE");expected="CharacterCreationScreen";}
                case "starter"->{press(mc,"VER EQUIPAMENTO INICIAL");expected="StarterSelectionScreen";}
                case "techniques"->{press(mc,"LISTAR TÉCNICAS");expected="TechniqueListScreen";}
                case "technique-pick"->{boolean found=false;for(var c:mc.screen.children())if(c instanceof Button b&&b.visible&&b.active&&b.getWidth()==394){b.onPress();found=true;break;}if(!found)throw new IllegalStateException("No native technique row");expected="LegacyHubScreen";}
                case "technique-details"->{press(mc,"LER TÉCNICA");expected="TechniqueDetailsScreen";}
                case "rift-guide"->{press(mc,"GUIA DA RUPTURA");expected="RiftGuideScreen";}
                case "recipe"->{for(var c:mc.screen.children())if(c instanceof EditBox box)box.setValue("minecraft:oak_planks");var l=UiLayout.fit(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());mc.screen.mouseClicked((l.left()+203)*l.scale(),(l.top()+139)*l.scale(),0);mc.screen.tick();press(mc,"ABRIR RECEITUÁRIO");expected="RecipeBookScreen";}
                case "recipe-back"->{mc.screen.onClose();expected="ConstructionScreen";}
                case "bestiary-help"->{press(mc,"COMO REGISTRAR");expected="TutorialsScreen";}
                case "tutorial-controls"->{press(mc,"TECLAS");expected="ControlsHubScreen";}
                case "controls"->{press(mc,"CONTROLES");expected="ControlsHubScreen";}
                case "forge-controls"->{if(!(mc.screen instanceof GearForgeScreen))throw new IllegalStateException("Not in forge");HubNavigation.controls();expected="ControlsHubScreen";}
                case "forge-back"->{mc.screen.onClose();expected="GearForgeScreen";}
                case "controls-back"->{mc.screen.onClose();expected="DrakoInventoryScreen";}
                case "attribute-back","starter-back","technique-back","rift-back","tutorial-back","help-back"->{mc.screen.onClose();expected=scene.equals("tutorial-back")?"TutorialsScreen":scene.equals("help-back")?"BestiaryScreen":"LegacyHubScreen";}
                case "back"->mc.screen.onClose();
                case "pause"->{if(mc.screen!=null)mc.screen.onClose();mc.setScreen(new PauseScreen(true));expected="PauseScreen";}
                case "wide"->{mc.getWindow().setWindowed(1920,1080);mc.resizeDisplay();}
                default->throw new IllegalStateException("Unknown fixed scene");
            }
            pending=cmd.replace(':','-');at=tick+(scene.equals("world")?100:60);
        }catch(Exception ex){DrakomanicoCore.LOGGER.error("INTERFACE REVIEW failed",ex);}
    }
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent event){
        if(!allowed()||event.phase!=TickEvent.Phase.END||pending.isEmpty()||tick<at)return;var mc=Minecraft.getInstance();if(mc.getOverlay()!=null)return;String screen=mc.screen==null?"GAME":mc.screen.getClass().getSimpleName();if(!expected.isEmpty()&&!expected.equals(screen))return;
        if(screen.equals("GAME")&&(!world(mc)||before==null))return;String label=pending;pending="";Screenshot.grab(mc.gameDirectory,"interface-"+label+".png",mc.getMainRenderTarget(),c->DrakomanicoCore.LOGGER.info("INTERFACE REVIEW screenshot {}",label));
        try{var result=new LinkedHashMap<String,Object>();result.put("screen",screen);result.put("framebufferWidth",mc.getWindow().getWidth());result.put("framebufferHeight",mc.getWindow().getHeight());result.put("guiScaleOption",mc.options.guiScale().get());var widgets=new ArrayList<Object>();if(mc.screen!=null)for(var c:mc.screen.children())if(c instanceof AbstractWidget b&&b.visible)widgets.add(Map.of("label",b.getMessage().getString(),"active",b.active,"x",b.getX(),"y",b.getY(),"width",b.getWidth(),"height",b.getHeight()));result.put("widgets",widgets);if(mc.screen!=null)for(var c:mc.screen.children())if(c instanceof HubNavigationBar bar)result.put("popupExpanded",bar.expanded());if(mc.player!=null){result.put("containerId",mc.player.containerMenu.containerId);result.put("carried",mc.player.containerMenu.getCarried().save(new CompoundTag()).toString());result.put("profileName",ClientState.profile==null?"":ClientState.profile.name());}write(mc,label,result);}catch(Exception ex){DrakomanicoCore.LOGGER.error("INTERFACE REVIEW evidence failed",ex);}
    }
    private InterfaceReview(){}
}
