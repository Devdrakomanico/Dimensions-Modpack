package br.com.drakomanico.core.client;

import br.com.drakomanico.core.inventory.DrakoInventoryMenu;
import br.com.drakomanico.core.rpg.Specialization;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import java.util.Locale;

public final class DrakoInventoryScreen extends AbstractContainerScreen<DrakoInventoryMenu> {
    private static final String[] STAT_HINTS={"Ataque do atributo do jogador, incluindo modificadores. O dano final depende da arma, do ataque e do sistema de combate.","Proteção de armadura do jogador. A redução de dano também depende do golpe e da tenacidade.","Velocidade de ataque do atributo do jogador. Combos e animações podem usar regras próprias do Epic Fight.","Valor do atributo de movimento. Equipamentos, efeitos e modo de movimento podem mudar a velocidade real.","Tenacidade da armadura: ajuda a manter sua proteção contra golpes mais fortes."};
    private HubNavigationBar navigation;private float canvasScale=1;private int page,ticks;private String[] values=new String[5],slotNames,slotBadges;private int[] rarity;private HubTheme.RuneButton previousPage,nextPage;
    public DrakoInventoryScreen(DrakoInventoryMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=HubTheme.W;imageHeight=HubTheme.H;}
    @Override protected void init(){
        var layout=UiLayout.fit(width,height);canvasScale=layout.scale();width=layout.width();height=layout.height();super.init();
        rarity=new int[menu.slots.size()];slotNames=new String[menu.slots.size()];slotBadges=new String[menu.slots.size()];java.util.Arrays.fill(slotNames,"");
        slotNames[0]="Resultado da criação 2 × 2";for(int i=1;i<=4;i++)slotNames[i]="Ingrediente da criação 2 × 2";
        slotNames[5]="Capacete";slotNames[6]="Peitoral";slotNames[7]="Calças";slotNames[8]="Botas";slotNames[45]="Mão secundária";
        for(int i=46;i<menu.slots.size();i++){var e=menu.curios.get(i-46);String label=HubTheme.slotLabel(e.id());slotNames[i]=label+" · espaço "+(e.index()+1);slotBadges[i]=HubTheme.fit(label,26);}
        refreshStats();
        navigation=addRenderableWidget(new HubNavigationBar(leftPos+22,topPos+46,0));
        addRenderableWidget(new HubTheme.RuneButton(leftPos+591,topPos+14,16,16,"X",b->onClose()));
        addRenderableWidget(new HubTheme.RuneButton(leftPos+502,topPos+HubTheme.H-24,104,16,"CONTROLES",b->HubNavigation.controls()));
        addRenderableWidget(new HubTheme.RuneButton(leftPos+208,topPos+242,176,25,"ÁRVORE DO LEGADO",b->HubNavigation.open(1)).emblem(RuneIcons.LEGACY));
        if(menu.curios.size()>24){
            previousPage=addRenderableWidget(new HubTheme.RuneButton(leftPos+506,topPos+288,22,15,"<",b->{page--;updatePage();}));
            nextPage=addRenderableWidget(new HubTheme.RuneButton(leftPos+574,topPos+288,22,15,">",b->{page++;updatePage();}));
        }
        updatePage();
    }
    private int pageCount(){return Math.max(1,(menu.curios.size()+23)/24);}
    private void updatePage(){page=Math.max(0,Math.min(pageCount()-1,page));for(int i=46;i<menu.slots.size();i++)((DrakoInventoryMenu.NativeSlot)menu.slots.get(i)).visible=(i-46)/24==page;if(previousPage!=null){previousPage.active=page>0;nextPage.active=page+1<pageCount();}}
    private void refreshStats(){var p=minecraft.player;values=new String[]{String.format(Locale.ROOT,"%.2f",p.getAttributeValue(Attributes.ATTACK_DAMAGE)),Integer.toString(p.getArmorValue()),String.format(Locale.ROOT,"%.2f",p.getAttributeValue(Attributes.ATTACK_SPEED)),String.format(Locale.ROOT,"%.2f",p.getAttributeValue(Attributes.MOVEMENT_SPEED)),String.format(Locale.ROOT,"%.1f",p.getAttributeValue(Attributes.ARMOR_TOUGHNESS))};if(rarity!=null)for(int i=0;i<rarity.length;i++){var s=menu.slots.get(i).getItem();rarity[i]=br.com.drakomanico.core.gear.GearData.safe(s).map(d->br.com.drakomanico.core.gear.GearData.COLORS[d.tier()]).orElse(!s.isEmpty()&&s.getRarity()!=net.minecraft.world.item.Rarity.COMMON&&s.getRarity().color.getColor()!=null?0xff000000|s.getRarity().color.getColor():0);}}
    @Override protected void containerTick(){super.containerTick();if(++ticks%5==0)refreshStats();}
    private void stat(GuiGraphics g,String title,String value,int y){HubTheme.text(g,title,leftPos+433,topPos+y,DrakoTheme.MUTED);var number=HubTheme.component(value);g.drawString(font,number,leftPos+598-font.width(number),topPos+y,DrakoTheme.TEXT,false);}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;var p=ClientState.profile;
        HubTheme.background(g,x,y);
        HubTheme.panel(g,x+14,y+78,174,204,"PERSONAGEM");
        HubTheme.panel(g,x+198,y+78,198,204,"INVENTÁRIO");
        HubTheme.panel(g,x+406,y+78,200,204,"ATRIBUTOS");
        HubTheme.panel(g,x+14,y+284,592,76,"ACESSÓRIOS · "+menu.curios.size()+" espaços reais");
        if(pageCount()>1)HubTheme.text(g,(page+1)+" / "+pageCount(),x+537,y+291,DrakoTheme.GOLD);
        RuneIcons.sky(g,x+34,y+120,145);HubTheme.heart(g,x+55,y+127,116);
        float lookX=Math.max(-25,Math.min(25,(x+111-mx)*.2f)),lookY=Math.max(-20,Math.min(20,(y+140-my)*.18f));
        InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+111,y+237,59,lookX,lookY,minecraft.player);
        if(p!=null){HubTheme.text(g,font.plainSubstrByWidth(p.name(),123),x+56,y+101,DrakoTheme.GOLD);HubTheme.text(g,Specialization.values()[Math.max(0,Math.min(3,p.specialization()))].title+" · Nv. "+p.level(),x+25,y+263,DrakoTheme.MUTED);}
        HubTheme.text(g,"BOLSA · 27 espaços",x+208,y+100,DrakoTheme.MUTED);HubTheme.text(g,"ACESSO RÁPIDO · 9 espaços",x+208,y+183,DrakoTheme.MUTED);
        for(var slot:menu.slots)if(slot.isActive()){
            HubTheme.slot(g,x+slot.x,y+slot.y,slot.index>=46);if(slot.index==0)g.renderOutline(x+slot.x-2,y+slot.y-2,20,20,DrakoTheme.GOLD);
            int c=rarity[slot.index];if(c!=0){g.hLine(x+slot.x,x+slot.x+15,y+slot.y+16,c);g.vLine(x+slot.x-1,y+slot.y,y+slot.y+16,c);}
            if(!navigation.expanded()&&mx>=x+slot.x&&mx<x+slot.x+16&&my>=y+slot.y&&my<y+slot.y+16)HubTheme.slotHover(g,x+slot.x,y+slot.y);
            if(slot.index>=46)HubTheme.text(g,slotBadges[slot.index],x+slot.x+20,y+slot.y+4,DrakoTheme.MUTED);
        }
        for(var slot:menu.slots)if(slot.getItem().isEmpty()&&(slot.index>=5&&slot.index<=8||slot.index==45))RuneIcons.draw(g,slot.index==45?RuneIcons.SHIELD:RuneIcons.HELMET+slot.index-5,x+slot.x+1,y+slot.y+1,14,0xff796a67);
        HubTheme.text(g,"Secundária",x+80,y+244,DrakoTheme.MUTED);
        RuneIcons.draw(g,RuneIcons.LIFE,x+418,y+100,12,DrakoTheme.RED);HubTheme.text(g,"Vida  "+(int)minecraft.player.getHealth()+" / "+(int)minecraft.player.getMaxHealth(),x+435,y+104,DrakoTheme.TEXT);
        DrakoTheme.bar(g,x+423,y+117,166,4,minecraft.player.getHealth(),minecraft.player.getMaxHealth(),0xffc52c46);
        float mana=MagicBridge.mana(),max=MagicBridge.maxMana();
        RuneIcons.draw(g,RuneIcons.MANA,x+418,y+124,12,0xff68b8df);HubTheme.text(g,mana<0?"Mana indisponível":"Mana  "+(int)mana+" / "+(int)max,x+435,y+128,DrakoTheme.TEXT);
        DrakoTheme.bar(g,x+423,y+141,166,4,mana,max,0xff408bca);
        if(p!=null){HubTheme.text(g,"XP  "+(p.xp()-p.floor())+" / "+(p.next()-p.floor()),x+422,y+153,DrakoTheme.GOLD);DrakoTheme.bar(g,x+423,y+166,166,3,p.xp()-p.floor(),Math.max(1,p.next()-p.floor()),0xffbf9858);}
        String[] names={"Ataque base","Armadura","Vel. ataque","Movimento","Tenacidade"};int[] icons={RuneIcons.COMBAT,RuneIcons.ARMOR,RuneIcons.DEX,RuneIcons.MOVE,RuneIcons.SHIELD};for(int i=0;i<5;i++){RuneIcons.draw(g,icons[i],x+417,y+172+i*9,9,DrakoTheme.GOLD);stat(g,names[i],values[i],173+i*9);}
        HubTheme.title(g,"CRIAÇÃO  2 × 2",x+422,y+222,DrakoTheme.GOLD);HubTheme.text(g,">",x+555,y+246,DrakoTheme.GOLD);
        if(menu.curios.isEmpty())HubTheme.text(g,"Nenhum slot de acessório disponível",x+18,y+306,DrakoTheme.MUTED);
        HubTheme.hint(g,"Shift: transferir · Arraste: distribuir · Esc: fechar",x+18,y+HubTheme.H-25,470);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        g.pose().pushPose();g.pose().scale(canvasScale,canvasScale,1);int vx=(int)(mx/canvasScale),vy=(int)(my/canvasScale);
        renderBackground(g);super.render(g,vx,vy,partial);g.pose().popPose();if(!navigation.expanded())renderTooltip(g,mx,my);
        if(!navigation.expanded()&&hoveredSlot!=null&&menu.getCarried().isEmpty()&&!hoveredSlot.hasItem()&&!slotNames[hoveredSlot.index].isEmpty()){
            String purpose=hoveredSlot.index>=46?"Aceita acessórios compatíveis com esta categoria do Curios.":hoveredSlot.index==0?"O resultado aparece quando a receita da grade é válida.":hoveredSlot.index<5?"Coloque um ingrediente; a grade usa receitas nativas.":hoveredSlot.index==45?"Equipamento da mão secundária; regras originais preservadas.":"Slot de armadura; compatibilidade e restrições originais preservadas.";
            var text=new java.util.ArrayList<net.minecraft.util.FormattedCharSequence>();text.addAll(font.split(HubTheme.component(slotNames[hoveredSlot.index]),230));text.addAll(font.split(HubTheme.component(purpose),230));g.renderTooltip(font,text,mx,my);
        }
        if(!navigation.expanded()&&vx>=leftPos+416&&vx<leftPos+600&&vy>=topPos+173&&vy<topPos+218){int row=(vy-topPos-173)/9;g.renderTooltip(font,font.split(HubTheme.component(STAT_HINTS[row]),Math.min(250,minecraft.getWindow().getGuiScaledWidth()-20)),mx,my);}
    }
    @Override public boolean mouseClicked(double x,double y,int b){double vx=x/canvasScale,vy=y/canvasScale;return navigation.interceptClick(vx,vy,b)||super.mouseClicked(vx,vy,b);}
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/canvasScale,y/canvasScale,b);}
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){return super.mouseDragged(x/canvasScale,y/canvasScale,b,dx/canvasScale,dy/canvasScale);}
    @Override public boolean mouseScrolled(double x,double y,double d){if(navigation.expanded())return true;double vx=x/canvasScale,vy=y/canvasScale;if(vx>=leftPos+14&&vx<leftPos+606&&vy>=topPos+284&&vy<topPos+360&&pageCount()>1){page+=d<0?1:-1;updatePage();return true;}return super.mouseScrolled(vx,vy,d);}
    @Override public boolean keyPressed(int key,int scan,int mods){if(navigation.dismiss(key))return true;if(ClientEvents.CHARACTER.matches(key,scan)){HubNavigation.open(1);return true;}return super.keyPressed(key,scan,mods);}
}





