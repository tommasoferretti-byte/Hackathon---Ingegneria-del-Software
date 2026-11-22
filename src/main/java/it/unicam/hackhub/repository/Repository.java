package it.unicam.hackhub.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Operazioni di persistenza comuni a tutte le entità.
 * <p>
 * I servizi dipendono da questa astrazione e non dall'implementazione (Dependency Inversion):
 * nella versione Java la persistenza è in memoria, in Spring Boot verrà sostituita da JPA
 * senza modificare i servizi.
 *
 * @param <T> tipo dell'entità gestita
 */
public interface Repository<T> {

    T salva(T entita);

    Optional<T> trovaPerId(UUID id);

    List<T> trovaTutti();

    void elimina(T entita);
}
