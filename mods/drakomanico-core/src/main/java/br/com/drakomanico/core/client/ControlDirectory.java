package br.com.drakomanico.core.client;

import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.settings.KeyModifier;

/** One directory of actual registered bindings. No synthetic combat input and no automatic rebinding. */
public final class ControlDirectory {
    public record Entry(KeyMapping mapping,String group,String name,String key,List<String> conflicts){}
    private static List<Entry> entries=List.of();
    private static final Map<String,KeyMapping> byName=new HashMap<>();
    public static final String[] GROUPS={"Essenciais","Combate","Magias","Movimentação","Inventário","Outros"};
    public static final Map<String,String> SUGGESTED;
    static{var m=new LinkedHashMap<String,String>();m.put("key.epicfight.switch_mode","key.keyboard.grave.accent");m.put("key.curios.open.desc","key.keyboard.unknown");m.put("key.epicfight.skill_gui","key.keyboard.unknown");m.put("key.epicskills.open_skill_tree","key.keyboard.unknown");m.put("key.wukong.greatsage_stance","key.keyboard.h");SUGGESTED=Collections.unmodifiableMap(m);}
    private ControlDirectory(){}
    private static String group(String id){
        if(id.startsWith("key.drakomanico")||Set.of("key.inventory","key.togglePerspective","key.attack","key.use","key.jump","key.sprint","key.sneak").contains(id))return GROUPS[0];
        if(id.contains("irons_spellbooks"))return GROUPS[2];
        if(id.contains("shouldersurfing")||id.contains("sword_soaring")||id.contains("parcool")||id.contains("parkour")||Set.of("key.forward","key.back","key.left","key.right").contains(id))return GROUPS[3];
        if(id.contains("curios")||id.contains("backpack"))return GROUPS[4];
        if(id.contains("epicfight")||id.contains("epicskills")||id.contains("wukong")||id.contains("efn.")||id.contains("p1nero")||id.contains("cataclysm")||id.contains("invincible")||id.contains("dodge_roll"))return GROUPS[1];
        return GROUPS[5];
    }
    public static void refresh(){
        var mc=Minecraft.getInstance();byName.clear();for(var k:mc.options.keyMappings)byName.put(k.getName(),k);
        var result=new ArrayList<Entry>();
        for(var k:mc.options.keyMappings){var conflicts=new ArrayList<String>();if(!k.isUnbound())for(var other:mc.options.keyMappings)if(k!=other&&!other.isUnbound()&&k.same(other))conflicts.add(other.getName());
            result.add(new Entry(k,group(k.getName()),Component.translatable(k.getName()).getString(),k.getTranslatedKeyMessage().getString(),List.copyOf(conflicts)));}
        result.sort(Comparator.comparing(Entry::group).thenComparing(Entry::name));entries=List.copyOf(result);
    }
    public static List<Entry> entries(){return entries;}
    public static String displayName(String id){return switch(id){case "key.togglePerspective"->"Alternar câmera";case "key.wukong.greatsage_stance"->"Postura do Grande Sábio";case "key.wukong.pillar_stance"->"Postura do Pilar";case "key.wukong.smash_stance"->"Postura Esmagadora";case "key.wukong.thrust_stance"->"Postura Perfurante";case "key.efn.angel"->"Estilo Angelical";case "key.efn.demon"->"Estilo Demoníaco";case "key.efn.doppelganger"->"Doppelganger";case "key.epicskills.open_skill_tree"->"Árvore de técnicas";default->readableName(id);};}
    private static String readableName(String id){String translated=Component.translatable(id).getString();if(!translated.equals(id))return translated;String tail=id.substring(id.lastIndexOf('.')+1).replace('_',' ').replaceAll("([a-z])([A-Z])","$1 $2");return tail.isBlank()?"Ação sem tradução":tail.substring(0,1).toUpperCase(Locale.ROOT)+tail.substring(1);}
    public static boolean expectedShare(String a,String b){
        var attacks=Set.of("key.attack","key.epicfight.attack","key.epicfight.weapon_innate_skill");if(attacks.contains(a)&&attacks.contains(b))return true;
        return Set.of(a,b).equals(Set.of("key.jump","key.epicfight.mover_skill"))||Set.of(a,b).equals(Set.of("key.sneak","key.epicfight.show_tooltip"))||Set.of(a,b).equals(Set.of("key.use","key.epicfight.guard"));
    }
    public static int reviewCount(Entry e){return (int)e.conflicts().stream().filter(id->!expectedShare(e.mapping().getName(),id)).count();}
    public static String label(String id){var k=byName.get(id);return k==null?"—":k.getTranslatedKeyMessage().getString();}
    public static void export(){
        refresh();var rows=new JsonArray();
        for(var e:entries){var row=new JsonObject();var k=e.mapping();row.addProperty("id",k.getName());row.addProperty("name",e.name());row.addProperty("category",k.getCategory());row.addProperty("group",e.group());row.addProperty("key",k.getKey().getName());row.addProperty("modifier",k.getKeyModifier().name());row.addProperty("context",k.getKeyConflictContext().getClass().getName()+":"+k.getKeyConflictContext());var c=new JsonArray();e.conflicts().forEach(c::add);row.add("nativeConflictCandidates",c);rows.add(row);}
        var report=new JsonObject();report.addProperty("scope","Registered client bindings; same() native candidates, not proof of simultaneous actions. No accounts or player data.");report.add("bindings",rows);
        try{Path dir=Minecraft.getInstance().gameDirectory.toPath().resolve("drakomanico");Files.createDirectories(dir);Files.writeString(dir.resolve("controls-audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
        catch(java.io.IOException e){br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("DRAKO control audit could not be saved: {}",e.toString());}
    }
    public static void applySuggested(){
        refresh();var mc=Minecraft.getInstance();var previous=new JsonObject();
        if(SUGGESTED.entrySet().stream().allMatch(e->!byName.containsKey(e.getKey())||byName.get(e.getKey()).getKey().getName().equals(e.getValue())))return;
        for(var id:SUGGESTED.keySet()){var k=byName.get(id);if(k!=null){var v=new JsonObject();v.addProperty("key",k.getKey().getName());v.addProperty("modifier",k.getKeyModifier().name());previous.add(id,v);}}
        // A timestamped recovery file must succeed before changing the player's options.
        try{Path dir=mc.gameDirectory.toPath().resolve("drakomanico");Files.createDirectories(dir);Files.writeString(dir.resolve("controls-before-"+System.currentTimeMillis()+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(previous));}
        catch(java.io.IOException e){return;}
        SUGGESTED.forEach((id,key)->{var k=byName.get(id);if(k!=null)k.setKeyModifierAndCode(KeyModifier.NONE,InputConstants.getKey(key));});
        KeyMapping.resetMapping();mc.options.save();export();
    }
    public static boolean restoreSuggested(){
        refresh();Path dir=Minecraft.getInstance().gameDirectory.toPath().resolve("drakomanico");
        record Binding(KeyMapping key,KeyModifier modifier,InputConstants.Key code){}
        try(var files=Files.list(dir)){
            Path latest=files.filter(p->p.getFileName().toString().matches("controls-before-[0-9]+\\.json")).max(Comparator.comparing(p->p.getFileName().toString())).orElse(null);if(latest==null)return false;
            var json=JsonParser.parseString(Files.readString(latest)).getAsJsonObject();var bindings=new ArrayList<Binding>();
            for(var e:json.entrySet()){if(!SUGGESTED.containsKey(e.getKey()))continue;var key=byName.get(e.getKey());if(key==null)continue;var v=e.getValue().getAsJsonObject();bindings.add(new Binding(key,KeyModifier.valueOf(v.get("modifier").getAsString()),InputConstants.getKey(v.get("key").getAsString())));}
            for(var b:bindings)b.key().setKeyModifierAndCode(b.modifier(),b.code());KeyMapping.resetMapping();Minecraft.getInstance().options.save();export();return true;
        }catch(java.io.IOException|RuntimeException e){return false;}
    }
}
