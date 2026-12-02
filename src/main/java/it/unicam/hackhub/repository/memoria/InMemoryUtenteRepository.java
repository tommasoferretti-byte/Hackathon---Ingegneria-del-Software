package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;

import java.util.Optional;

public class InMemoryUtenteRepository extends InMemoryRepository<Utente> implements UtenteRepository {

    public InMemoryUtenteRepository() {
        super(Utente::getIdUtente);
    }

    @Override
    public Optional<Utente> trovaPerEmail(String email) {
        return dati.values().stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    @Override
    public boolean esisteUsername(String username) {
        return dati.values().stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(username));
    }
}
