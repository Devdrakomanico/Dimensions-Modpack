package br.com.drakomanico.core.worlds;
import java.util.List;
/** Fixed Alpha destinations. Presentation never grants access or changes server state. */
public final class TravelCatalog {
 public enum Category { DIMENSIONS("DIMENSÕES"),DUNGEONS("DUNGEONS"),RIFTS("RUPTURAS");public final String title;Category(String title){this.title=title;} }
 public record Entry(String id,Category category,String title,String dimension,String command,String summary,String preview,String previewNote,String detail){}
 private static final List<Entry> ALL=List.of(
  new Entry("refuge",Category.DIMENSIONS,"REFÚGIO","drako_worlds:refuge","drako mundos refugio","Seu espaço para construir, sem geração natural de inimigos.","refuge","Ilustração do ambiente","Terreno plano e livre. Desmonte e recolha seus companheiros antes de viajar. Dragões e SWEM ainda não são admitidos aqui. Dano ambiental continua ativo."),
  new Entry("souls",Category.DIMENSIONS,"SOULS","drako_worlds:souls","drako mundos souls","Bosques, ermos e fortalezas em um território hostil.","souls","Ilustração do ambiente","Criaturas SLU e encontros selecionados. Prepare armas e alimento. Pedras de invocação SLU devem ser usadas aqui. A entrada exige um período fora de combate."),
  new Entry("nether",Category.DIMENSIONS,"NETHER","minecraft:the_nether","drako mundos nether","Cavernas quentes, lava e fortalezas.","nether","Ilustração do ambiente","Viaje do Overworld pelo Hub e retorne à origem. Portais de obsidiana continuam disponíveis. Se entrar por um portal, use um portal para voltar."),
  new Entry("fortress",Category.DUNGEONS,"FORTALEZA DOS QUATRO SELOS","drako_fort_test:fortress","drako mundos fortaleza","Restaure os selos, enfrente os guardas e alcance o santuário.","fortress","Captura real do protótipo","Grupo de 1 a 4. No pátio, confirme Normal ou Difícil. Base de teste45. Boss provisório; uma expedição por save, sem reset automático. Sair antes da conclusão perde o prêmio."),
  new Entry("carmine",Category.RIFTS,"RUPTURA CARMESIM","drakomanico_core:ruptura_carmesim","drako ruptura entrar","Uma onda de inimigos e um Guardião esperam pela sua expedição.","carmine","Captura real da arena","Até 8 participantes, em sobrevivência e desmontados. O servidor registra a origem e valida a recompensa. Mundos novos por nível ficam para uma expansão futura.")
 );
 public static final String NIGHTMARE_DIMENSION = "drako_worlds:nightmare";
 private static final Entry NIGHTMARE = new Entry("nightmare", Category.DIMENSIONS, "PESADELO",
  NIGHTMARE_DIMENSION, "drako mundos pesadelo", "Noite eterna, minas afundadas e veios profundos.",
  "nightmare", "Ilustração do Pesadelo", "Leve uma Pedra de Retorno no inventário. Use a pedra para voltar. Sem uma pedra, procure o santuário.");
 public static List<Entry> entries(Category category){return entries(category, Boolean.getBoolean("drako.nightmare.enabled"));}
 public static List<Entry> entries(Category category, boolean nightmare) {
  var regular = ALL.stream().filter(e -> e.category() == category);
  return (nightmare && category == Category.DIMENSIONS
   ? java.util.stream.Stream.concat(regular, java.util.stream.Stream.of(NIGHTMARE)) : regular).toList();
 }
 public static Entry forDimension(String dimension){
  if (NIGHTMARE_DIMENSION.equals(dimension)) return NIGHTMARE;
  for(var entry:ALL)if(entry.dimension().equals(dimension))return entry;
  return null;
 }
 public static String returnCommand(String actualDimension){return switch(actualDimension){case "drako_worlds:refuge","drako_worlds:souls","drako_fort_test:fortress","minecraft:the_nether"->"drako mundos sair";case "drakomanico_core:ruptura_carmesim"->"drako ruptura sair";default->null;};}
 public static String localName(String dimension){var entry=forDimension(dimension);if(entry!=null)return entry.title();return switch(dimension){case "minecraft:overworld"->"SEU MUNDO";case "minecraft:the_nether"->"NETHER";case "minecraft:the_end"->"END";default->dimension;};}
 private TravelCatalog(){}
}
