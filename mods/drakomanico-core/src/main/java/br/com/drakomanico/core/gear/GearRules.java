package br.com.drakomanico.core.gear;
import net.minecraft.world.item.*;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
public final class GearRules {
    private static final class Tags {static final TagKey<Item> WEAPONS=TagKey.create(Registries.ITEM,new ResourceLocation("drakomanico_core","progressive_weapons"));}
    public static boolean ranged(ItemStack s){return s.getItem() instanceof ProjectileWeaponItem;}
    public static boolean armor(ItemStack s){return s.getItem() instanceof ArmorItem;}
    public static boolean weapon(ItemStack s){return s.getItem() instanceof SwordItem||s.getItem() instanceof AxeItem||s.getItem() instanceof TridentItem||ranged(s)||s.is(Tags.WEAPONS);}
    public static boolean eligible(ItemStack s){return !s.isEmpty()&&s.getCount()==1&&s.getMaxStackSize()==1&&(armor(s)||weapon(s));}
    public static double power(GearData d){return (d.level()-1)*.10+d.tier()*.25;}
    public static double armorBonus(GearData d){return (d.level()-1)*.05+d.tier()*.15;}
    public static int stoneCost(GearData d){return 1+2*d.tier();}
    public static int xpCost(GearData d){return 2+2*d.tier();}
    public static int lootTier(int roll,int playerLevel){if(roll<0||roll>=10000)throw new IllegalArgumentException();int t=roll<7000?0:roll<9200?1:roll<9850?2:roll<9980?3:roll<9998?4:5;return Math.min(t,Math.min(5,1+Math.max(1,playerLevel)/10));}
    public static boolean accepts(ItemStack s,String rune){return rune.equals("guard")?armor(s):(rune.equals("ember")||rune.equals("frost"))&&weapon(s);}
    public static String runeName(String rune){return switch(rune){case "ember"->"Brasa";case "frost"->"Gelo";case "guard"->"Guarda";default->"Vazio";};}
}
