package br.com.drakomanico.core.inventory;

import java.util.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.common.util.LazyOptional;

/** Optional adapter: native CurioSlot owns equip predicates and removal rules. */
public final class CuriosSlots {
    public record Entry(String id,int index,Slot slot){}
    private static boolean checked;
    private static java.lang.reflect.Method inventory,curios,stacks,renders,visible;
    private static java.lang.reflect.Constructor<?> constructor;
    private CuriosSlots(){}
    private static void resolve() throws ReflectiveOperationException {
        if(checked)return;checked=true;
        inventory=Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosInventory",LivingEntity.class);
        curios=Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("getCurios");
        var handler=Class.forName("top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler");
        stacks=handler.getMethod("getStacks");renders=handler.getMethod("getRenders");visible=handler.getMethod("isVisible");
        constructor=Arrays.stream(Class.forName("top.theillusivec4.curios.common.inventory.CurioSlot").getConstructors()).filter(c->c.getParameterCount()==8).findFirst().orElseThrow();
    }
    public static List<Entry> create(Player player){
        var result=new ArrayList<Entry>();
        try{
            resolve();if(inventory==null)return result;
            Object cap=((LazyOptional<?>)inventory.invoke(null,player)).orElse(null);if(cap==null)return result;
            @SuppressWarnings("unchecked") var map=new TreeMap<>((Map<String,Object>)curios.invoke(cap));
            for(var e:map.entrySet()){
                Object h=e.getValue();if(!Boolean.TRUE.equals(visible.invoke(h)))continue;
                var items=(net.minecraftforge.items.IItemHandler)stacks.invoke(h);
                for(int i=0;i<items.getSlots() && result.size()<128;i++){
                    var slot=(Slot)constructor.newInstance(player,items,i,e.getKey(),24+(result.size()%12)*48,306+((result.size()%24)/12)*24,renders.invoke(h),false);
                    result.add(new Entry(e.getKey(),i,slot));
                }
            }
        }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){
            if(!result.isEmpty())throw new IllegalStateException("Curios layout incomplete",ex);
            inventory=null;
        }
        return List.copyOf(result);
    }
}


