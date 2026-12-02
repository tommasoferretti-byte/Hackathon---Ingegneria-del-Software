package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Utente;

import java.util.Optional;

public interface UtenteRepository extends Repository<Utente> {

    Optional<Utente> trovaPerEmail(String email);

    boolean esisteUsername(String username);
}
