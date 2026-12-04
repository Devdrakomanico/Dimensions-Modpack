package br.com.drakomanico.core.client;

/** Stable destinations: grouping never changes network action IDs. */
public final class HubSections {
    private HubSections() {}
    private static final int[][] DESTINATIONS={{0},{1,2,3,4},{6,5},{7,9},{8},{10}};
    public static final String[] TITLES={"Personagem","Poderes","Mundo","Ofício","Companheiros","Tutoriais"};
    public static int count(){return DESTINATIONS.length;}
    public static int size(int group){return DESTINATIONS[group].length;}
    public static int destination(int group,int choice){return DESTINATIONS[group][choice];}
    public static int groupOf(int destination){for(int g=0;g<count();g++)for(int id:DESTINATIONS[g])if(id==destination)return g;throw new IllegalArgumentException("Unknown Hub destination: "+destination);}
}
