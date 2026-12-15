package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Utente;

import java.util.List;
import java.util.Optional;

public interface UtenteRepository extends Repository<Utente> {

    Optional<Utente> findByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    List<Utente> findAllByOrderByDataRegistrazioneAscUsernameAsc();

    default Optional<Utente> trovaPerEmail(String email) {
        return findByEmailIgnoreCase(email);
    }

    default boolean esisteUsername(String username) {
        return existsByUsernameIgnoreCase(username);
    }

    @Override
    default List<Utente> trovaTutti() {
        return findAllByOrderByDataRegistrazioneAscUsernameAsc();
    }
}
