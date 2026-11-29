package it.unicam.hackhub.integrazione.calendar;

import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

import java.time.LocalDateTime;

/**
 * Target del pattern Adapter: l'operazione di calendario di cui ha bisogno la piattaforma.
 */
public interface CalendarService {

    /** Prenota lo slot e restituisce la call creata; errore se lo slot non è disponibile. */
    Call prenotaSlot(Utente mentore, Team team, LocalDateTime dataOra, int durataMinuti);
}
