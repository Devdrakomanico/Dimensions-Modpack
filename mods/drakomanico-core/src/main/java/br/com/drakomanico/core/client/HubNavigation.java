package br.com.drakomanico.core.client;

import br.com.drakomanico.core.RpgNetwork;
import net.minecraft.client.Minecraft;

public final class HubNavigation {
    private HubNavigation(){}
    public static final String[] TABS={"Inventário","Legado","Combate","Magias","Artefatos","Destinos","Mapa","Catálogo","Bestiário","Forja","Tutoriais"};
    public static String label(int index){return HubTheme.fit(TABS[index],tabWidth()-10);}
    public static int tabStep(){return 584/TABS.length;}
    public static int tabWidth(){return tabStep()-3;}
    public static void open(int tab){
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        if(mc.screen instanceof GearForgeScreen forge){if(!forge.getMenu().getCarried().isEmpty())return;forge.onClose();}
        if(mc.screen instanceof DrakoInventoryScreen inv){if(!inv.getMenu().getCarried().isEmpty())return;inv.onClose();}
        if(tab==5)mc.setScreen(new WorldsGuideScreen(null));else if(tab==10)mc.setScreen(new TutorialsScreen());else if(tab==9)RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Action(2,1));else if(tab==0)RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Action(2,0));else if(tab==6)mc.setScreen(new AtlasScreen());else if(tab==7)mc.setScreen(new ConstructionScreen());else if(tab==8)mc.setScreen(new BestiaryScreen());else mc.setScreen(new LegacyHubScreen(tab));
    }
    public static void controls(){
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        if(mc.screen instanceof GearForgeScreen forge){if(!forge.getMenu().getCarried().isEmpty())return;forge.onClose();mc.setScreen(new ControlsHubScreen(null,9));}
        else if(mc.screen instanceof DrakoInventoryScreen inv){if(!inv.getMenu().getCarried().isEmpty())return;inv.onClose();mc.setScreen(new ControlsHubScreen(null,0));}
        else mc.setScreen(new ControlsHubScreen(mc.screen));
    }
}




