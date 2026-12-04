package br.com.drakomanico.core.client;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/** Optional client API, resolved once; no Iron Spells classes on the dedicated server path. */
public final class MagicBridge {
    private static boolean checked;
    private static Method currentMana;
    private static final ResourceLocation MAX_MANA=new ResourceLocation("irons_spellbooks","max_mana");
    private static float cachedMana=-1,cachedMax;
    private static Method selection,spellCount;
    private static boolean hasSpells;
    private static int ticks;
    private MagicBridge(){}
    public static void tick(){cachedMana=readMana();cachedMax=readMaxMana();if(ticks++%10==0&&currentMana!=null){try{if(selection==null){selection=currentMana.getDeclaringClass().getMethod("getSpellSelectionManager");spellCount=Class.forName("io.redspace.ironsspellbooks.api.magic.SpellSelectionManager").getMethod("getSpellCount");}Object manager=selection.invoke(null);hasSpells=manager!=null&&((Number)spellCount.invoke(manager)).intValue()>0;}catch(ReflectiveOperationException|LinkageError|RuntimeException e){hasSpells=false;}}}
    public static boolean hasSpells(){return hasSpells;}
    public static float mana(){return cachedMana;}
    public static float maxMana(){return cachedMax;}
    private static float readMana(){
        if(!checked){checked=true;try{currentMana=Class.forName("io.redspace.ironsspellbooks.player.ClientMagicData").getMethod("getPlayerMana");}catch(ReflectiveOperationException|LinkageError ignored){}}
        if(currentMana==null)return -1;
        try{return ((Number)currentMana.invoke(null)).floatValue();}catch(ReflectiveOperationException|RuntimeException ex){currentMana=null;return -1;}
    }
    private static float readMaxMana(){
        var player=Minecraft.getInstance().player;if(player==null)return 0;
        var attribute=ForgeRegistries.ATTRIBUTES.getValue(MAX_MANA);
        return attribute!=null && player.getAttribute(attribute)!=null?(float)player.getAttributeValue(attribute):0;
    }
}
