package br.com.drakomanico.core.client;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.*;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;

/** Named disposable UI lab, native widgets/hit testing only; never OS inputs or item grants. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class CatalogReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.catalog.review");private static int tick,at;private static String last="",pending="",inventory="";
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(!mc.gameDirectory.toPath().getFileName().toString().equals("catalog-review-client")||server==null||mc.player==null||!server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-CATALOG-024"))return;
        if(++tick%20!=0)return;
        try{
            Path scene=mc.gameDirectory.toPath().resolve("catalog-scene.txt");if(!Files.isRegularFile(scene))return;String cmd=Files.readString(scene).trim();
            if(cmd.equals(last)||!cmd.matches("(all|weapons|armor|mods|mod-empty|mod-search|mod-apply|empty|clear|planks|cooking|unobtainable|back):[23]|quit"))return;
            last=cmd;if(inventory.isEmpty())inventory=mc.player.getInventory().save(new ListTag()).toString();
            if(cmd.equals("quit")){Files.writeString(mc.gameDirectory.toPath().resolve("catalog-inventory.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(java.util.Map.of("before",inventory,"after",mc.player.getInventory().save(new ListTag()).toString())));mc.stop();return;}
            mc.options.guiScale().set(Integer.parseInt(cmd.substring(cmd.length()-1)));mc.resizeDisplay();String action=cmd.split(":")[0];
            if(action.equals("back")){mc.screen.onClose();}
            else if(action.equals("clear")){press(mc,"LIMPAR FILTROS");}
            else if(action.equals("mods")){press(mc,"ESCOLHER MOD");}
            else if(action.equals("mod-empty")||action.equals("mod-search")){search(mc,action.equals("mod-empty")?"zz_sem_origem_024":"wom");}
            else if(action.equals("mod-apply")){var layout=UiLayout.fit(mc.screen.width,mc.screen.height);for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getX()==layout.left()+195&&b.getY()==layout.top()+139){b.onPress();break;}}
            else{
                mc.setScreen(new ConstructionScreen());
                if(action.equals("weapons"))press(mc,"Armas");else if(action.equals("armor"))press(mc,"Armaduras");
                else if(action.equals("empty"))search(mc,"zz_sem_item_024");
                else if(java.util.Set.of("planks","cooking","unobtainable").contains(action)){
                    search(mc,switch(action){case "planks"->"minecraft:oak_planks";case "cooking"->"minecraft:cooked_beef";default->"minecraft:bedrock";});
                    var layout=UiLayout.fit(mc.screen.width,mc.screen.height);mc.screen.mouseClicked((layout.left()+203)*layout.scale(),(layout.top()+139)*layout.scale(),0);mc.screen.tick();press(mc,"ABRIR RECEITUÁRIO");
                }
            }
            pending=cmd.replace(':','-');at=tick+60;
        }catch(Exception ex){DrakomanicoCore.LOGGER.warn("CATALOG REVIEW failed",ex);}
    }
    private static void press(Minecraft mc,String label){for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();return;}throw new IllegalStateException("Unavailable native button: "+label);}
    private static void search(Minecraft mc,String text){for(var child:mc.screen.children())if(child instanceof EditBox box){box.setValue(text);return;}throw new IllegalStateException("Search unavailable");}
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END||pending.isEmpty()||tick<at)return;var mc=Minecraft.getInstance();String label=pending,screen=mc.screen.getClass().getSimpleName();pending="";
        Screenshot.grab(mc.gameDirectory,"catalog-"+label+".png",mc.getMainRenderTarget(),m->DrakomanicoCore.LOGGER.info("CATALOG REVIEW screenshot {} screen={}",label,screen));
        var widgets=new java.util.ArrayList<Object>();for(var child:mc.screen.children())if(child instanceof AbstractWidget b&&b.visible)widgets.add(java.util.Map.of("label",b.getMessage().getString(),"x",b.getX(),"y",b.getY(),"width",b.getWidth(),"height",b.getHeight(),"active",b.active,"value",b instanceof EditBox box?box.getValue():""));
        try{Files.writeString(mc.gameDirectory.toPath().resolve("catalog-"+label+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(java.util.Map.of("screen",screen,"widgets",widgets)));}catch(Exception ex){DrakomanicoCore.LOGGER.warn("Catalog evidence write failed",ex);}
    }
    private CatalogReview(){}
}
