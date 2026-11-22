package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.repository.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/**
 * Implementazione in memoria comune a tutti i repository: le entità sono conservate in una mappa
 * indicizzata per identificativo, nell'ordine di inserimento.
 *
 * @param <T> tipo dell'entità gestita
 */
public abstract class RepositoryInMemoria<T> implements Repository<T> {

    private final Map<UUID, T> dati = new LinkedHashMap<>();
    private final Function<T, UUID> estraiId;

    protected RepositoryInMemoria(Function<T, UUID> estraiId) {
        this.estraiId = estraiId;
    }

    @Override
    public T salva(T entita) {
        dati.put(estraiId.apply(entita), entita);
        return entita;
    }

    @Override
    public Optional<T> trovaPerId(UUID id) {
        return Optional.ofNullable(dati.get(id));
    }

    @Override
    public List<T> trovaTutti() {
        return new ArrayList<>(dati.values());
    }

    @Override
    public void elimina(T entita) {
        dati.remove(estraiId.apply(entita));
    }
}
