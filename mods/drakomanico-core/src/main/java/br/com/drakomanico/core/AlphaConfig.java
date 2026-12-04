package br.com.drakomanico.core;
import net.minecraftforge.common.ForgeConfigSpec;
/** Installation-scoped opt-in, shipped only in the integrated new-world Alpha. */
public final class AlphaConfig {
 public static final ForgeConfigSpec SPEC;
 private static final ForgeConfigSpec.BooleanValue INTEGRATED;
 static {var b=new ForgeConfigSpec.Builder();b.push("alpha");INTEGRATED=b.comment("Integrated Alpha installation only. Requires its matching data pack; restart after changing. Do not enable on personal saves.").define("integratedAlpha",false);b.pop();SPEC=b.build();}
 public static boolean integrated(){return SPEC.isLoaded()&&INTEGRATED.get();}
 private AlphaConfig(){}
}
