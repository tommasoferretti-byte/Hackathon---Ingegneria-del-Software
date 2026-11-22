package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;

public class UtenteRepositoryInMemoria extends RepositoryInMemoria<Utente> implements UtenteRepository {

    public UtenteRepositoryInMemoria() {
        super(Utente::getIdUtente);
    }
}
