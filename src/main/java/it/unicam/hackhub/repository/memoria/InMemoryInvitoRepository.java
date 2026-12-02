package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.InvitoRepository;

import java.util.List;

public class InMemoryInvitoRepository extends InMemoryRepository<Invito> implements InvitoRepository {

    public InMemoryInvitoRepository() {
        super(Invito::getIdInvito);
    }

    @Override
    public List<Invito> trovaInAttesa(Utente destinatario) {
        return dati.values().stream()
                .filter(i -> i.getDestinatario().equals(destinatario) && i.isInAttesa())
                .toList();
    }
}
