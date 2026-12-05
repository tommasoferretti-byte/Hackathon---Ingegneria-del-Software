package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Entita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Operazioni comuni di persistenza, con i nomi del modello di progetto. Le implementazioni sono
 * generate da Spring Data JPA (al posto dei repository in memoria della versione Java); i controller
 * dipendono solo da queste interfacce (principio di inversione delle dipendenze).
 */
@NoRepositoryBean
public interface Repository<T> extends JpaRepository<T, UUID> {

    /**
     * Salva un'entità nuova. Un'entità già presente è gestita dal contesto di persistenza: le sue
     * modifiche vengono scritte automaticamente alla fine della transazione, quindi non va ripassata
     * a {@code save}, che la unirebbe (merge) duplicando gli oggetti collegati appena creati.
     */
    default T salva(T elemento) {
        if (elemento instanceof Entita entita && !entita.isNuova()) {
            return elemento;
        }
        return save(elemento);
    }

    default Optional<T> trovaPerId(UUID id) {
        return id == null ? Optional.empty() : findById(id);
    }

    default List<T> trovaTutti() {
        return findAll();
    }
}
