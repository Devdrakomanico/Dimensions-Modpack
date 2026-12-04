package br.com.drakomanico.core.client;

import com.google.gson.*;
import java.io.Reader;
import java.util.*;

/** Bounded, read-only tutorial content. Destinations are an allowlist, never commands. */
public final class TutorialContent {
    public enum Target { BESTIARY, FORGE, STARTER, CATALOG, ATLAS, LEGACY }
    public enum Scene { PET, MOUNT, SUMMON, FOOD, FORGE, STARTER, ATLAS, LEGACY, HELP }
    public record Step(String title,String body,String note) {}
    public record Guide(String id,String label,String title,Target target,Scene scene,String recipe,List<Step> steps) {
        public Guide { steps=List.copyOf(steps); }
    }
    private TutorialContent(){}
    public static List<Guide> read(Reader reader){
        var root=JsonParser.parseReader(reader).getAsJsonObject();
        if(root.get("schema").getAsInt()!=1)throw new IllegalArgumentException("Unsupported tutorial schema");
        var array=root.getAsJsonArray("guides");if(array.isEmpty()||array.size()>9)throw new IllegalArgumentException("Tutorial count");
        var guides=new ArrayList<Guide>();var ids=new HashSet<String>();
        for(var value:array){
            var g=value.getAsJsonObject();String id=text(g,"id",40),recipe=text(g,"recipe",100);
            if(!id.matches("[a-z0-9_]+")||!ids.add(id))throw new IllegalArgumentException("Tutorial id");
            if(!recipe.isEmpty()&&!recipe.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Tutorial recipe id");
            var steps=g.getAsJsonArray("steps");if(steps.isEmpty()||steps.size()>12)throw new IllegalArgumentException("Tutorial steps");
            var pages=new ArrayList<Step>();for(var item:steps){var s=item.getAsJsonObject();String title=text(s,"title",64),body=text(s,"body",1000);if(title.isBlank()||body.isBlank())throw new IllegalArgumentException("Empty tutorial step");pages.add(new Step(title,body,text(s,"note",180)));}
            String label=text(g,"label",28),title=text(g,"title",64);if(label.isBlank()||title.isBlank())throw new IllegalArgumentException("Empty tutorial title");
            guides.add(new Guide(id,label,title,Target.valueOf(text(g,"target",20)),Scene.valueOf(text(g,"scene",20)),recipe,pages));
        }
        return List.copyOf(guides);
    }
    private static String text(JsonObject object,String key,int max){var value=object.get(key);if(value==null||!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isString())throw new IllegalArgumentException("Tutorial field: "+key);String text=value.getAsString().strip();if(text.codePointCount(0,text.length())>max||text.codePoints().anyMatch(c->Character.isISOControl(c)&&c!='\n'))throw new IllegalArgumentException("Tutorial text limit: "+key);return text;}
}
