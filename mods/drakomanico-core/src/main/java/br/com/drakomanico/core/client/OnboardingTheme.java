package br.com.drakomanico.core.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
/** Shared journey composition; existing cached art and actual client key bindings. */
final class OnboardingTheme {
    private OnboardingTheme(){}
    static void backdrop(GuiGraphics g,int width,int height){g.fill(0,0,width,height,0xff0b080f);}
    static void header(GuiGraphics g,UiLayout layout,int stage){
        int x=layout.left(),y=layout.top();HubTheme.background(g,x,y);String[] names={"1. IDENTIDADE","2. PREPARAÇÃO","3. PRIMEIROS PASSOS"};
        for(int i=0;i<3;i++){int px=x+28+i*190;g.fill(px,y+47,px+184,y+70,i==stage?0xff39202b:0xff16121b);g.hLine(px+4,px+179,y+69,i<=stage?DrakoTheme.GOLD:0xff51404c);g.drawCenteredString(Minecraft.getInstance().font,HubTheme.component(names[i]),px+92,y+54,i==stage?DrakoTheme.GOLD:WorkshopTheme.MUTED);}
    }
    static void paragraph(GuiGraphics g,String value,int x,int y,int width,int lines,int color){int n=0;for(var line:Minecraft.getInstance().font.split(HubTheme.component(value),width)){if(n++>=lines)break;g.drawString(Minecraft.getInstance().font,line,x,y,color,false);y+=12;}}
    static String binding(String id){for(var key:Minecraft.getInstance().options.keyMappings)if(key.getName().equals(id)){if(key.isUnbound())return "não atribuída";if(key.saveString().equals("key.keyboard.grave.accent"))return "acento grave (`)";return key.getTranslatedKeyMessage().getString();}return "ver Controles";}
}
