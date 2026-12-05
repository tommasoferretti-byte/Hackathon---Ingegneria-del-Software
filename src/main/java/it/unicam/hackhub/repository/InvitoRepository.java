package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Utente;

import java.util.List;

public interface InvitoRepository extends Repository<Invito> {

    List<Invito> findByDestinatarioOrderByDataInvio(Utente destinatario);

    /** Inviti ancora in attesa ricevuti dall'utente. */
    default List<Invito> trovaInAttesa(Utente destinatario) {
        return findByDestinatarioOrderByDataInvio(destinatario).stream().filter(Invito::isInAttesa).toList();
    }
}
