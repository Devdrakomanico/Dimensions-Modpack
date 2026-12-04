package br.com.drakomanico.core.client;

import br.com.drakomanico.core.CoreConfig;
import br.com.drakomanico.core.encounters.FrontierRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public final class HuntingGuideScreen extends AtlasPageScreen {
    private final Screen parent;
    public HuntingGuideScreen(Screen parent){super("Guia de caçada",2);this.parent=parent;}
    @Override protected void init(){super.init();addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"VOLTAR",b->onClose()));}
    private void body(GuiGraphics g,String s,int px,int py,int width,int color){for(var row:font.split(HubTheme.component(s),width)){g.drawString(font,row,x+px,y+py,color,false);py+=12;}}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){
        HubTheme.panel(g,x+18,y+80,151,280,"EXPLORAÇÃO");HubTheme.panel(g,x+180,y+80,425,280,"CAÇADA E RECOMPENSAS");boolean active=CoreConfig.FRONTIER_ENCOUNTERS.get();body(g,active?"PERFIL ATIVO":"PERFIL DESATIVADO",26,111,132,DrakoTheme.GOLD);
        body(g,"A faixa é definida quando o inimigo nasce, pela distância horizontal ao ponto inicial do mundo. Não depende do nível de quem chega primeiro.",26,143,132,DrakoTheme.TEXT);
        body(g,"Bosses, SLU e instâncias seguem suas regras próprias. Os núcleos do Atlas são recomendações.",26,251,132,DrakoTheme.MUTED);
        body(g,"Vale para novos zumbis, husks, afogados, esqueletos, strays e aranhas comuns gerados naturalmente no Overworld.",195,111,392,DrakoTheme.TEXT);
        String[] zones={"Até 511 m","512 a 2047 m","2048 a 6143 m","6144 m ou mais"};
        for(int i=0;i<4;i++){int py=155+i*32;g.fill(x+192,y+py,x+593,y+py+28,0xff211b23);HubTheme.text(g,zones[i],x+200,y+py+5,DrakoTheme.GOLD);HubTheme.text(g,Math.round(FrontierRules.damage(i)*100)+"% do dano · Pedra "+(FrontierRules.stoneChance(i)/10)+"%",x+335,y+py+5,DrakoTheme.TEXT);}
        body(g,"Manopla de ferro: 2,5% se o addon estiver disponível. Sempre comum; evolui pela Forja. Drops nativos e XP continuam seguindo suas regras.",195,292,392,DrakoTheme.MUTED);
        body(g,active?"Espólios extras exigem abate por jogador em sobrevivência e doMobLoot ativo. Não valem para spawners ou invocações.":"Este mundo não aplica as faixas nem os espólios extras deste perfil.",195,329,392,DrakoTheme.MUTED);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
}
