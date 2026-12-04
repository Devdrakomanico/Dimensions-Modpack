package br.com.drakomanico.core.client;

import java.lang.reflect.*;
import java.util.*;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

/** Read public client APIs; mutations are sent through the owning mod's validated packets. */
public final class ExternalHubData {
    public record Node(String id,String title,String hint,int cost,String state,boolean canUnlock,int x,int y,List<String> parents,ResourceLocation icon,Object skill,Object treeKey){}
    public record Tree(String id,String title,List<Node> nodes){}
    public record Spell(String key,String title,int level,int mana,String school,String source,ResourceLocation icon,int index,boolean current){}
    public List<Tree> trees=List.of();public List<Spell> spells=List.of();
    public int abilityPoints,conversionCost;public boolean canConvert;public String combatStatus="",magicStatus="";
    private final Map<String,Method> methods=new HashMap<>();
    private final Set<String> warned=new HashSet<>();
    private final Map<ResourceLocation,Optional<ResourceLocation>> icons=new HashMap<>();
    private Object points,progression,selection;
    private static Class<?> type(String s)throws ClassNotFoundException{return Class.forName(s);}
    private ResourceLocation icon(ResourceLocation requested){
        if(requested==null)return null;
        return icons.computeIfAbsent(requested,key->{var resources=Minecraft.getInstance().getResourceManager();if(resources.getResource(key).isPresent())return Optional.of(key);String name=key.getPath().substring(key.getPath().lastIndexOf('/')+1);var flat=new ResourceLocation(key.getNamespace(),"textures/gui/skills/"+name);return resources.getResource(flat).isPresent()?Optional.of(flat):Optional.empty();}).orElse(null);
    }
    private Object call(Object target,String name,Object...args)throws ReflectiveOperationException{
        Class<?> c=target instanceof Class<?> cl?cl:target.getClass();
        String key=c.getName()+"#"+name+Arrays.toString(Arrays.stream(args).map(a->a==null?Object.class:a.getClass()).toArray());
        Method m=methods.get(key);
        if(m==null){
            outer:for(Method candidate:c.getMethods())if(candidate.getName().equals(name)&&candidate.getParameterCount()==args.length){
                var p=candidate.getParameterTypes();for(int i=0;i<p.length;i++){
                    Class<?> t=p[i].isPrimitive()?(p[i]==boolean.class?Boolean.class:p[i]==int.class?Integer.class:p[i]):p[i];
                    if(args[i]!=null&&!t.isInstance(args[i]))continue outer;
                }m=candidate;break;
            }
            if(m==null)throw new NoSuchMethodException(key);methods.put(key,m);
        }
        return m.invoke(target instanceof Class<?>?null:target,args);
    }
    private void warn(String domain,Throwable e){if(warned.add(domain))DrakomanicoCore.LOGGER.warn("DRAKO Hub {} adapter unavailable: {}",domain,e.toString());}
    public void refresh(){refreshCombat();refreshMagic();}
    public void refresh(int tab){if(tab==2)refreshCombat();else if(tab==3)refreshMagic();}
    @SuppressWarnings({"unchecked","rawtypes"}) private void refreshCombat(){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;
        try{
            String prefix="com.yesman.epicskills.";
            var ability=type(prefix+"world.capability.AbilityPoints");
            points=((LazyOptional<?>)call(ability,"getAbilityPoints",mc.player)).orElse(null);
            var cap=(Capability)type(prefix+"world.capability.SkillTreeProgression").getField("SKILL_TREE_PROGRESSION").get(null);
            progression=mc.player.getCapability(cap).orElse(null);
            if(points==null||progression==null){combatStatus="Aguardando dados de técnicas";trees=List.of();return;}
            abilityPoints=((Number)call(points,"getAbilityPoints")).intValue();canConvert=(boolean)call(points,"hasEnoughExp");conversionCost=((Number)call(points,"getRequiredExp")).intValue();
            var key=(ResourceKey<? extends Registry<Object>>)type(prefix+"skilltree.SkillTree").getField("SKILL_TREE_REGISTRY_KEY").get(null);
            Registry<Object> registry=mc.level.registryAccess().registryOrThrow(key);
            var result=new ArrayList<Tree>();
            for(var holder:registry.holders().sorted(Comparator.comparing(h->h.key().location().toString())).toList()){
                if((boolean)call(holder.value(),"disabled"))continue;
                String treeState=String.valueOf(call(progression,"getTreeState",holder));
                if((boolean)call(holder.value(),"hiddenWhenLocked")&&treeState.equals("LOCKED"))continue;
                Map<Object,Object> nodes=(Map<Object,Object>)call(progression,"getNodes",holder);if(nodes==null)continue;
                var list=new ArrayList<Node>();int fallback=0;
                for(var e:nodes.entrySet()){
                    Object skill=e.getKey(),node=e.getValue(),info=call(node,"nodeInfo");
                    String state=String.valueOf(call(progression,"getNodeState",holder,skill));
                    if((boolean)call(info,"hidden")&&!state.equals("UNLOCKED"))continue;
                    Object pos=call(info,"positionInScreen");int x,y;
                    try{x=pos.getClass().getField("x").getInt(pos);y=pos.getClass().getField("y").getInt(pos);}catch(ReflectiveOperationException ex){x=(fallback%5)*45;y=(fallback/5)*45;}
                    fallback++;
                    var parents=new ArrayList<String>();for(Object parent:(List<?>)call(node,"parents"))parents.add(call(call(call(parent,"nodeInfo"),"skill"),"getRegistryName").toString());
                    Component unlockTip=(Component)call(info,"unlockTip");String hint=unlockTip==null?"":unlockTip.getString();
                    list.add(new Node(call(skill,"getRegistryName").toString(),Component.translatable((String)call(skill,"getTranslationKey")).getString(),hint,((Number)call(info,"requiredAbilityPoints")).intValue(),state,(boolean)call(progression,"canUnlockNode",holder,skill,points,false),x,y,List.copyOf(parents),icon((ResourceLocation)call(skill,"getSkillTexture")),skill,holder.key()));
                }
                list.sort(Comparator.comparing(Node::id));
                String translation=(String)call(type(prefix+"skilltree.SkillTree"),"toDescriptionId",holder.key());
                result.add(new Tree(holder.key().location().toString(),Component.translatable(translation).getString(),List.copyOf(list)));
            }
            var learned=new ArrayList<Node>();int at=0;
            for(Object skill:br.com.drakomanico.core.inventory.CombatEquipment.learned(mc.player)){
                learned.add(new Node(call(skill,"getRegistryName").toString(),Component.translatable((String)call(skill,"getTranslationKey")).getString(),"Técnica aprendida. Escolha um espaço compatível para equipar.",0,"UNLOCKED",false,(at%5)*48,(at/5)*48,List.of(),icon((ResourceLocation)call(skill,"getSkillTexture")),skill,null));at++;
            }
            if(!learned.isEmpty())result.add(0,new Tree("drakomanico_core:learned","Técnicas aprendidas",List.copyOf(learned)));
            trees=List.copyOf(result);combatStatus=trees.isEmpty()?"Nenhuma árvore disponível":"Epic Fight · "+abilityPoints+" pontos de técnica";
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){trees=List.of();combatStatus="Técnicas: integração indisponível";warn("combat",e);}
    }
    private void refreshMagic(){
        try{
            selection=call(type("io.redspace.ironsspellbooks.player.ClientMagicData"),"getSpellSelectionManager");
            if(selection==null){spells=List.of();magicStatus="Aguardando grimório";return;}
            int selected=((Number)call(selection,"getGlobalSelectionIndex")).intValue();
            var result=new ArrayList<Spell>();
            for(Object option:(List<?>)call(selection,"getAllSpells")){
                Object data=option.getClass().getField("spellData").get(option),spell=call(data,"getSpell");
                int level=((Number)call(data,"getLevel")).intValue();if(level<1)continue;
                String source=String.valueOf(option.getClass().getField("slot").get(option));int index=option.getClass().getField("globalIndex").getInt(option),slotIndex=option.getClass().getField("slotIndex").getInt(option);String school="Não informada";
                try{Object type=call(spell,"getSchoolType");if(type!=null)school=((Component)call(type,"getDisplayName")).getString();}catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){/* Optional metadata must not hide an otherwise valid spell. */}
                result.add(new Spell(call(spell,"getSpellId")+"|"+source+"|"+slotIndex,((Component)call(spell,"getDisplayName",Minecraft.getInstance().player)).getString(),level,((Number)call(spell,"getManaCost",level)).intValue(),school,source,(ResourceLocation)call(spell,"getSpellIconResource"),index,index==selected));
            }
            spells=List.copyOf(result);magicStatus=result.isEmpty()?"Nenhuma magia equipada":"Iron's Spells · "+result.size()+" magias equipadas";
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){spells=List.of();magicStatus="Magias: integração indisponível";warn("magic",e);}
    }
    public boolean unlock(Node node){
        if(!node.canUnlock())return false;
        try{
            var packetClass=type("com.yesman.epicskills.network.server.ServerBoundUnlockSkillRequest");
            var constructor=packetClass.getConstructors()[0];Object packet=constructor.newInstance(node.treeKey(),node.skill());
            call(type("com.yesman.epicskills.network.NetworkManager"),"sendToServer",packet);return true;
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){warn("unlock",e);return false;}
    }
    public boolean convert(){
        if(!canConvert)return false;
        try{Object packet=type("com.yesman.epicskills.network.server.ServerBoundConvertAbilityPointRequest").getConstructor().newInstance();call(type("com.yesman.epicskills.network.NetworkManager"),"sendToServer",packet);return true;}
        catch(ReflectiveOperationException|LinkageError|RuntimeException e){warn("conversion",e);return false;}
    }
    public boolean select(Spell spell){
        try{call(selection,"makeSelection",spell.index());return true;}catch(ReflectiveOperationException|RuntimeException e){warn("spell selection",e);return false;}
    }
    public String description(Node node){
        var parts=new ArrayList<String>();
        // The base Skill item tooltip is empty in20.14.17. Its book uses this public localized API.
        try{String key=call(node.skill(),"getTranslationKey")+".tooltip";if(net.minecraft.client.resources.language.I18n.exists(key)){
            var args=(List<?>)call(node.skill(),"getTooltipArgsOfScreen",new ArrayList<>());
            String text=Component.translatable(key,args.toArray()).getString();if(!text.isBlank())parts.add(text);
        }}catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){}
        try{
            var player=Minecraft.getInstance().player;if(player==null)return node.hint();
            var api=type("yesman.epicfight.world.capabilities.EpicFightCapabilities");Object patch=call(api,"getEntityPatch",player,type("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch"));
            Object weapon=call(api,"getItemStackCapability",player.getMainHandItem());
            var lines=(List<?>)call(node.skill(),"getTooltipOnItem",player.getMainHandItem(),weapon,patch);
            for(Object line:lines)if(line instanceof Component text){String s=text.getString();if(!s.isBlank()&&!s.equals(node.title())&&!parts.contains(s))parts.add(s);}
        }catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){}
        if(!node.hint().isBlank())parts.add("CONDIÇÃO DE DESBLOQUEIO\n"+node.hint());
        return String.join("\n\n",parts);
    }
}
