package br.com.drakomanico.core.client;

import java.lang.reflect.Method;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** Optional public Epic Fight reads, sampled on the client tick, never on the render path. */
public final class CombatHudBridge {
    private static boolean checked,failed;
    private static Class<?> patchClass;
    private static Method patch,stamina,maxStamina,battle;
    public static float value=-1,max;
    public static boolean fighting;
    private CombatHudBridge(){}
    public static void tick(){
        var player=Minecraft.getInstance().player;
        value=-1;max=0;fighting=false;if(player==null||failed)return;
        if(!checked){checked=true;try{
            patchClass=Class.forName("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch");
            patch=Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities").getMethod("getEntityPatch",Entity.class,Class.class);
            stamina=patchClass.getMethod("getStamina");maxStamina=patchClass.getMethod("getMaxStamina");battle=patchClass.getMethod("isEpicFightMode");
        }catch(ReflectiveOperationException|LinkageError e){failed=true;return;}}
        try{Object p=patch.invoke(null,player,patchClass);if(p!=null){value=((Number)stamina.invoke(p)).floatValue();max=((Number)maxStamina.invoke(p)).floatValue();fighting=(boolean)battle.invoke(p);}}
        catch(ReflectiveOperationException|RuntimeException e){failed=true;DrakomanicoCore.LOGGER.warn("DRAKO stamina adapter disabled; native overlay retained: {}",e.toString());}
    }
    public static boolean available(){return value>=0&&max>0;}
}
