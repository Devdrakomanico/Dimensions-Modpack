package br.com.drakomanico.core.client;

import java.util.*;
import br.com.drakomanico.core.RpgNetwork;
import br.com.drakomanico.core.inventory.CuriosSlots;
import br.com.drakomanico.core.rpg.Specialization;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class LegacyHubScreen extends Screen {
    private static final String[] STATS={"Vitalidade","Força","Destreza","Espírito"};
    private static final String[] EFFECTS={"Cada ponto concede 2 de vida máxima.","Cada ponto concede 0,25 de ataque base.","Cada ponto concede 1% de velocidade de ataque e 0,2% de movimento.","Cada ponto concede 5 de mana máxima com Iron's Spells."};
    private HubNavigationBar navigation;private final int tab;private int left,top,treeIndex,selectedStat,ticks,listPage;private float scale=1,zoom=1,panX,panY;
    private String selectedNode="",notice="",selectedDescription="",spellKey="",accessoryKey="";private int selectedSpell=-1,selectedAccessory=-1,requestTicks;
    private final ExternalHubData external=new ExternalHubData();
    private List<CuriosSlots.Entry> accessories=List.of();
    private final List<HubTheme.RuneButton> statButtons=new ArrayList<>(),pathButtons=new ArrayList<>();
    private HubTheme.RuneButton action,convert,equipCycle,listPrevious,listNext,treePrevious,treeNext,detailsButton,tacticsButton;private int equipIndex;
    private List<br.com.drakomanico.core.inventory.CombatEquipment.Option> equipment=List.of();
    private final Map<String,int[]> nodePositions=new HashMap<>();
    private Object positionedNodes;private float positionedZoom,positionedPanX,positionedPanY;private int positionedLeft,positionedTop;
    private static final int[][] NAV={{-77,-65,2,RuneIcons.COMBAT},{77,-65,3,RuneIcons.MAGIC},{-88,38,4,RuneIcons.RELIC},{88,38,1,RuneIcons.LEGACY},{0,103,5,RuneIcons.RIFT}};
    private static final String[] NAV_NAMES={"COMBATE","MAGIAS","ARTEFATOS","LEGADO","RUPTURAS"};
    private static final int[] NAV_COLORS={0xffe64b55,0xffb776ea,0xffd4a45f,0xffc98b54,0xffd9355c};
    public LegacyHubScreen(int tab){super(Component.literal("Coração da Ruptura"));this.tab=Math.max(1,Math.min(5,tab));}
    @Override protected void init(){
        if(tab==5){minecraft.setScreen(new WorldsGuideScreen(null));return;}
        var layout=UiLayout.fit(width,height);scale=layout.scale();
        width=layout.width();height=layout.height();left=layout.left();top=layout.top();
        external.refresh(tab);if(tab==4)accessories=CuriosSlots.create(minecraft.player);ClientState.hubNotice="";
        navigation=addRenderableWidget(new HubNavigationBar(left+22,top+46,tab));
        addRenderableWidget(new HubTheme.RuneButton(left+591,top+14,16,16,"X",b->onClose()));
        addRenderableWidget(new HubTheme.RuneButton(left+502,top+HubTheme.H-24,104,16,"CONTROLES",b->HubNavigation.controls()));
        addRenderableWidget(new HubTheme.RuneButton(left+22,top+HubTheme.H-24,104,16,"IDENTIDADE",b->minecraft.setScreen(new CharacterCreationScreen(this))));
        statButtons.clear();pathButtons.clear();
        if(tab==5){addRenderableWidget(new HubTheme.RuneButton(left+24,top+278,135,22,"MUNDOS E ACESSOS",b->minecraft.setScreen(new WorldsGuideScreen(this))));addRenderableWidget(new HubTheme.RuneButton(left+24,top+310,135,22,"FORTALEZA",b->minecraft.setScreen(new FortressExpeditionScreen(this))));}
        for(int i=0;i<4;i++){final int choice=i;statButtons.add(addRenderableWidget(new HubTheme.RuneButton(left+140,top+201+i*23,18,18,"i",b->{selectedStat=choice;minecraft.setScreen(new AttributeInfoScreen(this,choice));})));}
        if(tab==1){
            for(int i=1;i<=3;i++){final int path=i;pathButtons.add(addRenderableWidget(new HubTheme.RuneButton(left+460,top+258+(i-1)*26,132,22,Specialization.values()[i].title,b->minecraft.setScreen(new RuneConfirmScreen(this,"SEU CAMINHO","Escolher "+Specialization.values()[path].title+"? Esta escolha é permanente para este personagem, salvo intervenção administrativa.",()->RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Action(1,path))))).emblem(i==1?RuneIcons.SHIELD:i==2?RuneIcons.MAGIC:RuneIcons.DEX)));}
        }else if(tab==2){
            addRenderableWidget(new HubTheme.RuneButton(left+24,top+335,135,18,"GUIA DE CAÇADA",b->minecraft.setScreen(new HuntingGuideScreen(this))));
            if(br.com.drakomanico.core.martial.MartialIntegration.available())addRenderableWidget(new HubTheme.RuneButton(left+24,top+310,135,22,"ARTES MARCIAIS",b->minecraft.setScreen(new MartialArtsScreen(this))));
            treePrevious=addRenderableWidget(new HubTheme.RuneButton(left+187,top+103,20,18,"<",b->changeTree(-1)));
            treeNext=addRenderableWidget(new HubTheme.RuneButton(left+407,top+103,20,18,">",b->changeTree(1)));
            convert=addRenderableWidget(new HubTheme.RuneButton(left+24,top+176,135,18,"Converter XP nativa",b->{if(external.convert()){notice="Pedido de conversão enviado";requestTicks=20;}}));
            equipCycle=addRenderableWidget(new HubTheme.RuneButton(left+460,top+253,132,18,"Espaço de técnica",b->{if(!equipment.isEmpty())equipIndex=(equipIndex+1)%equipment.size();}));
            action=addRenderableWidget(new HubTheme.RuneButton(left+460,top+279,132,24,"DESBLOQUEAR",b->{var node=node();if(node==null)return;if(node.state().equals("UNLOCKED")&&!equipment.isEmpty()){var slot=equipment.get(Math.floorMod(equipIndex,equipment.size()));ClientState.hubNotice="";RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Equip(node.id(),slot.slot()));notice="Aguardando o servidor";requestTicks=20;}else if(external.unlock(node)){notice="Aguardando o servidor";requestTicks=20;}}));
            tacticsButton=addRenderableWidget(new HubTheme.RuneButton(left+190,top+331,130,21,"LISTAR TÉCNICAS",b->{var t=tree();if(t!=null)minecraft.setScreen(new TechniqueListScreen(this,t.title(),t.nodes(),id->{selectedNode=id;equipIndex=0;minecraft.setScreen(this);refreshEquipment();var n=node();selectedDescription=n==null?"":external.description(n);combatControls();}));}));
            addRenderableWidget(new HubTheme.RuneButton(left+326,top+331,101,21,"REPOR VISTA",b->{zoom=1;panX=panY=0;positionedNodes=null;}));
            detailsButton=addRenderableWidget(new HubTheme.RuneButton(left+460,top+310,132,22,"LER TÉCNICA",b->{var n=node();var t=tree();if(n!=null&&t!=null)minecraft.setScreen(new TechniqueDetailsScreen(this,n,t.nodes(),external.abilityPoints,selectedDescription));}));combatControls();
        }else if(tab==3){
            action=addRenderableWidget(new HubTheme.RuneButton(left+460,top+279,132,24,"SELECIONAR",b->{if(selectedSpell>=0&&selectedSpell<external.spells.size()&&external.select(external.spells.get(selectedSpell)))notice="Seleção enviada ao grimório; isto não conjura a magia";}));
        }else if(tab==4){
            action=addRenderableWidget(new HubTheme.RuneButton(left+460,top+279,132,24,"ABRIR INVENTÁRIO",b->HubNavigation.open(0)));
        }else{
            action=addRenderableWidget(new HubTheme.RuneButton(left+460,top+279,132,24,"ABRIR INVENTÁRIO",b->HubNavigation.open(0)));
        }
        if(tab==5){addRenderableWidget(new HubTheme.RuneButton(left+460,top+310,132,22,"GUIA DA RUPTURA",b->minecraft.setScreen(new RiftGuideScreen(this))));}
        if(tab==3||tab==4){listPrevious=addRenderableWidget(new HubTheme.RuneButton(left+187,top+285,20,18,"<",b->pageList(-1)));listNext=addRenderableWidget(new HubTheme.RuneButton(left+407,top+285,20,18,">",b->pageList(1)));refreshLists();}
    }
    private void changeTree(int d){if(external.trees.isEmpty())return;treeIndex=Math.max(0,Math.min(treeIndex+d,external.trees.size()-1));selectedNode="";selectedDescription="";panX=panY=0;zoom=1;refreshEquipment();combatControls();}
    private ExternalHubData.Tree tree(){return external.trees.isEmpty()?null:external.trees.get(Math.floorMod(treeIndex,external.trees.size()));}
    private ExternalHubData.Node node(){var t=tree();return t==null?null:t.nodes().stream().filter(n->n.id().equals(selectedNode)).findFirst().orElse(null);}
    private void refreshEquipment(){var n=node();equipment=n==null?List.of():br.com.drakomanico.core.inventory.CombatEquipment.options(minecraft.player,n.id());}
    @Override public void tick(){super.tick();ticks++;if(requestTicks>0&&--requestTicks==0)notice="";if(ticks%10==0){String old=tree()==null?"":tree().id();external.refresh(tab);if(tab==2){for(int i=0;i<external.trees.size();i++)if(external.trees.get(i).id().equals(old)){treeIndex=i;break;}refreshEquipment();combatControls();}if(tab==4)accessories=CuriosSlots.create(minecraft.player);if(tab==3||tab==4)refreshLists();}}
    private void pageList(int direction){
        int count=tab==3?external.spells.size():accessories.size();listPage=Math.max(0,Math.min(listPage+direction,Math.max(0,(count-1)/6)));
        if(count>0){if(tab==3)spellKey=external.spells.get(listPage*6).key();else accessoryKey=accessoryKey(accessories.get(listPage*6));}refreshLists();
    }
    private void refreshLists(){
        int count=tab==3?external.spells.size():accessories.size();listPage=Math.max(0,Math.min(listPage,Math.max(0,(count-1)/6)));
        if(tab==3){selectedSpell=-1;for(int i=0;i<count;i++)if(external.spells.get(i).key().equals(spellKey))selectedSpell=i;
            if(selectedSpell<0&&!external.spells.isEmpty()){selectedSpell=0;for(int i=0;i<count;i++)if(external.spells.get(i).current()){selectedSpell=i;break;}listPage=selectedSpell/6;}spellKey=selectedSpell<0?"":external.spells.get(selectedSpell).key();}
        else{selectedAccessory=-1;for(int i=0;i<count;i++)if(accessoryKey.equals(accessoryKey(accessories.get(i))))selectedAccessory=i;
            if(selectedAccessory<0&&count>0){selectedAccessory=0;for(int i=0;i<count;i++)if(!accessories.get(i).slot().getItem().isEmpty()){selectedAccessory=i;break;}listPage=selectedAccessory/6;}accessoryKey=selectedAccessory<0?"":accessoryKey(accessories.get(selectedAccessory));}
        if(listPrevious!=null){listPrevious.active=listPage>0;listNext.active=(listPage+1)*6<count;}
        if(tab==3&&action!=null){var spell=selectedSpell>=0&&selectedSpell<external.spells.size()?external.spells.get(selectedSpell):null;action.setMessage(HubTheme.component(spell==null?"SEM MAGIAS":spell.current()?"MAGIA ATUAL":"SELECIONAR MAGIA"));action.active=spell!=null&&!spell.current();}
    }
    private static String accessoryKey(CuriosSlots.Entry entry){return entry.id()+":"+entry.index();}
    private static String spellSource(String source){return switch(source.toLowerCase(Locale.ROOT)){case "mainhand","main_hand"->"Mão principal";case "offhand","off_hand"->"Mão secundária";default->HubTheme.slotLabel(source);};}
    private void text(GuiGraphics g,String s,int x,int y,int color){HubTheme.text(g,s,left+x,top+y,color);}
    private int paragraph(GuiGraphics g,String s,int x,int y,int w,int color){int limit=x>=447?243:299;for(var line:font.split(HubTheme.component(s),w)){if(y>limit){HubTheme.text(g,"...",left+x,top+limit,color);break;}g.drawString(font,line,left+x,top+y,color,false);y+=11;}return y;}
    private void identity(GuiGraphics g){
        var p=ClientState.profile;if(p==null)return;
        PlayerFaceRenderer.draw(g,minecraft.player.getSkinTextureLocation(),left+26,top+105,30);
        text(g,HubTheme.fit(p.name(),96),62,107,DrakoTheme.TEXT);text(g,"Nv. "+p.level()+" · "+Specialization.values()[Math.max(0,Math.min(3,p.specialization()))].title,25,141,DrakoTheme.GOLD);
        text(g,"XP "+(p.xp()-p.floor())+" / "+(p.next()-p.floor()),25,155,DrakoTheme.MUTED);
        DrakoTheme.bar(g,left+25,top+168,131,4,p.xp()-p.floor(),Math.max(1,p.next()-p.floor()),0xffbd8b52);
        if(tab!=2)text(g,p.points()+" PONTOS DE EVOLUÇÃO",25,182,DrakoTheme.GOLD);
        int[] values={p.vitality(),p.strength(),p.dexterity(),p.spirit()};
        for(int i=0;i<4;i++){text(g,STATS[i],38,206+i*23,DrakoTheme.TEXT);text(g,""+values[i],122,206+i*23,DrakoTheme.GOLD);statButtons.get(i).active=true;}
        RuneIcons.draw(g,RuneIcons.XP,left+25,top+320,14,DrakoTheme.GOLD);text(g,"Pontos do Legado",44,323,DrakoTheme.MUTED);
        int[] glyphs={RuneIcons.LIFE,RuneIcons.STRENGTH,RuneIcons.DEX,RuneIcons.SPIRIT};for(int i=0;i<4;i++)RuneIcons.draw(g,glyphs[i],left+17,top+201+i*23,16,new int[]{0xffe65b66,0xffe2b574,0xffa3ce9a,0xffc09bea}[i]);
    }
    private void legacy(GuiGraphics g){
        int cx=left+308,cy=top+213;RuneIcons.sky(g,cx-122,cy-122,244);
        for(int i=0;i<NAV.length;i++){int x=cx+NAV[i][0],y=cy+NAV[i][1];HubTheme.line(g,cx,cy,x,y,0xff78394b);RuneIcons.node(g,NAV[i][3],x,y,34,NAV_COLORS[i],false);g.drawCenteredString(font,HubTheme.component(NAV_NAMES[i]),x,y+22,NAV_COLORS[i]);}
        HubTheme.heart(g,cx-46,cy-46,92);
        var p=ClientState.profile;int[] points={p.vitality(),p.strength(),p.dexterity(),p.spirit()};
        RuneIcons.draw(g,new int[]{RuneIcons.LIFE,RuneIcons.STRENGTH,RuneIcons.DEX,RuneIcons.SPIRIT}[selectedStat],left+460,top+104,16,DrakoTheme.GOLD);text(g,STATS[selectedStat],480,108,DrakoTheme.GOLD);
        int value=points[selectedStat];paragraph(g,"Bônus do atributo\n"+bonus(selectedStat,value),460,132,132,DrakoTheme.GOLD);
        boolean capped=value>=br.com.drakomanico.core.profile.CharacterProfile.STAT_CAP;
        paragraph(g,capped?"Evolução máxima alcançada.":"Próximo ponto\n"+bonus(selectedStat,value+1),460,173,132,DrakoTheme.TEXT);
        paragraph(g,capped?"Este atributo atingiu seu limite.":p.points()>0?"Custo: 1 ponto do Legado.":"Ganhe níveis para receber mais pontos.",460,215,132,DrakoTheme.MUTED);
        HubTheme.title(g,"SEU CAMINHO",left+460,top+237,DrakoTheme.GOLD);
        boolean chosen=p.specialization()!=0;for(int i=0;i<pathButtons.size();i++){pathButtons.get(i).active=!chosen;pathButtons.get(i).selected(p.specialization()==i+1);}
    }
    public static String bonus(int stat,int value){return switch(stat){case 0->"+"+value*2+" de vida máxima";case 1->String.format(Locale.forLanguageTag("pt-BR"),"+%.2f de ataque base",value*.25);case 2->String.format(Locale.forLanguageTag("pt-BR"),"+%d%% velocidade de ataque\n+%.1f%% movimento",value,value*.2);default->"+"+value*5+" de mana máxima";};}
    private void combat(GuiGraphics g){
        var tree=tree();if(tree==null){combatControls();paragraph(g,external.combatStatus,192,128,225,DrakoTheme.MUTED);return;}
        g.drawCenteredString(font,HubTheme.component(HubTheme.fit(tree.title(),189)),left+307,top+106,DrakoTheme.GOLD);text(g,"Árvore "+(treeIndex+1)+" / "+external.trees.size(),192,121,DrakoTheme.MUTED);
        var nodes=tree.nodes();
        if(positionedNodes!=nodes||positionedZoom!=zoom||positionedPanX!=panX||positionedPanY!=panY||positionedLeft!=left||positionedTop!=top){
            positionedNodes=nodes;positionedZoom=zoom;positionedPanX=panX;positionedPanY=panY;positionedLeft=left;positionedTop=top;nodePositions.clear();
            int minX=0,maxX=0,minY=0,maxY=0;if(!nodes.isEmpty()){minX=maxX=nodes.get(0).x();minY=maxY=nodes.get(0).y();}for(var n:nodes){minX=Math.min(minX,n.x());maxX=Math.max(maxX,n.x());minY=Math.min(minY,n.y());maxY=Math.max(maxY,n.y());}
            float fit=Math.min(.8f,Math.min(200f/Math.max(1,maxX-minX),140f/Math.max(1,maxY-minY)))*zoom;for(var n:nodes)nodePositions.put(n.id(),new int[]{left+307+Math.round((n.x()-(minX+maxX)/2f)*fit+panX),top+209+Math.round((n.y()-(minY+maxY)/2f)*fit+panY)});
        }
        g.enableScissor(Math.round((left+183)*scale),Math.round((top+126)*scale),Math.round((left+434)*scale),Math.round((top+298)*scale));
        for(var n:nodes){int[] p=nodePositions.get(n.id());for(String parent:n.parents()){int[] q=nodePositions.get(parent);if(q!=null)HubTheme.line(g,p[0],p[1],q[0],q[1],n.state().equals("UNLOCKED")?0xffda4653:0xff5c3445);}}
        for(var n:nodes){int[] p=nodePositions.get(n.id());int color=n.state().equals("UNLOCKED")?0xffe6c78c:n.canUnlock()?0xffe34d65:0xff59404d;RuneIcons.node(g,n.icon()==null?RuneIcons.COMBAT:-1,p[0],p[1],24,color,selectedNode.equals(n.id()));if(n.icon()!=null)g.blit(n.icon(),p[0]-7,p[1]-7,14,14,0,0,256,256,256,256);if(!n.state().equals("UNLOCKED")&&!n.canUnlock())RuneIcons.draw(g,RuneIcons.LOCK,p[0]+3,p[1]+3,9,DrakoTheme.MUTED);}
        g.disableScissor();
        combatControls();text(g,"PONTOS DE TÉCNICA: "+external.abilityPoints,460,106,DrakoTheme.GOLD);var n=node();
        if(n!=null){int y=paragraph(g,n.title(),460,128,132,DrakoTheme.TEXT);text(g,TacticsView.state(n),460,y+5,n.canUnlock()?DrakoTheme.GOLD:DrakoTheme.MUTED);text(g,"Custo: "+n.cost()+" · tem "+external.abilityPoints,460,y+18,DrakoTheme.GOLD);paragraph(g,selectedDescription.isBlank()?"Abra LER TÉCNICA para consultar os requisitos.":selectedDescription,460,y+36,132,DrakoTheme.MUTED);}
        else paragraph(g,"Selecione um nó na árvore ou use LISTAR TÉCNICAS para pesquisar.",460,130,132,DrakoTheme.MUTED);
        RuneIcons.draw(g,RuneIcons.LOCK,left+192,top+307,10,DrakoTheme.MUTED);text(g,"Bloqueada",205,308,DrakoTheme.MUTED);HubTheme.diamond(g,left+267,top+312,3,DrakoTheme.RED);text(g,"Disponível",275,308,DrakoTheme.RED);HubTheme.diamond(g,left+355,top+312,3,DrakoTheme.GOLD);text(g,"Liberada",363,308,DrakoTheme.GOLD);
    }
    private void combatControls(){
        if(tab!=2||action==null)return;var n=node();var t=tree();var slot=equipment.isEmpty()?null:equipment.get(Math.floorMod(equipIndex,equipment.size()));boolean learned=n!=null&&TacticsView.unlocked(n);
        action.setMessage(HubTheme.component(requestTicks>0?"AGUARDANDO":n==null?"ESCOLHA UMA TÉCNICA":learned?(slot!=null&&slot.equipped()?"EQUIPADA":"EQUIPAR"):"DESBLOQUEAR"));
        action.active=requestTicks==0&&n!=null&&(learned?slot!=null&&!slot.equipped()&&!slot.cooling():n.canUnlock());
        equipCycle.setMessage(HubTheme.component(slot==null?"Sem espaço compatível":HubTheme.fit(slot.label(),120)));equipCycle.active=equipment.size()>1;convert.setMessage(HubTheme.component(external.conversionCost+" XP = 1 ponto"));convert.active=t!=null&&external.canConvert&&requestTicks==0;
        if(treePrevious!=null){treePrevious.active=!external.trees.isEmpty()&&treeIndex>0;treeNext.active=treeIndex+1<external.trees.size();}if(detailsButton!=null)detailsButton.active=n!=null;if(tacticsButton!=null)tacticsButton.active=t!=null&&!t.nodes().isEmpty();
    }
    private void magic(GuiGraphics g){
        text(g,"SEU GRIMÓRIO",192,105,DrakoTheme.GOLD);
        if(external.spells.isEmpty()){
            RuneIcons.draw(g,RuneIcons.MAGIC,left+282,top+150,48,0xffb18cea);
            g.drawCenteredString(font,HubTheme.component("Nenhuma magia disponível"),left+308,top+216,DrakoTheme.GOLD);
            paragraph(g,"Equipe um grimório ou item com feitiços. As magias disponíveis aparecem nesta lista.",194,239,227,DrakoTheme.MUTED);
        }
        for(int i=listPage*6;i<Math.min(external.spells.size(),listPage*6+6);i++){
            var spell=external.spells.get(i);int y=130+(i%6)*24;g.fill(left+190,top+y-2,left+425,top+y+19,i==selectedSpell?0xff35203e:0xff1e1822);
            g.blit(spell.icon(),left+195,top+y,16,16,0,0,256,256,256,256);
            text(g,HubTheme.fit(spell.title(),199),216,y,DrakoTheme.TEXT);
            text(g,HubTheme.fit("Nv. "+spell.level()+" · "+spell.mana()+" mana"+(spell.current()?" · atual":""),199),216,y+10,spell.current()?DrakoTheme.GOLD:DrakoTheme.MUTED);
        }
        text(g,"MAGIA EM FOCO",460,106,0xffb18cea);
        if(selectedSpell>=0&&selectedSpell<external.spells.size()){
            var spell=external.spells.get(selectedSpell);int y=paragraph(g,spell.title(),460,131,132,DrakoTheme.TEXT);
            y=paragraph(g,"Escola: "+spell.school(),460,y+8,132,DrakoTheme.MUTED);
            y=paragraph(g,"Nível "+spell.level()+" · Mana "+spell.mana(),460,y+8,132,DrakoTheme.GOLD);
            paragraph(g,"Origem: "+spellSource(spell.source()),460,y+8,132,DrakoTheme.MUTED);
            action.setMessage(HubTheme.component(spell.current()?"MAGIA ATUAL":"SELECIONAR MAGIA"));action.active=!spell.current();
        }else{paragraph(g,external.magicStatus+". A inscrição e a descoberta continuam pelas regras dos livros e equipamentos.",460,133,132,DrakoTheme.MUTED);action.active=false;action.setMessage(HubTheme.component("SEM MAGIAS"));}
        listFooter(g,external.spells.size(),"magias","Selecionar prepara a magia; não a conjura.");
    }
    private void artifacts(GuiGraphics g){
        text(g,"SEUS ACESSÓRIOS",192,105,DrakoTheme.GOLD);
        if(accessories.isEmpty()){RuneIcons.draw(g,RuneIcons.RELIC,left+282,top+150,48,DrakoTheme.GOLD);paragraph(g,"Nenhum espaço disponível. Consulte os acessórios no inventário.",194,218,227,DrakoTheme.MUTED);}
        for(int i=listPage*6;i<Math.min(accessories.size(),listPage*6+6);i++){
            var e=accessories.get(i);int y=130+(i%6)*24;ItemStack stack=e.slot().getItem();g.fill(left+190,top+y-2,left+425,top+y+19,i==selectedAccessory?0xff3b2930:0xff1e1822);
            if(!stack.isEmpty())g.renderItem(stack,left+195,top+y);else RuneIcons.draw(g,RuneIcons.RING,left+195,top+y,16,DrakoTheme.MUTED);
            text(g,HubTheme.fit(stack.isEmpty()?"Espaço vazio":stack.getHoverName().getString(),199),216,y,stack.isEmpty()?DrakoTheme.MUTED:DrakoTheme.TEXT);
            text(g,HubTheme.fit(HubTheme.slotLabel(e.id())+" · "+(e.index()+1)+(stack.isEmpty()?"":" · equipado"),199),216,y+10,stack.isEmpty()?DrakoTheme.MUTED:DrakoTheme.GOLD);
        }
        text(g,"RELÍQUIAS / CURIOS",460,106,DrakoTheme.GOLD);
        if(selectedAccessory>=0&&selectedAccessory<accessories.size()){
            var e=accessories.get(selectedAccessory);var stack=e.slot().getItem();int y=paragraph(g,stack.isEmpty()?"Espaço vazio":stack.getHoverName().getString(),460,130,132,DrakoTheme.TEXT);
            y=paragraph(g,HubTheme.slotLabel(e.id())+" · espaço "+(e.index()+1),460,y+10,132,DrakoTheme.GOLD);
            paragraph(g,stack.isEmpty()?"Equipe um acessório compatível pelo inventário. Este painel apenas consulta o espaço.":"Item equipado. Consulte atributos e gerencie o equipamento no inventário.",460,y+10,132,DrakoTheme.MUTED);
        }else paragraph(g,"Os acessórios seguem os espaços e as regras reais do Curios.",460,132,132,DrakoTheme.MUTED);
        listFooter(g,accessories.size(),"espaços","Equipar e retirar continuam no inventário.");
    }
    private void listFooter(GuiGraphics g,int count,String unit,String hint){
        g.drawCenteredString(font,HubTheme.component((listPage+1)+" / "+Math.max(1,(count+5)/6)+" · "+count+" "+unit),left+307,top+291,DrakoTheme.GOLD);
        WorkshopTheme.note(g,left+190,top+315,235,tab==3?"PREPARAÇÃO DE MAGIAS":"EQUIPAMENTO REAL",HubTheme.fit(hint,218));
    }
    private void rifts(GuiGraphics g){
        g.drawCenteredString(font,HubTheme.heading("RUPTURA CARMESIM"),left+308,top+106,DrakoTheme.GOLD);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.blit(RiftGuideScreen.PORTAL,left+226,top+126,164,164,0,0,256,256,256,256);g.drawCenteredString(font,HubTheme.component("Ilustração do portal"),left+308,top+294,DrakoTheme.MUTED);
        int y=top+315;for(var line:font.split(HubTheme.component("O portal físico inicia a travessia. Prepare o equipamento e confira o guia antes de entrar."),226)){if(y>top+347)break;g.drawString(font,line,left+194,y,DrakoTheme.TEXT,false);y+=11;}
        text(g,"LOCAL ATUAL",460,106,DrakoTheme.GOLD);paragraph(g,RiftGuideScreen.inside()?"Dentro da Ruptura Carmesim.":"Fora da Ruptura Carmesim.",460,132,132,DrakoTheme.TEXT);
        paragraph(g,"A fase, os inimigos e os participantes são informados pelo servidor na consulta oficial. O painel não teleporta nem entrega recompensas.",460,180,132,DrakoTheme.MUTED);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        g.pose().pushPose();g.pose().scale(scale,scale,1);int vx=(int)(mx/scale),vy=(int)(my/scale);renderBackground(g);
        HubTheme.background(g,left,top);HubTheme.panel(g,left+14,top+78,155,279,"SEU LEGADO");HubTheme.panel(g,left+179,top+78,258,279,tab==1?"CORAÇÃO DA RUPTURA":HubNavigation.TABS[tab].toUpperCase(Locale.ROOT));HubTheme.panel(g,left+447,top+78,159,279,"CONHECIMENTO");
        identity(g);switch(tab){case 1->legacy(g);case 2->combat(g);case 3->magic(g);case 4->artifacts(g);default->rifts(g);}
        String feedback=ClientState.hubNotice.isBlank()?notice:ClientState.hubNotice;
        HubTheme.hint(g,feedback.isBlank()?(tab==2?"Roda: zoom · Arraste: mover · Técnicas e Legado: pontos distintos":tab==5?"Portal físico · consulte o guia antes da travessia":"Esc: fechar · Evolução e técnica têm pontos independentes"):feedback,left+134,top+HubTheme.H-25,350);
        super.render(g,vx,vy,partial);g.pose().popPose();

    }
    @Override public boolean mouseClicked(double x,double y,int b){
        double vx=x/scale,vy=y/scale;if(navigation.interceptClick(vx,vy,b)||super.mouseClicked(vx,vy,b))return true;if(b!=0)return false;
        if(tab==1){for(var n:NAV)if(Math.hypot(vx-(left+308+n[0]),vy-(top+213+n[1]))<19){HubNavigation.open(n[2]);return true;}for(int i=0;i<4;i++)if(vx>=left+20&&vx<left+138&&vy>=top+201+i*23&&vy<top+220+i*23){selectedStat=i;minecraft.setScreen(new AttributeInfoScreen(this,i));return true;}}
        if(tab==2&&vx>left+183&&vx<left+434&&vy>top+126&&vy<top+298){for(var e:nodePositions.entrySet())if(Math.hypot(vx-e.getValue()[0],vy-e.getValue()[1])<14){selectedNode=e.getKey();equipIndex=0;notice="";ClientState.hubNotice="";refreshEquipment();var n=node();selectedDescription=n==null?"":external.description(n);combatControls();return true;}}
        if((tab==3||tab==4)&&vx>=left+190&&vx<=left+425&&vy>=top+128&&vy<top+272){int index=listPage*6+(int)(vy-top-128)/24;if(tab==3&&index<external.spells.size()){selectedSpell=index;spellKey=external.spells.get(index).key();}else if(tab==4&&index<accessories.size()){selectedAccessory=index;accessoryKey=accessoryKey(accessories.get(index));}return true;}
        return false;
    }
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/scale,y/scale,b);}
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){if(navigation.expanded())return true;if(tab==2&&b==0&&x/scale>left+183&&x/scale<left+434&&y/scale>top+126&&y/scale<top+298){panX=Math.max(-600,Math.min(600,panX+(float)(dx/scale)));panY=Math.max(-600,Math.min(600,panY+(float)(dy/scale)));return true;}return super.mouseDragged(x/scale,y/scale,b,dx/scale,dy/scale);}
    @Override public boolean mouseScrolled(double x,double y,double d){if(navigation.expanded())return true;if(tab==2&&x/scale>left+183&&x/scale<left+434){zoom=Math.max(.5f,Math.min(4,zoom+(float)d*.15f));return true;}return super.mouseScrolled(x/scale,y/scale,d);}
    @Override public boolean keyPressed(int key,int scan,int mods){if(navigation.dismiss(key))return true;if(ClientEvents.CHARACTER.matches(key,scan)){onClose();return true;}if(minecraft.options.keyInventory.matches(key,scan)){HubNavigation.open(0);return true;}return super.keyPressed(key,scan,mods);}
    @Override public boolean isPauseScreen(){return false;}
}





