package br.com.drakomanico.core.profile;

import java.util.Objects;
import java.util.UUID;
import br.com.drakomanico.core.rpg.Specialization;

/** Immutable prototype identity, separate from the owning account UUID. */
public record CharacterProfile(UUID id, UUID ownerId, String name, long xp,
                               int vitality, int strength, int dexterity, int spirit, Specialization specialization) {
    public static final long MAX_XP = 1_000_000_000_000L;
    public static final long MAX_GRANT = 1_000_000L;
    public static final int STAT_CAP = 100;
    public CharacterProfile(UUID id, UUID ownerId, String name, long xp) {
        this(id,ownerId,name,xp,0,0,0,0,Specialization.NONE);
    }

    public CharacterProfile {
        Objects.requireNonNull(id, "character id");
        Objects.requireNonNull(ownerId, "owner id");
        name = Objects.requireNonNull(name, "name").strip();
        if (name.isEmpty() || name.codePointCount(0, name.length()) > 24
                || name.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.FORMAT || c == '§')) {
            throw new IllegalArgumentException("O nome deve ter de 1 a 24 caracteres, sem controles ou formatação.");
        }
        if (xp < 0 || xp > MAX_XP) throw new IllegalArgumentException("XP fora do limite do protótipo.");
        Objects.requireNonNull(specialization,"specialization");
        for(int v:new int[]{vitality,strength,dexterity,spirit})
            if(v<0 || v>STAT_CAP) throw new IllegalArgumentException("Atributo fora do limite.");
    }

    public static CharacterProfile create(UUID owner, String name) {
        return new CharacterProfile(UUID.randomUUID(), owner, name, 0);
    }

    public CharacterProfile renamed(String name) {
        return new CharacterProfile(id, ownerId, name, xp,vitality,strength,dexterity,spirit,specialization);
    }

    public CharacterProfile grant(long amount) {
        if (amount < 1 || amount > MAX_GRANT) throw new IllegalArgumentException("Conceda de 1 a 1000000 XP por comando.");
        return new CharacterProfile(id, ownerId, name, Math.addExact(xp, amount),vitality,strength,dexterity,spirit,specialization);
    }
    public int spentPoints(){return vitality+strength+dexterity+spirit;}
    public int availablePoints(int level,int pointsPerLevel){return Math.max(0,(level-1)*pointsPerLevel-spentPoints());}
    public CharacterProfile allocate(int stat,int level,int pointsPerLevel){
        if(stat<0 || stat>3 || availablePoints(level,pointsPerLevel)<1) throw new IllegalArgumentException("Sem pontos disponíveis.");
        int[] values={vitality,strength,dexterity,spirit};
        if(values[stat]>=STAT_CAP) throw new IllegalArgumentException("Atributo no limite.");
        values[stat]++;
        return new CharacterProfile(id,ownerId,name,xp,values[0],values[1],values[2],values[3],specialization);
    }
    public CharacterProfile specialize(Specialization path){
        if(path==Specialization.NONE || specialization!=Specialization.NONE) throw new IllegalArgumentException("Caminho já escolhido. Um administrador pode redefinir seus pontos.");
        return new CharacterProfile(id,ownerId,name,xp,vitality,strength,dexterity,spirit,path);
    }
    public CharacterProfile resetBuild(){return new CharacterProfile(id,ownerId,name,xp);}
}
