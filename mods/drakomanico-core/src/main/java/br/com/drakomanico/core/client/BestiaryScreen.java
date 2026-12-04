package br.com.drakomanico.core.client;
import br.com.drakomanico.core.companions.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

/** Shared responsive Hub projection; metadata is always the owner's server snapshot. */
public final class BestiaryScreen extends AtlasPageScreen {
    private final List<HubTheme.RuneButton> rows=new ArrayList<>(),filters=new ArrayList<>(),details=new ArrayList<>();
    private CompanionNetwork.Snapshot data;private CompanionEntry selected;private LivingEntity preview;private UUID previewId;
    private int category,page,ticks,revision=-1,debounce=-1,tab;private String query="",notice="Sincronizando coleção…";
    private HubTheme.RuneButton nativeMenu,equip,food,invoke,favorite,evolve,clearPet,clearMount,previous,next;
    public BestiaryScreen(){super("Bestiário dos Companheiros",8);}
    @Override protected void init(){
        super.init();filters.clear();rows.clear();details.clear();CompanionClient.clear();data=null;preview=null;previewId=null;
        var help=addRenderableWidget(new HubTheme.RuneButton(x+407,y+80,17,16,"?",b->minecraft.setScreen(new TutorialsScreen("register_pet",8))));help.setTooltip(net.minecraft.client.gui.components.Tooltip.create(HubTheme.component("Como registrar pets e montarias")));
        addRenderableWidget(new HubTheme.RuneButton(x+26,y+199,132,17,"COMO REGISTRAR",b->minecraft.setScreen(new TutorialsScreen("register_pet",8))));
        String[] labels={"Todos","Pets","Montarias","Outros","Favoritos"};
        for(int i=0;i<labels.length;i++){final int n=i;filters.add(addRenderableWidget(new HubTheme.RuneButton(x+25,y+105+i*18,135,16,labels[i],b->{category=n;page=0;changed();})));}
        var search=addRenderableWidget(new EditBox(font,x+193,y+104,230,18,HubTheme.component("Buscar companheiro")));search.setMaxLength(64);search.setHint(HubTheme.component("Nome ou espécie…"));search.setValue(query);search.setResponder(v->{query=v;page=0;changed();});
        for(int i=0;i<7;i++){final int n=i;rows.add(addRenderableWidget(new HubTheme.RuneButton(x+191,y+133+i*27,234,24,"",b->{if(data!=null&&n<data.entries().size()){selected=data.entries().get(n);previewId=null;refreshWidgets();}})));}
        previous=addRenderableWidget(new HubTheme.RuneButton(x+192,y+329,28,19,"<",b->{page=Math.max(0,page-1);changed();}));
        next=addRenderableWidget(new HubTheme.RuneButton(x+396,y+329,28,19,">",b->{if(data!=null)page=Math.min(Math.max(0,(data.matching()-1)/7),page+1);changed();}));
        clearPet=addRenderableWidget(new HubTheme.RuneButton(x+142,y+220,17,17,"X",b->send(2,null)));tip(clearPet,"Desfazer vínculo do pet. A criatura continua na coleção; isso não a recolhe.");
        clearMount=addRenderableWidget(new HubTheme.RuneButton(x+142,y+278,17,17,"X",b->send(3,null)));tip(clearMount,"Desfazer vínculo da montaria. A criatura continua na coleção; isso não a recolhe.");
        String[] tabs={"Ficha","Comparar","Modelo"};for(int i=0;i<3;i++){final int n=i;details.add(addRenderableWidget(new HubTheme.RuneButton(x+459+i*45,y+101,44,17,tabs[i],b->{tab=n;refreshWidgets();})));}
        nativeMenu=addRenderableWidget(new HubTheme.RuneButton(x+460,y+228,132,18,"ABRIR PET VAULT",b->CompanionBridge.openNative()));
        favorite=addRenderableWidget(new HubTheme.RuneButton(x+460,y+251,65,18,"FAVORITO",b->{if(selected!=null)send(5,selected.id());}));
        evolve=addRenderableWidget(new HubTheme.RuneButton(x+528,y+251,64,18,"AVANÇAR",b->{if(selected!=null)send(7,selected.id());}));
        equip=addRenderableWidget(new HubTheme.RuneButton(x+460,y+273,132,20,"EQUIPAR VÍNCULO",b->{if(selected!=null)send(1,selected.id());}));
        food=addRenderableWidget(new HubTheme.RuneButton(x+460,y+298,132,23,"ALIMENTAR",b->{if(selected!=null)send(4,selected.id());}));
        invoke=addRenderableWidget(new HubTheme.RuneButton(x+460,y+326,132,22,"INVOCAR / RECOLHER",b->{if(selected!=null)send(6,selected.id());}));
        send(0,null);refreshWidgets();
    }
    private void changed(){selected=null;preview=null;previewId=null;data=null;debounce=8;notice="Buscando…";refreshWidgets();}
    private void send(int action,UUID id){if(minecraft.player!=null)CompanionNetwork.CHANNEL.sendToServer(new CompanionNetwork.Request(action,id,category,page,query));}
    private void refreshWidgets(){
        for(int i=0;i<filters.size();i++)filters.get(i).selected(i==category);
        for(int i=0;i<details.size();i++)details.get(i).selected(i==tab);
        for(int i=0;i<rows.size();i++){var b=rows.get(i);b.visible=data!=null&&i<data.entries().size();if(b.visible){var e=data.entries().get(i);String marker=(data.pet()!=null&&data.pet().id().equals(e.id()))||(data.mount()!=null&&data.mount().id().equals(e.id()))?"Vínculo · ":e.favorite()?"Favorito · ":"";b.setMessage(HubTheme.component(HubTheme.fit(marker+(e.name().isBlank()?e.type():e.name()),210)));b.selected(selected!=null&&e.id().equals(selected.id()));}}
        if(equip==null)return;
        boolean chosen=data!=null&&data.available()&&selected!=null;
        equip.active=chosen&&selected.selectable();
        equip.setMessage(HubTheme.component(selected!=null&&selected.kind()==CompanionRules.Kind.MOUNT?"EQUIPAR MONTARIA":"EQUIPAR PET"));
        clearPet.active=data!=null&&data.available()&&data.pet()!=null;clearMount.active=data!=null&&data.available()&&data.mount()!=null;
        previous.active=data!=null&&page>0;next.active=data!=null&&(page+1)*7<data.matching();
        favorite.active=chosen;evolve.active=chosen&&selected.rank()<2&&(1+selected.bondXp()/100)>=5*(selected.rank()+1);
        favorite.setMessage(HubTheme.component(selected!=null&&selected.favorite()?"SALVO":"FAVORITO"));
        food.active=chosen&&data.foodRecovery()&&!selected.summoned()&&!selected.lost()&&(selected.dead()||selected.health()<selected.maximum()||selected.kind()==CompanionRules.Kind.PET&&selected.hunger()<100);
        food.setMessage(HubTheme.component(selected!=null&&selected.dead()?"RECUPERAR ("+(data==null?4:data.recoveryCost())+")":"ALIMENTAR (1)"));
        boolean linked=chosen&&((data.pet()!=null&&data.pet().id().equals(selected.id()))||(data.mount()!=null&&data.mount().id().equals(selected.id())));
        invoke.active=chosen&&(selected.summoned()||linked&&selected.selectable()&&(selected.kind()!=CompanionRules.Kind.PET||selected.hunger()>0));
        invoke.setMessage(HubTheme.component(selected!=null&&selected.summoned()?"RECOLHER":chosen&&!linked?"EQUIPE PARA INVOCAR":"INVOCAR"));
        tip(equip,"Define o vínculo e seus benefícios. Para trazer a criatura ao mundo, use Invocar.");
        tip(invoke,selected!=null&&selected.summoned()?"Recolhe esta criatura para o Pet Vault.":!linked?"Equipe este vínculo primeiro.":"Requer Medalhão do Guardião em Curios e espaço para a criatura. Restrições da dimensão continuam valendo.");
        tip(evolve,selected==null?"Selecione um companheiro.":selected.rank()>=2?"Grau máximo alcançado.":"Requer vínculo nível "+5*(selected.rank()+1)+". Nível atual: "+(1+selected.bondXp()/100)+".");
        tip(food,foodHelp());
        tip(favorite,"Marca ou desmarca este companheiro no filtro Favoritos.");
        nativeMenu.visible=tab==2;nativeMenu.active=CompanionBridge.canManage();
    }
    private String foodHelp(){
        if(selected==null)return "Selecione um companheiro para ver o alimento de recuperação.";
        String reason=selected.summoned()?"Recolha a criatura antes de alimentar. ":selected.lost()?"Localização incerta: recuperação suspensa. ":"";
        var key=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,new ResourceLocation("drakomanico_core","recovery_"+RecoveryRules.group(selected.type())));
        var examples=new ArrayList<String>();var tag=net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(key);
        tag.ifPresent(values->{for(var holder:values){if(examples.size()>=4)break;examples.add(holder.value().getDescription().getString());}});
        String foods=examples.isEmpty()?"Consulte o tutorial de recuperação":String.join(", ",examples);
        return reason+"Segure "+(selected.dead()&&data!=null?data.recoveryCost():1)+" alimento(s) na mão principal. Exemplos aceitos: "+foods+". A lista vem das regras de recuperação; não é a dieta de domesticação. O servidor valida o item e a quantidade.";
    }
    @Override public void tick(){
        ticks++;if(debounce>0){if(--debounce==0){debounce=-1;send(0,null);}}else if(ticks%20==0)send(0,null);
        if(revision!=CompanionClient.revision()){
            revision=CompanionClient.revision();var packet=CompanionClient.snapshot();
            if(packet!=null&&packet.category()==category&&packet.query().equals(query)){
                data=packet;page=packet.page();if(!packet.notice().isBlank())notice=packet.notice();else notice="1 pet + 1 montaria · Equipar e invocar são ações diferentes";
                if(selected!=null){UUID id=selected.id();selected=data.entries().stream().filter(e->e.id().equals(id)).findFirst().orElse(null);}if(selected==null&&!data.entries().isEmpty())selected=data.entries().get(0);refreshWidgets();
            }
        }
        if(ticks%20==0)refreshWidgets();
        if(selected!=null&&!selected.id().equals(previewId)){previewId=selected.id();preview=null;
            if(minecraft.level!=null&&selected.type().startsWith("minecraft:")){
                for(var entity:minecraft.level.entitiesForRendering())if(entity.getUUID().equals(selected.activeEntity())&&entity instanceof LivingEntity living){preview=living;break;}
                if(preview==null){var type=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(selected.type()));if(type!=null&&type.create(minecraft.level) instanceof LivingEntity living)preview=living;}
            }
        }
    }
    private void tip(HubTheme.RuneButton button,String value){button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(HubTheme.component(value)));}
    private void paragraph(GuiGraphics g,String value,int px,int py,int width,int maxLines,int color){int n=0;for(var line:font.split(HubTheme.component(value),width)){if(n++>=maxLines)break;g.drawString(font,line,px,py,color,false);py+=12;}}
    private void text(GuiGraphics g,String s,int py,int color){paragraph(g,s,x+460,y+py,132,2,color);}
    private String name(CompanionEntry e){return e.name().isBlank()?e.type():e.name();}
    private void equipped(GuiGraphics g,String title,CompanionEntry entry,int py,int icon,String bonus){
        RuneIcons.draw(g,icon,x+28,py,13,DrakoTheme.GOLD);HubTheme.text(g,title,x+46,py+2,DrakoTheme.GOLD);
        paragraph(g,entry==null?"Vínculo livre":name(entry),x+30,py+21,126,1,DrakoTheme.TEXT);
        paragraph(g,bonus,x+30,py+34,126,2,DrakoTheme.MUTED);
    }
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){
        HubTheme.panel(g,x+14,y+78,155,279,"SEUS VÍNCULOS");HubTheme.panel(g,x+179,y+78,258,279,"BESTIÁRIO");HubTheme.panel(g,x+447,y+78,159,279,"COMPANHEIRO");
        equipped(g,"PET",data==null?null:data.pet(),y+220,RuneIcons.RELIC,data==null?"":data.petBonus());equipped(g,"MONTARIA",data==null?null:data.mount(),y+278,RuneIcons.MOVE,data==null?"":data.mountBonus());
        if(data!=null){HubTheme.text(g,"Coleção "+data.total()+" / "+data.capacity(),x+30,y+341,DrakoTheme.MUTED);HubTheme.text(g,(page+1)+" / "+Math.max(1,(data.matching()+6)/7),x+283,y+336,DrakoTheme.MUTED);}
        if(selected==null){text(g,data==null?"Sincronizando…":data.available()?"Selecione um companheiro.":data.notice(),132,DrakoTheme.GOLD);if(tab!=2)text(g,"Medalhão em Curios para invocar.",182,DrakoTheme.TEXT);}
        else if(tab==0){
            paragraph(g,name(selected),x+460,y+122,132,1,DrakoTheme.GOLD);
            paragraph(g,selected.state(),x+460,y+139,132,1,DrakoTheme.MUTED);
            text(g,String.format(Locale.ROOT,"HP registrado %.1f / %.1f",selected.health(),selected.maximum()),156,DrakoTheme.TEXT);
            DrakoTheme.bar(g,x+460,y+182,132,4,selected.health(),selected.maximum(),0xffbd2940);
            text(g,selected.kind()==CompanionRules.Kind.PET?"Fome "+selected.hunger()+" / 100":"Montaria sem fome",191,DrakoTheme.TEXT);
            HubTheme.text(g,HubTheme.fit("Vínculo Nv. "+(1+selected.bondXp()/100)+" · "+selected.bondXp()+" XP",132),x+460,y+208,DrakoTheme.GOLD);
            HubTheme.text(g,HubTheme.fit(selected.rank()>=2?"Grau 3 / 3 · máximo":"Grau "+(selected.rank()+1)+" / 3 · Avança Nv. "+5*(selected.rank()+1),132),x+460,y+228,DrakoTheme.MUTED);
        }else if(tab==1){
            var other=data==null?null:selected.kind()==CompanionRules.Kind.PET?data.pet():data.mount();
            text(g,"Selecionado / equipado",127,DrakoTheme.GOLD);
            text(g,other==null?"Nenhum vínculo para comparar":name(other),154,DrakoTheme.TEXT);
            text(g,String.format(Locale.ROOT,"HP máx. %.1f / %.1f",selected.maximum(),other==null?0:other.maximum()),181,DrakoTheme.TEXT);
            text(g,"Nível "+(1+selected.bondXp()/100)+" / "+(other==null?"—":1+other.bondXp()/100),207,DrakoTheme.TEXT);
            text(g,"Grau "+(selected.rank()+1)+" / "+(other==null?"—":other.rank()+1),228,DrakoTheme.MUTED);
        }else{
            RuneIcons.sky(g,x+481,y+130,88);
            if(preview!=null){int size=Math.max(12,Math.min(34,(int)(38/Math.max(1,preview.getBbHeight()))));InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+526,y+207,size,(x+526-mx)*.15f,(y+162-my)*.15f,preview);}
            else RuneIcons.node(g,RuneIcons.RELIC,x+526,y+170,48,DrakoTheme.RED,true);
            paragraph(g,preview==null?"Modelo/equipamento na interação nativa":"Prévia da espécie vanilla",x+460,y+209,132,1,DrakoTheme.MUTED);
        }
        if(data!=null&&data.entries().isEmpty()){
            RuneIcons.draw(g,RuneIcons.RELIC,x+289,y+155,32,DrakoTheme.GOLD);
            paragraph(g,!data.available()?"Coleção indisponível.":data.total()>0?"Nenhum companheiro neste filtro.":"Sua próxima companhia começa aqui.",x+205,y+211,210,2,DrakoTheme.GOLD);
            paragraph(g,!data.available()?"Os dados estão preservados. Tente novamente após verificar o Pet Vault.":data.total()>0?"Nenhum resultado. Troque o filtro ou limpe a busca para ver seus companheiros.":"Domestique uma criatura compatível e registre-a com o Medalhão do Guardião. Veja Como registrar à esquerda.",x+205,y+246,210,6,WorkshopTheme.MUTED);
        }
        HubTheme.hint(g,notice,x+20,y+358,578);
        if(!navigation.expanded()&&selected!=null&&food.isHoveredOrFocused())g.renderTooltip(font,net.minecraft.network.chat.Component.literal("Mão principal: "+switch(RecoveryRules.group(selected.type())){case "meat"->"carnes cozidas";case "fish"->"bacalhau ou salmão";case "seeds"->"sementes";case "herbivore"->"trigo, maçã, cenoura ou feno";case "dragon"->"carnes cozidas ou peixes";default->"pão, maçã, carne ou peixe";}),mx,my);
    }
}

