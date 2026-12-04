package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.inventory.CombatEquipment;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.nbt.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.network.EpicFightNetworkManager;
import yesman.epicfight.network.server.SPAddLearnedSkill;

/** Exact disposable world only. Native widgets, native learning sync, no OS input. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class MartialReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.martial.review");
    private static String last="",pending="";private static int ticks,at;private static ListTag inventory;private static CompoundTag skills;private static GameType mode;
    private static boolean allowed(Minecraft mc){var s=mc.getSingleplayerServer();return ENABLED&&s!=null&&mc.player!=null&&mc.gameDirectory.toPath().getFileName().toString().equals("martial-integration-review-client")&&s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-MARTIAL-033");}
    private static PlayerPatch<?> patch(net.minecraft.world.entity.player.Player p){return (PlayerPatch<?>)p.getCapability(EpicFightCapabilities.CAPABILITY_ENTITY).orElseThrow(()->new IllegalStateException("Missing patch"));}
    private static void write(Minecraft mc,String label,Object data)throws Exception{Files.writeString(mc.gameDirectory.toPath().resolve("martial-"+label+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(data));}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){var mc=Minecraft.getInstance();if(e.phase!=TickEvent.Phase.END||!allowed(mc)||++ticks%20!=0)return;
        try{var file=mc.gameDirectory.toPath().resolve("martial-scene.txt");if(!Files.exists(file))return;String cmd=Files.readString(file).trim();if(cmd.equals(last)||!Set.of("prepare","arts","equip","quit").contains(cmd))return;last=cmd;var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
            if(cmd.equals("prepare")){server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);var cap=patch(p).getSkillCapability();inventory=p.getInventory().save(new ListTag());skills=cap.serialize().copy();mode=p.gameMode.getGameModeForPlayer();p.setGameMode(GameType.SURVIVAL);var glove=new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("ef_weapon_extended:iron_knuckles")));p.setItemInHand(InteractionHand.MAIN_HAND,glove);p.inventoryMenu.broadcastChanges();var ids=new ArrayList<String>();for(String name:List.of("BOXING","TAEKWONDO")){var skill=(yesman.epicfight.skill.Skill)Class.forName("zenitharts.ZenithSkills").getField(name).get(null);cap.addLearnedSkill(skill);ids.add(skill.getRegistryName().toString());}EpicFightNetworkManager.sendToPlayer(new SPAddLearnedSkill(ids.toArray(String[]::new)),p);mc.execute(()->{mc.setScreen(new LegacyHubScreen(2));pending=cmd;at=ticks+80;});}catch(Exception ex){DrakomanicoCore.LOGGER.error("MARTIAL REVIEW prepare failed",ex);}});return;}
            if(cmd.equals("quit")){if(inventory==null||skills==null)throw new IllegalStateException("Not prepared");server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);p.getInventory().load(inventory);p.inventoryMenu.broadcastChanges();var cap=patch(p).getSkillCapability();cap.clearContainersAndLearnedSkills(false);for(var slot:cap.skillContainers)if(slot!=null)slot.setSkill(null);cap.deserialize(skills);p.setGameMode(mode);write(mc,"restored",Map.of("beforeInventory",inventory.toString(),"afterInventory",p.getInventory().save(new ListTag()).toString(),"beforeSkills",skills.toString(),"afterSkills",cap.serialize().toString()));mc.execute(mc::stop);}catch(Exception ex){DrakomanicoCore.LOGGER.error("MARTIAL REVIEW restore failed",ex);}});return;}
            String label=cmd.equals("arts")?"ARTES MARCIAIS":"EQUIPAR";boolean pressed=false;for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();pressed=true;break;}if(!pressed)throw new IllegalStateException("Unavailable widget "+label);pending=cmd;at=ticks+80;
        }catch(Exception ex){DrakomanicoCore.LOGGER.error("MARTIAL REVIEW failed",ex);}
    }
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){var mc=Minecraft.getInstance();if(e.phase!=TickEvent.Phase.END||!allowed(mc)||pending.isEmpty()||ticks<at)return;String label=pending;pending="";Screenshot.grab(mc.gameDirectory,"martial-"+label+".png",mc.getMainRenderTarget(),c->{});var client=patch(mc.player);var item=mc.player.getMainHandItem();var clientRefs=item.getCapability(EpicFightCapabilities.CAPABILITY_ITEM).orElseThrow(()->new IllegalStateException()).getAutoAttackMotion(client).stream().map(a->a.registryName().toString()).toList();mc.getSingleplayerServer().execute(()->{try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());var pp=patch(p);var refs=p.getMainHandItem().getCapability(EpicFightCapabilities.CAPABILITY_ITEM).orElseThrow(()->new IllegalStateException()).getAutoAttackMotion(pp).stream().map(a->a.registryName().toString()).toList();write(mc,label,Map.of("screen",mc.screen.getClass().getSimpleName(),"clientCombo",clientRefs,"serverCombo",refs,"notice",ClientState.hubNotice,"skills",pp.getSkillCapability().serialize().toString(),"inventory",p.getInventory().save(new ListTag()).toString()));}catch(Exception ex){DrakomanicoCore.LOGGER.error("MARTIAL REVIEW evidence failed",ex);}});}
    private MartialReview(){}
}

