package br.com.drakomanico.core.companions;

import java.util.*;
import static br.com.drakomanico.core.companions.CompanionGameTests.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder("pet_vault")
@PrefixGameTestTemplate(false)
public final class CompanionRecoveryGameTests {
    @GameTest(template="pet_vault.empty",timeoutTicks=600)
    public void drako_food_wolf(GameTestHelper h){exercise(h,"minecraft:wolf",Items.COOKED_BEEF,false);}
    @GameTest(template="pet_vault.empty",timeoutTicks=600)
    public void drako_food_swem(GameTestHelper h){exercise(h,"swem:swem_horse",Items.WHEAT,false);}
    @GameTest(template="pet_vault.empty",timeoutTicks=600)
    public void drako_food_dragon(GameTestHelper h){exercise(h,"saintsdragons:raevyx",Items.COOKED_BEEF,false);}
    @GameTest(template="pet_vault.empty",timeoutTicks=600)
    public void drako_food_offline_owner(GameTestHelper h){exercise(h,"minecraft:wolf",Items.COOKED_BEEF,true);}
    private static Object storage(){try{return Class.forName("net.creativity0.petvault.PetVaultServices").getField("STORAGE").get(null);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
    private static void nativeCall(String method,ServerPlayer p){call("net.creativity0.petvault.logic.PetEventLogic",null,method,new Class<?>[]{net.minecraft.world.entity.player.Player.class},p);}
    private static Map<UUID,long[]> cooldowns(ServerPlayer p){
        @SuppressWarnings("unchecked")var source=(Map<UUID,long[]>)call("net.creativity0.petvault.platform.PlatformStorage",storage(),"getPetCooldowns",new Class<?>[]{net.minecraft.world.entity.player.Player.class},p);
        var copy=new HashMap<UUID,long[]>();source.forEach((id,times)->copy.put(id,times.clone()));return copy;
    }
    private static void exercise(GameTestHelper h,String type,Item meal,boolean offline){
        h.assertTrue(PetVaultRecovery.available()&&RecoveryPolicy.applied(),"Recovery bridge not installed");
        var owner=player(h.getLevel());var original=spawn(h,type,owner);
        h.runAfterDelay(3,()->{
            // Real Forge interaction event: checks the post-registration protection hook as well.
            MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(owner,InteractionHand.MAIN_HAND,original));
            h.assertTrue(pets(owner).size()==1,"Companion registration failed");h.assertTrue(PetVaultRoster.read(owner).reviveUnlocked(),"Core policy did not enable native preservation");
            var id=(UUID)field(pets(owner).get(0),"vaultId");CompanionService.operate(owner,1,id);
            h.runAfterDelay(50,()->{
                toggle(owner);
                h.runAfterDelay(2,()->{
                    var uuid=(Optional<?>)field(pets(owner).get(0),"entityId");var active=(LivingEntity)h.getLevel().getEntity((UUID)uuid.orElseThrow());h.assertTrue(active!=null,"Summon failed");
                    h.assertTrue(!active.getMainHandItem().isEmpty(),"Test equipment missing");active.setInvulnerable(false);
                    // Mock players have no login/socket. Exercise the native online callback with
                    // its explicit player-list argument; the offline case traverses real Forge damage.
                    if(offline)active.hurt(owner.damageSources().fellOutOfWorld(),Float.MAX_VALUE);
                    else {
                        active.setHealth(0);
                        RecoveryEvents.death(new net.minecraftforge.event.entity.living.LivingDeathEvent(active,owner.damageSources().fellOutOfWorld()));
                        call("net.creativity0.petvault.logic.PetEventLogic",null,"onLivingDeathBeforeDrops",new Class<?>[]{LivingEntity.class,List.class},active,List.of(owner));
                        active.discard();
                    }
                    if(offline){PetVaultRecovery.protectPlayer(owner);call("net.creativity0.petvault.logic.PetEventLogic",null,"onPlayerLogin",new Class<?>[]{ServerPlayer.class},owner);}
                    h.assertTrue(pets(owner).size()==1&&Boolean.TRUE.equals(field(pets(owner).get(0),"dead")),"Defeat permanently removed or failed to incapacitate the companion");
                    Object dead=pets(owner).get(0);var nbt=field(dead,"entityData");Object aged=call("net.creativity0.petvault.attachment.PetEntry",dead,"withDead",new Class<?>[]{long.class,net.minecraft.nbt.CompoundTag.class},System.currentTimeMillis()-900_000L,nbt);
                    call("net.creativity0.petvault.platform.PlatformStorage",storage(),"setPets",new Class<?>[]{net.minecraft.world.entity.player.Player.class,List.class},owner,List.of(aged));
                    nativeCall("onPlayerTick",owner);h.assertTrue(Boolean.TRUE.equals(field(pets(owner).get(0),"dead")),"Automatic timer bypassed food recovery");
                    var stranger=player(h.getLevel());stranger.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(meal,4));
                    boolean rejected=false;try{PetVaultRecovery.feed(stranger,id);}catch(IllegalArgumentException ex){rejected=true;}h.assertTrue(rejected&&stranger.getMainHandItem().getCount()==4,"Foreign owner charged or allowed");
                    owner.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK,8));rejected=false;try{PetVaultRecovery.feed(owner,id);}catch(IllegalArgumentException ex){rejected=true;}h.assertTrue(rejected&&owner.getMainHandItem().getCount()==8,"Wrong food consumed");
                    owner.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(meal,3));rejected=false;try{PetVaultRecovery.feed(owner,id);}catch(IllegalArgumentException ex){rejected=true;}h.assertTrue(rejected&&owner.getMainHandItem().getCount()==3,"Insufficient food consumed");
                    owner.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(meal,4));var before=cooldowns(owner);PetVaultRecovery.feed(owner,id);
                    var recovered=PetVaultRoster.read(owner).entries().get(0);h.assertTrue(!recovered.dead()&&recovered.health()>0&&recovered.health()<recovered.maximum(),"Recovery did not restore partial health");
                    h.assertTrue(owner.getMainHandItem().isEmpty(),"Recovery did not consume exactly four foods");h.assertTrue(recovered.id().equals(id),"Recovery changed logical identity");
                    var after=cooldowns(owner);h.assertTrue(before.size()==after.size()&&before.entrySet().stream().allMatch(e->Arrays.equals(e.getValue(),after.get(e.getKey()))),"Food reset native cooldowns");
                    call("net.creativity0.petvault.platform.PlatformStorage",storage(),"setHealingUnlocked",new Class<?>[]{net.minecraft.world.entity.player.Player.class,boolean.class},owner,true);
                    nativeCall("applyOneHealingTick",owner);h.assertTrue(PetVaultRoster.read(owner).entries().get(0).health()==recovered.health(),"Passive healing bypassed food cost");
                    h.runAfterDelay(50,()->{
                        toggle(owner);h.runAfterDelay(2,()->{
                            var next=(Optional<?>)field(pets(owner).get(0),"entityId");var live=(LivingEntity)h.getLevel().getEntity((UUID)next.orElseThrow());
                            h.assertTrue(live!=null&&live.getMainHandItem().is(Items.IRON_SWORD),"Gear lost after defeat/recovery");
                            h.assertTrue(Math.abs(live.getHealth()-recovered.health())<.01,"Summon healed for free");
                            h.runAfterDelay(50,()->{toggle(owner);h.runAfterDelay(2,()->{var end=PetVaultRoster.read(owner).entries().get(0);h.assertTrue(!end.summoned()&&Math.abs(end.health()-recovered.health())<.01,"Recall cycle healed or duplicated companion");h.succeed();});});
                        });
                    });
                });
            });
        });
    }
}
