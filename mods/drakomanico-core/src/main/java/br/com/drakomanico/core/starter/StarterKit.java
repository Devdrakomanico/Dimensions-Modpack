package br.com.drakomanico.core.starter;
import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
/** Stable receipt choice IDs. Edition2: basic WoM weapons and iron armor, without legendary powers. */
public enum StarterKit {
    SWORD("Lâmina de vanguarda","Espada longa WoM · duas mãos","wom:hollow_longsword",Items.IRON_SWORD),
    AXE("Machado de guerra","Machado grande de ferro · WoM","wom:iron_greataxe",Items.IRON_AXE),
    BOW("Bastão e arco","Bastão de ferro WoM · 32 flechas","wom:iron_staff",Items.BOW);
    public final String title,description,weaponId;private final Item fallback;
    StarterKit(String title,String description,String weaponId,Item fallback){this.title=title;this.description=description;this.weaponId=weaponId;this.fallback=fallback;}
    public Item weapon(){var id=new ResourceLocation(weaponId);return ForgeRegistries.ITEMS.containsKey(id)?ForgeRegistries.ITEMS.getValue(id):fallback;}
    public static boolean available(){for(var kit:values())if(!ForgeRegistries.ITEMS.containsKey(new ResourceLocation(kit.weaponId)))return false;return true;}
    public List<ItemStack> main(){var list=new ArrayList<ItemStack>();list.add(new ItemStack(weapon()));if(this==BOW){list.add(new ItemStack(Items.BOW));list.add(new ItemStack(Items.ARROW,32));}return list;}
    public static List<ItemStack> armor(){return List.of(new ItemStack(Items.IRON_HELMET),new ItemStack(Items.IRON_CHESTPLATE),new ItemStack(Items.IRON_LEGGINGS),new ItemStack(Items.IRON_BOOTS));}
    public static List<ItemStack> common(){return List.of(new ItemStack(Items.BREAD,8),new ItemStack(Items.TORCH,16),new ItemStack(Items.PIG_SPAWN_EGG),new ItemStack(Items.SADDLE),new ItemStack(Items.CARROT_ON_A_STICK));}
}
