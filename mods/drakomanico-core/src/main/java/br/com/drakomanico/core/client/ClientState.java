package br.com.drakomanico.core.client;

import br.com.drakomanico.core.RpgNetwork;

public final class ClientState {
    public static RpgNetwork.Snapshot profile;
    public static int previousLevel;
    public static long levelFlashUntil;
    public static String hubNotice="";
    public static int nameSequence;
    public static void named(RpgNetwork.NameResult result){var screen=net.minecraft.client.Minecraft.getInstance().screen;if(screen instanceof CharacterCreationScreen creation)creation.acknowledge(result);}
    private ClientState(){}
    public static void accept(RpgNetwork.Snapshot value){
        if(profile!=null && value.level()>profile.level())levelFlashUntil=System.currentTimeMillis()+4000;
        previousLevel=value.level();profile=value;
    }
    public static void equip(RpgNetwork.EquipResult r){var p=net.minecraft.client.Minecraft.getInstance().player;if(r.accepted()&&p!=null)br.com.drakomanico.core.inventory.CombatEquipment.applyAcknowledged(p,r.skill(),r.slot(),r.cooldown());hubNotice=r.message();}
    public static void clear(){profile=null;previousLevel=0;levelFlashUntil=0;hubNotice="";}
}
