package br.com.drakomanico.core.client;
import java.util.*;
import br.com.drakomanico.core.atlas.*;
public final class AtlasClient {
    public static List<AtlasPoint> points=List.of();public static String notice="";public static int revision;
    public static NucleusRules rules=NucleusRules.defaults();private static Map<UUID,String> structures=Map.of();
    public static void request(int action,String value){AtlasNetwork.CHANNEL.sendToServer(new AtlasNetwork.Request(action,value));}
    public static void accept(AtlasNetwork.Snapshot packet){if(!packet.rules().isBlank())rules=NucleusRules.parse(packet.rules());var all=new ArrayList<>(packet.points());var ids=new HashMap<UUID,String>();for(var site:packet.sites()){all.add(site.point());ids.put(site.id(),site.structure());}points=List.copyOf(all);structures=Map.copyOf(ids);notice=packet.notice();revision++;}
    public static String structure(AtlasPoint point){return point.kind()==1?"drakomanico_core:home":point.kind()==2?"drakomanico_core:ruptura_carmesim":structures.getOrDefault(point.id(),"");}
    public static Optional<NucleusRules.Nucleus> nucleus(AtlasPoint point){return rules.nucleus(structure(point));}
    public static void clear(){OptionalLibraries.clearMinimap();points=List.of();structures=Map.of();rules=NucleusRules.defaults();notice="";revision++;}
}
