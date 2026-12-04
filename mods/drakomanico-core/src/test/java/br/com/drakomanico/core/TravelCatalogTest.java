package br.com.drakomanico.core;
import br.com.drakomanico.core.worlds.TravelCatalog;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TravelCatalogTest {
 @Test void dimensionsDungeonsAndRiftsAreSeparateDestinations(){
  assertEquals(java.util.List.of("refuge","souls","nether"),TravelCatalog.entries(TravelCatalog.Category.DIMENSIONS).stream().map(TravelCatalog.Entry::id).toList());
  assertEquals("fortress",TravelCatalog.entries(TravelCatalog.Category.DUNGEONS).get(0).id());
  assertEquals("carmine",TravelCatalog.entries(TravelCatalog.Category.RIFTS).get(0).id());
 }
 @Test void returnFollowsActualLocationRatherThanSelectedDestination(){
  for(String id:java.util.List.of("drako_worlds:refuge","drako_worlds:souls","drako_fort_test:fortress","minecraft:the_nether"))assertEquals("drako mundos sair",TravelCatalog.returnCommand(id));
  assertEquals("drako ruptura sair",TravelCatalog.returnCommand("drakomanico_core:ruptura_carmesim"));
  for(String id:java.util.List.of("minecraft:overworld","minecraft:the_end","unknown:world"))assertNull(TravelCatalog.returnCommand(id));
 }
 @Test void nightmareIsOptInAndHasNoNormalReturn() {
  assertFalse(TravelCatalog.entries(TravelCatalog.Category.DIMENSIONS, false).stream()
    .anyMatch(entry -> entry.id().equals("nightmare")));
  var entry = TravelCatalog.entries(TravelCatalog.Category.DIMENSIONS, true).stream()
    .filter(destination -> destination.id().equals("nightmare")).findFirst().orElseThrow();
  assertEquals("drako mundos pesadelo", entry.command());
  assertEquals("PESADELO", TravelCatalog.localName(entry.dimension()));
  assertNull(TravelCatalog.returnCommand(entry.dimension()));
 }
}
