package br.com.drakomanico.core.client;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.fml.ModList;

/** Read-only mod selector from actual catalog entries; no enable/disable/install actions. */
public final class CatalogModScreen extends AtlasPageScreen {
    private record Origin(String id,String name,long items){}
    private final Screen parent;private final Consumer<String> choose;private final String current;
    private final List<Origin> origins;private List<Origin> filtered=List.of();private String query="";private int page;
    private final List<HubTheme.RuneButton> rows=new ArrayList<>();private HubTheme.RuneButton previous,next;
    public CatalogModScreen(Screen parent,String current,Consumer<String> choose){
        super("Origem dos itens",7);this.parent=parent;this.current=current;this.choose=choose;
        var entries=ConstructionCatalog.entries();var counts=new TreeMap<String,Long>();for(var e:entries)counts.merge(e.id().getNamespace(),1L,Long::sum);
        var list=new ArrayList<Origin>();list.add(new Origin("Todos os mods","Todos os mods",entries.size()));counts.forEach((id,count)->list.add(new Origin(id,name(id),count)));origins=List.copyOf(list);
    }
    static String name(String id){if(id.equals("minecraft"))return "Minecraft";return ModList.get().getModContainerById(id).map(c->c.getModInfo().getDisplayName()).orElse(id);}
    @Override protected void init(){
        super.init();var search=addRenderableWidget(new EditBox(font,x+195,y+106,390,18,HubTheme.component("Buscar mod ou identificador")));search.setMaxLength(80);search.setValue(query);search.setHint(HubTheme.component("Buscar mod ou identificador…"));search.setResponder(s->{query=s;page=0;filter();});
        rows.clear();for(int i=0;i<8;i++){final int at=i;rows.add(addRenderableWidget(new HubTheme.RuneButton(x+195,y+139+i*23,394,21,"",b->choose.accept(filtered.get(page*8+at).id()))));}
        previous=addRenderableWidget(new HubTheme.RuneButton(x+195,y+332,28,21,"<",b->{page--;filter();}));next=addRenderableWidget(new HubTheme.RuneButton(x+561,y+332,28,21,">",b->{page++;filter();}));
        addRenderableWidget(new HubTheme.RuneButton(x+25,y+329,135,22,"VOLTAR SEM ALTERAR",b->onClose()));filter();
    }
    private void filter(){String q=query.strip().toLowerCase(Locale.ROOT);filtered=origins.stream().filter(o->(o.name()+" "+o.id()).toLowerCase(Locale.ROOT).contains(q)).toList();page=Math.max(0,Math.min(page,Math.max(0,(filtered.size()-1)/8)));for(int i=0;i<rows.size();i++){var b=rows.get(i);int n=page*8+i;b.visible=n<filtered.size();if(b.visible){var o=filtered.get(n);b.setMessage(HubTheme.component(HubTheme.fit(o.name()+" · "+o.items()+" itens",370)));b.selected(o.id().equals(current));}}if(previous!=null){previous.active=page>0;next.active=(page+1)*8<filtered.size();}}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){
        HubTheme.panel(g,x+14,y+78,155,279,"ORIGEM");HubTheme.panel(g,x+179,y+78,427,279,"MODS DO ACERVO");WorkshopTheme.emblem(g,x+62,y+109,60);
        int ty=y+192;for(var line:font.split(HubTheme.component("Pesquise pelo nome do mod ou identificador. A contagem considera todos os itens do acervo, antes dos filtros de categoria."),128)){g.drawString(font,line,x+28,ty,DrakoTheme.TEXT,false);ty+=13;}
        if(filtered.isEmpty())HubTheme.text(g,"Nenhuma origem encontrada. Tente outro nome.",x+207,y+170,DrakoTheme.MUTED);
        g.drawCenteredString(font,HubTheme.component((page+1)+" / "+Math.max(1,(filtered.size()+7)/8)+" · "+filtered.size()+" origens"),x+391,y+338,DrakoTheme.GOLD);
        HubTheme.hint(g,"Selecione uma origem para filtrar o catálogo · Esc: voltar sem alterar",x+20,y+358,578);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean mouseScrolled(double mx,double my,double delta){if(navigation.expanded())return true;page+=delta<0?1:-1;filter();return true;}
}
