package br.com.drakomanico.core.companions;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import br.com.drakomanico.core.profile.ProfileStore;

public final class CompanionService {
    public record State(UUID character,CompanionLoadout loadout,PetVaultRoster.Roster roster,CompanionBonuses.Status bonuses){}
    private CompanionService(){}
    public static State operate(ServerPlayer p,int action,UUID requested){
        if(!p.server.isSameThread())throw new IllegalStateException("Operação fora da thread do servidor");
        if(action<0||action>7)throw new IllegalArgumentException("Ação inválida");
        // Read the authoritative owner's vault before touching selection data. Absence/failure never clears selections.
        var roster=PetVaultRoster.read(p);
        var profile=ProfileStore.get(p.server).getOrCreate(p.getUUID(),p.getGameProfile().getName());
        var store=CompanionSelectionStore.get(p.server);var before=store.find(p.getUUID(),profile.id());
        Set<UUID> known=new HashSet<>();roster.entries().forEach(e->known.add(e.id()));
        var row=before.reconcile(known);
        if(action>=5){var e=roster.entries().stream().filter(v->v.id().equals(requested)).findFirst().orElseThrow(()->new IllegalArgumentException("Companheiro não pertence à coleção"));var journal=CompanionJournal.get(p.server);var meta=journal.find(p.getUUID(),requested);if(action==5)journal.put(p.getUUID(),requested,meta.favoriteToggle());else if(action==6)CompanionInvocation.toggle(p,requested);else journal.put(p.getUUID(),requested,meta.evolve());return operate(p,0,null);}
        if(action==4){PetVaultRecovery.feed(p,requested);return operate(p,0,null);}
        if(action==1){var candidate=roster.entries().stream().filter(e->e.id().equals(requested)).findFirst().orElseThrow(()->new IllegalArgumentException("Companheiro não pertence à sua coleção"));row=row.select(candidate);}
        else if(action==2)row=row.clear(true);else if(action==3)row=row.clear(false);
        store.put(row);return new State(profile.id(),row,roster,CompanionBonuses.apply(p,row,roster));
    }
}

