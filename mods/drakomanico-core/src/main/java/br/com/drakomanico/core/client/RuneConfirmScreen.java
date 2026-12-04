package br.com.drakomanico.core.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class RuneConfirmScreen extends Screen {
    private final Screen parent;private final String message;private final Runnable confirmed;private UiLayout layout;
    public RuneConfirmScreen(Screen parent,String title,String message,Runnable confirmed){super(HubTheme.heading(title));this.parent=parent;this.message=message;this.confirmed=confirmed;}
    @Override protected void init(){layout=UiLayout.fit(width,height);int x=layout.left(),y=layout.top();addRenderableWidget(new HubTheme.RuneButton(x+123,y+250,170,24,"VOLTAR",b->onClose()));addRenderableWidget(new HubTheme.RuneButton(x+327,y+250,170,24,"CONFIRMAR",b->{minecraft.setScreen(parent);confirmed.run();}));}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.pose().pushPose();g.pose().scale(layout.scale(),layout.scale(),1);int x=layout.left(),y=layout.top();HubTheme.panel(g,x+100,y+100,420,190,title.getString());RuneIcons.node(g,RuneIcons.LEGACY,x+310,y+143,38,DrakoTheme.RED,true);int lineY=y+176;for(var line:font.split(HubTheme.component(message),365)){g.drawString(font,line,x+126,lineY,DrakoTheme.TEXT,false);lineY+=12;if(lineY>y+230)break;}super.render(g,(int)(mx/layout.scale()),(int)(my/layout.scale()),partial);g.pose().popPose();}
    @Override public boolean mouseClicked(double x,double y,int b){return super.mouseClicked(x/layout.scale(),y/layout.scale(),b);}
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/layout.scale(),y/layout.scale(),b);}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
