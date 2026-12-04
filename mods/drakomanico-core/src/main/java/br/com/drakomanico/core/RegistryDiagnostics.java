package br.com.drakomanico.core;

import com.google.gson.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import java.nio.file.*;
import java.util.*;
import java.util.function.Predicate;

/** Operator-only, read-only registry snapshot. Never edits attributes or profiles. */
final class RegistryDiagnostics {
    private RegistryDiagnostics() {}
    static int export(CommandSourceStack source) {
        try {
            JsonObject root=new JsonObject();root.addProperty("schema",1);
            root.addProperty("scope","Loaded registries and default item stack modifiers; not final combat damage or player data");
            JsonArray mods=new JsonArray();
            ModList.get().getMods().forEach(m->{JsonObject o=new JsonObject();o.addProperty("id",m.getModId());o.addProperty("version",m.getVersion().toString());mods.add(o);});root.add("mods",mods);
            JsonArray attributes=new JsonArray();
            ForgeRegistries.ATTRIBUTES.getEntries().stream().sorted(Comparator.comparing(e->e.getKey().location().toString())).forEach(e->{JsonObject o=new JsonObject();o.addProperty("id",e.getKey().location().toString());o.addProperty("defaultBase",e.getValue().getDefaultValue());attributes.add(o);});root.add("attributeDefaults",attributes);
            JsonArray items=new JsonArray();
            ForgeRegistries.ITEMS.getEntries().stream().sorted(Comparator.comparing(e->e.getKey().location().toString())).forEach(e->{
                JsonObject item=new JsonObject();item.addProperty("id",e.getKey().location().toString());
                try {
                    ItemStack stack=new ItemStack(e.getValue());item.addProperty("maxStackSize",stack.getMaxStackSize());item.addProperty("maxDamage",stack.getMaxDamage());
                    JsonArray values=new JsonArray();
                    for(EquipmentSlot slot:EquipmentSlot.values())for(var entry:stack.getAttributeModifiers(slot).entries()){
                        JsonObject v=new JsonObject();v.addProperty("slot",slot.getName());v.addProperty("attribute",Objects.toString(ForgeRegistries.ATTRIBUTES.getKey(entry.getKey()),"unregistered"));
                        v.addProperty("amount",entry.getValue().getAmount());v.addProperty("operation",entry.getValue().getOperation().name());v.addProperty("modifierId",entry.getValue().getId().toString());values.add(v);
                    }
                    item.add("defaultStackModifiers",values);
                }catch(RuntimeException ex){item.addProperty("error",ex.toString());}
                items.add(item);
            });root.add("items",items);root.add("epicFightAnimations",animations());
            Path directory=source.getServer().getWorldPath(LevelResource.ROOT).resolve("drakomanico-diagnostics");Files.createDirectories(directory);
            Path temp=directory.resolve("registry-snapshot.json.tmp"),target=directory.resolve("registry-snapshot.json");
            Files.writeString(temp,new GsonBuilder().setPrettyPrinting().create().toJson(root));
            Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);
            source.sendSuccess(()->Component.literal("[Drakomanico] Diagnóstico exportado: "+items.size()+" itens; registros/atributos/animações em drakomanico-diagnostics/registry-snapshot.json"),false);
            DrakomanicoCore.LOGGER.info("DRAKO DIAGNOSTICS: exported {} item registry entries",items.size());return items.size();
        }catch(Exception ex){source.sendFailure(Component.literal("[Drakomanico] Falha no diagnóstico: "+ex));return 0;}
    }
    private static JsonObject animations(){
        JsonObject out=new JsonObject();out.addProperty("scope","Optional Epic Fight public API via reflection; resolved animation and clip structure, no attacks executed");
        if(!ModList.get().isLoaded("epicfight")){out.addProperty("status","not-installed");return out;}
        try {
            Class<?> managerClass=Class.forName("yesman.epicfight.api.animation.AnimationManager");Object manager=managerClass.getMethod("getInstance").invoke(null);
            Map<?,?> registry=(Map<?,?>)managerClass.getMethod("getAnimations",Predicate.class).invoke(manager,(Predicate<Object>)a->true);
            var get=Class.forName("yesman.epicfight.api.asset.AssetAccessor").getMethod("get");
            Class<?> animationClass=Class.forName("yesman.epicfight.api.animation.types.StaticAnimation");Class<?> clipClass=Class.forName("yesman.epicfight.api.animation.AnimationClip");
            JsonArray entries=new JsonArray();
            registry.entrySet().stream().sorted(Comparator.comparing(e->e.getKey().toString())).forEach(e->{JsonObject o=new JsonObject();o.addProperty("id",e.getKey().toString());
                try{Object animation=get.invoke(e.getValue());o.addProperty("type",animation.getClass().getName());o.addProperty("clipResource",animationClass.getMethod("getLocation").invoke(animation).toString());
                    Object clip=animationClass.getMethod("getAnimationClip").invoke(animation);
                    if(clip==null){o.addProperty("clipStatus","no-direct-clip; composite/selective/off animation requires child/context inspection");}
                    else{o.addProperty("clipDuration",((Number)clipClass.getMethod("getClipTime").invoke(clip)).doubleValue());o.addProperty("jointCount",((Map<?,?>)clipClass.getMethod("getJointTransforms").invoke(clip)).size());o.addProperty("clipStatus","resolved");}
                }catch(Exception ex){Throwable cause=ex;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();o.addProperty("error",cause.toString());}entries.add(o);});
            out.addProperty("status","exported");out.add("entries",entries);
        }catch(Exception|LinkageError ex){out.addProperty("status","optional-api-error");out.addProperty("error",ex.toString());}
        return out;
    }
}
