package it.unicam.hackhub.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Operazioni comuni di persistenza. I controller dipendono da queste interfacce e non dalle
 * implementazioni concrete (principio di inversione delle dipendenze).
 */
public interface Repository<T> {

    T salva(T elemento);

    Optional<T> trovaPerId(UUID id);

    List<T> trovaTutti();
}
