package br.com.drakomanico.core.atlas;

import java.util.UUID;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NucleiTest {
    @Test void shippedRulesCoverTheAgreedFiveStagesAndRoundtrip(){var rules=NucleusRules.defaults();assertEquals(5,rules.nuclei().size());assertEquals(139,rules.routes().size());assertEquals(1,rules.nuclei().get(0).min());assertEquals(100,rules.nuclei().get(4).max());assertEquals("brasas",rules.nucleus("drakomanico_core:home").orElseThrow().id());assertEquals("dominios",rules.nucleus("drakomanico_core:ruptura_carmesim").orElseThrow().id());assertEquals(rules,NucleusRules.parse(rules.json()));}
    @Test void unsafeBudgetsAndOverlappingLevelsAreRejected(){var root=JsonParser.parseString(NucleusRules.defaults().json()).getAsJsonObject();root.addProperty("discoveryIntervalTicks",1);assertThrows(IllegalArgumentException.class,()->NucleusRules.parse(root.toString()));root.addProperty("discoveryIntervalTicks",40);root.getAsJsonArray("nuclei").get(1).getAsJsonObject().addProperty("minLevel",1);assertThrows(IllegalArgumentException.class,()->NucleusRules.parse(root.toString()));}
    @Test void discoveriesStayPrivatePersistAndDeduplicatePerInstance(){UUID a=UUID.randomUUID(),b=UUID.randomUUID();var site=new DiscoveryStore.Site("betterdungeons:small_dungeon","minecraft:overworld",10,-3,160,19,-48);var store=new DiscoveryStore();assertTrue(store.discover(a,site,2));assertFalse(store.discover(a,new DiscoveryStore.Site(site.structure(),site.dimension(),10,-3,161,20,-47),2));assertTrue(store.sites(b).isEmpty());var anotherDimension=new DiscoveryStore.Site(site.structure(),"minecraft:the_nether",10,-3,160,19,-48);assertNotEquals(site.id(),anotherDimension.id());assertTrue(store.discover(a,anotherDimension,2));assertFalse(store.discover(a,new DiscoveryStore.Site(site.structure(),site.dimension(),20,-3,320,19,-48),2));var loaded=DiscoveryStore.load(store.save(new CompoundTag()));assertEquals(store.sites(a),loaded.sites(a));assertTrue(loaded.sites(b).isEmpty());}
    @Test void unknownDiscoverySchemaIsPreservedAndBlocksWrites(){var tag=new CompoundTag();tag.putInt("schema",99);tag.putString("future","keep");var store=DiscoveryStore.load(tag);assertThrows(IllegalStateException.class,()->store.sites(UUID.randomUUID()));assertEquals(tag,store.save(new CompoundTag()));}
}
