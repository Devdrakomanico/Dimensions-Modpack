package br.com.drakomanico.core.client;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.GameType;

/** Local preparation and verified instructions. Status and return requests use the existing server commands. */
public final class RiftGuideScreen extends AtlasPageScreen {
    static final ResourceLocation PORTAL=new ResourceLocation("drakomanico_core","textures/gui/tactics/carmine-portal.png");
    private final Screen parent;private int step,scroll;private boolean initialized;private List<FormattedCharSequence> body=List.of();private final List<HubTheme.RuneButton> tabs=new ArrayList<>();private HubTheme.RuneButton previous,next;
    public RiftGuideScreen(Screen parent){super("Guia da Ruptura Carmesim",5);this.parent=parent;}
    static boolean inside(){var level=Minecraft.getInstance().level;return level!=null&&level.dimension().equals(br.com.drakomanico.core.adventure.RiftAdventure.ARENA);}
    static void status(){var mc=Minecraft.getInstance();if(mc.player==null)return;mc.setScreen(new ChatScreen(""));mc.player.connection.sendCommand("drako ruptura status");}
    @Override protected void init(){super.init();if(!initialized){initialized=true;step=inside()?2:0;}tabs.clear();String[] labels={"PREPARAR","ENTRADA","RETORNO"};for(int i=0;i<3;i++){final int n=i;tabs.add(addRenderableWidget(new HubTheme.RuneButton(x+25,y+219+i*28,135,22,labels[i],b->{step=n;scroll=0;refresh();})));}
        var leave=addRenderableWidget(new HubTheme.RuneButton(x+25,y+305,135,22,"SOLICITAR RETORNO",b->minecraft.setScreen(new RiftReturnScreen(this))));leave.visible=inside();leave.active=inside();
        addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"VOLTAR",b->onClose()));previous=addRenderableWidget(new HubTheme.RuneButton(x+195,y+331,28,21,"<",b->move(-14)));next=addRenderableWidget(new HubTheme.RuneButton(x+561,y+331,28,21,">",b->move(14)));addRenderableWidget(new HubTheme.RuneButton(x+233,y+331,318,21,"VER STATUS NO CHAT",b->status()));refresh();}
    private void add(List<FormattedCharSequence> out,String value){if(value.isBlank())out.add(net.minecraft.network.chat.Component.literal(" ").getVisualOrderText());else out.addAll(font.split(HubTheme.component(value),385));}
    private void refresh(){for(int i=0;i<tabs.size();i++)tabs.get(i).selected(i==step);var doc=new ArrayList<FormattedCharSequence>();
        if(step==1){add(doc,"01 · DEFINA O RETORNO");add(doc,"Marque seu ponto natal em solo firme antes da travessia. O retorno é individual. O comando /drako natal marcar registra esse ponto.");add(doc,"");add(doc,"02 · ESCOLHA A TRAVESSIA");add(doc,"Abra Mundo > Destinos > Rupturas e use INICIAR ENCONTRO. O portal físico também funciona pela mão principal no vidro rubro. Este guia não cria portais.");add(doc,"");add(doc,"03 · ENFRENTE A EXPEDIÇÃO");add(doc,"A Ruptura Carmesim atual tem uma onda e um Guardião. Até 8 participantes compartilham o encontro. A conclusão e a elegibilidade determinam as recompensas.");}
        if(step==2){add(doc,"SAÍDA E PONTO NATAL");add(doc,"Use VOLTAR AO MEU MUNDO em Mundo > Destinos, ou o vidro do portal ao fundo da arena, para voltar ao seu ponto natal. Se o destino estiver obstruído, o servidor procura uma posição segura próxima; sem uma posição válida, o retorno fica pendente.");add(doc,"");add(doc,"INVENTÁRIO E MORTE");add(doc,"A travessia normal mantém seus itens. Morte e drops seguem as regras do mundo, incluindo keepInventory. Esta tela não concede seguro ou devolução de equipamentos. SOLICITAR RETORNO abre uma confirmação; sair com a expedição ativa conta como desistência.");add(doc,"");add(doc,"STATUS E PENDÊNCIAS");add(doc,"VER STATUS NO CHAT consulta a fase, inimigos e participantes pelo comando oficial. Não inicia encontro nem concede recompensa. /drako ruptura sair trata o retorno; /drako ruptura recompensa resgata apenas um prêmio realmente pendente.");}
        body=List.copyOf(doc);move(0);
    }
    private void move(int delta){scroll=Math.max(0,Math.min(Math.max(0,body.size()-14),scroll+delta));if(previous!=null){previous.visible=next.visible=step!=0;previous.active=scroll>0;next.active=scroll+14<body.size();}}
    private void check(GuiGraphics g,int row,String name,String value,boolean okay){int py=y+110+row*30;g.fill(x+194,py-3,x+591,py+23,0xff211b23);HubTheme.text(g,name,x+202,py+2,DrakoTheme.GOLD);HubTheme.text(g,HubTheme.fit(value,227),x+315,py+2,DrakoTheme.TEXT);HubTheme.text(g,okay?"OK":"REVER",x+548,py+2,okay?0xff9ab99d:0xffdba092);}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){HubTheme.panel(g,x+14,y+78,155,279,"CARMESIM");HubTheme.panel(g,x+179,y+78,427,279,switch(step){case 1->"ENTRADA E ENCONTRO";case 2->"RETORNO E SEGURANÇA";default->"ANTES DA TRAVESSIA";});
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.blit(PORTAL,x+45,y+102,94,94,0,0,256,256,256,256);g.drawCenteredString(font,HubTheme.component("Ilustração do portal"),x+92,y+200,DrakoTheme.MUTED);
        if(step==0){var p=minecraft.player;var mode=minecraft.gameMode==null?null:minecraft.gameMode.getPlayerMode();var difficulty=minecraft.level.getDifficulty();
            check(g,0,"PERSONAGEM",p.isAlive()?"Vivo":"Sem vida",p.isAlive());check(g,1,"MODO",mode==GameType.SURVIVAL?"Sobrevivência":mode==GameType.ADVENTURE?"Aventura":mode==GameType.CREATIVE?"Criativo":"Espectador",mode==GameType.SURVIVAL||mode==GameType.ADVENTURE);check(g,2,"VEÍCULO",p.isPassenger()?"Desmonte antes de entrar":"Sem veículo",!p.isPassenger());check(g,3,"DIFICULDADE",switch(difficulty){case PEACEFUL->"Pacífico";case EASY->"Fácil";case NORMAL->"Normal";case HARD->"Difícil";},difficulty!=net.minecraft.world.Difficulty.PEACEFUL);
            WorkshopTheme.note(g,x+194,y+248,397,"VERIFICAÇÕES LOCAIS",inside()?"Você já está na Ruptura. Consulte a aba Retorno.":"O servidor confere o acesso e o retorno na entrada.");HubTheme.text(g,"Prepare equipamento, comida e recursos de recuperação.",x+202,y+299,DrakoTheme.MUTED);
        }else{for(int i=scroll;i<Math.min(body.size(),scroll+14);i++)g.drawString(font,body.get(i),x+195,y+108+(i-scroll)*13,DrakoTheme.TEXT,false);HubTheme.text(g,(scroll+1)+"–"+Math.min(body.size(),scroll+14)+" / "+body.size()+" linhas",x+195,y+311,DrakoTheme.MUTED);}
        HubTheme.hint(g,"Guia de preparação · não concede acesso ou recompensa · Role para ler · Esc: voltar",x+20,y+358,578);
    }
    @Override public boolean mouseScrolled(double mx,double my,double delta){if(navigation.expanded())return true;if(step!=0)move(delta<0?1:-1);return true;}
    @Override public boolean keyPressed(int key,int scan,int mods){if(navigation.dismiss(key))return true;if(step!=0&&(key==266||key==267)){move(key==267?14:-14);return true;}return super.keyPressed(key,scan,mods);}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
