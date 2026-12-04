package br.com.drakomanico.core.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingMenu;

/** Native menu, recipe book, transfer and slot positions; shared Drakomanico chrome. */
public final class DrakoCraftingScreen extends CraftingScreen {
    public DrakoCraftingScreen(CraftingMenu menu,Inventory inventory,Component title){super(menu,inventory,title);}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x-3,y-3,x+imageWidth+3,y+imageHeight+3,0xaa000000);
        HubTheme.material(g,x,y,imageWidth,imageHeight);
        g.fillGradient(x,y,x+imageWidth,y+imageHeight,0x992a101d,0xcc09080d);
        HubTheme.metal(g,x-2,y-2,imageWidth+4,imageHeight+4,6);
        g.hLine(x+8,x+imageWidth-9,y+72,0xff724532);
        for(var slot:menu.slots){HubTheme.compactSlot(g,x+slot.x,y+slot.y,slot.index==0);if(mx>=x+slot.x&&mx<x+slot.x+16&&my>=y+slot.y&&my<y+slot.y+16)HubTheme.slotHover(g,x+slot.x,y+slot.y);}
        g.hLine(x+8,x+imageWidth-9,y+139,0xff614334);
        // Arrow fits the original result gap; no extra or fictional slots.
        g.fill(x+91,y+42,x+110,y+45,DrakoTheme.GOLD);
        for(int i=0;i<5;i++)g.vLine(x+110+i,y+38+i,y+49-i,DrakoTheme.GOLD);
        RuneIcons.draw(g,RuneIcons.RELIC,x+8,y+6,9,DrakoTheme.GOLD);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,HubTheme.component("Bancada do Legado"),20,5,DrakoTheme.GOLD,false);
        g.drawString(font,HubTheme.component("Resultado"),113,23,DrakoTheme.MUTED,false);
        g.drawString(font,HubTheme.component("Bolsa 27 · Acesso rápido 9"),8,75,DrakoTheme.TEXT,false);
    }
}
