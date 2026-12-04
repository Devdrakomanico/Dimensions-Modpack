package br.com.drakomanico.core.companions;
import java.util.*;
/** Selection differs from invocation. Does not own or duplicate creatures. */
public record CompanionLoadout(UUID owner,UUID character,UUID pet,UUID mount) {
    public CompanionLoadout {
        Objects.requireNonNull(owner);Objects.requireNonNull(character);
        if(pet!=null&&pet.equals(mount))throw new IllegalArgumentException("O mesmo companheiro não pode ocupar dois vínculos");
    }
    public CompanionLoadout select(CompanionEntry candidate){
        if(!candidate.selectable())throw new IllegalArgumentException("Companheiro indisponível para equipar");
        return candidate.kind()==CompanionRules.Kind.PET?new CompanionLoadout(owner,character,candidate.id(),mount):new CompanionLoadout(owner,character,pet,candidate.id());
    }
    public CompanionLoadout clear(boolean clearPet){return new CompanionLoadout(owner,character,clearPet?null:pet,clearPet?mount:null);}
    public CompanionLoadout reconcile(Set<UUID> known){return new CompanionLoadout(owner,character,pet!=null&&known.contains(pet)?pet:null,mount!=null&&known.contains(mount)?mount:null);}
}
