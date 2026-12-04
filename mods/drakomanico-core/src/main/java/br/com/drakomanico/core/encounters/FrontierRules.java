package br.com.drakomanico.core.encounters;

/** Spawn-distance policy, deliberately separate from Atlas structure recommendations. */
public final class FrontierRules {
    private FrontierRules(){}
    public static int band(double distance){if(!Double.isFinite(distance)||distance<0)throw new IllegalArgumentException("Invalid distance");return distance<512?0:distance<2048?1:distance<6144?2:3;}
    public static double damage(int band){return switch(band){case 0->.75;case 1->1;case 2->1.15;case 3->1.25;default->throw new IllegalArgumentException("Unknown band");};}
    public static int stoneChance(int band){damage(band);return 200+50*band;}
    public static boolean stone(int band,int roll){if(roll<0||roll>=1000)throw new IllegalArgumentException("Invalid roll");return roll<stoneChance(band);}
    public static boolean glove(int roll){if(roll<0||roll>=1000)throw new IllegalArgumentException("Invalid roll");return roll<25;}
}
