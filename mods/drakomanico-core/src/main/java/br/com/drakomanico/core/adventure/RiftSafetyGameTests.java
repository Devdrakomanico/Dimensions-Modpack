package br.com.drakomanico.core.adventure;

import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.*;

/** Sequential batches, native command/teleport checks; not human combat or network clients. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class RiftSafetyGameTests {
    private static final Map<UUID,Integer> experienceSync=new HashMap<>();
    private static ServerPlayer player(GameTestHelper h){
        var level=h.getLevel();var p=new ServerPlayer(level.getServer(),level,new GameProfile(UUID.randomUUID(),"RiftSafety"));
        p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> x){}@Override public void send(Packet<?> x,PacketSendListener l){}},p){@Override public void send(Packet<?> x){if(x instanceof net.minecraft.network.protocol.game.ClientboundSetExperiencePacket xp)experienceSync.put(p.getUUID(),xp.getExperienceLevel());}};
        p.setGameMode(GameType.SURVIVAL);level.addNewPlayer(p);return p;
    }
    private static void clean(ServerPlayer p){experienceSync.remove(p.getUUID());p.serverLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    private static int cmd(ServerPlayer p,String s){return p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack(),s);}
    @GameTest(template="pet_vault.empty",batch="rift_safety_a",timeoutTicks=100)
    public void drako_rift_blocked_return_preserves_then_recovers(GameTestHelper h){
        var p=player(h);var s=AdventureStore.get(p.server);var base=h.absolutePos(new BlockPos(2,2,2));var level=h.getLevel();
        var point=new ReturnPoint(level.dimension().location().toString(),base.getX()+.5,base.getY(),base.getZ()+.5,30,5);
        var sword=new ItemStack(Items.IRON_SWORD);sword.getOrCreateTag().putString("external_marker","preserve");p.getInventory().setItem(0,sword);var before=p.getInventory().save(new ListTag());
        s.homes.put(p.getUUID(),point);s.returns.put(p.getUUID(),point);s.run=new RiftRun(UUID.randomUUID());s.run.join(p.getUUID());s.run.fail();s.setDirty();
        for(var q:BlockPos.betweenClosed(base.offset(-2,-1,-2),base.offset(2,4,2)))level.setBlockAndUpdate(q,Blocks.STONE.defaultBlockState());
        p.teleportTo(p.server.getLevel(RiftAdventure.ARENA),.5,81,.5,0,0);
        try{
            h.assertTrue(cmd(p,"drako ruptura sair")==0&&s.returns.containsKey(p.getUUID())&&p.level().dimension().equals(RiftAdventure.ARENA),"Obstruction lost return or moved player");
            level.setBlockAndUpdate(base,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(base.above(),Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(base.below(),Blocks.MAGMA_BLOCK.defaultBlockState());
            h.assertTrue(cmd(p,"drako ruptura sair")==0&&s.returns.containsKey(p.getUUID()),"Hazardous floor accepted");
            level.setBlockAndUpdate(base.below(),Blocks.STONE.defaultBlockState());
            h.assertTrue(cmd(p,"drako ruptura sair")==1&&!s.returns.containsKey(p.getUUID())&&p.level().dimension().equals(level.dimension()),"Released destination did not recover");
            h.assertTrue(before.equals(p.getInventory().save(new ListTag()))&&Math.abs(p.getYRot()-30)<.01,"Return changed inventory or orientation");
        }finally{clean(p);}h.succeed();
    }
    @GameTest(template="pet_vault.empty",batch="rift_safety_b",timeoutTicks=100)
    public void drako_rift_missing_dimension_keeps_return(GameTestHelper h){
        var p=player(h);var s=AdventureStore.get(p.server);var point=new ReturnPoint("drako_missing:unavailable",.5,80,.5,0,0);s.returns.put(p.getUUID(),point);s.setDirty();
        try{h.assertTrue(cmd(p,"drako ruptura sair")==0&&point.equals(s.returns.get(p.getUUID())),"Missing dimension lost pending return");}finally{s.returns.remove(p.getUUID());s.setDirty();clean(p);}h.succeed();
    }
    @GameTest(template="pet_vault.empty",batch="rift_safety_c",timeoutTicks=200)
    public void drako_rift_entry_withdrawal_releases_owned_arena(GameTestHelper h){
        var p=player(h);var level=h.getLevel();var base=h.absolutePos(new BlockPos(2,2,2));level.setBlockAndUpdate(base.below(),Blocks.STONE.defaultBlockState());level.setBlockAndUpdate(base,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(base.above(),Blocks.AIR.defaultBlockState());p.setPos(base.getX()+.5,base.getY(),base.getZ()+.5);p.setOnGround(true);
        var s=AdventureStore.get(p.server);if(s.run!=null&&s.run.active())s.run.fail();p.experienceLevel=12;p.totalExperience=216;p.experienceProgress=0;
        try{
            h.assertTrue(cmd(p,"drako natal marcar")==1&&cmd(p,"drako ruptura entrar")==1,"Native survival entry failed");
            h.assertTrue(experienceSync.getOrDefault(p.getUUID(),-1)==12,"Entry did not resync vanilla XP");experienceSync.remove(p.getUUID());var arena=p.server.getLevel(RiftAdventure.ARENA);var run=s.run;h.assertTrue(p.level().dimension().equals(RiftAdventure.ARENA)&&run.enemies.size()==4&&!arena.getForcedChunks().isEmpty(),"Entry did not arm real wave/tickets");
            h.assertTrue(cmd(p,"drako ruptura sair")==1&&run.withdrawn.contains(p.getUUID())&&!run.active(),"Last participant did not withdraw/abort");
            h.assertTrue(experienceSync.getOrDefault(p.getUUID(),-1)==12&&p.experienceLevel==12&&p.totalExperience==216&&p.experienceProgress==0,"Return changed or did not resync vanilla XP");
            h.assertTrue(arena.getForcedChunks().isEmpty()&&run.enemies.isEmpty(),"Arena tickets/enemies remained after abort");
            h.assertTrue(!s.pendingRewards.containsKey(p.getUUID())||s.pendingRewards.get(p.getUUID()).isEmpty(),"Withdrawal created reward");
            h.assertTrue(cmd(p,"drako ruptura sair")==0,"Repeated return accepted");
        }finally{clean(p);}h.succeed();
    }
}
