package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.companions.*;
import br.com.drakomanico.core.inventory.CuriosSlots;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Fixed native widget scenes, opt-in and restricted to one disposable client/world. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class CompanionReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.companions.review");
    private static int ticks,at;private static String last="",pending="",inventory="",curioKey="";private static ItemStack curio=ItemStack.EMPTY;private static UUID pet;
    private static boolean allowed(Minecraft mc){var s=mc.getSingleplayerServer();return ENABLED&&mc.player!=null&&s!=null&&mc.gameDirectory.toPath().getFileName().toString().equals("companions-review-client")&&s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-COMPANIONS-030");}
    private static String key(CuriosSlots.Entry e){return e.id()+":"+e.index();}
    private static void write(Minecraft mc,String name,Object data)throws Exception{Files.writeString(mc.gameDirectory.toPath().resolve("companions-"+name+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(data));}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){var mc=Minecraft.getInstance();if(event.phase!=TickEvent.Phase.END||!allowed(mc)||++ticks%20!=0)return;
        try{var f=mc.gameDirectory.toPath().resolve("companions-scene.txt");if(!Files.exists(f))return;String cmd=Files.readString(f).trim();if(cmd.equals(last)||!Set.of("prepare","feed","invoke","recall","defeated","recover","evolve","favorite","model","quit").contains(cmd))return;last=cmd;var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
            if(cmd.equals("prepare")){server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);if(!PetVaultRoster.read(p).entries().isEmpty())throw new IllegalStateException("New disposable roster required");inventory=p.getInventory().save(new ListTag()).toString();
                var necklace=new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("pet_vault","pet_necklace")));var target=CuriosSlots.create(p).stream().filter(s->s.id().equals("necklace")&&s.slot().mayPlace(necklace)).findFirst().orElseThrow();curioKey=key(target);curio=target.slot().getItem().copy();target.slot().set(necklace);p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,necklace.copy());
                var wolf=EntityType.WOLF.create(p.serverLevel());wolf.setTame(true);wolf.setOwnerUUID(id);wolf.setCustomName(net.minecraft.network.chat.Component.literal("Brasa"));wolf.setNoAi(true);wolf.setHealth(10);wolf.moveTo(p.getX()+2,p.getY(),p.getZ(),0,0);p.serverLevel().addFreshEntity(wolf);CompanionGameTests.interact(p,wolf);
                var horse=EntityType.HORSE.create(p.serverLevel());horse.setTamed(true);horse.setOwnerUUID(id);horse.setCustomName(net.minecraft.network.chat.Component.literal("Vento"));horse.setNoAi(true);horse.moveTo(p.getX()+3,p.getY(),p.getZ(),0,0);p.serverLevel().addFreshEntity(horse);CompanionGameTests.interact(p,horse);
                var rows=PetVaultRoster.read(p).entries();for(var e:rows)CompanionService.operate(p,1,e.id());pet=rows.stream().filter(e->e.type().equals("minecraft:wolf")).findFirst().orElseThrow().id();CompanionJournal.get(server).put(id,pet,new CompanionJournal.Entry(50,700,500,300,0,false));p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(Items.COOKED_BEEF,8));p.inventoryMenu.broadcastChanges();mc.execute(()->{mc.setScreen(new BestiaryScreen());pending=cmd;at=ticks+100;});
            }catch(Exception ex){DrakomanicoCore.LOGGER.error("COMPANION REVIEW prepare failed",ex);}});return;}
            if(cmd.equals("quit")){if(inventory.isEmpty())throw new IllegalStateException("Missing baseline");server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);p.closeContainer();p.getInventory().load(TagParser.parseTag("{Items:"+inventory+"}").getList("Items",Tag.TAG_COMPOUND));for(var s:CuriosSlots.create(p))if(key(s).equals(curioKey))s.slot().set(curio.copy());p.inventoryMenu.broadcastChanges();write(mc,"restored",Map.of("beforeInventory",inventory,"afterInventory",p.getInventory().save(new ListTag()).toString(),"curioRestored",CuriosSlots.create(p).stream().filter(s->key(s).equals(curioKey)).allMatch(s->ItemStack.matches(s.slot().getItem(),curio))));mc.execute(mc::stop);}catch(Exception ex){DrakomanicoCore.LOGGER.error("COMPANION REVIEW restore failed",ex);}});return;}
            if(cmd.equals("defeated")){server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);var storage=Class.forName("net.creativity0.petvault.PetVaultServices").getField("STORAGE").get(null);var api=Class.forName("net.creativity0.petvault.platform.PlatformStorage");var get=api.getMethod("getPets",net.minecraft.world.entity.player.Player.class);var rows=new ArrayList<Object>((List<?>)get.invoke(storage,p));for(int i=0;i<rows.size();i++){var row=rows.get(i);if(pet.equals(row.getClass().getMethod("vaultId").invoke(row))){var nbt=row.getClass().getMethod("entityData").invoke(row);rows.set(i,row.getClass().getMethod("withDead",long.class,CompoundTag.class).invoke(row,System.currentTimeMillis(),nbt));}}api.getMethod("setPets",net.minecraft.world.entity.player.Player.class,List.class).invoke(storage,p,rows);p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(Items.COOKED_BEEF,8));p.inventoryMenu.broadcastChanges();mc.execute(()->{pending=cmd;at=ticks+80;});}catch(Exception ex){DrakomanicoCore.LOGGER.error("COMPANION REVIEW defeated failed",ex);}});return;}
            String label=switch(cmd){case "feed"->"ALIMENTAR (1)";case "recover"->"RECUPERAR (4)";case "invoke"->"INVOCAR";case "recall"->"RECOLHER";case "evolve"->"AVANÇAR";case "favorite"->"FAVORITO";default->"Modelo";};
            boolean pressed=false;for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();pressed=true;break;}if(!pressed)throw new IllegalStateException("Unavailable native widget: "+label);pending=cmd;at=ticks+100;
        }catch(Exception ex){DrakomanicoCore.LOGGER.error("COMPANION REVIEW failed",ex);}
    }
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent event){var mc=Minecraft.getInstance();if(event.phase!=TickEvent.Phase.END||!allowed(mc)||pending.isEmpty()||ticks<at)return;String label=pending;pending="";
        Screenshot.grab(mc.gameDirectory,"companions-"+label+".png",mc.getMainRenderTarget(),c->{});var server=mc.getSingleplayerServer();var id=mc.player.getUUID();var buttons=new ArrayList<String>();if(mc.screen!=null)for(var child:mc.screen.children())if(child instanceof Button b&&b.visible)buttons.add(b.getMessage().getString()+":"+b.active);
        server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);var state=CompanionService.operate(p,0,null);write(mc,label,Map.of("scene",label,"screen",mc.screen==null?"GAME":mc.screen.getClass().getSimpleName(),"handCount",p.getMainHandItem().getCount(),"pet",pet.toString(),"rows",state.roster().entries(),"loadout",state.loadout(),"buttons",buttons));}catch(Exception ex){DrakomanicoCore.LOGGER.error("COMPANION REVIEW evidence failed",ex);}});
    }
    private CompanionReview(){}
}
