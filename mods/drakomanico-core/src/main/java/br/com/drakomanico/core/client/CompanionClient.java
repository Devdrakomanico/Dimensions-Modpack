package br.com.drakomanico.core.client;
import br.com.drakomanico.core.companions.CompanionNetwork;
import net.minecraft.client.Minecraft;
public final class CompanionClient {
    private static CompanionNetwork.Snapshot snapshot;
    private static int revision;
    private CompanionClient(){}
    public static CompanionNetwork.Snapshot snapshot(){return snapshot;}
    public static int revision(){return revision;}
    public static void accept(CompanionNetwork.Snapshot packet){if(Minecraft.getInstance().player!=null){snapshot=packet;revision++;}}
    public static void clear(){snapshot=null;revision++;}
}
