package br.com.drakomanico.core.client;

import br.com.drakomanico.core.RpgNetwork;
import br.com.drakomanico.core.profile.CharacterProfile;
import br.com.drakomanico.core.rpg.Specialization;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class CharacterScreen extends Screen {
    private int left,top,w,h,rowStep;
    private final Button[] statButtons=new Button[4],pathButtons=new Button[3];
    private static final String[] NAMES={"Vitalidade","Força","Destreza","Espírito"};
    private static final String[] DETAILS={"+2 de vida máxima por ponto","+0,25 de ataque base por ponto","+1% de velocidade de ataque e +0,2% de movimento","+5 de mana máxima por ponto com Iron's Spells"};
    public CharacterScreen(){super(Component.literal("Seu legado"));}
    private static final class RuneButton extends Button {
        RuneButton(int x,int y,int width,int height,String text,OnPress press){super(x,y,width,height,Component.literal(text),press,DEFAULT_NARRATION);}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
            int color=active?(isHoveredOrFocused()?0xffdb425a:0xff823141):0xff3d303a;
            g.fill(getX(),getY(),getX()+width,getY()+height,color);g.fill(getX()+1,getY()+1,getX()+width-1,getY()+height-1,active?0xff25101b:0xff161019);
            g.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font,getMessage(),getX()+width/2,getY()+(height-8)/2,active?DrakoTheme.GOLD:0xff665d69);
        }
    }
    @Override protected void init(){
        w=Math.min(360,width-12);h=Math.min(214,height-12);left=(width-w)/2;top=(height-h)/2;rowStep=Math.min(26,Math.max(19,(h-100)/4));
        for(int i=0;i<4;i++){final int stat=i;statButtons[i]=addRenderableWidget(new RuneButton(left+w-33,top+47+i*rowStep,22,20,"+",b->RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Action(0,stat))));}
        for(int i=0;i<3;i++){final int path=i+1;pathButtons[i]=addRenderableWidget(new RuneButton(left+10+i*((w-20)/3),top+h-39,(w-26)/3,22,Specialization.values()[path].title,b->RpgNetwork.CHANNEL.sendToServer(new RpgNetwork.Action(1,path))));}
        addRenderableWidget(new RuneButton(left+w-25,top+7,18,18,"X",b->onClose()));
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);var p=ClientState.profile;
        if(p==null || minecraft.player==null){super.render(g,mx,my,partial);return;}
        DrakoTheme.panel(g,left,top,w,h);DrakoTheme.frame(g,left,top,w,h);
        DrakoTheme.text(g,"SEU LEGADO",left+60,top+16,DrakoTheme.GOLD);
        DrakoTheme.text(g,p.name()+"  |  Nível "+p.level(),left+60,top+25,DrakoTheme.TEXT);
        DrakoTheme.text(g,"ATRIBUTOS  ·  "+p.points()+" pontos",left+126,top+37,DrakoTheme.GOLD);
        g.fill(left+10,top+46,left+114,top+107,0xff130d17);
        PlayerFaceRenderer.draw(g,minecraft.player.getSkinTextureLocation(),left+40,top+50,40);
        DrakoTheme.text(g,Specialization.values()[Math.max(0,Math.min(3,p.specialization()))].title,left+15,top+95,DrakoTheme.GOLD);
        DrakoTheme.text(g,"Ataque base "+String.format(java.util.Locale.ROOT,"%.2f",minecraft.player.getAttributeValue(Attributes.ATTACK_DAMAGE)),left+10,top+113,DrakoTheme.TEXT);
        if(h>200){
            var hand=minecraft.player.getMainHandItem();
            String rarity=switch(hand.getRarity()){case COMMON->"Comum";case UNCOMMON->"Incomum";case RARE->"Raro";case EPIC->"Épico";};
            DrakoTheme.text(g,hand.isEmpty()?"Mãos livres":font.plainSubstrByWidth(hand.getHoverName().getString(),105),left+10,top+127,DrakoTheme.MUTED);
            if(!hand.isEmpty())DrakoTheme.text(g,"Raridade: "+br.com.drakomanico.core.gear.GearData.safe(hand).map(d->br.com.drakomanico.core.gear.GearData.TIERS[d.tier()]).orElse(rarity),left+10,top+139,DrakoTheme.GOLD);
        }
        int[] stats={p.vitality(),p.strength(),p.dexterity(),p.spirit()};
        for(int i=0;i<4;i++){
            int y=top+47+i*rowStep;
            g.fill(left+124,y,left+w-39,y+20,0xff1d111c);
            DrakoTheme.text(g,NAMES[i],left+130,y+6,DrakoTheme.TEXT);
            DrakoTheme.text(g,Integer.toString(stats[i]),left+w-60,y+6,DrakoTheme.GOLD);
            statButtons[i].active=p.points()>0 && stats[i]<CharacterProfile.STAT_CAP;
        }
        for(int i=0;i<3;i++){pathButtons[i].active=p.specialization()==0;pathButtons[i].setMessage(Component.literal(Specialization.values()[i+1].title+(p.specialization()==i+1?" *":"")));}
        String detail=p.specialization()==0?"Escolha um caminho; redefinição exige administrador.":"Caminho definido. Redefinição exige administrador.";
        for(int i=0;i<4;i++)if(mx>=left+124 && mx<=left+w-8 && my>=top+47+i*rowStep && my<top+67+i*rowStep)detail=DETAILS[i];
        for(int i=0;i<3;i++)if(pathButtons[i].isMouseOver(mx,my))detail=Specialization.values()[i+1].description;
        DrakoTheme.text(g,font.plainSubstrByWidth(detail,w-20),left+10,top+h-53,DrakoTheme.MUTED);
        if(h>200){float progress=p.next()<=p.floor()?1:(float)(p.xp()-p.floor())/(p.next()-p.floor());DrakoTheme.bar(g,left+10,top+153,104,3,progress,1,0xffcc9957);}
        super.render(g,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_F6){onClose();return true;}return super.keyPressed(key,scan,modifiers);}
}

