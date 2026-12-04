package br.com.drakomanico.core.client;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
/** Actual recipe data; only standard processes receive a native diagram. Special machines use JEI. */
public final class RecipeBookScreen extends AtlasPageScreen {
    private final Screen parent;private final ConstructionCatalog.Entry entry;private List<Recipe<?>> recipes=List.of();private List<ItemStack[]> ingredients=List.of();private Recipe<?> recipe;private ItemStack result=ItemStack.EMPTY,hovered=ItemStack.EMPTY;
    private long alternativesClock;private int revision=-1,ticks;private int index,gridWidth=3;private String station="",details="";private boolean diagram;private HubTheme.RuneButton previous,next,jei;private ItemStack stationItem=ItemStack.EMPTY;
    private int[] assigned=new int[0];private ItemStack[] supplied=new ItemStack[0];private int required,missing,hoveredIngredient=-1;
    public RecipeBookScreen(Screen parent,ConstructionCatalog.Entry entry){super("Receituário",7);this.parent=parent;this.entry=entry;}
    @Override protected void init(){super.init();ConstructionCatalog.entries();revision=ConstructionCatalog.revision;recipes=ConstructionCatalog.recipes(entry);index=Math.min(index,Math.max(0,recipes.size()-1));
        previous=addRenderableWidget(new HubTheme.RuneButton(x+210,y+308,28,22,"<",b->{index=Math.max(0,index-1);select();}));next=addRenderableWidget(new HubTheme.RuneButton(x+380,y+308,28,22,">",b->{index=Math.min(recipes.size()-1,index+1);select();}));
        jei=addRenderableWidget(new HubTheme.RuneButton(x+460,y+277,132,22,"DETALHES NO JEI",b->OptionalLibraries.recipe(entry.stack(),false)));jei.active=OptionalLibraries.recipes();
        addRenderableWidget(new HubTheme.RuneButton(x+460,y+308,132,22,"VOLTAR",b->onClose()));select();
    }
    @Override public void tick(){if(revision!=ConstructionCatalog.revision){ConstructionCatalog.entries();revision=ConstructionCatalog.revision;recipes=ConstructionCatalog.recipes(entry);index=Math.min(index,Math.max(0,recipes.size()-1));select();}else if(++ticks%5==0)refreshSupply();}
    private void select(){recipe=recipes.isEmpty()?null:recipes.get(index);result=recipe==null?entry.stack():recipe.getResultItem(minecraft.level.registryAccess());ingredients=recipe==null?List.of():recipe.getIngredients().stream().map(Ingredient::getItems).toList();gridWidth=recipe instanceof ShapedRecipe shaped?shaped.getWidth():3;
        if(recipe instanceof SmithingTransformRecipe smith){var views=new ArrayList<ItemStack[]>();for(int i=0;i<3;i++){final int slot=i;var list=new ArrayList<ItemStack>();for(var entry:ConstructionCatalog.entries()){var s=entry.stack();if(!s.isEmpty()&&smithAccepts(smith,slot,s))list.add(s);}views.add(list.toArray(ItemStack[]::new));}ingredients=List.copyOf(views);}
        alternativesClock=net.minecraft.Util.getMillis();hovered=ItemStack.EMPTY;hoveredIngredient=-1;
        stationItem=new ItemStack(recipe instanceof CraftingRecipe?net.minecraft.world.item.Items.CRAFTING_TABLE:recipe instanceof BlastingRecipe?net.minecraft.world.item.Items.BLAST_FURNACE:recipe instanceof SmokingRecipe?net.minecraft.world.item.Items.SMOKER:recipe instanceof CampfireCookingRecipe?net.minecraft.world.item.Items.CAMPFIRE:recipe instanceof SmeltingRecipe?net.minecraft.world.item.Items.FURNACE:recipe instanceof StonecutterRecipe?net.minecraft.world.item.Items.STONECUTTER:net.minecraft.world.item.Items.BOOK);
        diagram=recipe instanceof CraftingRecipe&&recipe.canCraftInDimensions(3,3)||recipe instanceof AbstractCookingRecipe||recipe instanceof StonecutterRecipe;
        station=recipe instanceof CraftingRecipe?(recipe.canCraftInDimensions(2,2)?"Inventário 2 × 2 ou bancada":"Bancada de trabalho · 3 × 3"):recipe instanceof SmeltingRecipe?"Fornalha":recipe instanceof BlastingRecipe?"Alto-forno":recipe instanceof SmokingRecipe?"Defumador":recipe instanceof CampfireCookingRecipe?"Fogueira":recipe instanceof StonecutterRecipe?"Cortador de pedras":"Processo especial · consulte o JEI";
        details=recipe instanceof AbstractCookingRecipe cooking?String.format(Locale.forLanguageTag("pt-BR"),"Tempo: %.1f s · XP de fundição: %.2f",cooking.getCookingTime()/20d,cooking.getExperience()):recipe instanceof ShapelessRecipe?"Sem formato: a ordem dos ingredientes não importa.":recipe instanceof ShapedRecipe?"Com formato: respeite a posição dos ingredientes.":"Consulte a estação e as regras do mod no JEI.";
        if(recipe instanceof SmithingTransformRecipe){stationItem=new ItemStack(net.minecraft.world.item.Items.SMITHING_TABLE);station="Bancada de ferraria";diagram=true;details="Ordem: molde, equipamento base e material. A transformação preserva os dados do equipamento base.";}
        previous.active=index>0;next.active=index+1<recipes.size();refreshSupply();
    }
    private void refreshSupply(){
        assigned=new int[ingredients.size()];Arrays.fill(assigned,-2);supplied=new ItemStack[ingredients.size()];Arrays.fill(supplied,ItemStack.EMPTY);required=missing=0;
        if(!diagram||recipe==null||minecraft.player==null||ingredients.size()>9)return;
        var stock=minecraft.player.getInventory().items;var requirements=new ArrayList<Integer>();
        for(int i=0;i<ingredients.size();i++)if(recipe instanceof SmithingTransformRecipe||!recipe.getIngredients().get(i).isEmpty())requirements.add(i);
        int[] counts=new int[stock.size()];for(int i=0;i<counts.length;i++)counts[i]=stock.get(i).getCount();
        boolean[][] accepts=new boolean[requirements.size()][stock.size()];
        for(int r=0;r<requirements.size();r++)for(int i=0;i<stock.size();i++)accepts[r][i]=!stock.get(i).isEmpty()&&(recipe instanceof SmithingTransformRecipe smith?smithAccepts(smith,requirements.get(r),stock.get(i)):recipe.getIngredients().get(requirements.get(r)).test(stock.get(i)));
        var plan=RecipeSupply.assign(counts,accepts);required=requirements.size();
        for(int r=0;r<plan.length;r++){int at=requirements.get(r);assigned[at]=plan[r];if(plan[r]<0)missing++;else{var stack=stock.get(plan[r]).copy();stack.setCount(1);supplied[at]=stack;}}
        if(recipe instanceof SmithingTransformRecipe smith){result=recipe.getResultItem(minecraft.level.registryAccess());if(missing==0){var input=new net.minecraft.world.SimpleContainer(supplied);if(smith.matches(input,minecraft.level))result=smith.assemble(input,minecraft.level.registryAccess());}}
    }
    private static boolean smithAccepts(SmithingRecipe recipe,int slot,ItemStack stack){return switch(slot){case 0->recipe.isTemplateIngredient(stack);case 1->recipe.isBaseIngredient(stack);default->recipe.isAdditionIngredient(stack);};}
    private void lines(GuiGraphics g,String value,int px,int py,int width,int max,int color){int n=0;for(var line:font.split(HubTheme.component(value),width)){if(n++==max)break;g.drawString(font,line,px,py,color,false);py+=12;}}
    private ItemStack option(int i){if(i<0||i>=ingredients.size())return ItemStack.EMPTY;if(i<supplied.length&&!supplied[i].isEmpty())return supplied[i];if(ingredients.get(i).length==0)return ItemStack.EMPTY;var choices=ingredients.get(i);return choices[(int)(alternativesClock/1500%choices.length)];}
    private void slot(GuiGraphics g,ItemStack item,int px,int py,int mx,int my){g.pose().pushPose();g.pose().translate(px,py,0);g.pose().scale(1.5f,1.5f,1);HubTheme.slot(g,0,0,false);if(!item.isEmpty()){g.renderItem(item,0,0);g.renderItemDecorations(font,item,0,0);}g.pose().popPose();if(!item.isEmpty()&&mx>=px&&mx<px+24&&my>=py&&my<py+24)hovered=item;}
    private void ingredient(GuiGraphics g,int i,int px,int py,int mx,int my){
        slot(g,option(i),px,py,mx,my);if(i<0||i>=assigned.length||assigned[i]==-2)return;
        int color=assigned[i]>=0?0xff84b89d:DrakoTheme.RED;g.hLine(px-1,px+24,py+26,color);
        // Shape plus text in the tooltip make availability readable without color alone.
        g.hLine(px+19,px+23,py-3,color);if(assigned[i]>=0)g.vLine(px+21,py-5,py-1,color);
        if(mx>=px-3&&mx<px+27&&my>=py-3&&my<py+27){hoveredIngredient=i;g.renderOutline(px,py,24,24,DrakoTheme.GOLD);}
    }
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){if(hovered.isEmpty()||navigation.expanded())alternativesClock=net.minecraft.Util.getMillis();hovered=ItemStack.EMPTY;hoveredIngredient=-1;HubTheme.panel(g,x+14,y+78,155,279,"PREPARO");HubTheme.panel(g,x+179,y+78,258,279,"INGREDIENTES / RESULTADO");HubTheme.panel(g,x+447,y+78,159,279,"RECEITUÁRIO");
        g.pose().pushPose();g.pose().translate(x+29,y+111,0);g.pose().scale(1.75f,1.75f,1);g.renderItem(stationItem,0,0);g.pose().popPose();lines(g,station,x+65,y+109,91,5,DrakoTheme.GOLD);lines(g,details,x+27,y+184,130,7,DrakoTheme.TEXT);lines(g,"+ Na bolsa · - Falta. Vale para uma fabricação. Passe o mouse para detalhes.",x+27,y+279,130,6,DrakoTheme.MUTED);
        if(recipe==null)lines(g,"Nenhuma receita fixa sincronizada. Este item pode vir de exploração, loot ou um processo especial; consulte o JEI.",x+205,y+126,205,9,DrakoTheme.TEXT);
        else if(diagram){if(recipe instanceof CraftingRecipe){for(int row=0;row<3;row++)for(int col=0;col<3;col++){int at=row*gridWidth+col;boolean present=recipe instanceof ShapedRecipe shaped?col<gridWidth&&row<shaped.getHeight():at<ingredients.size();if(present)ingredient(g,at,x+205+col*32,y+153+row*32,mx,my);else slot(g,ItemStack.EMPTY,x+205+col*32,y+153+row*32,mx,my);}}
            else if(recipe instanceof SmithingTransformRecipe){for(int i=0;i<3;i++){ingredient(g,i,x+205+i*32,y+185,mx,my);HubTheme.text(g,new String[]{"MOLDE","BASE","ADIÇÃO"}[i],x+203+i*32,y+223,DrakoTheme.MUTED);}}
            else ingredient(g,0,x+237,y+185,mx,my);
            g.fill(x+308,y+195,x+337,y+198,DrakoTheme.GOLD);g.fill(x+331,y+190,x+334,y+203,DrakoTheme.GOLD);g.fill(x+334,y+192,x+337,y+201,DrakoTheme.GOLD);slot(g,result,x+363,y+185,mx,my);
            HubTheme.text(g,"ENTRADA",x+205,y+131,DrakoTheme.MUTED);HubTheme.text(g,"SAÍDA × "+result.getCount(),x+350,y+160,DrakoTheme.GOLD);
            g.pose().pushPose();g.pose().translate(x+205,y+258,0);g.pose().scale(1.2f,1.2f,1);HubTheme.text(g,missing==0?"Ingredientes completos":("Faltam "+missing+" de "+required+" ingredientes"),0,0,missing==0?0xff84b89d:DrakoTheme.RED);g.pose().popPose();
            lines(g,"Uma fabricação · estação necessária"+(recipe instanceof AbstractCookingRecipe?" · combustível não contado":""),x+205,y+281,218,2,DrakoTheme.MUTED);
        }else lines(g,"Esta receita usa uma estação ou mecânica própria. Abra os detalhes no JEI para ver a disposição correta.",x+204,y+145,210,8,DrakoTheme.TEXT);
        lines(g,"Receita "+(recipes.isEmpty()?0:index+1)+" / "+recipes.size(),x+260,y+314,115,1,DrakoTheme.GOLD);
        lines(g,entry.name(),x+460,y+108,130,3,DrakoTheme.GOLD);slot(g,result,x+505,y+156,mx,my);lines(g,recipe==null?"Item consultado":"Produz: "+result.getCount(),x+460,y+193,130,2,DrakoTheme.TEXT);lines(g,CatalogModScreen.name(entry.id().getNamespace()),x+460,y+220,130,2,DrakoTheme.MUTED);
        HubTheme.hint(g,"Consulta de uma fabricação · alternativas pausam enquanto você inspeciona o ingrediente",x+20,y+358,578);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){super.render(g,mx,my,partial);if(!navigation.expanded()&&hoveredIngredient>=0){
        int i=hoveredIngredient;var text=new ArrayList<net.minecraft.network.chat.Component>();
        if(!hovered.isEmpty())text.addAll(hovered.getTooltipLines(minecraft.player,net.minecraft.world.item.TooltipFlag.Default.NORMAL));
        text.add(HubTheme.component(assigned[i]>=0?"Disponível na bolsa para esta fabricação":"Falta uma unidade para esta fabricação"));
        if(ingredients.get(i).length>1)text.add(HubTheme.component("Aceita "+ingredients.get(i).length+" alternativas; a unidade é contada uma vez."));
        g.renderComponentTooltip(font,text,mx,my);
    }else if(!navigation.expanded()&&!hovered.isEmpty())g.renderTooltip(font,hovered,mx,my);}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
