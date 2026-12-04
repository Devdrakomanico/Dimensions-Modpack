package br.com.drakomanico.core.client;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.ItemStack;

public final class ConstructionScreen extends AtlasPageScreen {
    private EditBox search;private int category,page,modIndex,recipeIndex;private String query="",notice="";private List<String> mods=List.of();private List<ConstructionCatalog.Entry> filtered=List.of();private ConstructionCatalog.Entry selected;
    private static final int[] CATEGORY_ORDER={0,1,2,10,3,4,5,6,7,8,9};
    private static final int[] CATEGORY_ICONS={RuneIcons.BAG,RuneIcons.COMBAT,RuneIcons.ARMOR,RuneIcons.LEGACY,RuneIcons.BAG,RuneIcons.LOCK,RuneIcons.SHIELD,RuneIcons.CHEST,RuneIcons.MAGIC,RuneIcons.RELIC,RuneIcons.LIFE};
    private final List<HubTheme.RuneButton> categoryButtons=new ArrayList<>();private HubTheme.RuneButton modButton,recipeButton,usesButton,favoriteButton,previous,next,clear;
    private Object recipeManager;private int revision=-1;
    public ConstructionScreen(){super("Catálogo de Itens e Receitas",7);}
    @Override protected void init(){super.init();var catalog=ConstructionCatalog.entries();mods=new ArrayList<>();mods.add("Todos os mods");catalog.stream().map(e->e.id().getNamespace()).distinct().sorted().forEach(mods::add);modIndex=Math.min(modIndex,mods.size()-1);categoryButtons.clear();for(int i=0;i<CATEGORY_ORDER.length;i++){final int n=CATEGORY_ORDER[i];categoryButtons.add(addRenderableWidget(new HubTheme.RuneButton(x+25,y+106+i*18,135,17,HubTheme.fit(ConstructionCatalog.CATEGORIES[n],104),b->{category=n;page=0;filter();}).emblem(CATEGORY_ICONS[i])));}
        search=addRenderableWidget(new EditBox(font,x+191,y+103,231,17,HubTheme.component("Buscar item ou mod")));search.setMaxLength(80);search.setHint(HubTheme.component("Buscar item ou mod…"));search.setValue(query);search.setResponder(value->{query=value;page=0;filter();});
        modButton=addRenderableWidget(new HubTheme.RuneButton(x+25,y+313,135,21,"ESCOLHER MOD",b->minecraft.setScreen(new CatalogModScreen(this,mods.get(modIndex),this::chooseMod))));
        previous=addRenderableWidget(new HubTheme.RuneButton(x+190,y+333,28,19,"<",b->{page=Math.max(0,page-1);updateActions();}));next=addRenderableWidget(new HubTheme.RuneButton(x+394,y+333,28,19,">",b->{page=Math.min(Math.max(0,(filtered.size()-1)/56),page+1);updateActions();}));
        clear=addRenderableWidget(new HubTheme.RuneButton(x+207,y+241,200,22,"LIMPAR FILTROS",b->{query="";category=ConstructionCatalog.ALL;modIndex=page=0;search.setValue("");filter();}));
        recipeButton=addRenderableWidget(new HubTheme.RuneButton(x+460,y+273,132,22,"ABRIR RECEITUÁRIO",b->showRecipe(false)).emblem(RuneIcons.BAG));usesButton=addRenderableWidget(new HubTheme.RuneButton(x+460,y+301,132,22,"VER USOS",b->showRecipe(true)));favoriteButton=addRenderableWidget(new HubTheme.RuneButton(x+460,y+329,132,22,"FAVORITAR",b->{if(selected!=null){ConstructionCatalog.toggle(selected);filter();}}));filter();recipeManager=minecraft.level==null?null:minecraft.level.getRecipeManager();
    }
    private void filter(){if(mods.isEmpty())return;revision=ConstructionCatalog.revision;String q=query.strip().toLowerCase(Locale.ROOT),mod=mods.get(modIndex);filtered=ConstructionCatalog.entries().stream().filter(e->q.isBlank()||e.search().contains(q)).filter(e->modIndex==0||e.id().getNamespace().equals(mod)).filter(e->ConstructionCatalog.matchesCategory(e,category)).toList();page=Math.min(page,Math.max(0,(filtered.size()-1)/56));for(int i=0;i<categoryButtons.size();i++)categoryButtons.get(i).selected(CATEGORY_ORDER[i]==category);if(selected!=null){var id=selected.id();selected=filtered.stream().filter(e->e.id().equals(id)).findFirst().orElse(null);}if(modButton!=null)modButton.setTooltip(net.minecraft.client.gui.components.Tooltip.create(HubTheme.component("Origem: "+mod+" · clique para pesquisar")));updateActions();}
    private void chooseMod(String id){modIndex=Math.max(0,mods.indexOf(id));page=0;filter();minecraft.setScreen(this);}
    private void updateActions(){if(previous!=null)previous.active=page>0;if(next!=null)next.active=(page+1)*56<filtered.size();if(clear!=null)clear.visible=filtered.isEmpty();if(recipeButton!=null){recipeButton.active=selected!=null;usesButton.active=selected!=null&&OptionalLibraries.recipes();favoriteButton.active=selected!=null;}}
    private void showRecipe(boolean uses){if(selected==null)return;if(!uses){minecraft.setScreen(new RecipeBookScreen(this,selected));return;}if(!OptionalLibraries.recipe(selected.stack(),uses)){notice=uses?"Nenhum uso conhecido no JEI":"Nenhuma receita conhecida no JEI";return;}notice=uses?"Usos consultados no JEI":"Receitas consultadas no JEI";}
    @Override public void tick(){if(minecraft.level!=null&&(recipeManager!=minecraft.level.getRecipeManager()||revision!=ConstructionCatalog.revision)){recipeManager=minecraft.level.getRecipeManager();filter();}recipeButton.active=selected!=null;usesButton.active=selected!=null&&OptionalLibraries.recipes();favoriteButton.active=selected!=null;if(selected!=null)favoriteButton.setMessage(HubTheme.component(ConstructionCatalog.favorite(selected)?"REMOVER FAVORITO":"FAVORITAR"));}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){HubTheme.panel(g,x+14,y+78,155,279,"ACERVO");HubTheme.panel(g,x+179,y+78,258,279,"ITENS E RECEITAS");HubTheme.panel(g,x+447,y+78,159,279,"RECEITUÁRIO");
        for(int i=page*56;i<Math.min(filtered.size(),page*56+56);i++){var e=filtered.get(i);int col=i%56%8,row=i%56/8,px=x+195+col*28,py=y+131+row*28;HubTheme.slot(g,px,py,false);if(e==selected)g.fill(px-2,py-2,px+18,py+18,0x90ad344b);g.renderItem(e.stack(),px,py);if(ConstructionCatalog.favorite(e))g.fill(px+13,py-2,px+17,py+1,DrakoTheme.GOLD);}
        HubTheme.text(g,(page+1)+" / "+Math.max(1,(filtered.size()+55)/56)+" · "+filtered.size()+" itens",x+229,y+339,DrakoTheme.MUTED);
        HubTheme.text(g,HubTheme.fit(modIndex==0?"Origem: todos os mods":CatalogModScreen.name(mods.get(modIndex)),130),x+26,y+341,DrakoTheme.MUTED);
        if(filtered.isEmpty()){WorkshopTheme.emblem(g,x+274,y+153,54);g.drawCenteredString(font,HubTheme.component("Nenhum item encontrado"),x+307,y+218,DrakoTheme.GOLD);}
        if(selected!=null){int ty=y+106;for(var line:font.split(HubTheme.component(selected.name()),132)){g.drawString(font,line,x+460,ty,DrakoTheme.GOLD,false);ty+=11;if(ty>y+128)break;}g.pose().pushPose();g.pose().translate(x+502,y+140,0);g.pose().scale(2.5f,2.5f,1);g.renderItem(selected.stack(),0,0);g.pose().popPose();HubTheme.text(g,HubTheme.fit(selected.id().getNamespace(),132),x+460,y+186,DrakoTheme.MUTED);
            var recipes=ConstructionCatalog.recipes(selected);HubTheme.text(g,recipes.isEmpty()?"Consultar processo no JEI":recipes.size()+" receitas disponíveis",x+460,y+202,DrakoTheme.TEXT);
            int lineY=y+223;for(var line:font.split(HubTheme.component("Abra o receituário para ver a estação, a grade e a quantidade produzida."),132)){g.drawString(font,line,x+460,lineY,DrakoTheme.MUTED,false);lineY+=11;if(lineY>y+257)break;}
        }else {int ty=y+112;for(var line:font.split(HubTheme.component("Selecione um item. Consulte receitas e usos dos mods pelo receituário integrado."),132)){g.drawString(font,line,x+460,ty,DrakoTheme.MUTED,false);ty+=12;}}
        HubTheme.hint(g,notice.isBlank()?"Consulta · "+ConstructionCatalog.CATEGORIES[category]+" · selecione um item para receitas e usos":notice,x+20,y+358,578);
    }
    private ConstructionCatalog.Entry hovered(double mx,double my){int vx=(int)(mx/layout.scale())-x-195,vy=(int)(my/layout.scale())-y-131;if(vx<0||vy<0||vx>=8*28||vy>=7*28||vx%28>=16||vy%28>=16)return null;int index=page*56+vy/28*8+vx/28;return index<filtered.size()?filtered.get(index):null;}
    @Override public boolean mouseClicked(double mx,double my,int button){if(super.mouseClicked(mx,my,button))return true;var e=hovered(mx,my);if(e!=null&&button==0){selected=e;recipeIndex=0;return true;}return false;}
    @Override public boolean mouseScrolled(double mx,double my,double delta){if(navigation.expanded())return true;page=Math.max(0,Math.min(Math.max(0,(filtered.size()-1)/56),page+(delta<0?1:-1)));updateActions();return true;}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){super.render(g,mx,my,partial);var e=hovered(mx,my);if(!navigation.expanded()&&e!=null)g.renderTooltip(font,e.stack(),mx,my);}
}
