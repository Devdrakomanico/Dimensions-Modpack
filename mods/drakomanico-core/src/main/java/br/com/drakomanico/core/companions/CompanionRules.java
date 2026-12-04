package br.com.drakomanico.core.companions;

import java.util.Set;

/** Explicit presentation categories only. Never grants ownership or makes a species storable. */
public final class CompanionRules {
    private static final Set<String> MOUNTS=Set.of("minecraft:horse","minecraft:donkey","minecraft:mule","minecraft:llama","minecraft:trader_llama","minecraft:skeleton_horse","minecraft:zombie_horse");
    private CompanionRules(){}
    public enum Kind { PET, MOUNT, OTHER }
    public static Kind kind(String id){
        if(id==null||!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))return Kind.OTHER;
        if(MOUNTS.contains(id)||id.startsWith("saintsdragons:")||id.equals("swem:swem_horse"))return Kind.MOUNT;
        if(Set.of("minecraft:wolf","minecraft:cat","minecraft:parrot","minecraft:allay").contains(id))return Kind.PET;
        return Kind.OTHER;
    }
    public static String state(boolean lost,boolean dead,boolean summoned){return lost?"Localização incerta":dead?"Incapacitado":summoned?"Invocado":"Guardado";}
    public static String clean(String text,int limit){
        if(text==null)return "";
        String value=text.replaceAll("§.","").replaceAll("[\\p{Cc}\\p{Cf}]","").strip();
        return value.codePoints().limit(limit).collect(StringBuilder::new,StringBuilder::appendCodePoint,StringBuilder::append).toString();
    }
}
