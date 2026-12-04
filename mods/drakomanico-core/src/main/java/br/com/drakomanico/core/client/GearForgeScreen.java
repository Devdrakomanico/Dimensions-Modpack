package br.com.drakomanico.core.client;
import br.com.drakomanico.core.gear.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
/** Oficina do Legado: native38slots; same server actions and costs. */
public final class GearForgeScreen extends AbstractContainerScreen<GearMenu> {
    private HubNavigationBar navigation;private HubTheme.RuneButton imbue,ascend;
    private float scale=1;private int ticks,lastResult=-1,physicalWidth,physicalHeight,levels,stones;
    private GearData data,next;private String name="",status="",selectedRune="none",currentBonus="",nextBonus="";private boolean armor,ranged;private long successUntil;
    public GearForgeScreen(GearMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=HubTheme.W;imageHeight=HubTheme.H;}
    @Override protected void init(){
        physicalWidth=width;physicalHeight=height;var layout=UiLayout.fit(width,height);scale=layout.scale();width=layout.width();height=layout.height();super.init();
        navigation=addRenderableWidget(new HubNavigationBar(leftPos+22,topPos+46,9));
        addRenderableWidget(new HubTheme.RuneButton(leftPos+591,topPos+14,16,16,"X",b->onClose()));
        imbue=addRenderableWidget(new HubTheme.RuneButton(leftPos+218,topPos+174,176,20,"IMBUIR RUNA",b->action(0)).emblem(RuneIcons.MAGIC));
        ascend=addRenderableWidget(new HubTheme.RuneButton(leftPos+218,topPos+200,176,20,"ELEVAR RARIDADE",b->action(1)).emblem(RuneIcons.LEGACY));refresh();
    }
    private void action(int id){if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private void refresh(){
        var before=data;var gear=menu.input.getItem(0);var material=menu.input.getItem(1);next=null;name=gear.isEmpty()?"Escolha seu equipamento":gear.getHoverName().getString();
        try{data=GearData.read(gear).orElse(null);if(data==null&&GearRules.eligible(gear))data=new GearData(0,0,0,"none");}catch(IllegalArgumentException error){data=null;name="Dados protegidos";}
        armor=GearRules.armor(gear);ranged=GearRules.ranged(gear);selectedRune=GearRegistration.rune(material);levels=minecraft.player==null?0:minecraft.player.experienceLevel;stones=material.is(GearRegistration.STONE.get())?material.getCount():0;
        if(data!=null&&data.tier()<6)next=new GearData(data.xp(),data.tier()+1,data.affix(),data.rune());
        currentBonus=data==null?"":String.format(Locale.ROOT,"Atual +%.2f",bonus(data));nextBonus=next==null?"Raridade máxima":String.format(Locale.ROOT,"Prévia +%.2f",bonus(next));
        String runeReason=data==null?"Insira uma arma ou armadura compatível.":selectedRune.equals("none")?"Coloque uma runa no espaço Material.":!GearRules.accepts(gear,selectedRune)?"Esta runa não é compatível com o equipamento.":levels<2?"Requer 2 níveis de XP vanilla.":"Custo: 1 runa e 2 níveis de XP vanilla. Substitui a anterior sem devolução.";
        String tierReason=data==null?"Insira uma arma ou armadura compatível.":next==null?"Raridade máxima atingida.":data.level()<5*(data.tier()+1)?"Requer equipamento de nível "+5*(data.tier()+1)+".":stones<GearRules.stoneCost(data)?"Coloque "+GearRules.stoneCost(data)+" Pedras do Legado no espaço Material.":levels<GearRules.xpCost(data)?"Requer "+GearRules.xpCost(data)+" níveis de XP vanilla.":"Eleva para "+GearData.TIERS[next.tier()]+". Consome materiais e níveis de XP vanilla.";
        imbue.active=data!=null&&!selectedRune.equals("none")&&GearRules.accepts(gear,selectedRune)&&levels>=2;ascend.active=next!=null&&data.level()>=5*(data.tier()+1)&&stones>=GearRules.stoneCost(data)&&levels>=GearRules.xpCost(data);
        imbue.setTooltip(Tooltip.create(HubTheme.component(runeReason)));ascend.setTooltip(Tooltip.create(HubTheme.component(tierReason)));
        int result=menu.result();if((result==1||result==2)&&(result!=lastResult||!Objects.equals(before,data)))successUntil=net.minecraft.Util.getMillis()+900;lastResult=result;
        status=switch(result){case 1->"Runa imbuída · a anterior não foi devolvida.";case 2->"Raridade elevada · atributos atualizados.";case 3->"Insira um equipamento compatível.";case 4->"Material ou runa incompatível com este item.";case 5->"Quantidade insuficiente de pedras.";case 6->"O equipamento precisa de mais níveis.";case 7->"Raridade máxima atingida.";case 8->"Níveis de XP vanilla insuficientes.";case 9->"Dados inválidos/futuros preservados.";default->"OFICINA DO LEGADO · confira o equipamento e os custos";};
    }
    @Override protected void containerTick(){super.containerTick();if(++ticks%5==0)refresh();}
    private void text(GuiGraphics g,String value,int x,int y,int w,int max,int color){int n=0;for(var line:font.split(HubTheme.component(value),w)){if(n++>=max)break;g.drawString(font,line,x,y,color,false);y+=12;}}
    private void requirement(GuiGraphics g,String label,String value,int x,int y,boolean met){HubTheme.text(g,label,x,y,WorkshopTheme.MUTED);g.drawString(font,HubTheme.component(value),x+158-font.width(HubTheme.component(value)),y,met?0xff9bd3ac:0xffe8b7a4,false);}
    private double bonus(GearData d){return armor?GearRules.armorBonus(d):GearRules.power(d);}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;HubTheme.background(g,x,y);HubTheme.panel(g,x+14,y+78,181,268,"EQUIPAMENTO");HubTheme.panel(g,x+205,y+78,200,154,"OFICINA DO LEGADO");HubTheme.panel(g,x+415,y+78,191,268,"EVOLUÇÃO E CUSTOS");
        text(g,name,x+28,y+110,153,2,DrakoTheme.TEXT);WorkshopTheme.surface(g,x+52,y+143,104,92);
        if(menu.input.getItem(0).isEmpty())WorkshopTheme.emblem(g,x+68,y+155,72);else{g.pose().pushPose();g.pose().translate(x+72,y+157,0);g.pose().scale(4,4,1);g.renderItem(menu.input.getItem(0),0,0);g.pose().popPose();}
        long remaining=successUntil-net.minecraft.Util.getMillis();if(remaining>0&&br.com.drakomanico.core.ClientConfig.ANIMATE_UI.get())g.renderOutline(x+54,y+145,100,88,((int)(Math.min(1,remaining/900f)*220)<<24)|0x00d0b079);
        if(data!=null){HubTheme.text(g,GearData.TIERS[data.tier()],x+29,y+246,GearData.COLORS[data.tier()]);HubTheme.text(g,"Nível "+data.level()+" / 50",x+29,y+260,DrakoTheme.TEXT);}else text(g,"Armas e armaduras reais",x+29,y+247,150,2,WorkshopTheme.MUTED);
        WorkshopTheme.note(g,x+27,y+288,155,"1 espaço de runa","Substitui sem devolução");
        HubTheme.text(g,"Equipamento",x+222,y+111,WorkshopTheme.MUTED);HubTheme.text(g,"Material",x+330,y+111,WorkshopTheme.MUTED);if(data!=null)WorkshopTheme.emblem(g,x+290,y+125,28);text(g,data==null?"Insira o item e o material":"Escolha uma operação",x+221,y+153,170,1,WorkshopTheme.MUTED);
        WorkshopTheme.surface(g,x+205,y+234,200,112);HubTheme.text(g,"BOLSA 27 · ACESSO RÁPIDO 9",x+216,y+238,DrakoTheme.GOLD);for(var slot:menu.slots)HubTheme.compactSlot(g,x+slot.x,y+slot.y,false);
        if(data!=null){
            WorkshopTheme.caption(g,"EXPERIÊNCIA DO ITEM",x+429,y+111);HubTheme.resource(g,x+429,y+126,160,5,data.level()>=50?100:data.xp()%100,100,GearData.COLORS[data.tier()]);HubTheme.text(g,data.level()>=50?"Nível máximo":"Próximo nível: "+data.xp()%100+" / 100 XP",x+429,y+137,DrakoTheme.TEXT);
            WorkshopTheme.caption(g,armor?"BÔNUS DE ARMADURA":ranged?"POTÊNCIA EM FLECHAS":"DANO ADICIONAL",x+429,y+156);HubTheme.text(g,currentBonus,x+429,y+170,DrakoTheme.TEXT);HubTheme.text(g,nextBonus,x+429,y+183,DrakoTheme.GOLD);
            WorkshopTheme.divider(g,x+429,y+194,158);WorkshopTheme.caption(g,"ELEVAR RARIDADE",x+429,y+204);
            if(next==null)HubTheme.text(g,"Raridade máxima",x+429,y+219,DrakoTheme.GOLD);else{requirement(g,"Nível do item",data.level()+" / "+5*(data.tier()+1),x+429,y+220,data.level()>=5*(data.tier()+1));requirement(g,"Pedras",stones+" / "+GearRules.stoneCost(data),x+429,y+234,stones>=GearRules.stoneCost(data));requirement(g,"XP vanilla",levels+" / "+GearRules.xpCost(data),x+429,y+248,levels>=GearRules.xpCost(data));}
            WorkshopTheme.divider(g,x+429,y+268,158);WorkshopTheme.caption(g,"RUNA ATUAL",x+429,y+278);HubTheme.text(g,GearRules.runeName(data.rune()),x+429,y+292,DrakoTheme.GOLD);text(g,selectedRune.equals("none")?"Imbuir: 1 runa + 2 níveis XP":"Selecionada: "+GearRules.runeName(selectedRune),x+429,y+312,158,2,WorkshopTheme.MUTED);
        }else{WorkshopTheme.caption(g,"ANTES DE FORJAR",x+429,y+122);text(g,"Confira os bônus, materiais e custos antes de confirmar.",x+429,y+149,158,4,DrakoTheme.TEXT);text(g,"XP do equipamento vem do combate. A forja cobra níveis de XP vanilla.",x+429,y+235,158,5,WorkshopTheme.MUTED);}
        HubTheme.hint(g,status,x+22,y+350,574);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){g.pose().pushPose();g.pose().scale(scale,scale,1);renderBackground(g);super.render(g,(int)(mx/scale),(int)(my/scale),partial);g.pose().popPose();if(!navigation.expanded()){int vw=width,vh=height;width=physicalWidth;height=physicalHeight;try{renderTooltip(g,mx,my);}finally{width=vw;height=vh;}}}
    @Override public boolean mouseClicked(double x,double y,int b){double vx=x/scale,vy=y/scale;return navigation.interceptClick(vx,vy,b)||super.mouseClicked(vx,vy,b);}
    @Override public boolean keyPressed(int key,int scan,int mods){return navigation.dismiss(key)||super.keyPressed(key,scan,mods);}
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/scale,y/scale,b);}
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){return super.mouseDragged(x/scale,y/scale,b,dx/scale,dy/scale);}
    @Override public boolean mouseScrolled(double x,double y,double delta){return super.mouseScrolled(x/scale,y/scale,delta);}
}
