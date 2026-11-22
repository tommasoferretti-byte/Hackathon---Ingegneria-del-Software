package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

import java.util.List;

public interface InvitoRepository extends Repository<Invito> {

    /** Inviti ancora in attesa di risposta ricevuti dall'utente. */
    default List<Invito> trovaInAttesaPerDestinatario(Utente destinatario) {
        return trovaTutti().stream()
                .filter(i -> i.getDestinatario().equals(destinatario))
                .filter(Invito::isInAttesa)
                .toList();
    }

    default boolean esisteInAttesa(Team team, Utente destinatario) {
        return trovaInAttesaPerDestinatario(destinatario).stream().anyMatch(i -> i.getTeam().equals(team));
    }
}
