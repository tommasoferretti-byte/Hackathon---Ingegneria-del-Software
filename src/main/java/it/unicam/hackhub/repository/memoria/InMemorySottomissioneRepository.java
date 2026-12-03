package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.repository.SottomissioneRepository;

import java.util.List;
import java.util.Optional;

public class InMemorySottomissioneRepository extends InMemoryRepository<Sottomissione>
        implements SottomissioneRepository {

    public InMemorySottomissioneRepository() {
        super(Sottomissione::getIdSottomissione);
    }

    @Override
    public Optional<Sottomissione> trovaPerIscrizione(Iscrizione iscrizione) {
        return dati.values().stream().filter(s -> s.getIscrizione().equals(iscrizione)).findFirst();
    }

    @Override
    public List<Sottomissione> trovaPerHackathon(Hackathon hackathon) {
        return dati.values().stream()
                .filter(s -> s.getIscrizione().getHackathon().equals(hackathon) && s.getIscrizione().isConfermata())
                .toList();
    }
}
