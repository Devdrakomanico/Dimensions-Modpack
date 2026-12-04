package br.com.drakomanico.core.martial;

import br.com.drakomanico.core.gear.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

/** Native crafting/smithing transactions in a disposable world, not human combat/LAN. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class MartialArsenalGameTests {
    private static ItemStack item(String id){var it=ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));if(it==null||it==Items.AIR)throw new IllegalStateException(id);return new ItemStack(it);}
    private static Recipe<?> recipe(GameTestHelper h,String id){return h.getLevel().getRecipeManager().byKey(new ResourceLocation(id)).orElseThrow(()->new IllegalStateException("Missing recipe "+id));}
    private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"ArsenalProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND),p){@Override public void send(Packet<?> packet){}};p.setGameMode(GameType.SURVIVAL);return p;}
    private static CraftingContainer grid(){return new TransientCraftingContainer(new AbstractContainerMenu(null,0){public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p,int i){return ItemStack.EMPTY;}public boolean stillValid(net.minecraft.world.entity.player.Player p){return true;}},3,3);}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_manual_recipes_resolve_native_skills(GameTestHelper h){
        for(String art:List.of("boxing","taekwondo","muaythai")){var r=(CraftingRecipe)recipe(h,"drakomanico_core:martial_manual_"+art);var g=grid();g.setItem(0,new ItemStack(Items.BOOK));g.setItem(1,new ItemStack(Items.LEATHER));g.setItem(2,new ItemStack(Items.LEATHER));g.setItem(3,new ItemStack(GearRegistration.STONE.get()));g.setItem(4,new ItemStack(art.equals("boxing")?Items.IRON_INGOT:art.equals("taekwondo")?Items.FEATHER:Items.COPPER_INGOT));h.assertTrue(r.matches(g,h.getLevel()),"Manual ingredients rejected: "+art);var book=r.assemble(g,h.getLevel().registryAccess());h.assertTrue(book.is(item("epicfight:skillbook").getItem())&&book.getCount()==1&&book.hasTag()&&book.getTag().getString("skill").equals("zenitharts:"+art),"Manual lost its skill NBT");var skill=yesman.epicfight.world.item.SkillBookItem.getContainSkill(book);h.assertTrue(skill!=null&&skill.getRegistryName().toString().equals("zenitharts:"+art),"Book not readable by Epic Fight");g.setItem(3,ItemStack.EMPTY);h.assertTrue(!r.matches(g,h.getLevel()),"Manual crafted without stone");}
        h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_iron_start_and_no_direct_diamond_craft(GameTestHelper h){
        var r=(CraftingRecipe)recipe(h,"ef_weapon_extended:ironknucklesrecipe");var g=grid();for(int i:new int[]{0,2,4})g.setItem(i,new ItemStack(Items.IRON_INGOT));for(int i:new int[]{3,5})g.setItem(i,new ItemStack(Items.LEATHER));g.setItem(7,new ItemStack(Items.STICK));h.assertTrue(r.matches(g,h.getLevel()),"Starter glove recipe missing");var out=r.assemble(g,h.getLevel().registryAccess());h.assertTrue(out.is(item("ef_weapon_extended:iron_knuckles").getItem())&&out.getCount()==1&&GearRules.eligible(out),"Starter does not join evolution");g.setItem(4,ItemStack.EMPTY);h.assertTrue(!r.matches(g,h.getLevel()),"Missing iron accepted");
        for(String name:List.of("gold","diamond","netherite"))h.assertTrue(recipe(h,"ef_weapon_extended:"+name+"knucklesrecipe") instanceof SmithingTransformRecipe,"Direct crafting bypass remains");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_smithing_chain_consumes_and_preserves_data(GameTestHelper h){
        var p=player(h);var pos=h.absolutePos(new BlockPos(2,1,2));h.getLevel().setBlockAndUpdate(pos,Blocks.SMITHING_TABLE.defaultBlockState());p.setPos(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5);
        var base=item("ef_weapon_extended:iron_knuckles");GearData.write(base,new GearData(900,2,3,"frost"));base.getOrCreateTag().putString("external_probe","keep");base.setHoverName(net.minecraft.network.chat.Component.literal("Punho do Explorador"));base.enchant(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING,2);base.setDamageValue(7);var original=base.getTag().copy();
        for(String stage:List.of("gold","diamond","netherite")){var menu=new SmithingMenu(34,p.getInventory(),ContainerLevelAccess.create(h.getLevel(),pos));p.containerMenu=menu;var template=stage.equals("netherite")?new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE,2):new ItemStack(GearRegistration.STONE.get(),2);var add=new ItemStack(stage.equals("gold")?Items.GOLD_INGOT:stage.equals("diamond")?Items.DIAMOND:Items.NETHERITE_INGOT,2);menu.getSlot(0).set(template);menu.getSlot(1).set(base);menu.getSlot(2).set(add);var preview=menu.getSlot(3).getItem();h.assertTrue(preview.is(item("ef_weapon_extended:"+stage+"_knuckles").getItem())&&preview.getTag().equals(original),"Smithing preview lost gear NBT: "+stage);h.assertTrue(base.getTag().equals(original),"Preview mutated base");var taken=menu.quickMoveStack(p,3);h.assertTrue(!taken.isEmpty()&&menu.getSlot(0).getItem().getCount()==1&&menu.getSlot(1).getItem().isEmpty()&&menu.getSlot(2).getItem().getCount()==1&&menu.getSlot(3).getItem().isEmpty(),"Transaction did not consume once: "+stage);base=ItemStack.EMPTY;for(int i=0;i<p.getInventory().items.size();i++)if(p.getInventory().getItem(i).is(taken.getItem())){base=p.getInventory().removeItemNoUpdate(i);break;}h.assertTrue(!base.isEmpty()&&base.getTag().equals(original),"Taken item lost data");h.assertTrue(menu.quickMoveStack(p,3).isEmpty(),"Output replay duplicated item");}
        // Direct iron -> diamond is a valid branch; missing template must still fail.
        var r=(SmithingTransformRecipe)recipe(h,"ef_weapon_extended:diamondknucklesrecipe");var in=new SimpleContainer(new ItemStack(GearRegistration.STONE.get()),item("ef_weapon_extended:iron_knuckles"),new ItemStack(Items.DIAMOND));h.assertTrue(r.matches(in,h.getLevel()),"Gold incorrectly made mandatory");in.setItem(0,ItemStack.EMPTY);h.assertTrue(!r.matches(in,h.getLevel()),"Upgrade bypassed template payment");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_glove_uses_central_xp_and_runes(GameTestHelper h){
        var p=player(h);var glove=item("ef_weapon_extended:iron_knuckles");GearData.write(glove,new GearData(400,1,2,"ember"));p.setItemInHand(InteractionHand.MAIN_HAND,glove);var z=EntityType.ZOMBIE.create(h.getLevel());z.setHealth(0);var death=new net.minecraftforge.event.entity.living.LivingDeathEvent(z,h.getLevel().damageSources().playerAttack(p));h.assertTrue(GearSystem.reward(death,p),"Central XP did not accept glove");h.assertTrue(GearData.read(glove).orElseThrow().xp()==410&&!GearSystem.reward(death,p),"XP duplicated or changed rule");h.assertTrue(GearRules.accepts(glove,"ember")&&GearRules.accepts(glove,"frost")&&!GearRules.accepts(glove,"guard"),"Glove rune rules differ from weapons");h.succeed();
    }
}
