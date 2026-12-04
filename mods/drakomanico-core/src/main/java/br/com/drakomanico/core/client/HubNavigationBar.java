package br.com.drakomanico.core.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.network.chat.Component;

/** A local popup widget: opening a group never closes or replaces a container screen. */
public final class HubNavigationBar extends AbstractWidget {
    private final HubTheme.RuneButton[] groups=new HubTheme.RuneButton[HubSections.count()];
    private final HubTheme.RuneButton[][] entries=new HubTheme.RuneButton[HubSections.count()][];
    private int expanded=-1,focusGroup,focusEntry;private final int selected;
    private static final int STEP=97,BUTTON_WIDTH=94,ROW=25;
    public HubNavigationBar(int x,int y,int selected){
        super(x,y,582,22,Component.literal("Navegação do Hub"));this.selected=selected;focusGroup=HubSections.groupOf(selected);
        for(int group=0;group<groups.length;group++){
            final int target=group;String label=HubSections.TITLES[group];
            groups[group]=new HubTheme.RuneButton(x+group*STEP,y,BUTTON_WIDTH,22,label,b->{
                if(HubSections.size(target)==1){expanded=-1;HubNavigation.open(HubSections.destination(target,0));}
                else {expanded=expanded==target?-1:target;focusGroup=target;focusEntry=0;}
            }).selected(group==HubSections.groupOf(selected));
            entries[group]=new HubTheme.RuneButton[HubSections.size(group)];
            for(int n=0;n<entries[group].length;n++){
                final int destination=HubSections.destination(group,n);
                entries[group][n]=new HubTheme.RuneButton(x+group*STEP,y+28+n*ROW,BUTTON_WIDTH,23,HubNavigation.TABS[destination],b->{expanded=-1;HubNavigation.open(destination);}).selected(destination==selected);
            }
        }
    }
    public boolean expanded(){return expanded>=0;}
    public boolean dismiss(int key){if(key==256&&expanded()){expanded=-1;return true;}return false;}
    /** Dismiss and consume outside clicks so a closing menu cannot move an underlying item. */
    public boolean interceptClick(double x,double y,int button){
        if(!expanded())return false;
        if(isMouseOver(x,y))return mouseClicked(x,y,button);
        expanded=-1;return true;
    }
    @Override public boolean isMouseOver(double x,double y){return super.isMouseOver(x,y)||(expanded()&&x>=groups[expanded].getX()-3&&x<groups[expanded].getX()+BUTTON_WIDTH+3&&y>=getY()+25&&y<getY()+28+entries[expanded].length*ROW);}
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button!=0)return expanded();
        for(var group:groups)if(group.mouseClicked(x,y,button))return true;
        if(expanded()){for(var entry:entries[expanded])if(entry.mouseClicked(x,y,button))return true;return true;}
        return false;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(dismiss(key))return true;
        if(key==263||key==262){expanded=-1;focusGroup=Math.floorMod(focusGroup+(key==262?1:-1),groups.length);return true;}
        if(key==264||key==265){if(!expanded()){expanded=focusGroup;focusEntry=key==264?0:entries[expanded].length-1;}else focusEntry=Math.floorMod(focusEntry+(key==264?1:-1),entries[expanded].length);return true;}
        if(key==257||key==335||key==32){if(expanded())entries[expanded][focusEntry].onPress();else groups[focusGroup].onPress();return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
        for(int i=0;i<groups.length;i++){
            groups[i].setFocused(isFocused()&&i==focusGroup&&!expanded());groups[i].render(g,mx,my,partial);
            if(HubSections.size(i)>1){int cx=groups[i].getX()+BUTTON_WIDTH-9,cy=getY()+10;for(int row=0;row<3;row++)g.hLine(cx-2+row,cx+2-row,cy+(expanded==i?-row:row),DrakoTheme.GOLD);}
        }
        // Render above all content, including native items. The open popup owns pointer input.
        if(expanded()){
            g.pose().pushPose();g.pose().translate(0,0,450);int px=groups[expanded].getX()-4,py=getY()+25;
            g.fill(px+2,py+3,px+BUTTON_WIDTH+12,py+entries[expanded].length*ROW+10,0xaa000000);
            g.fill(px,py,px+BUTTON_WIDTH+8,py+entries[expanded].length*ROW+6,0xff100d14);HubTheme.metal(g,px,py,BUTTON_WIDTH+8,entries[expanded].length*ROW+6,5);
            for(int i=0;i<entries[expanded].length;i++){entries[expanded][i].setFocused(isFocused()&&i==focusEntry);entries[expanded][i].render(g,mx,my,partial);}
            g.pose().popPose();
        }
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput output){
        String current=HubNavigation.TABS[selected];String focused=expanded()?HubNavigation.TABS[HubSections.destination(expanded,focusEntry)]:HubSections.TITLES[focusGroup];
        output.add(NarratedElementType.TITLE,Component.literal("Hub · "+current+" · "+focused));
        output.add(NarratedElementType.USAGE,Component.literal("Setas escolhem grupos e destinos. Enter abre. Escape recolhe o menu."));
    }
}
