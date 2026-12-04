package br.com.drakomanico.core.client;
import br.com.drakomanico.core.dungeon.FortressRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.*;
public final class FortressExpeditionScreen extends AtlasPageScreen {
 private final Screen parent;private FortressRules.Mode mode=FortressRules.Mode.NORMAL;private HubTheme.RuneButton normal,hard;
 public FortressExpeditionScreen(Screen parent){super("Fortaleza dos Quatro Selos",5);this.parent=parent;}
 private void send(String command){minecraft.setScreen(new ChatScreen(""));minecraft.player.connection.sendCommand(command);}
 @Override protected void init(){super.init();normal=addRenderableWidget(new HubTheme.RuneButton(x+25,y+214,135,22,"NORMAL",b->{mode=FortressRules.Mode.NORMAL;refresh();}));hard=addRenderableWidget(new HubTheme.RuneButton(x+25,y+243,135,22,"DIFÍCIL",b->{mode=FortressRules.Mode.DIFICIL;refresh();}));addRenderableWidget(new HubTheme.RuneButton(x+25,y+278,135,22,"STATUS DO SERVIDOR",b->send("drako_fortaleza status")));addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"VOLTAR",b->onClose()));
  addRenderableWidget(new HubTheme.RuneButton(x+460,y+269,132,22,"CONFIRMAR ESCOLHA",b->minecraft.setScreen(new RuneConfirmScreen(this,"CONFIRMAR "+mode,"No pátio, confirme esta escolha individual. Todos devem escolher o mesmo modo. Ainda não inicia a expedição.",()->send("drako_fortaleza "+(mode==FortressRules.Mode.NORMAL?"normal":"dificil"))))));
  addRenderableWidget(new HubTheme.RuneButton(x+460,y+298,132,22,"INICIAR EXPEDIÇÃO",b->minecraft.setScreen(new RuneConfirmScreen(this,"INICIAR EXPEDIÇÃO","O servidor valida de 1 a 4 participantes no pátio e congela as escolhas. Depois do início, não é possível trocar o modo.",()->send("drako_fortaleza iniciar")))));
  addRenderableWidget(new HubTheme.RuneButton(x+195,y+330,193,22,"SOLICITAR SAÍDA",b->minecraft.setScreen(new RuneConfirmScreen(this,"SAIR DA FORTALEZA","Sair antes da conclusão é desistência, sem o prêmio final. O servidor verifica a saída antes de mover você.",()->send(minecraft.player!=null&&minecraft.player.level().dimension().equals(br.com.drakomanico.core.dungeon.FortressProtection.DIMENSION)?"drako mundos sair":"drako_fortaleza sair")))));addRenderableWidget(new HubTheme.RuneButton(x+398,y+330,193,22,"RESGATAR PRÊMIO",b->send("drako_fortaleza recompensa")));refresh();
 }
 private void refresh(){normal.selected(mode==FortressRules.Mode.NORMAL);hard.selected(mode==FortressRules.Mode.DIFICIL);}
 private void body(GuiGraphics g,String s,int px,int py,int width,int color){for(var row:font.split(HubTheme.component(s),width)){g.drawString(font,row,x+px,y+py,color,false);py+=12;}}
 @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){var plan=FortressRules.plan(mode,45);HubTheme.panel(g,x+18,y+80,151,280,"PREPARAÇÃO");HubTheme.panel(g,x+180,y+80,425,280,"FORTALEZA DOS QUATRO SELOS");body(g,"PROTÓTIPO ALPHA",26,111,131,DrakoTheme.GOLD);body(g,"Base de teste45. Uma expedição por save; sem reset automático.",26,142,131,DrakoTheme.TEXT);
  body(g,mode+" · recomendado "+plan.recommended()+" · grupo de 1 a 4",195,111,392,DrakoTheme.GOLD);body(g,"Correntes: "+plan.chains()+" guardas · Runas: "+plan.runes()+" guardas · 1 boss",195,143,392,DrakoTheme.TEXT);body(g,"Guardas: vida ×"+plan.health()+" · dano ×"+plan.damage()+". Boss provisório sem multiplicador adicional.",195,169,392,DrakoTheme.TEXT);body(g,"Conclusão: "+plan.reward()+" XP do Legado por personagem elegível, uma única vez. Sair ou morrer antes da conclusão perde a elegibilidade.",195,205,392,DrakoTheme.TEXT);body(g,"Prévia do modo escolhido nesta tela. STATUS consulta a expedição real; o servidor confirma todos os pedidos pelo chat.",195,269,248,DrakoTheme.MUTED);
 }
 @Override public void onClose(){minecraft.setScreen(parent);}
}
