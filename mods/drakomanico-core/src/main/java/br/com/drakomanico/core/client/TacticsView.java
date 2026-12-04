package br.com.drakomanico.core.client;
import java.util.*;
/** Read-only labels from the owning skill tree; never authorizes a purchase. */
public final class TacticsView {
    private TacticsView(){}
    public static boolean unlocked(ExternalHubData.Node n){return n.state().equals("UNLOCKED");}
    public static String state(ExternalHubData.Node n){return unlocked(n)?"LIBERADA":n.canUnlock()?"DISPONÍVEL":"BLOQUEADA";}
    public static String reason(ExternalHubData.Node n,int points,List<ExternalHubData.Node> nodes){
        if(unlocked(n))return "A técnica já foi desbloqueada.";
        if(n.canUnlock())return "Disponível pelas regras atuais da árvore.";
        if(points<n.cost())return "Pontos de técnica insuficientes: "+points+" / "+n.cost()+".";
        if(n.parents().stream().anyMatch(id->nodes.stream().anyMatch(p->p.id().equals(id)&&!unlocked(p))))return "Há técnicas anteriores pendentes.";
        return "Confira os requisitos definidos pela árvore.";
    }
}
