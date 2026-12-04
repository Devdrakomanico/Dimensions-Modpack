package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.adventure.AdventureStore;
import br.com.drakomanico.core.inventory.CombatEquipment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.*;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;
import java.util.*;

/** Fixed native UI scenes in one opt-in disposable world. Never purchases, equips or enters a Rift. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class TacticsReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.tactics.review");
    private static int tick,at;private static String last="",pending="",beforeInventory="",beforeSkills="",beforeAdventure="",beforeVanillaXP="";
    private static CompoundTag originalPoints;private static LegacyHubScreen combat;
    private static Object ability(Player p)throws Exception{return ((LazyOptional<?>)CombatEquipment.invoke(Class.forName("com.yesman.epicskills.world.capability.AbilityPoints"),"getAbilityPoints",p)).orElse(null);}
    private static String skills(Player p)throws Exception{Object patch=CombatEquipment.invoke(Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities"),"getEntityPatch",p,Class.forName("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch"));return CombatEquipment.invoke(CombatEquipment.invoke(patch,"getSkillCapability"),"serialize").toString();}
    private static String xp(Player p){return p.totalExperience+":"+p.experienceLevel+":"+p.experienceProgress;}
    private static CompoundTag points(Object cap)throws Exception{var nbt=new CompoundTag();CombatEquipment.invoke(cap,"serializeTo",nbt);return nbt;}
    private static void restore(Player p)throws Exception{if(originalPoints!=null){Object cap=ability(p);CombatEquipment.invoke(cap,"deserializeFrom",originalPoints.copy());CombatEquipment.invoke(cap,"markDirty");CombatEquipment.invoke(cap,"sendChanges");}}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(!mc.gameDirectory.toPath().getFileName().toString().equals("tactics-review-client")||server==null||mc.player==null||!server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-TACTICS-026"))return;
        if(++tick%20!=0)return;
        try{
            var file=mc.gameDirectory.toPath().resolve("tactics-scene.txt");if(!Files.isRegularFile(file))return;String cmd=Files.readString(file).trim();
            if(cmd.equals(last)||!cmd.matches("(combat|list|empty|clear|choose|details|scroll|back|zoom|reset|seed|available|available-choose|restore|large-list|list-next|learned-filter|large-details|rifts|guide|entrance|return-guide|scroll-guide|status):[23]|quit"))return;last=cmd;
            if(cmd.equals("quit")){var id=mc.player.getUUID();server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);if(p==null)throw new IllegalStateException("Missing lab owner");restore(p);var result=new LinkedHashMap<String,Object>();result.put("seeded",originalPoints!=null);result.put("beforePoints",originalPoints==null?"":originalPoints.toString());result.put("afterPoints",points(ability(p)).toString());result.put("beforeInventory",beforeInventory);result.put("afterInventory",p.getInventory().save(new ListTag()).toString());result.put("beforeVanillaXP",beforeVanillaXP);result.put("afterVanillaXP",xp(p));result.put("beforeSkills",beforeSkills);result.put("afterSkills",skills(p));result.put("beforeAdventure",beforeAdventure);result.put("afterAdventure",AdventureStore.get(server).save(new CompoundTag()).toString());write(mc,"restored",result);mc.execute(mc::stop);}catch(Exception ex){DrakomanicoCore.LOGGER.error("TACTICS REVIEW restore failed",ex);}});return;}
            mc.options.guiScale().set(Integer.parseInt(cmd.substring(cmd.length()-1)));mc.resizeDisplay();String scene=cmd.split(":")[0];
            if(scene.equals("seed")||scene.equals("restore")){var id=mc.player.getUUID();server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);if(p==null)throw new IllegalStateException("Missing lab owner");if(scene.equals("seed")){if(originalPoints!=null)throw new IllegalStateException("Already seeded");Object cap=ability(p);beforeInventory=p.getInventory().save(new ListTag()).toString();beforeSkills=skills(p);beforeVanillaXP=xp(p);beforeAdventure=AdventureStore.get(server).save(new CompoundTag()).toString();originalPoints=points(cap);CombatEquipment.invoke(cap,"setAbilityPoints",100);CombatEquipment.invoke(cap,"markDirty");CombatEquipment.invoke(cap,"sendChanges");}else restore(p);mc.execute(()->{combat=new LegacyHubScreen(2);mc.setScreen(combat);pending=cmd.replace(':','-');at=tick+100;});}catch(Exception ex){DrakomanicoCore.LOGGER.error("TACTICS REVIEW seed/restore failed",ex);}});return;}
            switch(scene){
                case "combat"->{combat=new LegacyHubScreen(2);mc.setScreen(combat);}
                case "list"->press(mc,"LISTAR TÉCNICAS");
                case "empty"->{for(var child:mc.screen.children())if(child instanceof EditBox box)box.setValue("zz_sem_tecnica_026");}
                case "clear"->press(mc,"LIMPAR BUSCA E FILTRO");
                case "choose","available-choose"->{boolean found=false;for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getWidth()==394){b.onPress();found=true;break;}if(!found)throw new IllegalStateException("No native technique row");}
                case "details"->press(mc,"LER TÉCNICA");
                case "scroll","scroll-guide"->{for(int i=0;i<8;i++)mc.screen.mouseScrolled(0,0,-1);}
                case "back"->mc.screen.onClose();
                case "zoom"->{var l=UiLayout.fit(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());for(int i=0;i<5;i++)mc.screen.mouseScrolled((l.left()+300)*l.scale(),(l.top()+200)*l.scale(),1);}
                case "reset"->press(mc,"REPOR VISTA");
                case "large-list"->{var data=new ExternalHubData();data.refresh(2);int index=0;for(int i=1;i<data.trees.size();i++)if(data.trees.get(i).nodes().size()>data.trees.get(index).nodes().size())index=i;combat=new LegacyHubScreen(2);mc.setScreen(combat);for(int i=0;i<index;i++)press(mc,">");press(mc,"LISTAR TÉCNICAS");}
                case "list-next"->press(mc,">");
                case "learned-filter"->{press(mc,"TODAS");press(mc,"DISPONÍVEIS");}
                case "large-details"->{var data=new ExternalHubData();data.refresh(2);int index=0,length=-1;String selected="";for(int i=0;i<data.trees.size();i++)for(var n:data.trees.get(i).nodes()){int size=data.description(n).length();if(size>length){length=size;index=i;selected=n.id();}}combat=new LegacyHubScreen(2);mc.setScreen(combat);for(int i=0;i<index;i++)press(mc,">");press(mc,"LISTAR TÉCNICAS");for(var child:mc.screen.children())if(child instanceof EditBox box)box.setValue(selected);boolean found=false;for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getWidth()==394){b.onPress();found=true;break;}if(!found)throw new IllegalStateException("Native long-description row missing");press(mc,"LER TÉCNICA");}
                case "available"->{var data=new ExternalHubData();data.refresh(2);int index=-1;for(int i=0;i<data.trees.size();i++)if(data.trees.get(i).nodes().stream().anyMatch(ExternalHubData.Node::canUnlock)){index=i;break;}if(index<0)throw new IllegalStateException("No actual available technique");combat=new LegacyHubScreen(2);mc.setScreen(combat);for(int i=0;i<index;i++)press(mc,">");press(mc,"LISTAR TÉCNICAS");press(mc,"TODAS");}
                case "rifts"->mc.setScreen(new LegacyHubScreen(5));
                case "guide"->press(mc,"GUIA DA RUPTURA");
                case "entrance"->press(mc,"ENTRADA");
                case "return-guide"->press(mc,"RETORNO");
                case "status"->press(mc,"VER STATUS NO CHAT");
                default->throw new IllegalStateException("Unknown fixed scene");
            }
            pending=cmd.replace(':','-');at=tick+60;
        }catch(Exception ex){DrakomanicoCore.LOGGER.warn("TACTICS REVIEW failed",ex);}
    }
    private static void press(Minecraft mc,String label){for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();return;}throw new IllegalStateException("Unavailable native button: "+label);}
    private static Object field(Object obj,String name)throws Exception{var f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
    private static void write(Minecraft mc,String label,Object value)throws Exception{Files.writeString(mc.gameDirectory.toPath().resolve("tactics-"+label+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(value));}
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END||pending.isEmpty()||tick<at)return;var mc=Minecraft.getInstance();String label=pending;pending="";
        Screenshot.grab(mc.gameDirectory,"tactics-"+label+".png",mc.getMainRenderTarget(),m->DrakomanicoCore.LOGGER.info("TACTICS REVIEW screenshot {}",label));
        try{var result=new LinkedHashMap<String,Object>();result.put("screen",mc.screen.getClass().getSimpleName());if(mc.screen instanceof TechniqueDetailsScreen){result.put("documentLines",((List<?>)field(mc.screen,"body")).size());result.put("documentScroll",field(mc.screen,"scroll"));result.put("nativeDescription",field(mc.screen,"description"));}var widgets=new ArrayList<Object>();for(var child:mc.screen.children())if(child instanceof AbstractWidget b&&b.visible)widgets.add(Map.of("label",b.getMessage().getString(),"x",b.getX(),"y",b.getY(),"width",b.getWidth(),"height",b.getHeight(),"active",b.active));result.put("widgets",widgets);var data=new ExternalHubData();data.refresh(2);result.put("points",data.abilityPoints);result.put("conversionCost",data.conversionCost);result.put("trees",data.trees.stream().map(t->Map.of("id",t.id(),"title",t.title(),"nodes",t.nodes().stream().map(n->Map.of("id",n.id(),"title",n.title(),"state",n.state(),"available",n.canUnlock(),"cost",n.cost())).toList())).toList());if(combat!=null)for(String key:List.of("treeIndex","selectedNode","zoom","panX","panY"))result.put(key,field(combat,key));write(mc,label,result);}catch(Exception ex){DrakomanicoCore.LOGGER.error("TACTICS REVIEW evidence failed",ex);}
    }
    private TacticsReview(){}
}
