package br.com.drakomanico.core;

import br.com.drakomanico.core.client.HubSections;
import br.com.drakomanico.core.client.TutorialContent;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TutorialContentTest {
    @Test void bundledGuidesAreReadableAndEveryHubDestinationRemainsReachable() throws Exception {
        try(var stream=getClass().getResourceAsStream("/assets/drakomanico_core/tutorials/pt_br.json")){
            assertNotNull(stream);var guides=TutorialContent.read(new InputStreamReader(stream,StandardCharsets.UTF_8));
            assertEquals(9,guides.size());assertTrue(guides.stream().anyMatch(g->g.id().equals("register_pet")));
            assertTrue(guides.stream().anyMatch(g->g.id().equals("register_mount")));
            assertTrue(guides.stream().allMatch(g->!g.steps().isEmpty()&&g.steps().stream().allMatch(s->!s.body().isBlank())));
        }
        var destinations=new ArrayList<Integer>();for(int g=0;g<HubSections.count();g++)for(int n=0;n<HubSections.size(g);n++)destinations.add(HubSections.destination(g,n));
        assertEquals(11,destinations.size());assertEquals(11,new HashSet<>(destinations).size());for(int id=0;id<=10;id++)assertTrue(destinations.contains(id));
    }
    private static final String GUIDE="{\"id\":\"help\",\"label\":\"Ajuda\",\"title\":\"Ajuda\",\"target\":\"BESTIARY\",\"scene\":\"HELP\",\"recipe\":\"\",\"steps\":[{\"title\":\"Passo\",\"body\":\"Texto\",\"note\":\"\"}]}";
    private static String document(String guide){return "{\"schema\":1,\"guides\":["+guide+"]}";}
    @Test void malformedOverridesCannotIntroduceCommandsOrDuplicateTopics(){
        assertThrows(RuntimeException.class,()->TutorialContent.read(new StringReader(document(GUIDE.replace("BESTIARY","/give")))));
        assertThrows(RuntimeException.class,()->TutorialContent.read(new StringReader(document(GUIDE+","+GUIDE))));
        assertThrows(RuntimeException.class,()->TutorialContent.read(new StringReader(document(GUIDE.replace("\"recipe\":\"\"","\"recipe\":\"../../outside\"")))));
    }
    @Test void resourceBoundsRejectEmptyPagesAndOversizedDescriptions(){
        assertThrows(RuntimeException.class,()->TutorialContent.read(new StringReader(document(GUIDE.replace("\"Texto\"","\"\"")))));
        assertThrows(RuntimeException.class,()->TutorialContent.read(new StringReader(document(GUIDE.replace("Texto","x".repeat(1001))))));
        assertThrows(RuntimeException.class,()->TutorialContent.read(new StringReader(document(GUIDE).replace("\"schema\":1","\"schema\":2"))));
    }
}
