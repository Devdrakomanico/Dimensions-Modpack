package br.com.drakomanico.core.client;
import br.com.drakomanico.core.RpgNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
public final class AttributeInfoScreen extends Screen {
    private final Screen parent;private final int stat;private UiLayout layout;private HubTheme.RuneButton evolve;
    private static final String[] NAMES={"Vitalidade","Força","Destreza","Espírito"};
    private static final String[] INFO={"Aumenta sua vida máxima. Não cura automaticamente a vida perdida.","Aumenta o ataque base. O dano final depende da arma, defesa e regras do combate.","Aumenta os atributos de velocidade de ataque e movimento. Não acelera automaticamente todos os combos do Epic Fight.","Aumenta a mana máxima do Iron's Spells. Não aumenta o dano nem a regeneração das magias."};
    public AttributeInfoScreen(Screen parent,int stat){super(HubTheme.heading(NAMES[stat]));this.parent=parent;this.stat=stat;}
    @Override protected void init(){layout=UiLayout.fit(width,height);int x=layout.left(),y=layout.top();addRenderableWidget(new HubTheme.RuneButton(x+140,y+292,160,23,"VOLTAR",b->onClose()));evolve=addRenderableWidget(new HubTheme.RuneButton(x+320,y+292,160,23,"EVOLUIR · 1 PONTO",b->{if(allowed()){RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Action(0,stat));onClose();}}));evolve.active=allowed();}
    private int value(){var p=ClientState.profile;return p==null?0:new int[]{p.vitality(),p.strength(),p.dexterity(),p.spirit()}[stat];}
    private boolean allowed(){return ClientState.profile!=null&&ClientState.profile.points()>0&&value()<100;}
    @Override public void tick(){evolve.active=allowed();}
    private int text(GuiGraphics g,String s,int row,int color){for(var line:font.split(HubTheme.component(s),330)){g.drawString(font,line,layout.left()+145,row,color,false);row+=12;}return row;}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.pose().pushPose();g.pose().scale(layout.scale(),layout.scale(),1);int x=layout.left(),y=layout.top();HubTheme.panel(g,x+110,y+60,400,272,title.getString());RuneIcons.node(g,new int[]{RuneIcons.LIFE,RuneIcons.STRENGTH,RuneIcons.DEX,RuneIcons.SPIRIT}[stat],x+310,y+113,34,DrakoTheme.GOLD,true);int row=text(g,INFO[stat],y+139,DrakoTheme.TEXT);row=text(g,"Atual: "+LegacyHubScreen.bonus(stat,value()),row+8,DrakoTheme.GOLD);row=text(g,value()>=100?"Limite alcançado.":"Próximo ponto: "+LegacyHubScreen.bonus(stat,value()+1),row+5,DrakoTheme.TEXT);text(g,allowed()?"Custo: 1 ponto do Legado.":"Sem pontos disponíveis ou atributo no limite.",row+6,DrakoTheme.MUTED);super.render(g,(int)(mx/layout.scale()),(int)(my/layout.scale()),partial);g.pose().popPose();}
    @Override public boolean mouseClicked(double x,double y,int b){return super.mouseClicked(x/layout.scale(),y/layout.scale(),b);}
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/layout.scale(),y/layout.scale(),b);}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
