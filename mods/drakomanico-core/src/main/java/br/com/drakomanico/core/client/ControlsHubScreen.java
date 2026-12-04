package br.com.drakomanico.core.client;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.EditBox;

/** Paged contextual help plus native rebinding. Suggested profile is explicitly previewed, never forced. */
public final class ControlsHubScreen extends Screen {
    private final Screen parent;private final int returnTab;private int group,page,left,top,filter;private float scale;private boolean preview;private String query="";private EditBox search;private List<ControlDirectory.Entry> results=List.of();
    private List<ControlDirectory.Entry> rows=List.of();
    private HubTheme.RuneButton previous,next,clearFilters;
    private static final net.minecraft.resources.ResourceLocation GUIDE=new net.minecraft.resources.ResourceLocation("drakomanico_core","textures/gui/frontend/mascot.png");
    public ControlsHubScreen(Screen parent){this(parent,-1);}
    public ControlsHubScreen(Screen parent,int returnTab){super(Component.literal("Controles do Legado"));this.parent=parent;this.returnTab=returnTab;}
    @Override protected void init(){
        var layout=UiLayout.fit(width,height);scale=layout.scale();left=layout.left();top=layout.top();
        ControlDirectory.refresh();load();
        for(int i=0;i<6;i++){final int n=i;addRenderableWidget(new HubTheme.RuneButton(left+22+i*96,top+46,92,20,ControlDirectory.GROUPS[i],b->{group=n;page=0;preview=false;rebuildWidgets();}).selected(group==i).emblem(new int[]{RuneIcons.KEY,RuneIcons.COMBAT,RuneIcons.MAGIC,RuneIcons.MOVE,RuneIcons.BAG,RuneIcons.LEGACY}[i]));}
        addRenderableWidget(new HubTheme.RuneButton(left+591,top+14,16,16,"X",b->onClose()));
        if(!preview){search=new EditBox(font,left+30,top+103,308,17,Component.literal("Buscar por nome, tecla ou mod"));search.setMaxLength(80);search.setValue(query);search.setHint(Component.literal("Buscar nome, tecla ou mod…"));search.setResponder(s->{query=s;page=0;load();});addRenderableWidget(search);addRenderableWidget(new HubTheme.RuneButton(left+345,top+101,21,20,"X",b->search.setValue("")));addRenderableWidget(new HubTheme.RuneButton(left+385,top+101,203,20,switch(filter){case 1->"PARA REVISAR";case 2->"COMPARTILHAMENTOS";default->"TODOS OS COMANDOS";},b->{filter=(filter+1)%3;page=0;rebuildWidgets();}));}
        addRenderableWidget(new HubTheme.RuneButton(left+25,top+350,145,21,"PERSONALIZAR TECLAS",b->minecraft.setScreen(new KeyBindsScreen(this,minecraft.options))));
        addRenderableWidget(new HubTheme.RuneButton(left+180,top+350,138,21,preview?"APLICAR PERFIL":"PERFIL SUGERIDO",b->{if(preview)minecraft.setScreen(new RuneConfirmScreen(this,"ORGANIZAR CONTROLES","Aplicar as cinco mudanças da prévia? Os controles anteriores serão salvos para reversão.",()->{ControlDirectory.applySuggested();preview=false;rebuildWidgets();}));else{preview=true;rebuildWidgets();}}));
        addRenderableWidget(new HubTheme.RuneButton(left+328,top+350,100,21,"REVERTER",b->minecraft.setScreen(new RuneConfirmScreen(this,"RESTAURAR CONTROLES","Restaurar as cinco teclas do último backup? Os demais controles serão mantidos.",()->{ControlDirectory.restoreSuggested();preview=false;rebuildWidgets();}))));
        var ares=addRenderableWidget(new HubTheme.RuneButton(left+437,top+350,41,21,"HUD",b->AresHudBridge.openEditor(this)));ares.active=AresHudBridge.active();ares.setTooltip(net.minecraft.client.gui.components.Tooltip.create(HubTheme.component("Editar o Ares HUD")));
        previous=addRenderableWidget(new HubTheme.RuneButton(left+486,top+350,26,21,"<",b->{page=Math.max(0,page-1);load();}));
        next=addRenderableWidget(new HubTheme.RuneButton(left+570,top+350,26,21,">",b->{page=Math.min(Math.max(0,(filtered().size()-1)/8),page+1);load();}));
        clearFilters=addRenderableWidget(new HubTheme.RuneButton(left+356,top+257,170,22,"LIMPAR BUSCA E FILTRO",b->{query="";filter=0;page=0;rebuildWidgets();}));updateNavigation();
    }
    private List<ControlDirectory.Entry> filtered(){return results;}
    private void load(){String q=query.toLowerCase(Locale.ROOT);results=ControlDirectory.entries().stream().filter(e->e.group().equals(ControlDirectory.GROUPS[group])).filter(e->(ControlDirectory.displayName(e.mapping().getName())+" "+e.key()+" "+e.mapping().getName()+" "+e.mapping().getCategory()).toLowerCase(Locale.ROOT).contains(q)).filter(e->filter==0||(filter==1?ControlDirectory.reviewCount(e)>0:!e.conflicts().isEmpty())).toList();page=Math.min(page,Math.max(0,(results.size()-1)/8));rows=results.subList(Math.min(page*8,results.size()),Math.min(page*8+8,results.size()));updateNavigation();}
    private void updateNavigation(){if(previous!=null){previous.visible=!preview;previous.active=page>0;}if(next!=null){next.visible=!preview;next.active=(page+1)*8<results.size();}if(clearFilters!=null)clearFilters.visible=!preview&&results.isEmpty();}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        g.pose().pushPose();g.pose().scale(scale,scale,1);renderBackground(g);HubTheme.background(g,left,top);HubTheme.panel(g,left+14,top+78,592,266,preview?"PERFIL OPCIONAL · CONFIRA ANTES DE APLICAR":"CONTROLES DO LEGADO · DADOS REAIS");
        if(preview){int y=top+111;for(var e:ControlDirectory.SUGGESTED.entrySet()){HubTheme.text(g,HubTheme.fit(ControlDirectory.displayName(e.getKey()),330),left+28,y,DrakoTheme.TEXT);HubTheme.text(g,ControlDirectory.label(e.getKey())+"  >  "+(e.getValue().endsWith("unknown")?"Hub / Inventário":e.getValue().endsWith(".h")?"H":"Acento grave (`)"),left+390,y,DrakoTheme.GOLD);y+=28;}
            HubTheme.text(g,"R continua roda de magias. Troca de modo vai para `. E/F6 substituem telas redundantes.",left+28,top+284,DrakoTheme.MUTED);
            HubTheme.text(g,"Grande Sábio passa para H. Demais ações rápidas permanecem personalizáveis.",left+28,top+302,DrakoTheme.MUTED);
        }else{
            HubTheme.text(g,"AÇÃO",left+30,top+130,DrakoTheme.GOLD);HubTheme.text(g,"TECLA ATUAL",left+378,top+130,DrakoTheme.GOLD);HubTheme.text(g,"CONTEXTO",left+528,top+130,DrakoTheme.GOLD);
            int y=top+146;for(var e:rows){g.fillGradient(left+25,y-4,left+590,y+16,0x9b201720,0x96140f18);HubTheme.text(g,HubTheme.fit(ControlDirectory.displayName(e.mapping().getName()),325),left+31,y,DrakoTheme.TEXT);HubTheme.keycap(g,e.mapping().isUnbound()?"Não atribuída":e.key(),left+378,y-3,134);int count=ControlDirectory.reviewCount(e);HubTheme.text(g,e.mapping().isUnbound()?"Sem tecla":count>0?"Revisar "+count:!e.conflicts().isEmpty()?"Previsto":"Livre",left+527,y,count>0?0xffdb9c72:DrakoTheme.MUTED);y+=22;}
            if(results.isEmpty()){
                com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.blit(GUIDE,left+64,top+158,116,116,768,256,256,256,1024,512);
                HubTheme.title(g,"NENHUMA AÇÃO ENCONTRADA",left+210,top+174,DrakoTheme.GOLD);
                int ty=top+198;for(var line:font.split(HubTheme.component("Tente outro nome, tecla ou mod. Limpar a busca e o filtro mostra novamente as ações desta categoria."),340)){g.drawString(font,line,left+210,ty,DrakoTheme.TEXT,false);ty+=13;}
            }
            HubTheme.text(g,results.size()+" ações · "+ControlDirectory.GROUPS[group]+" · Previsto: uso conhecido; Revisar: confira os contextos",left+28,top+326,DrakoTheme.MUTED);
            g.fill(left+596,top+144,left+599,top+316,0xff251924);int thumb=top+144+(int)(154f*page/Math.max(1,(results.size()-1)/8));g.fill(left+596,thumb,left+599,thumb+16,0xffa57b50);
        }
        if(!preview)HubTheme.text(g,(page+1)+" / "+Math.max(1,(filtered().size()+7)/8),left+527,top+358,DrakoTheme.GOLD);
        super.render(g,(int)(mx/scale),(int)(my/scale),partial);g.pose().popPose();
        if(!preview){int vx=(int)(mx/scale),vy=(int)(my/scale);int i=(vy-top-142)/22;if(vx>left+25&&vx<left+595&&vy>=top+142&&i>=0&&i<rows.size()){var e=rows.get(i);String tip=ControlDirectory.displayName(e.mapping().getName())+"\n"+(e.mapping().isUnbound()?"Sem tecla: use PERSONALIZAR TECLAS.":e.conflicts().isEmpty()?"Nenhum compartilhamento de tecla registrado.":"Mesma tecla; o contexto de uso pode ser diferente.\n"+e.conflicts().stream().map(k->(ControlDirectory.expectedShare(e.mapping().getName(),k)?"Previsto: ":"Revisar: ")+ControlDirectory.displayName(k)).collect(java.util.stream.Collectors.joining("\n")));boundedTip(g,tip,mx,my);}}
    }
    private void boundedTip(GuiGraphics g,String text,int mx,int my){
        int tw=Math.min(270,width-16),maxLines=Math.max(1,Math.min(12,(height-28)/11));
        var all=font.split(HubTheme.component(text),tw-16);var lines=all.subList(0,Math.min(maxLines,all.size()));
        int th=lines.size()*11+14,tx=Math.max(6,Math.min(mx+12,width-tw-6)),ty=Math.max(6,Math.min(my+12,height-th-6));
        g.pose().pushPose();g.pose().translate(0,0,800);WorkshopTheme.surface(g,tx,ty,tw,th);
        g.enableScissor(tx+5,ty+5,tx+tw-5,ty+th-5);
        for(int i=0;i<lines.size();i++){if(all.size()>maxLines&&i==lines.size()-1)HubTheme.text(g,HubTheme.fit("Mais combinações: Personalizar teclas.",tw-16),tx+8,ty+7+i*11,DrakoTheme.MUTED);else g.drawString(font,lines.get(i),tx+8,ty+7+i*11,DrakoTheme.TEXT,false);}
        g.disableScissor();g.pose().popPose();
    }
    @Override public boolean mouseClicked(double x,double y,int b){double vx=x/scale,vy=y/scale;if(!preview&&vx>=left+591&&vx<left+604&&vy>=top+144&&vy<=top+316){page=Math.max(0,Math.min(Math.max(0,(results.size()-1)/8),(int)Math.round((vy-top-144)/172*Math.max(0,(results.size()-1)/8))));load();return true;}return super.mouseClicked(vx,vy,b);}
    @Override public boolean mouseReleased(double x,double y,int b){return super.mouseReleased(x/scale,y/scale,b);}
    @Override public boolean mouseScrolled(double x,double y,double d){if(!preview){page=Math.max(0,Math.min(Math.max(0,(results.size()-1)/8),page+(d<0?1:-1)));load();return true;}return false;}
    @Override public void onClose(){if(returnTab>=0)HubNavigation.open(returnTab);else minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}

