package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;

import java.util.List;
import java.util.Optional;

public interface UtenteRepository extends Repository<Utente> {

    default Optional<Utente> trovaPerEmail(String email) {
        return trovaTutti().stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    default Optional<Utente> trovaPerUsername(String username) {
        return trovaTutti().stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
    }

    default List<Utente> trovaPerRuolo(RuoloUtente ruolo) {
        return trovaTutti().stream().filter(u -> u.haRuolo(ruolo)).toList();
    }
}
