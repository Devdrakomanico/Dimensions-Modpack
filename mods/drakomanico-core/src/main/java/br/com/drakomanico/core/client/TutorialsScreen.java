package br.com.drakomanico.core.client;

import br.com.drakomanico.core.ClientConfig;
import br.com.drakomanico.core.DrakomanicoCore;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;

/** Illustrated help only. Previews are client-only examples, never entities added to the world. */
public final class TutorialsScreen extends AtlasPageScreen {
    private static final int VISIBLE_LINES=4;
    private final String initialGuide;private final int returnTab;private net.minecraft.client.gui.screens.Screen returnScreen;
    private List<TutorialContent.Guide> guides;private int selected,step,scroll;
    private final List<HubTheme.RuneButton> topics=new ArrayList<>();
    private final List<HubTheme.RuneButton> chapters=new ArrayList<>();
    private HubTheme.RuneButton previous,next,open,recipe;
    private List<FormattedCharSequence> description=List.of();private String note="",notice="";
    private ItemStack recipeItem=ItemStack.EMPTY;private ItemStack[] pictures=new ItemStack[3];
    private String[] captions=new String[3];private LivingEntity wolf,horse,pig;
    public TutorialsScreen(){this("register_pet",-1);}
    public TutorialsScreen(String guide,int returnTab){super("Tutoriais da Aventura",10);initialGuide=guide;this.returnTab=returnTab;}
    public TutorialsScreen(String guide,net.minecraft.client.gui.screens.Screen parent){this(guide,-1);returnScreen=parent;}
    @Override protected void init(){
        super.init();
        if(guides==null){
            var resource=new ResourceLocation("drakomanico_core","tutorials/pt_br.json");
            try(var reader=minecraft.getResourceManager().getResourceOrThrow(resource).openAsReader()){guides=TutorialContent.read(reader);}
            catch(Exception error){DrakomanicoCore.LOGGER.warn("DRAKO TUTORIALS: content unavailable: {}",error.toString());guides=List.of(new TutorialContent.Guide("help","Ajuda","TUTORIAIS",TutorialContent.Target.BESTIARY,TutorialContent.Scene.HELP,"",List.of(new TutorialContent.Step("Conteúdo indisponível","Reabra esta tela depois de conferir os recursos do modpack. O Bestiário continua acessível pelo Hub.",""))));}
            for(int i=0;i<guides.size();i++)if(guides.get(i).id().equals(initialGuide))selected=i;
        }
        topics.clear();for(int i=0;i<guides.size();i++){final int n=i;var topic=new HubTheme.RuneButton(x+25,y+105+i*25,135,22,HubTheme.fit(guides.get(i).label(),106),b->{selected=n;step=scroll=0;refresh();}).emblem(icon(guides.get(i).scene()));topic.setTooltip(net.minecraft.client.gui.components.Tooltip.create(HubTheme.component(guides.get(i).title())));topics.add(addRenderableWidget(topic));}
        chapters.clear();for(int i=0;i<12;i++){final int n=i;var chapter=new HubTheme.RuneButton(x+320+i*22,y+104,20,17,Integer.toString(i+1),b->{step=n;scroll=0;refresh();});chapters.add(addRenderableWidget(chapter));}
        recipe=addRenderableWidget(new HubTheme.RuneButton(x+25,y+334,135,19,"VER RECEITA",b->openRecipe()));
        previous=addRenderableWidget(new HubTheme.RuneButton(x+195,y+332,85,21,"ANTERIOR",b->changeStep(-1)));
        next=addRenderableWidget(new HubTheme.RuneButton(x+286,y+332,85,21,"PRÓXIMO",b->changeStep(1)));
        open=addRenderableWidget(new HubTheme.RuneButton(x+380,y+332,210,21,"ABRIR SISTEMA",b->openTarget()));
        var controls=addRenderableWidget(new HubTheme.RuneButton(x+114,y+80,45,17,"TECLAS",b->minecraft.setScreen(new ControlsHubScreen(this))));controls.setTooltip(net.minecraft.client.gui.components.Tooltip.create(HubTheme.component("Consultar teclas reais e voltar a este passo")));
        if(wolf==null&&minecraft.level!=null){wolf=EntityType.WOLF.create(minecraft.level);if(wolf instanceof Wolf tame)tame.setTame(true);horse=EntityType.HORSE.create(minecraft.level);pig=EntityType.PIG.create(minecraft.level);}
        refresh();
    }
    private TutorialContent.Guide guide(){return guides.get(selected);}
    private static int icon(TutorialContent.Scene scene){return switch(scene){case PET,FOOD->RuneIcons.LIFE;case MOUNT->RuneIcons.MOVE;case SUMMON->RuneIcons.RIFT;case FORGE->RuneIcons.RELIC;case STARTER->RuneIcons.HELMET;case ATLAS->RuneIcons.RIFT;case LEGACY->RuneIcons.LEGACY;case HELP->RuneIcons.KEY;};}
    private void changeStep(int amount){step=Math.max(0,Math.min(guide().steps().size()-1,step+amount));scroll=0;refresh();}
    private String bindings(String text){return text.replace("{use}",minecraft.options.keyUse.getTranslatedKeyMessage().getString()).replace("{hub}",ClientEvents.CHARACTER.getTranslatedKeyMessage().getString());}
    private static ItemStack item(String id){var key=ResourceLocation.tryParse(id);if(key==null||!ForgeRegistries.ITEMS.containsKey(key))return ItemStack.EMPTY;return new ItemStack(ForgeRegistries.ITEMS.getValue(key));}
    private void refresh(){
        step=Math.min(step,guide().steps().size()-1);var page=guide().steps().get(step);
        description=font.split(HubTheme.component(bindings(page.body())),315);note=bindings(page.note());notice="";
        scroll=Math.min(scroll,Math.max(0,description.size()-VISIBLE_LINES));
        for(int i=0;i<topics.size();i++)topics.get(i).selected(i==selected);
        for(int i=0;i<chapters.size();i++){var button=chapters.get(i);button.visible=i<guide().steps().size();button.selected(i==step);if(button.visible)button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(HubTheme.component(guide().steps().get(i).title())));}
        previous.active=step>0;next.active=step+1<guide().steps().size();
        open.setMessage(HubTheme.component(switch(guide().target()){case BESTIARY->"ABRIR BESTIÁRIO";case FORGE->"ABRIR FORJA";case STARTER->"EQUIPAMENTO INICIAL";case CATALOG->"ABRIR CATÁLOGO";case ATLAS->"ABRIR MAPA";case LEGACY->"ABRIR LEGADO";}));
        recipeItem=item(guide().recipe());recipe.visible=!guide().recipe().isBlank();recipe.active=!recipeItem.isEmpty();
        String[][] images=switch(guide().scene()){
            case PET->new String[][]{{"minecraft:bone","Lobo · exemplo"},{"pet_vault:pet_necklace","Medalhão"},{"minecraft:book","Coleção"}};
            case MOUNT->new String[][]{{"minecraft:saddle","Cavalo · exemplo"},{"pet_vault:pet_necklace","Medalhão"},{"minecraft:saddle","Montaria"}};
            case SUMMON->new String[][]{{"minecraft:book","Coleção"},{"pet_vault:pet_necklace","Vínculo"},{"minecraft:saddle","No mundo"}};
            case FOOD->new String[][]{{"minecraft:cooked_beef","Carnes"},{"minecraft:cooked_cod","Peixes"},{"minecraft:wheat","Vegetais"}};
            case FORGE->new String[][]{{"minecraft:iron_sword","Equipamento"},{"drakomanico_core:pedra_do_legado","Pedra do Legado"},{"drakomanico_core:runa_da_brasa","Runa"}};
            case STARTER->new String[][]{{"minecraft:name_tag","Nome"},{"minecraft:iron_chestplate","Kit inicial"},{"minecraft:saddle","Porquinho"}};
            case ATLAS->new String[][]{{"minecraft:compass","Explorar"},{"minecraft:filled_map","Marcar"},{"minecraft:crafting_table","Consultar"}};
            case LEGACY->new String[][]{{"minecraft:experience_bottle","Progresso"},{"minecraft:iron_sword","Atributos"},{"minecraft:book","Habilidades"}};
            case HELP->new String[][]{{"pet_vault:pet_necklace","Medalhão"},{"minecraft:book","Estado"},{"minecraft:clock","Espera"}};
        };
        for(int i=0;i<3;i++){pictures[i]=item(images[i][0]);captions[i]=images[i][1];}
        if(guide().scene()==TutorialContent.Scene.MOUNT&&step==3){captions=new String[]{"Porco · exemplo","Sela","Conduzir"};pictures=new ItemStack[]{ItemStack.EMPTY,new ItemStack(Items.SADDLE),new ItemStack(Items.CARROT_ON_A_STICK)};}
    }
    private void openRecipe(){
        var id=ResourceLocation.tryParse(guide().recipe());var entry=ConstructionCatalog.entries().stream().filter(e->e.id().equals(id)).findFirst();
        if(entry.isPresent())minecraft.setScreen(new RecipeBookScreen(this,entry.get()));else notice="Item indisponível neste conjunto de mods.";
    }
    private void openTarget(){switch(guide().target()){
        case BESTIARY->HubNavigation.open(8);case FORGE->HubNavigation.open(9);case STARTER->minecraft.setScreen(new StarterSelectionScreen(this));case CATALOG->HubNavigation.open(7);case ATLAS->HubNavigation.open(6);case LEGACY->HubNavigation.open(1);
    }}
    private void illustration(GuiGraphics g){
        int highlighted=guide().scene()==TutorialContent.Scene.PET?(step==0?0:step<3?1:2):Math.min(2,step*3/guide().steps().size());
        boolean sequence=guide().scene()!=TutorialContent.Scene.FOOD;
        for(int i=0;i<3;i++){
            int cx=x+251+i*127;boolean active=sequence&&i==highlighted;
            WorkshopTheme.surface(g,cx-47,y+127,94,72);if(active){g.fill(cx-44,y+130,cx+44,y+196,0x352c1941);g.hLine(cx-40,cx+40,y+198,DrakoTheme.GOLD);}
            LivingEntity model=i==0?(guide().scene()==TutorialContent.Scene.PET?wolf:guide().scene()==TutorialContent.Scene.MOUNT?(step==3?pig:horse):null):null;
            if(model!=null)InventoryScreen.renderEntityInInventoryFollowsMouse(g,cx,y+180,guide().scene()==TutorialContent.Scene.PET?42:step==3?30:22,18,0,model);
            else if(!pictures[i].isEmpty()){g.pose().pushPose();g.pose().translate(cx-16,y+139,0);g.pose().scale(2,2,1);g.renderItem(pictures[i],0,0);g.pose().popPose();}
            else RuneIcons.draw(g,RuneIcons.RELIC,cx-12,y+143,24,DrakoTheme.MUTED);
            g.drawCenteredString(font,HubTheme.component(HubTheme.fit(captions[i],90)),cx,y+185,DrakoTheme.TEXT);
            if(i<2&&sequence){HubTheme.line(g,cx+50,y+158,cx+76,y+158,0xff765c43);for(int row=0;row<3;row++)g.vLine(cx+74-row,y+156-row,y+160+row,DrakoTheme.GOLD);
                if(ClientConfig.ANIMATE_UI.get()){int at=(int)(net.minecraft.Util.getMillis()/80%25);HubTheme.diamond(g,cx+50+at,y+158,1,DrakoTheme.GOLD);}}
        }
    }
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){
        HubTheme.panel(g,x+14,y+78,155,279,"CÓDICE");HubTheme.panel(g,x+179,y+78,427,279,guide().title());
        HubTheme.text(g,"PASSO "+(step+1)+" / "+guide().steps().size(),x+195,y+108,DrakoTheme.GOLD);
        illustration(g);HubTheme.title(g,HubTheme.fit(guide().steps().get(step).title(),389),x+195,y+208,DrakoTheme.GOLD);
        g.pose().pushPose();g.pose().translate(x+195,y+226,0);g.pose().scale(1.2f,1.2f,1);
        for(int i=scroll;i<Math.min(description.size(),scroll+VISIBLE_LINES);i++)g.drawString(font,description.get(i),0,(i-scroll)*13,DrakoTheme.TEXT,false);
        g.pose().popPose();
        if(description.size()>VISIBLE_LINES)HubTheme.text(g,(scroll+1)+"–"+Math.min(description.size(),scroll+VISIBLE_LINES)+" / "+description.size()+" · role para ler",x+195,y+293,DrakoTheme.MUTED);
        String info=notice.isBlank()?note:notice;g.fill(x+192,y+302,x+595,y+328,0xff241b22);g.fill(x+192,y+302,x+194,y+328,notice.isBlank()?0xffae8753:0xffbf6675);int line=0;for(var text:font.split(HubTheme.component(info),389)){if(line==2)break;g.drawString(font,text,x+199,y+306+line++*10,DrakoTheme.GOLD,false);}
        HubTheme.hint(g,"Clique no passo · PgUp/PgDn: navegar · Role: ler · Esc: voltar",x+20,y+358,578);
    }
    @Override public boolean mouseScrolled(double mx,double my,double delta){
        if(navigation.expanded())return true;
        double vx=mx/layout.scale(),vy=my/layout.scale();if(vx>=x+190&&vx<x+600&&vy>=y+220&&vy<y+303){scroll=Math.max(0,Math.min(Math.max(0,description.size()-VISIBLE_LINES),scroll+(delta<0?1:-1)));return true;}return super.mouseScrolled(mx,my,delta);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){if(navigation.dismiss(key))return true;if(key==266||key==267){changeStep(key==267?1:-1);return true;}return super.keyPressed(key,scan,mods);}
    @Override public void onClose(){if(returnScreen!=null)minecraft.setScreen(returnScreen);else if(returnTab>=0)HubNavigation.open(returnTab);else super.onClose();}
}
