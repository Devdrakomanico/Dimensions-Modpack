package br.com.drakomanico.core.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;

/** Confirmation only: the existing server command owns safety, eligibility and teleportation. */
public final class RiftReturnScreen extends AtlasPageScreen {
    private final Screen parent;
    public RiftReturnScreen(Screen parent){super("Retorno da Ruptura",5);this.parent=parent;}
    @Override protected void init(){super.init();
        addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"CANCELAR",b->onClose()));
        var confirm=addRenderableWidget(new HubTheme.RuneButton(x+195,y+324,397,28,"CONFIRMAR RETORNO",b->{
            if(minecraft.player==null||!RiftGuideScreen.inside())return;
            b.active=false;minecraft.setScreen(new ChatScreen(""));minecraft.player.connection.sendCommand("drako ruptura sair");
        }));confirm.active=RiftGuideScreen.inside();
    }
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){
        HubTheme.panel(g,x+14,y+78,155,279,"RETORNO");HubTheme.panel(g,x+179,y+78,427,279,"CONFIRME SUA ESCOLHA");
        HubTheme.text(g,"TRAVESSIA SEGURA",x+26,y+108,DrakoTheme.GOLD);
        note(g,x+25,y+132,135,150,"MUNDO NATAL","O retorno é individual. O servidor verifica o destino antes de mover você.");
        note(g,x+194,y+105,397,65,"ANTES DE SAIR","Se a expedição ainda estiver ativa, retornar conta como desistência. Você deixa de ser elegível ao prêmio desta expedição.");
        note(g,x+194,y+178,397,60,"ITENS E RECOMPENSAS","A travessia normal conserva o inventário. Esta ação não devolve itens perdidos em uma morte e não cria uma recompensa.");
        note(g,x+194,y+251,397,63,"DESTINO BLOQUEADO","Sem um ponto seguro disponível, o servidor mantém o retorno pendente. Consulte a mensagem no chat e tente após liberar o destino.");
        HubTheme.hint(g,"Cancelar não altera sua participação · A confirmação solicita o retorno ao servidor",x+20,y+358,578);
    }
    private void note(GuiGraphics g,int px,int py,int w,int h,String title,String text){g.fill(px,py,px+w,py+h,0xff20151c);g.fill(px,py,px+2,py+h,0xffa8505c);HubTheme.text(g,title,px+7,py+6,DrakoTheme.GOLD);int line=0;for(var value:font.split(HubTheme.component(text),w-14)){if(24+line*12>h-10)break;g.drawString(font,value,px+7,py+23+line++*12,DrakoTheme.TEXT,false);}}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
