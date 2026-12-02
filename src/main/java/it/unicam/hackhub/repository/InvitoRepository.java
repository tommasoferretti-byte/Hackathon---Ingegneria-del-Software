package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Utente;

import java.util.List;

public interface InvitoRepository extends Repository<Invito> {

    /** Inviti ancora in attesa ricevuti dall'utente. */
    List<Invito> trovaInAttesa(Utente destinatario);
}
