package br.com.drakomanico.core.client;
import java.util.*;
/** Bounded cosmetic policy; vanilla explosions and ordinary weapon sounds are never suppressed. */
public final class ImpactSoundPolicy {
    private static final Set<String> IDS=Set.of("slu:real_ground_slam","slu:thunder_attack","slu:jayce_cannon_explosion2","slu:electric_storm_sound2","slu:fire_storm_wave","slu:soul_storm_wave_sound");
    private record Key(String id,int x,int y,int z){}
    private final Map<Key,Long> recent=new LinkedHashMap<>(){@Override protected boolean removeEldestEntry(Map.Entry<Key,Long> entry){return size()>128;}};
    public static boolean targeted(String id){return IDS.contains(id);}
    public synchronized boolean allow(String id,double x,double y,double z,double distanceSquared,long millis){
        if(!targeted(id))return true;if(!Double.isFinite(distanceSquared)||distanceSquared>48*48)return false;
        var key=new Key(id,(int)Math.floor(x/4),(int)Math.floor(y/4),(int)Math.floor(z/4));var previous=recent.get(key);
        if(previous!=null&&millis>=previous&&millis-previous<250)return false;recent.put(key,millis);return true;
    }
    public synchronized void clear(){recent.clear();}
}
