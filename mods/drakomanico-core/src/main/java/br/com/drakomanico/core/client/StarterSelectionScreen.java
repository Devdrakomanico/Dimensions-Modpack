package br.com.drakomanico.core.client;
import br.com.drakomanico.core.starter.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
/** Journey preparation. Server receipts and kit contents remain authoritative. */
public final class StarterSelectionScreen extends Screen {
    private final Screen parent;private UiLayout layout;private int selected,pending=-1,timeout;private boolean delivering,uncertain;
    private HubTheme.RuneButton confirm;private final HubTheme.RuneButton[] choices=new HubTheme.RuneButton[3];private String notice="";
    private final java.util.List<ItemStack> shared=new java.util.ArrayList<>();
    private final java.util.List<java.util.List<ItemStack>> equipment=new java.util.ArrayList<>();
    public StarterSelectionScreen(Screen parent){super(HubTheme.heading("PREPARE SUA AVENTURA"));this.parent=parent;}
    @Override protected void init(){layout=UiLayout.fit(width,height);int x=layout.left(),y=layout.top();
        shared.clear();shared.addAll(StarterKit.armor());shared.addAll(StarterKit.common());
        equipment.clear();for(var kit:StarterKit.values())equipment.add(kit.main());
        for(int i=0;i<3;i++){final int id=i;choices[i]=addRenderableWidget(new HubTheme.RuneButton(x+44+i*180,y+222,164,22,"ESCOLHER",b->{selected=id;refresh();}));}
        addRenderableWidget(new HubTheme.RuneButton(x+26,y+349,150,23,IntroClient.active()?"PAUSAR / SAIR":"MAIS TARDE",b->onClose()));
        addRenderableWidget(new HubTheme.RuneButton(x+186,y+349,168,23,"REVISAR NOME",b->minecraft.setScreen(new CharacterCreationScreen(this))));
        confirm=addRenderableWidget(new HubTheme.RuneButton(x+364,y+349,230,23,"RECEBER ESTE KIT",b->{
            if(StarterClient.status!=null&&StarterClient.status.claimed()){minecraft.setScreen(new AdventureStartScreen(parent));return;}
            delivering=true;pending=StarterClient.request(selected);timeout=200;notice="Conferindo sua bolsa…";refresh();
        }));
        if(StarterClient.status!=null)notice=StarterClient.status.message();pending=StarterClient.request(-1);timeout=200;delivering=false;uncertain=false;refresh();
    }
    private void refresh(){boolean claimed=StarterClient.status!=null&&StarterClient.status.claimed();
        for(int i=0;i<3;i++){choices[i].selected(selected==i);choices[i].setMessage(HubTheme.component(selected==i?(claimed?(StarterClient.status.edition()<2?"RECEBIDO ANTES":"SEU KIT"):"SELECIONADO"):"ESCOLHER"));choices[i].active=pending<0&&!claimed;}
        confirm.setMessage(HubTheme.component(claimed?"VER PRIMEIROS PASSOS":"RECEBER ESTE KIT"));confirm.active=!uncertain&&pending<0&&StarterClient.status!=null&&(claimed||StarterClient.status.available());
    }
    public void acknowledge(StarterNetwork.Status value){if(value.sequence()!=pending)return;boolean received=delivering&&value.claimed();pending=-1;delivering=false;uncertain=false;notice=value.message();if(value.claimed()&&value.choice()>=0&&value.choice()<3)selected=value.choice();refresh();if(received)minecraft.setScreen(new AdventureStartScreen(parent));}
    @Override public void tick(){if(pending>=0&&--timeout<=0){pending=-1;delivering=false;uncertain=true;notice="Sem confirmação. Reabra esta tela para consultar o recebimento.";refresh();}}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){OnboardingTheme.backdrop(g,width,height);g.pose().pushPose();g.pose().scale(layout.scale(),layout.scale(),1);int x=layout.left(),y=layout.top();
        OnboardingTheme.header(g,layout,1);HubTheme.text(g,"Escolha como começar. Sua classe e sua build continuam livres.",x+44,y+86,WorkshopTheme.MUTED);
        for(int i=0;i<3;i++){int cx=x+44+i*180;var kit=StarterKit.values()[i];HubTheme.panel(g,cx,y+105,164,110,kit.title);
            if(selected==i)g.renderOutline(cx+2,y+107,160,106,0xffaa8458);
            var items=equipment.get(i);for(int n=0;n<items.size();n++){g.pose().pushPose();g.pose().translate(cx+(164-(items.size()*32+(items.size()-1)*10))/2+n*42,y+136,0);g.pose().scale(2,2,1);g.renderItem(items.get(n),0,0);g.renderItemDecorations(font,items.get(n),0,0);g.pose().popPose();}
            OnboardingTheme.paragraph(g,kit.description,cx+9,y+182,146,2,DrakoTheme.TEXT);
        }
        HubTheme.panel(g,x+26,y+254,568,73,"TODOS OS KITS INCLUEM");
        HubTheme.text(g,"Armadura de ferro",x+44,y+278,WorkshopTheme.MUTED);HubTheme.text(g,"Suprimentos e montaria",x+186,y+278,WorkshopTheme.MUTED);
        for(int i=0;i<shared.size();i++){int px=i<4?x+44+i*26:x+186+(i-4)*26;HubTheme.slot(g,px,y+298,false);g.renderItem(shared.get(i),px,y+298);g.renderItemDecorations(font,shared.get(i),px,y+298);}
        OnboardingTheme.paragraph(g,"8 pães · 16 tochas · porquinho, sela e vara com cenoura",x+338,y+284,238,3,WorkshopTheme.MUTED);
        HubTheme.text(g,HubTheme.fit(notice.isBlank()?"Uma entrega por jogador neste mundo. Deixe espaços livres na bolsa.":notice,562),x+29,y+334,StarterClient.status!=null&&StarterClient.status.claimed()?DrakoTheme.GOLD:DrakoTheme.TEXT);
        super.render(g,(int)(mx/layout.scale()),(int)(my/layout.scale()),partial);g.pose().popPose();
        int vx=(int)(mx/layout.scale())-x,vy=(int)(my/layout.scale())-y;
        if(vy>=298&&vy<314)for(int i=0;i<shared.size();i++){int px=i<4?44+i*26:186+(i-4)*26;if(vx>=px&&vx<px+16)g.renderTooltip(font,shared.get(i),mx,my);}
    }
    @Override public boolean mouseClicked(double x,double y,int button){return super.mouseClicked(x/layout.scale(),y/layout.scale(),button);}
    @Override public boolean mouseReleased(double x,double y,int button){return super.mouseReleased(x/layout.scale(),y/layout.scale(),button);}
    @Override public void onClose(){if(IntroClient.active()&&parent==null)IntroClient.pause();else minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return !IntroClient.active();}
}
