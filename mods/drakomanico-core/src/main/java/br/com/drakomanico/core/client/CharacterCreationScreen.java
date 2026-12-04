package br.com.drakomanico.core.client;
import br.com.drakomanico.core.RpgNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
/** Name-only identity; actual skin/equipment and server-owned character are preserved. */
public final class CharacterCreationScreen extends Screen {
    private final Screen parent;private final boolean journey;private UiLayout layout;private EditBox name;
    private HubTheme.RuneButton save,kit;private String notice="",draft;private int pending=-1,timeout;private boolean accepted;private net.minecraft.client.player.RemotePlayer preview;
    public CharacterCreationScreen(Screen parent){this(parent,false);}
    boolean isPreview(net.minecraft.world.entity.Entity entity){return entity==preview;}
    public CharacterCreationScreen(Screen parent,boolean journey){super(HubTheme.heading("A ORIGEM DA LENDA"));this.parent=parent;this.journey=journey;}
    private boolean valid(){String v=name.getValue().strip();return !v.isEmpty()&&v.codePointCount(0,v.length())<=24;}
    private void refresh(){if(name!=null)name.setEditable(pending<0);if(save!=null)save.active=pending<0&&valid()&&(!journey||IntroClient.active());if(kit!=null)kit.active=pending<0&&ClientState.profile!=null&&(accepted||name.getValue().equals(ClientState.profile.name()));}
    @Override protected void init(){
        if(name!=null)draft=name.getValue();layout=UiLayout.fit(width,height);int x=layout.left(),y=layout.top();
        if(minecraft.player!=null&&minecraft.level!=null){preview=new net.minecraft.client.player.RemotePlayer(minecraft.level,minecraft.player.getGameProfile()){@Override public boolean isSpectator(){return false;}};for(int i=0;i<minecraft.player.getInventory().getContainerSize();i++)preview.getInventory().setItem(i,minecraft.player.getInventory().getItem(i).copy());}
        name=addRenderableWidget(new EditBox(font,x+244,y+150,330,23,HubTheme.component("Nome do personagem")));name.setMaxLength(48);name.setHint(HubTheme.component("Como sua lenda será lembrada?"));
        name.setValue(draft!=null?draft:ClientState.profile==null?"":ClientState.profile.name());name.setResponder(v->{accepted=false;notice="";refresh();});
        save=addRenderableWidget(new HubTheme.RuneButton(x+244,y+294,330,24,journey?"SALVAR E CONTINUAR":"SALVAR NOME",b->submit()));
        addRenderableWidget(new HubTheme.RuneButton(x+26,y+344,150,23,IntroClient.active()&&parent==null?"PAUSAR / SAIR":journey?"MAIS TARDE":"VOLTAR",b->onClose()));
        kit=addRenderableWidget(new HubTheme.RuneButton(x+368,y+344,226,23,"VER EQUIPAMENTO INICIAL",b->minecraft.setScreen(parent instanceof StarterSelectionScreen?parent:new StarterSelectionScreen(parent))));kit.visible=!journey;refresh();setInitialFocus(name);if(journey&&!IntroClient.active())IntroClient.begin();
    }
    private void submit(){if(pending>=0||!valid())return;pending=++ClientState.nameSequence;timeout=200;notice="Salvando seu nome…";refresh();RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.NameRequest(pending,name.getValue()));}
    public void acknowledge(RpgNetwork.NameResult result){
        if(result.request()!=pending)return;pending=-1;accepted=result.accepted();notice=result.message();
        if(accepted){name.setValue(result.name());notice=result.message();accepted=true;if(journey){minecraft.setScreen(new StarterSelectionScreen(parent));return;}}refresh();
    }
    @Override public void tick(){name.tick();refresh();if(pending>=0&&--timeout<=0){pending=-1;notice="Sem confirmação. Confira a conexão e tente novamente.";refresh();}}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        OnboardingTheme.backdrop(g,width,height);g.pose().pushPose();g.pose().scale(layout.scale(),layout.scale(),1);int x=layout.left(),y=layout.top();
        OnboardingTheme.header(g,layout,0);HubTheme.panel(g,x+26,y+86,188,248,"SEU PERSONAGEM");HubTheme.panel(g,x+224,y+86,370,248,title.getString());
        RuneIcons.sky(g,x+54,y+135,132);
        if(minecraft.player!=null)InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+120,y+281,62,(x+120-mx/layout.scale())*.12f,(y+205-my/layout.scale())*.12f,preview==null?minecraft.player:preview);
        OnboardingTheme.paragraph(g,"Sua skin e seus equipamentos atuais.",x+43,y+300,154,2,WorkshopTheme.MUTED);
        HubTheme.text(g,"NOME DO PERSONAGEM",x+244,y+125,DrakoTheme.GOLD);
        String v=name.getValue().strip(),count=v.codePointCount(0,v.length())+" / 24 caracteres";HubTheme.text(g,count,x+244,y+181,valid()?WorkshopTheme.MUTED:DrakoTheme.RED);
        OnboardingTheme.paragraph(g,"Toda lenda começa com um nome. Ele será usado no seu perfil e no HUD deste mundo.",x+244,y+206,326,3,DrakoTheme.TEXT);
        OnboardingTheme.paragraph(g,"Um personagem por jogador neste mundo. Renomear preserva seu nível, equipamento e companheiros.",x+244,y+252,326,3,WorkshopTheme.MUTED);
        HubTheme.text(g,HubTheme.fit(notice,562),x+29,y+373,accepted?DrakoTheme.GOLD:DrakoTheme.TEXT);
        super.render(g,(int)(mx/layout.scale()),(int)(my/layout.scale()),partial);g.pose().popPose();
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(key==257||key==335){submit();return true;}return super.keyPressed(key,scan,modifiers);}
    @Override public boolean mouseClicked(double x,double y,int b){return super.mouseClicked(x/layout.scale(),y/layout.scale(),b);}
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/layout.scale(),y/layout.scale(),b);}
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){return super.mouseDragged(x/layout.scale(),y/layout.scale(),b,dx/layout.scale(),dy/layout.scale());}
    @Override public void onClose(){if(IntroClient.active()&&parent==null)IntroClient.pause();else minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
