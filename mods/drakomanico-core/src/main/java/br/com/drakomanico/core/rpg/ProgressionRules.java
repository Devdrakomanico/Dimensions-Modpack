package br.com.drakomanico.core.rpg;

/** Prototype curve. Level is derived from total XP; it is never accepted from a client. */
public record ProgressionRules(int baseXp, int stepXp, int maxLevel) {
    public ProgressionRules {
        if (baseXp < 1 || baseXp > 1_000_000 || stepXp < 0 || stepXp > 1_000_000
                || maxLevel < 2 || maxLevel > 500) throw new IllegalArgumentException("Curva de XP inválida.");
    }

    public long xpForLevel(int level) {
        if (level < 1 || level > maxLevel) throw new IllegalArgumentException("Nível fora da curva.");
        long steps = level - 1L;
        return steps * baseXp + steps * (steps - 1) / 2 * stepXp;
    }

    public int levelFor(long totalXp) {
        if (totalXp < 0) throw new IllegalArgumentException("XP negativa.");
        int level = 1;
        while (level < maxLevel && totalXp >= xpForLevel(level + 1)) level++;
        return level;
    }
}
