package br.com.drakomanico.core.dungeon;
import net.minecraft.nbt.*;
/** Version1 fixed laboratory policy; Atlas routes are not a physical regional resolver. */
public final class FortressRules {
 public enum Mode { NORMAL,DIFICIL }
 public record Plan(Mode mode,int base,int recommended,int chains,int runes,double health,double damage,int reward){
  public CompoundTag save(){var t=new CompoundTag();t.putInt("version",1);t.putString("mode",mode.name());t.putInt("base",base);t.putInt("recommended",recommended);t.putInt("chains",chains);t.putInt("runes",runes);t.putDouble("health",health);t.putDouble("damage",damage);t.putInt("reward",reward);return t;}
 }
 private FortressRules(){}
 public static Plan plan(Mode mode,int base){if(mode==null||base<1||base>100)throw new IllegalArgumentException("Base regional inválida");boolean hard=mode==Mode.DIFICIL;return new Plan(mode,base,Math.min(100,base+(hard?5:0)),hard?4:3,hard?5:4,hard?1.15:1,hard?1.10:1,hard?100:80);}
 public static Plan load(CompoundTag t){if(!t.contains("version",Tag.TAG_INT)||t.getInt("version")!=1)throw new IllegalArgumentException("Regras desconhecidas");var p=plan(Mode.valueOf(t.getString("mode")),t.getInt("base"));if(!p.save().equals(t))throw new IllegalArgumentException("Snapshot de dificuldade inválido");return p;}
}
