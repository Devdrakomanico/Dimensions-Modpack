package br.com.drakomanico.core.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public abstract class AtlasPageScreen extends Screen {
    protected UiLayout layout;protected int x,y;protected HubNavigationBar navigation;private final int tab;
    protected AtlasPageScreen(String title,int tab){super(Component.literal(title));this.tab=tab;}
    @Override protected void init(){layout=UiLayout.fit(width,height);x=layout.left();y=layout.top();navigation=addRenderableWidget(new HubNavigationBar(x+22,y+46,tab));addRenderableWidget(new HubTheme.RuneButton(x+591,y+14,16,16,"X",b->onClose()));}
    protected abstract void drawPage(GuiGraphics g,int mx,int my,float partial);
    @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.pose().pushPose();g.pose().scale(layout.scale(),layout.scale(),1);int vx=(int)(mx/layout.scale()),vy=(int)(my/layout.scale());HubTheme.background(g,x,y);drawPage(g,vx,vy,partial);super.render(g,vx,vy,partial);g.pose().popPose();}
    @Override public boolean mouseClicked(double mx,double my,int b){double vx=mx/layout.scale(),vy=my/layout.scale();return navigation.interceptClick(vx,vy,b)||super.mouseClicked(vx,vy,b);}
    @Override public boolean mouseReleased(double mx,double my,int b){return super.mouseReleased(mx/layout.scale(),my/layout.scale(),b);}
    @Override public boolean mouseDragged(double mx,double my,int b,double dx,double dy){return super.mouseDragged(mx/layout.scale(),my/layout.scale(),b,dx/layout.scale(),dy/layout.scale());}
    @Override public boolean keyPressed(int key,int scan,int mods){return navigation.dismiss(key)||super.keyPressed(key,scan,mods);}
    @Override public boolean isPauseScreen(){return false;}
}


