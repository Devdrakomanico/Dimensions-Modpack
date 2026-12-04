package br.com.drakomanico.core.rpg;

/** Pure reward policy; applied only after a server-confirmed hostile death. */
public final class RewardRules {
    private RewardRules(){}
    public static long reward(double maxHealth,double multiplier,int cap,long currentXp){
        if(!Double.isFinite(maxHealth)||maxHealth<=0||!Double.isFinite(multiplier)||multiplier<=0||cap<1)return 0;
        long room=br.com.drakomanico.core.profile.CharacterProfile.MAX_XP-currentXp;
        return Math.max(0,Math.min(room,Math.min(cap,Math.max(1,(long)Math.floor(maxHealth*multiplier)))));
    }
}
