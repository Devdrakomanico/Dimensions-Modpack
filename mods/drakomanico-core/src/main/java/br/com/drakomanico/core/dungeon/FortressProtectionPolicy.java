package br.com.drakomanico.core.dungeon;
/** Coordinate-only policy, usable without Minecraft registry bootstrap. */
public final class FortressProtectionPolicy {
    public static boolean puzzleLever(int x,int y,int z){
        return y==65&&((x==6&&(z==42||z==48||z==56))||(x==86&&(z==42||z==48||z==58)));
    }
    private FortressProtectionPolicy(){}
}
