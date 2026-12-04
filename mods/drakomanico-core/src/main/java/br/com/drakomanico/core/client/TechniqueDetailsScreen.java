package br.com.drakomanico.core.client;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;

/** Full bounded description and real parent requirements; no mutation or purchase controls. */
public final class TechniqueDetailsScreen extends AtlasPageScreen {
    private final Screen parent;private final ExternalHubData.Node node;private final List<ExternalHubData.Node> nodes;private final int points;private final String description;
    private List<FormattedCharSequence> body=List.of();private int scroll;private HubTheme.RuneButton up,down;
    private static final int LINES=15;
    public TechniqueDetailsScreen(Screen parent,ExternalHubData.Node node,List<ExternalHubData.Node> nodes,int points,String description){super("Ficha da técnica",2);this.parent=parent;this.node=node;this.nodes=List.copyOf(nodes);this.points=points;this.description=description;}
    @Override protected void init(){super.init();var text=new ArrayList<FormattedCharSequence>();add(text,"EFEITOS E USO");add(text,description.isBlank()?"Consulte a descrição da técnica no Epic Fight.":description);add(text,"");add(text,"REQUISITOS ANTERIORES");if(node.parents().isEmpty())add(text,"Nenhuma técnica anterior informada.");for(String id:node.parents()){var p=nodes.stream().filter(n->n.id().equals(id)).findFirst();add(text,p.map(n->(TacticsView.unlocked(n)?"Liberada: ":"Pendente: ")+n.title()).orElse("Requisito definido pela árvore de origem."));}add(text,"");add(text,TacticsView.reason(node,points,nodes));body=List.copyOf(text);scroll=Math.min(scroll,Math.max(0,body.size()-LINES));
        addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"VOLTAR À ÁRVORE",b->onClose()));up=addRenderableWidget(new HubTheme.RuneButton(x+195,y+331,28,21,"<",b->move(-LINES)));down=addRenderableWidget(new HubTheme.RuneButton(x+561,y+331,28,21,">",b->move(LINES)));move(0);
    }
    private void add(List<FormattedCharSequence> list,String value){if(value.isBlank())list.add(net.minecraft.network.chat.Component.literal(" ").getVisualOrderText());else list.addAll(font.split(HubTheme.component(value),385));}
    private void move(int delta){scroll=Math.max(0,Math.min(Math.max(0,body.size()-LINES),scroll+delta));if(up!=null){up.active=scroll>0;down.active=scroll+LINES<body.size();}}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){HubTheme.panel(g,x+14,y+78,155,279,"TÉCNICA EM FOCO");HubTheme.panel(g,x+179,y+78,427,279,"DESCRIÇÃO E REQUISITOS");if(node.icon()!=null)g.blit(node.icon(),x+69,y+109,48,48,0,0,256,256,256,256);else RuneIcons.draw(g,RuneIcons.COMBAT,x+69,y+109,48,DrakoTheme.GOLD);
        int ty=y+180;for(var line:font.split(HubTheme.component(node.title()),128)){if(ty>y+224)break;g.drawString(font,line,x+28,ty,DrakoTheme.TEXT,false);ty+=12;}
        HubTheme.text(g,TacticsView.state(node),x+28,y+244,node.canUnlock()||TacticsView.unlocked(node)?DrakoTheme.GOLD:DrakoTheme.MUTED);HubTheme.text(g,"Custo: "+node.cost(),x+28,y+272,DrakoTheme.TEXT);HubTheme.text(g,"Disponíveis: "+points,x+28,y+291,DrakoTheme.GOLD);
        for(int i=scroll;i<Math.min(body.size(),scroll+LINES);i++)g.drawString(font,body.get(i),x+195,y+107+(i-scroll)*13,DrakoTheme.TEXT,false);
        g.drawCenteredString(font,HubTheme.component((scroll+1)+"–"+Math.min(body.size(),scroll+LINES)+" / "+body.size()+" linhas"),x+392,y+337,DrakoTheme.MUTED);HubTheme.hint(g,"Consulta sem gasto de pontos · Role/PgUp/PgDn: descrição · Esc: voltar",x+20,y+358,578);
    }
    @Override public boolean mouseScrolled(double mx,double my,double delta){if(navigation.expanded())return true;move(delta<0?1:-1);return true;}
    @Override public boolean keyPressed(int key,int scan,int mods){if(navigation.dismiss(key))return true;if(key==266||key==267){move(key==267?LINES:-LINES);return true;}return super.keyPressed(key,scan,mods);}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
