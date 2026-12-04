package br.com.drakomanico.core.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
/** Optional arrival guide. No rewards, entity spawning, key changes or persistent progress. */
public final class AdventureStartScreen extends Screen {
    private final Screen parent;private UiLayout layout;private LivingEntity pig;
    public AdventureStartScreen(Screen parent){super(HubTheme.heading("SUA LENDA COMEÇA AGORA"));this.parent=parent;}
    @Override protected void init(){layout=UiLayout.fit(width,height);int x=layout.left(),y=layout.top();if(pig==null&&minecraft.level!=null)pig=EntityType.PIG.create(minecraft.level);
        addRenderableWidget(new HubTheme.RuneButton(x+40,y+303,156,20,"GUIA DE MONTARIAS",b->minecraft.setScreen(new TutorialsScreen("register_mount",this))));
        addRenderableWidget(new HubTheme.RuneButton(x+236,y+296,158,23,"VER CONTROLES",b->minecraft.setScreen(new ControlsHubScreen(this))));
        addRenderableWidget(new HubTheme.RuneButton(x+404,y+296,170,23,"ABRIR TUTORIAIS",b->minecraft.setScreen(new TutorialsScreen("starter",this))));
        addRenderableWidget(new HubTheme.RuneButton(x+26,y+348,150,24,"REVISAR KIT",b->minecraft.setScreen(new StarterSelectionScreen(parent))));
        addRenderableWidget(new HubTheme.RuneButton(x+364,y+348,230,24,"COMEÇAR A EXPLORAR",b->IntroClient.finish()));
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){OnboardingTheme.backdrop(g,width,height);g.pose().pushPose();g.pose().scale(layout.scale(),layout.scale(),1);int x=layout.left(),y=layout.top();OnboardingTheme.header(g,layout,2);
        HubTheme.panel(g,x+26,y+86,188,247,"PRIMEIRA MONTARIA");HubTheme.panel(g,x+224,y+86,370,247,"SUA JORNADA");
        if(pig!=null)InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+120,y+186,45,22,-8,pig);
        Item[] gear={Items.PIG_SPAWN_EGG,Items.SADDLE,Items.CARROT_ON_A_STICK};for(int i=0;i<3;i++){int px=x+54+i*44;HubTheme.slot(g,px,y+202,false);g.renderItem(new ItemStack(gear[i]),px,y+202);HubTheme.text(g,Integer.toString(i+1),px+4,y+224,DrakoTheme.GOLD);}
        OnboardingTheme.paragraph(g,"Use o ovo, equipe a sela e segure a vara com cenoura para conduzir.",x+42,y+237,156,3,DrakoTheme.TEXT);
        OnboardingTheme.paragraph(g,"Porquinho vanilla. Sem registro automático no Bestiário.",x+42,y+275,156,2,WorkshopTheme.MUTED);
        HubTheme.text(g,"1. COMBATE",x+242,y+114,DrakoTheme.GOLD);
        OnboardingTheme.paragraph(g,"Modo Epic Fight: "+OnboardingTheme.binding("key.epicfight.switch_mode")+". Confira seus comandos em Controles antes de enfrentar inimigos.",x+242,y+132,332,3,DrakoTheme.TEXT);
        WorkshopTheme.divider(g,x+242,y+174,332);HubTheme.text(g,"2. EXPLORAÇÃO",x+242,y+186,DrakoTheme.GOLD);
        OnboardingTheme.paragraph(g,"Abra o Atlas com "+ClientEvents.ATLAS.getTranslatedKeyMessage().getString()+" para consultar o terreno explorado e criar seus marcos.",x+242,y+203,332,3,DrakoTheme.TEXT);
        WorkshopTheme.divider(g,x+242,y+244,332);HubTheme.text(g,"3. SEU RPG",x+242,y+255,DrakoTheme.GOLD);
        OnboardingTheme.paragraph(g,"Hub: "+ClientEvents.CHARACTER.getTranslatedKeyMessage().getString()+". Consulte atributos, Legado, Forja e Bestiário para evoluir.",x+242,y+272,332,2,WorkshopTheme.MUTED);
        HubTheme.text(g,HubTheme.fit(IntroClient.message,562),x+29,y+376,DrakoTheme.GOLD);super.render(g,(int)(mx/layout.scale()),(int)(my/layout.scale()),partial);g.pose().popPose();
    }
    @Override public boolean mouseClicked(double x,double y,int b){return super.mouseClicked(x/layout.scale(),y/layout.scale(),b);}
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/layout.scale(),y/layout.scale(),b);}
    @Override public void onClose(){if(IntroClient.active()&&parent==null)IntroClient.pause();else minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return !IntroClient.active();}
}
