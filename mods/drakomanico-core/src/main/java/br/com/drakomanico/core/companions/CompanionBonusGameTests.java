package br.com.drakomanico.core.companions;
import static br.com.drakomanico.core.companions.CompanionGameTests.*;
import java.util.*;
import br.com.drakomanico.core.CoreConfig;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraftforge.gametest.*;

@GameTestHolder("pet_vault")
@PrefixGameTestTemplate(false)
public final class CompanionBonusGameTests {
    private static void set(ServerPlayer p,List<?> rows){
        try{var s=Class.forName("net.creativity0.petvault.PetVaultServices").getField("STORAGE").get(null);call("net.creativity0.petvault.platform.PlatformStorage",s,"setPets",new Class<?>[]{net.minecraft.world.entity.player.Player.class,List.class},p,rows);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static void check(GameTestHelper h,ServerPlayer p,boolean pet,boolean mount){
        var a=p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(CompanionBonuses.PET_ID);
        var b=p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(CompanionBonuses.MOUNT_ID);
        h.assertTrue((a!=null)==pet&&(b!=null)==mount,"Bonus presence mismatch");
        if(pet)h.assertTrue(Math.abs(a.getAmount()-CoreConfig.COMPANION_PET_DAMAGE.get())<1e-8,"Pet amount wrong");
        if(mount)h.assertTrue(Math.abs(b.getAmount()-CoreConfig.COMPANION_MOUNT_SPEED.get())<1e-8,"Mount amount wrong");
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_bonus_selection_and_suspend(GameTestHelper h){
        var p=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",p);var horse=spawn(h,"swem:swem_horse",p);
        h.runAfterDelay(3,()->{
            interact(p,wolf);interact(p,horse);var roster=PetVaultRoster.read(p);
            var pet=roster.entries().stream().filter(e->e.kind()==CompanionRules.Kind.PET).findFirst().orElseThrow();var mount=roster.entries().stream().filter(e->e.kind()==CompanionRules.Kind.MOUNT).findFirst().orElseThrow();
            CompanionBonuses.refresh(p);check(h,p,false,false);
            var other=UUID.randomUUID();p.getAttribute(Attributes.ATTACK_DAMAGE).addTransientModifier(new AttributeModifier(other,"Other system",2,AttributeModifier.Operation.ADDITION));
            CompanionService.operate(p,1,pet.id());CompanionService.operate(p,1,mount.id());
            double damage=p.getAttributeValue(Attributes.ATTACK_DAMAGE),speed=p.getAttributeValue(Attributes.MOVEMENT_SPEED);
            for(int i=0;i<30;i++){CompanionService.operate(p,1,pet.id());CompanionBonuses.refresh(p);}
            check(h,p,true,true);h.assertTrue(p.getAttributeValue(Attributes.ATTACK_DAMAGE)==damage&&p.getAttributeValue(Attributes.MOVEMENT_SPEED)==speed,"Repeated equip accumulated bonuses");
            var rows=new ArrayList<Object>(pets(p));int index=0;while(!field(rows.get(index),"vaultId").equals(pet.id()))index++;
            Object alive=rows.get(index);Object dead=call("net.creativity0.petvault.attachment.PetEntry",alive,"withDead",new Class<?>[]{long.class,CompoundTag.class},System.currentTimeMillis(),field(alive,"entityData"));rows.set(index,dead);set(p,rows);
            CompanionBonuses.refresh(p);check(h,p,false,true);
            var packet=CompanionNetwork.query(p,new CompanionNetwork.Request(0,null,0,0,""));h.assertTrue(packet.petBonus().contains("incapacitado")&&packet.mountBonus().contains("Ativo"),"Server status missing reason");
            rows.set(index,alive);set(p,rows);CompanionBonuses.refresh(p);check(h,p,true,true);
            boolean enabled=CoreConfig.COMPANION_BONUSES.get();try{CoreConfig.COMPANION_BONUSES.set(false);CompanionBonuses.refresh(p);check(h,p,false,false);}finally{CoreConfig.COMPANION_BONUSES.set(enabled);}
            CompanionBonuses.refresh(p);CompanionService.operate(p,2,null);check(h,p,false,true);CompanionService.operate(p,3,null);check(h,p,false,false);
            h.assertTrue(p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(other)!=null&&pets(p).size()==2,"Clearing bonuses changed other attributes or archive");h.succeed();
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=250)
    public void drako_bonus_active_and_lifecycle(GameTestHelper h){
        var p=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",p);
        h.runAfterDelay(3,()->{
            interact(p,wolf);var id=PetVaultRoster.read(p).entries().get(0).id();CompanionService.operate(p,1,id);
            var saved=p.saveWithoutId(new CompoundTag());
            // Transient modifiers must not be persisted by vanilla Attributes serialization.
            for(var attribute:saved.getList("Attributes",10))for(var raw:((CompoundTag)attribute).getList("Modifiers",10)){
                var tag=(CompoundTag)raw;h.assertTrue(!tag.hasUUID("UUID")||(!tag.getUUID("UUID").equals(CompanionBonuses.PET_ID)&&!tag.getUUID("UUID").equals(CompanionBonuses.MOUNT_ID)),"Bonus persisted into player attributes");
            }
            CompanionBonuses.logout(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));check(h,p,false,false);
            CompanionBonuses.login(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(p));check(h,p,true,false);
            CompanionBonuses.respawn(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent(p,false));check(h,p,true,false);
            var stranger=player(h.getLevel());CompanionBonuses.refresh(stranger);check(h,stranger,false,false);
            h.runAfterDelay(50,()->{toggle(p);h.runAfterDelay(2,()->{
                CompanionBonuses.refresh(p);check(h,p,true,false);
                var entityId=(Optional<?>)field(pets(p).get(0),"entityId");var active=h.getLevel().getEntity((UUID)entityId.orElseThrow());h.assertTrue(active!=null,"Native invocation missing");active.discard();
                CompanionBonuses.refresh(p);check(h,p,false,false);
                h.assertTrue(!CompanionNetwork.query(p,new CompanionNetwork.Request(0,null,0,0,"")).petBonus().contains("Ativo"),"Missing active creature still granted bonus");h.succeed();
            });});
        });
    }
}
