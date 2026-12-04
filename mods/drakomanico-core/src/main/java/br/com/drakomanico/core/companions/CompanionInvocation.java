package br.com.drakomanico.core.companions;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import br.com.drakomanico.core.profile.ProfileStore;
/** All native direct/radial requests reach the guarded overload; recall is always allowed. */
public final class CompanionInvocation {
    private static java.lang.reflect.Method toggle;
    private static java.lang.reflect.Method equipped,unequipped;private static java.lang.reflect.Field config;private static boolean resolved;
    private static boolean locket(ServerPlayer p){
        try{
            if(!resolved){config=Class.forName("net.creativity0.petvault.PetVaultServices").getField("CONFIG");unequipped=Class.forName("net.creativity0.petvault.platform.PlatformConfig").getMethod("allowUnequippedLocket");if(net.minecraftforge.fml.ModList.get().isLoaded("curios"))equipped=Class.forName("net.creativity0.petvault.compat.CuriosCompat").getMethod("hasLocketEquipped",net.minecraft.world.entity.player.Player.class);resolved=true;}
            if(equipped!=null&&Boolean.TRUE.equals(equipped.invoke(null,p)))return true;
            if(equipped!=null&&!Boolean.TRUE.equals(unequipped.invoke(config.get(null))))return false;
            var item=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("pet_vault","pet_necklace"));
            if(item!=null)for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(item))return true;return false;
        }catch(ReflectiveOperationException error){return false;}
    }
    public static void toggle(ServerPlayer p,UUID id){
        if(!p.server.isSameThread())throw new IllegalStateException("Invocação exige servidor");
        if(PetVaultRoster.read(p).entries().stream().noneMatch(e->e.id().equals(id)))throw new IllegalArgumentException("Companheiro não pertence à sua coleção");
        try{if(toggle==null)toggle=Class.forName("net.creativity0.petvault.logic.PetToggleLogic").getMethod("handleByVaultId",ServerPlayer.class,Optional.class,boolean.class,boolean.class);toggle.invoke(null,p,Optional.of(id),false,false);}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Invocação nativa indisponível",ex);}
    }
    public static boolean allow(int index,ServerPlayer p){
        if(index<0)return true;
        try{
            var roster=PetVaultRoster.read(p).entries();if(index>=roster.size())return true;var e=roster.get(index);if(e.summoned())return true;
            if(!locket(p)){p.displayClientMessage(Component.literal("Equipe o Medalhão do Guardião em Curios"),true);return false;}
            if(e.type().startsWith("saintsdragons:")&&p.serverLevel().dimension().location().toString().equals("drakomanico_core:ruptura_carmesim")){p.displayClientMessage(Component.literal("Invocação de dragões bloqueada nesta Ruptura"),true);return false;}
            var profile=ProfileStore.get(p.server).getOrCreate(p.getUUID(),p.getGameProfile().getName());var row=CompanionSelectionStore.get(p.server).find(p.getUUID(),profile.id());
            String reason=denied(e,row,roster);
            if(!reason.isEmpty()){p.displayClientMessage(Component.literal(reason),true);return false;}return true;
        }catch(RuntimeException ex){p.displayClientMessage(Component.literal("Invocação suspensa; dados preservados"),true);return false;}
    }
    public static String denied(CompanionEntry e,CompanionLoadout row,List<CompanionEntry> all){
        if(!e.selectable())return "Companheiro indisponível";
        if(e.kind()==CompanionRules.Kind.PET&&e.hunger()==0)return "Alimente o pet pelo Bestiário";
        UUID selected=e.kind()==CompanionRules.Kind.PET?row.pet():row.mount();if(!e.id().equals(selected))return "Equipe este vínculo no Bestiário antes de invocar";
        if(all.stream().anyMatch(other->other.summoned()&&other.kind()==e.kind()&&!other.id().equals(e.id())))return "Recolha o companheiro da mesma categoria primeiro";
        return "";
    }
}
