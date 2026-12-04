package br.com.drakomanico.core.client;

import br.com.drakomanico.core.ClientConfig;
import br.com.drakomanico.core.rpg.Specialization;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.world.entity.LivingEntity;

public final class DrakoHud {
    private static String hp="",mp="",xp="",energy="",name="",pathName="",level="",mode="";
    private static int ticks;
    private static float shownHp,shownMana,shownVigor;private static java.util.UUID lastPlayer;
    private DrakoHud(){}
    public static void tick(){
        var mc=Minecraft.getInstance();var player=mc.player;var p=ClientState.profile;if(player==null||p==null)return;
        if(!AresHudBridge.active()){
        hp=Math.round(player.getHealth())+" / "+Math.round(player.getMaxHealth());
        if(player.getAbsorptionAmount()>0)hp+=" +"+Math.round(player.getAbsorptionAmount());
        mp=Math.round(MagicBridge.mana())+" / "+Math.round(MagicBridge.maxMana());
        energy=Math.round(CombatHudBridge.value)+" / "+Math.round(CombatHudBridge.max);
        if(!player.getUUID().equals(lastPlayer)){lastPlayer=player.getUUID();shownHp=player.getHealth();shownMana=MagicBridge.mana();shownVigor=CombatHudBridge.value;}
        shownHp+=(player.getHealth()-shownHp)*.4f;shownMana+=(MagicBridge.mana()-shownMana)*.4f;shownVigor+=(CombatHudBridge.value-shownVigor)*.4f;
        }
        xp=p.next()<=p.floor()?"NÍVEL MÁXIMO":"XP "+(p.xp()-p.floor())+" / "+(p.next()-p.floor());
        xp+=p.points()>0?"  ·  +"+p.points()+" pontos":"";
        if(ticks++%20==0){name=mc.font.plainSubstrByWidth(p.name(),104);pathName=Specialization.values()[Math.max(0,Math.min(3,p.specialization()))].title;level="Nv. "+p.level();mode=(CombatHudBridge.fighting?"COMBATE":"EXPLORAÇÃO")+" · Hub ["+ClientEvents.CHARACTER.getTranslatedKeyMessage().getString()+"]";}
    }
    public static boolean visible(){var mc=Minecraft.getInstance();return ClientConfig.HUD.get() && ClientState.profile!=null && mc.player!=null && !mc.player.isSpectator() && !mc.options.hideGui;}
    public static void render(GuiGraphics g,int width,int height){
        if(!visible())return;var mc=Minecraft.getInstance();var player=mc.player;var p=ClientState.profile;
        // Identity is independent of the combat ribbon; text stays at native GUI scale.
        int identityWidth=132,identityHeight=29;
        int x=Math.min(ClientConfig.X.get(),Math.max(0,width-identityWidth-4));
        int y=Math.min(ClientConfig.Y.get(),Math.max(0,height-identityHeight-4));
        DrakoTheme.compactFrame(g,x,y,identityWidth,identityHeight);
        HubTheme.metal(g,x-1,y-1,identityWidth+2,identityHeight+2,6);
        g.fill(x+5,y+5,x+27,y+27,0xff71303d);
        PlayerFaceRenderer.draw(g,player.getSkinTextureLocation(),x+6,y+5,18);
        HubTheme.text(g,HubTheme.fit(name,identityWidth-35),x+30,y+5,DrakoTheme.TEXT);
        int levelX=x+identityWidth-7-mc.font.width(HubTheme.component(level));
        HubTheme.text(g,HubTheme.fit(pathName,levelX-x-35),x+30,y+17,DrakoTheme.MUTED);
        HubTheme.text(g,level,levelX,y+17,DrakoTheme.GOLD);

        if(AresHudBridge.active()){
            // This is server-authoritative Legacy progression, not vanilla enchantment XP.
            float legacyProgress=p.next()<=p.floor()?1:(float)(p.xp()-p.floor())/(p.next()-p.floor());
            int legacyY=Math.min(y+33,Math.max(0,height-18));
            g.fill(x,legacyY,x+identityWidth,legacyY+15,0xe0100b12);
            HubTheme.resource(g,x+3,legacyY+11,identityWidth-6,2,legacyProgress,1,0xffa57b45);
            HubTheme.text(g,HubTheme.fit("Legado · "+xp,identityWidth-8),x+4,legacyY+1,DrakoTheme.GOLD);
            if(System.currentTimeMillis()<ClientState.levelFlashUntil)g.drawCenteredString(mc.font,"NÍVEL "+p.level()+"  •  Seu poder desperta",width/2,height/3,DrakoTheme.GOLD);
            return;
        }

        // Leave the hotbar, enchantment XP, food/armor and breathing rows unobstructed.
        int ribbonWidth=Math.min(ClientConfig.RIBBON_WIDTH.get(),width-24),rx=(width-ribbonWidth)/2;
        int bottomOffset=Math.min(ClientConfig.RIBBON_BOTTOM.get(),Math.max(55,height-45));
        if(player.getAirSupply()<player.getMaxAirSupply() || player.isEyeInFluid(net.minecraft.tags.FluidTags.WATER))bottomOffset+=10;
        if(player.getVehicle() instanceof LivingEntity mount)bottomOffset=Math.max(bottomOffset,63+10*Math.min(3,(int)Math.ceil(mount.getMaxHealth()/20)));
        int ry=Math.max(8,height-bottomOffset),gap=6,half=(ribbonWidth-gap)/2;
        float mana=MagicBridge.mana(),max=MagicBridge.maxMana();
        boolean hasMana=mana>=0 && max>0;
        RuneIcons.draw(g,RuneIcons.LIFE,rx-2,ry-1,10,DrakoTheme.RED);
        HubTheme.resource(g,rx+11,ry,hasMana?half-11:ribbonWidth-11,7,shownHp,player.getMaxHealth(),0xffb71e3c);
        g.drawCenteredString(mc.font,HubTheme.component(hp),rx+11+(hasMana?half-11:ribbonWidth-11)/2,ry-1,DrakoTheme.TEXT);
        if(hasMana){
            RuneIcons.draw(g,RuneIcons.MANA,rx+half+gap,ry-1,10,0xff75bbdf);HubTheme.resource(g,rx+half+gap+12,ry,half-12,7,shownMana,max,0xff247fa5);
            g.drawCenteredString(mc.font,HubTheme.component(mp),rx+half+gap+12+(half-12)/2,ry-1,0xffd6eff4);
        }
        float progress=p.next()<=p.floor()?1:(float)(p.xp()-p.floor())/(p.next()-p.floor());
        boolean showVigor=ClientConfig.REPLACE_STAMINA.get()&&CombatHudBridge.available()&&(CombatHudBridge.fighting||CombatHudBridge.value<CombatHudBridge.max-.01f);
        if(showVigor){RuneIcons.draw(g,RuneIcons.VIGOR,rx,ry+10,9,0xffaec77c);HubTheme.resource(g,rx+11,ry+11,ribbonWidth-11,5,shownVigor,CombatHudBridge.max,0xff78975a);g.drawCenteredString(mc.font,HubTheme.component(energy),width/2,ry+9,0xffe7edc9);}
        int ey=ry+(showVigor?22:12);RuneIcons.draw(g,RuneIcons.XP,rx,ey-1,9,DrakoTheme.GOLD);HubTheme.resource(g,rx+11,ey+1,ribbonWidth-11,3,progress,1,0xffa57b45);
        g.drawCenteredString(mc.font,HubTheme.component(xp),width/2,ey-2,DrakoTheme.GOLD);
        HubTheme.text(g,"["+ClientEvents.CHARACTER.getTranslatedKeyMessage().getString()+"]",rx+ribbonWidth+5,ry,0xff8f858c);
        // Ornament only: vanilla hotbar still renders its items, selection, durability and counts.
        int hotbarX=width/2-92;HubTheme.metal(g,hotbarX,height-24,184,24,5);int selected=player.getInventory().selected;g.hLine(hotbarX+4+selected*20,hotbarX+20+selected*20,height-2,DrakoTheme.RED);
        if(System.currentTimeMillis()<ClientState.levelFlashUntil)g.drawCenteredString(mc.font,"NÍVEL "+p.level()+"  •  Seu poder desperta",width/2,height/3,DrakoTheme.GOLD);
        if(mc.crosshairPickEntity instanceof LivingEntity target && target!=player && target.isAlive()){
            int tw=150,tx=width-tw-10,ty=10;
            if(tx>x+identityWidth+8){DrakoTheme.compactFrame(g,tx,ty,tw,25);DrakoTheme.text(g,mc.font.plainSubstrByWidth(target.getDisplayName().getString(),tw-12),tx+6,ty+5,DrakoTheme.TEXT);DrakoTheme.bar(g,tx+6,ty+18,tw-12,3,target.getHealth(),target.getMaxHealth(),0xffbe314a);}
        }
    }
}
