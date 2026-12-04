package br.com.drakomanico.core.companions;
import br.com.drakomanico.core.CoreConfig;
/** Shared bridge status; loading this class performs no Forge/config lookup. */
public final class RecoveryPolicy {
    private static volatile boolean applied;
    private RecoveryPolicy(){}
    public static void markApplied(){applied=true;}
    public static boolean applied(){return applied;}
    public static boolean enabled(){return CoreConfig.COMPANION_FOOD_RECOVERY.get();}
}
