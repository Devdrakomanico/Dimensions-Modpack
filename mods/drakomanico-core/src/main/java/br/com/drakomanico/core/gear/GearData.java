package br.com.drakomanico.core.gear;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;
/** Only our child compound is written. Invalid/future data is preserved and never replaced. */
public record GearData(int xp,int tier,int affix,String rune) {
    public static final String KEY="drakomanico_core:gear";
    public static final String[] TIERS={"Comum","Incomum","Raro","Épico","Lendário","Incrível","Meu Deus"};
    public static final int[] COLORS={0xffb5b5bd,0xff5ecb78,0xff559ce8,0xffaf6ee7,0xffffad42,0xffe34e64,0xffffe6a1};
    public GearData{if(xp<0||xp>4900||tier<0||tier>6||affix<0||affix>3||!Set.of("none","ember","frost","guard").contains(rune))throw new IllegalArgumentException("Dados de equipamento inválidos");}
    public int level(){return 1+xp/100;}
    public GearData gain(int amount){if(amount<0||amount>1000)throw new IllegalArgumentException();return new GearData(Math.min(4900,xp+amount),tier,affix,rune);}
    public GearData ascend(){if(tier>=6||level()<5*(tier+1))throw new IllegalArgumentException("Nível insuficiente para elevar raridade");return new GearData(xp,tier+1,affix,rune);}
    public GearData imbue(String value){return new GearData(xp,tier,affix,value);}
    public static Optional<GearData> read(ItemStack stack){
        if(!stack.hasTag()||!stack.getTag().contains(KEY))return Optional.empty();
        if(!stack.getTag().contains(KEY,Tag.TAG_COMPOUND))throw new IllegalArgumentException("Dados de equipamento protegidos");
        return Optional.of(decode(stack.getTag().getCompound(KEY)));
    }
    public static GearData decode(CompoundTag t){
        for(var k:List.of("schema","xp","tier","affix"))if(!t.contains(k,Tag.TAG_INT))throw new IllegalArgumentException("Dados de equipamento protegidos");
        if(t.getInt("schema")!=1||!t.contains("rune",Tag.TAG_STRING))throw new IllegalArgumentException("Esquema de equipamento protegido");
        return new GearData(t.getInt("xp"),t.getInt("tier"),t.getInt("affix"),t.getString("rune"));
    }
    public static Optional<GearData> safe(ItemStack stack){try{return read(stack);}catch(IllegalArgumentException error){return Optional.empty();}}
    public CompoundTag encode(){var t=new CompoundTag();t.putInt("schema",1);t.putInt("xp",xp);t.putInt("tier",tier);t.putInt("affix",affix);t.putString("rune",rune);return t;}
    public static void write(ItemStack stack,GearData data){read(stack);stack.getOrCreateTag().put(KEY,data.encode());}
}
