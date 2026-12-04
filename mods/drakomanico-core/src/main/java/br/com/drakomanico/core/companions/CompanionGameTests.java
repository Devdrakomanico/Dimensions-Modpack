package br.com.drakomanico.core.companions;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** Explicit opt-in integration tests. Requires the three pinned candidates in a disposable server.
 * Uses Pet Vault's own test template namespace; no player/world fixture is created on normal startup. */
@GameTestHolder("pet_vault")
@PrefixGameTestTemplate(false)
public final class CompanionGameTests {
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_loadout_private_selection(GameTestHelper h){
        var owner=player(h.getLevel());var stranger=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",owner);var horse=spawn(h,"swem:swem_horse",owner);
        h.runAfterDelay(3,()->{
            interact(owner,wolf);interact(owner,horse);var roster=PetVaultRoster.read(owner);
            var pet=roster.entries().stream().filter(e->e.kind()==CompanionRules.Kind.PET).findFirst().orElseThrow();var mount=roster.entries().stream().filter(e->e.kind()==CompanionRules.Kind.MOUNT).findFirst().orElseThrow();
            CompanionService.operate(owner,1,pet.id());var state=CompanionService.operate(owner,1,mount.id());
            h.assertTrue(state.loadout().pet().equals(pet.id())&&state.loadout().mount().equals(mount.id()),"Pet and mount did not occupy separate selections");
            h.assertTrue(!state.character().equals(owner.getUUID()),"Selection used account UUID instead of character UUID");
            var foreign=CompanionNetwork.query(stranger,new CompanionNetwork.Request(1,pet.id(),0,0,""));
            h.assertTrue(foreign.available()&&foreign.entries().isEmpty()&&foreign.pet()==null&&foreign.mount()==null,"Another player's collection leaked");
            h.assertTrue(!foreign.notice().isBlank(),"Unauthorized selection was not rejected");
            var view=CompanionNetwork.query(owner,new CompanionNetwork.Request(0,null,1,0,""));
            h.assertTrue(view.entries().size()==1&&view.pet().id().equals(pet.id())&&view.mount().id().equals(mount.id()),"Filtered page lost equipped selections");
            h.assertTrue(!view.reviveUnlocked(),"Core granted a Soul Crystal unlock");h.succeed();
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=80)
    public void drako_loadout_roundtrip_and_clear(GameTestHelper h){
        var owner=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",owner);
        h.runAfterDelay(3,()->{
            interact(owner,wolf);var pet=PetVaultRoster.read(owner).entries().get(0);var state=CompanionService.operate(owner,1,pet.id());
            var restored=CompanionSelectionStore.load(CompanionSelectionStore.get(owner.server).save(new net.minecraft.nbt.CompoundTag()));
            h.assertTrue(restored.find(owner.getUUID(),state.character()).pet().equals(pet.id()),"Selection did not survive NBT serialization");
            CompanionService.operate(owner,2,null);h.assertTrue(PetVaultRoster.read(owner).entries().size()==1,"Clearing selection removed a creature");
            h.assertTrue(CompanionService.operate(owner,0,null).loadout().pet()==null,"Clear was not saved");h.succeed();
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=600)
    public void drako_wolf_round_trip(GameTestHelper h){roundTrip(h,"minecraft:wolf");}
    @GameTest(template="pet_vault.empty",timeoutTicks=600)
    public void drako_swem_round_trip(GameTestHelper h){roundTrip(h,"swem:swem_horse");}
    @GameTest(template="pet_vault.empty",timeoutTicks=600)
    public void drako_dragon_round_trip(GameTestHelper h){roundTrip(h,"saintsdragons:raevyx");}
    @GameTest(template="pet_vault.empty",timeoutTicks=80)
    public void drako_foreign_owner_rejected(GameTestHelper h){
        var owner=player(h.getLevel());var intruder=player(h.getLevel());
        var entity=spawn(h,"minecraft:wolf",owner);
        interact(intruder,entity);
        h.assertTrue(pets(intruder).isEmpty(),"A foreign player's creature entered the vault");
        h.assertTrue(!entity.isRemoved(),"Rejected registration removed the creature");
        h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=80)
    public void drako_owner_damage_protected(GameTestHelper h){
        var owner=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",owner);wolf.setInvulnerable(false);
        float before=wolf.getHealth();wolf.hurt(owner.damageSources().playerAttack(owner),2);
        h.assertTrue(wolf.getHealth()==before,"Attributed owner damage was not cancelled");
        var stranger=player(h.getLevel());wolf.hurt(stranger.damageSources().playerAttack(stranger),2);
        h.assertTrue(wolf.getHealth()<before,"Protection incorrectly granted invulnerability against strangers");h.succeed();
    }
    static ServerPlayer player(ServerLevel level){
        var id=UUID.randomUUID();var p=new ServerPlayer(level.getServer(),level,new GameProfile(id,"Probe"+id.toString().substring(0,8)));
        p.connection=new ServerGamePacketListenerImpl(level.getServer(),new Connection(PacketFlow.SERVERBOUND),p){@Override public void send(Packet<?> packet){}};
        var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("pet_vault","pet_necklace"));
        if(item==null)throw new IllegalStateException("Pet Vault locket missing");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));
        // Match the current normal player requirement; do not relax the production guard.
        var necklace=new ItemStack(item);var slot=br.com.drakomanico.core.inventory.CuriosSlots.create(p).stream().filter(e->e.id().equals("necklace")&&e.slot().mayPlace(necklace)).findFirst().orElseThrow(()->new IllegalStateException("Synthetic owner has no valid necklace slot"));slot.slot().set(necklace);
        return p;
    }
    public static LivingEntity spawn(GameTestHelper h,String type,ServerPlayer p){
        var t=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(type));
        if(t==null)throw new IllegalStateException("Missing candidate entity: "+type);
        var e=t.create(h.getLevel());if(!(e instanceof LivingEntity living))throw new IllegalStateException("Not living: "+type);
        var pos=h.absolutePos(new BlockPos(2,2,2));living.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);p.setPos(living.position());
        if(living instanceof TamableAnimal animal){animal.setTame(true);animal.setOwnerUUID(p.getUUID());}
        else if(living instanceof AbstractHorse horse){horse.setTamed(true);horse.setOwnerUUID(p.getUUID());}
        else throw new IllegalStateException("No supported ownership interface: "+type);
        living.setInvulnerable(true);living.setHealth(Math.min(13,living.getMaxHealth()));
        living.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));living.getPersistentData().putString("DrakoProbe","preserve-state");
        if(living instanceof Mob mob)mob.setNoAi(true);
        h.getLevel().addFreshEntity(living);return living;
    }
    static Object call(String className,Object target,String name,Class<?>[] types,Object... args){
        try{return Class.forName(className).getMethod(name,types).invoke(target,args);}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Pinned Pet Vault test endpoint: "+name,ex);}
    }
    static List<?> pets(ServerPlayer p){
        try{var storage=Class.forName("net.creativity0.petvault.PetVaultServices").getField("STORAGE").get(null);
            return (List<?>)call("net.creativity0.petvault.platform.PlatformStorage",storage,"getPets",new Class<?>[]{net.minecraft.world.entity.player.Player.class},p);
        }catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }
    static Object field(Object entry,String name){return call("net.creativity0.petvault.attachment.PetEntry",entry,name,new Class<?>[]{});}
    public static void interact(ServerPlayer p,Entity e){call("net.creativity0.petvault.logic.PetInteractLogic",null,"onEntityInteract",new Class<?>[]{net.minecraft.world.entity.player.Player.class,Entity.class,InteractionHand.class},p,e,InteractionHand.MAIN_HAND);}
    static void toggle(ServerPlayer p){call("net.creativity0.petvault.logic.PetToggleLogic",null,"handleDirect",new Class<?>[]{int.class,ServerPlayer.class},0,p);}
    private static void roundTrip(GameTestHelper h,String type){
        var p=player(h.getLevel());var stranger=player(h.getLevel());var original=spawn(h,type,p);
        h.runAfterDelay(3,()->{
            interact(p,original);h.assertTrue(pets(p).size()==1,"Owned creature was not registered: "+type);
            h.assertTrue(pets(stranger).isEmpty(),"Companion leaked to another player's collection");
            Object entry=pets(p).get(0);Object logicalId=field(entry,"vaultId");
            if(Boolean.TRUE.equals(field(entry,"summoned")))toggle(p);
            h.runAfterDelay(100,()->{
                h.assertTrue(!Boolean.TRUE.equals(field(pets(p).get(0),"summoned")),"Registration/store did not reach stored state");
                toggle(p);
                h.runAfterDelay(100,()->{
                    var current=pets(p).get(0);h.assertTrue(Boolean.TRUE.equals(field(current,"summoned")),"Summon failed: "+type);
                    var entityId=(Optional<?>)field(current,"entityId");h.assertTrue(entityId.isPresent(),"Summon has no entity identity");
                    var active=h.getLevel().getEntity((UUID)entityId.orElseThrow());
                    h.assertTrue(active instanceof LivingEntity,"Canonical summoned creature missing");
                    var living=(LivingEntity)active;
                    h.assertTrue(living.getPersistentData().getString("DrakoProbe").equals("preserve-state"),"Forge persistent data lost");
                    h.assertTrue(living.getMainHandItem().is(Items.IRON_SWORD),"Equipment lost");
                    h.assertTrue(living instanceof OwnableEntity owned&&p.getUUID().equals(owned.getOwnerUUID()),"Ownership lost");
                    toggle(p);
                    h.runAfterDelay(100,()->{
                        var stored=pets(p);h.assertTrue(stored.size()==1,"Round trip duplicated a collection record");
                        h.assertTrue(logicalId.equals(field(stored.get(0),"vaultId")),"Logical identity changed");
                        h.assertTrue(!Boolean.TRUE.equals(field(stored.get(0),"summoned")),"Recall failed");
                        h.assertTrue(living.isRemoved(),"Recall left an active duplicate");h.succeed();
                    });
                });
            });
        });
    }
}
