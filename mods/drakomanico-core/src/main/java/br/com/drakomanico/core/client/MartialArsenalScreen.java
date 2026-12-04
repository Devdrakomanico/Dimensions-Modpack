package br.com.drakomanico.core.client;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;

/** Read-only guide. Recipes and transformations remain owned by the server recipe manager. */
public final class MartialArsenalScreen extends AtlasPageScreen {
    private final Screen parent;private int page;private ItemStack hovered=ItemStack.EMPTY;private final List<HubTheme.RuneButton> tabs=new ArrayList<>(),recipes=new ArrayList<>();
    private static final String[] ITEMS={"iron","gold","diamond","netherite"},NAMES={"FERRO · INÍCIO","OURO · ALTERNATIVA","DIAMANTE · MELHORIA","NETHERITA · AVANÇADO"};
    private static final String[] COSTS={"Bancada: 3 ferros, 2 couros e 1 graveto.","Ferraria: ferro + ouro + Pedra do Legado.","Ferraria: ferro ou ouro + diamante + Pedra.","Ferraria: diamante + netherita + molde vanilla."};
    private static final String[] ARTS={"boxing","taekwondo","muaythai"},ARTNAMES={"MANUAL DE BOXE","MANUAL DE TAEKWONDO","MANUAL DE MUAY THAI"};
    public MartialArsenalScreen(Screen parent){super("Arsenal marcial",2);this.parent=parent;}
    public static ItemStack entryStack(int page,int row){String id=page==0?"ef_weapon_extended:"+ITEMS[row]+"_knuckles":"epicfight:skillbook";var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));if(item==null||item==Items.AIR)return ItemStack.EMPTY;var stack=new ItemStack(item);if(page==1)stack.getOrCreateTag().putString("skill","zenitharts:"+ARTS[row]);return stack;}
    @Override protected void init(){super.init();tabs.clear();recipes.clear();for(int i=0;i<3;i++){final int n=i;tabs.add(addRenderableWidget(new HubTheme.RuneButton(x+25,y+211+i*28,135,22,new String[]{"MANOPLAS","MANUAIS","EVOLUÇÃO"}[i],b->{page=n;refresh();})));}for(int i=0;i<4;i++){final int n=i;recipes.add(addRenderableWidget(new HubTheme.RuneButton(x+495,y+126+i*45,96,20,"VER RECEITA",b->{var s=entryStack(page,n);if(s.isEmpty())return;var id=ForgeRegistries.ITEMS.getKey(s.getItem());minecraft.setScreen(new RecipeBookScreen(this,new ConstructionCatalog.Entry(id,s,s.getHoverName().getString(),id.toString(),ConstructionCatalog.WEAPONS)));})));}addRenderableWidget(new HubTheme.RuneButton(x+25,y+330,135,22,"VOLTAR",b->onClose()));refresh();}
    private void refresh(){for(int i=0;i<tabs.size();i++)tabs.get(i).selected(page==i);for(int i=0;i<recipes.size();i++){recipes.get(i).visible=page<2&&(page==0||i<3);recipes.get(i).active=recipes.get(i).visible&&!entryStack(page,i).isEmpty();}}
    private void body(GuiGraphics g,String s,int px,int py,int w,int color){for(var row:font.split(HubTheme.component(s),w)){g.drawString(font,row,x+px,y+py,color,false);py+=12;}}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){hovered=ItemStack.EMPTY;HubTheme.panel(g,x+18,y+80,151,280,"SEU ARSENAL");HubTheme.panel(g,x+180,y+80,425,280,page==0?"CAMINHOS DAS MANOPLAS":page==1?"APRENDA SUA ARTE":"EVOLUÇÃO DO EQUIPAMENTO");body(g,"Fabrique sua primeira manopla, aprenda uma arte e evolua seu equipamento na Forja do Legado.",26,111,131,DrakoTheme.TEXT);
        if(page<2){int count=page==0?4:3;for(int i=0;i<count;i++){int py=115+i*45;g.fill(x+192,y+py,x+593,y+py+41,0xff211b23);var s=entryStack(page,i);g.renderItem(s,x+199,y+py+11);if(mx>=x+199&&mx<x+215&&my>=y+py+11&&my<y+py+27)hovered=s;HubTheme.text(g,page==0?NAMES[i]:ARTNAMES[i],x+223,y+py+5,DrakoTheme.GOLD);body(g,page==0?COSTS[i]:"Livro + 2 couros + Pedra + "+new String[]{"ferro.","pena.","cobre."}[i],223,py+20,264,DrakoTheme.TEXT);}body(g,page==0?"Melhorias de material preservam a evolução na ferraria. Ouro é uma alternativa; não é etapa obrigatória.":"Fabrique o manual na bancada e use-o para aprender. Depois equipe a arte no painel anterior. As três artes são alternativas.",195,page==0?304:262,394,DrakoTheme.MUTED);}
        else{body(g,"MATERIAL E RARIDADE SÃO DIFERENTES",197,114,390,DrakoTheme.GOLD);body(g,"Ferro, ouro, diamante e netherita definem o equipamento base. Trocar o material na ferraria não aumenta automaticamente a raridade.",197,137,390,DrakoTheme.TEXT);body(g,"NÍVEL E RARIDADE",197,183,390,DrakoTheme.GOLD);body(g,"Derrote inimigos com sua manopla equipada para ganhar experiência. Na Forja, eleve a raridade com Pedra do Legado e níveis de experiência. O painel mostra os requisitos atuais.",197,205,390,DrakoTheme.TEXT);body(g,"RUNAS",197,263,390,DrakoTheme.GOLD);body(g,"Brasa ou Gelo podem ser imbuídas nas manoplas pela Forja. Guarda é para armaduras. Uma nova runa substitui a anterior.",197,285,390,DrakoTheme.TEXT);}
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){super.render(g,mx,my,partial);if(!navigation.expanded()&&!hovered.isEmpty())g.renderTooltip(font,hovered,mx,my);}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
