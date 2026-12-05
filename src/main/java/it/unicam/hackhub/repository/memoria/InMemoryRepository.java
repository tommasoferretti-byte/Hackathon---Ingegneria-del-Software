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
 * Base comune dei repository in memoria: conserva gli elementi in una mappa indicizzata per id,
 * mantenendo l'ordine di inserimento.
 */
public abstract class InMemoryRepository<T> implements Repository<T> {

    protected final Map<UUID, T> dati = new LinkedHashMap<>();
    private final Function<T, UUID> id;

    protected InMemoryRepository(Function<T, UUID> id) {
        this.id = id;
    }

    @Override
    public T salva(T elemento) {
        dati.put(id.apply(elemento), elemento);
        return elemento;
    }

    @Override
    public Optional<T> trovaPerId(UUID chiave) {
        return Optional.ofNullable(chiave == null ? null : dati.get(chiave));
    }

    @Override
    public List<T> trovaTutti() {
        return new ArrayList<>(dati.values());
    }

    protected void rimuovi(T elemento) {
        dati.remove(id.apply(elemento));
    }
}
