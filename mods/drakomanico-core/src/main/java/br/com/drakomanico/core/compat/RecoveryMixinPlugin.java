package br.com.drakomanico.core.compat;
import java.util.*;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
import net.minecraftforge.fml.loading.FMLLoader;
/** Interoperability only: never changes a third-party JAR on disk. */
public final class RecoveryMixinPlugin implements IMixinConfigPlugin {
    public void onLoad(String mixinPackage){}
    public String getRefMapperConfig(){return null;}
    public boolean shouldApplyMixin(String target,String mixin){var mods=FMLLoader.getLoadingModList();if(mods==null)return false;
        if(mixin.contains("EpicFightShatter"))return mods.getMods().stream().anyMatch(m->m.getModId().equals("epicfight")&&m.getVersion().toString().equals("20.14.17"))&&mods.getMods().stream().anyMatch(m->m.getModId().equals("killshatter")&&m.getVersion().toString().equals("0.1.0"));
        String id=mixin.contains("Jei")?"jei":mixin.contains("SluHit")?"slu":"pet_vault";
        String version=id.equals("jei")?"15.56.0.205":id.equals("slu")?"9982.3.1.20.1":"1.8.0";
        return mods.getMods().stream().anyMatch(m->m.getModId().equals(id)&&m.getVersion().toString().equals(version));}
    public void acceptTargets(Set<String> mine,Set<String> other){}
    public List<String> getMixins(){return null;}
    public void preApply(String target,ClassNode node,String mixin,IMixinInfo info){}
    public void postApply(String target,ClassNode node,String mixin,IMixinInfo info){}
}
