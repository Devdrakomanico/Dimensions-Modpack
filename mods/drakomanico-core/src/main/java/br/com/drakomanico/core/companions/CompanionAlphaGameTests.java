package br.com.drakomanico.core.companions;
import static br.com.drakomanico.core.companions.CompanionGameTests.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.gametest.*;
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class CompanionAlphaGameTests {
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_alpha_recovery_preserves_journal(GameTestHelper h){
        var p=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",p);
        h.runAfterDelay(3,()->{interact(p,wolf);PetVaultRecovery.protectPlayer(p);var raw=pets(p).get(0);var id=(UUID)field(raw,"vaultId");CompanionService.operate(p,1,id);
            var journal=CompanionJournal.get(p.server);journal.put(p.getUUID(),id,new CompanionJournal.Entry(50,700,500,300,1,true));
            var dead=call("net.creativity0.petvault.attachment.PetEntry",raw,"withDead",new Class<?>[]{long.class,net.minecraft.nbt.CompoundTag.class},System.currentTimeMillis(),field(raw,"entityData"));
            try{var storage=Class.forName("net.creativity0.petvault.PetVaultServices").getField("STORAGE").get(null);call("net.creativity0.petvault.platform.PlatformStorage",storage,"setPets",new Class<?>[]{net.minecraft.world.entity.player.Player.class,List.class},p,List.of(dead));}catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COOKED_BEEF,4));CompanionService.operate(p,4,id);var view=PetVaultRoster.read(p).entries().get(0);var meta=journal.find(p.getUUID(),id);
            h.assertTrue(!view.dead()&&view.health()>0&&view.health()<view.maximum()&&p.getMainHandItem().isEmpty(),"Recovery regressed");h.assertTrue(meta.xp()==500&&meta.rank()==1&&meta.favorite()&&meta.hunger()==75&&meta.hungerTicks()==700&&meta.travelTicks()==300,"Recovery reset progress or cooldown counters");h.succeed();
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=400)
    public void drako_alpha_native_slots(GameTestHelper h){
        var p=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",p);var second=spawn(h,"minecraft:wolf",p);var horse=spawn(h,"swem:swem_horse",p);
        h.runAfterDelay(3,()->{interact(p,wolf);interact(p,second);interact(p,horse);var all=PetVaultRoster.read(p).entries();var a=all.get(0);var b=all.get(1);var c=all.get(2);
            CompanionService.operate(p,1,a.id());CompanionService.operate(p,1,c.id());CompanionInvocation.toggle(p,b.id());h.assertTrue(PetVaultRoster.read(p).entries().stream().noneMatch(CompanionEntry::summoned),"Unequipped native request bypassed guard");
            CompanionInvocation.toggle(p,a.id());h.runAfterDelay(50,()->{
                h.assertTrue(PetVaultRoster.read(p).entries().get(0).summoned(),"Equipped pet did not summon");CompanionService.operate(p,1,b.id());CompanionInvocation.toggle(p,b.id());
                h.assertTrue(!PetVaultRoster.read(p).entries().get(1).summoned(),"Second active pet bypassed guard");CompanionInvocation.toggle(p,c.id());
                h.runAfterDelay(50,()->{h.assertTrue(PetVaultRoster.read(p).entries().stream().filter(CompanionEntry::summoned).count()==2,"Pet and mount could not coexist");CompanionInvocation.toggle(p,a.id());h.runAfterDelay(50,()->{CompanionInvocation.toggle(p,b.id());h.runAfterDelay(2,()->{var end=PetVaultRoster.read(p).entries();h.assertTrue(!end.get(0).summoned()&&end.get(1).summoned()&&end.get(2).summoned(),"Recall/swap did not preserve one pet and one mount");h.succeed();});});});
            });
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=300)
    public void drako_alpha_hunger_journal(GameTestHelper h){
        var p=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",p);
        h.runAfterDelay(3,()->{interact(p,wolf);var id=PetVaultRoster.read(p).entries().get(0).id();CompanionService.operate(p,1,id);var journal=CompanionJournal.get(p.server);journal.put(p.getUUID(),id,new CompanionJournal.Entry(1,1180,395,1180,0,false));
            CompanionInvocation.toggle(p,id);h.runAfterDelay(90,()->{CompanionJourney.advance(p,20,true);var meta=journal.find(p.getUUID(),id);h.assertTrue(meta.hunger()==0&&meta.xp()==400,"Active hunger/progress did not advance");h.assertTrue(!PetVaultRoster.read(p).entries().get(0).summoned(),"Starving pet was not recalled");
                CompanionInvocation.toggle(p,id);h.assertTrue(!PetVaultRoster.read(p).entries().get(0).summoned(),"Starving pet could be invoked");CompanionBonuses.refresh(p);h.assertTrue(p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(CompanionBonuses.PET_ID)==null,"Starving pet still granted bonus");
                CompanionJourney.advance(p,1200,true);h.assertTrue(journal.find(p.getUUID(),id).equals(meta),"Stored companion advanced");
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.COOKED_BEEF,1));CompanionService.operate(p,4,id);h.assertTrue(p.getMainHandItem().isEmpty()&&journal.find(p.getUUID(),id).hunger()==25,"Food not consumed for hunger");
                CompanionService.operate(p,7,id);h.assertTrue(journal.find(p.getUUID(),id).rank()==1,"Eligible bond did not advance");h.assertTrue(Math.abs(p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(CompanionBonuses.PET_ID).getAmount()-.55)<1e-6,"Bond rank did not change real bonus");
                CompanionService.operate(p,5,id);var snap=CompanionNetwork.query(p,new CompanionNetwork.Request(0,null,4,0,""));h.assertTrue(snap.entries().size()==1&&snap.entries().get(0).favorite(),"Favorite filter not authoritative");var stranger=player(h.getLevel());h.assertTrue(CompanionNetwork.query(stranger,new CompanionNetwork.Request(0,null,4,0,"")).entries().isEmpty(),"Favorite leaked to another owner");
                var restored=CompanionJournal.load(journal.save(new net.minecraft.nbt.CompoundTag()));h.assertTrue(restored.find(p.getUUID(),id).equals(journal.find(p.getUUID(),id)),"Journal roundtrip changed progress");h.succeed();
            });
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_alpha_species_traits(GameTestHelper h){
        var p=player(h.getLevel());var cat=spawn(h,"minecraft:cat",p);var parrot=spawn(h,"minecraft:parrot",p);
        h.runAfterDelay(3,()->{interact(p,cat);interact(p,parrot);var rows=PetVaultRoster.read(p).entries();CompanionService.operate(p,1,rows.get(0).id());h.assertTrue(p.getAttribute(Attributes.LUCK).getModifier(CompanionBonuses.PET_ID)!=null,"Cat luck missing");
            CompanionService.operate(p,1,rows.get(1).id());h.assertTrue(p.getAttribute(Attributes.LUCK).getModifier(CompanionBonuses.PET_ID)==null&&p.getAttribute(Attributes.ATTACK_SPEED).getModifier(CompanionBonuses.PET_ID)!=null,"Species swap left prior bonus");CompanionBonuses.clear(p);h.assertTrue(p.getAttribute(Attributes.ATTACK_SPEED).getModifier(CompanionBonuses.PET_ID)==null,"Species modifier persisted");h.succeed();});
    }
}

