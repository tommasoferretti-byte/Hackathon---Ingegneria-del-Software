package it.unicam.hackhub.model;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

import java.util.Objects;
import java.util.UUID;

/**
 * Superclasse di tutte le entità persistenti.
 * <p>
 * L'identificativo è generato alla creazione dell'oggetto, quindi è valido anche prima del salvataggio;
 * uguaglianza e hash si basano su di esso, così due istanze caricate in momenti diversi che
 * rappresentano lo stesso record sono considerate uguali. Il campo {@code versione} permette a
 * Spring Data di riconoscere le entità nuove e di gestire la concorrenza ottimistica.
 */
@MappedSuperclass
public abstract class Entita {

    @Id
    private UUID id = UUID.randomUUID();

    @Version
    private Long versione;

    public UUID getId() {
        return id;
    }

    /** Vero finché l'entità non è stata salvata per la prima volta. */
    public boolean isNuova() {
        return versione == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || org.hibernate.Hibernate.getClass(this) != org.hibernate.Hibernate.getClass(o)) {
            return false;
        }
        return Objects.equals(getId(), ((Entita) o).getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
