package br.com.drakomanico.core.client;
import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.inventory.CuriosSlots;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.nio.file.*;
import java.util.*;

/** Opt-in named lab; temporary native mod data, restored before normal save/exit. No OS inputs. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class ArcanaReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.arcana.review");private static int tick,at;private static String last="",pending="",beforeInventory="",beforeCurios="",curioKey="";private static ItemStack originalHand=ItemStack.EMPTY,originalCurio=ItemStack.EMPTY;private static boolean seeded;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(!mc.gameDirectory.toPath().getFileName().toString().equals("arcana-review-client")||server==null||mc.player==null||!server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-ARCANA-025"))return;
        if(++tick%20!=0)return;
        try{
            var path=mc.gameDirectory.toPath().resolve("arcana-scene.txt");if(!Files.isRegularFile(path))return;String cmd=Files.readString(path).trim();
            if(cmd.equals(last)||!cmd.matches("(magic-empty|relics|seed|magic|next|select|relic-first|relic-next|restore):[23]|quit"))return;last=cmd;
            if(cmd.equals("quit")){
                var id=mc.player.getUUID();server.execute(()->{try{var p=server.getPlayerList().getPlayer(id);if(p==null)throw new IllegalStateException("Missing fixture owner");if(seeded){p.setItemInHand(InteractionHand.MAIN_HAND,originalHand.copy());for(var slot:CuriosSlots.create(p))if(key(slot).equals(curioKey))slot.slot().set(originalCurio.copy());p.inventoryMenu.broadcastChanges();}
                    Files.writeString(mc.gameDirectory.toPath().resolve("arcana-restored.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(Map.of("beforeInventory",beforeInventory,"afterInventory",p.getInventory().save(new ListTag()).toString(),"beforeCurios",beforeCurios,"afterCurios",curios(p),"seeded",seeded)));mc.execute(mc::stop);
                }catch(Exception ex){DrakomanicoCore.LOGGER.error("ARCANA REVIEW restore failed",ex);}});return;
            }
            mc.options.guiScale().set(Integer.parseInt(cmd.substring(cmd.length()-1)));mc.resizeDisplay();String scene=cmd.split(":")[0];
            if(scene.equals("restore")){if(!seeded)throw new IllegalStateException("No temporary fixture to restore");var id=mc.player.getUUID();server.execute(()->{var p=server.getPlayerList().getPlayer(id);if(p==null)return;p.setItemInHand(InteractionHand.MAIN_HAND,originalHand.copy());for(var slot:CuriosSlots.create(p))if(key(slot).equals(curioKey))slot.slot().set(originalCurio.copy());p.inventoryMenu.broadcastChanges();mc.execute(()->{mc.setScreen(new LegacyHubScreen(3));pending=cmd.replace(':','-');at=tick+100;});});return;}
            if(scene.equals("seed")){
                var id=mc.player.getUUID();server.execute(()->{try{
                    if(seeded)throw new IllegalStateException("Fixture already seeded");var p=server.getPlayerList().getPlayer(id);if(p==null)throw new IllegalStateException("Missing fixture owner");
                    beforeInventory=p.getInventory().save(new ListTag()).toString();beforeCurios=curios(p);originalHand=p.getMainHandItem().copy();
                    var book=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks","diamond_spell_book")));if(book.isEmpty())throw new IllegalStateException("Missing actual book");book.setHoverName(net.minecraft.network.chat.Component.literal("Grimório do Laboratório"));
                    var containerClass=Class.forName("io.redspace.ironsspellbooks.capabilities.magic.SpellContainer");Object container=containerClass.getConstructor(int.class,boolean.class,boolean.class).newInstance(8,true,false);
                    var registry=Class.forName("io.redspace.ironsspellbooks.api.registry.SpellRegistry");var spellClass=Class.forName("io.redspace.ironsspellbooks.api.spells.AbstractSpell");
                    for(String spell:List.of("firebolt","heal","magic_missile","ice_block","lightning_bolt","poison_splash","gust","blood_slash")){
                        Object value=registry.getMethod("getSpell",String.class).invoke(null,"irons_spellbooks:"+spell);boolean added=(boolean)containerClass.getMethod("addSpell",spellClass,int.class,boolean.class,ItemStack.class).invoke(container,value,1,false,book);if(!added)throw new IllegalStateException("Spell not accepted: "+spell);
                    }
                    // Prepare/validate first, mutate this disposable owner only after the book is complete.
                    var necklace=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("pet_vault","pet_necklace")));var slots=CuriosSlots.create(p);var target=slots.stream().filter(s->s.id().equals("necklace")&&s.slot().mayPlace(necklace)).findFirst().orElseThrow();curioKey=key(target);originalCurio=target.slot().getItem().copy();
                    seeded=true;p.setItemInHand(InteractionHand.MAIN_HAND,book);target.slot().set(necklace);p.inventoryMenu.broadcastChanges();
                    mc.execute(()->{mc.setScreen(new LegacyHubScreen(3));pending=cmd.replace(':','-');at=tick+100;});
                }catch(Exception ex){DrakomanicoCore.LOGGER.error("ARCANA REVIEW seed failed",ex);}});return;
            }
            if(scene.equals("relic-first")){for(int i=0;i<24;i++){boolean more=false;for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals("<")){b.onPress();more=true;break;}if(!more)break;}}
            else if(scene.equals("next")||scene.equals("relic-next")){press(mc,">");}
            else if(scene.equals("select")){press(mc,"SELECIONAR MAGIA");}
            else mc.setScreen(new LegacyHubScreen(scene.equals("relics")?4:3));
            pending=cmd.replace(':','-');at=tick+60;
        }catch(Exception ex){DrakomanicoCore.LOGGER.warn("ARCANA REVIEW failed",ex);}
    }
    private static String key(CuriosSlots.Entry e){return e.id()+":"+e.index();}
    private static String curios(net.minecraft.world.entity.player.Player p){var result=new TreeMap<String,String>();for(var e:CuriosSlots.create(p))result.put(key(e),e.slot().getItem().save(new CompoundTag()).toString());return new com.google.gson.Gson().toJson(result);}
    private static void press(Minecraft mc,String label){for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();return;}throw new IllegalStateException("Unavailable native button: "+label);}
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END||pending.isEmpty()||tick<at)return;var mc=Minecraft.getInstance();String label=pending;pending="";
        Screenshot.grab(mc.gameDirectory,"arcana-"+label+".png",mc.getMainRenderTarget(),m->DrakomanicoCore.LOGGER.info("ARCANA REVIEW screenshot {}",label));
        var widgets=new ArrayList<Object>();for(var child:mc.screen.children())if(child instanceof AbstractWidget b&&b.visible)widgets.add(Map.of("label",b.getMessage().getString(),"x",b.getX(),"y",b.getY(),"width",b.getWidth(),"height",b.getHeight(),"active",b.active));
        var data=new ExternalHubData();data.refresh(3);var spells=data.spells.stream().map(s->Map.of("key",s.key(),"title",s.title(),"school",s.school(),"level",s.level(),"mana",s.mana(),"current",s.current(),"source",s.source())).toList();
        try{Files.writeString(mc.gameDirectory.toPath().resolve("arcana-"+label+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(Map.of("screen",mc.screen.getClass().getSimpleName(),"widgets",widgets,"spells",spells,"curios",curios(mc.player))));}catch(Exception ex){DrakomanicoCore.LOGGER.warn("Arcana evidence write failed",ex);}
    }
    private ArcanaReview(){}
}
