package br.com.drakomanico.core.starter;
import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.profile.ProfileStore;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Persistent server-owned spectator hold. Logout restores the mode and keeps a resumable record. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class IntroService {
    public static final String KEY="drakomanico_introduction_v1";
    private IntroService(){}
    private static boolean valid(CompoundTag t){
        if(t.getInt("schema")!=1||!t.contains("mode",Tag.TAG_INT)||t.getInt("mode")<0||t.getInt("mode")>2||ResourceLocation.tryParse(t.getString("dimension"))==null)return false;
        for(String key:new String[]{"x","y","z"})if(!t.contains(key,Tag.TAG_DOUBLE)||!Double.isFinite(t.getDouble(key)))return false;
        return Math.abs(t.getDouble("x"))<=30000000&&Math.abs(t.getDouble("z"))<=30000000&&Math.abs(t.getDouble("y"))<=2048&&Float.isFinite(t.getFloat("yaw"))&&Float.isFinite(t.getFloat("pitch"));
    }
    private static CompoundTag state(ServerPlayer p){return p.getPersistentData().getCompound(KEY);}
    public static boolean pending(ServerPlayer p){return p.getPersistentData().contains(KEY,Tag.TAG_COMPOUND)&&valid(state(p))&&state(p).hasUUID("owner")&&state(p).getUUID("owner").equals(p.getUUID());}
    public static boolean active(ServerPlayer p){return pending(p)&&state(p).getBoolean("active");}
    public static boolean named(ServerPlayer p){return pending(p)&&state(p).getBoolean("named");}
    public static void begin(ServerPlayer p){
        if(!p.server.isSameThread())throw new IllegalStateException("Introdução exige servidor");
        if(active(p)){IntroNetwork.sync(p,"");return;}
        if(p.getPersistentData().contains(KEY)&&!pending(p)){IntroNetwork.sync(p,"Registro de entrada protegido; procure um responsável.");return;}
        if(!pending(p)){
            if(!p.isAlive()||p.isSpectator()||!StarterService.status(p).available()||ProfileStore.get(p.server).getOrCreate(p.getUUID(),p.getGameProfile().getName()).xp()!=0){IntroNetwork.sync(p,"");return;}
            var t=new CompoundTag();t.putInt("schema",1);t.putUUID("owner",p.getUUID());t.putInt("mode",p.gameMode.getGameModeForPlayer().getId());t.putString("dimension",p.serverLevel().dimension().location().toString());t.putDouble("x",p.getX());t.putDouble("y",p.getY());t.putDouble("z",p.getZ());t.putFloat("yaw",p.getYRot());t.putFloat("pitch",p.getXRot());t.putBoolean("flying",p.getAbilities().flying);if(!valid(t)){IntroNetwork.sync(p,"Posição indisponível para a introdução.");return;}p.getPersistentData().put(KEY,t);
        }
        state(p).putBoolean("active",true);p.setGameMode(GameType.SPECTATOR);hold(p);p.server.getPlayerList().saveAll();IntroNetwork.sync(p,"");
    }
    public static void confirmName(ServerPlayer p){if(active(p)){state(p).putBoolean("named",true);IntroNetwork.sync(p,"");}}
    public static boolean finish(ServerPlayer p){
        if(!active(p)) {IntroNetwork.sync(p,"");return false;}
        if(!named(p)||!StarterService.status(p).claimed()){IntroNetwork.sync(p,"Salve seu nome e receba o kit antes de começar.");return false;}
        restore(p);p.getPersistentData().remove(KEY);p.server.getPlayerList().saveAll();IntroNetwork.sync(p,"");return true;
    }
    private static void hold(ServerPlayer p){
        var t=state(p);var level=p.server.getLevel(ResourceKey.create(Registries.DIMENSION,new ResourceLocation(t.getString("dimension"))));
        if(level!=null&&(p.serverLevel()!=level||p.position().distanceToSqr(new Vec3(t.getDouble("x"),t.getDouble("y"),t.getDouble("z")))>.0001))p.teleportTo(level,t.getDouble("x"),t.getDouble("y"),t.getDouble("z"),t.getFloat("yaw"),t.getFloat("pitch"));
        p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;if(p.getCamera()!=p)p.setCamera(p);
    }
    private static void restore(ServerPlayer p){hold(p);var t=state(p);p.setGameMode(GameType.byId(t.getInt("mode")));p.getAbilities().flying=t.getBoolean("flying")&&p.getAbilities().mayfly;p.onUpdateAbilities();t.putBoolean("active",false);}
    public static void suspend(ServerPlayer p){if(active(p))restore(p);}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase==TickEvent.Phase.END&&e.player instanceof ServerPlayer p&&active(p)){if(!p.isSpectator())p.setGameMode(GameType.SPECTATOR);hold(p);}}
    @SubscribeEvent public static void damage(LivingAttackEvent e){if(e.getEntity() instanceof ServerPlayer p&&active(p)||e.getSource().getEntity() instanceof ServerPlayer attacker&&active(attacker))e.setCanceled(true);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)suspend(p);}
    @SubscribeEvent public static void clone(PlayerEvent.Clone e){if(e.getOriginal().getPersistentData().contains(KEY,Tag.TAG_COMPOUND)){var copy=e.getOriginal().getPersistentData().getCompound(KEY).copy();copy.putBoolean("active",false);e.getEntity().getPersistentData().put(KEY,copy);}}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p&&pending(p))begin(p);}
    @SubscribeEvent public static void stopping(ServerStoppingEvent e){for(var p:e.getServer().getPlayerList().getPlayers())suspend(p);}
}
