package br.com.drakomanico.core.client;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Searchable snapshot for consultation. Choosing a row returns to the live tree; no unlock action here. */
public final class TechniqueListScreen extends AtlasPageScreen {
    private final Screen parent;private final String treeName;private final List<ExternalHubData.Node> nodes;private final Consumer<String> choose;
    private String query="";private int page,filter;private EditBox search;private List<ExternalHubData.Node> found=List.of();private final List<HubTheme.RuneButton> rows=new ArrayList<>();private HubTheme.RuneButton previous,next,clear,filterButton;
    public TechniqueListScreen(Screen parent,String treeName,List<ExternalHubData.Node> nodes,Consumer<String> choose){super("Técnicas da árvore",2);this.parent=parent;this.treeName=treeName;this.nodes=List.copyOf(nodes);this.choose=choose;}
    @Override protected void init(){
        super.init();search=addRenderableWidget(new EditBox(font,x+195,y+104,238,18,HubTheme.component("Buscar técnica")));search.setMaxLength(80);search.setHint(HubTheme.component("Buscar nome ou identificador…"));search.setValue(query);search.setResponder(s->{query=s;page=0;refresh();});
        filterButton=addRenderableWidget(new HubTheme.RuneButton(x+444,y+102,145,21,"TODAS",b->{filter=(filter+1)%3;page=0;refresh();}));
        rows.clear();for(int i=0;i<8;i++){final int at=i;rows.add(addRenderableWidget(new HubTheme.RuneButton(x+195,y+135+i*23,394,21,"",b->choose.accept(found.get(page*8+at).id()))));}
        previous=addRenderableWidget(new HubTheme.RuneButton(x+195,y+331,28,21,"<",b->{page--;refresh();}));next=addRenderableWidget(new HubTheme.RuneButton(x+561,y+331,28,21,">",b->{page++;refresh();}));
        clear=addRenderableWidget(new HubTheme.RuneButton(x+253,y+227,277,23,"LIMPAR BUSCA E FILTRO",b->{query="";filter=0;page=0;search.setValue("");refresh();}));
        addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"VOLTAR À ÁRVORE",b->onClose()));refresh();
    }
    private void refresh(){String q=query.strip().toLowerCase(Locale.ROOT);found=nodes.stream().filter(n->(n.title()+" "+n.id()).toLowerCase(Locale.ROOT).contains(q)).filter(n->filter==0||(filter==1?n.canUnlock():TacticsView.unlocked(n))).toList();page=Math.max(0,Math.min(page,Math.max(0,(found.size()-1)/8)));
        for(int i=0;i<rows.size();i++){var b=rows.get(i);int n=page*8+i;b.visible=n<found.size();if(b.visible){var item=found.get(n);b.setMessage(HubTheme.component(HubTheme.fit(item.title(),235)+" · "+TacticsView.state(item)));}}
        if(previous!=null){previous.active=page>0;next.active=(page+1)*8<found.size();clear.visible=found.isEmpty();filterButton.setMessage(HubTheme.component(switch(filter){case 1->"DISPONÍVEIS";case 2->"LIBERADAS";default->"TODAS";}));}
    }
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){
        HubTheme.panel(g,x+14,y+78,155,279,"TÉCNICAS");HubTheme.panel(g,x+179,y+78,427,279,"BUSCA NA ÁRVORE");RuneIcons.draw(g,RuneIcons.COMBAT,x+63,y+111,56,DrakoTheme.GOLD);
        int ty=y+191;for(var line:font.split(HubTheme.component(treeName+". Selecione uma técnica para voltar à árvore e conferir requisitos. A lista é uma consulta; não gasta pontos."),128)){if(ty>y+313)break;g.drawString(font,line,x+28,ty,DrakoTheme.TEXT,false);ty+=12;}
        if(found.isEmpty())g.drawCenteredString(font,HubTheme.component("Nenhuma técnica neste filtro."),x+392,y+195,DrakoTheme.GOLD);
        g.drawCenteredString(font,HubTheme.component((page+1)+" / "+Math.max(1,(found.size()+7)/8)+" · "+found.size()+" técnicas"),x+392,y+337,DrakoTheme.GOLD);
        HubTheme.hint(g,"Estados e custos pertencem ao Epic Skills · Esc: voltar à árvore",x+20,y+358,578);
    }
    @Override public boolean mouseScrolled(double mx,double my,double delta){if(navigation.expanded())return true;page+=delta<0?1:-1;refresh();return true;}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
