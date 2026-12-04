package br.com.drakomanico.core.client;

import java.util.*;
import br.com.drakomanico.core.RpgNetwork;
import br.com.drakomanico.core.inventory.CombatEquipment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Uses the existing validated equip RPC; no unlock/grant action is exposed here. */
public final class MartialArtsScreen extends AtlasPageScreen {
    private static final String[] IDS={"zenitharts:boxing","zenitharts:taekwondo","zenitharts:muaythai"};
    private static final String[] NAMES={"BOXE","TAEKWONDO","MUAY THAI"};
    private final Screen parent;private final List<HubTheme.RuneButton> buttons=new ArrayList<>();
    private List<List<CombatEquipment.Option>> options=List.of();private int ticks;
    public MartialArtsScreen(Screen parent){super("Artes marciais",2);this.parent=parent;}
    @Override protected void init(){super.init();buttons.clear();ClientState.hubNotice="";
        for(int i=0;i<IDS.length;i++){final int n=i;buttons.add(addRenderableWidget(new HubTheme.RuneButton(x+458,y+142+i*62,132,22,"APRENDER PRIMEIRO",b->equip(n))));}
        addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"VOLTAR",b->onClose()));refresh();
        addRenderableWidget(new HubTheme.RuneButton(x+25,y+305,135,22,"ARSENAL E MANUAIS",b->minecraft.setScreen(new MartialArsenalScreen(this))));
    }
    private void equip(int index){if(index>=options.size()||options.get(index).isEmpty())return;var slot=options.get(index).get(0);if(slot.equipped()||slot.cooling())return;ClientState.hubNotice="Aguardando o servidor";RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Equip(IDS[index],slot.slot()));}
    private void refresh(){if(minecraft.player==null)return;var out=new ArrayList<List<CombatEquipment.Option>>();for(int i=0;i<IDS.length;i++){var list=CombatEquipment.options(minecraft.player,IDS[i]);out.add(list);var slot=list.isEmpty()?null:list.get(0);var button=buttons.get(i);button.active=slot!=null&&!slot.equipped()&&!slot.cooling();button.selected(slot!=null&&slot.equipped());button.setMessage(HubTheme.component(slot==null?"APRENDER PRIMEIRO":slot.equipped()?"EQUIPADO":slot.cooling()?"EM RECARGA":"EQUIPAR"));}options=List.copyOf(out);}
    @Override public void tick(){super.tick();if(++ticks%5==0)refresh();}
    private void line(GuiGraphics g,String s,int px,int py,int color){HubTheme.text(g,s,x+px,y+py,color);}
    private void body(GuiGraphics g,String s,int px,int py,int width){for(var row:font.split(HubTheme.component(s),width)){g.drawString(font,row,x+px,y+py,DrakoTheme.MUTED,false);py+=12;}}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){
        HubTheme.panel(g,x+18,y+80,151,280,"DISCIPLINA");HubTheme.panel(g,x+180,y+80,425,280,"ARTES MARCIAIS");
        body(g,"Aprenda uma arte com seu livro de habilidade Zenith. Depois equipe a técnica aqui.",26,112,131);
        body(g,"Manoplas compatíveis: ferro, ouro, diamante e netherita do Knuckles Extended.",26,180,131);
        body(g,"Sem arte aprendida e equipada, seus golpes seguem o punho padrão.",26,248,131);
        for(int i=0;i<3;i++){int py=114+i*62;g.fill(x+192,y+py,x+593,y+py+56,0xff211b23);line(g,NAMES[i],202,py+6,DrakoTheme.GOLD);var slot=options.size()>i&&!options.get(i).isEmpty()?options.get(i).get(0):null;line(g,slot==null?"Livro ainda não aprendido":slot.equipped()?"Arte selecionada no Epic Fight":"Arte aprendida",202,py+23,DrakoTheme.TEXT);line(g,"Combo, corrida e ataque aéreo",202,py+38,DrakoTheme.MUTED);}
        body(g,ClientState.hubNotice.isBlank()?"Alterne entre suas artes aprendidas. A troca respeita a recarga da técnica.":ClientState.hubNotice,195,306,392);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
}

