package br.com.drakomanico.core.atlas;

import java.util.*;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;

/** Immutable server-authored recommendations. Never controls player permissions or generation. */
public record NucleusRules(boolean enabled,int interval,int radius,int limit,List<Nucleus> nuclei,Map<String,Route> routes) {
    public record Nucleus(String id,int order,String name,int min,int max){}
    public record Route(String structure,String nucleus,String branch){}
    public NucleusRules {nuclei=List.copyOf(nuclei);routes=Map.copyOf(routes);}
    public static NucleusRules parse(String json){
        var root=JsonParser.parseString(json).getAsJsonObject();if(root.get("schema").getAsInt()!=1)throw new IllegalArgumentException("Esquema de núcleos desconhecido");
        int interval=root.get("discoveryIntervalTicks").getAsInt(),radius=root.get("discoveryRadius").getAsInt(),limit=root.get("maxDiscoveredPerPlayer").getAsInt();
        if(interval<20||interval>1200||radius<0||radius>64||limit<1||limit>256)throw new IllegalArgumentException("Orçamento de descoberta inválido");
        var nuclei=new ArrayList<Nucleus>();var ids=new HashSet<String>();int nextLevel=1;
        for(var value:root.getAsJsonArray("nuclei")){var n=value.getAsJsonObject();String id=n.get("id").getAsString(),name=n.get("name").getAsString();int order=n.get("order").getAsInt(),min=n.get("minLevel").getAsInt(),max=n.get("maxLevel").getAsInt();if(!id.matches("[a-z0-9_]{1,32}")||!ids.add(id)||order!=nuclei.size()+1||name.length()>80||min!=nextLevel||max<min||max>10000)throw new IllegalArgumentException("Faixas ou identidade de núcleo inválidas");nuclei.add(new Nucleus(id,order,name,min,max));nextLevel=max+1;}
        if(nuclei.isEmpty()||nuclei.size()>10)throw new IllegalArgumentException("Quantidade de núcleos inválida");
        var routes=new LinkedHashMap<String,Route>();for(var value:root.getAsJsonArray("routes")){var r=value.getAsJsonObject();String id=r.get("structure").getAsString(),n=r.get("nucleus").getAsString(),branch=r.get("branch").getAsString();if(id.length()>128||ResourceLocation.tryParse(id)==null||!ids.contains(n)||!Set.of("terrestre","subterranea","maritima","aerea","arcana","autoral").contains(branch)||routes.putIfAbsent(id,new Route(id,n,branch))!=null)throw new IllegalArgumentException("Rota inválida/duplicada");}
        if(routes.size()>512)throw new IllegalArgumentException("Muitas rotas");var rules=new NucleusRules(root.get("enabled").getAsBoolean(),interval,radius,limit,nuclei,routes);if(rules.json().length()>65535)throw new IllegalArgumentException("Catálogo excede orçamento de sincronização");return rules;
    }
    public String json(){var root=new JsonObject();root.addProperty("schema",1);root.addProperty("enabled",enabled);root.addProperty("discoveryIntervalTicks",interval);root.addProperty("discoveryRadius",radius);root.addProperty("maxDiscoveredPerPlayer",limit);var ns=new JsonArray();for(var n:nuclei){var o=new JsonObject();o.addProperty("id",n.id);o.addProperty("order",n.order);o.addProperty("name",n.name);o.addProperty("minLevel",n.min);o.addProperty("maxLevel",n.max);ns.add(o);}root.add("nuclei",ns);var rs=new JsonArray();routes.values().stream().sorted(Comparator.comparing(Route::structure)).forEach(r->{var o=new JsonObject();o.addProperty("structure",r.structure);o.addProperty("nucleus",r.nucleus);o.addProperty("branch",r.branch);rs.add(o);});root.add("routes",rs);return root.toString();}
    public Optional<Nucleus> nucleus(String structure){var route=routes.get(structure);return route==null?Optional.empty():nuclei.stream().filter(n->n.id.equals(route.nucleus)).findFirst();}
    public static NucleusRules defaults(){try(var input=NucleusRules.class.getResourceAsStream("/assets/drakomanico_core/nuclei.json")){if(input==null)throw new IllegalStateException("Catálogo de núcleos ausente");return parse(new String(input.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8));}catch(java.io.IOException ex){throw new IllegalStateException(ex);}}
}
