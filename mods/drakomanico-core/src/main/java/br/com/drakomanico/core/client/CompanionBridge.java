package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.companions.CompanionRules;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/** Optional, exact-version adapter to exposed Pet Vault 1.8.0 members (not a promised stable API).
 * Reads its synchronized client model; writes, summons, cooldowns and storage remain with Pet Vault.
 * No third-party classes or assets are embedded and no fields are made accessible. */
public final class CompanionBridge {
    public record Entry(UUID id,String type,String name,boolean summoned,boolean dead,boolean lost,float health,float maximum){
        public CompanionRules.Kind kind(){return CompanionRules.kind(type);}
        public String state(){return CompanionRules.state(lost,dead,summoned);}
    }
    private static Field pets,capacity,config;
    private static Method id,type,name,summoned,dead,lost,health,maximum,unequipped,equipped,resetPets,resetCooldowns;
    private static Constructor<?> radial;
    private static boolean checked,ready;
    private static String problem="Pet Vault ausente";
    private CompanionBridge(){}
    private static void resolve(){
        if(checked)return;checked=true;
        var container=ModList.get().getModContainerById("pet_vault");if(container.isEmpty())return;
        String version=container.get().getModInfo().getVersion().toString();
        if(!version.equals("1.8.0")){problem="Adaptador requer Pet Vault 1.8.0";return;}
        try{
            Class<?> data=Class.forName("net.creativity0.petvault.ClientPetData"),entry=Class.forName("net.creativity0.petvault.attachment.PetEntry");
            pets=data.getField("pets");capacity=data.getField("maxPets");
            resetPets=data.getMethod("updatePets",List.class,int.class);resetCooldowns=data.getMethod("updateCooldowns",Map.class);
            id=entry.getMethod("vaultId");type=entry.getMethod("entityType");name=entry.getMethod("displayName");
            summoned=entry.getMethod("summoned");dead=entry.getMethod("dead");lost=entry.getMethod("lost");health=entry.getMethod("storedHealth");maximum=entry.getMethod("maxHealth");
            config=Class.forName("net.creativity0.petvault.PetVaultServices").getField("CONFIG");
            unequipped=Class.forName("net.creativity0.petvault.platform.PlatformConfig").getMethod("allowUnequippedLocket");
            if(ModList.get().isLoaded("curios"))equipped=Class.forName("net.creativity0.petvault.compat.CuriosCompat").getMethod("hasLocketEquipped",Player.class);
            radial=Class.forName("net.creativity0.petvault.screen.ForgeRadialMenuScreen").getConstructor();
            ready=true;problem="";
        }catch(ReflectiveOperationException|LinkageError ex){fail(ex);}
    }
    private static void fail(Throwable ex){ready=false;problem="Integração indisponível";DrakomanicoCore.LOGGER.warn("DRAKO BESTIARY: optional adapter disabled: {}",ex.toString());}
    public static String problem(){resolve();return problem;}
    public static boolean available(){resolve();return ready;}
    public static int capacity(){resolve();try{return ready?Math.max(0,Math.min(1024,capacity.getInt(null))):0;}catch(ReflectiveOperationException ex){fail(ex);return 0;}}
    public static List<Entry> snapshot(){
        resolve();if(!ready||Minecraft.getInstance().player==null||Minecraft.getInstance().level==null)return List.of();
        try{
            var result=new ArrayList<Entry>();var source=(List<?>)pets.get(null);
            if(source==null)return List.of();
            for(Object e:source){if(result.size()>=1024)break;
                result.add(new Entry((UUID)id.invoke(e),type.invoke(e).toString(),CompanionRules.clean((String)name.invoke(e),48),
                    (boolean)summoned.invoke(e),(boolean)dead.invoke(e),(boolean)lost.invoke(e),((Number)health.invoke(e)).floatValue(),((Number)maximum.invoke(e)).floatValue()));
            }return List.copyOf(result);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){fail(ex);return List.of();}
    }
    /** Clear only the local display cache on disconnect; never writes server collection data. */
    public static void clear(){
        resolve();if(!ready)return;
        try{resetPets.invoke(null,List.of(),0);resetCooldowns.invoke(null,Map.of());}
        catch(ReflectiveOperationException|LinkageError ex){fail(ex);}
    }
    public static boolean canManage(){
        resolve();var p=Minecraft.getInstance().player;if(!ready||p==null)return false;
        try{
            if(equipped!=null&&Boolean.TRUE.equals(equipped.invoke(null,p)))return true;
            if(!Boolean.TRUE.equals(unequipped.invoke(config.get(null)))&&equipped!=null)return false;
            var locket=ForgeRegistries.ITEMS.getValue(new ResourceLocation("pet_vault","pet_necklace"));
            if(locket==null)return false;
            for(int slot=0;slot<p.getInventory().getContainerSize();slot++)if(p.getInventory().getItem(slot).is(locket))return true;
            return false;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){fail(ex);return false;}
    }
    public static boolean openNative(){
        if(!canManage())return false;
        try{Minecraft.getInstance().setScreen((Screen)radial.newInstance());return true;}
        catch(ReflectiveOperationException|LinkageError ex){fail(ex);return false;}
    }
}
