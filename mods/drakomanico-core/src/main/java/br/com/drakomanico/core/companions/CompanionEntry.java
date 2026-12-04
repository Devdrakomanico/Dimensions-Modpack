package br.com.drakomanico.core.companions;
import java.util.UUID;
/** Small display DTO; never carries the external entity NBT or mutable state. */
public record CompanionEntry(UUID id,String type,String name,boolean summoned,boolean dead,boolean lost,float health,float maximum,int hunger,int bondXp,int rank,boolean favorite,UUID activeEntity) {
    public CompanionEntry(UUID id,String type,String name,boolean summoned,boolean dead,boolean lost,float health,float maximum){this(id,type,name,summoned,dead,lost,health,maximum,100,0,0,false,null);}
    public CompanionEntry {
        if(id==null||type==null||type.length()>128||!type.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Espécie inválida");
        name=CompanionRules.clean(name,48);if(hunger<0||hunger>100||bondXp<0||bondXp>2000||rank<0||rank>2)throw new IllegalArgumentException("Progresso inválido");
        if(!Float.isFinite(health)||!Float.isFinite(maximum)||health<0||maximum<=0)throw new IllegalArgumentException("Vida registrada inválida");
    }
    public CompanionRules.Kind kind(){return CompanionRules.kind(type);}
    public String state(){return CompanionRules.state(lost,dead,summoned);}
    public boolean selectable(){return !dead&&!lost&&health>0&&kind()!=CompanionRules.Kind.OTHER;}
}

